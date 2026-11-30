"""Generate the notification coverage tracker from the SDK and the pinned AndroidX AAR."""

import argparse
from collections import Counter, defaultdict
from dataclasses import dataclass, replace
from fnmatch import fnmatchcase
from pathlib import Path
import re
import subprocess
import tempfile
import xml.etree.ElementTree as ET
import zipfile

from decisions import WORK, classify


ROOT = Path(__file__).resolve().parent
PLATFORM_ROOTS = {
    "android/app/" + name for name in (
        "Notification", "NotificationManager", "NotificationChannel", "NotificationChannelGroup",
        "PendingIntent", "Person", "RemoteInput", "AutomaticZenRule",
    )
}
COMPAT_ROOTS = {
    "androidx/core/app/" + name for name in (
        "NotificationCompat", "NotificationManagerCompat", "NotificationChannelCompat",
        "NotificationChannelGroupCompat", "PendingIntentCompat", "Person", "RemoteInput", "ServiceCompat",
        "NotificationBuilderWithBuilderAccessor", "NotificationCompatExtras", "NotificationCompatSideChannelService",
    )
}
SUPPORT_MEMBERS = {
    "android/Manifest$permission": {
        "ACCESS_NOTIFICATION_POLICY", "BIND_CONDITION_PROVIDER_SERVICE", "BIND_NOTIFICATION_LISTENER_SERVICE",
        "FOREGROUND_SERVICE*", "POST_NOTIFICATIONS", "POST_PROMOTED_NOTIFICATIONS", "USE_FULL_SCREEN_INTENT",
    },
    "android/app/Service": {
        "STOP_FOREGROUND_*", "getForegroundServiceType", "onTimeout", "startForeground", "stopForeground",
        "stopSelf", "stopSelfResult",
    },
    "android/content/Context": {
        "NOTIFICATION_SERVICE", "bindService", "startForegroundService", "startService", "stopService", "unbindService",
    },
    "android/content/pm/ServiceInfo": {"FOREGROUND_SERVICE_TYPE_*", "getForegroundServiceType"},
    "android/provider/Settings": {
        "ACTION_*NOTIFICATION*SETTINGS", "ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT", "ACTION_ZEN_MODE_PRIORITY_SETTINGS",
        "EXTRA_APP_PACKAGE", "EXTRA_CHANNEL_FILTER_LIST", "EXTRA_CHANNEL_ID", "EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME",
    },
}
MEMBER = re.compile(r"^  ((?:public|protected) .+?);\r?$", re.MULTILINE)
DESCRIPTOR = re.compile(r"^    descriptor: (.+)$", re.MULTILINE)
PARAMETER = re.compile(r"\[*(?:[ZBCSIJFD]|L[^;]+;)")
REQUIRES_API = re.compile(r"^        androidx\.annotation\.RequiresApi\(\s+(?:api|value)=(\d+)", re.MULTILINE)


@dataclass(frozen=True)
class Api:
    owner: str
    name: str
    signature: str
    kind: str
    arity: int | None = None
    key: str = ""
    since: str = ""
    deprecated: str = ""
    removed: str = ""


def selected(owner, roots):
    return owner.split("$", 1)[0] in roots or (
        roots == PLATFORM_ROOTS and (owner.startswith("android/service/notification/") or owner in SUPPORT_MEMBERS)
    )


def version(value):
    major, *minor = value.split(".")
    return int(major), int(minor[0]) if minor else 0


def android_level(value):
    return value.removesuffix(".0")


