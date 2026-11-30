"""Generate NotificationManager snapshots from the public Android SDK and compare them with Git."""

import argparse
import os
from pathlib import Path
import re
import subprocess
import xml.etree.ElementTree as ET


ROOT = Path(__file__).resolve().parent
VERSIONS = [str(v) for v in range(1, 37)] + ["36.1", "37", "37.1", "37.2"]
MANAGER = "android/app/NotificationManager"


def write(path, content):
    path.write_text(content, encoding="utf-8", newline="\n")


def declarations(platform, name, javap):
    result = subprocess.run(
        [javap, "-public", "-constants", "-s", "-classpath", platform / "android.jar",
         name.replace("/", ".")], check=True, capture_output=True, text=True,
    )
    members = {}
    for declaration, descriptor in re.findall(r"^  (public .+?);\n    descriptor: (.+)$",
                                                result.stdout, re.MULTILINE):
        if descriptor.startswith("("):
            method = declaration.split("(", 1)[0].split()[-1]
            key = ("<init>" if method == name.replace("/", ".") else method) + descriptor
        else:
            key = declaration.partition(" = ")[0].split()[-1]
        members[key] = declaration.replace("$", ".") + ";"
    return members


def version(value):
    return tuple(map(int, value.split(".")))


def available(element, level):
    return version(element.get("since", "1")) <= level < version(element.get("removed", "999"))


def snapshot(classes, signatures, level):
    lines = []
    for cls in classes:
        if not available(cls, level):
            continue
        name = cls.attrib["name"]
        policy = name.endswith("$Policy")
        header = ("public static class NotificationManager.Policy implements android.os.Parcelable"
                  if policy else "public class android.app.NotificationManager")
        lines.append(header + " {")
        members = []
        for child in cls:
            if child.tag not in ("method", "field") or not available(child, level):
                continue
            declaration = signatures[name][child.attrib["name"]]
            deprecated = version(child.get("deprecated", "999")) <= level
            members.append((child.tag, child.attrib["name"],
                            ("@Deprecated " if deprecated else "") + declaration))
        # The SDK history omits overrides of Object and Parcelable.
        if policy:
            for key in ("describeContents()I", "equals(Ljava/lang/Object;)Z", "hashCode()I",
                        "toString()Ljava/lang/String;", "writeToParcel(Landroid/os/Parcel;I)V"):
                members.append(("method", key, signatures[name][key]))
        lines.extend("    " + declaration for _, _, declaration in sorted(members))
        lines.extend(["}", ""])
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("platform", type=Path, help="Path to platforms/android-37.2")
    parser.add_argument("--javap", default="javap")
    args = parser.parse_args()
    classes = [cls for cls in ET.parse(args.platform / "data/api-versions.xml").getroot()
               if cls.get("name", "").split("$")[0] == MANAGER]
    assert [cls.get("name") for cls in classes] == [MANAGER, MANAGER + "$Policy"]
    signatures = {cls.attrib["name"]: declarations(args.platform, cls.attrib["name"], args.javap)
                  for cls in classes}
    folder = ROOT / "snapshots"
    folder.mkdir(exist_ok=True)
    rows, patches = [], []
    previous = None
    for release in VERSIONS:
        path = Path("snapshots") / f"api-{release}.txt"
        write(ROOT / path, snapshot(classes, signatures, version(release)))
        link = f"[{release}]({path.as_posix()})"
        if previous is None:
            rows.append(f"| {link} | Baseline |")
        else:
            result = subprocess.run(
                ["git", "-c", "core.autocrlf=false", "diff", "--no-index", "--no-ext-diff",
                 "--no-color", "--", previous.as_posix(), path.as_posix()],
                cwd=ROOT, capture_output=True, text=True, env={**os.environ, "LC_ALL": "C"},
            )
            if result.returncode not in (0, 1):
                raise RuntimeError(result.stderr)
            changes = result.stdout.splitlines()
            added = sum(line.startswith("+    ") for line in changes)
            removed = sum(line.startswith("-    ") for line in changes)
            rows.append(f"| {link} | " + (f"+{added} / −{removed}" if changes else "Unchanged") + " |")
            patches.append(result.stdout)
        previous = path
    write(ROOT / "changes.diff", "".join(patches))
    write(ROOT / "versions.md", "# NotificationManager snapshots\n\n"
          "Counts are member declaration lines relative to the preceding platform. A deprecation "
          "changes one line in each direction. [Combined Git diff](changes.diff).\n\n"
          "| API | Changed lines |\n| --- | --- |\n" + "\n".join(rows) + "\n")


if __name__ == "__main__":
    main()
