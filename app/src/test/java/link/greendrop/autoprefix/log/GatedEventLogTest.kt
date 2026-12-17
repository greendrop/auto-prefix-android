package link.greendrop.autoprefix.log

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class GatedEventLogTest {

    @get:Rule
    val folder = TemporaryFolder()

    private var enabled = false
    private val file by lazy { File(folder.root, "log.txt") }
    private val log by lazy { GatedEventLog(FileEventLog(file)) { enabled } }

    @Test
    fun does_not_write_while_off() {
        log.append("m1")
        assertEquals(emptyList<String>(), log.read().map { it.message })
        assertEquals(false, file.exists())
    }

    @Test
    fun writes_while_on() {
        enabled = true
        log.append("m1")
        assertEquals(listOf("m1"), log.read().map { it.message })
    }

    @Test
    fun turning_off_keeps_existing_entries_until_cleared() {
        enabled = true
        log.append("m1")
        enabled = false
        log.append("m2")
        assertEquals(listOf("m1"), log.read().map { it.message })
        log.clear()
        assertEquals(emptyList<String>(), log.read().map { it.message })
    }
}