def parse_class(owner, output):
    header, body = output.split("\n{", 1)
    declarations, annotations = body.split("\n}", 1)
    class_flags = next(line for line in header.splitlines() if line.startswith("  flags:"))
    if "ACC_PUBLIC" not in class_flags or "ACC_SYNTHETIC" in class_flags:
        return None
    annotations = annotations.split("\nInnerClasses:", 1)[0]
    if re.search(r"^  +androidx\.annotation\.RestrictTo\(", annotations, re.MULTILINE):
        return None

    owner_java = owner.replace("/", ".")
    members = []
    matches = list(MEMBER.finditer(declarations))
    for index, match in enumerate(matches):
        end = matches[index + 1].start() if index + 1 < len(matches) else len(declarations)
        details = declarations[match.end():end]
        if re.search(r"flags:.*ACC_(?:SYNTHETIC|BRIDGE)", details):
            continue
        if re.search(r"^        androidx\.annotation\.RestrictTo\(", details, re.MULTILINE):
            continue
        desc = DESCRIPTOR.search(details).group(1).strip()
        declaration = match[1]
        prefix = declaration.split("(", 1)[0].split()
        if desc.startswith("("):
            constructor = prefix[-1] == owner_java
            name = "<init>" if constructor else prefix[-1]
            arity = len(PARAMETER.findall(desc.split(")", 1)[0]))
            key = name + desc
            kind = "constructor" if constructor else "method"
        else:
            name = declaration.split(" = ", 1)[0].split()[-1]
            arity = None
            key = name
            kind = "field"
        api_level = REQUIRES_API.search(details)
        members.append(Api(
            owner, name, shorten(declaration), kind, arity, key,
            since=api_level[1] if api_level else "",
            deprecated="yes" if "\n    Deprecated: true" in details else "",
        ))
    return members


def shorten(declaration):
    declaration = declaration.removeprefix("public ")
    for package in ("android.service.notification.", "android.graphics.drawable.", "androidx.core.graphics.drawable.",
                    "android.app.", "android.content.", "android.os.", "android.media.", "android.net.",
                    "android.graphics.", "androidx.core.app.", "java.lang.", "java.util."):
        declaration = declaration.replace(package, "")
    return declaration.replace("$", ".")


def read_classes(jar, roots, javap):
    with zipfile.ZipFile(jar) as archive:
        names = sorted(
            name.removesuffix(".class") for name in archive.namelist()
            if name.endswith(".class") and selected(name.removesuffix(".class"), roots)
        )
    classes = {}
    # Batches keep the javap command line within Windows' length limit.
    for index in range(0, len(names), 24):
        requested = names[index:index + 24]
        result = subprocess.run(
            [javap, "-protected", "-v", "-classpath", str(jar)]
            + [name.replace("/", ".") for name in requested],
            check=True, capture_output=True, encoding="utf-8",
        )
        class_outputs = re.split(r"(?m)^Classfile .+\n", result.stdout)[1:]
        if len(class_outputs) != len(requested):
            raise ValueError(f"Expected javap output for {len(requested)} classes")
        for owner, output in zip(requested, class_outputs, strict=True):
            declarations = parse_class(owner, output)
            if declarations is not None:
                classes[owner] = declarations
    # A nested helper beneath a restricted or package-private type is also internal.
    return {owner: members for owner, members in classes.items()
            if all("$".join(owner.split("$")[:index]) in classes
                   or owner in SUPPORT_MEMBERS
                   for index in range(1, len(owner.split("$"))))}


def platform_inventory(platform, level, javap):
    metadata = ET.parse(platform / "data/api-versions.xml").getroot()
    types = {node.attrib["name"]: node for node in metadata.iter("class")
             if selected(node.attrib["name"], PLATFORM_ROOTS)}
    classes = read_classes(platform / "android.jar", PLATFORM_ROOTS, javap)
    inventory = []
    for owner, methods in classes.items():
        node = types.get(owner)
        type_since = node.get("since", "1") if node is not None else ""
        inventory.append(Api(owner, owner, shorten(owner.replace("/", ".")), "type", since=type_since))
        history = {member.attrib["name"]: member for member in node
                   if member.tag in {"field", "method"}} if node is not None else {}
        for member in methods:
            if not include_member(owner, member.name):
                continue
            item = history.get(member.key)
            if item is not None:
                member = replace(member, since=item.get("since", type_since),
                                 deprecated=item.get("deprecated", member.deprecated))
            inventory.append(member)

    for owner, node in types.items():
        type_removed = node.get("removed", "")
        if type_removed and version(type_removed) <= version(level) and version(type_removed) > (21, 0):
            inventory.append(Api(owner, owner, shorten(owner.replace("/", ".")), "type",
                                 since=node.get("since", "1"), removed=type_removed))
        for item in node:
            removed = item.get("removed", type_removed)
            if item.tag in {"method", "field"} and removed and (21, 0) < version(removed) <= version(level):
                key = item.attrib["name"]
                name = key.split("(", 1)[0]
                if include_member(owner, name):
                    inventory.append(Api(owner, name, key, item.tag, key=key,
                                         since=item.get("since", node.get("since", "1")),
                                         deprecated=item.get("deprecated", ""), removed=removed))
    return inventory


