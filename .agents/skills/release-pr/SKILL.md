---
name: release-pr
description: バージョンを上げる PR を作る。前のリリースからの変更を調べ、バージョン番号とリリースノート（日本語・English）を提案し、1 回の確認のあとでドラフトの PR を作る。"バージョンを上げる PR を作って"、"リリース PR"、"release PR"、"0.3.0 を出したい"、"minor を上げて" などと依頼されたときに使う。
---

# バージョンを上げる PR を作る

依頼に、バージョン番号（例: `0.3.0`）か、上げる桁（`patch`・`minor`・`major`）があれば、提案より優先する。

利用者に決めてもらうのは、手順 6 の確認の 1 回だけにする。それ以外は、自分で判断して進める。

## 手順

1. 状態を確認する。
   - `git status`。未コミットの変更があれば、作らずに伝える。
   - `git fetch origin main --tags`
   - 今のバージョン: `git show origin/main:app/build.gradle.kts` の `versionName`
   - 前のリリース: `gh release list`（ドラフトも出る）。公開済みの最新のタグを `<前のタグ>` にする。
   - `gh pr list` に、バージョンを上げる PR が開いていれば、作らずに URL を伝える。
   - 今のバージョンが `<前のタグ>` より大きい（上げたが、まだ公開していない）ときは、作らずに伝える。公開前は、バージョンを上げずにドラフトを作り直せる（`docs/release.md` の「失敗したとき」）。指定があれば、この理由では止めない。
2. 前のリリースからの変更を調べ、利用者に影響するものを拾う。
   - `git log <前のタグ>..origin/main --oneline`
   - `git diff <前のタグ> origin/main --stat`。件名だけで判断せず、影響がありそうな差分は中身を読む。
   - 影響するもの: アプリの動作・画面・文言、`AndroidManifest.xml`、ビルド設定、アプリに入る依存ライブラリ。
   - 影響しないもの: 文書、CI、テスト、テストだけで使う依存、開発用のツール。
   - 影響するものがなく、指定もなければ、バージョンを上げる必要がないことを伝えて止まる。
3. バージョン番号を決める。

   | 変更の内容 | 上げる桁 | 例 |
   | --- | --- | --- |
   | 使い方や動作が変わる機能の追加・変更 | MINOR | 0.1.2 → 0.2.0 |
   | 不具合の修正、小さな改善、依存の更新 | PATCH | 0.1.2 → 0.1.3 |

   - コミットの種類（`feat:` など）だけで機械的に決めず、変更の内容で判断する。
   - MAJOR は、指定されたときだけ上げる。1.0.0 は自動で提案しない（`docs/decisions.md` の G7）。
4. バージョンを検査する。指定されたものが次のどれかに当たるときは、作らずに理由を伝える。
   - `MAJOR.MINOR.PATCH`（先頭に 0 を付けない数字）の形でない。MINOR か PATCH が 99 を超える（`versionCode` が重なる）。
   - 今のバージョン以下である。
   - タグがある（`git ls-remote --tags origin vX.Y.Z`）。
   - リリースがある。ドラフトも含める（`gh release list`）。
5. リリースノートを日本語と English で下書きする。
   - 利用者向けに、何が変わったか、何が直ったかを書く。PR のタイトルやコミットの件名の一覧を流用しない。
   - 各言語は 500 文字まで（Google Play の上限。[公式の文書](https://support.google.com/googleplay/android-developer/answer/9859348)）。
   - 2 つの言語で、内容をそろえる。
   - 宣伝や、利用者に操作を求める文は書かない。特定の事業者・料金・割引、番号・個人情報も書かない。
   - 利用者に影響する変更がないのに指定で作るときは、内部の改善だけであることを短く書く。ない変更を書かない。
6. 次をまとめて示し、1 回だけ確認する。
   - 今のバージョンと、新しいバージョン、その理由
   - 日本語と English のリリースノートの全文

   利用者が直したら、直した内容で手順 4・5 の条件を確かめ、問題がなければ、聞き直さずに進む。
7. `origin/main` からブランチを作る（`git switch -c release/vX.Y.Z origin/main`）。調べたあとに `origin/main` が進んでいたら、手順 2 からやり直す。
8. ファイルを直す。
   - `app/build.gradle.kts`: `versionName` と `versionCode`（`MAJOR * 10000 + MINOR * 100 + PATCH`）
   - `docs/play/release-notes/ja-JP.txt`・`en-US.txt`: 今回の内容に置き換える（前の内容は残さない。言語タグは書かない）。
9. 検査する。失敗したら、原因を直すか、直せなければ止めて伝える。
   - `scripts/check-version.sh`
   - 文字数: `python3 -I -c 'import sys; [print(p, len(open(p, encoding="utf-8").read().strip())) for p in sys.argv[1:]]' docs/play/release-notes/ja-JP.txt docs/play/release-notes/en-US.txt`
   - `./gradlew testDebugUnitTest lintDebug assembleDebug`
10. `git-commit` スキルの手順でコミットする（件名の例: `chore(release): バージョンを X.Y.Z に上げる`）。
11. `github-pr-create` スキルの手順で、ドラフトの PR を作る。
    - タイトルの例: `chore(release): X.Y.Z`
    - 本文の「概要」に、バージョンとその理由を書く。「変更内容」に、リリースノートの全文を載せる。
    - 本文の「実機で確認した場合」に、全項目の確認が必要か、不要かと、その理由を書く。`docs/release.md` の「手順」の 4 の条件に、手順 2 の差分を 1 つずつ照らす。実機で確認していなければ、未実施と書く。

## 禁止事項

- タグを打たない。リリースを作成・公開しない。PR をマージしない。
