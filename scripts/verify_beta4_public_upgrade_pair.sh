#!/usr/bin/env bash
# Identity gate only: no signing, installation or publication.
set -euo pipefail
[[ $# == 2 ]] || { echo 'Usage: bash scripts/verify_beta4_public_upgrade_pair.sh OLD.apk NEW.apk'; exit 2; }
old=$1
new=$2
: "$ANDROID_HOME"
tools="$ANDROID_HOME/build-tools/35.0.0"
expected_cert=9d7b30b2b5dccaa4b87843fdff6f2d836d6207ea64b726ef837730572a04cf3d
expected_old=e1d231606dbf809cef67c3082e39390081c5eb66f8cafd08597bb5a411dae08d
pkg=com.playereden.gridmates.sudoku.beta
[[ -f "$old" && -f "$new" ]]
old_hash=$(sha256sum "$old" | awk '{print $1}')
case "$old_hash" in
  "$expected_old") old_code=32; old_version=1.0.0-beta.3 ;;
  bcdb3f5c909f3cc8a41843e60dc9ed72423df2c9c6b7137f7d60f370ef2d7f5d) old_code=33; old_version=1.0.0-beta.4 ;;
  f424785dca563cfbb2b40a7df1dfd0eb042fb637871eb69babcb4e5fe9a2544b) old_code=34; old_version=1.0.0-beta.4 ;;
  *) echo 'BLOCKED: unrecognized historical APK'; exit 1 ;;
esac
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
verify "$new" 35 1.0.0-beta.4
echo 'PASS: exact historical APK and compatible production signer/version pair; gameplay continuity not tested.'
