# AGENTS.md

AutoPrefix（自動プレフィックス）の Android アプリ。標準電話アプリからの発信に、通話サービスのプレフィックスを自動付与する。

## 文書

- `README.md`: アプリの概要、ビルド方法。`CONTRIBUTING.md`: 貢献の流れ。
- `docs/call-rules.md`: 発信の判定ルール。`docs/decisions.md`: 設計上の決定と理由。`docs/privacy.md`: プライバシー。`docs/device-compatibility.md`: 動作確認した端末。`docs/release.md`: リリース手順。`docs/android-upgrade.md`: Android の新しいバージョンへの追従の手順。
- 判定や方針を変えたら、同じ PR で該当する文書も直す。
- 進め方: 1 つの PR では 1 つの目的を扱う。

## 仕様の要点

- **複数プレフィックス**: 設定は「プレフィックスの一覧」（表示名・番号・有効/無効・並び順）にする。プレフィックスは数字のみ3桁以上。事業者のプリセットは持たず、184・186 以外は「番号を自分で入力」で登録する。
- **発信時の選択ダイアログ**: 「発信時に選択ダイアログを表示」がオンのとき、発信のたびに選択画面を出す（プレフィックスが1つでも出す）。選ばれた結果で `redirectCall()` / `placeCallUnmodified()` / `cancelCall()` を呼ぶ。
- **オフのときは付与しない**: スイッチがオフなら、プレフィックスを付けずに発信する。自動で付ける動作は設けない。
- **ダイアログを出さずに無変更で発信する場合**: ロック中、音声操作（`allowInteractiveResponse=false`）、画面読み上げ（TalkBack）が有効なとき（3.5秒では読み上げが終わらない）、時間切れ。応答の上限は5秒未満なので、3.5秒前後で自分で応答する。
- **選択ダイアログは権限なしで動く**。「ほかのアプリの上に表示」などの権限は使わない。`onPlaceCall()` の中で画面を出し、電話アプリの上にダイアログだけを出す（`taskAffinity=""` とダイアログのテーマ）。
- **すでに 184・186 が付いた発信は変えず、ダイアログも出さない**。緊急番号と特殊番号（0120・0800・0570 など）の内蔵の除外はコードに残す。ユーザーの除外番号・番号の確認・直近の判定の画面は作らない（除外したい番号は「プレフィックスなし」で代替する）。
- **多言語**: 日本語と English。文字列は文字列リソースにする。
- **判定の記録（診断）**: 設定画面の「診断」に置く。既定はオフ。表示と消去だけで、共有・コピーなど外部への出力は作らない。

## デザイン

- 画面の色・余白・角丸・文字は `docs/design-system/` のデザインシステムに従う。まず `docs/design-system/README.md` を読む。部品の寸法と色は `docs/design-system/components/`、アイコンは `docs/design-system/assets/`。
- 部品は `ui/component` の Composable（`PrefixListRow`・`SwitchBanner`・`DialogOption`・`PrimaryButton` など）を使う。ない部品が必要なら、まず `ui/component` に `@Preview` 付きで作り、見本帳の `ComponentCatalog.kt` にも並べる。
- Compose では `ui/theme` の `AutoPrefixTheme.colors`・`AutoPrefixSpacing`・`AutoPrefixRadius`・`AutoPrefixSize`・`AutoPrefixType` を使い、`Color(0xFF…)`・`16.dp`・`15.sp` などの値を画面のコードに直接書かない。
- 必要な値がトークンにないときは、値を作らず、追加すべきトークンを提案する。トークンを変えるときは `docs/design-system/tokens.json` と `ui/theme` を同じ PR で直す。
- issue に貼られた画面の画像は見た目の参考にする。値は画像から読み取らず、トークンに当てはめる。

## 構成

単一モジュールのまま、`app/src/main/java/link/greendrop/autoprefix/` 以下をパッケージで分ける。

| パッケージ | 中身 | Android 依存 |
| --- | --- | --- |
| `core` | `PrefixRule` などの判定ロジック | なし |
| `settings` | 設定の読み書き（プレフィックスの一覧、選択ダイアログのオン/オフ、言語、テーマ） | あり |
| `telecom` | `PrefixRedirectionService`、ロール状態、選択画面の起動と結果の受け取り（時間切れ・ロック中の判定を含む） | あり |
| `log` | `EventLog`、`NumberMask` | 一部 |
| `ui` | 画面と画面遷移（メイン、プレフィックスの追加・編集、初回案内、設定、診断、言語）、発信時の選択画面 | あり |

