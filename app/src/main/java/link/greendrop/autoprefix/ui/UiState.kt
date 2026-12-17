package link.greendrop.autoprefix.ui

import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.telecom.RoleState

/** メイン画面の状態。 */
data class UiState(
    val roleState: RoleState,
    /** 「発信時に選択ダイアログを表示」。オフのときは、プレフィックスを付けずに発信する。 */
    val showDialog: Boolean,
    /** 並び順どおりのプレフィックスの一覧。 */
    val prefixes: List<PrefixEntry>,
) {
    /** 発信の転送アプリ（ロール）が未設定で、プレフィックスを付けられない。 */
    val needsRole: Boolean get() = roleState == RoleState.NOT_HELD
}
