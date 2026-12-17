package link.greendrop.autoprefix.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LicensesTest {
    private val json = """
        {"libraries":[
          {"uniqueId":"x:b","name":"Bravo","artifactVersion":"2","organization":{"name":"Org B"},"licenses":["MIT"]},
          {"uniqueId":"x:a","name":"alpha","artifactVersion":"1","developers":[{"name":"Dev A"}],"website":"https://example.com","licenses":["Apache-2.0","MIT"]},
          {"name":"no id"}
        ],
        "licenses":{"MIT":{"name":"MIT License","content":"mit text"},"Apache-2.0":{"name":"Apache License 2.0","content":"apache text"}}}
    """

    @Test
    fun 名前順に並べ_提供元とライセンスを読む() {
        val libs = parseLicenses(json)
        assertEquals(listOf("alpha", "Bravo"), libs.map { it.name })
        assertEquals("Dev A", libs[0].provider)
        assertEquals("Org B", libs[1].provider)
        assertEquals(listOf("Apache License 2.0", "MIT License"), libs[0].licenseNames)
        assertEquals("apache text\n\nmit text", libs[0].licenseText)
        assertEquals("https://example.com", libs[0].website)
    }

    @Test
    fun ライブラリがなければ空() {
        assertTrue(parseLicenses("{}").isEmpty())
    }
}
