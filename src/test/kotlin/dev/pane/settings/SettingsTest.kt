package dev.pane.settings

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SettingsTest {
    enum class Mode { ALL, SOME, NONE }

    class Filter(var name: String = "", var on: Boolean = true, var pattern: String = "")

    class Config {
        var toasts = false
        var mode = Mode.ALL
        var seconds = 5
        var prefix = "msg"
        var filters: MutableList<Filter> = arrayListOf(Filter("Votes", true, "^vote"))
        var replacements: MutableList<String> = arrayListOf("a => b")
    }

    private var config = Config()
    private var changes = 0

    private val s = settings("Test", 0, { config }, { Config() }) {
        page("One") {
            section("Alerts") {
                toggle("Toasts", Config::toasts) { description = "A card over the game for each DM" }
                choice("Notify for", Config::mode, { it.name.lowercase() })
                slider("Seconds", Config::seconds, 1..30) { step = 5 }
            }
            section {
                text("Prefix", Config::prefix) { check = { if (it.isBlank()) "Empty" else null } }
                entries("Filters", Config::filters, { Filter() }, {
                    title = { it.name }
                    key = { Triple(it.name, it.on, it.pattern) }
                    copy = { Filter(it.name, it.on, it.pattern) }
                }) {
                    text("Name", Filter::name)
                    regex("Regex", Filter::pattern)
                }
                lines("Replacements", Config::replacements)
            }
        }
        onChange = { changes++ }
    }

    private inline fun <reified T : Setting> row(label: String): T = s.rows().first { it.label == label } as T

    @Test
    fun rowsReadAndWriteTheModel() {
        val toasts = row<Toggle>("Toasts")
        assertFalse(toasts.get())
        toasts.put(true)
        assertTrue(config.toasts)
        assertEquals(1, changes)
        // the same value again is no change
        toasts.put(true)
        assertEquals(1, changes)
    }

    @Test
    fun theModelIsReadEachTime() {
        config = Config().apply { seconds = 20 }
        assertEquals(20, row<Slider>("Seconds").get())
    }

    @Test
    fun changedAndReset() {
        val mode = row<Choice<Mode>>("Notify for")
        assertFalse(mode.changed)
        mode.put(Mode.NONE)
        assertTrue(mode.changed)
        assertTrue(s.pages[0].changed)
        s.pages[0].reset()
        assertEquals(Mode.ALL, config.mode)
        assertFalse(s.pages[0].changed)
    }

    @Test
    fun entries() {
        val filters = row<Entries<Filter>>("Filters")
        assertFalse(filters.changed)
        val added = filters.add()
        assertEquals(2, config.filters.size)
        assertTrue(filters.changed)
        // each entry has its own rows, bound to it
        val (_, rows) = filters.rows()[1]
        (rows[0] as Text).put("Raffle")
        assertEquals("Raffle", added.name)
        filters.move(added, -1)
        assertEquals("Raffle", config.filters[0].name)
        filters.reset()
        assertEquals(listOf("Votes"), config.filters.map { it.name })
        // a copy, not the default's own entry
        config.filters[0].name = "Changed"
        assertTrue(filters.changed)
    }

    @Test
    fun entriesKeepTheirRowsWhileThere() {
        val filters = row<Entries<Filter>>("Filters")
        val before = filters.rows()[0].second
        filters.add()
        assertTrue(before === filters.rows()[0].second)
    }

    @Test
    fun lines() {
        val lines = row<Lines>("Replacements")
        lines.add()
        lines.put(1, "c => d")
        assertEquals(listOf("a => b", "c => d"), config.replacements)
        assertTrue(lines.changed)
        lines.remove(0)
        assertEquals(listOf("c => d"), config.replacements)
        lines.reset()
        assertEquals(listOf("a => b"), config.replacements)
    }

    @Test
    fun search() {
        val toasts = row<Toggle>("Toasts")
        assertTrue(toasts.matches("toast"))
        assertTrue(toasts.matches("over the game"))
        assertTrue(toasts.matches("  "))
        assertFalse(toasts.matches("regex"))
    }

    @Test
    fun sliderSnapsToItsSteps() {
        val seconds = row<Slider>("Seconds")
        assertEquals(1, seconds.snap(-4))
        assertEquals(6, seconds.snap(7))
        // its ends, steps or not
        assertEquals(30, seconds.snap(30))
    }

    @Test
    fun checks() {
        assertNull(regexError("^\\[L\\] "))
        assertNotNull(regexError("(unclosed"))
        assertEquals("Empty", row<Text>("Prefix").check(" "))
        val n = Number("N", { 0 }, {}, null, 0..10)
        assertEquals(4, n.parse(" 4 "))
        assertNull(n.parse("11"))
        assertNull(n.parse("x"))
    }

    @Test
    fun rowsShowTheFirstSentence() {
        assertEquals("Older ones go when you next join", brief("Older ones go when you next join. DMs are kept always"))
        assertEquals("As qwen2.5:3b, or e.g. another", brief("As qwen2.5:3b, or e.g. another"))
        assertEquals("One sentence", brief("One sentence."))
    }
}