def include_member(owner, member):
    patterns = SUPPORT_MEMBERS.get(owner)
    if patterns is None:
        return True
    return any(fnmatchcase(member, pattern) for pattern in patterns)


def compat_inventory(aar, javap):
    with tempfile.TemporaryDirectory() as tmp, zipfile.ZipFile(aar) as archive:
        jar = Path(tmp) / "classes.jar"
        jar.write_bytes(archive.read("classes.jar"))
        classes = read_classes(jar, COMPAT_ROOTS, javap)
    return [item for owner, members in classes.items()
            for item in [Api(owner, owner, shorten(owner.replace("/", ".")), "type"), *members]]


def write(path, lines):
    (ROOT / path).write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")


def render_inventory(filename, heading, note, members, compat=False):
    groups = defaultdict(list)
    for api in members:
        groups[api.owner].append(api)
    lines = [f"# {heading}", "", "[Coverage summary and priorities](README.md).", "", note, ""]
    counts = Counter()
    queue_counts = Counter()
    for owner, apis in sorted(groups.items()):
        qualified = owner.replace("/", ".").replace("$", ".")
        lines += [f"## {qualified}", "",
                  f"[API reference](https://developer.android.com/reference/{owner.replace('$', '.')}).", "",
                  f"| Declaration | {'Device annotation' if compat else 'Since'} | Coverage | Work | Notes |",
                  "| --- | --- | --- | --- | --- |"]
        for api in sorted(apis, key=lambda item: (item.kind != "type", item.name, item.signature)):
            status, detail, work = classify(api)
            timeline = android_level(api.since) if api.since else "—"
            if api.deprecated:
                deprecated = "deprecated" if api.deprecated == "yes" else f"deprecated {android_level(api.deprecated)}"
                timeline += f"; {deprecated}"
            if api.removed:
                timeline += f"; removed {android_level(api.removed)}"
            if work:
                item = WORK[work]
                queue = f"[{item.priority} · {item.effort}](README.md#{work})"
            else:
                queue = "—"
            signature = api.signature.replace("|", "\\|")
            lines.append(f"| `{signature}` | {timeline} | {status} | {queue} | {detail} |")
            counts[status] += 1
            if work:
                queue_counts[work] += 1
        lines.append("")
    write(filename, lines)
    return counts, queue_counts, len(groups)


