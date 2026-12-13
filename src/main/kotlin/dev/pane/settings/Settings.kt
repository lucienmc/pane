package dev.pane.settings

import dev.pane.PixelIcon
import net.minecraft.client.gui.GuiGraphics
import kotlin.reflect.KMutableProperty1

/**
 * A mod's settings: its pages of sections of rows, bound to its config. Changes apply as they are made ([onChange]
 * after each); [onSave] when the screen closes. Made fresh each time the screen opens, so defaults are read once.
 *
 * ```
 * settings("Parley", Theme.ACCENT, { Parley.config }, { Parley.defaults() }) {
 *     page("DMs", PixelIcon.DMS) {
 *         section("Alerts") {
 *             toggle("Toast for a new DM", ParleyConfig::dmToasts)
 *         }
 *     }
 *     onSave = { Parley.config.save() }
 * }
 * ```
 */
class Settings(val title: String, val color: Int) {
    val pages = ArrayList<Page>()

    /** After any change: what must follow it at once (reload what the config makes). */
    var onChange: () -> Unit = {}

    /** When the screen closes: write the config. */
    var onSave: () -> Unit = {}

    /** Every row on every page, and in every section, entries' rows aside. */
    fun rows(): List<Setting> = pages.flatMap { p -> p.sections.flatMap { it.rows } }

    internal fun wire() {
        for (row in rows()) {
            row.onChange = { onChange() }
        }
    }
}

class Page(val name: String, val icon: PixelIcon?) {
    val sections = ArrayList<Section>()

    val changed: Boolean get() = sections.any { s -> s.rows.any { it.changed } }

    fun reset() {
        for (s in sections) for (r in s.rows) r.reset()
    }
}

class Section(val title: String?, val rows: List<Setting>)

/** Makes a mod's [Settings], its rows bound to what [model] gives, reset to what [defaults] gives. */
fun <C> settings(title: String, color: Int, model: () -> C, defaults: (() -> C)? = null, block: SettingsBuilder<C>.() -> Unit): Settings {
    val b = SettingsBuilder(title, color, model, defaults?.let { d -> lazy(d) })
    b.block()
    return b.settings.also { it.wire() }
}

class SettingsBuilder<C> internal constructor(title: String, color: Int, private val model: () -> C, private val defaults: Lazy<C>?) {
    internal val settings = Settings(title, color)

    var onChange: () -> Unit
        get() = settings.onChange
        set(value) {
            settings.onChange = value
        }

    var onSave: () -> Unit
        get() = settings.onSave
        set(value) {
            settings.onSave = value
        }

    fun page(name: String, icon: PixelIcon? = null, block: PageBuilder<C>.() -> Unit) {
        settings.pages += Page(name, icon).also { PageBuilder(it, model, defaults).block() }
    }
}

class PageBuilder<C> internal constructor(private val page: Page, private val model: () -> C, private val defaults: Lazy<C>?) {
    /** A section under a heading; null for none, as a page's first often has. */
    fun section(title: String? = null, block: Rows<C>.() -> Unit) {
        page.sections += Section(title, Rows(model, defaults?.let { d -> { d.value } }).also(block).rows)
    }
}

/** The rows of a section, or of an entry's card: bound to properties of what [model] gives. */
class Rows<C> internal constructor(private val model: () -> C, private val defaults: (() -> C)?) {
    internal val rows = ArrayList<Setting>()

    private fun <T> default(p: KMutableProperty1<C, T>): (() -> T)? = defaults?.let { d -> { p.get(d()) } }

    fun <S : Setting> add(row: S, block: S.() -> Unit = {}): S = row.also(block).also { rows += it }

    fun toggle(label: String, p: KMutableProperty1<C, Boolean>, block: Toggle.() -> Unit = {}) =
        add(Toggle(label, { p.get(model()) }, { p.set(model(), it) }, default(p)), block)

    fun <T> choice(label: String, p: KMutableProperty1<C, T>, options: List<T>, block: Choice<T>.() -> Unit = {}) =
        add(Choice(label, { p.get(model()) }, { p.set(model(), it) }, default(p), { options }), block)

    /** One of an enum's values, named by [name]. */
    inline fun <reified E : Enum<E>> choice(label: String, p: KMutableProperty1<C, E>, noinline name: (E) -> String, noinline block: Choice<E>.() -> Unit = {}) =
        choice(label, p, enumValues<E>().toList()) {
            this.name = name
            block()
        }

    fun slider(label: String, p: KMutableProperty1<C, Int>, range: IntRange, block: Slider.() -> Unit = {}) =
        add(Slider(label, { p.get(model()) }, { p.set(model(), it) }, default(p), range), block)

    fun text(label: String, p: KMutableProperty1<C, String>, block: Text.() -> Unit = {}) =
        add(Text(label, { p.get(model()) }, { p.set(model(), it) }, default(p)), block)

    /** A regex: refused, with the reason, while it doesn't compile. */
    fun regex(label: String, p: KMutableProperty1<C, String>, block: Text.() -> Unit = {}) = text(label, p) {
        wide = true
        maxLength = 1024
        check = ::regexError
        block()
    }

    fun number(label: String, p: KMutableProperty1<C, Int>, range: IntRange, block: Number.() -> Unit = {}) =
        add(Number(label, { p.get(model()) }, { p.set(model(), it) }, default(p), range), block)

    fun swatches(label: String, p: KMutableProperty1<C, String>, swatches: List<Pair<String, Int>>, block: Swatches.() -> Unit = {}) =
        add(Swatches(label, { p.get(model()) }, { p.set(model(), it) }, default(p), swatches), block)

    fun action(label: String, button: String, run: () -> Unit, block: Action.() -> Unit = {}) = add(Action(label, button, run), block)

    fun custom(label: String, height: Int, draw: (GuiGraphics, Int, Int, Int) -> Unit, block: Custom.() -> Unit = {}) =
        add(Custom(label, height, draw), block)

    fun lines(label: String, p: KMutableProperty1<C, MutableList<String>>, block: Lines.() -> Unit = {}) =
        add(Lines(label, { p.get(model()) }, defaults?.let { d -> { p.get(d()).toList() } }), block)

    /** A list of [E]s, each a card of the rows [build] makes, bound to that entry. */
    fun <E : Any> entries(
        label: String,
        p: KMutableProperty1<C, MutableList<E>>,
        new: () -> E,
        block: Entries<E>.() -> Unit = {},
        build: Rows<E>.() -> Unit,
    ) = add(Entries(label, { p.get(model()) }, defaults?.let { d -> { p.get(d()) } }, new, build), block)
}

/** Why [pattern] isn't a regex, in a line; null if it is. */
fun regexError(pattern: String): String? = try {
    Regex(pattern)
    null
} catch (e: IllegalArgumentException) {
    "Not a valid regex: " + (e.message?.lineSequence()?.firstOrNull() ?: "")
}
