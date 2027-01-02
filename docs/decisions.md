# 設計上の決定の要約

作者の設計メモ（非公開）にある決定 D1〜D20 と G1〜G9 の要約。食い違うときは、新しい決定（D9 以降、G1〜G9）を優先する。コードの細部ではなく、「なぜそうしているか」を残す。判定の細かいルールは [call-rules.md](call-rules.md)。

## 発信の判定（D1〜D8）

| # | 論点 | 決定 | 理由 |
| --- | --- | --- | --- |
| D1 | 050（IP 電話） | 付けない | 通話サービスの仕様を確認するまで安全側 |
| D2 | 184・186 付きの発信 | 変えない | 並び順の仕様が不明。割引は効かなくなる |
| D3 | 060（携帯） | 当面は変えない | 開始時期が未定。決まったら追加する |
| D4 | 設定の保存 | SharedPreferences | `onPlaceCall` で同期して読める。依存が増えない |
| D5 | 確認ダイアログ | 当初は出さない → **D9 で置き換え** | 下を参照 |
| D6 | minSdk | 29（Android 10） | `CallRedirectionService` は API 29 から。古いバージョンはエミュレータでのみ確認 |
| D7 | 海外にいるとき | 付けない | 現地の番号を国内番号と誤判定しないため。国際番号も付けない |
| D8 | アーキテクチャ | MVVM。UseCase 層と DI ライブラリは作らない | 標準的で、参加者が理解しやすい。発信サービスは ViewModel を通さず、設定と `core` を直接使う |

## 公開前の方針（D9〜D19）

| # | 論点 | 決定 |
| --- | --- | --- |
| D9 | 発信時の選択ダイアログ | 採る。`onPlaceCall()` の中で画面を出し、選ばれた結果で `redirectCall()` などを後から呼ぶ |
| D10 | 権限 | `uses-permission` を足さない。「ほかのアプリの上に表示」も使わない。`taskAffinity=""` とダイアログのテーマで、電話アプリの上にダイアログだけを出す |
| D11 | 複数プレフィックス | 一覧（表示名・番号・有効/無効・並び順）にする |
| D12 | 除外番号・番号の確認・直近の判定 | 画面は作らない。緊急番号・特番の内蔵の除外はコードに残す。ユーザーが除外したい番号は「プレフィックスなし」で代替する |
| D13 | 多言語 | 日本語と English。文字列は文字列リソースにする |
| D14 | 事業者プリセット | 持たない。184・186 以外は「番号を自分で入力」で登録する |
| D15 | 「番号の先頭の 0 を取る」・`*` `#` `+` | 扱わない。プレフィックスは数字のみ 3 桁以上 |
| D16 | 184・186 との整合 | すでに 184・186 が付いた発信は、変えず、ダイアログも出さない |
| D17 | ロック中・音声操作・画面読み上げ・時間切れ | ダイアログを出さず、無変更で発信する。応答の上限は 5 秒未満なので、3.5 秒前後で自分で応答する |
| D18 | 選択ダイアログをオフにしたとき | プレフィックスを付けない。自動で付ける動作は設けない |
| D19 | 判定の記録（診断） | メイン画面から外し、設定画面の「診断」に置く。既定はオフ。表示と消去だけで、共有・コピーは作らない |

D5 は、Phase 2 の MVP では「ダイアログを出さず、単一のプレフィックスを自動で付ける」だった。複数プレフィックスを発信時に選ぶ方式（D9・D11）に変え、オフのときは付けない（D18）。

## 運用（D20）

| # | 論点 | 決定 |
| --- | --- | --- |
| D20 | 通話サービスの扱い | 特定の事業者・料金・割引を、アプリにも文書にも書かない。事業者のサービス変更に追従しない。利用者が番号を自分で入力する |

## OSS 公開の決定

- ライセンスは Apache-2.0。依存ライブラリは、すべて Apache-2.0 と矛盾しないものだけを使う。
- コミット履歴はそのまま公開する。最初のリリースは 0.1.0（プレリリース）で、0.1.1 からは 0.x も正式なリリースにする。署名は、バージョンを上げた変更が `main` に入ったときに動く GitHub Actions（`release.yml`）で行い、ドラフトのリリースを作る（タグは公開時に作られる）。実機で確認してから手動で公開する。1.0 は、複数の端末の報告が集まってから。
- README・SECURITY・Issue Forms は、日本語と English。CONTRIBUTING・AGENTS.md は日本語を主にして、要点を English で添える。
- 動作確認した端末は [device-compatibility.md](device-compatibility.md) に記録する。機種固有の問題は、報告と PR を歓迎するが、対応は保証しない。
- 依存の更新は Dependabot ではなく Renovate（GitHub App）で行う。設定は `renovate.json5` で、共通設定（`greendrop/renovate-config`）を継承する。対象は Gradle・GitHub Actions・mise のツール。公開から 7 日未満のバージョンは対象にしない（`mise.toml` の `minimum_release_age` と合わせる）。自動マージはしない（依存の更新は、ライセンスの確認のため手動でマージする）。PR は AI エージェントがレビューする（`deps-ai-review.yml`）。結果は参考にとどめ、マージの条件にはしない。

## Phase 5 の方針（G1〜G9、2026-12-23）

目標は、公開したリポジトリを少ない負担で保守できる状態にすること。そのうえで、Google Play で配るかどうかを調べて決める（調べた結果、G1 で「公開する」に決めた）。

