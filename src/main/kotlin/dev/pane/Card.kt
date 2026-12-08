package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

/** A timer on a card, a stripe in its color: an icon, a text and a 2px bar under it. [Ring] is its compact form. */
object Card {
    const val H = 22

    /** Where the text and bar start, and the room left after them. */
    const val TEXT_X = 22
    const val PAD = 5

    /**
     * @param a    its opacity, 0 to 1
     * @param fill how much of the bar is filled, 0 to 1
     */
    fun draw(g: GuiGraphics, font: Font, icon: Icon, x: Int, y: Int, w: Int, a: Float, color: Int, fill: Float, text: String) {
        val alpha = (a * 255).toInt()
        g.setColor(1f, 1f, 1f, a)
        Theme.card(g, x, y, w, H, color)
        icon.draw(g, x + 3, y + 3)
        g.setColor(1f, 1f, 1f, 1f)
        g.drawString(font, text, x + TEXT_X, y + 5, Theme.alpha(color, alpha), true)

        val bx = x + TEXT_X
        val bw = w - TEXT_X - PAD
        val by = y + 15
        g.fill(bx, by, bx + bw, by + 2, Theme.alpha(0x000000, alpha / 2))
        val px = (bw * fill.coerceIn(0f, 1f)).toInt()
        if (px > 0) g.fill(bx, by, bx + px, by + 2, Theme.alpha(color, alpha))
    }

    /** 1:23, rounded up so that 0:00 never shows while waiting. */
    fun clock(ms: Long): String {
        val s = (ms + 999) / 1000
        return "${s / 60}:${(s % 60).toString().padStart(2, '0')}"
    }
}
