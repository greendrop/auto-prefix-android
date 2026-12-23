# プライバシーポリシー / Privacy Policy

[English](#english)

自動プレフィックス（AutoPrefix）は、何も収集せず、何も送信しません。

## 日本語

- **ネットワーク**: `INTERNET` を含め、`uses-permission` を 1 つも宣言しません。電話番号・設定・記録を、ネットワークへ送りません。設定画面のリンク（ソースコードなど）は、ブラウザなど別のアプリで開きます。
- **通話履歴**: 読み取りも書き換えもしません（`READ_CALL_LOG` を使いません）。通話履歴には、ダイヤルした元の番号が残ります。
- **端末内に保存するもの**:
  - プレフィックスの一覧（表示名・番号・有効/無効・並び順）、選択ダイアログのオン/オフ、言語、テーマ。
  - 診断の記録（設定画面の「診断」）。既定はオフ。オンのときだけ、発信の判定を端末内のファイルに記録します。番号は下 4 桁以外を伏せ、最新 200 件だけ残します。Logcat には番号を出しません。表示と消去だけで、共有やコピーなど、外部へ出す機能はありません。
- **バックアップ**: 自動バックアップと端末間の転送は、無効です。
- **第三者への提供・解析ツール・広告**: ありません。
- **削除**: 診断の記録は、診断画面の「消去」で消せます。ほかのデータは、アプリのデータを消去するか、アンインストールすると消えます。
- **問い合わせ先**: 開発者は greendrop です。このプライバシーポリシーについての質問は、[GitHub Issues](https://github.com/greendrop/auto-prefix-android/issues) に書いてください。Issue は公開されるので、電話番号や個人情報は書かないでください。

この文書は、アプリ「自動プレフィックス（AutoPrefix）」のプライバシーポリシーです。アプリの動作を説明するもので、コードを変えたら、この文書も同じ PR で直します。

## English

AutoPrefix collects nothing and sends nothing.

- **Network**: The app declares no `uses-permission` at all, including `INTERNET`. Phone numbers, settings and logs are never sent over a network. Links in the settings screen (such as the source code) are opened by another app, such as a browser.
- **Call log**: The app neither reads nor rewrites it (`READ_CALL_LOG` is not used). The call log keeps the number as originally dialed.
- **Stored on the device**:
  - The prefix list (name, number, on/off, order), the dialog switch, language and theme.
  - The diagnostic log (Settings → Diagnostics). Off by default. Only while on, it records call decisions to a file on the device. Numbers are masked except the last 4 digits, and only the latest 200 entries are kept. Numbers are never written to Logcat. You can view and clear the log; there is no way to share or copy it out of the app.
- **Backup**: Automatic backup and device-to-device transfer are disabled.
- **Third parties, analytics, ads**: None.
- **Deletion**: Clear the diagnostic log with "Clear" on the diagnostics screen. Other data is removed by clearing the app's data or uninstalling.
- **Contact**: The developer is greendrop. Ask questions about this privacy policy on [GitHub Issues](https://github.com/greendrop/auto-prefix-android/issues). Issues are public, so do not write phone numbers or personal information.

This is the privacy policy of the app "AutoPrefix" (自動プレフィックス).
