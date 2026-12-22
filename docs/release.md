# リリース手順

版（`versionName`）を上げた変更が `main` に入ると、GitHub Actions（`.github/workflows/release.yml`）が、その版のタグとリリースがまだなければ、承認のあとで署名済みの APK を作り、ドラフトのリリースを作る。タグは手で打たない。ドラフトを公開するときに、ビルドしたコミットに作られる。実機で確認してから、手動で公開する。

## 版の付け方

- `versionName` は `MAJOR.MINOR.PATCH`（最初は `0.1.0`）。0.x も正式なリリースにする（`v0.1.0` だけはプレリリース）。
- `versionCode = MAJOR * 10000 + MINOR * 100 + PATCH`（0.1.0 → 100、0.2.3 → 203、1.0.0 → 10000）。必ず前の版より大きくする。
- 版は `app/build.gradle.kts` の `defaultConfig` で更新する。`scripts/check-version.sh` が、`versionName` が `MAJOR.MINOR.PATCH` であることと、`versionCode` が上の式の値と一致することを確認する。CI（`ci.yml`）の PR で同じ検査をするので、`main` にマージしたあとの `release` ワークフローでは失敗しない。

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
- 守りは次の 3 つで固める。ワークフローは、`main` への push と手動実行で動く。手動実行の `check` ジョブの `main` の条件は、ブランチ上で書き換えられるので、本当の守りは Environment の設定である（必須）。`main` に入れられる人が、署名の権限を持つことになる。
  - `main` を保護する（PR とレビューが必須、force push の禁止）。
  - Required reviewers が、承認の前に、ビルドされるコミットの `release.yml` と `build.gradle.kts` を読む。
  - Environment `release` の Deployment branches を `main` だけにする（手動実行を許すので必須。ブランチ上のワークフローで署名の Secrets を読ませない）。Ruleset で、`v*` のタグの作成・更新・削除を管理者だけに制限する（タグは公開時に GitHub が作る。手でタグを打たせない）。
- バックアップ: 鍵ファイルとパスワードを、暗号化した保管先（パスワードマネージャーと、暗号化した外部媒体など）の 2 か所以上に置く。Secrets は読み出せないので、Secrets だけをバックアップにしない。鍵を失うと、同じ署名の更新を配れなくなる。
- 漏えいしたとき: Environment の Secrets を削除し、新しい鍵を作り、新しい鍵で署名した版を案内する（署名が変わるため、利用者は再インストールが必要になる）。旧い鍵の APK を GitHub Releases から削除し、README と Release に経緯を書く。
- ローカルで署名するときは、環境変数 `AUTOPREFIX_KEYSTORE`・`AUTOPREFIX_KEYSTORE_PASSWORD`・`AUTOPREFIX_KEY_ALIAS`・`AUTOPREFIX_KEY_PASSWORD` を渡して `./gradlew assembleRelease` を実行する（未設定なら署名なしの APK になる）。`scripts/verify-release.sh <apk>` で検査できる。

## 手順

1. 版を更新する PR を作る。`app/build.gradle.kts` の `versionName`・`versionCode` を直す。CI が通ったら `main` にマージする。
2. `main` への push で `release` ワークフローが起動する（`app/build.gradle.kts` が変わったときだけ）。タグは打たない。`app/build.gradle.kts` を変えずに動かしたいとき（初回のリリース、失敗後の再実行など）は、Actions の画面か `gh workflow run release.yml --ref main` で手動実行する。入力はなく、`main` の最新だけが対象で、同じ検査を通る。
   - `check` ジョブ（Secrets なし）: `versionName`・`versionCode` を確認し、`vX.Y.Z` のリリース（ドラフトを含む）が既にあれば、ここで止める。
   - Required reviewers が承認すると、`release` ジョブが動く。
3. `release` ジョブ:
   - 単体テスト・lint・`assembleRelease`（R8 の最適化あり）を実行し、署名する。
   - `scripts/verify-release.sh` で、署名（`apksigner`）、`uses-permission` がないこと、`allowBackup="false"` を確認する。
   - `autoprefix-X.Y.Z.apk` と SHA-256 のチェックサムを、ドラフトのリリースに添付する。
4. ドラフトの APK を実機にインストールして確認する。日常利用の版の確認とは別に行う。CI は、署名した APK が実機で起動することを確かめないためである。
   - 簡易の確認（毎回）: 前の版に上書きインストールして起動する。自分の別回線に発信し、選択ダイアログが出たらキャンセルする。
   - 全項目の確認: 前のリリースから、発信の処理・判定・ダイアログ、`AndroidManifest.xml` の宣言、ビルド設定（R8 と `app/src/main/keepRules/` のルールなど）、`targetSdk`、依存ライブラリのどれかを変えたときに行う。
     - ロールの取得、プレフィックスの付与、発信時の選択ダイアログ、「プレフィックスなし」、時間切れ、診断、言語の切り替え。
     - `CallRedirectionService` とダイアログの Activity が、最適化で壊れていないこと。
   - 直した不具合があれば、直っていることも確認する。
   - 実発信は、自分の別回線か了承を得た相手に、短時間・最小回数で行う。緊急通報番号（110・118・119）には発信しない。
   - [device-compatibility.md](device-compatibility.md) は、版ごとには更新しない。機種や Android のバージョンが増えたとき、結果が変わったときに直す（実在の番号は書かない）。
5. 問題がなければ、ドラフトを公開する（`gh release edit vX.Y.Z --draft=false`、または Web）。タグは、このときに、ビルドしたコミットへ作られる。公開したら、「Latest」になっていることを確認する。問題があれば、ドラフトを削除して直す（「失敗したとき」）。

## 失敗したとき

- 一時的な失敗（ネットワークなど）: Actions の画面で、その Run を「Re-run jobs」で再実行する。再実行は、元の `main` のコミットを、そのコミットのワークフローでビルドする。`main` の最新でやり直したいときは、手動実行する。
- 途中で失敗して、ドラフトのリリースだけが作られた場合は、再実行の前にドラフトを削除する（`gh release delete vX.Y.Z`）。ドラフトがあると、`check` ジョブが「作らない」と判断する。
- 実機の確認で問題が見つかったとき: ドラフトを削除し、直す PR を `main` に入れる。版は、公開前なら上げずに、手動実行でドラフトを作り直してよい（同じ版のリリースが無いことが条件）。公開したあとは、次の版を出す。

## リリースノート

ワークフローが、ドラフトの本文を自動で作る。

- 先頭: チェックサム（SHA-256）、動作確認した端末へのリンク、既知の問題の欄（日本語と English）。
- 続き: 前のタグから今回のコミットまでにマージした PR の一覧（GitHub の自動生成）。分類は `.github/release.yml`（ラベルで、機能・修正・文書・依存と CI・その他）。

公開の前に、ドラフトの本文を読んで直す。端末へのリンクは、`main` の `docs/device-compatibility.md` を指す。自動生成には PR のタイトルとユーザー名が載る。

- 「既知の問題」を書く（なければ「なし / None」）。
- PR のタイトルは日本語のまま載る。利用者に見えない変更（CI など）は削ってよい。
- 特定の事業者・料金・割引は書かない。番号・個人情報も書かない。

## 試しのリリース

公開の前に、非公開のリポジトリで試しのリリースを 1 回作り、上の手順どおりに署名済みの APK を実機へインストールできることを確認する。
