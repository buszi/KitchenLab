#!/bin/bash
# Builds the watch app that talks to the released phone app, signs it with the key of the releases and says how to
# install it. Run it in a terminal of your own, since it asks for the key and its password:
#
#   ./wearApp/build-release.sh
#
# It takes both as they are saved in the repository's secrets, the keystore in base64, and asks only for what isn't
# already in SIGNING_KEYSTORE_BASE64 and SIGNING_PASSWORD. Gradle gets neither: it builds an unsigned APK, which is
# signed here. The decoded keystore is deleted at the end, also after an error.
set -euo pipefail
umask 077
cd "$(dirname "$0")/.."

# Of the certificate of every KitchenLab release. It is public, since each APK contains it.
certificate=b4ac9fe9d2015fd7b3e52f1fc032d4019c6ad72eb051253d5f79946dc6cab6a7
alias=doughlab

fail() {
  echo "Error: $1" >&2
  exit 1
}

keystore_base64=${SIGNING_KEYSTORE_BASE64:-}
password=${SIGNING_PASSWORD:-}
unset SIGNING_KEYSTORE_BASE64 SIGNING_PASSWORD

version=$(sed -nE 's/^kitchenlabWatch = "([0-9]+\.[0-9]+\.[0-9]+)"$/\1/p' gradle/libs.versions.toml)
[ -n "$version" ] || fail "no version like 1.2.3 for kitchenlabWatch in gradle/libs.versions.toml"

sdk=${ANDROID_HOME:-}
[ -n "$sdk" ] || sdk=$(sed -n 's/^sdk\.dir=//p' local.properties 2> /dev/null || true)
[ -n "$sdk" ] || sdk=$HOME/Library/Android/sdk
apksigner=$(find "$sdk/build-tools" -name apksigner -maxdepth 2 2> /dev/null | sort -V | tail -1)
[ -n "$apksigner" ] || fail "no Android build tools in $sdk. Set ANDROID_HOME."
if [ -n "${JAVA_HOME:-}" ]; then PATH="$JAVA_HOME/bin:$PATH"; fi
keytool -help > /dev/null 2>&1 || fail "no Java found. Set JAVA_HOME."

if [ -z "$keystore_base64" ] || [ -z "$password" ]; then
  [ -t 0 ] || fail "run this in a terminal, or set SIGNING_KEYSTORE_BASE64 and SIGNING_PASSWORD"
fi
if [ -z "$keystore_base64" ]; then
  echo "File with the keystore in base64. Drag it here, or just press Enter if you have copied its text:"
  # Without -r, because a file dragged into the terminal has backslashes before its spaces.
  # shellcheck disable=SC2162
  read -e file
  if [ -z "$file" ]; then
    keystore_base64=$(pbpaste)
  else
    file=${file/#\~/$HOME}
    [ -f "$file" ] || fail "there is no file $file"
    keystore_base64=$(cat "$file")
  fi
fi
if [ -z "$password" ]; then
  read -r -s -p "Its password (nothing is shown while you type): " password
  echo
fi

temporary=$(mktemp -d)
trap 'rm -rf "$temporary"' EXIT
printf %s "$keystore_base64" | base64 --decode > "$temporary/release.p12" 2> /dev/null || fail "the keystore isn't base64"
unset keystore_base64

# Before the build, so that a wrong password doesn't show only after minutes.
SIGNING_PASSWORD=$password keytool -exportcert -keystore "$temporary/release.p12" -storepass:env SIGNING_PASSWORD \
  -alias "$alias" -file "$temporary/certificate" > /dev/null 2>&1 || fail "the keystore can't be opened. Is it the right one, and the password too?"
[ "$(shasum -a 256 "$temporary/certificate" | cut -d ' ' -f 1)" = "$certificate" ] ||
  fail "this isn't the key KitchenLab is released with. The watch couldn't talk to the phone."

./gradlew :core:watch:testAndroidHostTest :wearApp:testDebugUnitTest :wearApp:assembleRelease -Pkitchenlab.release=true

apk=$PWD/wearApp/build/release/KitchenLab-Watch-$version.apk
rm -rf wearApp/build/release
mkdir -p wearApp/build/release
SIGNING_PASSWORD=$password "$apksigner" sign --ks "$temporary/release.p12" --ks-type PKCS12 --ks-key-alias "$alias" \
  --ks-pass env:SIGNING_PASSWORD --v4-signing-enabled false --out "$temporary/signed.apk" \
  wearApp/build/outputs/apk/release/wearApp-release-unsigned.apk
"$apksigner" verify --print-certs "$temporary/signed.apk" | grep -q "SHA-256 digest: $certificate" || fail "the APK wasn't signed properly"
mv "$temporary/signed.apk" "$apk"
chmod 644 "$apk"

cat << END

KitchenLab for the watch $version:

  $apk

Install it on the connected watch (README.md, "Watch app"):

  adb devices
  adb -s <watch> install -r "$apk"
END
