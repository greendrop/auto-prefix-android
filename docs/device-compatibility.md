# 動作確認した端末 / Verified devices

機種・Android のバージョンごとの結果の表。**対応を保証するものではありません。** / This is a record of reports, not a guarantee of support.

報告は GitHub の Issue で受けます。電話番号は書かないでください。 / Report via a GitHub issue. Do not include phone numbers.

## 結果の書き方 / How to read

| 結果 / Result | 意味 / Meaning |
| --- | --- |
| ✅ | 確認した項目が、期待どおりに動いた / Works as expected |
| ⚠️ | 一部が動かない、または条件つき（備考に書く）/ Partly works (see notes) |
| ❌ | 動かない / Does not work |
| 未確認 / Not tested | |

確認する項目 / Items to check:

1. ロール（通話リダイレクト）を設定できる / The call redirection role can be set
2. 標準の電話アプリの発信で、選択ダイアログが出る / The dialog appears on a call from the standard phone app
3. 選んだプレフィックスが付いて発信される。184 を選び、自分の別回線に「非通知」と表示されれば確認できる（通話サービスの明細は要らない）/ The chosen prefix is applied. Choose 184 and check that your other line shows the caller as withheld (no call-service statement needed)
4. 「プレフィックスなし」と時間切れで、そのまま発信される / "No prefix" and timeout place the call unchanged

発信のテストは、自分の別回線、または了承を得た相手に限り、短時間・最小回数で行ってください。緊急通報（110・118・119）には、確認の目的でも発信しないでください。 / Test only with your own other line or with consent, briefly and minimally. Never call emergency numbers.

## 表 / Table

| 機種 / Device | Android（API） | 電話アプリ / Phone app | アプリのバージョン / App version | 結果 / Result | 備考 / Notes |
| --- | --- | --- | --- | --- | --- |
| Google Pixel 9 Pro | 17（API 37） | 標準 / Google Phone | 開発版 / development build | ✅ | 開発者の端末。ロール、選択ダイアログ、184 の非通知を確認 / Developer's device. Role, dialog and 184 (caller ID withheld) verified |
| Google Pixel 9 Pro | 17（API 37） | 標準 / Google Phone | 0.1.0（リリースビルド、R8 あり）/ 0.1.0 (release build, R8 enabled) | ✅ | 開発者の端末。署名済みの APK を入れ、ロール、選択ダイアログ、184 の非通知、「プレフィックスなし」、時間切れ、診断、言語の切り替えを確認。画面の崩れなし / Developer's device. Signed APK. Role, dialog, 184 (caller ID withheld), "no prefix", timeout, diagnostics and language switching verified; no layout issues |
| エミュレータ / Emulator | 10（API 29）・14（API 34） | 標準 | 開発版 | ⚠️ | ロール取得と判定のみ。API 29・34 では、3 引数の `onPlaceCall` が呼ばれる / Role and decisions only |
| エミュレータ / Emulator | 16（API 36.1） | 標準 | 開発版 | ⚠️ | 4 引数の `onPlaceCall` が呼ばれる。起動直後の最初の発信が失敗することがある / First call after launch may fail |