def render_summary(level, core_version, platform_stats, compat_stats):
    surfaces = (("Platform", platform_stats), ("AndroidX", compat_stats))
    all_counts = platform_stats[0] + compat_stats[0]
    lines = [
        "# Toki notification API tracker", "",
        f"[Android SDK {level}](platform.md) · [AndroidX Core {core_version}](androidx.md) · [Toki public API](../public-api.md)", "",
        "Start with the work queue. Open either inventory to see the exact members, their coverage and the associated work item.",
        "", "## Coverage", "",
        "Use **tracked direct or partial** to follow Toki's API coverage. The tracked denominator excludes External and Reference entries. Interop and Pending entries remain in the denominator.",
        "",
        "| Surface | Direct (all entries) | Direct or partial (all entries) | Tracked entries | Tracked direct | Tracked direct or partial |",
        "| --- | ---: | ---: | ---: | ---: | ---: |",
    ]
    for name, counts in (("Platform", platform_stats[0]), ("AndroidX", compat_stats[0]), ("Total", all_counts)):
        total = sum(counts.values())
        tracked = total - counts["External"] - counts["Reference"]
        direct = counts["Implemented"]
        covered = direct + counts["Partial"]
        lines.append(
            f"| {name} | {coverage_percentage(direct, total)} | {coverage_percentage(covered, total)} | "
            f"{tracked:,} | {coverage_percentage(direct, tracked)} | {coverage_percentage(covered, tracked)} |"
        )
    lines += [
        "", "### Inventory counts", "",
        "| Surface | Types | Entries | Implemented | Partial | Interop | Pending | External | Reference |",
        "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]
    for name, (counts, _, types) in surfaces:
        statuses = ("Implemented", "Partial", "Interop", "Pending", "External", "Reference")
        cells = " | ".join(str(counts[status]) for status in statuses)
        lines.append(f"| {name} | {types} | {sum(counts.values())} | {cells} |")
    lines += [
        "",
        "Counts include types, declared members and historical SDK entries. Framework and AndroidX rows can describe the same capability.",
        "",
        "- **Implemented** means the operation has a Toki entry point or model property.",
        "- **Partial** means Toki covers part of the signature's behavior or exposes it indirectly.",
        "- **Interop** means callers can use the existing Android or AndroidX types and Toki's native submission or conversion APIs.",
        "- **Pending** identifies a missing publisher or settings operation.",
        "- **External** identifies an integration that uses a separate Android component, authority or platform API.",
        "- **Reference** covers constants, deprecated or removed signatures and object infrastructure.",
        "", "## Work queue", "",
        "P1 is the next iteration, P2 follows and P3 covers specialized integrations. S is a small mapping or query, M is a focused compatibility and sample pass, and L needs a separate contract or lifecycle tests.",
        "",
    ]
    platform_queue = platform_stats[1]
    compat_queue = compat_stats[1]
    for key, work in sorted(WORK.items(), key=lambda item: item[1].priority):
        lines += [f'<a id="{key}"></a>', f"### {work.title}", "",
                  f"**{work.priority} · {work.effort}** · {platform_queue[key]} platform entries · {compat_queue[key]} AndroidX entries", "",
                  work.scope, ""]
    lines += [
        "## Maintenance", "",
        "Update `decisions.py` when a Toki API lands or a priority changes, then regenerate the tables. Run the generator with Python 3.10+ and a JDK. Supply the installed platform directory and the pinned Core AAR from Gradle's cache.",
        "",
        "```text",
        f'python generate.py "/path/to/platforms/android-{level}" "/path/to/core-{core_version}.aar" --javap "/path/to/javap"',
        "```",
        "",
        "The [SDK index](../sdk-index.md) groups declarations by introduction level. The [version snapshots](../notification-manager/README.md) provide exact per-version manager diffs.",
    ]
    write("README.md", lines)


def coverage_percentage(numerator, denominator):
    return f"{numerator / denominator:.1%}" if denominator else "—"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("platform", type=Path)
    parser.add_argument("core", type=Path, help="Path to the pinned androidx.core AAR")
    parser.add_argument("--javap", default="javap")
    args = parser.parse_args()
    level = args.platform.name.removeprefix("android-")
    core_version = args.core.stem.removeprefix("core-")
    platform = render_inventory(
        "platform.md", f"Android SDK {level} notification inventory",
        "Public and protected declarations in the Android SDK notification families, including nested types. "
        "Permissions, Settings, Context and service classes include only notification-related members. "
        "The history covers API 21 onward and includes members introduced before 21 that were still available then. "
        "SDK metadata supplies introduction and removal levels. A dash means the public stub declares "
        "the member and the history has no matching record, for example for an override.",
        platform_inventory(args.platform, level, args.javap),
    )
    compat = render_inventory(
        "androidx.md", f"AndroidX Core {core_version} notification inventory",
        "Public and protected declarations in the pinned Core AAR. Restricted and synthetic declarations "
        "are excluded. Device annotations list explicit member-level RequiresApi entries. The "
        "implementation and reference describe device fallback behavior.",
        compat_inventory(args.core, args.javap), compat=True,
    )
    render_summary(level, core_version, platform, compat)
    print(f"Platform: {platform[2]} types, {sum(platform[0].values())} entries")
    print(f"AndroidX: {compat[2]} types, {sum(compat[0].values())} entries")


if __name__ == "__main__":
    main()
