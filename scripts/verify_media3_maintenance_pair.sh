#!/usr/bin/env bash
# Identity gate only: no signing, installation or publication.
set -euo pipefail
[[ $# == 2 ]] || { echo 'Usage: bash scripts/verify_media3_maintenance_pair.sh OLD.apk NEW.apk'; exit 2; }
old=$1
new=$2
: "$ANDROID_HOME"
tools="$ANDROID_HOME/build-tools/35.0.0"
expected_cert=9d7b30b2b5dccaa4b87843fdff6f2d836d6207ea64b726ef837730572a04cf3d
expected_old=99dcd2c59c5712b06a24ed312af7c85ff587d54cfe5a2f8f0739858f94c88f39
pkg=com.playereden.gridmates.sudoku.beta
[[ -f "$old" && -f "$new" ]]
old_hash=$(sha256sum "$old" | awk '{print $1}')
[[ "$old_hash" == "$expected_old" ]] || { echo "BLOCKED: wrong frozen Build35 APK"; exit 1; }
old_code=35; old_version=1.0.0-beta.4
verify() {
  local apk=$1 code=$2 version=$3 cert badging
  cert=$("$tools/apksigner" verify --min-sdk-version 26 --print-certs "$apk" | awk '/certificate SHA-256 digest:/ {print $NF}')
  [[ "$cert" == "$expected_cert" ]]
  badging=$("$tools/aapt" dump badging "$apk")
  grep -Fq "package: name='$pkg' versionCode='$code' versionName='$version'" <<< "$badging"
  ! grep -q '^application-debuggable' <<< "$badging"
  printf 'PASS: %s code=%s version=%s cert=%s\n' "$pkg" "$code" "$version" "$cert"
  sha256sum "$apk"
}
verify "$old" "$old_code" "$old_version"
verify "$new" 36 1.0.0-beta.4.1
echo 'PASS: exact historical APK and compatible production signer/version pair; gameplay continuity not tested.'
