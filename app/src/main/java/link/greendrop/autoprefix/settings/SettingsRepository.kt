package link.greendrop.autoprefix.settings

/**
 * 設定の読み書き。
 *
 * `onPlaceCall()` は 5 秒以内の応答が必要なため、同期で読み書きする。
 */
interface SettingsRepository {

    /** 付与が有効か。既定は無効。 */
    var enabled: Boolean

    /** 未設定（空）のときは何も付与しない。 */
    var prefix: String

    /** 付与しない番号。[link.greendrop.autoprefix.core.PhoneNumber.normalize] を通した値を保存する。 */
    var excludedNumbers: Set<String>
}
