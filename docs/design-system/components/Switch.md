# Switch

オン／オフを切り替えるスイッチ。大（52×32、つまみ 24）はスイッチ帯、小（44×26、つまみ 20）はリストの行で使う。

- オン：トラック `primary`、つまみ `switch-thumb-on`。オフ：トラック `switch-track-off`、つまみ `switch-thumb-off`。
- 角丸は `radius-full`。つまみの内側の余白は大 4px・小 3px。
- `switch-track-off` は面との差が小さいので、状態はつまみの位置と、行のラベルや読み上げ（「オン」「オフ」）でも伝える。
- タップ領域は行全体、または 44×44 以上にする。
- Compose では Material 3 の `Switch` の色をこのトークンで上書きして使う。
