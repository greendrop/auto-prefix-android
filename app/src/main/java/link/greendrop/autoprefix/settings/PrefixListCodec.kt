package link.greendrop.autoprefix.settings

import java.net.URLDecoder
import java.net.URLEncoder
import link.greendrop.autoprefix.core.PrefixEntry
import link.greendrop.autoprefix.core.PrefixValidator

/**
 * 一覧を 1 つの文字列にする。1 件 1 行で、`id,有効(0/1),表示名,番号`。表示名は URL エンコードする。
 */
object PrefixListCodec {

    fun encode(entries: List<PrefixEntry>): String = entries.joinToString("\n") {
        listOf(it.id, if (it.enabled) "1" else "0", URLEncoder.encode(it.name, "UTF-8"), it.number).joinToString(",")
    }

    /** 読めない行と、番号が使えない行は捨てる。発信を妨げないため、例外は出さない。 */
    fun decode(text: String): List<PrefixEntry> = text.lineSequence().mapNotNull { line ->
        val parts = line.split(",")
        if (parts.size != 4) return@mapNotNull null
        val (id, enabled, name, number) = parts
        if (id.isEmpty() || PrefixValidator.validate(number) != null) return@mapNotNull null
        val decodedName = try {
            URLDecoder.decode(name, "UTF-8")
        } catch (_: IllegalArgumentException) {
            return@mapNotNull null
        }
        PrefixEntry(id, decodedName, number, enabled == "1")
    }.toList()
}
