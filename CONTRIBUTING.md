# コントリビューションの手引き

[English summary](#english-summary)

バグ報告・動作確認の報告・修正の PR を歓迎します。運営はベストエフォートで、返信や対応の時期は保証できません。攻撃的な言動には応じません。

## ビルドとテスト

必要なもの・手順は [README](README.md#ビルド方法) を見てください。PR の前に、次を実行します（CI も同じものを実行します）。

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug
```

- `core` は Android に依存しない純粋な Kotlin にして、単体テストを付けます。
- 文字列は日本語（`values/`）と English（`values-en/`）の両方に書きます。片方が欠けると lint がエラーにします。
- 画面の色・余白・文字は、[デザインシステム](docs/design-system/README.md)と `ui/theme` のトークンを使います。値を直接書きません。
- 構成と方針は [AGENTS.md](AGENTS.md)、設計上の決定は [docs/decisions.md](docs/decisions.md)、判定のルールは [docs/call-rules.md](docs/call-rules.md) にあります。

## ブランチと PR の流れ

1. 大きな変更は、先に Issue で相談します。
2. `main` から、作業用のブランチを作ります。
3. 1 つの PR では、1 つの目的だけを扱います。
4. コミットメッセージは Conventional Commits（`feat:`・`fix:`・`docs:` など）にします。
5. PR テンプレートに、目的・変更内容・確認したことを書きます。CI（テスト・lint・ビルド）が通ることが条件です。

## 安全上のルール（必ず守る）

- **緊急通報番号（110・118・119）には、検証目的でも絶対に発信しない。** 緊急番号を除外する処理は、単体テストで確認します。
- フリーダイヤル（0120・0800）や 0570 などの特殊番号への実発信テストは、最小限にします。
- 発信テストは、自分の別回線、または了承を得た相手に限り、短時間・最小回数で行います。
- **実在の電話番号を、コード・テスト・文書・Issue・PR・スクリーンショットに書かない。** ダミーの番号を使います。
- **判定できない番号は変更しない。** 判定を変える PR は、単体テストと [docs/call-rules.md](docs/call-rules.md) の更新を含めます。
- **権限を足さない。** `uses-permission`（`INTERNET`・`READ_CALL_LOG`・「ほかのアプリの上に表示」を含む）を追加する PR は、受け付けません。
- 通話履歴・電話番号を、ネットワークへ送りません。ログ（Logcat を含む）に番号を残しません。自動バックアップと端末間の転送は、無効のままにします。
- 依存を足すときは、AboutLibraries の出力でライセンスを確認します。Apache-2.0 と矛盾するものは入れません。

## AI を使った PR

AI エージェントで書いたコードも受け付けます。次を守ってください。

- 内容を自分で読み、理解して、責任を持てるものだけを出します。
- AI の出力の権利が利用者にあり、Apache-2.0 での公開を禁じていないツールを使います（利用規約を確認してください）。他人のコードのライセンス表示が混ざる出力は、元のライセンスを確認してから入れます。
- 上の安全上のルールは、AI にも同じです。実在の番号や、個人情報を含む画像をプロンプトや PR に貼らないでください。
- 使った AI は、コミットの `Co-Authored-By` などで分かるようにします。

## 動作確認の書き方

PR の「確認」には、実行したものにだけチェックを付けます。実機で確認したときは、次を書きます（電話番号は書きません）。

- 機種、Android のバージョン、電話アプリ。
- 確認した項目と結果（ロールの設定、ダイアログの表示、プレフィックスの付与、「プレフィックスなし」、時間切れ）。
- 確認できなかったこと。

機種ごとの結果は、[docs/device-compatibility.md](docs/device-compatibility.md) の表に足せます。

## 報告の扱い

返信と対応は約束しません。返信するときは、[返信のひな形](docs/reply-templates.md)を使います。

### 電話番号・個人情報が書かれていた場合

反映や返信より先に、次を行います。

1. 本文やコメントを編集して、番号を `090-XXXX-XXXX` のように伏せます。
2. 編集の履歴にも残るので、「edited」から元の版を選び、「Options」→「Delete revision from history」で消します。
3. タイトルに書かれていた場合は、変更の前後がタイムラインに残るので、Issue を削除します。
4. スクリーンショットや添付ファイルは、本文から外してもファイルが残ることがあるので、[GitHub Support](https://support.github.com/) に削除を依頼します。

### 動作報告を表に反映する

「端末の動作報告」の Issue を、[docs/device-compatibility.md](docs/device-compatibility.md) の表に反映します。報告した人が PR を出しても、メンテナーが反映してもかまいません。

1. 機種・Android のバージョン・結果が書かれているかを確認します。足りなければ `needs-info` ラベルを付けます。
2. 表に 1 行足します。機種・Android・電話アプリ・アプリのバージョンが同じ行があれば、その行を直します。
3. 結果は、表の上の「結果の書き方」に従います。フォームでチェックのない項目は、失敗とは限りません。備考を読み、確認していなければ「未確認」として備考に書きます。
4. 備考には、確認した項目と、できなかったことを短く書きます。報告者の名前や番号は書きません。
5. PR の概要に `Closes #番号` を書き、マージで Issue を閉じます。

不具合の報告で、特定の機種だけの問題と分かり、直せない場合も、同じ表に ⚠️ か ❌ で足します。

### ラベル

| ラベル | 使うとき |
| --- | --- |
| `bug` | 不具合の報告（フォームが自動で付けます） |
| `device-report` | 端末の動作報告（フォームが自動で付けます） |
| `enhancement` | 機能の要望（フォームが自動で付けます） |
| `needs-info` | 判断に必要な情報が足りない。届かなければ閉じることがあります |
| `wontfix` | 対応しない。「Close as not planned」で閉じます |

## 依存の更新（Renovate）

- Renovate の PR は、CI が通ったら手動でマージします。自動マージはしません。
- Renovate の PR は AI エージェントがレビューし、結果をラベル（`deps-ai-review:*`）とコメントで示します。レビューは参考で、`deps-ai-review:pass` が付いても、下の確認をしてから手動でマージします。
- やり直すときは `deps-ai-review:retry` ラベルを付けます。`deps-ai-review:pass` を手で付けると自動でマージされるので、付けません。
- マージの前に、変更点を確認します。依存が増える・変わる場合は、AboutLibraries の出力でライセンスを確認します。
- Gradle（AGP を含む）・Kotlin・Compose の大きな更新は、実機でも確認してからマージします。確認する項目は、[リリース手順](docs/release.md)の「全項目の確認」です。「大きな更新」は、Gradle・AGP・Kotlin はメジャー・マイナーの更新、Compose BOM（バージョンが `YYYY.MM.DD` の形）は `YYYY.MM` が変わる更新です。
- Android の新しいバージョンへの追従は、[別の手順](docs/android-upgrade.md)で行います。

## 保守の方針

メンテナーの端末で確認できる範囲で、ベストエフォートで保守します。保守を止めるときは、README の先頭にそのことを書き、GitHub のリポジトリをアーカイブ（読み取り専用）にします。

## ライセンス

貢献は、このリポジトリと同じ [Apache License 2.0](LICENSE) で公開されます。

## English summary

Bug reports, device reports and pull requests are welcome. Maintenance is best-effort, limited to what can be checked on the maintainer's devices; replies and response times are not guaranteed. If maintenance stops, the README will say so and the repository will be archived. Aggressive behavior will not be tolerated.

- **Build and test**: see the [README](README.en.md#building). Run `./gradlew testDebugUnitTest lintDebug assembleDebug` before opening a PR. Strings must exist in both `values/` (Japanese) and `values-en/` (English).
- **Flow**: discuss big changes in an issue first, branch from `main`, keep one purpose per PR, use Conventional Commits, and fill in the PR template. CI must pass.
- **Safety rules (mandatory)**:
  - Never place a call to an emergency number (110, 118, 119), not even to test. Keep real-call tests to special numbers (0120, 0800, 0570) minimal, and only call your own other line or someone who agreed, briefly.
  - Never write real phone numbers in code, tests, docs, issues, PRs or screenshots. Use dummy numbers.
  - Numbers that cannot be classified must be left unchanged. Changes to the rules need unit tests and an update to [docs/call-rules.md](docs/call-rules.md) (Japanese).
  - Do not add permissions (`uses-permission`), network access, or call-log access. Do not log numbers. Keep backup disabled.
  - New dependencies must be compatible with Apache-2.0.
- **AI-assisted PRs** are accepted if you have read and understood the code, the tool's terms give you rights to the output and allow publishing it under Apache-2.0, and you mark the AI with `Co-Authored-By`. Never paste real numbers or personal data into prompts or PRs.
- **Device reports**: list the device, Android version, phone app, what you checked and what you could not. Do not include phone numbers. You can add rows to [docs/device-compatibility.md](docs/device-compatibility.md), or the maintainer may do it from your report. If a report contains a phone number or personal data, the maintainer removes it.
- **Dependency updates**: Renovate PRs are merged by hand after CI passes, never automatically. An AI agent reviews them and reports the result with `deps-ai-review:*` labels and a comment, as a reference only. Do not add `deps-ai-review:pass` by hand, because it merges the PR. Major or minor updates of Gradle (including AGP) or Kotlin, and Compose BOM updates that change `YYYY.MM`, are checked on a real device first. Following new Android versions is described in [docs/android-upgrade.md](docs/android-upgrade.md) (Japanese).
- Contributions are licensed under [Apache-2.0](LICENSE).
