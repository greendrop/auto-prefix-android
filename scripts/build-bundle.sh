#!/usr/bin/env bash
# Google Play に出す .aab を作り、アップロード鍵で署名する（docs/release.md）。
# 使い方: 次の 4 つの環境変数を設定して scripts/build-bundle.sh を実行する。
#   AUTOPREFIX_UPLOAD_KEYSTORE（絶対パス）・AUTOPREFIX_UPLOAD_KEYSTORE_PASSWORD・
#   AUTOPREFIX_UPLOAD_KEY_ALIAS・AUTOPREFIX_UPLOAD_KEY_PASSWORD
# GitHub Releases の APK の署名鍵（AUTOPREFIX_KEYSTORE など）は使わない。
set -euo pipefail

for name in AUTOPREFIX_UPLOAD_{KEYSTORE,KEYSTORE_PASSWORD,KEY_ALIAS,KEY_PASSWORD}; do
  test -n "${!name:-}" || { echo "error: $name を設定してください" >&2; exit 1; }
done
case "$AUTOPREFIX_UPLOAD_KEYSTORE" in
  /*) ;;
  *) echo "error: AUTOPREFIX_UPLOAD_KEYSTORE は絶対パスで指定してください" >&2; exit 1 ;;
esac
test -f "$AUTOPREFIX_UPLOAD_KEYSTORE" || { echo "error: アップロード鍵がありません" >&2; exit 1; }

cd "$(dirname "$0")/.."

# build.gradle.kts の release の署名設定に、アップロード鍵を渡す
AUTOPREFIX_KEYSTORE="$AUTOPREFIX_UPLOAD_KEYSTORE" \
AUTOPREFIX_KEYSTORE_PASSWORD="$AUTOPREFIX_UPLOAD_KEYSTORE_PASSWORD" \
AUTOPREFIX_KEY_ALIAS="$AUTOPREFIX_UPLOAD_KEY_ALIAS" \
AUTOPREFIX_KEY_PASSWORD="$AUTOPREFIX_UPLOAD_KEY_PASSWORD" \
  ./gradlew bundleRelease --console=plain

aab=app/build/outputs/bundle/release/app-release.aab

echo "== jarsigner =="
# 署名がない場合も jarsigner は成功で終わるので、出力で判定する
signature="$(LC_ALL=C jarsigner -J-Duser.language=en -verify "$aab")"
grep -q "jar verified" <<<"$signature" || { echo "error: 署名されていません" >&2; exit 1; }
keytool -J-Duser.language=en -printcert -jarfile "$aab" | grep -E "Owner:|SHA256:"

echo "== uses-permission =="
# .aab のマニフェストは protobuf なので、要素名の文字列を探す
# パイプで grep -q に渡すと、unzip が SIGPIPE で失敗して素通りすることがあるので、ファイルに出す
manifest="$(mktemp)"
trap 'rm -f "$manifest"' EXIT
unzip -p "$aab" base/manifest/AndroidManifest.xml >"$manifest"
if LC_ALL=C grep -a -q "uses-permission" "$manifest"; then
  echo "error: uses-permission が含まれています" >&2
  exit 1
fi
echo "なし"
echo "OK: $aab"
