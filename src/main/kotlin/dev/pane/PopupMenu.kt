package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

/**
 * The chat's right-click menu, as Discord's: an icon by each item, a tick on the right of those that toggle,
 * a line between groups, the risky ones in red, and items that open a menu of their own to the side. One open at
 * a time; while it is, every click is its own, so an item is clicked wherever it is, even over another panel.
 */
object PopupMenu {
    /**
     * With no [action], a line between groups. [checked]: a toggle, ticked or not. [children]: a menu of its own,
     * opened to its side while the mouse is on it.
     */
    class Item(
        val label: String,
        val icon: String? = null,
        val checked: Boolean? = null,
        val danger: Boolean = false,
        val children: List<Item>? = null,
        val action: (() -> Unit)?,
    ) {
        val height get() = if (action == null) SEPARATOR else ITEM
    }

    fun separator() = Item("", action = null)

    /** An item that opens [items] to its side; null if [items] has nothing to click. */
    fun sub(label: String, icon: String?, items: List<Item>, danger: Boolean = false): Item? {
        val tidy = tidy(items)
        return if (tidy.isEmpty()) null else Item(label, icon, danger = danger, children = tidy, action = {})
    }

    /** No line first or last, nor two in a row. */
    private fun tidy(items: List<Item>) = items.filterIndexed { i, it -> it.action != null || (i > 0 && items[i - 1].action != null) }
        .dropWhile { it.action == null }.dropLastWhile { it.action == null }

    private class Open(val title: String?, val items: List<Item>, val x: Int, val y: Int, val after: () -> Unit)

    /** Whether menus look as the game's tooltips now, not as Pane's panels: a mod drawing in the game's own look says so. */
    var gameLook: () -> Boolean = { false }

    private var open: Open? = null

    /** The open item's own menu, and the item it is of. */
    private var sub: Open? = null
    private var subOf: Item? = null

    private const val ITEM = 12
    private const val SEPARATOR = 5

    /** A title's row, at the top inside the box. */
    private const val TITLE = 13
    private const val ICON_W = 12
    private const val TICK_W = 12

    /** [after] runs once an item did its thing, so what it changed shows at once. */
    fun open(title: String?, items: List<Item>, x: Int, y: Int, after: () -> Unit = {}) {
        val tidy = tidy(items)
        open = if (tidy.isEmpty()) null else Open(title, tidy, x, y, after)
        sub = null
        subOf = null
    }

    @JvmStatic
    fun isOpen(): Boolean = open != null

    @JvmStatic
    fun close() {
        open = null
        sub = null
        subOf = null
    }

    private fun box(font: Font, m: Open): IntArray {
        val ticks = m.items.any { it.checked != null || it.children != null }
        val titleW = m.title?.let { (font.width(it) * 0.75f).toInt() + 12 } ?: 0
        val w = maxOf(titleW, 6 + ICON_W + m.items.maxOf { font.width(it.label) } + (if (ticks) TICK_W else 0) + 8).coerceAtMost(220)
        val h = m.items.sumOf { it.height } + 4 + (if (m.title != null) TITLE else 0)
        val win = Minecraft.getInstance().window
        val x = minOf(m.x, win.guiScaledWidth - w - 2).coerceAtLeast(2)
        val y = minOf(m.y, win.guiScaledHeight - h - 2).coerceAtLeast(2)
        return intArrayOf(x, y, w, h)
    }

    /** Each item's top, in [m]'s box at [y]. */
    private fun tops(m: Open, y: Int): List<Int> {
        var iy = y + 2 + (if (m.title != null) TITLE else 0)
        return m.items.map { item -> iy.also { iy += item.height } }
    }

