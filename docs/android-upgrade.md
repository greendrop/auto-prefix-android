# Android の新しいバージョンへの追従

年 1 回、Android の次のメジャーバージョンの beta が出たときに、エミュレータで確認する（[decisions.md](decisions.md) の G5）。見るのは、`CallRedirectionService` と選択ダイアログの動きが変わっていないかである。

**緊急通報番号（110・118・119）には、エミュレータでも発信しない。** 緊急番号の除外は単体テストで確認する。発信先には、ダミーの番号を使う。

## 1. 変更点を読む

`N` は新しいバージョンの番号。

- `https://developer.android.com/about/versions/N/release-notes`
- `https://developer.android.com/about/versions/N/behavior-changes-all`（`targetSdk` に関係なく変わること）
- `https://developer.android.com/about/versions/N/behavior-changes-N`（`targetSdk` を上げると変わること）
- `https://developer.android.com/about/versions/N/setup-sdk`（ビルドの設定）

通話（Telecom）、ロール、バックグラウンドからの画面の起動、ダイアログとウィンドウ、ロック画面、ユーザー補助、プロセスの制限（メモリなど）に関する項目を探す。

## 2. beta のエミュレータを用意する

Android Studio の SDK Manager と Device Manager（プレビュー版の Android Studio が必要なことがある）か、次のコマンドを使う。`sdkmanager`・`avdmanager` は `$ANDROID_HOME/cmdline-tools/latest/bin/`、`emulator` は `$ANDROID_HOME/emulator/` にある。

```sh
# beta や preview のイメージは、--channel=3 で一覧に出る
sdkmanager --list --channel=3 | grep 'system-images;android-'
sdkmanager --channel=3 "system-images;android-38.0-beta2;google_apis_playstore_ps16k;arm64-v8a"
avdmanager create avd -n AutoPrefix_beta -d pixel_9_pro \
  -k "system-images;android-38.0-beta2;google_apis_playstore_ps16k;arm64-v8a"
emulator -avd AutoPrefix_beta
```

- コマンドのイメージ名は Apple シリコンの Mac の例（`arm64-v8a`）である。x86_64 のホストでは、`x86_64` のイメージに読み替える。
- イメージ名はバージョンごとに変わる。一覧から選ぶ。Google Play 版は、Google の電話アプリと TalkBack が入っている。preview のライセンスの承諾を求められることがある。
- 起動したら、ビルドの番号を控える（`adb shell getprop ro.build.id`）。beta の間は、`ro.build.version.sdk` が前のバージョンの値のままのことがある。

### 国コードを日本にする

エミュレータのネットワークは `us` なので、通常のビルドではすべて `OUTSIDE_JAPAN`（無変更）になる。Google Play 版は root が使えず、`emulator -change-country jp` でもネットワークの国コードは変わらなかった。そのため、次の順で確認する。

1. 通常のビルドで発信し、`OUTSIDE_JAPAN` になることを確認する。
2. `PrefixRedirectionService` の `networkCountryIso` を `"jp"` に固定した一時ビルドを入れる。APK ができたら、すぐにソースを戻す。**この変更はコミットしない**（`git status` で確認する）。

## 3. エミュレータで確認する

`./gradlew testDebugUnitTest lintDebug assembleDebug` が通ることを先に確認する。アプリを入れたら、ダイアログをオン、プレフィックスを 1 つ有効、設定の「診断」の記録をオンにする。結果は「診断」の画面で見る（デバッグビルドは `adb shell run-as link.greendrop.autoprefix cat files/event_log.txt` でも読める）。

発信は、電話アプリの画面の発信ボタンから行う。`adb shell am start -a android.intent.action.DIAL -d tel:09000000000` で番号を入れた画面を開ける。通話は `adb shell input keyevent KEYCODE_ENDCALL` で切る。

| 項目 | 操作 | 期待する記録の `reason`（`result`） |
| --- | --- | --- |
| ロールの取得 | 初回案内の「設定をはじめる」から、このアプリを選ぶ。`adb shell cmd role get-role-holders android.app.role.CALL_REDIRECTION` にパッケージ名が出る | — |
| 付与 | ダイアログでプレフィックスを選ぶ | `SELECTED(184)`（`Redirect`） |
| プレフィックスなし・キャンセル・時間切れ | それぞれ操作する | `NO_PREFIX_CHOSEN`・`CANCELED`・`TIMEOUT` |
| ダイアログが毎回出る | 電話アプリの画面から 15 回続けて発信する | すべての記録に表示の時間（`shown=`、画面では「表示 …ms」）がある |
| 除外と二重付与 | `0120000000` と `18409000000000` に発信する | `EXCLUDED`・`ALREADY_PREFIXED` |
| ロック中 | 下を参照 | `LOCKED` |
| TalkBack がオン | 下を参照 | `SCREEN_READER` |
| R8 を有効にしたビルド | 下を参照 | 付与とダイアログが同じように動く |

