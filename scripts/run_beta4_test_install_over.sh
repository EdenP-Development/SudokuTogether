#!/usr/bin/env bash
set -euo pipefail
pkg=com.playereden.sudokutogether.qa
test_pkg=$pkg.test
old=beta3/app/build/outputs/apk/debug/app-debug.apk
new=beta4/app/build/outputs/apk/debug/app-debug.apk
old_test=beta3/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
new_test=beta4/app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
# Never target a physical device or ambiguous ADB connection.
serial=$(adb devices | awk '$2=="device" {print $1}')
[[ "$serial" =~ ^emulator-[0-9]+$ ]]
export ANDROID_SERIAL="$serial"
[[ -z "$(adb shell pm list packages "$pkg" | tr -d '\r')" ]]
adb install "$old"
adb install "$old_test"
adb shell am instrument -w -e class com.playereden.sudokutogether.Beta3ToBeta4SeederTest "$test_pkg/androidx.test.runner.AndroidJUnitRunner" | tee beta3-seed.txt
grep -Fq 'OK (1 test)' beta3-seed.txt
adb shell am force-stop "$pkg"
adb exec-out run-as "$pkg" cat files/local-player.json > beta3-before.json
adb install -r "$new"
adb exec-out run-as "$pkg" cat files/local-player.json > beta4-before-launch.json
cmp beta3-before.json beta4-before-launch.json
adb install -r "$new_test"
adb shell am instrument -w -e class com.playereden.sudokutogether.Beta3ToBeta4VerifierTest "$test_pkg/androidx.test.runner.AndroidJUnitRunner" | tee beta4-verify.txt
grep -Fq 'OK (1 test)' beta4-verify.txt
adb shell am force-stop "$pkg"
adb shell am instrument -w -e class com.playereden.sudokutogether.Beta3ToBeta4VerifierTest "$test_pkg/androidx.test.runner.AndroidJUnitRunner" | tee beta4-restart.txt
grep -Fq 'OK (1 test)' beta4-restart.txt
echo 'PASS: synthetic Beta3 to Beta4 test-signer install-over, semantic continuity and restart.'
