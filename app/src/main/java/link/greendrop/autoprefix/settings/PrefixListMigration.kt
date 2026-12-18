package link.greendrop.autoprefix.settings

import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.core.PrefixValidator

/**
 * 1 つのプレフィックスだけを持つ以前の設定（`enabled`・`prefix`）から、一覧を作る。
 *
 * - 使える値（[PrefixValidator]）なら、先頭の 1 件にする。付与の動作は変わらない。
 * - 184・186 と同じ番号なら、新しい件は作らず、その候補に有効/無効を引き継ぐ。
 * - 使えない値は引き継がない（以前も付与されなかった）。
 *
 * @param presets あらかじめ入れる候補（名前は、そのときの言語で作ったもの）。
 * @param newId 新しい件の識別子を作る。
 */
fun migrateLegacySettings(
    enabled: Boolean,
    prefix: String,
    presets: List<PrefixEntry> = PrefixEntry.presets(),
    newId: () -> String,
): List<PrefixEntry> {
    if (PrefixValidator.validate(prefix) != null) return presets
    val preset = presets.firstOrNull { it.number == prefix }
    if (preset != null) return presets.map { if (it == preset) it.copy(enabled = enabled) else it }
    return listOf(PrefixEntry(newId(), prefix, prefix, enabled)) + presets
}
