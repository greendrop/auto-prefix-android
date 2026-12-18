package link.greendrop.autoprefix.core

/**
 * プレフィックスの一覧の 1 件。一覧の中の位置が並び順になる。
 *
 * @param id 一覧の中で変わらない識別子。
 * @param number 数字のみ 3 桁以上（[PrefixValidator]）。
 */
data class PrefixEntry(
    val id: String,
    val name: String,
    val number: String,
    val enabled: Boolean,
) {
    /** あらかじめ入っている候補（184・186）か。 */
    val isPreset: Boolean get() = id in PRESET_IDS

    /** 候補で、名前を変えていないか。そのとき表示名は言語に合わせて解決する。 */
    val hasDefaultName: Boolean get() = isDefaultName(id, name)

    companion object {
        const val ID_184 = "preset-184"
        const val ID_186 = "preset-186"
        private val PRESET_IDS = setOf(ID_184, ID_186)

        /**
         * 候補の既定の名前（言語ごとの訳を含む）と、以前の版が保存していた名前。
         * 保存された名前がこのどれかなら「名前を変えていない」とみなし、表示のときの言語で訳す。
         */
        private val DEFAULT_NAMES = mapOf(
            ID_184 to setOf("非通知（184）", "非通知", "Hide number", "Hide number (184)"),
            ID_186 to setOf("番号通知（186）", "番号通知", "Show number", "Show number (186)"),
        )

        /** [id] の候補で、[name] が名前未変更（空、または既定の名前）か。 */
        fun isDefaultName(id: String, name: String): Boolean =
            id in PRESET_IDS && (name.isBlank() || name in DEFAULT_NAMES.getValue(id))

        /**
         * あらかじめ入っている候補。既定ではオフ。削除・並べ替え・オン/オフは他と同じ。
         * 名前は空にしておき、表示側（`ui`）が言語に合わせて解決する。
         */
        fun presets(): List<PrefixEntry> = listOf(
            PrefixEntry(ID_184, "", "184", enabled = false),
            PrefixEntry(ID_186, "", "186", enabled = false),
        )
    }
}

/** 並び順で最初の、有効な 1 件。発信ダイアログができるまでの付与に使う。 */
fun List<PrefixEntry>.firstEnabled(): PrefixEntry? = firstOrNull { it.enabled }

fun List<PrefixEntry>.removed(id: String): List<PrefixEntry> = filterNot { it.id == id }

fun List<PrefixEntry>.withEnabled(id: String, enabled: Boolean): List<PrefixEntry> =
    map { if (it.id == id) it.copy(enabled = enabled) else it }

/** [id] の要素を [delta] 個ずらす（負で上へ）。範囲外は端で止める。 */
fun List<PrefixEntry>.moved(id: String, delta: Int): List<PrefixEntry> {
    val from = indexOfFirst { it.id == id }
    if (from < 0) return this
    val to = (from + delta).coerceIn(0, lastIndex)
    return toMutableList().apply { add(to, removeAt(from)) }
}

/** [id] と同じ要素があれば置き換え、なければ末尾に足す。 */
fun List<PrefixEntry>.upserted(entry: PrefixEntry): List<PrefixEntry> =
    if (any { it.id == entry.id }) map { if (it.id == entry.id) entry else it } else this + entry

/** [number] と同じ番号を、[exceptId] 以外の要素が持っているか。 */
fun List<PrefixEntry>.hasNumber(number: String, exceptId: String? = null): Boolean =
    any { it.number == number && it.id != exceptId }
