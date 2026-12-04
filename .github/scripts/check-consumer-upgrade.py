"""Exercise an R8-minified, standalone Maven consumer on a dedicated API 33+ test device."""
import argparse
import os
from pathlib import Path
import subprocess
import time
from uuid import uuid4

ROOT = Path(__file__).resolve().parents[2]
PROJECT = ROOT / "verification" / "consumer"
PACKAGE = "com.elianfabian.toki.consumer"
HOLDER = PACKAGE + ".holder"


def command(*args, capture=False, check=True):
    return subprocess.run(args, cwd=ROOT, check=check, text=True, encoding="utf-8",
                          errors="replace", stdout=subprocess.PIPE if capture else None)


def wait_for_notification(tag, package=PACKAGE):
    deadline = time.monotonic() + 20
    while time.monotonic() < deadline:
        keys = command("adb", "shell", "cmd", "notification", "list",
                       capture=True).stdout.splitlines()
        if any(len(fields := key.strip().split("|")) >= 4
               and fields[1] == package and fields[3] == tag for key in keys):
            return
        time.sleep(0.25)
    raise RuntimeError(f"Android did not report the expected notification {tag}")


def install(version, library_version, offline, compile_sdk=36, holder=False):
    wrapper = [str(ROOT / "gradlew.bat")] if os.name == "nt" else ["bash", str(ROOT / "gradlew")]
    command(*wrapper, "-p", str(PROJECT), "assembleRelease",
            f"-PtokiRepository={(ROOT / 'build' / 'repository').as_uri()}",
            f"-PtokiVersion={library_version}", f"-PconsumerVersion={version}",
            f"-PconsumerCompileSdk={compile_sdk}",
            *(["-PtokenHolder=true"] if holder else []),
            *(["--offline"] if offline else []))
    apk, = (PROJECT / "build" / "outputs" / "apk" / "release").glob("*.apk")
    command("adb", "install", "-r", str(apk))


def launch(action, run, package=PACKAGE):
    command("adb", "shell", "am", "start", "-W", "-n", f"{package}/{PACKAGE}.UpgradeActivity",
            "-a", action, "--es", "run", run)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--previous-version",
                        help="Earlier Toki version available in the verification repository")
    parser.add_argument("--previous-compile-sdk", type=int, default=36,
                        help="Compile SDK required by the earlier publication")
    parser.add_argument("--offline", action="store_true")
    args = parser.parse_args()
    version = next(
        line.split("=", 1)[1] for line in (ROOT / "gradle.properties").read_text().splitlines()
        if line.startswith("VERSION_NAME="))
    sdk = int(
        command("adb", "shell", "getprop", "ro.build.version.sdk", capture=True).stdout.strip())
    if sdk < 33:
        raise RuntimeError("The release consumer check needs a test device with API 33 or later")
    run = uuid4().hex
    # This package belongs exclusively to this fixture. Start with a fresh version 1 installation.
    command("adb", "uninstall", PACKAGE, capture=True, check=False)
    command("adb", "uninstall", HOLDER, capture=True, check=False)
    install(1, version, args.offline, holder=True)
    command("adb", "shell", "pm", "grant", HOLDER, "android.permission.POST_NOTIFICATIONS")
    install(1, args.previous_version or version, args.offline, args.previous_compile_sdk)
    command("adb", "shell", "pm", "grant", PACKAGE, "android.permission.POST_NOTIFICATIONS")
    launch("POST", run)
    wait_for_notification(f"posted-{run}-v1")
    # Android may remove the posting app's notifications on replacement. Another package
    # retains the actual system token, independently of the posting app's notification.
    launch("SHARE", run)
    wait_for_notification(f"held-{run}", HOLDER)
    install(2, version, args.offline)
    launch("DELIVER", run, HOLDER)
    wait_for_notification(f"received-{run}-v2")
    print("The updated R8 consumer delivered the version 1 action and its original payload.")


if __name__ == "__main__":
    main()
