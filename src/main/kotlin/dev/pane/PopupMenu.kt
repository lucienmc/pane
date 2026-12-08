package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

/**
 * The chat's right-click menu, as Discord's: an icon by each item, a tick on the right of those that toggle,
 * a line between groups, the risky ones in red. One open at a time; while it is, every click is its own, so an
 * item is clicked wherever it is, even over another panel.
 */
object PopupMenu {
    /** With no [action], a line between groups. [checked]: a toggle, ticked or not. */
    class Item(
        val label: String,
        val icon: String? = null,
        val checked: Boolean? = null,
        val danger: Boolean = false,
        val action: (() -> Unit)?,
    ) {
        val height get() = if (action == null) SEPARATOR else ITEM
    }

    fun separator() = Item("", action = null)

    private class Open(val title: String?, val items: List<Item>, val x: Int, val y: Int, val after: () -> Unit)

    private var open: Open? = null
    private const val ITEM = 12
    private const val SEPARATOR = 5
    private const val ICON_W = 12
    private const val TICK_W = 12

    /** [after] runs once an item did its thing, so what it changed shows at once. */
    fun open(title: String?, items: List<Item>, x: Int, y: Int, after: () -> Unit = {}) {
        // no line first or last, nor two in a row
        val tidy = items.filterIndexed { i, it -> it.action != null || (i > 0 && items[i - 1].action != null) }
            .dropWhile { it.action == null }.dropLastWhile { it.action == null }
        open = if (tidy.isEmpty()) null else Open(title, tidy, x, y, after)
    }

    @JvmStatic
    fun isOpen(): Boolean = open != null

    @JvmStatic
    fun close() {
        open = null
    }

    private fun box(font: Font, m: Open): IntArray {
        val ticks = m.items.any { it.checked != null }
        val w = 6 + ICON_W + m.items.maxOf { font.width(it.label) } + (if (ticks) TICK_W else 0) + 8
        val h = m.items.sumOf { it.height } + 4
        val win = Minecraft.getInstance().window
        val x = minOf(m.x, win.guiScaledWidth - w - 2).coerceAtLeast(2)
        // a title sits above the box
        val top = if (m.title != null) 12 else 2
        val y = minOf(m.y, win.guiScaledHeight - h - 2).coerceAtLeast(top)
        return intArrayOf(x, y, w, h)
    }

    @JvmStatic
    fun render(g: GuiGraphics, font: Font, mx: Int, my: Int) {
        val m = open ?: return
        val (x, y, w, h) = box(font, m)
        g.pose().pushPose()
        g.pose().translate(0f, 0f, 400f)
        m.title?.let {
            val t = Theme.fit(font, it, w)
            g.fill(x - 1, y - 12, x + font.width(t) + 7, y - 1, 0xFF0E0F11.toInt())
            g.drawString(font, t, x + 3, y - 10, Theme.MUTED, false)
        }
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, 0xFF0E0F11.toInt())
        g.fill(x, y, x + w, y + h, 0xFF111214.toInt())
        var iy = y + 2
        for (item in m.items) {
            if (item.action == null) {
                g.fill(x + 6, iy + 2, x + w - 6, iy + 3, 0xFF2C2D31.toInt())
                iy += item.height
                continue
            }
            val over = mx >= x && mx < x + w && my >= iy && my < iy + ITEM
            if (over) g.fill(x + 2, iy, x + w - 2, iy + ITEM, if (item.danger) 0xFFDA373C.toInt() else Theme.ACCENT)
            val color = when {
                over -> Theme.TEXT
                item.danger -> 0xFFF23F43.toInt()
                else -> 0xFFDBDEE1.toInt()
            }
            item.icon?.let { icon ->
                val iconColor = if (over || item.danger) color else 0xFF949BA4.toInt()
                g.drawString(font, icon, x + 5 + (ICON_W - 2 - font.width(icon)) / 2, iy + 2, iconColor, false)
            }
            g.drawString(font, item.label, x + 6 + ICON_W, iy + 2, color, false)
            when (item.checked) {
                true -> g.drawString(font, "✔", x + w - 4 - font.width("✔"), iy + 2, if (over) Theme.TEXT else Theme.GREEN, false)
                false -> g.drawString(font, "✘", x + w - 4 - font.width("✘"), iy + 2, if (over) Theme.TEXT else Theme.FAINT, false)
                null -> {}
            }
            iy += item.height
        }
        g.pose().popPose()
    }

    /** Any click while open: on an item, it does its thing; anywhere, the menu closes. False if none was open. */
    @JvmStatic
    fun click(mx: Double, my: Double): Boolean {
        val m = open ?: return false
        open = null
        val (x, y, w, _) = box(Minecraft.getInstance().font, m)
        if (mx < x || mx >= x + w) return true
        var iy = y + 2
        val item = m.items.firstOrNull { item -> (my >= iy && my < iy + item.height).also { iy += item.height } }
        val action = item?.action ?: return true
        action()
        m.after()
        return true
    }
}
