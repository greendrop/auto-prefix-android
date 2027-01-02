#!/usr/bin/env bash
# Google Play のリリースノート（docs/play/release-notes/）を検査する（docs/release.md）。
# 使い方: scripts/check-release-notes.sh [<比較元のコミット>]
# 確認すること: 日本語と English の両方があり、空でなく、各 500 文字以内であること。
# 比較元を渡すと、versionName が比較元から変わったのにリリースノートを直していない場合も失敗する。
set -euo pipefail

cd "$(dirname "$0")/.."

base="${1:-}"
gradle=app/build.gradle.kts
files=(docs/play/release-notes/ja-JP.txt docs/play/release-notes/en-US.txt)
failed=0

for file in "${files[@]}"; do
  if [ ! -f "$file" ]; then
    echo "::error::$file がありません" >&2
    failed=1
    continue
  fi
  # 前後の空白と改行を除いた Unicode の文字数（ロケールに左右されないように python で数える）
  length="$(python3 -I -c 'import sys; print(len(open(sys.argv[1], encoding="utf-8").read().strip()))' "$file")"
  if [ "$length" -eq 0 ] || [ "$length" -gt 500 ]; then
    echo "::error::$file は $length 文字です（1〜500 文字にしてください）" >&2
    failed=1
  fi
done

if [ -n "$base" ]; then
  before="$(git show "$base:$gradle" | sed -n 's/.*versionName = "\(.*\)".*/\1/p')"
  after="$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' "$gradle")"
  if [ "$before" != "$after" ]; then
    for file in "${files[@]}"; do
      if git diff --quiet "$base" -- "$file"; then
        echo "::error::versionName を $before から $after に変えましたが、$file が変わっていません" >&2
        failed=1
      fi
    done
  fi
fi

exit "$failed"
