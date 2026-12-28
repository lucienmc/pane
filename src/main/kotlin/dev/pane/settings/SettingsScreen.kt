package dev.pane.settings

import dev.pane.Confirm
import dev.pane.FlatButton
import dev.pane.FlatField
import dev.pane.Hits
import dev.pane.Input
import dev.pane.PaneScreen
import dev.pane.PopupMenu
import dev.pane.Theme
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import com.mojang.blaze3d.platform.InputConstants
import java.util.IdentityHashMap

/**
 * Settings in Pane's look, for one mod or several (a hub): their pages in a sidebar, a search over every row, the
 * page's rows on the right. A changed row has the accent's stripe on its left and a reset by its control. Changes
 * apply at once; each mod saves on closing.
 */
class SettingsScreen(private val mods: List<Settings>, private val parent: Screen?, start: Settings? = null) :
    PaneScreen(Component.literal(mods.singleOrNull()?.title ?: "Settings")) {
    constructor(settings: Settings, parent: Screen?) : this(listOf(settings), parent)

    /** At first, [start]'s first page, else the first mod's. */
    private var page: Page? = (start ?: mods.firstOrNull())?.pages?.firstOrNull()
    private var query = ""
    private var scroll = 0
    private var contentHeight = 0
    private var sideScroll = 0
    private var sideHeight = 0

    /** The row under the mouse that has more to say than it shows, since when, and that. */
    private var tipRow: Setting? = null
    private var tipSince = 0L
    private var tip: Pair<Setting, String>? = null

    private val hits = Hits()
    private var dragging: Hits.Hit? = null
    private val confirm = Confirm()

    /** A text field per text row or line, made on first showing. */
    private val fields = HashMap<Any, FlatField>()
    private val shown = HashSet<Any>()
    private val errors = HashMap<Any, String>()

    /** Each section's and entry's card height last frame, to draw the card before its rows. */
    private val cardHeights = IdentityHashMap<Any, Int>()

    private lateinit var search: FlatField

    // the panel, the sidebar and the content's box
    private var px = 0
    private var py = 0
    private var pw = 0
    private var ph = 0
    private val cx get() = px + SIDE
    private val cw get() = pw - SIDE
    private val viewTop get() = py + 30
    private val viewBottom get() = py + ph - 6

    /** The sidebar's pages, between the search and Done. */
    private val sideTop get() = py + 44
    private val sideBottom get() = py + ph - 30

    override fun init() {
        pw = minOf(width - 20, MAX_W)
        ph = height - 20
        px = (width - pw) / 2
        py = 10
        search = FlatField(font, px + 8, py + 24, SIDE - 16, 16, "Search").also {
            it.value = query
            it.setResponder { q ->
                query = q
                scroll = 0
            }
            addRenderableWidget(it)
        }
        addRenderableWidget(FlatButton(px + 8, py + ph - 26, SIDE - 16, 18, Component.literal("Done")) { onClose() }.also { it.primary = true })
        for (f in fields.values) addWidget(f)
    }

    override fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
        renderBackground(g)
        confirm.expired()
        hits.clear()
        shown.clear()
        tip = null
        Theme.panel(g, px, py, pw, ph, mods.singleOrNull()?.color)
        drawSidebar(g, mx, my)
        drawContent(g, mx, my, delta)
        for ((key, f) in fields) if (key !in shown) f.shown = false
        super.render(g, mx, my, delta)
        drawTip(g, mx, my)
        PopupMenu.render(g, font, mx, my)
    }

    // ---- the sidebar: mods' titles, their pages

    private fun drawSidebar(g: GuiGraphics, mx: Int, my: Int) {
        g.fill(px + SIDE - 1, py, px + SIDE, py + ph, Theme.CARD)
        var y = py + 8
        if (mods.size == 1) g.drawString(font, mods[0].title, px + 10, y, Theme.TEXT, false)
        g.enableScissor(px, sideTop, px + SIDE, sideBottom)
        val first = hits.size
        y = sideTop + 2 - sideScroll
        for (mod in mods) {
            if (mods.size > 1) {
                g.fill(px + 8, y, px + 10, y + 9, mod.color)
                Theme.heading(g, font, mod.title, px + 14, y + 1)
                y += 14
            }
            for (p in mod.pages) {
                val picked = query.isBlank() && p === page
                val over = mx in px + 4 until px + SIDE - 4 && my in y until y + PAGE_H && my in sideTop until sideBottom
                if (picked) g.fill(px + 4, y, px + SIDE - 4, y + PAGE_H, Theme.RAISED)
                if (over && !picked) g.fill(px + 4, y, px + SIDE - 4, y + PAGE_H, Theme.HOVER)
                var tx = px + 10
                p.icon?.let {
                    it.draw(g, tx, y + 4, 1, if (picked || over) it.color else Theme.FAINT)
                    tx += 13
                }
                g.drawString(font, Theme.fit(font, p.name, px + SIDE - 14 - tx), tx, y + 5, if (picked) Theme.TEXT else Theme.MUTED, false)
                if (p.changed) g.fill(px + SIDE - 9, y + 8, px + SIDE - 7, y + 10, Theme.ACCENT)
                hits.add(px + 4, y, SIDE - 8, PAGE_H) {
                    page = p
                    scroll = 0
                    search.value = ""
                }
                y += PAGE_H + 1
            }
            y += 6
        }
        hits.retainSince(first) { it.y + it.h > sideTop && it.y < sideBottom }
        g.disableScissor()
        sideHeight = y - 6 + sideScroll - sideTop
        val view = sideBottom - sideTop
        sideScroll = sideScroll.coerceIn(0, maxOf(0, sideHeight - view))
        scrollBar(g, px + SIDE - 3, sideTop, view, sideHeight, sideScroll)
    }

    /** A thin bar at [x] for a [view] tall look on [content], where there is more than fits. */
    private fun scrollBar(g: GuiGraphics, x: Int, top: Int, view: Int, content: Int, at: Int) {
        if (content <= view) return
        val h = maxOf(12, view * view / content)
        val y = top + (view - h) * at / (content - view)
        g.fill(x, y, x + 2, y + h, Theme.RAISED_HOVER)
    }

    /** All of a cut description, by the mouse once it rests on the row. */
    private fun drawTip(g: GuiGraphics, mx: Int, my: Int) {
        val now = System.currentTimeMillis()
        val (row, text) = tip ?: run {
            tipRow = null
            return
        }
        if (row !== tipRow) {
            tipRow = row
            tipSince = now
        }
        if (now - tipSince < TIP_MS || PopupMenu.isOpen() || dragging != null) return
        val lines = wrap(text, TIP_W)
        val w = lines.maxOf { font.width(it) } + 12
        val h = lines.size * 10 + 10
        val x = (mx + 10).coerceAtMost(width - w - 4)
        // under the mouse, over it where there is no room
        val y = if (my + 14 + h < height - 4) my + 14 else maxOf(4, my - 8 - h)
        g.pose().pushPose()
        g.pose().translate(0f, 0f, 400f)
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, Theme.RAISED_HOVER)
        g.fill(x, y, x + w, y + h, Theme.CARD)
        for ((i, line) in lines.withIndex()) g.drawString(font, line, x + 6, y + 6 + i * 10, Theme.TEXT, false)
        g.pose().popPose()
    }

    /**
     * What a row shows of its description: the first sentence, two lines at most, "…" where there is more, which
     * hovering the row then shows. All of it for what can't be undone.
     */
    private fun description(row: Setting, width: Int): List<String> {
        val all = row.description ?: return emptyList()
        if (row is Action && row.confirm) return wrap(all, width)
        val brief = brief(all)
        val lines = wrap(brief, width - font.width(" …"))
        if (!cut(all, brief, lines.size)) return lines
        return lines.take(DESC_LINES).let { it.dropLast(1) + (it.last().trimEnd() + " …") }
    }

    private fun cut(all: String, brief: String, lines: Int) = brief.length < all.trimEnd('.').length || lines > DESC_LINES

    /** The mouse is on [row], its description [width] wide: what it leaves out is told by the mouse. */
    private fun hover(row: Setting, width: Int) {
        val all = row.description ?: return
        if (row is Action && row.confirm) return
        val brief = brief(all)
        if (cut(all, brief, wrap(brief, width - font.width(" …")).size)) tip = row to all
    }

    /** A section's [rows] on a card under its [title], a line between them; their height. */
    private fun drawSection(g: GuiGraphics, s: Section, title: String?, rows: List<Setting>, x: Int, y0: Int, w: Int, mx: Int, my: Int, delta: Float): Int {
        var y = y0
        if (title != null) {
            g.drawString(font, Theme.fit(font, title, w), x - 6, y + 3, Theme.MUTED, false)
            y += 15
        }
        // entries are cards of their own
        val card = rows.none { it is Entries<*> }
        if (card) cardHeights[s]?.let { Theme.box(g, x - 8, y, w + 14, it) }
        val top = y
        y += 2
        for ((i, r) in rows.withIndex()) {
            if (card && i > 0) {
                g.fill(x, y, x + w, y + 1, Theme.alpha(Theme.TEXT, 0x0C))
                y++
            }
            y += drawRow(g, r, x, y, w, mx, my, delta)
        }
        y += 2
        cardHeights[s] = y - top
        return y + 10 - y0
    }

    // ---- the content: a page, or what search found

    private fun drawContent(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
        val x = cx + 14
        val w = cw - 28
        // the header: the page's name and its reset
        val p = page
        if (query.isNotBlank()) {
            g.drawString(font, "Search: " + Theme.fit(font, query, w - 60), x, py + 12, Theme.TEXT, false)
        } else if (p != null) {
            g.drawString(font, p.name, x, py + 12, Theme.TEXT, false)
            if (p.changed) {
                val asking = confirm.asking(p)
                val label = if (asking) "Click again to reset" else "Reset page"
                val lw = font.width(label)
                val over = mx in x + w - lw until x + w && my in py + 10 until py + 22
                g.drawString(font, label, x + w - lw, py + 12, if (asking) Theme.RED else if (over) Theme.TEXT else Theme.FAINT, false)
                hits.add(x + w - lw, py + 10, lw, 12) { if (confirm.ask(p)) resetPage(p) }
            }
        }

        g.enableScissor(cx, viewTop, cx + cw, viewBottom)
        var y = viewTop + 4 - scroll
        val first = hits.size
        if (query.isNotBlank()) {
            var found = false
            for (mod in mods) for (pg in mod.pages) for (s in pg.sections) {
                val rows = s.rows.filter { it.shownIf() && (it.matches(query) || s.title?.contains(query.trim(), true) == true) }
                if (rows.isEmpty()) continue
                found = true
                val title = listOfNotNull(if (mods.size > 1) mod.title else null, pg.name, s.title).joinToString(" › ")
                y += drawSection(g, s, title, rows, x, y, w, mx, my, delta)
            }
            if (!found) g.drawString(font, "Nothing found", x, y + 4, Theme.FAINT, false)
        } else if (p != null) {
            for (s in p.sections) {
                val rows = s.rows.filter { it.shownIf() }
                if (rows.isEmpty()) continue
                y += drawSection(g, s, s.title, rows, x, y, w, mx, my, delta)
            }
        }
        contentHeight = y + scroll - viewTop
        // what is out of the view can't be clicked
        hits.retainSince(first) { it.y + it.h > viewTop && it.y < viewBottom }
        g.disableScissor()

        val view = viewBottom - viewTop
        scroll = scroll.coerceIn(0, maxOf(0, contentHeight - view))
        scrollBar(g, cx + cw - 4, viewTop, view, contentHeight, scroll)
    }

    private fun resetPage(p: Page) {
        p.reset()
        syncFields()
    }

    /** One row at [x], [y], [w] wide; its height. */
    private fun drawRow(g: GuiGraphics, row: Setting, x: Int, y: Int, w: Int, mx: Int, my: Int, delta: Float): Int = when (row) {
        is Entries<*> -> drawEntries(g, row, x, y, w, mx, my, delta)
        is Lines -> drawLines(g, row, x, y, w, mx, my, delta)
        is Custom -> {
            val top = if (row.label.isBlank()) 0 else 14
            if (top > 0) g.drawString(font, row.label, x, y + 4, Theme.TEXT, false)
            row.draw(g, x, y + top, w)
            top + row.height + 4
        }
        else -> drawValueRow(g, row, x, y, w, mx, my, delta)
    }

    /** A setting's tag: its word small, in its color, on a faint pill of it. */
    private fun tag(g: GuiGraphics, text: String, color: Int, x: Int, y: Int) {
        val w = (font.width(text) * TAG_SCALE).toInt() + 5
        g.fill(x, y, x + w, y + 9, Theme.alpha(color, 0x30))
        Theme.big(g, font, text, x + 2.5f, y + 1.75f, color, TAG_SCALE, false)
    }

    /** A label, its description, its control on the right (a wide text's under them). */
    private fun drawValueRow(g: GuiGraphics, row: Setting, x: Int, y: Int, w: Int, mx: Int, my: Int, delta: Float): Int {
        val wide = row is Text && row.wide
        val control = if (wide) 0 else controlWidth(row, w)
        val labelW = w - control - 22
        val desc = description(row, if (wide) w else labelW)
        var h = 22 + desc.size * 10
        val fieldY = y + h
        if (wide) h += 20 + if (errors[row] != null) 10 else 0
        if (!wide && errors[row] != null) h += 10

        val over = mx in x - 6 until x + w + 4 && my in y until y + h && my in viewTop until viewBottom
        if (over) {
            g.fill(x - 6, y, x + w + 4, y + h, Theme.HOVER)
            hover(row, if (wide) w else labelW)
        }
        // a switch's whole row flips it; first, so the reset by it wins
        if (row is Toggle) hits.add(x - 6, y, w + 10, h) { row.put(!row.get()) }
        if (row.changed) g.fill(x - 6, y + 2, x - 4, y + h - 2, Theme.ACCENT)
        val tagW = row.tag?.let { (font.width(it) * TAG_SCALE).toInt() + 6 } ?: 0
        val label = Theme.fit(font, row.label, (if (wide) w else labelW) - tagW)
        g.drawString(font, label, x, y + 7, Theme.TEXT, false)
        row.tag?.let { tag(g, it, row.tagColor, x + font.width(label) + 5, y + 6) }
        for ((i, line) in desc.withIndex()) g.drawString(font, line, x, y + 19 + i * 10, Theme.MUTED, false)

        // the reset, by the control
        if (row.changed) {
            val rx = if (wide) x + w - 10 else x + w - control - 14
            val overReset = mx in rx - 2 until rx + 10 && my in y + 4 until y + 18
            g.drawString(font, RESET, rx, y + 7, if (overReset) Theme.TEXT else Theme.FAINT, false)
            hits.add(rx - 2, y + 4, 12, 14) {
                row.reset()
                syncFields()
            }
        }

        val cy = y + 11
        val right = x + w
        when (row) {
            is Toggle -> drawSwitch(g, right - SWITCH_W, cy - 6, row.get())
            is Choice<*> -> drawChoice(g, row, right - control, cy, control, mx, my)
            is Slider -> drawSlider(g, row, right - control, cy, control)
            is Text -> {
                if (wide) {
                    field(g, row, x, fieldY, w, mx, my, delta, row.hint, row.maxLength, { row.get() }) { text ->
                        row.check(text).also { if (it == null) row.put(text) }
                    }
                    errors[row]?.let { g.drawString(font, Theme.fit(font, it, w), x, fieldY + 19, Theme.RED, false) }
                } else {
                    field(g, row, right - control, cy - 8, control, mx, my, delta, row.hint, row.maxLength, { row.get() }) { text ->
                        row.check(text).also { if (it == null) row.put(text) }
                    }
                    errors[row]?.let { g.drawString(font, Theme.fit(font, it, w), x, y + 21 + desc.size * 10, Theme.RED, false) }
                }
            }
            is Number -> {
                field(g, row, right - control, cy - 8, control, mx, my, delta, "", 11, { row.get().toString() }) { text ->
                    val n = row.parse(text)
                    if (n == null) {
                        "A whole number from ${row.range.first} to ${row.range.last}"
                    } else {
                        row.put(n)
                        null
                    }
                }
                errors[row]?.let { g.drawString(font, Theme.fit(font, it, w), x, y + 21 + desc.size * 10, Theme.RED, false) }
            }
            is Swatches -> drawSwatches(g, row, right - control, cy, mx, my)
            is Action -> {
                val bx = right - control
                val overB = mx in bx until right && my in cy - 8 until cy + 8
                val asking = row.confirm && confirm.asking(row)
                if (asking) {
                    g.fill(bx, cy - 8, right, cy + 8, Theme.RED)
                    g.drawString(font, "Sure?", bx + (control - font.width("Sure?")) / 2, cy - 4, Theme.TEXT, false)
                } else {
                    Theme.button(g, font, row.button, bx, cy - 8, control, 16, overB)
                }
                hits.add(bx, cy - 8, control, 16) { if (!row.confirm || confirm.ask(row)) row.run() }
            }
            else -> {}
        }
        return h
    }

    private fun controlWidth(row: Setting, w: Int): Int = when (row) {
        is Toggle -> SWITCH_W
        is Choice<*> -> choiceWidth(row).let { if (it.second) it.first else minOf(it.first, w / 2) }
        is Slider -> SLIDER_W + 6 + font.width(row.format(row.range.last)).coerceAtLeast(font.width(row.format(row.range.first)))
        is Text -> minOf(180, w / 2)
        is Number -> 60
        is Swatches -> (row.swatches.size + if (row.none != null) 1 else 0) * (SWATCH + 2)
        is Action -> font.width(row.button) + 16
        else -> 0
    }

    // ---- controls

    private fun drawSwitch(g: GuiGraphics, x: Int, y: Int, on: Boolean) {
        g.fill(x, y, x + SWITCH_W, y + 12, if (on) Theme.ACCENT else Theme.RAISED)
        val kx = if (on) x + SWITCH_W - 10 else x + 2
        g.fill(kx, y + 2, kx + 8, y + 10, if (on) Theme.TEXT else Theme.FAINT)
    }

    /** The width of a choice's control, and whether its options sit side by side (else a menu). */
    private fun <T> choiceWidth(row: Choice<T>): Pair<Int, Boolean> {
        val names = row.options().map(row.name)
        val side = names.sumOf { font.width(it) + 10 } + names.size - 1
        if (names.size <= 4 && side <= 220) return side to true
        return (names.maxOfOrNull { font.width(it) } ?: 0) + 22 to false
    }

    @Suppress("UNCHECKED_CAST")
    private fun drawChoice(g: GuiGraphics, row: Choice<*>, x: Int, cy: Int, w: Int, mx: Int, my: Int) {
        val choice = row as Choice<Any?>
        val options = choice.options()
        val (_, side) = choiceWidth(choice)
        val y = cy - 7
        if (side) {
            var ox = x
            for (o in options) {
                val name = choice.name(o)
                val ow = font.width(name) + 10
                val picked = o == choice.get()
                val over = mx in ox until ox + ow && my in y until y + 14
                g.fill(ox, y, ox + ow, y + 14, if (picked) Theme.ACCENT else if (over) Theme.RAISED_HOVER else Theme.RAISED)
                g.drawString(font, name, ox + 5, y + 3, if (picked) Theme.TEXT else Theme.MUTED, false)
                hits.add(ox, y, ow, 14) { choice.put(o) }
                ox += ow + 1
            }
        } else {
            val over = mx in x until x + w && my in y until y + 14
            g.fill(x, y, x + w, y + 14, if (over) Theme.RAISED_HOVER else Theme.RAISED)
            g.drawString(font, Theme.fit(font, choice.name(choice.get()), w - 18), x + 5, y + 3, Theme.TEXT, false)
            g.drawString(font, "▾", x + w - 10, y + 3, Theme.FAINT, false)
            hits.add(x, y, w, 14) {
                val items = options.map { o -> PopupMenu.Item(choice.name(o), checked = if (o == choice.get()) true else null) { choice.put(o) } }
                PopupMenu.open(null, items, x, y + 15)
            }
        }
    }

    private fun drawSlider(g: GuiGraphics, row: Slider, x: Int, cy: Int, w: Int) {
        val value = row.get()
        val text = row.format(value)
        g.drawString(font, text, x + w - font.width(text), cy - 4, Theme.TEXT, false)
        val tx = x
        val span = (row.range.last - row.range.first).coerceAtLeast(1)
        val fill = SLIDER_W * (value - row.range.first) / span
        g.fill(tx, cy - 1, tx + SLIDER_W, cy + 2, Theme.TRACK)
        g.fill(tx, cy - 1, tx + fill, cy + 2, Theme.ACCENT)
        g.fill(tx + fill - 2, cy - 5, tx + fill + 2, cy + 6, Theme.TEXT)
        val set: (Double) -> Unit = { mx -> row.put(row.snap(row.range.first + Math.round((mx - tx) / SLIDER_W * span).toInt())) }
        hits.add(tx - 3, cy - 7, SLIDER_W + 6, 14, set) {}
    }

    private fun drawSwatches(g: GuiGraphics, row: Swatches, x: Int, cy: Int, mx: Int, my: Int) {
        val y = cy - SWATCH / 2
        var sx = x
        val all = listOfNotNull(row.none?.let { "" to 0 }) + row.swatches
        var overName: String? = null
        for ((name, color) in all) {
            val picked = row.get() == name
            val over = mx in sx until sx + SWATCH && my in y until y + SWATCH
            if (picked) g.fill(sx - 1, y - 1, sx + SWATCH + 1, y + SWATCH + 1, Theme.TEXT)
            if (name.isEmpty()) {
                g.fill(sx, y, sx + SWATCH, y + SWATCH, Theme.RAISED)
                g.drawString(font, "A", sx + (SWATCH - font.width("A") + 1) / 2, y + 2, Theme.MUTED, false)
            } else {
                g.fill(sx, y, sx + SWATCH, y + SWATCH, color)
            }
            if (over) overName = if (name.isEmpty()) row.none else name
            hits.add(sx, y, SWATCH, SWATCH) { row.put(name) }
            sx += SWATCH + 2
        }
        // the one under the mouse, else the one picked
        val shownName = overName ?: if (row.get().isEmpty()) row.none else row.get()
        shownName?.let { g.drawString(font, it, x - 6 - font.width(it), cy - 4, Theme.MUTED, false) }
    }

    /**
     * The text field for [key], at its place this frame: made on first showing with [value]; [take] gets what is
     * typed, says why it can't be taken (shown under) or null.
     */
    private fun field(
        g: GuiGraphics,
        key: Any,
        x: Int,
        y: Int,
        w: Int,
        mx: Int,
        my: Int,
        delta: Float,
        hint: String,
        max: Int,
        value: () -> String,
        take: (String) -> String?,
    ) {
        val f = fields.getOrPut(key) {
            FlatField(font, x, y, w, 16, hint).also {
                it.setMaxLength(max)
                it.value = value()
                it.setResponder { text ->
                    val error = take(text)
                    if (error == null) errors.remove(key) else errors[key] = error
                }
                addWidget(it)
            }
        }
        f.place(x, y, w, 16)
        // only one wholly in view takes clicks
        f.shown = y >= viewTop && y + 16 <= viewBottom
        shown += key
        if (f.shown) f.render(g, mx, my, delta)
    }

    /** The fields again from their values: after a reset. */
    private fun syncFields() {
        for ((key, f) in fields) {
            val v = when (key) {
                is Text -> key.get()
                is Number -> key.get().toString()
                is LineKey -> key.lines.list().getOrNull(key.index)
                else -> null
            } ?: continue
            if (f.value != v) f.value = v
            errors.remove(key)
        }
    }

    // ---- lists

    private data class LineKey(val lines: Lines, val index: Int)

    private fun drawLines(g: GuiGraphics, row: Lines, x: Int, y: Int, w: Int, mx: Int, my: Int, delta: Float): Int {
        var h = drawListHeader(g, row, x, y, w, mx, my)
        val list = row.list()
        for (i in list.indices) {
            val key = LineKey(row, i)
            val fy = y + h
            field(g, key, x, fy, w - 18, mx, my, delta, row.hint, 1024, { row.list().getOrNull(i) ?: "" }) { text ->
                row.check(text).also { if (it == null) row.put(i, text) }
            }
            drawRemove(g, key, x + w - 12, fy + 4, mx, my) {
                row.remove(i)
                // the fields after it hold the next lines now
                fields.keys.filterIsInstance<LineKey>().filter { it.lines === row }.forEach { k -> fields.remove(k)?.let { removeWidget(it) } }
                errors.keys.removeIf { it is LineKey && it.lines === row }
            }
            h += 18
            errors[key]?.let {
                g.drawString(font, Theme.fit(font, it, w), x, y + h, Theme.RED, false)
                h += 10
            }
        }
        h += drawAdd(g, row.noun, x, y + h, mx, my) { row.add() }
        return h + 4
    }

    private fun <E : Any> drawEntries(g: GuiGraphics, row: Entries<E>, x: Int, y: Int, w: Int, mx: Int, my: Int, delta: Float): Int {
        var h = drawListHeader(g, row, x, y, w, mx, my)
        val entries = row.rows()
        for ((i, pair) in entries.withIndex()) {
            val (e, rows) = pair
            val top = y + h
            val open = e in row.open
            // the card behind its rows, as tall as they were last frame
            Theme.box(g, x - 2, top, w + 2, cardHeights[e] ?: CARD_HEAD)
            var bodyH = 0
            if (open) {
                bodyH = 4
                for (r in rows.filter { it.shownIf() }) bodyH += drawRow(g, r, x + 10, top + CARD_HEAD + bodyH, w - 18, mx, my, delta)
            }
            val cardH = CARD_HEAD + bodyH
            cardHeights[e] = cardH

            val overHead = mx in x - 2 until x + w && my in top until top + CARD_HEAD
            if (overHead) g.fill(x - 2, top, x + w, top + CARD_HEAD, Theme.HOVER)
            g.drawString(font, if (open) "▾" else "▸", x + 3, top + 6, Theme.FAINT, false)
            var right = x + w - 4
            row.enabled?.let { p ->
                right -= SWITCH_W
                drawSwitch(g, right, top + 4, p.get(e))
                hits.add(right - 2, top, SWITCH_W + 4, CARD_HEAD) {
                    p.set(e, !p.get(e))
                    row.onChange()
                }
                right -= 8
            }
            if (overHead || confirm.asking(e)) {
                right -= 10
                drawRemove(g, e, right, top + 6, mx, my) { row.remove(e) }
                if (row.ordered) {
                    for ((glyph, by) in listOf("↓" to 1, "↑" to -1)) {
                        right -= 12
                        val can = i + by in entries.indices
                        val overG = mx in right - 2 until right + 9 && my in top until top + CARD_HEAD
                        g.drawString(font, glyph, right, top + 6, if (!can) Theme.alpha(Theme.FAINT, 0x50) else if (overG) Theme.TEXT else Theme.FAINT, false)
                        if (can) hits.add(right - 2, top + 2, 11, CARD_HEAD - 4) { row.move(e, by) }
                    }
                }
                right -= 4
            }
            val title = row.title(e).ifBlank { "(no name)" }
            g.drawString(font, Theme.fit(font, title, right - x - 16), x + 13, top + 6, Theme.TEXT, false)
            hits.add(x - 2, top, right - x, CARD_HEAD) { if (!row.open.remove(e)) row.open += e }
            h += cardH + 3
        }
        h += drawAdd(g, row.noun, x, y + h, mx, my) { row.add() }
        return h + 4
    }

    /** A list's label, description and reset; their height. */
    private fun drawListHeader(g: GuiGraphics, row: Setting, x: Int, y: Int, w: Int, mx: Int, my: Int): Int {
        g.drawString(font, Theme.fit(font, row.label, w - 20), x, y + 7, Theme.TEXT, false)
        val desc = description(row, w)
        for ((i, line) in desc.withIndex()) g.drawString(font, line, x, y + 19 + i * 10, Theme.MUTED, false)
        val h = 22 + desc.size * 10
        if (mx in x - 6 until x + w + 4 && my in y until y + h && my in viewTop until viewBottom) hover(row, w)
        if (row.changed) {
            g.fill(x - 6, y + 2, x - 4, y + h - 2, Theme.ACCENT)
            val rx = x + w - 10
            val over = mx in rx - 2 until rx + 10 && my in y + 4 until y + 18
            g.drawString(font, RESET, rx, y + 7, if (over) Theme.TEXT else Theme.FAINT, false)
            hits.add(rx - 2, y + 4, 12, 14) {
                row.reset()
                fields.keys.filterIsInstance<LineKey>().filter { it.lines === row }.forEach { k -> fields.remove(k)?.let { removeWidget(it) } }
                syncFields()
            }
        }
        return h
    }

    /** A ✕ that removes, on the second click. */
    private fun drawRemove(g: GuiGraphics, what: Any, x: Int, y: Int, mx: Int, my: Int, remove: () -> Unit) {
        val asking = confirm.asking(what)
        val over = mx in x - 2 until x + 9 && my in y - 3 until y + 11
        g.drawString(font, "✕", x, y, if (asking) Theme.RED else if (over) Theme.TEXT else Theme.FAINT, false)
        if (asking) g.drawString(font, "Again to remove", x - 6 - font.width("Again to remove"), y, Theme.RED, false)
        hits.add(x - 2, y - 3, 11, 14) { if (confirm.ask(what)) remove() }
    }

    private fun drawAdd(g: GuiGraphics, noun: String, x: Int, y: Int, mx: Int, my: Int, add: () -> Unit): Int {
        val label = "+ Add a $noun"
        val lw = font.width(label)
        val over = mx in x until x + lw && my in y until y + 14
        g.drawString(font, label, x, y + 3, if (over) Theme.ACCENT_HOVER else Theme.ACCENT, false)
        hits.add(x, y, lw, 14, click = add)
        return 16
    }

    private fun wrap(text: String, width: Int): List<String> =
        //? if >=26 {
        /*font.splitter.splitLines(text, maxOf(20, width), Style.EMPTY).map { it.getString(Int.MAX_VALUE) }
        *///?} else {
        font.splitter.splitLines(text, maxOf(20, width), Style.EMPTY).map { it.string }
        //?}

    // ---- input

    override fun mouseClicked(mx: Double, my: Double, button: Int): Boolean {
        if (PopupMenu.click(mx, my)) return true
        if (super.mouseClicked(mx, my, button)) return true
        focused = null
        if (button != InputConstants.MOUSE_BUTTON_LEFT) return false
        val hit = hits.at(mx, my) ?: return false
        if (hit.drag != null) {
            dragging = hit
            hit.drag.invoke(mx)
        }
        hit.click()
        return true
    }

    override fun mouseDragged(mx: Double, my: Double, button: Int, dx: Double, dy: Double): Boolean {
        dragging?.drag?.let {
            it(mx)
            return true
        }
        return super.mouseDragged(mx, my, button, dx, dy)
    }

    override fun mouseReleased(mx: Double, my: Double, button: Int): Boolean {
        dragging = null
        return super.mouseReleased(mx, my, button)
    }

    override fun mouseScrolled(mx: Double, my: Double, delta: Double): Boolean {
        if (mx >= cx) {
            scroll = (scroll - (delta * 20).toInt()).coerceIn(0, maxOf(0, contentHeight - (viewBottom - viewTop)))
            return true
        }
        if (mx >= px && my.toInt() in sideTop until sideBottom) {
            sideScroll = (sideScroll - (delta * 20).toInt()).coerceIn(0, maxOf(0, sideHeight - (sideBottom - sideTop)))
            return true
        }
        return super.mouseScrolled(mx, my, delta)
    }

    override fun keyPressed(key: Int, scan: Int, mods: Int): Boolean {
        if (key == InputConstants.KEY_F && Input.ctrl()) {
            focused = search
            return true
        }
        return super.keyPressed(key, scan, mods)
    }

    /** Typing with no field picked searches. */
    override fun charTyped(c: Char, mods: Int): Boolean {
        if (focused == null && !c.isWhitespace()) {
            focused = search
            return search.charTyped(c, mods)
        }
        return super.charTyped(c, mods)
    }

    override fun onClose() {
        PopupMenu.close()
        for (m in mods) m.onSave()
        Input.open(parent)
    }

    override fun isPauseScreen(): Boolean = false

    private companion object {
        const val MAX_W = 620
        const val SIDE = 132
        const val PAGE_H = 17
        const val SWITCH_W = 22
        const val SLIDER_W = 100
        const val SWATCH = 12
        const val CARD_HEAD = 18
        const val RESET = "↺"
        const val TAG_SCALE = 0.75f

        /** A row's description at most, the tooltip with all of it, and how long the mouse rests before it. */
        const val DESC_LINES = 2
        const val TIP_W = 240
        const val TIP_MS = 350L
    }
}