    private fun inside(b: IntArray, mx: Int, my: Int) = mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]

    /** Opens the side menu of the item the mouse is on, keeps it while the mouse is in it, else closes it. */
    private fun follow(font: Font, m: Open, mx: Int, my: Int) {
        val s = sub
        if (s != null && inside(box(font, s), mx, my)) return
        val (x, y, w, _) = box(font, m)
        if (mx < x || mx >= x + w) return
        val tops = tops(m, y)
        val i = m.items.indices.firstOrNull { my >= tops[it] && my < tops[it] + m.items[it].height } ?: return
        val item = m.items[i]
        if (item === subOf) return
        val children = item.children
        if (children == null) {
            sub = null
            subOf = null
            return
        }
        // to the right, or the left where the screen ends
        val sw = box(font, Open(null, children, 0, 0) {})[2]
        val right = x + w + 1
        val sx = if (right + sw <= Minecraft.getInstance().window.guiScaledWidth - 2) right else x - sw - 1
        sub = Open(null, children, sx, tops[i] - 2, m.after)
        subOf = item
    }

    @JvmStatic
    fun render(g: GuiGraphics, font: Font, mx: Int, my: Int) {
        val m = open ?: return
        follow(font, m, mx, my)
        g.pose().pushPose()
        g.pose().translate(0f, 0f, 400f)
        draw(g, font, m, mx, my)
        sub?.let { draw(g, font, it, mx, my) }
        g.pose().popPose()
    }

    private fun draw(g: GuiGraphics, font: Font, m: Open, mx: Int, my: Int) {
        val (x, y, w, h) = box(font, m)
        val game = gameLook()
        if (game) {
            Theme.tooltip(g, x, y, w, h)
        } else {
            g.fill(x - 1, y - 1, x + w + 1, y + h + 1, Theme.TRACK)
            g.fill(x, y, x + w, y + h, Theme.CARD)
        }
        // what it is about, small, at its top, a line under it as between groups
        m.title?.let {
            val t = Theme.fit(font, it, ((w - 12) / 0.75f).toInt())
            Theme.big(g, font, t, x + 6f, y + 4.5f, Theme.FAINT, 0.75f, false)
            g.fill(x + 6, y + TITLE, x + w - 6, y + TITLE + 1, Theme.TRACK)
        }
        for ((item, iy) in m.items.zip(tops(m, y))) {
            if (item.action == null) {
                g.fill(x + 6, iy + 2, x + w - 6, iy + 3, Theme.TRACK)
                continue
            }
            // an item whose menu is open stays lit
            val over = (mx >= x && mx < x + w && my >= iy && my < iy + ITEM) || (item === subOf && sub != null)
            if (over) g.fill(x + 2, iy, x + w - 2, iy + ITEM, if (item.danger) Theme.DANGER else if (game) Theme.HOVER else Theme.ACCENT)
            val color = when {
                over -> if (game && !item.danger) Theme.LIT else Theme.TEXT
                item.danger -> Theme.RED
                else -> Theme.TEXT
            }
            item.icon?.let { icon ->
                val iconColor = if (over || item.danger) color else Theme.MUTED
                g.drawString(font, icon, x + 5 + (ICON_W - 2 - font.width(icon)) / 2, iy + 2, iconColor, false)
            }
            val room = w - 6 - ICON_W - (if (item.checked != null || item.children != null) TICK_W else 0) - 6
            g.drawString(font, Theme.fit(font, item.label, room), x + 6 + ICON_W, iy + 2, color, false)
            val end = when {
                item.children != null -> "›" to (if (over) Theme.TEXT else Theme.FAINT)
                item.checked == true -> "✔" to (if (over) Theme.TEXT else Theme.GREEN)
                item.checked == false -> "✘" to (if (over) Theme.TEXT else Theme.FAINT)
                else -> null
            }
            end?.let { (mark, c) -> g.drawString(font, mark, x + w - 4 - font.width(mark), iy + 2, c, false) }
        }
    }

    /** Any click while open: on an item, it does its thing; anywhere, the menu closes. False if none was open. */
    @JvmStatic
    fun click(mx: Double, my: Double): Boolean {
        val m = open ?: return false
        val font = Minecraft.getInstance().font
        val s = sub
        val target = if (s != null && inside(box(font, s), mx.toInt(), my.toInt())) s else m
        val (x, y, w, _) = box(font, target)
        val tops = tops(target, y)
        val item = if (mx < x || mx >= x + w) {
            null
        } else {
            target.items.indices.firstOrNull { my >= tops[it] && my < tops[it] + target.items[it].height }?.let { target.items[it] }
        }
        // an item with a menu of its own opens it, on a click too
        if (item?.children != null) return true
        close()
        val action = item?.action ?: return true
        action()
        m.after()
        return true
    }
}
