# リリース手順

v* のタグを push すると、GitHub Actions（`.github/workflows/release.yml`）が署名済みの APK を作り、ドラフトのプレリリースを作る。実機で確認してから、手動で公開する。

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

- CI の鍵は、リポジトリの Environment `release`（Required reviewers を設定する）の Secrets に置く。リポジトリ全体の Secrets には置かない。Secrets は次の 4 つ。
  - `AUTOPREFIX_KEYSTORE_BASE64`: `base64 < autoprefix-release.jks` の出力
  - `AUTOPREFIX_KEYSTORE_PASSWORD`・`AUTOPREFIX_KEY_ALIAS`・`AUTOPREFIX_KEY_PASSWORD`
- 守りは次の 3 つで固める。Environment は名前のパターンしか制限できず、「タグが `main` の履歴にあること」の確認は、ワークフロー自身（`Check tag`）にあるだけだからである。
  - Required reviewers が、承認の前に、タグのコミットの `release.yml` を読む。
  - Ruleset で、`v*` のタグの作成・更新・削除を管理者だけに制限する。
  - `main` を保護する（PR とレビューが必須、force push の禁止）。
- バックアップ: 鍵ファイルとパスワードを、暗号化した保管先（パスワードマネージャーと、暗号化した外部媒体など）の 2 か所以上に置く。Secrets は読み出せないので、Secrets だけをバックアップにしない。鍵を失うと、同じ署名の更新を配れなくなる。
- 漏えいしたとき: Environment の Secrets を削除し、新しい鍵を作り、新しい鍵で署名した版を案内する（署名が変わるため、利用者は再インストールが必要になる）。旧い鍵の APK を GitHub Releases から削除し、README と Release に経緯を書く。
- ローカルで署名するときは、環境変数 `AUTOPREFIX_KEYSTORE`・`AUTOPREFIX_KEYSTORE_PASSWORD`・`AUTOPREFIX_KEY_ALIAS`・`AUTOPREFIX_KEY_PASSWORD` を渡して `./gradlew assembleRelease` を実行する（未設定なら署名なしの APK になる）。`scripts/verify-release.sh <apk>` で検査できる。

## 手順

1. 版を更新する PR を作る。`app/build.gradle.kts` の `versionName`・`versionCode` を直す。CI が通ったら `main` にマージする。
2. `main` の最新にタグを付けて push する。

```sh
git switch main && git pull
git tag -a v0.1.0 -m "v0.1.0" && git push origin v0.1.0
```

3. `release` ワークフローが起動する。Required reviewers の承認後、次を行う。
   - タグが `main` の履歴にあり、`versionName` と一致することを確認する。
   - 単体テスト・lint・`assembleRelease`（R8 の最適化あり）を実行し、署名する。
   - `scripts/verify-release.sh` で、署名（`apksigner`）、`uses-permission` がないこと、`allowBackup="false"` を確認する。
   - `autoprefix-X.Y.Z.apk` と SHA-256 のチェックサムを、ドラフトのリリース（0.x は prerelease）に添付する。
4. ドラフトの APK を実機にインストールして確認する。日常利用の版の確認とは別に行う。
   - ロールの取得、プレフィックスの付与、発信時の選択ダイアログ、診断、言語の切り替え。
   - `CallRedirectionService` とダイアログの Activity が、最適化で壊れていないこと。
   - 実発信は、自分の別回線か了承を得た相手に、短時間・最小回数で行う。緊急通報番号（110・118・119）には発信しない。
   - 結果は [device-compatibility.md](device-compatibility.md) に記録する（実在の番号は書かない）。
5. 問題がなければ、ドラフトを公開する（`gh release edit vX.Y.Z --draft=false`、または Web）。問題があれば、ドラフトとタグを削除して直す。

## 失敗したとき

- 一時的な失敗（ネットワークなど）: Actions の画面で、そのタグの Run を「Re-run jobs」で再実行する。手動実行（`workflow_dispatch`）は設けない。
- 再実行は、タグ時点のコミットのワークフローで動く。`release.yml` やコードを直した場合は、ドラフトとタグを削除し、直した `main` にタグを付け直す（`git tag -d vX.Y.Z && git push origin :refs/tags/vX.Y.Z`、そのあと手順 2）。
- 途中で失敗して、ドラフトのリリースだけが作られた場合は、再実行の前にドラフトを削除する（`gh release delete vX.Y.Z`）。同じタグのリリースがあると、`gh release create` が失敗する。

## リリースノート

ワークフローが、ドラフトの本文を自動で作る。

- 先頭: チェックサム（SHA-256）、動作確認した端末へのリンク、既知の問題の欄（日本語と English）。
- 続き: 前のタグから今回のタグまでにマージした PR の一覧（GitHub の自動生成）。分類は `.github/release.yml`（ラベルで、機能・修正・文書・依存と CI・その他）。

公開の前に、ドラフトの本文を読んで直す。端末へのリンクは、タグ時点の `docs/device-compatibility.md` を指す（実機の確認の結果を記録したら、その PR をタグより前にマージしておく）。自動生成には PR のタイトルとユーザー名が載る。

- 「既知の問題」を書く（なければ「なし / None」）。
- PR のタイトルは日本語のまま載る。利用者に見えない変更（CI など）は削ってよい。
- 特定の事業者・料金・割引は書かない。番号・個人情報も書かない。

## 試しのリリース

公開の前に、非公開のリポジトリでプレリリースを 1 回作り、上の手順どおりに署名済みの APK を実機へインストールできることを確認する。
