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

    companion object {
        const val ID_184 = "preset-184"
        const val ID_186 = "preset-186"
        private val PRESET_IDS = setOf(ID_184, ID_186)

        /**
         * あらかじめ入っている候補。既定ではオフ。削除・並べ替え・オン/オフは他と同じ。
         * 名前は作るときの言語で決めて渡す（`core` は文字列リソースを引けない）。
         */
        fun presets(name184: String = "非通知", name186: String = "番号通知"): List<PrefixEntry> = listOf(
            PrefixEntry(ID_184, name184, "184", enabled = false),
            PrefixEntry(ID_186, name186, "186", enabled = false),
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
