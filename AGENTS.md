# AGENTS.md

AutoPrefix（自動プレフィックス）の Android アプリ。標準電話アプリからの発信に、通話サービスのプレフィックスを自動付与する。

## 現在のフェーズ: Phase 2（MVP 開発）

- 目的は、開発者自身が日常の発信に使い始められるアプリを作ること。
- 対象は単一プレフィックスの自動付与（`redirectCall()`）、番号の正規化・除外判定・二重付与防止、有効/無効と除外番号の設定、1 画面の UI。
- 設計・タスクの詳細: Notion「Phase 2 MVP開発：設計・タスク分解」
- 進め方: 1 マイルストーン＝1 PR を目安にする。

## 構成

単一モジュールのまま、`app/src/main/java/link/greendrop/autoprefix/` 以下をパッケージで分ける。

| パッケージ | 中身 | Android 依存 |
| --- | --- | --- |
| `core` | `PrefixRule` などの判定ロジック | なし |
| `settings` | 設定の読み書き | あり |
| `telecom` | `PrefixRedirectionService`、ロール状態 | あり |
| `log` | `EventLog`、`NumberMask` | 一部 |
| `ui` | 画面 | あり |

- 画面は MVVM（ViewModel が `StateFlow<UiState>` を公開する）。発信サービスは ViewModel を通さず、設定と `core` を直接使う。
- `core` は Android 依存のない純粋な Kotlin にして、単体テストを付ける。
- UseCase 層と DI ライブラリは作らない。

## 安全上のルール（必ず守る）

- **緊急通報番号（110・118・119）には、検証目的でも絶対に発信しない。** 緊急番号の除外はコードと単体テストで確認する。
- フリーダイヤル（0120・0800）や 0570 などの特殊番号への実発信テストは最小限にする。
- 発信テストは自分の別回線、または了承を得た相手に限り、短時間・最小回数で行う。
- **判定できない番号は変更しない**（無変更で `placeCallUnmodified()`）。
- `onPlaceCall()` は 5 秒以内に応答しないと発信がキャンセルされる。判定と応答は 100ms 以内を目安に軽く保つ。

## プライバシー

- 電話番号をログ（Logcat 含む）に残さない。`EventLog` に表示・保存する番号は下 4 桁以外を伏せる。
- 通話履歴・番号をネットワークへ送らない。端末内で完結させる。
- `uses-permission` を追加しない（`INTERNET`・`READ_CALL_LOG` も含む）。自動バックアップと端末間の転送は無効のままにする。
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

上の 2 つで使うツールのバージョンは `mise.toml` / `mise.lock` で固定する。`mise install` で pre-commit フック（lefthook → betterleaks）も入る。

## Phase 2 でやらないこと

複数プレフィックス・正規表現・SIM ごとの設定・プリセット、通話履歴の読み取りと書き換え、設定のインポート/エクスポート、多言語対応、OSS 公開・CD・Play 申請、Compatibility 層（必要になるまで作らない）。
