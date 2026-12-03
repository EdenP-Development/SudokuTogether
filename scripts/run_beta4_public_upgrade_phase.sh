#!/usr/bin/env bash
# Explicitly opt-in disposable emulator only. No uninstall, clear, run-as or signing.
# Seed and verify via ordinary UI between phases; identity alone is not acceptance.
set -euo pipefail
[[ $# == 3 ]] || { echo 'Usage: bash scripts/run_beta4_public_upgrade_phase.sh seed|upgrade OLD.apk NEW.apk'; exit 2; }
phase=$1
old=$2
new=$3
[[ "$phase" == seed || "$phase" == upgrade ]]
bash "$(dirname "$0")/verify_beta4_public_upgrade_pair.sh" "$old" "$new"
pkg=com.playereden.gridmates.sudoku.beta
serial=$(adb devices | awk '$2=="device" {print $1}')
[[ "$serial" =~ ^emulator-[0-9]+$ ]] || { echo 'BLOCKED: exactly one emulator required'; exit 1; }
export ANDROID_SERIAL="$serial"
[[ "$(adb shell getprop ro.kernel.qemu | tr -d '\r')" == 1 ]]
installed_code() {
  adb shell dumpsys package "$pkg" | tr -d '\r' | awk '/versionCode=/{if (!found++) {sub(/.*versionCode=/,""); print $1}}'
}
old_code=$("$ANDROID_HOME/build-tools/35.0.0/aapt" dump badging "$old" | sed -n "s/^package: .*versionCode='\([0-9]*\)'.*/\1/p")
[[ "$old_code" == 32 || "$old_code" == 33 || "$old_code" == 34 ]]
if [[ "$phase" == seed ]]; then
  [[ -z "$(adb shell pm list packages "$pkg" | tr -d '\r')" ]]
  adb install "$old"
  [[ "$(installed_code)" == "$old_code" ]]
  adb shell am start -n "$pkg/com.playereden.sudokutogether.MainActivity"
  echo "Build $old_code installed. Seed progress via normal UI and retain pre-upgrade evidence."
else
  [[ "$(installed_code)" == "$old_code" ]]
  adb shell am force-stop "$pkg"
  adb install -r "$new"
  [[ "$(installed_code)" == 35 ]]
  adb shell am start -n "$pkg/com.playereden.sudokutogether.MainActivity"
  echo "Build 35 installed over $old_code. Compare seeded progress, resume and restart before acceptance."
fi
