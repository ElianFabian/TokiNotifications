# NotificationManager across Android releases

Open the [version index](versions.md) for one public API snapshot per platform from API 1 through 37.2. The [combined Git diff](changes.diff) contains the changes between consecutive releases, in order. Identical releases have separate, byte-identical snapshots and an **Unchanged** row in the index. Toki's supported range begins at [API 21](snapshots/api-21.txt).

From this directory, compare any two releases directly. Git returns exit code 1 when it finds differences.

```sh
git diff --no-index -- snapshots/api-25.txt snapshots/api-26.txt
```

## What the differences mean for Toki

The [API 36 member audit](api-36-coverage.md) maps every public manager method to its current Toki entry point or gap. It also covers intent actions, extras, policy fields and examples of source-only APIs.

| Area | Platform evidence | Current Toki coverage and design implication |
| --- | --- | --- |
| Posting and cancellation | API 1 supplies integer IDs and app-wide cancellation. API 5 adds tagged identities. API 23 adds active entry enumeration. | Toki addresses individual entries by string key or exact native tag and ID. Apps can reconcile several notifications using `activeNotifications()`. An app-wide cancellation operation would also affect entries posted outside Toki. |
| Channels and groups | API 26 adds individual and batch creation, listing and deletion. API 28 adds lookup of a single group. API 30 adds lookup by parent channel and conversation ID. | Toki registers individual channels and groups and reads both from a catalog. Batch registration remains available through Android. Deleting a channel affects all notifications using it and merits a separately named operation. |
| Posting and presentation capabilities | API 24 exposes app enablement and importance, API 29 adds paused state, API 31 exposes bubble preferences, API 34 adds full-screen intent access and API 36 adds promotion eligibility. | Toki diagnoses ordinary posting blocks. Full-screen intent access and promotion are good candidates for independent queries because a notification can still be posted when either capability is unavailable. |
| Delegation | API 29 adds delegate configuration, permission checks and posting as another package. API 30 adds cancellation as another package. | The existing native key addresses this app's entries. A delegation API would also need the source package and authorization. |
| Interruption policy and listeners | API 23 introduces policy access and interruption filters, API 24 adds automatic Zen rules, and later releases extend rule state, listener access and policy fields. | These APIs serve apps that manage interruption policy or integrate with notification listeners. They have separate permissions and user-facing settings. |

The latest added method in this inventory is `canPostPromotedNotifications()` in API 36. The snapshots for 36, 36.1, 37, 37.1 and 37.2 match. Platform behavior and target-SDK rules can change while these signatures stay the same. [Android NotificationManager reference](https://developer.android.com/reference/android/app/NotificationManager)

## Sources and reproduction

The generator uses the public Android SDK Platform 37.2 revision 2. It selects members of `android.app.NotificationManager` and its nested `Policy` class using the introduction, deprecation and removal levels from `data/api-versions.xml`. It renders Java declarations, generic types and constant values from the same platform's public `android.jar`. The Policy snapshot includes its Object and Parcelable overrides. Each document uses the same declaration order so unrelated lines stay in place.

These are reconstructed member histories. Generic types and constant values come from the reference jar. Historical nullability, permission annotations, changes to parameter names and permission or behavioral requirements are outside this comparison. The public declarations and constant values were also checked directly against the installed platform jars for 21, 32, 34, 35, 36, 36.1, 37.0, 37.1 and 37.2. [Android SDK platforms](https://developer.android.com/tools/releases/platforms), [NotificationManager.Policy reference](https://developer.android.com/reference/android/app/NotificationManager.Policy)

Run with Python 3.10+, Git and the JDK's `javap` on PATH, from this directory.

```sh
python generate.py "$ANDROID_HOME/platforms/android-37.2"
```
