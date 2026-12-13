package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

/**
 * Where a hand-drawn screen can be clicked this frame: each control drawn adds its region, the last one added on
 * top. Cleared at the start of each frame. [button] and [chip] draw Pane's controls and add their regions.
 */
class Hits {
    /** A region; [drag] gets the mouse's x while the button is held on it, after [click]. */
    class Hit(val x: Int, val y: Int, val w: Int, val h: Int, val drag: ((Double) -> Unit)? = null, val click: () -> Unit) {
        fun contains(mx: Double, my: Double) = mx >= x && mx < x + w && my >= y && my < y + h
    }

    private val list = ArrayList<Hit>()

    val size get() = list.size

    fun clear() = list.clear()

    fun add(x: Int, y: Int, w: Int, h: Int, drag: ((Double) -> Unit)? = null, click: () -> Unit) {
        list += Hit(x, y, w, h, drag, click)
    }

    /** Of the regions added since [from], keeps those [keep] says: the ones scrolled out of a view go. */
    fun retainSince(from: Int, keep: (Hit) -> Boolean) {
        val kept = list.subList(from, list.size).filter(keep)
        while (list.size > from) list.removeAt(list.size - 1)
        list += kept
    }

    /** The region on top at the mouse. */
    fun at(mx: Double, my: Double): Hit? = list.lastOrNull { it.contains(mx, my) }

    /** Clicks what is at the mouse: true if anything was. */
    fun click(mx: Double, my: Double): Boolean {
        val hit = at(mx, my) ?: return false
        hit.click()
        return true
    }

    /** A button [w] wide, or as wide as its label; its width. */
    fun button(g: GuiGraphics, font: Font, label: String, x: Int, y: Int, mx: Int, my: Int, primary: Boolean = false, w: Int = font.width(label) + 14, h: Int = 16, click: () -> Unit): Int {
        Theme.button(g, font, label, x, y, w, h, mx in x until x + w && my in y until y + h, primary)
        add(x, y, w, h, click = click)
        return w
    }

    /** A toggle as a chip: lit in [color] while [on]; its width. */
    fun chip(g: GuiGraphics, font: Font, label: String, on: Boolean, color: Int, x: Int, y: Int, mx: Int, my: Int, click: () -> Unit): Int {
        val w = font.width(label) + 10
        val over = mx in x until x + w && my in y until y + 14
        g.fill(x, y, x + w, y + 14, if (on) Theme.alpha(color, 0x50) else if (over) Theme.HOVER else Theme.RAISED)
        if (on) g.fill(x, y + 13, x + w, y + 14, color)
        g.drawString(font, label, x + 5, y + 3, if (on) Theme.TEXT else Theme.MUTED, false)
        add(x, y, w, 14, click = click)
        return w
    }

    /**
     * An icon as a [size] square button: lit in [color] while [on], lighter under the mouse; its width. A toggle
     * when [on] changes with it, a plain button when it never does.
     */
    fun icon(g: GuiGraphics, icon: PixelIcon, x: Int, y: Int, mx: Int, my: Int, on: Boolean = false, color: Int = icon.color, size: Int = 14, click: () -> Unit): Int {
        val over = mx in x until x + size && my in y until y + size
        g.fill(x, y, x + size, y + size, if (on) Theme.alpha(color, 0x40) else if (over) Theme.RAISED_HOVER else Theme.RAISED)
        if (on) g.fill(x, y + size - 1, x + size, y + size, color)
        val at = (size - PixelIcon.SIZE) / 2
        icon.draw(g, x + at, y + at, 1, if (on) color else if (over) Theme.TEXT else Theme.FAINT)
        add(x, y, size, size, click = click)
        return size
    }
}
