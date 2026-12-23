# Google Play の申告と審査

Play Console の「アプリのコンテンツ」などに入れる回答の案。アプリの動作を変えたら、この文書と Play Console の回答を直す。画面の項目は変わることがあるので、入力のときに質問を読んで確かめる。

## 回答の案

| 項目 | 回答 | 根拠 |
| --- | --- | --- |
| プライバシー ポリシー | `https://github.com/greendrop/auto-prefix-android/blob/main/docs/privacy.md` | [privacy.md](../privacy.md) |
| アプリのアクセス権 | すべての機能を、特別な権限なしで利用できる（ログインなし）。下の「審査担当者向けの説明」を添える | — |
| 広告 | 含まない | 広告の依存がない |
| コンテンツのレーティング | 質問票で、暴力・性的表現・ユーザー間の交流・位置情報の共有・購入などは、すべて「なし」 | ツールのアプリ |
| 対象年齢 | 18 歳以上だけを選ぶ | 子ども向けではない |
| データ セーフティ | ユーザーデータを収集も共有もしない | `uses-permission` がなく、ネットワークに接続しない |
| 広告 ID | 使用しない | `AD_ID` の権限がない |
| 機密性の高い権限の宣言 | 該当なし（SMS・通話履歴などの権限を使わない） | `ROLE_CALL_REDIRECTION` の宣言の要件は、記載がない（[decisions.md](../decisions.md)） |
| ニュース・政府・金融・健康 | どれも該当しない | — |

## 審査担当者向けの説明

このアプリは、日本以外のネットワークではダイアログを出さない。審査が国外の回線で行われると「動かない」と判断される可能性があるので、「アプリのアクセス権」の手順の欄などに、次を書く。

```text
No login or account is required.

AutoPrefix is a call redirection app for phone networks in Japan. It adds a dialing prefix chosen by the user, using CallRedirectionService (ROLE_CALL_REDIRECTION).

Important: by design, the prefix dialog appears ONLY when the device is on a Japanese mobile network. On any other network, calls go through unchanged, so you will not see the dialog outside Japan.

To check the app:
1. Open the app and set it as the call redirection app.
2. Add a prefix (184 or 186), and turn on "Show dialog when calling".
3. On a Japanese network, dial a Japanese mobile or landline number from the phone app. A dialog lets you pick a prefix, "No prefix", or cancel.

The app declares no permissions and does not connect to the network. Source code: https://github.com/greendrop/auto-prefix-android
```

## 審査の結果

申請したら、日付・版・結果を 1 行足す。断られた場合は、指摘の内容（ポリシー名）と対応も書く。

| 日付 | 版 | 結果 | 対応 |
| --- | --- | --- | --- |

## 断られた場合

1. Play Console とメールで、指摘されたポリシーと箇所を読む。
2. 掲載や回答の誤りなら、直して再申請する。アプリの修正が要るなら、Issue を作る。
3. 指摘が誤りだと考える場合は、Play Console から異議を申し立てる。
4. 権限を足す・通話以外の機能を足すなど、方針（[AGENTS.md](../../AGENTS.md)）に反する対応が必要な場合は、公開を見送るかを決め直し、[decisions.md](../decisions.md) に残す。
