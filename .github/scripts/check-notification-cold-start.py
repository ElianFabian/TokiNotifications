"""Exercise the sample's shade targets across real app process death on an emulator."""

import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from uuid import uuid4


APP = sys.argv[1] if len(sys.argv) > 1 else "com.elianfabian.toki.sample"
MAIN_ACTIVITY = "com.elianfabian.toki.sample.MainActivity"
UI_DUMP = "/data/local/tmp/toki-cold-start.xml"


def shell(*args, check=True):
    result = subprocess.run(
        ["adb", "shell", *args], capture_output=True, text=True, timeout=20, check=check
    )
    return result.stdout.strip()


def wait_for(description, probe):
    deadline = time.monotonic() + 30
    while time.monotonic() < deadline:
        result = probe()
        if isinstance(result, ET.Element) or result:
            return result
        time.sleep(0.25)
    raise AssertionError(f"Timed out waiting for {description}")


def nodes():
    shell("rm", "-f", UI_DUMP)
    shell("uiautomator", "dump", UI_DUMP, check=False)
    try:
        return list(ET.fromstring(shell("cat", UI_DUMP, check=False)).iter("node"))
    except ET.ParseError:
        return []


def find_node(predicate):
    return next((node for node in nodes() if predicate(node.attrib)), None)


def tap(description, predicate):
    node = wait_for(description, lambda: find_node(predicate))
    left, top, right, bottom = map(int, re.findall(r"\d+", node.attrib["bounds"]))
    shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))


def tap_text(text):
    tap(text, lambda attributes: attributes.get("text") == text)


def process_id():
    return shell("pidof", APP, check=False)


def open_chat_notification_with_app_stopped():
    shell("cmd", "statusbar", "collapse")
    # Start on the default chat even when another test left a restored task.
    shell("am", "start", "-W", "-f", "0x10008000", "-n", f"{APP}/{MAIN_ACTIVITY}")
    tap_text("Post / update Ada")
    wait_for("Chat Ada to be posted", lambda: "chat/Ada" in shell("dumpsys", "notification"))
    previous_pid = wait_for("the sample process", process_id)
    shell("input", "keyevent", "KEYCODE_HOME")

    def kill_background_process():
        shell("am", "kill", APP)
        return not process_id()

    wait_for(f"process {previous_pid} to exit", kill_background_process)
    shell("cmd", "statusbar", "expand-notifications")


def event_history():
    return shell("run-as", APP, "cat", "shared_prefs/sample.xml", check=False)


def detail_activity_is_open():
    activities = shell("dumpsys", "activity", "activities")
    return any("topResumedActivity" in line and f"{APP}/" in line and "DetailActivity" in line
               for line in activities.splitlines())


def main():
    shell("pm", "grant", APP, "android.permission.POST_NOTIFICATIONS")
    shell("input", "keyevent", "82")
    try:
        open_chat_notification_with_app_stopped()
        tap_text("Chat Ada")
        wait_for("DetailActivity to open from the notification", detail_activity_is_open)
        print("Notification tap opened DetailActivity after process death.", flush=True)

        previous_history = event_history()
        open_chat_notification_with_app_stopped()
        tap_text("Mark read")
        wait_for(
            "the command handler to mark Ada read",
            lambda: "Marked Ada as read" in event_history()
            and event_history() != previous_history,
        )
        print("Typed command reached ChatActionHandler after process death.", flush=True)

        open_chat_notification_with_app_stopped()
        tap_text("Reply")
        wait_for("inline reply field", lambda: find_node(
            lambda attributes: attributes.get("class") == "android.widget.EditText"
        ))
        if process_id():
            raise AssertionError("The app was running before the inline reply was submitted")

        reply = "TokiCold" + uuid4().hex[:8]
        shell("input", "text", reply)
        tap("Send reply", lambda attributes: attributes.get("resource-id", "").endswith(":id/remote_input_send"))
        wait_for("the manifest receiver to record the reply", lambda: f"Reply to Ada: {reply}" in event_history())
        print("Inline reply reached ChatActionHandler after process death.", flush=True)
    finally:
        shell("cmd", "statusbar", "collapse", check=False)


if __name__ == "__main__":
    main()
