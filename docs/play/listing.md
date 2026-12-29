# Google Play のストア掲載

Play Console の「メインのストアの掲載情報」に入れる内容。文言や画面を変えたら、この文書と画像も直し、Play Console にも反映する。特定の事業者・料金・割引は書かない（[decisions.md](../decisions.md) の D20）。番号・個人情報は書かない。

制限（[ヘルプ 9859152](https://support.google.com/googleplay/android-developer/answer/9859152?hl=en)・[9866151](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)、2026-12-23 に確認）: アプリ名 30 字、簡単な説明 80 字、詳しい説明 4000 字。

## 画像

| 項目 | ファイル |
| --- | --- |
| アプリアイコン（512×512） | [app-icon-512.png](../design-system/assets/AppIcon/app-icon-512.png) |
| フィーチャー グラフィック（1024×500） | `images/feature-ja.jpg`・`images/feature-en.jpg` |
| 携帯電話版のスクリーンショット（1080×2160、各 3 枚） | `images/{ja,en}-1-main.jpg`・`-2-picker.jpg`・`-3-add.jpg` |
| 折りたたみ デバイス版のスクリーンショット（各 3 枚） | `images/{ja,en}-fold-1-main.jpg`（内側 1:1、2076×2076）・`-fold-2-picker.jpg`（外側 10:16、1080×1728）・`-fold-3-add.jpg`（内側 4:3、2208×1656） |

スクリーンショットは、エミュレータ（Android 17）でダミーの番号とプレフィックスを使って撮った。選択ダイアログは、国コードを日本に固定した一時ビルドで撮る（[android-upgrade.md](../android-upgrade.md) の「国コードを日本にする」）。

折りたたみ向けは、同じ条件で、`adb shell wm size` を上の寸法にして撮った（ヒンジは再現していない）。条件は、3〜8 枚、各辺 960〜3840px で、内側 1:1、内側 4:3（横）、外側 10:16（縦）をそれぞれ 1 枚以上含むこと（[ヘルプ 9866151](https://support.google.com/googleplay/android-developer/answer/9866151?hl=en)、2026-12-30 に確認）。2027 年 4 月から必須になる予定（[Android Developers Blog](https://developer.android.com/blog/posts/google-play-adaptive-quality-standards)）。

「AI アセットの申告」では「ラベルを付ける」を選び、AI で作成・編集した画像にラベルを付ける。フィーチャー グラフィックは AI で作った。スクリーンショットは実際の画面なので付けない。アイコンを AI で作った場合は付ける。

## 設定

- アプリ / ゲーム: アプリ。料金: 無料。
- カテゴリ: ツール。
- 配信する国: 日本（国外のネットワークでは、プレフィックスを付けないため）。
- 既定の言語: 日本語（`ja-JP`）。翻訳: English（`en-US`）。
- ウェブサイト: `https://github.com/greendrop/auto-prefix-android`
- 連絡先のメールアドレス: Play Console で入力する（この文書には書かない）。
- プライバシー ポリシー: `https://github.com/greendrop/auto-prefix-android/blob/main/docs/privacy.md`

## 日本語

### アプリ名

自動プレフィックス（AutoPrefix）

### 簡単な説明

標準の電話アプリから発信するときに、番号の前に付けるプレフィックスを選べます。

### 詳しい説明

標準の電話アプリで番号をダイヤルすると、「プレフィックスを選択」のダイアログが出ます。タップして選ぶと、番号の前に付けて発信します。「プレフィックスなし」を選ぶと、そのまま発信します。

■ 使い方
1. アプリを開き、発信の転送（通話リダイレクト）に使うアプリとして設定します。
2. プレフィックスを登録します。184・186 は追加画面にあります。ほかの番号は、自分で入力します。
3. 「発信時に選択ダイアログを表示」をオンにして、いつもの電話アプリで発信します。

■ プライバシー
・権限（uses-permission）を 1 つも使いません。ネットワークに接続しません。
・通話履歴を読みません。通話履歴には、ダイヤルした元の番号が残ります。
・何も収集しません。広告や解析ツールはありません。

■ プレフィックスを付けない発信
・緊急通報（110・118・119）、フリーダイヤル（0120・0800）、0570 などの特番、国際番号
・日本国外のネットワークに接続中
・端末のロック中、音声操作での発信、TalkBack などの画面読み上げがオンのとき
・約 3.5 秒以内に選ばなかったとき
・判定できない番号

■ ご注意
・通話料は自己責任です。プレフィックスが使えるかは、ご利用の通話サービスの条件を確認してください。このアプリは、通話サービスと提携していません。
・機種や電話アプリによっては、動かない場合があります。
・通話リダイレクトに設定できるアプリは、同時に 1 つだけです。
・無保証で、保守はベストエフォートです。

ソースコード（Apache License 2.0）: https://github.com/greendrop/auto-prefix-android

## English

### App name

AutoPrefix

### Short description

Choose a dialing prefix when you call from your default phone app in Japan.

### Full description

Dial a number in your default phone app and AutoPrefix asks which prefix to use. Tap one to add it in front of the number, or choose "No prefix" to call as dialed.

This app is for phone networks in Japan.

How to use
1. Open the app and set it as your call redirection app.
2. Register prefixes. 184 and 186 are on the add screen. Enter any other number yourself.
3. Turn on "Show dialog when calling" and call from your usual phone app.

Privacy
- No permissions (uses-permission) at all. The app never connects to a network.
- The call log is not read. It keeps the number as you dialed it.
- Nothing is collected. No ads, no analytics.

No prefix is added for
- Emergency calls (110, 118, 119), toll-free (0120, 0800), special numbers such as 0570, and international numbers
- Calls on a network outside Japan
- A locked device, voice-initiated calls, or when a screen reader such as TalkBack is on
- No choice within about 3.5 seconds
- Numbers that cannot be classified

Please note
- Call charges are your responsibility. Check your call service's terms for prefix use. This app is not affiliated with any call service.
- It may not work on some devices or phone apps.
- Only one app can be the call redirection app at a time.
- No warranty. Maintained on a best-effort basis.

Source code (Apache License 2.0): https://github.com/greendrop/auto-prefix-android