- 画面は MVVM（ViewModel が `StateFlow<UiState>` を公開する）。発信サービスは ViewModel を通さず、設定と `core` を直接使う。
- `core` は Android 依存のない純粋な Kotlin にして、単体テストを付ける。
- UseCase 層と DI ライブラリは作らない。

## 安全上のルール（必ず守る）

- **緊急通報番号（110・118・119）には、検証目的でも絶対に発信しない。** 緊急番号の除外はコードと単体テストで確認する。
- フリーダイヤル（0120・0800）や 0570 などの特殊番号への実発信テストは最小限にする。
- 発信テストは自分の別回線、または了承を得た相手に限り、短時間・最小回数で行う。
- **判定できない番号は変更しない**（無変更で `placeCallUnmodified()`）。
- `onPlaceCall()` は 5 秒以内に応答しないと発信がキャンセルされる。判定（`decideCall`）は 100ms 以内を目安に軽く保つ。選択ダイアログを出す場合の応答は、選択待ちを含めて 3.5 秒前後を上限とし、超えたら自分で無変更にして応答する。
- 緊急番号（110・118・119）と特殊番号（0120・0800・0570 など）には、ダイアログも出さない。判定の時点で無変更にして、すぐ応答する。

## プライバシー

- 電話番号をログ（Logcat 含む）に残さない。`EventLog` に表示・保存する番号は下 4 桁以外を伏せる。
- 通話履歴・番号をネットワークへ送らない。端末内で完結させる。
- `uses-permission` を追加しない（`INTERNET`・`READ_CALL_LOG`・「ほかのアプリの上に表示」も含む）。選択画面は権限なしで動かす。自動バックアップと端末間の転送は無効のままにする。
- テスト・ドキュメント・コミットに実在の番号を書かない（ダミー番号を使う）。

## 技術スタック

- Kotlin / Jetpack Compose / Gradle Kotlin DSL
- compileSdk・targetSdk = 37（Android 17）、minSdk = 29（Android 10）。
- パッケージ: `link.greendrop.autoprefix`

## コマンド

- 単体テスト: `./gradlew testDebugUnitTest`
- lint: `./gradlew lintDebug`
- ビルド: `./gradlew assembleDebug`

CI（`.github/workflows/ci.yml`）は PR と `main` への push で上の 3 つを実行する。

このほかに、PR で次を実行する。

- `github-actions-lint.yml`: actionlint・ghalint・zizmor（ワークフローか `mise.toml` が変わったとき）
- `secret-scan.yml`: 差分のコミットを betterleaks で調べる
- `deps-ai-review.yml`: Renovate の PR を AI エージェントがレビューし、ラベルとコメントで結果を示す（自動マージはしない）

`github-actions-lint.yml` と `secret-scan.yml` で使うツールのバージョンは `mise.toml` / `mise.lock` で固定する。`mise install` で pre-commit フック（lefthook → betterleaks）も入る。

## ライセンスと AI エージェントの利用

- ライセンスは Apache-2.0。依存ライブラリは、Apache-2.0 と矛盾しないものだけを使う。
- 最初のリリースは 0.1.0。署名とドラフトの作成は、バージョンを上げた変更が `main` に入ったときに動く `release.yml` で行う（署名鍵は `release` Environment の Secrets）。同じワークフローが、Play の内部テストにも出す（本番への昇格は手動）。
- README などの文書は、日本語と English で書く。
- 依存を足したら、AboutLibraries の出力でライセンスを確認する。Apache-2.0 と矛盾するものは入れない。
- ほかの AI エージェントも使ってよい。使い始める前に、次を規約で確認し、結論を PR か Issue に残す。条件を満たさないツールで書いたコードは、リポジトリに入れない。
  - 出力の権利が利用者にあるか（所有または譲渡の条項）。
  - 出力の公開・オープンソース化（Apache-2.0 での公開）を禁じていないか。
  - 利用プラン（個人向け・商用）で規約が変わらないか。
  - 出力に他人のコードのライセンス表示が混ざる場合（コード補完など）の扱い。
  - 確認した規約の版（日付）と結論を残す。
- 番号・個人情報を、文書・Issue・PR に書かない。

## やらないこと

- 正規表現、SIM ごとの設定、事業者のプリセットと通話サービスの推奨（特定の事業者・料金・割引を、アプリにも文書にも書かない）。
- 「番号の先頭の0を取る」、通話履歴の読み取りと書き換え、設定のインポート/エクスポート。
- F-Droid への公開、GitHub Sponsors（今は扱わない）。
- Compatibility 層（必要になるまで作らない）。
- 行動規範と Discussions（運営の負担を増やさない）。
