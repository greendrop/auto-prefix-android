package link.greendrop.autoprefix.ui

import org.json.JSONObject

/** 使っているライブラリ 1 件。 */
data class LibraryLicense(
    val id: String,
    val name: String,
    val version: String,
    /** 提供元（組織名、なければ開発者名）。わからなければ空。 */
    val provider: String,
    val website: String?,
    /** ライセンスの名前（例: Apache License 2.0）。複数あれば並べる。 */
    val licenseNames: List<String>,
    /** ライセンス本文。 */
    val licenseText: String,
)

/**
 * ビルド時に自動生成される `res/raw/aboutlibraries.json`（AboutLibraries の Gradle プラグイン）を読む。
 * ネットワークは使わない。読めない項目は飛ばし、名前の順に並べる。
 */
fun parseLicenses(json: String): List<LibraryLicense> {
    val root = JSONObject(json)
    val licenses = root.optJSONObject("licenses") ?: JSONObject()
    val libraries = root.optJSONArray("libraries") ?: return emptyList()
    val result = ArrayList<LibraryLicense>(libraries.length())
    for (i in 0 until libraries.length()) {
        val lib = libraries.optJSONObject(i) ?: continue
        val id = lib.optString("uniqueId")
        val name = lib.optString("name").ifBlank { id }
        if (id.isBlank()) continue
        val keys = lib.optJSONArray("licenses")
        val defs = (0 until (keys?.length() ?: 0)).mapNotNull { licenses.optJSONObject(keys!!.optString(it)) }
        val provider = lib.optJSONObject("organization")?.optString("name").orEmpty()
            .ifBlank { lib.optJSONArray("developers")?.optJSONObject(0)?.optString("name").orEmpty() }
        result += LibraryLicense(
            id = id,
            name = name,
            version = lib.optString("artifactVersion"),
            provider = provider,
            website = lib.optString("website").ifBlank { null },
            licenseNames = defs.map { it.optString("name") }.filter { it.isNotBlank() },
            licenseText = defs.map { it.optString("content") }.filter { it.isNotBlank() }.distinct().joinToString("\n\n"),
        )
    }
    return result.sortedBy { it.name.lowercase() }
}
