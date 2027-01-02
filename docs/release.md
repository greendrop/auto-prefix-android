# リリース手順

バージョン（`versionName`）を上げた変更が `main` に入ると、GitHub Actions（`.github/workflows/release.yml`）が、そのバージョンのタグとリリースがまだなければ、承認のあとで署名済みの APK を作り、ドラフトのリリースを作る。あわせて、署名済みの .aab をリリースノート付きで Google Play の内部テストに出す（[Google Play](#google-play)）。タグは手で打たない。ドラフトを公開するときに、ビルドしたコミットに作られる。実機で確認してから、手動で公開する。

## バージョンの付け方

- `versionName` は `MAJOR.MINOR.PATCH`（最初は `0.1.0`）。0.x も正式なリリースにする（`v0.1.0` だけはプレリリース）。
- `versionCode = MAJOR * 10000 + MINOR * 100 + PATCH`（0.1.0 → 100、0.2.3 → 203、1.0.0 → 10000）。必ず前のバージョンより大きくする。
- バージョンは `app/build.gradle.kts` の `defaultConfig` で更新する。`scripts/check-version.sh` が、`versionName` が `MAJOR.MINOR.PATCH` であることと、`versionCode` が上の式の値と一致することを確認する。CI（`ci.yml`）の PR で同じ検査をするので、`main` にマージしたあとの `release` ワークフローでは失敗しない。

### どの桁を上げるか

| 変更の内容 | 上げる桁 | 例 |
| --- | --- | --- |
| 使い方や動作が変わる機能の追加・変更 | MINOR | 0.1.2 → 0.2.0 |
| 不具合の修正、小さな改善、依存の更新 | PATCH | 0.1.2 → 0.1.3 |

- コミットの種類（`feat:` など）だけで機械的に決めず、変更の内容で判断する。
- 文書や CI だけの変更では、バージョンを上げない（必要があって上げるのはよい）。
- 1.0.0 にする基準は、[decisions.md](decisions.md) の G7。

## 署名鍵

- 鍵は Git に置かない（`.gitignore` で `*.jks`・`*.keystore`・`*.p12` を除外）。
- 作成例（リポジトリの外で行う）:

```sh
keytool -genkeypair -v -keystore ~/secure/autoprefix-release.jks \
  -alias autoprefix -keyalg RSA -keysize 4096 -validity 9125
```

- CI の鍵は、リポジトリの Environment `release`（Required reviewers を設定する）の Secrets に置く。リポジトリ全体の Secrets には置かない。APK の署名の Secrets は次の 4 つ（Play 用は [Google Play](#google-play)）。
  - `AUTOPREFIX_KEYSTORE_BASE64`: `base64 < autoprefix-release.jks` の出力
  - `AUTOPREFIX_KEYSTORE_PASSWORD`・`AUTOPREFIX_KEY_ALIAS`・`AUTOPREFIX_KEY_PASSWORD`
- 守りは次の 3 つで固める。ワークフローは、`main` への push と手動実行で動く。手動実行の `check` ジョブの `main` の条件は、ブランチ上で書き換えられるので、本当の守りは Environment の設定である（必須）。`main` に入れられる人が、署名の権限を持つことになる。
  - `main` を保護する（PR とレビューが必須、force push の禁止）。
  - Required reviewers が、承認の前に、ビルドされるコミットの `release.yml` と `build.gradle.kts` を読む。
  - Environment `release` の Deployment branches を `main` だけにする（手動実行を許すので必須。ブランチ上のワークフローで署名の Secrets を読ませない）。Ruleset で、`v*` のタグの作成・更新・削除を管理者だけに制限する（タグは公開時に GitHub が作る。手でタグを打たせない）。
- バックアップ: 鍵ファイルとパスワードを、暗号化した保管先（パスワードマネージャーと、暗号化した外部媒体など）の 2 か所以上に置く。Secrets は読み出せないので、Secrets だけをバックアップにしない。鍵を失うと、同じ署名の更新を配れなくなる。
- 漏えいしたとき: Environment の Secrets を削除し、新しい鍵を作り、新しい鍵で署名したバージョンを案内する（署名が変わるため、利用者は再インストールが必要になる）。旧い鍵の APK を GitHub Releases から削除し、README と Release に経緯を書く。
- ローカルで署名するときは、環境変数 `AUTOPREFIX_KEYSTORE`・`AUTOPREFIX_KEYSTORE_PASSWORD`・`AUTOPREFIX_KEY_ALIAS`・`AUTOPREFIX_KEY_PASSWORD` を渡して `./gradlew assembleRelease` を実行する（未設定なら署名なしの APK になる）。`scripts/verify-release.sh <apk>` で検査できる。

## 手順

1. バージョンを更新する PR を作る。`app/build.gradle.kts` の `versionName`・`versionCode` と、[Play のリリースノート](#play-のリリースノート)を直す。CI が通ったら `main` にマージする。AI エージェントには「バージョンを上げる PR を作って」と指示できる（`.agents/skills/release-pr/`）。
2. `main` への push で `release` ワークフローが起動する（`app/build.gradle.kts` が変わったときだけ）。タグは打たない。`app/build.gradle.kts` を変えずに動かしたいとき（初回のリリース、失敗後の再実行など）は、Actions の画面か `gh workflow run release.yml --ref main` で手動実行する。入力はなく、`main` の最新だけが対象で、同じ検査を通る。
   - `check` ジョブ（Secrets なし）: `versionName`・`versionCode` を確認し、`vX.Y.Z` のリリース（ドラフトを含む）が既にあれば、ここで止める。
   - Required reviewers が承認すると、`release` ジョブが動く。
3. `release` ジョブ:
   - 単体テスト・lint・`assembleRelease`（R8 の最適化あり）を実行し、署名する。
   - `scripts/verify-release.sh` で、署名（`apksigner`）、`uses-permission` がないこと、`allowBackup="false"` を確認する。
   - アップロード鍵で署名した .aab を作る（`scripts/build-bundle.sh`。署名と、`uses-permission` がないことを確認する）。
   - `autoprefix-X.Y.Z.apk` と SHA-256 のチェックサムを、ドラフトのリリースに添付する。
   - .aab とリリースノートを、Play の内部テストに出す（`scripts/upload-play.sh`）。Environment の変数がないときは、.aab と内部テストを飛ばして警告を出す。
4. ドラフトの APK を実機にインストールして確認する。日常利用しているバージョンの確認とは別に行う。CI は、署名した APK が実機で起動することを確かめないためである。
   - 簡易の確認（毎回）: 前のバージョンに上書きインストールして起動する。自分の別回線に発信し、選択ダイアログが出たらキャンセルする。
   - 全項目の確認: 前のリリースから、発信の処理・判定・ダイアログ、`AndroidManifest.xml` の宣言、ビルド設定（R8 と `app/src/main/keepRules/` のルールなど）、`targetSdk`、依存ライブラリのどれかを変えたときに行う。
     - ロールの取得、プレフィックスの付与、発信時の選択ダイアログ、「プレフィックスなし」、時間切れ、診断、言語の切り替え。
     - `CallRedirectionService` とダイアログの Activity が、最適化で壊れていないこと。
   - 直した不具合があれば、直っていることも確認する。
   - 実発信は、自分の別回線か了承を得た相手に、短時間・最小回数で行う。緊急通報番号（110・118・119）には発信しない。
   - [device-compatibility.md](device-compatibility.md) は、アプリのバージョンごとには更新しない。機種や Android のバージョンが増えたとき、結果が変わったときに直す（実在の番号は書かない）。
5. 問題がなければ、ドラフトを公開する（`gh release edit vX.Y.Z --draft=false`、または Web）。タグは、このときに、ビルドしたコミットへ作られる。公開したら、「Latest」になっていることを確認する。問題があれば、ドラフトを削除して直す（「失敗したとき」）。

## 失敗したとき

- 一時的な失敗（ネットワークなど）: Actions の画面で、その Run を「Re-run jobs」で再実行する。再実行は、元の `main` のコミットを、そのコミットのワークフローでビルドする。`main` の最新でやり直したいときは、手動実行する。
- 途中で失敗して、ドラフトのリリースだけが作られた場合は、再実行の前にドラフトを削除する（`gh release delete vX.Y.Z`）。ドラフトがあると、`check` ジョブが「作らない」と判断する。Play へのアップロードだけが失敗した場合も、同じ手順でやり直す（commit の前に失敗した変更は、Play に残らない）。
- 実機の確認で問題が見つかったとき: ドラフトを削除し、直す PR を `main` に入れる。バージョンは、公開前なら上げずに、手動実行でドラフトを作り直してよい（同じバージョンのリリースが無いことが条件）。公開したあとは、次のバージョンを出す。
- **Play にアップロードした `versionCode` は、もう使えない**。内部テストに出したあとで直すときは、公開前でもバージョン（PATCH）を上げる。同じ `versionCode` が Play にあると、`scripts/upload-play.sh` は何も変えずに失敗する（黙って飛ばすと、直していない .aab が内部テストに残るため）。アプリを変えずにドラフトだけを作り直した場合も、この失敗になる。ドラフトは作られているので、Play の内容が正しければ、そのままでよい。
- 本番などの審査中に内部テストへの commit が拒否された場合は、審査が終わってから、ドラフトを削除してやり直す（審査中の申請は取り下げない）。

## GitHub のリリースノート

ワークフローが、ドラフトの本文を自動で作る。

- 先頭: チェックサム（SHA-256）、動作確認した端末へのリンク、既知の問題の欄（日本語と English）。
- 続き: 前のタグから今回のコミットまでにマージした PR の一覧（GitHub の自動生成）。分類は `.github/release.yml`（ラベルで、機能・修正・文書・依存と CI・その他）。

公開の前に、ドラフトの本文を読んで直す。端末へのリンクは、`main` の `docs/device-compatibility.md` を指す。自動生成には PR のタイトルとユーザー名が載る。

- 「既知の問題」を書く（なければ「なし / None」）。
- PR のタイトルは日本語のまま載る。利用者に見えない変更（CI など）は削ってよい。
- 特定の事業者・料金・割引は書かない。番号・個人情報も書かない。

## Play のリリースノート

- 置き場所は `docs/play/release-notes/ja-JP.txt`（日本語）と `en-US.txt`（English）。バージョンを上げる PR で、今回の内容に置き換える。
- 利用者向けに書き、GitHub のリリースノート（PR の一覧）は流用しない。
- 各言語は 500 文字まで（[公式の文書](https://support.google.com/googleplay/android-developer/answer/9859348)）。
- 宣伝や、利用者に操作を求める文は書かない。特定の事業者・料金・割引、番号・個人情報も書かない。
- 内部テストには、ワークフローが登録する。手で出す場合は、Play Console のリリースノート欄に、言語タグで囲んで貼る。
- `scripts/check-release-notes.sh` が、2 つのファイルの文字数を確認する。CI の PR では、`versionName` を変えたのに 2 つのファイルを直していないと失敗する。

```text
<ja-JP>
（ja-JP.txt の内容）
</ja-JP>
<en-US>
（en-US.txt の内容）
</en-US>
```

## Google Play

GitHub Releases の APK とは別に、Play には Android App Bundle（.aab）を出す。`release` ワークフローが、アップロード鍵で署名して内部テストに出す。本番への昇格と、掲載文・画像・申告の変更は、Play Console で手動で行う。掲載は [play/listing.md](play/listing.md)、申告と審査は [play/declarations.md](play/declarations.md)。

### 最初の 1 回

1. Play Console の「デベロッパー アカウント」で、アカウントの種類を確認する。2023-11-13 より後に作った個人アカウントなら、本番の前に、12 人以上が 14 日間続けて参加するクローズドテストが必要（このアプリのアカウントは組織なので、対象外）。
2. アプリを作る（パッケージ名は `link.greendrop.autoprefix`、無料）。まだファイルはアップロードしない。
3. 署名鍵を登録する。新しいアプリは、Google が作る鍵が既定である。そのままにすると、GitHub Releases の APK と署名がそろわず、相互に上書きインストールできない。鍵を変えられるのは、オープンテストか本番にリリースを出すまで。
   - 今の署名鍵の SHA-256 が、GitHub Releases の APK の証明書（`apksigner verify --print-certs`）と同じことを先に確認する。

     ```sh
     keytool -J-Duser.language=en -list -v -keystore ~/secure/autoprefix-release.jks -alias autoprefix | grep SHA256:
     ```

   - 「Google Play による保護」→「Google Play ストアの保護」→「Play アプリ署名の管理」→「鍵を変更」→「手順に沿って、アプリ署名鍵のコピーを提供します。」を選ぶ。「別のアプリと同じ鍵」は選ばない。
   - `pepk.jar` と暗号化用の公開鍵をダウンロードし、リポジトリの外のフォルダに置いて、画面に出るコマンドを実行する。例:

     ```sh
     java -jar ~/secure/play-pepk/pepk.jar \
       --keystore="$HOME/secure/autoprefix-release.jks" --alias=autoprefix \
       --output="$HOME/secure/play-pepk/output.zip" --include-cert --rsa-aes-encryption \
       --encryption-key-path="$HOME/secure/play-pepk/encryption_public_key.pem"
     ```

     パスワードは、聞かれたら入力する（コマンドに書かない）。今の鍵は、キーストアと鍵のパスワードが同じである。
   - `output.zip` をアップロードし、「アプリ署名鍵の証明書」の SHA-256 が同じことを確認してから、`output.zip` を削除する。
4. アップロード鍵を、署名鍵とは別に作る（リポジトリの外）。鍵とパスワードは、署名鍵と同じようにバックアップする。

```sh
keytool -genkeypair -v -keystore ~/secure/autoprefix-upload.jks \
  -alias upload -keyalg RSA -keysize 4096 -validity 9125
keytool -exportcert -rfc -keystore ~/secure/autoprefix-upload.jks -alias upload \
  -file ~/secure/autoprefix-upload.pem
```

5. 「アップロード鍵の証明書」の「アップロード鍵のリセットをリクエスト」から、`autoprefix-upload.pem` を登録する。反映には日数がかかる（2026-12-23 の申請は、2 日後の 12-25 から有効）。画面に出る日時より後に、.aab をアップロードする。
6. ストアの掲載と「アプリのコンテンツ」を入力し、配信する国（日本）と内部テストのテスターを設定する。

### CI の設定（最初の 1 回、オーナーが行う）

認証には、サービス アカウントの鍵ファイルを作らず、GitHub の OIDC（Workload Identity 連携）を使う。

1. Google Cloud のプロジェクトで、API を有効にし、サービス アカウントと連携を作る。サービス アカウントに、Google Cloud のロールは付けない。連携の条件は、このリポジトリ（作り直しや名前の再利用と区別できる ID 付き）の、`main` の `release` Environment に絞る。

```sh
PROJECT_ID=（プロジェクト ID）
PROJECT_NUMBER="$(gcloud projects describe "$PROJECT_ID" --format='value(projectNumber)')"
SA="play-publisher@$PROJECT_ID.iam.gserviceaccount.com"
SUB='repo:greendrop@980971/auto-prefix-android@1494943693:environment:release'

gcloud services enable --project="$PROJECT_ID" \
  iam.googleapis.com sts.googleapis.com iamcredentials.googleapis.com androidpublisher.googleapis.com
gcloud iam service-accounts create play-publisher --project="$PROJECT_ID"
gcloud iam workload-identity-pools create github --project="$PROJECT_ID" --location=global
gcloud iam workload-identity-pools providers create-oidc auto-prefix-android \
  --project="$PROJECT_ID" --location=global --workload-identity-pool=github \
  --issuer-uri='https://token.actions.githubusercontent.com' \
  --attribute-mapping='google.subject=assertion.sub' \
  --attribute-condition="assertion.sub == '$SUB' && assertion.ref == 'refs/heads/main'"
gcloud iam service-accounts add-iam-policy-binding "$SA" --project="$PROJECT_ID" \
  --role=roles/iam.workloadIdentityUser \
  --member="principal://iam.googleapis.com/projects/$PROJECT_NUMBER/locations/global/workloadIdentityPools/github/subject/$SUB"
```

`SUB` の形式は、`gh api repos/greendrop/auto-prefix-android/actions/oidc/customization/sub` の `sub_claim_prefix` で確認できる。

2. Play Console の「ユーザーと権限」で、サービス アカウントのメールアドレスを招待する。このアプリだけを対象に、アプリの権限は「テストトラックへのアプリのリリース」にする。アカウントの権限と、製品版を公開する権限は付けない。
3. Environment `release` に、Secrets と変数を登録する。

| 種類 | 名前 | 値 |
| --- | --- | --- |
| Secret | `AUTOPREFIX_UPLOAD_KEYSTORE_BASE64` | `base64 < autoprefix-upload.jks` の出力 |
| Secret | `AUTOPREFIX_UPLOAD_KEYSTORE_PASSWORD` | アップロード鍵のキーストアのパスワード |
| Secret | `AUTOPREFIX_UPLOAD_KEY_ALIAS` | `upload` |
| Secret | `AUTOPREFIX_UPLOAD_KEY_PASSWORD` | 鍵のパスワード（PKCS12 ではキーストアと同じ） |
| 変数 | `PLAY_WORKLOAD_IDENTITY_PROVIDER` | `projects/（プロジェクト番号）/locations/global/workloadIdentityPools/github/providers/auto-prefix-android` |
| 変数 | `PLAY_SERVICE_ACCOUNT` | サービス アカウントのメールアドレス |

アップロード鍵が漏れたときは、Environment の Secrets を削除し、Play Console でアップロード鍵のリセットを申請する。

### バージョンごとの手順

1. バージョンを上げる（上の「手順」）。`versionCode` は APK と同じで、Play は同じ値を 2 回受け付けない。
2. `release` ワークフローを承認すると、内部テストにリリースノート付きで届く。
3. 実機に Play からインストールして、上の「手順」の 4 と同じ確認をする。言語の切り替え（日本語・English）も確認する。
4. Play Console で、内部テストのリリースを製品版に昇格する（最初は審査の申請）。リリースノートは、内部テストと同じものにする。結果を [play/declarations.md](play/declarations.md) に残す。
5. 最初に公開したら、README（日本語・English）のインストール方法を直し、Play のリンクを足す。

ワークフローを使わずに手元で .aab を作る場合は、公開するタグ（または出したいコミット）をチェックアウトし、変更がないことを確認して、次を実行する。署名と、`uses-permission` がないことも検査される。出力は `app/build/outputs/bundle/release/app-release.aab`。

```sh
export AUTOPREFIX_UPLOAD_KEYSTORE="$HOME/secure/autoprefix-upload.jks"
export AUTOPREFIX_UPLOAD_KEY_ALIAS=upload
printf 'password: '; read -rs AUTOPREFIX_UPLOAD_KEYSTORE_PASSWORD; echo  # 履歴に残さない
export AUTOPREFIX_UPLOAD_KEYSTORE_PASSWORD
export AUTOPREFIX_UPLOAD_KEY_PASSWORD="$AUTOPREFIX_UPLOAD_KEYSTORE_PASSWORD"  # PKCS12 では同じ
scripts/build-bundle.sh
unset AUTOPREFIX_UPLOAD_KEYSTORE_PASSWORD AUTOPREFIX_UPLOAD_KEY_PASSWORD
```

## 試しのリリース

公開の前に、非公開のリポジトリで試しのリリースを 1 回作り、上の手順どおりに署名済みの APK を実機へインストールできることを確認する。
