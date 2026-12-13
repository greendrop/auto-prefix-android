---
name: github-pr-create
description: 現在のブランチの変更を確認し、GitHub の Pull Request を作成する。"create PR"、"PR作成"、"PRを作って"、"プルリクエスト作成" などと依頼されたときに使う。
---

# Pull Request を作成する

## 手順

1. 現在の状態を確認する。
   - `git branch --show-current`
   - `git status`
   - `gh repo view --json defaultBranchRef --jq .defaultBranchRef.name`（デフォルトブランチ名。以降の `<default>`）
   - `git fetch origin <default>`
   - `git log origin/<default>..HEAD --oneline`
   - `git diff origin/<default>...HEAD`
   - `gh pr view`（このブランチの PR が既にあるか）
2. 未コミットの変更がある場合は、PR に含めるかをユーザーに確認する。含める場合は `git-commit` スキルでコミットし、手順1の確認をやり直す。
3. 次の場合は PR を作成せず、理由を伝える。
   - 現在のブランチがデフォルトブランチまたは `main`
   - `origin/<default>` との差分のコミットがない
   - このブランチの PR が既に開いている（URL を伝える）
4. 差分、コミットメッセージ、PR のタイトルと本文に、認証情報がないことを確認する。見つけた場合は push せず、報告する。
5. `.github/pull_request_template.md` があれば、その見出しの構成で本文を書く。なければ「概要」「変更内容」の構成にする。
   - タイトルは日本語で 70 文字以内。
   - テンプレートの HTML コメントは本文に残さない。
   - 「確認」は、実際に実行して成功した項目だけにチェックを付ける。実機で確認していないことは、確認済みと書かない。
   - 対応する Issue があれば、「概要」に `Closes #<番号>` を書く（一部だけの対応なら `Refs #<番号>`）。
6. ブランチを push して、ドラフトの PR を作成する。

   ```bash
   git push -u origin HEAD
   gh pr create --draft --base <default> --title "<タイトル>" --body-file - <<'EOF'
   <テンプレートに沿った本文>

   <署名>
   EOF
   ```

   署名は使っている AI ツールの指定に従う。指定がなければ `🤖 Generated with <ツール名>` とする。
7. PR の URL を報告する。
