#!/usr/bin/env bash
set -euo pipefail

log=$(mktemp)
trap 'rm -f -- "$log"' EXIT

run_tests() {
    bash gradlew "$1" --console=plain 2>&1 | tee "$log"
}

report_crash() {
    {
        printf '\n### Android crash diagnostics\n\n```text\n'
        adb logcat -b crash -d -t 80 || true
        adb logcat -b events -d -s am_crash am_kill am_proc_died | tail -n 40 || true
        printf '```\n'
    } | tee -a "${GITHUB_STEP_SUMMARY:-/dev/null}"
}

run_suite() {
    if run_tests "$1"; then
        return 0
    fi

    report_crash
    if grep -q 'Starting 0 tests on ' "$log" &&
       grep -q 'Instrumentation run failed due to Process crashed' "$log" &&
       ! grep -Eq 'Starting [1-9][0-9]* tests on ' "$log"; then
        echo "Instrumentation exited before running any tests. Retrying once."
        if run_tests "$1"; then
            return 0
        fi
        report_crash
    fi
    return 1
}

run_suite :sample:connectedDebugAndroidTest
api_level=$(adb shell getprop ro.build.version.sdk | tr -d '\r')
if [[ $api_level -ge 27 ]]; then
    run_suite :toki-listener:connectedDebugAndroidTest
fi