ダイアログは、記録だけでなく、画面でも見る（`adb exec-out screencap -p > shot.png`）。音声操作（`allowInteractiveResponse=false`）は、エミュレータでは確認していない。

```sh
# ロック中。画面ロックが「なし」だとロックにならないので、先に有効にする
adb shell locksettings set-disabled false
adb shell input keyevent KEYCODE_SLEEP
adb shell am start -a android.intent.action.CALL -d tel:09000000000
adb shell input keyevent KEYCODE_WAKEUP
adb shell wm dismiss-keyguard

# TalkBack をオンにする
adb shell settings put secure enabled_accessibility_services \
  com.google.android.marvin.talkback/com.google.android.marvin.talkback.TalkBackService
adb shell settings put secure accessibility_enabled 1
# 終わったらオフにする
adb shell settings delete secure enabled_accessibility_services
adb shell settings put secure accessibility_enabled 0
```

R8 を有効にしたビルドは、`./gradlew assembleRelease` の APK に、手元のデバッグ鍵で署名して入れる（`apksigner` は `$ANDROID_HOME/build-tools/<バージョン>/`）。下の APK の名前は、環境変数 `AUTOPREFIX_KEYSTORE` を設定していないときのものである（[release.md](release.md) の「署名鍵」）。

```sh
apksigner sign --ks ~/.android/debug.keystore --ks-pass pass:android \
  --out /tmp/autoprefix-release.apk app/build/outputs/apk/release/app-release-unsigned.apk
adb install -r /tmp/autoprefix-release.apk
```

## 4. `targetSdk` を上げる

正式版が出てから上げる。beta で試すだけなら、`setup-sdk` のページの `compileSdkPreview`・`targetSdkPreview` を手元で使い、コミットしない。

1. `app/build.gradle.kts` の `compileSdk` と `targetSdk` を新しいバージョンにする。必要なら `gradle/libs.versions.toml` の AGP と、Gradle Wrapper も上げる。
2. `behavior-changes-N` の項目を確認し、テスト・lint・ビルドを実行する。
3. この文書の「3. エミュレータで確認する」を、もう一度行う。
4. [release.md](release.md) の全項目の確認を、実機で行う。
5. 同じ PR で、`compileSdk`・`targetSdk` を書いた文書（`AGENTS.md`、`README.md`、`README.en.md`）を直す。`minSdk` は、この作業では変えない。

## 5. 動作が変わったときの記録

- まず、前のバージョンのエミュレータで、同じ APK・同じ操作を試し、新しいバージョンで変わったのかを切り分ける。回数で結果が変わるものは、同じ回数を試して比べる。
- 不具合は Issue にする。Android のバージョン、ビルドの番号、手順、回数、記録の `reason` を書く。番号は書かない。
- 直したら、判定や方針に関わる場合は [call-rules.md](call-rules.md)・[decisions.md](decisions.md) も直す。
- 結果は、下の「確認の記録」に 1 行足す。実機で確認したら [device-compatibility.md](device-compatibility.md) にも足す。

## 確認の記録

| 日付 | Android のバージョン（ビルド） | 結果 |
| --- | --- | --- |
| 2026-12-23 | Android 18 Beta 2（DP21.261204.009）、`targetSdk` 37 のまま | ロール、付与、「プレフィックスなし」、キャンセル、時間切れ、除外、二重付与、国外、ロック中、TalkBack は期待どおり。R8 のビルドは、ダイアログの表示（4 回）と時間切れだけを確認した。モデムに届いた番号は確認していない。**電話アプリの画面からの発信で、ダイアログが出ないことがある**（15 回中 6 回。同じ APK の Android 17 では 15 回中 0 回）。出なかった回は、選択画面の直後に電話アプリの通話画面が起動し、選択画面は作られないまま時間切れになり、無変更で発信した（[#99](https://github.com/greendrop/auto-prefix-android/issues/99)） |
| 2026-12-23 | Android 18 Beta 2（DP21.261204.009）、`targetSdk` 37 のまま | [#99](https://github.com/greendrop/auto-prefix-android/issues/99) の修正後、電話アプリの画面からの発信 15 回すべてで表示（修正前は出ない回があった。回数は測定のたびに変わる）。付与、「プレフィックスなし」、キャンセル、時間切れ、ホーム操作後の出し直し、アプリの強制停止後の発信は期待どおり。Android 17 と実機では確認していない |

このほか、Android 17 と 18 の両方で、ダイアログの上にアプリ名の文字が出る（Android のバージョンによる変化ではない。[#100](https://github.com/greendrop/auto-prefix-android/issues/100)）。
