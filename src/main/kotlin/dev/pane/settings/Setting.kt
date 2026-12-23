package dev.pane.settings

import net.minecraft.client.gui.GuiGraphics
import java.util.Collections
import java.util.IdentityHashMap
import kotlin.reflect.KMutableProperty1

/**
 * One row of a settings page: what it says, and the value it shows and changes. Rows are made with the DSL
 * ([settings]) and drawn by [SettingsScreen]; this is only what they are.
 */
sealed class Setting(val label: String) {
    /**
     * What it does, when it isn't plain from the label. Its first sentence is under the label ([brief]), so that one says
     * what matters most; all of it shows on hovering the row.
     */
    var description: String? = null

    /** More words search finds it by. */
    var keywords: List<String> = emptyList()

    /** Hidden while false: options of a feature that is off, say. */
    var shownIf: () -> Boolean = { true }

    /** A short word in a pill after the label, as "Sends" on what sends something; search finds it too. */
    var tag: String? = null

    /** The tag's color. */
    var tagColor: Int = dev.pane.Theme.YELLOW

    /** Whether it differs from its default; never for a row with none. */
    open val changed: Boolean get() = false

    /** Back to its default. */
    open fun reset() {}

    /** Told after every change made here, set by the [Settings] it is in. */
    internal var onChange: () -> Unit = {}

    fun matches(query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return label.contains(q, ignoreCase = true) ||
            description?.contains(q, ignoreCase = true) == true ||
            tag?.contains(q, ignoreCase = true) == true ||
            keywords.any { it.contains(q, ignoreCase = true) }
    }
}

/** A description's first sentence, without its full stop: what its row shows of it. */
internal fun brief(description: String): String = SENTENCE_END.split(description, 2).first().trimEnd('.')

/** A full stop with a new sentence after it, not one in "v1.2" or before a small letter. */
private val SENTENCE_END = Regex("\\.\\s+(?=\\p{Lu})")

/** A row with one value: read with [get], changed with [put], [default] what reset puts back. */
sealed class ValueSetting<T>(
    label: String,
    val get: () -> T,
    private val set: (T) -> Unit,
    private val default: (() -> T)?,
) : Setting(label) {
    override val changed: Boolean get() = default != null && get() != default.invoke()

    override fun reset() {
        default?.let { put(it()) }
    }

    /** What is kept of a value given: trimmed, say. */
    protected open fun clean(value: T): T = value

    fun put(value: T) {
        val v = clean(value)
        if (v == get()) return
        set(v)
        onChange()
    }
}

class Toggle(label: String, get: () -> Boolean, set: (Boolean) -> Unit, default: (() -> Boolean)?) :
    ValueSetting<Boolean>(label, get, set, default)

/** One of a few: side by side when they fit, else a menu. */
class Choice<T>(
    label: String,
    get: () -> T,
    set: (T) -> Unit,
    default: (() -> T)?,
    val options: () -> List<T>,
) : ValueSetting<T>(label, get, set, default) {
    /** How an option is shown. */
    var name: (T) -> String = { it.toString() }
}

/** A whole number in [range], by [step], dragged. */
class Slider(
    label: String,
    get: () -> Int,
    set: (Int) -> Unit,
    default: (() -> Int)?,
    val range: IntRange,
) : ValueSetting<Int>(label, get, set, default) {
    var step = 1

    /** How the value is shown beside it: "5 s", "Off". */
    var format: (Int) -> String = { it.toString() }

    /** The nearest step, from the range's start; its end too, though no step lands on it. */
    fun snap(value: Int): Int {
        val v = value.coerceIn(range)
        return (range.first + Math.round((v - range.first) / step.toDouble()).toInt() * step).coerceIn(range)
    }
}

/**
 * Text typed in a field. What [check] refuses (it says why) is shown, not kept: the value stays the last one it took.
 */
class Text(label: String, get: () -> String, set: (String) -> Unit, default: (() -> String)?) :
    ValueSetting<String>(label, get, set, default) {
    var hint = ""
    var maxLength = 256

    /** Why the text can't be taken; null if it can. */
    var check: (String) -> String? = { null }

    /** Wide: the field takes the row, the label above it. For regexes, commands, anything long. */
    var wide = false

    /** What is kept of what is typed: trimmed, a "/" taken off. The field shows what was typed. */
    var cleaner: (String) -> String = { it }

    override fun clean(value: String): String = cleaner(value)
}

