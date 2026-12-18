# Development and releases

Run the commands below from the repository root. See the [Android emulator workflow](../.github/workflows/android.yml) for the release-tag test matrix.

## Run the tests

Run `gradlew.bat :sample:connectedDebugAndroidTest` on Windows, or `bash gradlew :sample:connectedDebugAndroidTest` on Linux or macOS, with an emulator running. The release-tag workflow runs instrumentation on APIs 21, 23, 24, 26, 28, 31, 33, 34, 35, 36 and 37.1. Tests exercise the Compose controls, activity recreation, updates, cancellation, native channel handling and delivery to receiver and service targets. The API 35 job also checks that a conversation update retains the existing timestamps. Active-entry inspection requires API 23 and channel tests require API 26. Try real shade gestures in the sample.

Run `gradlew.bat :toki:testDebugUnitTest` with a JDK 21 test toolchain for the isolated permission, app, channel and group policy tests. Gradle itself uses JDK 25.

Run `gradlew.bat :toki-listener:testDebugUnitTest` for the listener's access and notification state tests.

Run `gradlew.bat :toki-extensions:testDebugUnitTest` for the Settings intents and activity lifecycle tests.

Run `gradlew.bat :toki-workmanager:connectedDebugAndroidTest` with an API 34 emulator running for the WorkManager foreground handoff tests.

Run `gradlew.bat :toki:lintDebug :toki-listener:lintDebug :toki-extensions:lintDebug :toki-workmanager:lintDebug :sample:lintDebug` for Android Lint.

The API 35 job also taps a notification, runs a command and sends an inline reply with the sample process stopped before each interaction. To run that check locally, install the debug sample on a dedicated API 35 emulator and run `python .github/scripts/check-notification-cold-start.py` with `adb` on `PATH`.

## Release verification

Run `gradlew apiCheck` to compare the release classes of all four artifacts with the checked-in Kotlin ABI. Use `gradlew apiDump` to update the baseline after reviewing an intentional API change.

Run `gradlew publishAllPublicationsToVerificationRepository` to build the local verification repository. Then run `python .github/scripts/check-consumer-upgrade.py` on a dedicated API 33+ test device. This builds two R8-minified versions of the standalone consumer, posts an action and passes its actual pending intent to a separate test app. After the consumer is upgraded in place, the test app sends the retained token and verifies that the updated handler receives the original payload. Android may remove the posting app’s own notifications during package replacement. Supply `--previous-version VERSION` to build the first APK with an earlier Toki publication from the same repository. If that publication needs a newer compile SDK, pass it with `--previous-compile-sdk`.

## Publish a release

For a public release, set `VERSION_NAME` and push a matching Git tag, such as `0.1.0`. JitPack builds the four Maven publications from that tag. GitHub Actions downloads them from JitPack and compiles the standalone release consumer with R8.
