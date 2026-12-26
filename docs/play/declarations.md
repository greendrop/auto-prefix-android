# Google Play の申告と審査

Play Console の「アプリのコンテンツ」などに入れる回答の案。アプリの動作を変えたら、この文書と Play Console の回答を直す。画面の項目は変わることがあるので、入力のときに質問を読んで確かめる。

## 回答の案

| 項目 | 回答 | 根拠 |
| --- | --- | --- |
| プライバシー ポリシー | `https://github.com/greendrop/auto-prefix-android/blob/main/docs/privacy.md` | [privacy.md](../privacy.md) |
| ログインの詳細（以前の「アプリのアクセス権」） | 「はい」（アクセス制限あり）にして、下の「審査担当者向けの説明」を手順に入れる。ユーザー名・パスワードは空欄（ログインはない） | 日本の回線でしかダイアログが出ない。[ヘルプ 9859455](https://support.google.com/googleplay/android-developer/answer/9859455?hl=en) は、場所による制限も情報の提供を求める |
| 広告 | 含まない | 広告の依存がない |
| コンテンツのレーティング | 質問票で、暴力・性的表現・ユーザー間の交流・位置情報の共有・購入などは、すべて「なし」 | ツールのアプリ |
| 対象年齢 | 18 歳以上だけを選ぶ。「未成年と判断したユーザーによる使用を制限する」はチェックしない | 子ども向けではないが、締め出す理由もない |
| データ セーフティ | ユーザーデータを収集も共有もしない | `uses-permission` がなく、ネットワークに接続しない |
| 広告 ID | 使用しない | `AD_ID` の権限がない |
| 機密性の高い権限の宣言 | 該当なし（SMS・通話履歴などの権限を使わない） | `ROLE_CALL_REDIRECTION` の宣言の要件は、記載がない（[decisions.md](../decisions.md)） |
| ニュース・行政アプリ | どれも該当しない | — |
| 金融取引機能 | 「このアプリは金融取引機能を提供していません」 | — |
| 健康アプリ | 「アプリに健康関連の機能はない」 | 緊急番号の除外は、救急の機能ではない |
| 事業者ステータス | アカウントから引き継ぐ（「はい」） | 組織アカウント |
| 利用規約の URL | 空欄 | 利用規約はない |

## 審査担当者向けの説明

このアプリは、日本以外のネットワークではダイアログを出さない。審査が国外の回線で行われると「動かない」と判断される可能性があるので、「ログインの詳細」の「新しい手順を追加」で、名前を `Japan network only` にして、その他の手順に次を書く。

```text
No login or payment. The prefix dialog appears ONLY on a Japanese mobile network; elsewhere calls go through unchanged by design.
1. Open the app and set it as the call redirection app.
2. Add prefix 184 and turn on "Show dialog when calling".
3. On a Japanese network, dial a Japanese number from the phone app. The dialog lets you pick a prefix, "No prefix", or cancel.
No permissions, no network access. Source: https://github.com/greendrop/auto-prefix-android
```

## 審査の結果

申請したら、日付・バージョン・結果を 1 行足す。断られた場合は、指摘の内容（ポリシー名）と対応も書く。

| 日付 | バージョン | 結果 | 対応 |
| --- | --- | --- | --- |
| 2026-12-26 | 0.1.2 | 承認（本番の初回の申請は 2026-12-25） | — |

## 断られた場合

1. Play Console とメールで、指摘されたポリシーと箇所を読む。
2. 掲載や回答の誤りなら、直して再申請する。アプリの修正が要るなら、Issue を作る。
3. 指摘が誤りだと考える場合は、Play Console から異議を申し立てる。
4. 権限を足す・通話以外の機能を足すなど、方針（[AGENTS.md](../../AGENTS.md)）に反する対応が必要な場合は、公開を見送るかを決め直し、[decisions.md](../decisions.md) に残す。
