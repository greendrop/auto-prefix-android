#!/usr/bin/env bash
# 署名済みのリリース APK を検査する。使い方: scripts/verify-release.sh <apk>
# 確認すること: 署名（apksigner）、uses-permission がないこと、バックアップが無効であること。
set -euo pipefail

apk="${1:?usage: verify-release.sh <apk>}"
test -f "$apk"

sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
test -n "$sdk" || { echo "ANDROID_HOME を設定してください" >&2; exit 1; }
bt="$(find "$sdk/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -n 1)"
test -n "$bt" || { echo "build-tools が見つかりません" >&2; exit 1; }

echo "== apksigner verify =="
"$bt/apksigner" verify --verbose --print-certs "$apk"

echo "== uses-permission =="
badging="$("$bt/aapt2" dump badging "$apk")"
if grep -n "^uses-permission" <<<"$badging"; then
  echo "error: uses-permission が含まれています" >&2
  exit 1
fi
echo "なし"

echo "== allowBackup =="
manifest="$("$bt/aapt2" dump xmltree --file AndroidManifest.xml "$apk")"
line="$(grep "allowBackup" <<<"$manifest" || true)"
echo "${line:-allowBackup の指定なし}"
if ! grep -q "allowBackup.*=false" <<<"$line"; then
  echo "error: allowBackup が false ではありません" >&2
  exit 1
fi

echo "== version =="
grep -m1 "^package:" <<<"$badging"
echo "OK"
