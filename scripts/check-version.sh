#!/usr/bin/env bash
# app/build.gradle.kts の versionName と versionCode を確認する。
# versionName は MAJOR.MINOR.PATCH、versionCode は MAJOR*10000 + MINOR*100 + PATCH（docs/release.md）。
# 成功すると、versionName を標準出力に出す。CI と release.yml の両方で使う。
set -euo pipefail

gradle="${1:-app/build.gradle.kts}"
version="$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' "$gradle")"
# 行末のコメントがあっても読む
code="$(sed -n 's/^ *versionCode = \([0-9][0-9]*\)\( *\/\/.*\)\{0,1\}$/\1/p' "$gradle")"

if [ -z "$code" ]; then
  echo "::error::$gradle から versionCode（整数のリテラル）を読めません" >&2
  exit 1
fi
# 先頭に 0 を付けない（08 は算術で 8 進数として誤る）
num='(0|[1-9][0-9]*)'
if ! [[ "$version" =~ ^$num\.$num\.$num$ ]]; then
  echo "::error::versionName($version)が MAJOR.MINOR.PATCH（先頭に 0 を付けない数字）ではありません" >&2
  exit 1
fi
expected=$(( BASH_REMATCH[1] * 10000 + BASH_REMATCH[2] * 100 + BASH_REMATCH[3] ))
if [ "$code" != "$expected" ]; then
  echo "::error::versionCode($code)が versionName($version)から決まる値($expected)と一致しません" >&2
  exit 1
fi
echo "$version"
