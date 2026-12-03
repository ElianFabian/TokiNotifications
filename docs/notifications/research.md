# Android notifications from API 21 through 37.2

**TokiNotifications design study · November 26, 2026**

Android treats a conversation with ten messages, a group of ten notifications, and a Bluetooth service with an ongoing notification differently. A conversation has a history, a group has a summary and children, and a service has a lifecycle. A small Kotlin API can give each case an appropriate operation while sharing notification construction across all three.

The [NotificationManager snapshots and diffs](notification-manager/README.md) compare each platform release from API 1 through 37.2. The [SDK index](sdk-index.md) lists signatures, overloads, introduction levels and removals from the installed 37.1 SDK, including APIs already available at level 21. The [API proposal](api-proposal.md) applies these findings to chat and Bluetooth examples. The examples are designs for discussion. Message animations and service interactions still need device testing.

## Active notification reads on Android 6.0

The API 23 emulator intermittently threw a `NullPointerException` from `NotificationManager.getActiveNotifications()` while the benchmark was cancelling notifications. The exception identified a null `ParceledListSlice` returned from the system. The Marshmallow client calls `getList()` on that result without a null check. [Android 6.0.1 client source](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-6.0.1_r81/core/java/android/app/NotificationManager.java#L628).

The Marshmallow service reads the list size before locking the list, then uses that size to iterate under the lock. A cancellation between those steps can make the saved bound too large. In the API 23 recovery benchmark, every client failure was preceded by a Binder error from `system_server`. The service threw `IndexOutOfBoundsException` from the list access in `getAppActiveNotifications()`. Android 7.0 reads the iteration bound under the lock. [Android 6.0.1 service source](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-6.0.1_r1/services/core/java/com/android/server/notification/NotificationManagerService.java#L1183), [Android 7.0 service source](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-7.0.0_r1/services/core/java/com/android/server/notification/NotificationManagerService.java#L1385).

Toki retries once for this specific API 23 exception. If both attempts fail, a direct query returns `TemporarilyUnavailable` and the flow skips the failed snapshot.

The Android 9 client still dereferences the result directly. Android 10 checks for null and returns an empty array in that case. [Android 9 client source](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-9.0.0_r1/core/java/android/app/NotificationManager.java), [Android 10 client source](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-10.0.0_r1/core/java/android/app/NotificationManager.java#L1851).

### Recovery benchmark

`ActiveNotificationRecoveryTest` calls the framework directly to measure failures before Toki catches them. It records monotonic timestamps around the cancellation command and every read, along with the number of target entries still visible. The test balances four first-retry delays in shuffled order. It also runs an idle control.

On the API 23 emulator, the initial read failed in 50 of 600 cancellation trials. It failed 18 times after cancelling a batch of 12, 18 times after updating and cancelling a single entry, and 14 times after posting and immediately cancelling. The 200 idle reads succeeded. Each failed read began 11–68 µs after the cancellation calls returned.

The API 24 control ran the same 600 cancellation trials and 200 idle trials. All 1,373 reads succeeded, including follow-up reads. The emulator's enqueue limit was raised for this control because the default limit discarded seed notifications in the first run. The original setting was restored after the run.

| Requested first-retry delay | Successful snapshots after an initial failure on API 23 |
| ---: | ---: |
| 0 ms | 12 / 12 |
| 5 ms | 12 / 12 |
| 10 ms | 9 / 9 |
| 25 ms | 17 / 17 |

The immediate retries started 12–76 µs after the failed read ended. One of those retries returned a valid list while three target entries were still present. A later read confirmed their removal. Keep Toki's immediate retry for this exception and the existing follow-up reads for state changes. The measured trials showed no benefit from adding a delay to the retry.

With the debug app and its test APK installed, use the following command on a dedicated API 23 or API 24 emulator. The API 24 default rate limit can discard seed notifications. For the control run, record the existing value of `adb shell settings get global max_notification_enqueue_rate`, set it to `10000` with `adb shell settings put global max_notification_enqueue_rate 10000`, then restore the recorded value and restart the emulator. If the setting was absent, remove the override with `adb shell settings delete global max_notification_enqueue_rate` before restarting. [Android 7.0 rate-limit configuration](https://raw.githubusercontent.com/aosp-mirror/platform_frameworks_base/android-7.0.0_r1/services/core/java/com/android/server/notification/NotificationManagerService.java#L758).

```sh
adb shell am instrument -w \
  -e class com.elianfabian.toki.sample.ActiveNotificationRecoveryTest \
  -e tokiRecovery true -e tokiRecoveryTrials 200 \
  com.elianfabian.toki.sample.test/androidx.test.runner.AndroidJUnitRunner
adb exec-out run-as com.elianfabian.toki.sample cat files/toki-active-recovery.csv
```

Capture the main and system log buffers during the run. `TokiRecovery` marks failed client reads and `JavaBinder` reports the service exception.

#### Time before the first read

To sweep the wait before the first read, run the same command with `-e tokiRecoveryTrials 600 -e tokiRecoveryFirstReadMs 0,1,2,5,10,25` in place of `-e tokiRecoveryTrials 200`. The test balances first-read and retry delays in shuffled order. The CSV records the requested delay and the actual time from the last cancellation call returning to the first framework read. Count a framework exception separately from a successful read that still contains a cancelled entry.

On the API 23 Google APIs x86_64 emulator, each delay had 300 cancellation trials, split evenly among the three cancellation scenarios. All 600 idle first reads succeeded.

| Requested wait before first read | Framework errors | Valid reads with entries still present | Valid reads with all targets absent |
| ---: | ---: | ---: | ---: |
| 0 ms | 31 | 83 | 186 |
| 1 ms | 3 | 6 | 291 |
| 2 ms | 1 | 5 | 294 |
| 5 ms | 0 | 0 | 300 |
| 10 ms | 0 | 1 | 299 |
| 25 ms | 0 | 0 | 300 |

With a nonzero wait, the exceptions occurred only after cancelling batches of 12. The failure in the 2 ms group began 2.384 ms after the last cancellation call returned. Zero failures in 300 trials leaves a one-sided 95% upper bound of about 1% under an independent-trials model. These measurements cover one system image and the tested workloads. An absent entry in one read records that snapshot only.

A second run set `tokiRecoveryBatchSize` to `40`, used `tokiRecoveryTrials 360` and tested `tokiRecoveryFirstReadMs 5,10,25`. The table combines the first reads for the batch, immediate post/cancel and update/cancel scenarios. Each delay had 120 trials per scenario.

| Requested wait before first read | Framework errors | Valid reads with entries still present | Valid reads with all targets absent |
| ---: | ---: | ---: | ---: |
| 5 ms | 31 | 29 | 300 |
| 10 ms | 19 | 17 | 324 |
| 25 ms | 2 | 3 | 355 |

With the larger batches, some follow-up reads also failed. The latest failed read began 35.770 ms after the last cancellation call returned. An immediate first retry recovered 11 of 14 failed requests in this run. The temporary unavailability result is useful under this workload, even though all immediate retries recovered in the original run.

A third run targeted the two scenarios that failed at 25 ms. Use `-e tokiRecoveryTrials 240 -e tokiRecoveryFirstReadMs 25,50,100,250 -e tokiRecoveryBatchSize 40 -e tokiRecoveryScenarios CancelBatch,PostThenCancel` to reproduce it. Each delay had 60 trials per scenario.

| Requested wait before first read | Framework errors | Valid reads with entries still present | Valid reads with all targets absent |
| ---: | ---: | ---: | ---: |
| 25 ms | 1 | 0 | 119 |
| 50 ms | 0 | 0 | 120 |
| 100 ms | 0 | 0 | 120 |
| 250 ms | 0 | 0 | 120 |

50 ms was the shortest wait with clean first reads in both stressed scenarios. With 120 observations, the one-sided 95% upper bound is about 2.5% under an independent-trials model. Android 6.0 reads from a shared system list, which can still change after the app's own cancellation settles. Keep the API 23 retry and the existing 250 ms first follow-up. Reducing the follow-up to 50 ms would need more trials under varied conditions, ideally on physical Android 6.0 devices.

#### First reads at 250 ms with concurrent notifications

Use the same instrumentation command with `-e tokiRecoveryTrials 252 -e tokiRecoveryFirstReadMs 250 -e tokiRecoveryBatchSize 40 -e tokiRecoveryScenarios CancelBatch,PostThenCancel,UpdateThenCancel -e tokiRecoveryBackgroundMs 17`. The background worker alternates between posting and cancelling two separate tags using the test app's own package. Each cycle waits 17 ms after completing its previous pair of framework calls. This introduces unrelated writes to Android's notification list while the benchmark waits or reads. The CSV counts remaining entries only for the cancellation under test.

The API 23 emulator completed 756 cancellation trials while the worker ran 12,148 cycles. The first reads started between 250.160 and 253.875 ms after the cancellation calls returned.

| Scenario | First-read exceptions | Valid reads with entries still present | Valid reads with all targets absent |
| --- | ---: | ---: | ---: |
| Cancel 40 entries | 0 | 0 | 252 |
| Post then cancel | 1 | 0 | 251 |
| Update then cancel | 0 | 0 | 252 |

The failed read started 250.262 ms after cancellation. `logcat` showed the same out-of-bounds list access in `system_server`. The immediate retry started 52 µs after the failed call returned and reported the target absent. This workload reproduced the exception after 250 ms, so the interval remains a follow-up delay. The retry still covers failures at that point. The run did not identify which notification removed from the shared list caused the overlap.

#### First reads at 500 ms with concurrent notifications

The same configuration with `tokiRecoveryFirstReadMs 500` completed another 756 trials. The background worker ran 22,372 cycles. There were two first-read exceptions, one after updating and cancelling and one after cancelling 40 entries. Both coincided with the same out-of-bounds access in `system_server`. The reads began 500.506 and 500.273 ms after the cancellation calls. Both first retries returned a valid list with all target entries absent. The other 754 first reads also showed all targets absent. Both waits reproduced the exception under concurrent activity, so there is no evidence here for increasing the first follow-up to 500 ms.

#### Notification count before the failure

The cumulative number of foreground `notify()` calls can be reconstructed from the earlier CSVs. A batch contributes one call per tag and an update followed by cancellation contributes two calls for the same tag. The first failure in the immediate-read baseline occurred after 61 foreground calls across 57 distinct targets. Under concurrent activity, the failures at 250 ms and 500 ms occurred after 1,205, 3,185 and 5,673 foreground calls respectively. Those earlier runs recorded the background cycle total only at the end.

The benchmark now records `scenario_notify_calls` and `background_cycles_at_read` for each read. These count completed calls and background cycles separately. The counts measure activity sent to Android, while the snapshot measures what Android accepted and kept visible to the app.

A 192-trial verification run with mixed 0 and 25 ms waits recorded its first failure on read 33, after 473 foreground `notify()` calls and 112 completed background cycles. The new foreground counter matched the totals reconstructed from the scenario sequence. Taken together, the runs show failures both before 100 calls and after thousands, with timing and concurrent activity varying between runs.

#### Time before a third read

Use the instrumentation command with `-e tokiRecoveryTrials 400 -e tokiRecoveryFirstReadMs 0,1 -e tokiRecoveryBatchSize 40 -e tokiRecoveryScenarios CancelBatch -e tokiRecoveryBackgroundMs 17 -e tokiRecoveryThirdReadMs 10,25,50,250`. This profile fixes the first retry at 0 ms. Only trials in which both the initial read and that retry throw the known framework exception use the assigned third-read wait. The wait starts after the second failed read. A valid third snapshot and confirmation that all cancelled tags are absent are measured separately. Trials where Android cannot prepare all 40 notifications within the setup deadline are recorded separately.

The 17 ms background profile yielded 83 double failures across 998 prepared trials. The long run contributed 598 prepared trials and was stopped after repeated setup timeouts. Its 167 setup timeouts are excluded. The 400-trial repeat from a fresh emulator boot completed without setup timeouts. A separate 5 ms background pilot ended on a setup timeout and is excluded from the comparison.

| Wait after the second failure | Third reads with a valid snapshot | Third reads with all targets absent |
| ---: | ---: | ---: |
| 10 ms | 13 / 18 | 6 / 18 |
| 25 ms | 25 / 26 | 20 / 26 |
| 50 ms | 18 / 19 | 18 / 19 |
| 250 ms | 20 / 20 | 20 / 20 |

25 ms is a candidate for an early follow-up when the goal is to recover a valid snapshot quickly. The 50 ms wait more often reflected the completed cancellation in the third read. The 250 ms follow-up recovered all observed double failures in these runs. The production follow-up and immediate retry were left as they were.

#### Early follow-up with a 250 ms check

The policy comparison makes one immediate retry whenever the initial read fails. After two exceptions, it either reads at 250 ms or also reads at 25 or 50 ms. All times are relative to the second failed read. The 250 ms check runs even after a successful early read. Each emulator boot uses a different seed and interleaves all three policies.

Build the [separate-package background worker](../../sample/benchmark/notification-churn/build.ps1) with PowerShell 7, JDK 17 or newer, Android Build Tools 36.0.0, the API 36 platform and an Android debug keystore. Install it on the dedicated API 23 or API 24 emulator, then run one comparison round with the sample and its test APK already installed.

```sh
adb install -r notification-churn.apk
adb shell am startservice -n com.elianfabian.toki.benchmark.churn/.NotificationChurnService --ei interval_ms 17
adb shell am instrument -w \
  -e class com.elianfabian.toki.sample.ActiveNotificationRecoveryTest \
  -e tokiRecovery true -e tokiRecoveryTrials 480 -e tokiRecoveryFirstReadMs 0,1 \
  -e tokiRecoveryBatchSize 40 -e tokiRecoveryScenarios CancelBatch \
  -e tokiRecoveryComparePolicies true -e tokiRecoveryThirdReadMs 25,50,250 \
  -e tokiRecoverySeed 101 \
  com.elianfabian.toki.sample.test/androidx.test.runner.AndroidJUnitRunner
adb exec-out run-as com.elianfabian.toki.sample cat files/toki-active-recovery.csv
adb shell am stopservice -n com.elianfabian.toki.benchmark.churn/.NotificationChurnService
```

Six boots of the API 23 emulator ran 2,880 prepared trials with no setup timeouts. The background app completed 7,762 publish-and-cancel cycles. The comparison below uses the 377 trials in which the initial read and the immediate retry both failed.

| First follow-up | Valid first follow-ups | All cancelled targets absent at first follow-up | Absence confirmed by either follow-up | Median time to confirm absence |
| ---: | ---: | ---: | ---: | ---: |
| 25 ms | 105 / 113 | 99 / 113 | 113 / 113 | 25.86 ms |
| 50 ms | 124 / 125 | 120 / 125 | 125 / 125 | 50.59 ms |
| 250 ms | 138 / 139 | 138 / 139 | 138 / 139 | 250.50 ms |

Each early policy had one framework exception at the subsequent 250 ms check. The early read had already confirmed the cancellation in both cases. With the control, the exception at 250 ms left one cancellation unconfirmed in the observation window. Every successful 250 ms snapshot after a successful early confirmation still showed the targets as absent. The early policies used one additional framework call per double failure. The 25 ms policy confirmed absence sooner in the median trial, while the 50 ms policy did so more often at its first follow-up.

The 450-trial API 23 control without background activity used single entries and batches of 12. It recorded 22 initial exceptions and no double failures. In a separate idle run, the sample app made 600 initial reads without publishing or cancelling any notifications itself. Two reads failed while the separate-package worker was active, and both immediate retries succeeded. The server logs in both cases show the same out-of-bounds list access. A read can encounter this race independently of any recent cancellation in the calling app.

The API 24 control used the same batch size and the separate-package worker. It completed 177 first reads without exceptions. Three additional trials hit the setup deadline. The emulator's enqueue limit was temporarily raised for this control and the prior setting was restored afterward.

#### Independent replication of the 50 and 250 ms policy

Use the preceding command with `tokiRecoveryThirdReadMs 50` and a fresh seed for each boot. The replication uses batches of 40, a 17 ms separate-package worker, 480 trials per boot and one emulator at a time. The trial was extended from the first 300 to the first 500 double failures in boot and trial order using the same APKs and settings. An absent target list at the 250 ms check confirms recovery. A valid 50 ms snapshot also confirms recovery if the 250 ms check throws the known framework exception. A later valid snapshot with targets present would leave the case unconfirmed.

Eight boots produced 3,840 prepared trials and 504 double failures. All of the first 500 double failures met the preselected recovery criterion. The 50 ms read confirmed cancellation in 476 cases. Seventeen reads threw the framework exception and seven returned a valid list with targets still present. The 250 ms check confirmed cancellation in all 24 of those cases. It threw in three other cases whose cancellation the earlier read had already confirmed. Every valid 250 ms snapshot showed all targets as absent.

Median time from the second failure to confirmed absence was 50.64 ms. The 95th percentile was 87.26 ms. The result meets the 500-case acceptance criterion on this emulator under the tested workload. The exceptions observed at both checkpoints show why the two reads complement each other.

The production flow makes one extra framework read after 50 ms when the initial read and its immediate retry both encounter the Android 6.0 exception. The 250 ms check is measured from the end of the failed retry. It still runs after a valid early snapshot because Android may be applying the cancellation. A new revision cancels the checks scheduled for the previous revision.

## Queued progress updates

The opt-in latency benchmark compares four back-to-back progress updates to one or four previously posted notification keys. Each scenario uses the same content and keys for `post()` and `enqueue()`. Trial order alternates, each trial waits 750 ms after the initial entries become queryable, and cleanup is followed by 2.5 s of cooldown.

With the debug app and its test APK installed, use the app's package and instrumentation runner for this profile:

```sh
adb shell am instrument -w \
  -e class com.elianfabian.toki.sample.ActiveNotificationLatencyTest \
  -e tokiLatency true -e tokiIterations 16 -e tokiSetupMs 750 \
  -e tokiTrialCooldownMs 2500 -e tokiPollMs 25 -e tokiQueueFinalProgress 80 \
  -e tokiScenarios PostProgressBurst,EnqueueProgressBurst,PostProgressBatch4,EnqueueProgressBatch4 \
  com.elianfabian.toki.sample.test/androidx.test.runner.AndroidJUnitRunner
adb exec-out run-as com.elianfabian.toki.sample cat files/toki-active-latency.csv
```

Confirmation requires the title marker for the final revision on every target in Android's active list within five seconds after submission returns. Latency runs from the start of submission to the first matching read, with a 25 ms polling interval. Toki can intentionally replace intermediate queued updates. The benchmark only measures visibility in the active list.

On API 21 and 22, run the debug app on a dedicated test emulator. Enable `com.elianfabian.toki.sample.LatencyNotificationListener` for the installed package, grant it notification access, and pass `-e tokiLegacyListener true`. The listener provides an active list on these versions. API 23 and newer query the publisher's active list through Toki. [Android notification listener](https://developer.android.com/reference/android/service/notification/NotificationListenerService#getActiveNotifications())

The 80% profile exercises updates while work is still in progress. A separate 100% control exercises completion, which the AOSP rate check exempts when deciding whether to shed an update. [AOSP notification rate check](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/main/services/core/java/com/android/server/notification/NotificationManagerService.java#8680)

### Physical devices

The Pixel 8 Pro (API 37.1) reached 100% in all 16 measured trials for each scenario. With one key, the median was 87 ms for `post()` and 48 ms for `enqueue()`. With four keys, it was 140 ms and 1,502 ms respectively. The notification service still logged shedding during direct four-key bursts, even though every trial reached its completion marker.

The 80% profile used the same workload on the Pixel 8 Pro and a Realme RMX2001 (API 30). Median latency includes only trials that reached the marker. All trials completed setup.

| Device | Keys per trial | `post()` | `enqueue()` |
| --- | --- | --- | --- |
| Pixel 8 Pro (API 37.1) | 1 | 16/16, median 80 ms, max 97 ms | 16/16, median 41 ms, max 430 ms |
| Pixel 8 Pro (API 37.1) | 4 | 0/16 within five seconds | 16/16, median 1,497 ms, max 1,512 ms |
| Realme RMX2001 (API 30) | 1 | 16/16, median 37 ms, max 42 ms | 16/16, median 391 ms, max 399 ms |
| Realme RMX2001 (API 30) | 4 | 16/16, median 123 ms, max 138 ms | 16/16, median 1,461 ms, max 1,472 ms |

The four-key result requires every key in the trial to show the final marker. On the Pixel, the notification service logged shedding during direct four-key bursts in the 80% profile. Direct bursts reached the marker for every key on the Realme. The queue spaces publications from the same Toki instance by 350 ms and can publish more than one revision of a key if another revision arrives after its first publication. The two devices also run different Android versions, so the benchmark cannot isolate the cause of the difference.

### Emulators

The emulator profile uses the same workload and 16 measured trials per scenario, plus one warm-up. Each cell shows the number of trials that reached the 80% marker and the median latency of those trials. The four-key cases require all four keys to reach the marker. Times depend on the emulator image, host load and AVD configuration.

| API | 1 key, `post()` | 1 key, `enqueue()` | 4 keys, `post()` | 4 keys, `enqueue()` |
| --- | --- | --- | --- | --- |
| 21 | 16/16 (35 ms) | 16/16 (41 ms) | 16/16 (64 ms) | 16/16 (1,095 ms) |
| 22 | 16/16 (20 ms) | 16/16 (32 ms) | 16/16 (65 ms) | 16/16 (1,085 ms) |
| 23 | 16/16 (16 ms) | 16/16 (29 ms) | 16/16 (63 ms) | 16/16 (1,093 ms) |
| 24 | 16/16 (36 ms) | 16/16 (29 ms) | 16/16 (84 ms) | 16/16 (1,438 ms) |
| 25 | 16/16 (32 ms) | 16/16 (32 ms) | 2/16 (88 ms) | 16/16 (1,117 ms) |
| 26 | 16/16 (49 ms) | 16/16 (32 ms) | 9/16 (176 ms) | 16/16 (1,440 ms) |
| 27 | 16/16 (41 ms) | 16/16 (34 ms) | 4/16 (88 ms) | 16/16 (1,397 ms) |
| 28 | 16/16 (7 ms) | 16/16 (32 ms) | 16/16 (33 ms) | 16/16 (1,300 ms) |
| 29 | 16/16 (13 ms) | 16/16 (85 ms) | 16/16 (60 ms) | 16/16 (1,297 ms) |
| 30 | 16/16 (23 ms) | 16/16 (41 ms) | 16/16 (89 ms) | 16/16 (1,213 ms) |
| 31 | 16/16 (57 ms) | 16/16 (39 ms) | 3/16 (153 ms) | 16/16 (1,320 ms) |
| 32 | 16/16 (56 ms) | 16/16 (37 ms) | 0/16 | 16/16 (1,143 ms) |
| 33 | 16/16 (59 ms) | 16/16 (48 ms) | 16/16 (212 ms) | 16/16 (1,152 ms) |
| 34 | 16/16 (9 ms) | 16/16 (372 ms) | 16/16 (31 ms) | 16/16 (1,432 ms) |
| 35 | 16/16 (30 ms) | 16/16 (60 ms) | 1/16 (3,630 ms) | 15/16 (1,086 ms) |
| 36.0 | 16/16 (21 ms) | 16/16 (49 ms) | 0/16 | 16/16 (1,436 ms) |
| 36.1 | 16/16 (26 ms) | 16/16 (44 ms) | 0/16 | 16/16 (1,422 ms) |
| 37.0 | 16/16 (72 ms) | 16/16 (40 ms) | 0/16 | 16/16 (1,321 ms) |
| 37.1 | 16/16 (42 ms) | 16/16 (32 ms) | 0/16 | 16/16 (1,324 ms) |

Across the 19 emulator images, both methods confirmed 304/304 one-key trials. With four keys, `enqueue()` confirmed 303/304 and `post()` confirmed 163/304. The four-key queue medians ranged from 1.09 to 1.44 seconds. Android logged shedding in some direct bursts, including API 33, where every measured final update still became visible.

One four-key `enqueue()` trial timed out on API 35. The observer completed 19 reads and spent 1.48 seconds inside those reads. The host was under memory pressure and the notification service log contained no shedding entry for that queued trial. A second run with more memory available confirmed 16/16 four-key trials with `enqueue()` (median 1.42 seconds) and 0/16 with `post()`. The second run is separate from the totals and leaves the original timeout unexplained.

### API 35 timeout investigation

Run the four-key queue scenario on one API 35 emulator at a time. Use the same progress revisions, 750 ms after setup, 2.5 seconds of cooldown and a 25 ms polling interval. The 500-trial profile uses five blocks of 100 measured trials, with one warm-up per block. Repeat the command above with `-e tokiIterations 100 -e tokiScenarios EnqueueProgressBatch4 -e tokiDiagnoseTimeouts true` and export the CSV after each block.

The CSV records the longest active-list read and the longest interval between reads. At five seconds, a timeout captures the title of each active entry and leaves the entries in place for up to another ten seconds. A later sighting and the final snapshot help distinguish late visibility from a revision that stays missing throughout the window. Neither outcome alone establishes that Android rejected a publication. Compare the rows against the notification service's rate-limit log and Toki's publication errors.

For a control, run a separate block with `-e tokiMainThreadDelayMs 2000` or `-e tokiMainThreadDelayMs 5000`. These profiles insert a known pause on the app's main thread just before calling `enqueue()`. They test the effect of main-thread scheduling on the deadline.

On one API 35 Google Play emulator, all 500 four-key trials reached the 80% marker within five seconds. The median was 1.418 s, the 95th percentile was 1.455 s, the 99th percentile was 1.667 s and the maximum was 2.468 s. The longest single active-list read was 446 ms and the longest interval between reads was 207 ms. There were no setup timeouts, read errors or logged rate-limit drops for the benchmark package during these blocks. The earlier timeout remains unexplained.

With the original main-looper queue, the two-second pause confirmed 8/8 trials with a median of 3.08 s. The five-second pause confirmed 0/8 within the deadline. All eight became visible between 6.07 and 6.10 s without resubmitting. The observer completed 187–192 reads in each of those eight trials. The original timeout had only 19 reads, so a pause limited to the main looper did not reproduce its observation pattern. [Android Handler scheduling](https://developer.android.com/reference/android/os/Handler#postAtTime(java.lang.Runnable,%20long))

An isolated prototype replaced the main-looper handler with a lazily started `HandlerThread` and kept the 350 ms publication interval. It confirmed 16/16 trials without an injected pause (median 1.53 s) and 16/16 with the main thread paused for five seconds (median 1.44 s, maximum 1.96 s). The paused profile waited for the main thread to enter the test callback before submitting updates. The production queue now uses this scheduling.

The production build confirmed 16/16 trials without the pause (median 1.22 s) and 16/16 with the five-second pause (median 1.43 s, maximum 1.93 s). The API 21 and 35 unit tests cover coalescing, the 350 ms interval, cancellation during a publication, and clearing pending entries for multiple keys.

## Changes by Android version

The **device API level** determines the available methods and UI surfaces. The **app’s target SDK** enables behavior changes. The **compile SDK** determines which symbols the code can reference. A guard such as `SDK_INT >= 36` includes both 36.0 and 36.1. To call a native API introduced in 36.1, check for API 36 first, then check `SDK_INT_FULL >= VERSION_CODES_FULL.BAKLAVA_1`. The corresponding constant for 37.1 is `CINNAMON_BUN_1`. [Full SDK versions](https://developer.android.com/reference/android/os/Build.VERSION_CODES_FULL).

| Device API | Changes for apps | Implications for Toki |
| --- | --- | --- |
| 21 · Android 5.0 | Heads-up alerts, lock-screen content, categories, public versions, priority and `MediaStyle`. Tagged posting, actions and `RemoteInput` already exist. | Support string keys from the minimum API level. Supply a small icon and choose what the lock screen may reveal. [Android 5.0](https://developer.android.com/about/versions/lollipop) |
| 22 · 5.1 | Wear extenders add progress, confirmation and cancellation labels and screen timeout hints. | Allow device-specific extensions through the builder. [SDK index](sdk-index.md#notificationactionwearableextender) |
| 23 · 6.0 | `getActiveNotifications()` returns the app’s active notifications. Immutable pending intents, interruption policies and the car extender become available. | Look up both tag and ID. On 21–22 the app can rebuild a notification from its own data. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager) |
| 24 · 7.0 | Direct reply on phones, `MessagingStyle`, expandable group children, decorated custom views, automatic Do Not Disturb rules, and a native check for notification availability. | Offer inline reply on 24+ and navigation to the conversation on 21–23. Build a summary when grouping notifications. [Creating notifications](https://developer.android.com/develop/ui/views/notifications/build-notification), [groups](https://developer.android.com/develop/ui/views/notifications/group) |
| 25 · 7.1 | Wear gains an inline action hint. Apps gain a shortcuts API. | A chat notification can work without publishing a shortcut at this level. [Action extender](sdk-index.md#notificationactionwearableextender), [Android 7.1](https://developer.android.com/about/versions/nougat/android-7.1) |
| 26 · 8.0 | Channels, channel groups, launcher badges, snoozing, expiry, group alert behavior, historic messages, `RemoteInput` attachments and `startForegroundService`. Apps targeting 26+ need a valid channel for the notification to appear. | Create the channel before posting or promoting a service. On 21–25 set priority, sound and vibration on the notification. [Channels](https://developer.android.com/develop/ui/views/notifications/channels), [services in Oreo](https://developer.android.com/about/versions/oreo/background) |
| 27 · 8.1 | Android limits an app’s notification sounds to one per second. Apps can check access granted to a specific listener. | A burst of messages can update the content several times and sound once. [Notification version history](https://developer.android.com/develop/ui/compose/notifications), [NotificationManager](sdk-index.md#notificationmanager) |
| 28 · 9 | `Person`, explicit group conversations, messaging images, suggested replies, semantic actions and blockable channel groups. Foreground services (FGSs) require a permission for target 28+. | Identify senders and the local user, check whether the group is blocked and declare `FOREGROUND_SERVICE` where applicable. [API 28 changes](https://developer.android.com/sdk/api_diff/28/changes/pkg_android.app), [FGS changes](https://developer.android.com/develop/background-work/services/fgs/changes) |
| 29 · 10 | Bubble metadata, system-generated contextual actions and replies, editable suggested replies, delegated posting and service types. Target 29+ requires a manifest permission for full-screen intents. | Expose control over suggestions. Treat bubbles as experimental on 29. Reserve full-screen intents for cases such as calls and alarms. [API 29 changes](https://developer.android.com/sdk/api_diff/29/changes/pkg_android.app), [time-sensitive notifications](https://developer.android.com/develop/ui/views/notifications/time-sensitive) |
| 30 · 11 | Conversation section, per-person priority, conversation channels and chat bubbles. For target 30+, conversation classification requires a valid long-lived shortcut associated with `MessagingStyle`. | Keep chat and shortcut IDs stable. The app owns the contact, avatar and shortcut lifecycle. [Conversations](https://developer.android.com/develop/ui/views/notifications/conversations), [Messenger case study](https://android-developers.googleblog.com/2020/06/messenger-and-conversations.html) |
| 31 · 12 | `CallStyle`, actions that can require unlocking, and deferred visibility of some FGS notifications. Target 31+ requires explicit pending intent mutability, restricts notification trampolines and background FGS starts, and applies system decoration to custom views. | Open the Activity directly. Send work to an explicit receiver. Allow mutation on actions that need it. [Target 31 changes](https://developer.android.com/about/versions/12/behavior-changes-12), [calls](https://developer.android.com/develop/ui/views/notifications/call-style) |
| 32 · 12L | The notification shade uses two columns on large screens. The SDK index records no new members in the core notification families at 32. | Test expanded layouts on a tablet. [12L changes](https://developer.android.com/about/versions/12/12L/summary) |
| 33 · 13 | `POST_NOTIFICATIONS` becomes a runtime permission. Ordinary notifications start disabled on fresh installs. Apps targeting 33+ choose when to ask. With an older target, creating the first channel and starting an Activity can trigger the system prompt. Users can stop an app running an FGS through Task Manager. Media controls for target 33+ derive from `PlaybackState`. | Diagnose permission state and account for FGS and media-session behavior separately. [Permission](https://developer.android.com/develop/ui/views/notifications/notification-permission), [Android 13](https://android-developers.googleblog.com/2022/08/android-13-is-in-aosp.html), [target-specific changes](https://developer.android.com/about/versions/13/behavior-changes-13) |
| 34 · 14 | Users can dismiss many ongoing notifications on an unlocked device, with exceptions for cases such as calls and media. Target 34+ changes the rules for mutable implicit pending intents, full-screen access and type-specific FGS declarations and permissions. | Distinguish dismissal, a stop command and completion of work. Check `canUseFullScreenIntent()` where relevant. [Changes for all apps](https://developer.android.com/about/versions/14/behavior-changes-all), [target-specific changes](https://developer.android.com/about/versions/14/behavior-changes-14) |
| 35 · 15 | Android protects one-time passwords from untrusted listeners and hides sensitive content during screen sharing. Notification cooldown can attenuate repeated alerts. New Zen effects and rules, channel vibration options and a TV extender are available. Target 35+ changes calls that previously modified global Do Not Disturb and limits certain FGS types. | Provide a public version, respect user preferences and distinguish alerting from refreshing content. Bluetooth work does not automatically inherit `dataSync` limits. [Privacy](https://developer.android.com/about/versions/15/behavior-changes-all), [target-specific changes](https://developer.android.com/about/versions/15/behavior-changes-15), [version history](https://developer.android.com/develop/ui/compose/notifications) |
| 36 · 16 | `ProgressStyle` adds segments, points and a tracker. Android exposes promotion checks and short critical text. The system can regroup notifications with no summary or few children. | Distinguish progress, a promotion request and actual promotion. Supply a progress bar and text on devices without the advanced template. [Progress](https://developer.android.com/about/versions/16/features/progress-centric-notifications), [Live Updates](https://developer.android.com/develop/ui/views/notifications/live-update), [grouping](https://developer.android.com/develop/ui/compose/notifications) |
| 36.1 · 16 minor SDK | The native builder gains `setRequestPromotedOngoing` and `setHasSummarizedContent`. Channels expose their original importance. Listeners gain summarization information and a bundle-dismissal reason. | Guard native 36.1 setters on 36.0. Use current channel importance to diagnose blocking. [Builder](https://developer.android.com/sdk/api_diff/36.1/changes/android.app.Notification.Builder), [channel](https://developer.android.com/sdk/api_diff/36.1/changes/android.app.NotificationChannel), [listener](https://developer.android.com/sdk/api_diff/36.1/changes/pkg_android.service.notification) |
| 37 · 17 | `MetricStyle` shows up to three metrics. Actions accept emphasis and style hints. Metadata describes notifications bridged to another surface. Target 37+ tightens memory limits for custom views, including images referenced by URI. | Expose framework access when AndroidX lacks a template. Supply text for metrics and size images before posting. [Metrics](https://developer.android.com/develop/ui/views/notifications/metric-style), [package diff](https://developer.android.com/sdk/api_diff/37/changes/pkg_android.app), [Android 17 developer article](https://developer.android.com/blog/posts/the-first-beta-of-android-17) |
| 37.1 · 17 QPR1 | The final 37 → 37.1 diff lists no changes to `android.app` or `android.service.notification`. QPR1 notes include a fix for unexpected noise during notification interactions and media playback. | Keep the posting interface and test presentation on this minor release. [Final diff](https://developer.android.com/sdk/api_diff/37.1/changes/changes-summary), [QPR1 release notes](https://developer.android.com/about/versions/17/qpr1/release-notes) |

Android 17 also lets apps annotate text and progress elements with meanings such as information, caution and danger. A travel app can distinguish “delayed” from “cancelled” through a readable label and a semantic annotation. The system chooses the presentation. This is a reason to preserve styled text and allow direct access to new framework APIs. [Android 17 semantic styles](https://developer.android.com/about/versions/17/features).

## Identity, posting and user preferences

**Use strings as public notification keys.** Android identifies an app’s notification by `(tag: String?, id: Int)`. For `"chat/42"`, Toki can call `notify("chat/42", 1, n)` and `cancel("chat/42", 1)`. Reposting updates the active entry even after process recreation. Another chat can use the same integer with its own tag. Hashing the string loses that property, as `"Aa"` and `"BB"` demonstrate. Using the key verbatim lets Android and Toki address the same entry. To adopt the example’s existing notification 2, a caller needs access to its original pair, `(null, 2)`. [NotificationManager](https://developer.android.com/reference/android/app/NotificationManager).

A channel ID identifies a user preference. A notification group key associates a summary with its children. A channel group organizes channels in Settings. A shortcut identifies a conversation to the system. An action key distinguishes commands such as “Reply” and “Mark as read”. Give these parameters separate names even when the app derives them from the same conversation ID. [Channels](https://developer.android.com/develop/ui/views/notifications/channels), [groups](https://developer.android.com/develop/ui/views/notifications/group), [conversations](https://developer.android.com/develop/ui/views/notifications/conversations).

Registering a channel with its original settings is idempotent. The app can update its localized name and description. Users control sound, vibration and importance after creation, subject to the framework’s documented exceptions. Keeping the ID stable across releases and languages preserves those choices. To diagnose a missing ordinary notification, check the runtime permission where applicable, global enablement, channel existence and current importance, and group blocking from API 28. An AndroidX availability check on 21–23 can return an optimistic result if the check fails. Do Not Disturb, lock-screen settings and the manufacturer also affect presentation. [NotificationManagerCompat](https://developer.android.com/reference/androidx/core/app/NotificationManagerCompat), [NotificationChannel](https://developer.android.com/reference/android/app/NotificationChannel).

`notify` gives no acknowledgement that the user saw the notification. Posting the same key after dismissal creates a new entry. Decide when that makes sense, for example when another message arrives. `setOnlyAlertOnce(true)` controls subsequent alerts for an active entry. Android determines timing, ordering and animation. Coalesce rapid progress changes and post the latest state. Cancel a single entry by its exact pair, even when another entry shares its integer. [Updating notifications](https://developer.android.com/develop/ui/views/notifications/build-notification), [Notification.Builder](https://developer.android.com/reference/android/app/Notification.Builder).

## Messaging and append animations

Extracting the previous style and adding a message preserves the earlier messages’ contents, order and timestamps. AndroidX rebuilds `MessagingStyle` from the notification extras. In AOSP, `MessagingLayout` and `ConversationLayout` look for an equivalent view before creating one. In SDK 37.1 sources, `MessagingMessage.sameAs` compares text, sender, timestamp, MIME type and URI. It makes a timestamp exception when reconciling provisional direct-reply history with a confirmed message. This comparison is an internal rendering detail. [AndroidX style extraction](https://android.googlesource.com/platform/frameworks/support/+/7538c6d99eec74c0a84f2860486af6887a750fed/core/core/src/main/java/androidx/core/app/NotificationCompat.java), [AOSP view matching](https://android.googlesource.com/platform/frameworks/base/+/3bba35111e844fbc906255e2dead386a96520ae4/core/java/com/android/internal/widget/MessagingLayout.java), [AOSP message comparison](https://android.googlesource.com/platform/prebuilts/fullsdk/sources/+/refs/heads/androidx-constraintlayout-release/android-35/com/android/internal/widget/MessagingMessage.java).

**Hypothesis to test.** Posting `[A, B, C]` over `[A, B]` with A and B’s original values gives the system the information it needs to reuse the first two rows. Recomputing `currentTimeMillis()` for all three usually breaks those matches. Capture the timestamp when the message arrives and store it in the model. A stable app-level message ID lets Toki deduplicate and identify edits regardless of the fields System UI compares. Verify the actual transition on each relevant implementation.

| Input to Toki | Proposed posting behavior |
| --- | --- |
| First list after opening the chat or recreating the process | Build the visible window from app history. Supply a named local `Person`, the group title and senders. A message from the local user may have a null sender. |
| Identical list, active notification and presentation options | Skip posting when equivalence can be established. Include the title, icon, read state, actions and alert policy in the comparison. |
| Previous list followed by new messages | Preserve prior values, append the suffix in order and post once under the same key. Rebuilding the window is also valid when the source preserves those values. |
| Edit, deletion, insertion in the middle or reordering | Render the authoritative list in the supplied order. An edited message may receive a different view. Under the proposed policy an empty list removes the chat notification. |
| Retry, burst or arrival after dismissal | Use stable IDs and a domain revision when snapshots arrive out of order. Serialize per conversation within the process. A new message may reopen the notification. A passive refresh should follow the app’s dismissal policy. |

AndroidX retains up to 25 recent messages and keeps historic messages separately. The UI surface determines how many are visible. Historic messages provide context and may be presented differently. Native `MessagingStyle` exists from 24. AndroidX can show expanded text on older devices. On 23+, find the exact active pair and extract its style. If the notification is missing, uses another style or extraction returns `null`, rebuild it from the list. That path also covers cold starts on 21–22. [AndroidX MessagingStyle](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle), [implementation and retention limit](https://android.googlesource.com/platform/frameworks/support/+/7538c6d99eec74c0a84f2860486af6887a750fed/core/core/src/main/java/androidx/core/app/NotificationCompat.java).

For the Bluetooth example, use a named person or the localized label “You” for the local user. Construct a valid style if extraction fails and include the chat identity in the reply action. Two groups can then have the same sender and text while replies reach the correct destination. For conversation classification on Android 11+, a modern app also needs to publish and maintain the long-lived shortcut. Messenger’s experience illustrates why an avatar change, blocked contact or deleted chat must update the shortcut. [Messenger case study](https://android-developers.googleblog.com/2020/06/messenger-and-conversations.html).

### How other projects update a conversation

- **LapisBt** reads the active group notification with ID 2, extracts its style, timestamps the incoming message and adds it to that style. Then it builds a new notification and publishes it again with ID 2. The preceding messages keep the values in the posted style. The local example is `NotificationControllerImpl.sendGroupNotificationMessage()`.
- **Telegram for Android** groups pending messages in its own controller, rebuilds a fresh `MessagingStyle`, and passes each message's original date. It reuses the notification ID for a dialog when available. Telegram also tracks a dismissal date to filter older messages. [Dialog and dismissal handling](https://github.com/DrKLO/Telegram/blob/master/TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java#L4748-L4766) · [ID reuse](https://github.com/DrKLO/Telegram/blob/master/TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java#L4845-L4852) · [Message timestamps](https://github.com/DrKLO/Telegram/blob/master/TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java#L5335-L5368)
- **Android's People sample** rebuilds from the chat's message list and supplies the existing timestamp and attachment for each row. It puts earlier messages in `addHistoricMessage()` and the latest one in `addMessage()`. It posts with the same contact ID and uses `onlyAlertOnce` on its update path. [Message construction](https://github.com/android/user-interface-samples/blob/main/People/app/src/main/java/com/example/android/people/data/NotificationHelper.kt#L128-L163) · [Posting and alert policy](https://github.com/android/user-interface-samples/blob/main/People/app/src/main/java/com/example/android/people/data/NotificationHelper.kt#L228-L236)
- **Notifee** accepts an ordered `messages` list on its Android messaging style. The caller supplies the timestamp and sender and uses the same notification ID on every update. **Flutter Local Notifications** likewise constructs a fresh AndroidX style from the caller's messages and posts it using the caller's Android tag and ID. [Notifee messaging style](https://notifee.app/react-native/docs/android/styles/#messaging) · [Notifee notification identity](https://notifee.app/react-native/reference/notification/#id) · [Flutter message construction](https://github.com/MaikuB/flutter_local_notifications/blob/master/flutter_local_notifications/android/src/main/java/com/dexterous/flutterlocalnotifications/FlutterLocalNotificationsPlugin.java#L1210-L1240) · [Flutter publication](https://github.com/MaikuB/flutter_local_notifications/blob/master/flutter_local_notifications/android/src/main/java/com/dexterous/flutterlocalnotifications/FlutterLocalNotificationsPlugin.java#L1377-L1385)

In the reviewed Android code, the renderer reuses a view for a matching message. Matching reads the sender's display name, while grouping consecutive rows uses the person's key when present. The renderer fades in visible message views added to a group and translates them on subsequent layouts. This suggests that a fresh `MessagingStyle` containing equivalent earlier messages can preserve the transition when the system reuses the existing notification layout. Alert policy is a separate choice. [AOSP message reuse](https://android.googlesource.com/platform/prebuilts/fullsdk/sources/+/refs/heads/androidx-constraintlayout-release/android-35/com/android/internal/widget/MessagingLayout.java#543) · [AOSP message animation](https://android.googlesource.com/platform/prebuilts/fullsdk/sources/+/refs/heads/androidx-constraintlayout-release/android-35/com/android/internal/widget/MessagingGroup.java#587) · [Android notification updates](https://developer.android.com/develop/ui/compose/notifications/create-notification#update-notification)

For the comparison, publish `[A, B]`, expand that notification, and apply `[A, B, C]` to the same key and ID. Compare extracting the active style with rebuilding it from unchanged message data. Use changed timestamps on A and B as a negative control. Keep the sender, message fields, alert policy and presentation surface fixed. Record which rows move or fade, and separately verify that the final content contains all three messages. Try a sender change and a burst only after establishing the same-sender result.

An append operation would need an authoritative state that includes queued updates. Two arrivals can both read the same active snapshot before Android reflects either update. If they each append one message to it, the second publication can omit the first arrival. A complete window from the app's message store makes each queued update carry all messages it should display. A burst can coalesce into one visible transition even when both messages survive.

### Recorded app comparison

Open **Compare message animations** in the sample playground on API 24 or newer. Choose a variant and expand **Message animation** in the notification shade. The sample publishes A and B, waits six seconds and submits A, B and C to the same tag and ID. **Clear test notification** cancels the scheduled update and clears the entry.

The opt-in `MessageAnimationTest` verifies the final message texts and the timestamp treatment for each variant. Pass `-e tokiMessageAnimation RecoverStyle`, `StableTimestamps` or `ChangedTimestamps`. The optional `-e tokiAnimationDelayMs 18000` gives time to expand the shade and start a recording. The instrumentation assertions verify content. Screen recordings verify the transition.

On the API 35 Google Play emulator, both the recovered style and the rebuilt style with original timestamps kept A and B in place while C faded and moved into view. Changing A and B's timestamps by one second caused the previous rows to fade and move again as the group was rendered. All three instrumented trials confirmed the same final text. The ordinary sample screen also produced the A, B and C state with the stable-timestamp variant.

The API 34 Google APIs emulator showed the same behavior with all animation scales set to 1×. All three variants also passed the instrumented content checks on that image.

On the API 37.1 emulator, the recovered-style test verified the final content. Its screen recording was black, and the next instrumentation process crashed before reaching the baseline. This run could only verify the final content of the recovered-style variant.

For this update, build `TokiMessagingStyle` from the app's message history or recover the active style inside the `post` callback and copy it with the updated messages. Publish under the same notification key and keep the existing messages' content, senders and timestamps. [Updating chat messages](public-api.md#updating-chat-messages).

## Events, navigation and direct reply

| Interaction | Android mechanism and behavior |
| --- | --- |
| Tap the notification body | Point `contentIntent` directly at the destination Activity. The app chooses a back stack with `TaskStackBuilder`, a deep link or its launch mode. Target 31+ restricts starting the Activity from an intermediate notification receiver or service. [Notification navigation](https://developer.android.com/develop/ui/views/notifications/navigation) |
| Tap “Mark as read” or “Stop” | Use `NotificationCompat.Action` with an explicit destination. A receiver declared in the manifest with `exported="false"` can handle the app’s own pending intent after ordinary process death. A runtime-registered receiver requires a live registration. [PendingIntent](https://developer.android.com/reference/android/app/PendingIntent) |
| Tap “Reply” | On 24+, combine `RemoteInput` with an explicit broadcast component. Read `RemoteInput.getResultsFromIntent(intent)`, validate the text and conversation, deliver the reply to the app and update the same notification to close the reply UI. Offer attachments only for types and URIs the app can handle. [Direct reply](https://developer.android.com/develop/ui/views/notifications/build-notification) |
| Dismiss a notification | `deleteIntent` handles explicit user dismissal, including “Clear all” where applicable. An app calling `cancel()` has a different origin. Viewing, marking as read, opening and stopping a service are distinct events. [Notification.deleteIntent](https://developer.android.com/reference/android/app/Notification#deleteIntent) |
| Sensitive or suggested action | From 31, an action can require unlocking with `setAuthenticationRequired`. Semantic actions, suggestions and reply confirmation contribute to the system UI. The app validates state and authorization when executing the action. [Actions](https://developer.android.com/develop/ui/compose/notifications) |

Two pending intents that differ only in their extras can resolve to the same token. Their identity depends on factors including operation type, request code and the fields compared by `Intent.filterEquals`. With the same token, `FLAG_UPDATE_CURRENT` can overwrite an earlier action’s extras. For Toki-generated destinations, use an explicit component and a URI with encoded segments for notification key and action. An app can pass its own `PendingIntent` for an Activity with an existing deep link. [PendingIntent identity and flags](https://developer.android.com/reference/android/app/PendingIntent).

Use `FLAG_IMMUTABLE` from 23 for opening, stopping and dismissing. Direct reply needs the system to fill in the result. Use `FLAG_MUTABLE` from 31 and omit the immutable flag on earlier releases for that action. Target 34+ restricts mutable pending intents whose underlying intent specifies neither a component nor a package. The Bluetooth example already sets the package. Naming the receiver identifies the destination precisely and avoids needing `FLAG_ALLOW_UNSAFE_IMPLICIT_INTENT`. [Android 14 restrictions](https://developer.android.com/about/versions/14/behavior-changes-14), [PendingIntent](https://developer.android.com/reference/android/app/PendingIntent).

### Manifest versus runtime registration

Android's notification guide sends its **Snooze** action to a named receiver class. A manifest receiver can be instantiated by Android on delivery, including after ordinary process death. The Android 8.0 restrictions on manifest receivers for most implicit broadcasts still allow this component-addressed pattern. A context-registered receiver handles broadcasts only while its registration exists, even when the registering context is the application. [Notification actions](https://developer.android.com/develop/ui/compose/notifications/create-notification#Actions), [broadcast registration and lifetimes](https://developer.android.com/develop/background-work/background-tasks/broadcasts#receive-broadcasts).

| Implementation inspected | Registration and ownership |
| --- | --- |
| Telegram chat notifications | The app names `WearReplyReceiver` in an inline `RemoteInput` action and `NotificationDismissReceiver` in the notification's delete intent. Both receivers are declared in the manifest. The intents carry the account and conversation or message information needed for delivery. [Reply creation](https://github.com/TelegramMessenger/Telegram-Android/blob/master/TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java#L5015-L5048), [dismissal creation](https://github.com/TelegramMessenger/Telegram-Android/blob/master/TMessagesProj/src/main/java/org/telegram/messenger/NotificationsController.java#L5459-L5473), [manifest](https://github.com/TelegramMessenger/Telegram-Android/blob/master/TMessagesProj/src/main/AndroidManifest.xml). |
| AndroidX Media3 `PlayerNotificationManager` | An inner receiver controls the live player. The manager registers the receiver at runtime when starting its notification and cancels the notification and unregisters the receiver when stopping it. Its broadcast intents use the app package and a manager instance ID. [Registration and cleanup](https://github.com/androidx/media/blob/release/libraries/ui/src/main/java/androidx/media3/ui/PlayerNotificationManager.java#L1126-L1156), [intent and receiver](https://github.com/androidx/media/blob/release/libraries/ui/src/main/java/androidx/media3/ui/PlayerNotificationManager.java#L1427-L1469). |
| Google's older **Notify Me!** training exercise | The Activity owns an inner receiver for **Update notification**. It registers the receiver in `onCreate()` and unregisters in `onDestroy()`. This is evidence of the Activity-owned pattern. Use current AndroidX guidance for receiver flags. [Training exercise](https://google-developer-training.github.io/android-developer-fundamentals-course-practicals/en/Unit%203/81_p_notifications.html), [current registration flags](https://developer.android.com/develop/background-work/background-tasks/broadcasts#context-registered-receivers). |

These examples illustrate when each registration fits. They do not measure adoption across Android apps. For Toki, recommend explicit targets to app-owned manifest receivers for replies, mark-as-read commands and dismissal events that should work after the screen closes. A session owner can register at runtime for actions on a live object and cancel or update its notification when the session ends. An activity or service target can also deliver directly to that component. Toki's current direct reply implementation requires a named broadcast component, while an ordinary action can use a package-scoped runtime broadcast. [Notification actions](https://developer.android.com/develop/ui/compose/notifications/create-notification#Actions), [Toki broadcast target](../../toki/src/main/java/com/elianfabian/toki/AndroidToki.kt).

## The Bluetooth service and its notification

**Connection ownership.** In the example, `BIND_AUTO_CREATE` creates a bound service and `onServiceConnected` receives its binder. An exclusively bound service lives as long as a client remains bound. If chat should stay connected after the user leaves the screen, start the service from an allowed interaction, have it promote itself promptly in `onStartCommand`, and bind the UI when it needs to observe or change state. Rebinding after rotation then leaves the Bluetooth session intact. An exclusively bound service is appropriate when the connection is only needed while the screen is open. The client retains its `ServiceConnection` and pairs binding with `unbindService`. [Bound services](https://developer.android.com/develop/background-work/services/bound-services), [launching an FGS](https://developer.android.com/develop/background-work/services/fgs/launch).

**Posting.** `Service.startForeground` takes a nonzero integer and a `Notification`. Updates through the manager use `(null, serviceId)`. An app can reserve an integer, for example `R.id.bluetooth_foreground` or an agreed constant. A numeric constant remains stable across app upgrades independently of generated resource values. Toki can build the notification without posting it, then the service passes it to `ServiceCompat.startForeground`. Posting first under the chat’s tag would create a second entry. A small icon is required throughout the supported range. Use a monochrome status icon, a low-importance channel and at least `PRIORITY_LOW` on older devices. [Service.startForeground](https://developer.android.com/reference/android/app/Service#startForeground(int,%20android.app.Notification)), [required content](https://developer.android.com/develop/ui/views/notifications/build-notification), [FGS notification priority](https://developer.android.com/develop/background-work/services/fgs/launch).

| Device API | Conditions for this use case |
| --- | --- |
| API 21–25 | The app can explicitly start the service while its UI is visible and the service can call `startForeground`. Keep the same integer for updates. `ContextCompat.startForegroundService` provides a compatible entry point. |
| API 26 | After `startForegroundService`, the service must promote itself within the system deadline. Create the channel and a local initial notification before waiting for the Bluetooth adapter, UI binder or remote connection. |
| API 28–30 | Declare `FOREGROUND_SERVICE` for target 28+. API 29 adds the `connectedDevice` type for interactions with an external device. |
| API 31–32 | Target 31+ restricts background starts, with specific exemptions. Communication with a paired device requires the `BLUETOOTH_CONNECT` runtime permission for the applicable target. Scanning and advertising have separate permissions. |
| API 33 | Promotion still requires a notification if the user denies `POST_NOTIFICATIONS`. An ordinary FGS can run and appear in Task Manager even when its notification is absent from the shade. Provide a “Disconnect” action in the app as well. |
| API 34+ | For target 34+, declare `foregroundServiceType="connectedDevice"`, `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_CONNECTED_DEVICE`. A granted `BLUETOOTH_CONNECT` permission satisfies one of the type prerequisites for this connection. Pass the type when promoting. Report a failed promotion and end the pending start. |
| API 35–37.1 | Android 15 duration limits for `dataSync` and `mediaProcessing` depend on service type and target. On Android 16, jobs scheduled from an FGS remain subject to quotas. Select the type that describes the actual work and stop when the connection closes. |

Android documents the version-specific rules, alternative prerequisites for `connectedDevice` and limits by service type. [FGS changes](https://developer.android.com/develop/background-work/services/fgs/changes), [FGS types](https://developer.android.com/develop/background-work/services/fgs/service-types), [Bluetooth permissions](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions), [notification permission](https://developer.android.com/develop/ui/views/notifications/notification-permission).

**Three ways a session can end.** The app’s “Stop” action tells the service to close the socket and session, remove its notification with `STOP_FOREGROUND_REMOVE` and stop the started service. The screen also unbinds when it no longer needs the connection. Choose `STOP_FOREGROUND_DETACH` when the notification should remain after leaving the foreground. Swiping a dismissible notification invokes its dismissal behavior and can leave the connection active. From API 33, “Stop” in Task Manager ends the entire app without a callback. On the next launch, the app must tolerate an interrupted session. A single `onStop` event would conflate these cases. [Stopping or demoting a service](https://developer.android.com/develop/background-work/services/fgs/stop-fgs), [user-initiated app stops](https://developer.android.com/develop/background-work/services/fgs/handle-user-stopping).

## Foreground service notifications in open-source projects

This comparison follows the source paths that promote a service and update its notification. Restart behavior refers to what each implementation asks Android to do after process death. The examples were inspected in source.

| Implementation | Foreground notification identity | Restart and recovery |
| --- | --- | --- |
| [Termux shell service](https://github.com/termux/termux-app/blob/master/app/src/main/java/com/termux/app/TermuxService.java) | Uses one app constant when promoting the shell service. | Returns `START_NOT_STICKY`. Its comments explain that the user can start another session after the service is killed. |
| [Android location codelab](https://github.com/android/codelab-while-in-use-location/blob/master/complete/src/main/java/com/example/android/whileinuselocation/ForegroundOnlyLocationService.kt) | Reuses a constant for promotion and location text updates. | Returns `START_NOT_STICKY`. The sample moves between bound UI use and foreground tracking. |
| [Appium mock location service](https://github.com/appium/io.appium.settings/blob/master/app/src/main/java/io/appium/settings/LocationService.java) | Uses the app's notification identifier constant. | Returns `START_STICKY` after handling a location request. When recreated with a null intent, it stops. A restart flag alone does not reconstruct the location request. |
| [ByeDPI proxy service](https://github.com/dovecoteescapee/ByeDPIAndroid/blob/master/app/src/main/java/io/github/dovecoteescapee/byedpi/services/ByeDpiProxyService.kt) | Uses a fixed integer for the proxy notification. | Returns `START_STICKY` for the start action and `START_NOT_STICKY` for stop or an unrecognized action, which includes a null intent. |
| Syncthing Android fork | A notification handler builds and updates the persistent notification; the service delegates foreground notification handling to it. | Initializes its run-condition monitor and updates the notification before checking for a null intent. Its normal path returns `START_STICKY`. Configuration and run conditions inform what the restarted service does. [Service](https://raw.githubusercontent.com/researchxxl/syncthing-android/main/app/src/main/java/com/nutomic/syncthingandroid/service/SyncthingService.java#L263), [notification handler](https://raw.githubusercontent.com/researchxxl/syncthing-android/main/app/src/main/java/com/nutomic/syncthingandroid/service/NotificationHandler.java#L99) |
| Media3 downloads | The demo uses one fixed foreground ID for its download queue and allocates separate IDs for completion notifications. | `DownloadService` returns `START_STICKY`. `DownloadManager` reloads the queue from its download index and resets in-progress downloads to queued during initialization. [Demo](https://raw.githubusercontent.com/androidx/media/release/demos/main/src/main/java/androidx/media3/demo/main/DemoDownloadService.java#L35), [service](https://github.com/androidx/media/blob/release/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/offline/DownloadService.java), [download index recovery](https://raw.githubusercontent.com/androidx/media/release/libraries/exoplayer/src/main/java/androidx/media3/exoplayer/offline/DownloadManager.java#L731) |
| Media3 media sessions | The default provider uses ID `1001` and lets apps supply a notification ID provider. | The media session drives updates and the player drives foreground promotion. The ID provider addresses notification identity. [MediaSessionService](https://github.com/androidx/media/blob/release/libraries/session/src/main/java/androidx/media3/session/MediaSessionService.java), [notification provider](https://raw.githubusercontent.com/androidx/media/release/libraries/session/src/main/java/androidx/media3/session/DefaultMediaNotificationProvider.java#L121) |
| WorkManager | The dispatcher passes the notification ID and foreground type from `ForegroundInfo` to its internal foreground service through an intent. | `SystemForegroundService` returns `START_REDELIVER_INTENT`. WorkManager separately manages persistent work and scheduling. [Service](https://github.com/androidx/androidx/blob/androidx-main/work/work-runtime/src/main/java/androidx/work/impl/foreground/SystemForegroundService.java), [dispatcher](https://raw.githubusercontent.com/androidx/androidx/androidx-main/work/work-runtime/src/main/java/androidx/work/impl/foreground/SystemForegroundDispatcher.java#L341), [WorkManager persistence](https://developer.android.com/develop/background-work/background-tasks/persistent) |

Three decisions can be made independently in Toki:

1. **Notification identity.** A stable ID per service or queue covers the fixed-ID examples. Dynamic IDs are useful when multiple untagged entries must coexist. If Toki accepts string keys for those entries, it can resolve them through a stable declaration or a durable mapping available without an Activity.
2. **Promotion and updates.** A small helper can resolve the ID, convert a Toki notification and promote the existing Android service. A subsequent update must address the same untagged ID. Media3's provider and WorkManager's dispatcher have their own ways to keep that identity consistent.
3. **Work recovery.** A foreground notification and a service's restart mode do not define how to recover its work. A generic notification helper can leave restart policy with the service. An optional service that owns a queue could hide `START_REDELIVER_INTENT` once it defines how to reconstruct work, handle repeated delivery and stop a completed request. [Android service restart modes](https://developer.android.com/reference/android/app/Service#START_REDELIVER_INTENT)

## Toki API coverage and version guards

This audit covers the public SDK declarations for NotificationManager, Notification and its nested types, NotificationChannel and groups, StatusBarNotification, notification listeners and ranking, PendingIntent, RemoteInput, Person and AutomaticZenRule. The [notification API tracker](coverage/README.md) links each framework and AndroidX declaration to its coverage status and work item. The local SDK 37.2 metadata records no introductions, removals or deprecations in these families in 37.1 or 37.2. Toki compiles against SDK 37.0 and uses AndroidX Core 1.17.0.

| Surface | What Toki covers today | Public API gaps and trade-offs |
| --- | --- | --- |
| Posting and active entries | Tagged posting, exact native tag and ID, single-entry lookup and active snapshots. The opt-in delegated snapshot retains the owner package. | App-wide cancellation, notification delegation writes and package-level pause and importance queries. A broad cancellation could affect entries owned by other code in the same app. |
| Channel and group management | Individual and batch registration, deletion, typed channel settings and group membership, lookups by ID, conversation lookup with parent fallback and block diagnosis. AndroidX models support advanced creation settings. | Bulk cleanup of unlisted channels. Deleting a group also deletes its channels, and Android may reject deletion of channels attached to an active foreground service or user-initiated job. [AOSP deletion checks](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android14-release/services/core/java/com/android/server/notification/NotificationManagerService.java#4028) |
| Basic presentation and grouping | Title, text, small icons with resource levels or a `TokiIcon` override, large icons, category, accent color, colorization, subtext, content info, ongoing, item count, timestamp and chronometer, shade grouping and alert behavior, auto-cancel, silent, visibility and public content, alert-once, basic progress and expiry. | A group key alone does not supply a summary or decide which entry alerts. Sort keys and extras still use builder interop. |
| Styles and specialised surfaces | Big text, messaging, conversation bubbles and basic determinate or indeterminate progress. The AndroidX builder and native notification overloads are available. | Big picture, inbox, media, calls, custom views, wear/car/TV extenders, full-screen intents, segmented progress, promotion and metrics. A Kotlin style model can cover common cases first, with native interoperable types for specialised surfaces. |
| Actions and inputs | Activity, back-stack, receiver and service targets, existing tokens, typed reply fields and results, visible and invisible actions, and posted action snapshots. | Typed command dispatch and device-specific action hints. [Typed replies design](feature-requests.md#typed-notification-actions). |
| StatusBarNotification | Owner, posting package, user, tag, ID, opaque system key, post time, group key, native notification and flag-based ongoing and clearable properties. Platform conversion preserves the source fields. | Override group key and `isGroup` (24), UID (29), and `isAppGroup` (30) are available only through the native snapshot. `postTime` is separate from `Notification.when`. Android 14 can let users dismiss some ongoing notices, so neither flag promises a specific swipe outcome. [StatusBarNotification](https://developer.android.com/reference/android/service/notification/StatusBarNotification), [Android 14 behavior](https://developer.android.com/about/versions/14/behavior-changes-all#non-dismissable-notifications) |
| Settings and authorization | Runtime permission and app, channel and group block checks for ordinary posting. `getBlockReason` reads these settings separately from submission. Android evaluates eligibility. Toki queries bubble preference, full-screen access and promotion separately. | Toki exposes app importance and temporary hiding as separate package-level reads. Android evaluates platform exemptions for eligible media sessions and self-managed calls. [Permission exemptions](https://developer.android.com/develop/ui/compose/notifications/notification-permission#exemptions) |
| Listeners and Do Not Disturb | Snapshots and dismissal targets support the app's publishing flow. | Live ranking, snoozing, listener callbacks, interruption filters, policy and Zen rules have different authority and permission models. A listener integration can expose those capabilities with an explicit opt-in. A full changelog of every channel edit is unavailable to the ordinary publisher. |

### Coverage by Toki abstraction

This review compares Toki’s public Kotlin models and conversion paths with the SDK 37.2 inventory and the pinned AndroidX Core 1.17.0 AAR. The version column in each inventory describes the framework API or an explicit AndroidX annotation. A device may display a fallback even when a compat object retains the original metadata.

| Toki surface | Gaps and compatibility boundaries | Work |
| --- | --- | --- |
| `TokiMessagingStyle`, `TokiMessage` | Current and historic messages, sender, text, timestamp, title, group flag, attachments, extras and typed extraction are covered. Native attachment metadata starts at 24 and native history at 26. Native `Person` and the explicit framework group flag start at 28. AndroidX can retain metadata in extras even on devices with a simpler display. | [Messaging usage](public-api.md#presentation-and-bubbles) |
| `TokiPerson` | All six participant fields are represented. AndroidX import and bundle conversion exist, along with framework export at 28. Framework person import is separate from notification-level `people`, which Toki supports. AndroidX’s legacy URI resolution and restricted persistable bundle helpers serve interop and serialization internals. | [Conversation metadata](coverage/README.md#conversation) |
| `TokiIcon` | Covers AndroidX’s icon sources, tint, bundle format and drawable loading. `fromAndroidIcon` follows AndroidX’s import rules, which reconstruct resource and URI icons from their source and can lose tint applied to the original framework icon. Wrapped `IconCompat` retains its configuration. Use the context-aware notification conversion for adaptive URI icons on 28–29. | [IconCompat source](https://raw.githubusercontent.com/androidx/androidx/androidx-main/core/core/src/main/java/androidx/core/graphics/drawable/IconCompat.java) |
| `TokiBubble` | An explicit activity and icon are required. Shortcut-only metadata begins at 30. Toki supports a dismissal target and resource-based height. Writing the framework’s suppressible-bubble option at 31 remains available through interop. Hiding the notification and allowing Android to suppress the bubble are separate flags. Native metadata remains accessible through the posted notification. | [Bubble targets and options](coverage/README.md#bubbles) |
| `TokiNotification.style` | A single style selects Big Text, Big Picture, Inbox or Messaging. Big Picture uses a bitmap fallback before API 31. Call, Media, decorated custom layouts and device extenders use interop. Framework MetricStyle and bridged notification options require API 37. | [Style usage](public-api.md#presentation-and-bubbles), [specialized presentation](coverage/README.md#extensions) |
| `TokiNotification` and presentation enums | Visibility and group alert enums cover the three platform choices each. The notification model exposes timestamp, count-up and countdown display, item count, colorization, small-icon variants and legacy content info. A countdown falls back to its deadline on API 21–23. Sort key, extras and local-only delivery apply from API 21. Badge icon and settings link text apply from API 26. Legacy sound, vibration and light behavior need separate API 21–25 handling. Full-screen, foreground-service behavior and promotion have their own platform rules. | [Presentation options](public-api.md#presentation-and-bubbles), [full-screen requests](coverage/README.md#fullscreen) |
| `TokiProgress` | Covers a basic determinate or indeterminate progress bar. `TokiProgressStyle` adds colored segments, points, IDs, start/end/tracker icons and style controls. Keep a readable fallback before 36. Framework point and segment semantic styles start at 37. Promotion requests and capability queries have different outcomes. | [Segmented progress and promotion](coverage/README.md#expanded-progress) |
| `TokiAction`, `TokiTextInput`, `TokiTarget` | Actions support metadata, multiple reply keys, preset choices, MIME-typed data and typed result decoding. Native data-only visible fields start at API 26 and editing choices starts at 29. Invisible actions use the AndroidX format for surfaces such as Android Auto. Existing `PendingIntent` tokens support platform flags and other target details. | [Advanced action presentation](coverage/README.md#actions), [typed reply commands](coverage/README.md#replies) |
| `TokiChannel`, `TokiChannelGroup`, `TokiImportance` | Channel drafts cover identity, labels, importance and group membership. AndroidX registration, including batches, supports advanced channel options such as sound, vibration, lights, badge and conversation identity. A typed draft would also need to represent platform settings such as vibration effects on 35+ and distinguish creation defaults from settings owned by the user. Group creation already covers its public editable fields. | [Registration API](public-api.md), [conversation metadata](coverage/README.md#conversation) |
| `TokiRegisteredChannel`, `TokiRegisteredChannelGroup`, `Toki.ChannelCatalog` | Catalog and individual lookups expose native sound, light, badge, lock-screen, conversation and user-set settings as typed properties. Groups expose member snapshots. Toki reads vibration effects from API 35 and original importance from API 36.1. | [Registered channel settings](public-api.md) |
| `TokiStatusBarNotification`, `Toki.ActiveNotifications` | The status bar snapshot retains the original native notification. It exposes UID from API 29, the override key and grouping flag from API 24, and app-requested grouping from API 30. `entry.notification` exposes the native payload, and `entry.notification.getMessagingStyle()` extracts conversation metadata. | [Active entry metadata](public-api.md) |
| `Toki`, `Toki.PostResult`, `Toki.BlockReason` | Single and batch posting, keyed cancellation, catalog reads, block diagnosis and capability checks exist. Channel pruning, app-wide cancellation, settings intents and settings change signals are still pending. `Submitted` means the native call returned. Listener, delegation, Zen rules and foreground services keep separate authority or lifecycle contracts. | [Work queue](coverage/README.md#work-queue) |

### SDK and target SDK boundaries

| Boundary | Review result |
| --- | --- |
| **21–22** | Ordinary posts use legacy priority from the notification model. Channel and active-list APIs return explicit unsupported results. Tokens omit the immutability flag, which arrives in API 23. AndroidX falls back to AppOps for app enablement through API 23 and can return enabled when that legacy check cannot be performed. [AndroidX manager implementation](https://raw.githubusercontent.com/androidx/androidx/androidx-main/core/core/src/main/java/androidx/core/app/NotificationManagerCompat.java#L312) |
| **23–25** | Active enumeration and immutable non-reply tokens begin at 23. Inline reply in the phone notification shade starts at 24. Use explicit broadcast targets for direct replies. An Android 23 device can still build the compat action. |
| **26–28** | Channel reads, creation, conversion and foreground-service PendingIntents are guarded at 26. Pre-26 notification conversion rejects a foreground-service target. Group description and block checks start at 28. Channel-less native notifications use the default channel on devices with channels only for apps targeting below 26. |
| **29–32** | Delegate entries can appear from 29. From 30, `getBlockReason(channelId, conversationId)` checks the conversation-specific channel and uses the parent as a fallback. API 31+ managed reply tokens use `FLAG_MUTABLE`, and supplied reply tokens can be checked for immutability. Navigation actions intended to open UI should target the Activity directly under Android 12+ trampoline rules for apps targeting 31+. [AOSP channel selection](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android14-release/services/core/java/com/android/server/notification/NotificationManagerService.java#6713), [Android 12 trampolines](https://developer.android.com/about/versions/12/behavior-changes-12#notification-trampolines) |
| **33–35** | The ordinary posting diagnostic checks the runtime permission from device API 33. The app controls its permission UI, and Android handles the older-target prompt. On 34+, a mutable PendingIntent for apps targeting 34+ requires an Intent with a component or package. Toki's managed direct-reply targets already require a component. Status bar visibility, full-screen authorization, DND, and foreground service behavior have separate rules. [Android 14 PendingIntent changes](https://developer.android.com/about/versions/14/behavior-changes-14#safer-intents) |
| **36–37.2** | API 36 adds native progress styles and a promotion capability query. 36.1 adds native promotion and summarisation members plus original channel importance. For a 36.1+ symbol guard with `SDK_INT_FULL` after checking API 36. API 37 adds metrics, action presentation and bridged-notification metadata. These later framework APIs are reachable when the app compiles with the matching SDK and guards their use. [Full SDK versions](https://developer.android.com/reference/android/os/Build.VERSION_CODES_FULL), [Notification.Builder](https://developer.android.com/reference/android/app/Notification.Builder) |

### What to implement next

The [prioritized work queue](coverage/README.md#work-queue) tracks proposed changes. Each inventory points to the work item from the affected signatures.

## Other notification surfaces and integrations

| Family | What a native app needs to express |
| --- | --- |
| Standard, text, picture, inbox and basic progress | Icon, title, body, long text, expanded picture, inbox lines, determinate or indeterminate progress, timestamp or chronometer, number, category, visibility, public version, actions and expiry. A download can update one key during transfer and post a final result under it. [Templates](https://developer.android.com/develop/ui/compose/notifications), [builder](https://developer.android.com/reference/android/app/Notification.Builder) |
| Group and summary | Separate IDs for the summary and each child, a `groupKey`, `setGroupSummary` and an alert policy for children or summary. Before 24, phones display the summary for the group. A chat with several senders can remain one conversation. [Grouping](https://developer.android.com/develop/ui/views/notifications/group) |
| People and bubbles | Participants with stable keys, names, icons, URIs and bot or importance metadata. A bubble needs metadata and a suitable Activity. The user and the system control whether it appears. [Bubbles](https://developer.android.com/develop/ui/views/notifications/bubbles) |
| Calls, media and full-screen intents | `CallStyle` represents incoming, ongoing and screened calls with system actions. Media3 supplies session state and controls. Full-screen intents have their own permission and criteria. Notification permission exemptions cover media sessions and self-managed calls that satisfy Telecom requirements. [Calls](https://developer.android.com/develop/ui/views/notifications/call-style), [Media3](https://developer.android.com/media/media3/session/background-playback), [exemptions](https://developer.android.com/develop/ui/views/notifications/notification-permission) |
| Live Updates and metrics | Expose progress or metrics independently of promotion. Request `POST_PROMOTED_NOTIFICATIONS` and ask the system for promotion, subject to eligibility, settings and manufacturer policy. A journey can still appear as an ordinary notification. [Live Updates](https://developer.android.com/develop/ui/views/notifications/live-update), [MetricStyle](https://developer.android.com/develop/ui/views/notifications/metric-style) |
| Remote views, Wear, Auto, TV and companion devices | Compact, expanded and heads-up `RemoteViews` have size constraints. Extenders and metadata adapt content and actions to another surface. Builder access lets apps adopt new capabilities independently of DSL releases. [Custom views](https://developer.android.com/develop/ui/views/notifications/custom-notification), [extender index](sdk-index.md#notificationwearableextender) |
| Observation, ranking, snoozing, Do Not Disturb and delegation | A user-authorized `NotificationListenerService` can observe posts, removals and ranking within its permissions. `ConditionProviderService`, `AutomaticZenRule`, `ZenPolicy` and `ZenDeviceEffects` support interruption policies. Delegation allows posting for an authorizing package. Posting an app’s own notifications and handling their actions requires no access to other apps’ notifications. [Listener](https://developer.android.com/reference/android/service/notification/NotificationListenerService), [policies and delegation](https://developer.android.com/reference/android/app/NotificationManager) |
| Delivery and scheduling | FCM can automatically post a notification payload while the app is in the background. Coordinate who posts the entry and under which identity. AlarmManager, WorkManager and push messages trigger work under their own rules and can all use the same notification builder. [Receiving FCM messages](https://firebase.google.com/docs/cloud-messaging/android/receive), [Notifee issue 820](https://github.com/invertase/notifee/issues/820) |

## Lessons from libraries and reported issues

### What to carry over from other implementations

| Source | Observed implementation | Implication for Toki |
| --- | --- | --- |
| Element X Android | Its channel component uses versioned IDs for sound migrations. When changing the user's selected sound, it creates the replacement channel before publishing the new ID to readers. | Treat channel creation and migrations as explicit work. Publishing a channel ID before registration can drop a notification. Recreating channels routinely can discard the user's channel preferences. [Channel lifecycle](https://raw.githubusercontent.com/element-hq/element-x-android/develop/libraries/push/impl/src/main/kotlin/io/element/android/libraries/push/impl/notifications/channels/NotificationChannels.kt#L296) |
| Android People sample | Conversation presentation combines MessagingStyle with dynamic people shortcuts. The sample shows Android creating a conversation-specific channel from a parent. | A messaging style is a useful standalone option. Conversation settings also need a stable shortcut ID, person metadata and the correct channel lookup. Keep those pieces explicit in the chat sample. [People sample](https://github.com/android/user-interface-samples/tree/main/People) |
| AndroidX Core | Manager compatibility methods encapsulate version checks. The active-entry convenience returns an empty list before API 23 and promotion capability returns false before API 36. | Reuse AndroidX for behavior it already normalizes. Preserve Toki's distinction between unavailable and empty for active entries, since an empty query means something different to a reconciliation screen. [Manager source](https://raw.githubusercontent.com/androidx/androidx/androidx-main/core/core/src/main/java/androidx/core/app/NotificationManagerCompat.java) |
| Mozilla Android Components | Its shared ID helper maps string tags to stable integers so independently developed components can share a notification ID space. | This is a precedent for a dedicated ID resolver for untagged operations. Normal tagged posts can use the string directly. A Toki service integration would need its own explicit retention contract. [Component documentation](https://github.com/mozilla-mobile/firefox-android/blob/main/android-components/components/support/base/README.md#notifications) |
| Notifee (React Native) | Projects Android's posted notifications into a bridge-friendly model and attaches its own extras. It uses the string ID's hash as the native integer together with an optional tag. | The snapshot projection is useful for a UI or bridge. Keep Android's snapshot available for the fields the higher-level model does not cover. A hash alone can collide when the native tags match. [Notification manager](https://raw.githubusercontent.com/invertase/notifee/main/android/src/main/java/app/notifee/core/NotificationManager.java#L525), [ID implementation](https://raw.githubusercontent.com/invertase/notifee/main/android/src/main/java/app/notifee/core/model/NotificationModel.java#L33) |
| Flutter Local Notifications | Its Android bridge maintains a broad catalogue of builder settings. It distinguishes immutable actions and mutable input actions, and assigns action request codes from the numeric notification ID plus position. | Reuse the separation between ordinary actions and input actions. Toki can keep a smaller Kotlin model and the AndroidX builder for the long tail. Avoid deriving token identity from action order or numeric notification ID alone, since a notification's tag and the clicked operation can matter. [Android action builder](https://github.com/MaikuB/flutter_local_notifications/blob/master/flutter_local_notifications/android/src/main/java/com/dexterous/flutterlocalnotifications/FlutterLocalNotificationsPlugin.java) |

The contrast with other libraries also helps explain an existing boundary. Toki preserves the caller's tag and ID and accepts caller-owned PendingIntents. The notification's identity and the action's token identity are separate. Distinct chats should use an identity-bearing action or data URI when their targets have different payloads. Reposting the same logical action can deliberately reuse its token.

| Project or issue | Design lesson |
| --- | --- |
| AndroidX Core · `NotificationCompat` and `NotificationManagerCompat` | AndroidX already handles construction, styles, extras, channel compatibility and many SDK differences. Toki can build on its fallbacks and focus on identity, chat reconciliation and action routing. [AndroidX Core](https://developer.android.com/jetpack/androidx/releases/core), [MessagingStyle](https://developer.android.com/reference/androidx/core/app/NotificationCompat.MessagingStyle) |
| Karn/Notify · native Kotlin | The closest comparison groups construction into sections and exposes the `NotificationCompat.Builder` through `asBuilder()`. That lets a caller integrate an existing service or use a new AndroidX option. Keep that escape hatch and make identity and chat history explicit. [Notify](https://github.com/Karn/notify) |
| KMPNotifier · Kotlin Multiplatform | Separates local posting from the push provider and offers a content DSL. A Bluetooth service should be able to post without a Firebase dependency. [KMPNotifier](https://github.com/mirzemehdi/KMPNotifier) |
| Notifee · React Native | Documents foreground and background events. On Android, an Activity, receiver and pending intent can express how an action survives process recreation. An in-memory event stream can supplement these destinations while the process is alive. [Notifee events](https://notifee.app/react-native/docs/events/) |
| Notifee #637 | Tapping an old notification delivered another notification’s details. The 7.7.0 release notes record a fix. Test opening the oldest of several conversations hours later and after process recreation. The report establishes the symptom. Determining the exact cause requires the patch. [Issue](https://github.com/invertase/notifee/issues/637), [release notes](https://github.com/invertase/notifee/blob/main/docs/react-native/release-notes.mdx) |
| Notifee #415 and #820 | The first describes problems cancelling a tagged Android notification. The second describes duplicates when both FCM and the app post. Test the complete identity and establish which component posted each entry. [Issue 415](https://github.com/invertase/notifee/issues/415), [issue 820](https://github.com/invertase/notifee/issues/820) |

### What goes wrong in native Android apps

These issue reports were selected for failure modes that a notification library could prevent, diagnose or test. The selection gives concrete regression scenarios. It does not measure how often each problem occurs.

| Reported symptom | What it means for Toki |
| --- | --- |
| **A tap opens the wrong chat.** A Signal user with two unread chats tapped the second notification and landed in the other thread. A maintainer expected a navigation back-stack change to address the issue. Notifee separately reported taps carrying another notification’s data. | Test two things independently: which conversation key reached the Activity, and which conversation the Activity actually opened. Unique pending intents address the first. Exercise the app’s warm back stack as well as a cold start for the second. [Signal #14610](https://github.com/signalapp/Signal-Android/issues/14610), [Notifee #637](https://github.com/invertase/notifee/issues/637) |
| **An action works until another action changes the notification.** A Signal report describes “Mark as read” leaving the message unread and the entry visible after an inline reply. | Test the sequence reply → refresh → mark as read on the same entry. Check both the app’s read state and the notification. Checking that each button works independently misses this case. [Signal #9410](https://github.com/signalapp/Signal-Android/issues/9410) |
| **An unrelated arrival revives an old notification.** A Signal user reported an extra alert for a previously read conversation when a message arrived elsewhere. The report gives the symptom without establishing its cause. | Mark chat A as read, receive a message in B, then replay an older snapshot of A. Check whether passive refresh or stale data can reopen A. Keep the app’s read state and cause of update explicit. [Signal #15016](https://github.com/signalapp/Signal-Android/issues/15016) |
| **Notifications are enabled inside the app but disabled in Android.** Thunderbird’s issue describes asking during onboarding, then enabling notifications later for an account after permission was denied. | Expose current permission and channel availability where the user enables an account. Let the screen choose when to request permission or open Settings. Recheck on return from Settings. [Thunderbird #7554](https://github.com/thunderbird/thunderbird-android/issues/7554) |
| **A room is silent or missing from conversation settings.** Element X users described different behavior across rooms. A maintainer explained the room-level overrides and the conditions that enabled conversation integration on that device, including an app PIN-lock policy. | Surface the selected channel and shortcut association alongside the app’s room preference. A successful post alone cannot explain sound, conversation classification or a privacy-driven app decision. [Element X #6196](https://github.com/element-hq/element-x-android/issues/6196) |
| **A service starts but never promotes itself.** A Media3 report traced a timeout to suppressing a play event after a Bluetooth media button had already caused a foreground-service start. | In a service integration test, cold-start from an external event and exercise the path that declines the work. The service owner coordinates startup and promotion. Toki’s builder should be able to produce an initial notification entirely from local data. [AndroidX Media #1528](https://github.com/androidx/media/issues/1528) |

**AndroidX dependency for API 21.** The following minimums come from the `androidx.core:core` AAR manifests and Gradle metadata. A consumer build is still needed to verify the full dependency graph. Core 1.17 adds progress and promotion support and uses Kotlin language level 2.0. For a sibling library to LocaleEasy, choose the supported consumer compiler versions explicitly. [Core release notes](https://developer.android.com/jetpack/androidx/releases/core), [LocaleEasy](https://github.com/ElianFabian/LocaleEasy).

| Core | AAR minSdk | AAR minCompileSdk | Implication |
| --- | --- | --- | --- |
| 1.15.0 / 1.16.0 | 21 | 35 | Candidates when consumer build compatibility takes priority. |
| 1.17.0 | 21 | 36 | First prototype candidate for API 21 and advanced progress. |
| 1.18.0 | 23 | 36 | Raises the installation floor for modules that depend on it. |

YuruPermissions already offers permission observation and a test double. ActivityResultBridge can launch a contract from outside an Activity. Toki can offer an injectable publisher and a test double while letting the screen or existing controller request permissions. Apps using any of these libraries can adopt Toki incrementally. [YuruPermissions](https://github.com/ElianFabian/YuruPermissions), [ActivityResultBridge](https://github.com/ElianFabian/ActivityResultBridge).
