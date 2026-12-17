package link.greendrop.autoprefix.settings

import link.greendrop.autoprefix.core.PrefixEntry

/**
 * 設定の読み書き。
 *
 * `onPlaceCall()` は 5 秒以内の応答が必要なため、同期で読み書きする。
 */
interface SettingsRepository {

    /** プレフィックスの一覧。並び順は一覧の順。初回は 184・186（オフ）が入っている。 */
    var prefixes: List<PrefixEntry>

    /** 発信のたびに選択ダイアログを出すか。既定はオフ。 */
    var showDialog: Boolean

    /** 初回案内を済ませたか。発信の転送アプリ（ロール）を取得できたら true にする。 */
    var onboardingDone: Boolean

    /** 画面の配色。既定は端末に合わせる。 */
    var themeMode: ThemeMode

    /** 発信の判定を記録するか（診断）。既定はオフ。オフにしても、これまでの記録は残る。 */
    var diagnosticsEnabled: Boolean
}
