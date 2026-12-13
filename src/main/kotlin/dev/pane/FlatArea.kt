package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.MultiLineEditBox
import net.minecraft.network.chat.Component

/**
 * A flat text area, [FlatField]'s many-line kin: the game's own editing (wrapping, selection, Enter for a new
 * line) on [Theme.FIELD], an accent line under it while typing in it. As tall as its text, from [minLines] to
 * [maxLines], as a textarea's rows; past that it scrolls, a thin bar on its right. Its width is [w] for good: the
 * game's text wraps at the width it was made with.
 */
class FlatArea(private val font: Font, x: Int, y: Int, w: Int, hint: String, var minLines: Int = 2, var maxLines: Int = 5) :
    MultiLineEditBox(font, x, y, w, 0, Component.literal(hint), Component.literal(hint)) {
    init {
        fit()
    }

    /** Moved, as tall as its text allows. */
    fun place(x: Int, y: Int) {
        this.x = x
        this.y = y
        fit()
    }

    /** Its height for the text it has now. */
    fun fit() {
        val lines = (innerHeight / font.lineHeight).coerceIn(minLines, maxOf(minLines, maxLines))
        height = lines * font.lineHeight + totalInnerPadding()
    }

    override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
        fit()
        super.renderWidget(g, mx, my, delta)
    }

    override fun renderBackground(g: GuiGraphics) {
        g.fill(x, y, x + width, y + height, Theme.FIELD)
        if (isFocused) g.fill(x, y + height - 1, x + width, y + height, Theme.ACCENT)
    }

    override fun scrollbarVisible(): Boolean = false

    override fun renderDecorations(g: GuiGraphics) {
        // no count of what is left; a thin bar while it scrolls
        val inner = height - totalInnerPadding()
        if (innerHeight <= inner) return
        val thumb = maxOf(4, inner * inner / innerHeight)
        val top = y + innerPadding() + ((inner - thumb) * scrollAmount() / maxScrollAmount.coerceAtLeast(1)).toInt()
        g.fill(x + width - 2, top, x + width - 1, top + thumb, Theme.FAINT)
    }
}
