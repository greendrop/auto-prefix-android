# AGENTS.md

AutoPrefix（自動プレフィックス）の Android アプリ。標準電話アプリからの発信に、通話サービスのプレフィックスを自動付与する。

## 現在のフェーズ: Phase 1（技術検証）

- 目的は「この方式で MVP を作ってよいか」を判断する材料を揃えること。アプリの完成度は問わない。
- **PoC は使い捨て**。本番用のアーキテクチャ（レイヤー分離、Compatibility 層など）は作り込まない。
- ただし `PrefixRule`（電話番号の判定ロジック）だけは MVP に流用するため、Android 依存のない純粋な Kotlin で書き、単体テストを付ける。
- 設計・タスクの詳細: Notion「Phase 1 技術検証：設計・タスク分解」

## 安全上のルール（必ず守る）

- **緊急通報番号（110・118・119）には、検証目的でも絶対に発信しない。** 緊急番号の除外はコードと単体テストで確認する。
- フリーダイヤル（0120・0800）や 0570 などの特殊番号への実発信テストは最小限にする。
- 発信テストは自分の別回線、または了承を得た相手に限り、短時間・最小回数で行う。
- **判定できない番号は変更しない**（無変更で `placeCallUnmodified()`）。
- `onPlaceCall()` は 5 秒以内に応答しないと発信がキャンセルされる。判定と応答は 100ms 以内を目安に軽く保つ。

## プライバシー

- 電話番号をログ（Logcat 含む）に残さない。`EventLog` に表示・保存する番号は下 4 桁以外を伏せる。
- 通話履歴・番号をネットワークへ送らない。端末内で完結させる。
- テスト・ドキュメント・コミットに実在の番号を書かない（ダミー番号を使う）。

## 技術スタック

- Kotlin / Jetpack Compose / Gradle Kotlin DSL
- compileSdk・targetSdk・minSdk = 37（Android 17）。minSdk は Phase 1 の結果で決め直す。
- パッケージ: `link.greendrop.autoprefix`

## コマンド

- 単体テスト: `./gradlew testDebugUnitTest`
- ビルド: `./gradlew assembleDebug`
- Java が見つからない場合（macOS）: `JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"` を付けて実行する。

## コミットと Pull Request

- コミットは `git-commit`、PR の作成は `github-pr-create` のスキルに従う。
- スキルを自動で読み込まないツールでは、`.agents/skills/<スキル名>/SKILL.md` を読んで手順に従う。
- スキルの編集は `.agents/skills/` で行う（`.claude/skills/` はシンボリックリンク）。

## Phase 1 でやらないこと

本番アーキテクチャ、設定画面のデザイン、複数プレフィックス・正規表現・SIM ごとの設定、OSS 公開・CI/CD、184・186・050・+81 以外の国際番号の扱いの確定。
