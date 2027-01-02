#!/usr/bin/env bash
# 署名済みの .aab を、リリースノート付きで Google Play の内部テストに出す（docs/release.md）。
# 使い方: PLAY_ACCESS_TOKEN を設定して scripts/upload-play.sh <aab>
# トークンのスコープは https://www.googleapis.com/auth/androidpublisher。
# 本番などの他のトラックは変えない。同じ versionCode が Play にあるときは、何も変えずに失敗する。
set -euo pipefail

aab="${1:?usage: upload-play.sh <aab>}"
: "${PLAY_ACCESS_TOKEN:?PLAY_ACCESS_TOKEN を設定してください}"
aab="$(cd "$(dirname "$aab")" && pwd)/$(basename "$aab")"
test -f "$aab" || { echo "error: $aab がありません" >&2; exit 1; }

cd "$(dirname "$0")/.."

scripts/check-release-notes.sh
version="$(scripts/check-version.sh)"
IFS=. read -r major minor patch <<<"$version"
code=$((major * 10000 + minor * 100 + patch))

package=link.greendrop.autoprefix
host=https://androidpublisher.googleapis.com
api="$host/androidpublisher/v3/applications/$package/edits"

# トークンは、コマンドの引数に出さないように、ファイルディスクリプタで渡す
# 失敗したときは、API のエラーの本文を標準エラー出力に出す（呼び出し側が標準出力を受け取るため）
request() {
  local body
  if ! body="$(curl --silent --show-error --fail-with-body --max-time 300 \
    -H @<(printf 'Authorization: Bearer %s\n' "$PLAY_ACCESS_TOKEN") "$@")"; then
    printf '%s\n' "$body" >&2
    return 1
  fi
  printf '%s\n' "$body"
}

# 変更は edit にまとめ、最後の commit まで Play には反映されない
edit="$(request -X POST -H 'Content-Type: application/json' -d '{}' "$api" | jq -er .id)"

bundles="$(request "$api/$edit/bundles")"
if jq -e --argjson code "$code" 'any(.bundles[]?; .versionCode == $code)' <<<"$bundles" >/dev/null; then
  echo "::error::versionCode $code は Play にアップロード済みです。内容を変えた場合は、バージョンを上げてください（docs/release.md の「失敗したとき」）" >&2
  exit 1
fi

uploaded="$(request -X POST -H 'Content-Type: application/octet-stream' --data-binary "@$aab" \
  "$host/upload/androidpublisher/v3/applications/$package/edits/$edit/bundles?uploadType=media" |
  jq -er .versionCode)"
if [ "$uploaded" != "$code" ]; then
  echo "::error::アップロードした .aab の versionCode($uploaded)が $code と違います" >&2
  exit 1
fi

# 内部テストのトラック名は qa
track="$(jq -n \
  --arg name "$version" \
  --arg code "$code" \
  --rawfile ja docs/play/release-notes/ja-JP.txt \
  --rawfile en docs/play/release-notes/en-US.txt \
  'def trim: sub("^\\s+"; "") | sub("\\s+$"; "");
   {track: "qa", releases: [{name: $name, versionCodes: [$code], status: "completed",
     releaseNotes: [{language: "ja-JP", text: ($ja | trim)}, {language: "en-US", text: ($en | trim)}]}]}')"
request -X PUT -H 'Content-Type: application/json' -d "$track" "$api/$edit/tracks/qa" >/dev/null

# 審査中の申請があるときは、取り下げずに失敗させる
request -X POST "$api/$edit:commit?changesInReviewBehavior=ERROR_IF_IN_REVIEW" >/dev/null
echo "内部テストに ${version}（versionCode ${code}）を出しました"
