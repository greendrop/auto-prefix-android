package link.greendrop.autoprefix.log

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class FileEventLogTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun log(max: Int) = FileEventLog(File(folder.root, "log.txt"), max)

    @Test
    fun keeps_only_the_newest_lines() {
        val log = log(3)
        (1..5).forEach { log.append("m$it") }
        assertEquals(listOf("m5", "m4", "m3"), log.read().map { it.message })
    }

    @Test
    fun default_limit_is_200() {
        val log = FileEventLog(File(folder.root, "log.txt"))
        (1..205).forEach { log.append("m$it") }
        val read = log.read()
        assertEquals(200, read.size)
        assertEquals("m205", read.first().message)
        assertEquals("m6", read.last().message)
    }
}
