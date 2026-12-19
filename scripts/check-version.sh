#!/usr/bin/env bash
# app/build.gradle.kts の versionName と versionCode を確認する。
# versionName は MAJOR.MINOR.PATCH、versionCode は MAJOR*10000 + MINOR*100 + PATCH（docs/release.md）。
# 成功すると、versionName を標準出力に出す。CI と release.yml の両方で使う。
set -euo pipefail

gradle="${1:-app/build.gradle.kts}"
version="$(sed -n 's/.*versionName = "\(.*\)".*/\1/p' "$gradle")"
code="$(sed -n 's/^ *versionCode = \([0-9][0-9]*\)$/\1/p' "$gradle")"

if ! [[ "$version" =~ ^([0-9]+)\.([0-9]+)\.([0-9]+)$ ]]; then
  echo "::error::versionName($version)が MAJOR.MINOR.PATCH ではありません" >&2
  exit 1
fi
expected=$(( BASH_REMATCH[1] * 10000 + BASH_REMATCH[2] * 100 + BASH_REMATCH[3] ))
if [ "$code" != "$expected" ]; then
  echo "::error::versionCode($code)が versionName($version)から決まる値($expected)と一致しません" >&2
  exit 1
fi
echo "$version"
