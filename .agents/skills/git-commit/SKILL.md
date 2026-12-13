---
name: git-commit
description: 変更を確認し、意味のある単位に分けて Conventional Commits 形式でコミットする。"commit"、"コミット"、"コミットして"、"変更をコミット" などと依頼されたときに使う。
---

# コミットを作成する

## 手順

1. 現在の状態を確認する。
   - `git branch --show-current`
   - `git status`
   - `git diff` と `git diff --staged`（未追跡ファイルは中身も読む）
   - `git log --oneline -5`
   - `gh repo view --json defaultBranchRef --jq .defaultBranchRef.name`（デフォルトブランチ名。失敗する場合は `git symbolic-ref --short refs/remotes/origin/HEAD` の結果から先頭の `origin/` を外す）
2. 現在のブランチがデフォルトブランチまたは `main` の場合は、作業内容に合わせたブランチ（例: `feat/prefix-settings`）を `git switch -c <branch>` で作る。デフォルトブランチと `main` には直接コミットしない。
3. 差分に `.env`、署名鍵、API キーなどの認証情報がないことを確認する。見つけた場合はコミットせず、報告する。
4. 変更を目的ごとにグループ分けする。目的の違う変更は別のコミットにする（例: 機能追加と依存更新）。
   - ステージ済みの変更がある場合は、ステージを外してよいかをユーザーに確認し、`git restore --staged :/` で外してから分ける。外さないと最初のコミットに混ざる。
5. グループごとに、対象ファイルを指定して `git add` し、コミットする。

   ```bash
   git commit -F - <<'EOF'
   <type>(<scope>): <subject>

   <詳細（不要なら省略）>

   Co-Authored-By: <AI ツール名・モデル名> <メールアドレス>
   EOF
   ```

6. 作成したコミットの一覧（ハッシュと件名）を報告する。

## コミットメッセージの形式

| type | 用途 |
| --- | --- |
| `feat` | 機能の追加 |
| `fix` | バグ修正 |
| `refactor` | 機能を変えないコード改善 |
| `perf` | 性能改善 |
| `test` | テストの追加・修正 |
| `docs` | ドキュメントのみの変更 |
| `style` | 書式のみの変更 |
| `ci` | CI/CD の変更 |
| `chore` | ビルド・ツール・依存関係などの変更 |

- `scope` は機能名やディレクトリ名（例: `rule`、`redirect`、`log`）。全体に関わる場合は省略する。
- `subject` は日本語で 72 文字以内。末尾に句点やピリオドを付けない。コード内の識別子はそのまま書く。
- `Co-Authored-By` は使っている AI ツールの指定に従う。指定がなければ、ツール名とモデル名、そのツールの公式の noreply アドレスを書く。アドレスが分からない場合は行ごと省略する。

## 禁止事項

- `--no-verify` を使わない。フックが失敗した場合は原因を直してから、コミットし直す。
- 空のコミットを作らない。
- 依頼されていない push や `--amend` をしない。
