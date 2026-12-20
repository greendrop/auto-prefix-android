# リリース手順

署名は手元で行い、署名済みの APK を GitHub Releases に載せる。署名鍵は CI に置かない。

## 版の付け方

- `versionName` は `MAJOR.MINOR.PATCH`（最初は `0.1.0`）。0.x はプレリリース。
- `versionCode = MAJOR * 10000 + MINOR * 100 + PATCH`（0.1.0 → 100、0.2.3 → 203、1.0.0 → 10000）。必ず前の版より大きくする。
- 版は `app/build.gradle.kts` の `defaultConfig` で更新する。

## 署名鍵

- 鍵は Git に置かない（`.gitignore` で `*.jks`・`*.keystore`・`*.p12` を除外）。
- 作成例（リポジトリの外で行う）:

```sh
keytool -genkeypair -v -keystore ~/secure/autoprefix-release.jks \
  -alias autoprefix -keyalg RSA -keysize 4096 -validity 9125
```

- バックアップ: 鍵ファイルとパスワードを、暗号化した保管先（パスワードマネージャーと、暗号化した外部媒体など）の 2 か所以上に置く。鍵を失うと、同じ署名の更新を配れなくなる。
- 漏えいしたとき: 新しい鍵を作り、新しい鍵で署名した版を案内する（署名が変わるため、利用者は再インストールが必要になる）。旧い鍵の APK を GitHub Releases から削除し、README と Release に経緯を書く。
- ビルド時に、次の環境変数で鍵を渡す（未設定なら署名なしの APK になる）:
  `AUTOPREFIX_KEYSTORE`・`AUTOPREFIX_KEYSTORE_PASSWORD`・`AUTOPREFIX_KEY_ALIAS`・`AUTOPREFIX_KEY_PASSWORD`

## 手順

1. 版を更新する PR を作り、`main` にマージする。`./gradlew testDebugUnitTest lintDebug assembleDebug` が通ることを確認する。
2. 署名済みのリリース APK を作る。パスワードはシェルの履歴に残さない（`read -s` などで入力する）。

```sh
export AUTOPREFIX_KEYSTORE=~/secure/autoprefix-release.jks
export AUTOPREFIX_KEY_ALIAS=autoprefix
read -rs AUTOPREFIX_KEYSTORE_PASSWORD; export AUTOPREFIX_KEYSTORE_PASSWORD
read -rs AUTOPREFIX_KEY_PASSWORD; export AUTOPREFIX_KEY_PASSWORD
./gradlew assembleRelease
```

3. 成果物を検査する。`apksigner` の署名検証、`uses-permission` がないこと、`allowBackup="false"` を確認する。

```sh
scripts/verify-release.sh app/build/outputs/apk/release/app-release.apk
```

4. リリースビルド（R8 の最適化あり）を実機で確認する。日常利用の版の確認とは別に行う。
   - ロールの取得、プレフィックスの付与、発信時の選択ダイアログ、診断、言語の切り替え。
   - `CallRedirectionService` とダイアログの Activity が、最適化で壊れていないこと。
   - 実発信は、自分の別回線か了承を得た相手に、短時間・最小回数で行う。緊急通報番号（110・118・119）には発信しない。
   - 結果は [device-compatibility.md](device-compatibility.md) に記録する（実在の番号は書かない）。
5. 配布用の名前にして、チェックサムを作る。

```sh
cp app/build/outputs/apk/release/app-release.apk autoprefix-0.1.0.apk
shasum -a 256 autoprefix-0.1.0.apk > autoprefix-0.1.0.apk.sha256
```

6. タグを付け、GitHub Releases に載せる（0.x は `--prerelease`）。

```sh
git tag -a v0.1.0 -m "v0.1.0" && git push origin v0.1.0
gh release create v0.1.0 autoprefix-0.1.0.apk autoprefix-0.1.0.apk.sha256 \
  --prerelease --title "v0.1.0" --notes-file release-notes.md
```

## リリースノートの書き方

- 日本語と English の両方で書く。
- 見出し: 変更点・既知の問題・動作確認した端末（[device-compatibility.md](device-compatibility.md) へのリンク）。
- 利用者に見える変更だけを書く。特定の事業者・料金・割引は書かない。番号・個人情報も書かない。
- SHA-256 を本文にも載せる。

## 試しのリリース

公開の前に、非公開のリポジトリでプレリリースを 1 回作り、上の手順どおりに署名済みの APK を実機へインストールできることを確認する。