/** A whole number typed, in [range]. */
class Number(label: String, get: () -> Int, set: (Int) -> Unit, default: (() -> Int)?, val range: IntRange) :
    ValueSetting<Int>(label, get, set, default) {
    fun parse(text: String): Int? = text.trim().toIntOrNull()?.takeIf { it in range }
}

/** A color by name, picked from [swatches] (name to ARGB); "" for none of them, shown as [none]. */
class Swatches(
    label: String,
    get: () -> String,
    set: (String) -> Unit,
    default: (() -> String)?,
    val swatches: List<Pair<String, Int>>,
) : ValueSetting<String>(label, get, set, default) {
    /** The name of "" ("Automatic"); null where "" isn't one. */
    var none: String? = null
}

/** A button on the right that does something: open a screen, test a sound. */
class Action(label: String, val button: String, val run: () -> Unit) : Setting(label) {
    /** Something that can't be undone (deleting): asks for a second click first. */
    var confirm = false
}

/** Drawn by the mod: a preview, a count. [draw] gets the row's x, y and width. */
class Custom(label: String, val height: Int, val draw: (GuiGraphics, Int, Int, Int) -> Unit) : Setting(label)

/**
 * A list the player adds to, takes from and orders: filters, channels. Each entry is a card of rows made by [build],
 * named by [title], open or closed. A list of strings is [Lines].
 */
class Entries<E : Any>(
    label: String,
    val list: () -> MutableList<E>,
    private val default: (() -> List<E>)?,
    val new: () -> E,
    val build: Rows<E>.() -> Unit,
) : Setting(label) {
    /** An entry's name on its card. */
    var title: (E) -> String = { it.toString() }

    /** A switch on its card, on or off without opening it: a filter's "enabled". */
    var enabled: KMutableProperty1<E, Boolean>? = null

    /** What tells two entries apart, for [changed]: their fields, as entries are mostly not data classes. */
    var key: (E) -> Any = { it }

    /** What a new one is called on the add button: "filter", "channel". */
    var noun = "entry"

    /** Whether an entry can be moved up and down. */
    var ordered = true

    /** Copies an entry, for reset: a default's entry must not be the list's. */
    var copy: (E) -> E = { it }

    /** Cards open, by entry (the very one: entries mostly have no equals). */
    internal val open: MutableSet<E> = Collections.newSetFromMap(IdentityHashMap())

    private var cache: List<Pair<E, List<Setting>>> = emptyList()

    /** Each entry with its rows, the rows made again only for entries new to the list. */
    fun rows(): List<Pair<E, List<Setting>>> {
        val now = list()
        if (cache.size != now.size || cache.indices.any { cache[it].first !== now[it] }) {
            val old = IdentityHashMap<E, List<Setting>>()
            for ((e, rows) in cache) old[e] = rows
            cache = now.map { e -> e to (old[e] ?: Rows({ e }, null).also(build).rows.onEach { it.onChange = onChange }) }
        }
        return cache
    }

    override val changed: Boolean get() = default != null && list().map(key) != default.invoke().map(key)

    override fun reset() {
        val d = default?.invoke() ?: return
        val l = list()
        l.clear()
        l.addAll(d.map(copy))
        onChange()
    }

    fun add(): E {
        val e = new()
        list().add(e)
        open += e
        onChange()
        return e
    }

    fun remove(e: E) {
        list().remove(e)
        open -= e
        onChange()
    }

    fun move(e: E, by: Int) {
        val l = list()
        val i = l.indexOf(e)
        val j = i + by
        if (i < 0 || j < 0 || j >= l.size) return
        l[i] = l[j]
        l[j] = e
        onChange()
    }
}

/** A list of lines, each a text field: replacements, glossary words. */
class Lines(label: String, val list: () -> MutableList<String>, private val default: (() -> List<String>)?) : Setting(label) {
    var hint = ""

    /** Why a line can't be taken; null if it can. */
    var check: (String) -> String? = { null }

    var noun = "line"

    override val changed: Boolean get() = default != null && list() != default.invoke()

    override fun reset() {
        val d = default?.invoke() ?: return
        val l = list()
        l.clear()
        l.addAll(d)
        onChange()
    }

    fun put(index: Int, line: String) {
        val l = list()
        if (index !in l.indices || l[index] == line) return
        l[index] = line
        onChange()
    }

    fun add() {
        list().add("")
        onChange()
    }

    fun remove(index: Int) {
        val l = list()
        if (index !in l.indices) return
        l.removeAt(index)
        onChange()
    }
}
