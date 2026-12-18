#!/usr/bin/env bash
set -euo pipefail

log=$(mktemp)
trap 'rm -f -- "$log"' EXIT

run_tests() {
    bash gradlew "$@" --console=plain 2>&1 | tee "$log"
}

report_crash() {
    {
        printf '\n### Android crash diagnostics\n\n```text\n'
        timeout 10s adb logcat -b crash -d -t 80 || true
        timeout 10s adb logcat -b events -d -s am_crash am_kill am_proc_died | tail -n 40 || true
        printf '```\n'
    } | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"
}

run_suite() {
    if run_tests "$@"; then
        return 0
    fi

    report_crash
    if ! grep -q 'Starting 0 tests on ' "$log" || grep -Eq 'Starting [1-9][0-9]* tests on ' "$log"; then
        return 1
    fi

    if grep -q 'Failed to install-write all apks' "$log" && grep -q 'ShellCommandUnresponsiveException' "$log"; then
        echo "ADB stopped responding during APK installation. Reconnecting and retrying once."
        timeout 15s adb reconnect && timeout 30s adb wait-for-device || return 1
    elif grep -q 'Instrumentation run failed due to Process crashed' "$log"; then
        echo "Instrumentation exited before running any tests. Retrying once."
    else
        return 1
    fi

    if run_tests "$@"; then
        return 0
    fi
    report_crash
    return 1
}

api_level=$(adb shell getprop ro.build.version.sdk | tr -d '\r')
sample_args=()
if [[ $api_level -eq 35 ]]; then
    sample_args+=(-Pandroid.testInstrumentationRunnerArguments.tokiMessageAnimation=StableTimestamps)
fi
run_suite :sample:connectedDebugAndroidTest "${sample_args[@]}"
if [[ $api_level -eq 35 ]]; then
    bash gradlew :sample:installDebug --console=plain
    python3 .github/scripts/check-notification-cold-start.py
    bash gradlew publishAllPublicationsToVerificationRepository --console=plain
    python3 .github/scripts/check-consumer-upgrade.py
fi
if [[ $api_level -ge 27 ]]; then
    run_suite :toki-listener:connectedDebugAndroidTest
fi
if [[ $api_level -eq 34 ]]; then
    run_suite :toki-workmanager:connectedDebugAndroidTest
fi