| # | 論点 | 決定 |
| --- | --- | --- |
| G1 | Google Play への公開 | 公開する（2026-12-23、[#91](https://github.com/greendrop/auto-prefix-android/issues/91)）。理由と調査の結果は、下の「Google Play の調査（G1）」 |
| G2 | F-Droid | 要望が出るまで扱わない |
| G3 | GitHub Sponsors | 導入しない。サポートの負担を増やさない |
| G4 | 動作報告の受け入れ | Issue Forms の「端末の動作報告」を [device-compatibility.md](device-compatibility.md) に反映する。反映は、報告者の PR でも、メンテナーでもよい。返信は約束しない |
| G5 | Android の新しいバージョンへの追従 | 年 1 回、Android の beta が出たときにエミュレータで確認する。`targetSdk` の更新も含める。手順は [android-upgrade.md](android-upgrade.md) |
| G6 | 依存の更新 | Renovate の PR は、CI が通ったら手動でマージする。自動マージはしない。Gradle・Kotlin・Compose の大きな更新は、実機で確認する |
| G7 | 1.0 の基準 | 次の全部を満たしたとき。(1) 開発者以外の 2 機種以上で、動作の報告がある。(2) 3 か月、重大な不具合の報告がない。(3) Android の次のバージョンへの追従を、1 回済ませている |
| G8 | 保守の方針 | ベストエフォートで、メンテナーの端末で確認できる範囲で保守する。保守を止めるとき（アーカイブ）の書き方を、CONTRIBUTING に一文書く |
| G9 | 利用状況の把握 | しない。GitHub の Star・Issue・ダウンロード数を見るだけにする |

### Google Play の調査（G1）

公開する理由:

- 開発者アカウントを持っていて、公開中のアプリがある。登録料はかからず、登録のために新たに公開する個人情報も、基本的にない。
- 既存の署名鍵を Play App Signing に登録でき、GitHub Releases の APK と署名をそろえられる。
- 毎年の `targetSdk` の更新は、G5 の追従と同じ作業で対応できる。

公式の文書で確認した内容（確認日は 2026-12-23。各ページに更新日の表示はない）:

| 論点 | 確認した内容 |
| --- | --- |
| 公開される情報（[アカウントに必要な情報](https://support.google.com/googleplay/android-developer/answer/13628312?hl=en)） | このアカウントは組織アカウントである。組織アカウントは、法的な名称・D-U-N-S 番号・住所・開発者のメールアドレスと電話番号が公開される。公開中のアプリがあり、このアプリのために新たに公開する情報はない |
| テスト（[新しい個人アカウントの要件](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)） | 12 人以上が 14 日間続けて参加するクローズドテストは、2023-11-13 より後に作った個人アカウントが対象。このアカウントは組織アカウントなので、対象外と判断した |
| 署名（[Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756?hl=en)） | 既存の鍵のコピーを登録できる（RSA 2048 bit 以上）。オープンテストか本番に出す前に設定する。アップロード鍵は、署名鍵と別にすることが推奨されている |
| 通話リダイレクト（[機密情報にアクセスする権限と API](https://support.google.com/googleplay/android-developer/answer/9888170?hl=en)、[SMS・通話履歴の権限](https://support.google.com/googleplay/android-developer/answer/10208820?hl=en)） | `ROLE_CALL_REDIRECTION`・`CallRedirectionService` の宣言の要件は、記載がない。SMS・通話履歴の権限は宣言していない。記載がないことは、審査で指摘されないことを保証しない |
| Data safety（[データ セーフティ](https://support.google.com/googleplay/android-developer/answer/10787469?hl=en)） | データを収集しないアプリも、フォームの回答とプライバシーポリシーの URL が必要 |
| プライバシーポリシー（[ユーザーデータ ポリシー](https://support.google.com/googleplay/android-developer/answer/10144311?hl=en)） | Play Console の欄にリンクを、アプリ内にリンクか本文を置く |
| 提出の形式（[Android App Bundles](https://developer.android.com/guide/app-bundle?hl=en)） | 2021 年 8 月から、新規のアプリは Android App Bundle（.aab）で公開する必要がある。調査の時点の `release.yml` が作るのは APK だけ |
| 対象 API レベル（[要件](https://developer.android.com/google/play/requirements/target-sdk?hl=en)） | 2026-08-31 から、新規と更新は API 36 以上。現在の `targetSdk` 37 は満たしている |

公開の準備で決めたこと（2026-12-23、[#92](https://github.com/greendrop/auto-prefix-android/issues/92)）:

- プライバシーポリシーの公開 URL は、GitHub の `docs/privacy.md` のページにする。別のホスティングを増やさないためである。アプリと Play Console がこの URL を指すので、ファイルを移動・改名しない。
- .aab は `release.yml` が作り、アップロード鍵で署名して、Play の内部テストに出す（[#108](https://github.com/greendrop/auto-prefix-android/issues/108)。最初の公開までは手元で作った）。アップロード鍵は、署名鍵とは別の Secrets として `release` Environment に置く。Play への認証は、サービス アカウントの鍵ファイルを置かず、GitHub の OIDC（Workload Identity 連携）を使う。本番への昇格は、実機で確認してから Play Console で手動で行う。
- アップロードは、外部の Action を使わず、Play Developer API を呼ぶスクリプト（`scripts/upload-play.sh`）で行う。認証だけは Google の `google-github-actions/auth`（Apache-2.0、コミット SHA で固定）を使う。
- アプリ内で言語を切り替えるので、.aab は言語ごとに分割しない。
- Play の配信する国は、日本にする。

公開の準備（残り）:

- 内部テストで Play からインストールして確認し、本番公開を申請する（[release.md](release.md) の「Google Play」）。
- 公開したら、README のインストール方法を直す。
