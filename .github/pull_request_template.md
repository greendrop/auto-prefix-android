## 概要 / Summary

<!-- 目的と背景を簡潔に書く。対応する Issue があれば Closes #番号 を書く。1 つの PR では 1 つの目的だけを扱う -->

## 変更内容 / Changes

<!-- 箇条書きで書く -->

## 確認 / Checks

<!-- 実行した確認にだけチェックを付ける -->

- [ ] `./gradlew testDebugUnitTest lintDebug assembleDebug`
- [ ] 判定や方針を変えた場合、`docs/` の該当する文書も直した
- [ ] 文字列を日本語（`values/`）と English（`values-en/`）の両方に書いた

### 実機で確認した場合 / Device checks

<!-- 機種、Android のバージョン、電話アプリ、確認した項目と結果、確認できなかったことを書く -->

## 安全上のルール / Safety rules

- [ ] 緊急通報番号（110・118・119）に発信していない / No calls to emergency numbers
- [ ] 電話番号・個人情報を、コード・テスト・文書・スクリーンショット・この PR に書いていない（ダミーを使った） / No real phone numbers or personal data
- [ ] `uses-permission` を追加していない。番号をログやネットワークに出していない / No new permissions; no numbers in logs or network
- [ ] 判定できない番号は変更しないままである / Unclassifiable numbers stay unchanged
- [ ] 依存を足した場合、Apache-2.0 と矛盾しないことを確認した / New dependencies are Apache-2.0 compatible
- [ ] AI を使った場合、内容を自分で読んで理解し、`Co-Authored-By` で分かるようにした / If AI was used, I reviewed the code and marked it with `Co-Authored-By`
