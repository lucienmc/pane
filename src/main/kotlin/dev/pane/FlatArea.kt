package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.MultiLineEditBox
import net.minecraft.network.chat.Component
//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack
*///?}
//? if >=1.21.9 {
/*import dev.pane.compat.Events
*///?}

/**
 * A flat text area, [FlatField]'s many-line kin: the game's own editing (wrapping, selection, Enter for a new
 * line) on [Theme.FIELD], an accent line under it while typing in it. As tall as its text, from [minLines] to
 * [maxLines], as a textarea's rows; past that it scrolls, a thin bar on its right. Its width is [w] for good: the
 * game's text wraps at the width it was made with.
 *
 * It holds the game's box rather than being one: from 1.21.6 the game makes its boxes with a builder only.
 */
class FlatArea(private val font: Font, x: Int, y: Int, w: Int, hint: String, var minLines: Int = 2, var maxLines: Int = 5) : TextBox {
    //? if <1.21.6 {
    /** The game's box, its background, scroll bar and count of what is left drawn by [FlatArea] instead. */
    private class Box(font: Font, x: Int, y: Int, w: Int, hint: String) :
        MultiLineEditBox(font, x, y, w, 0, Component.literal(hint), Component.literal(hint)) {
        //? if <1.20 {
        /*// its background is the game's own before 1.20: drawn over Pane's
        override fun renderDecorations(pose: PoseStack) {}

        fun focusTo(on: Boolean) = setFocused(on)

        fun hasFocus(): Boolean = isFocused
        *///?} else {
        override fun renderBackground(g: GuiGraphics) {}

        override fun renderDecorations(g: GuiGraphics) {}

        fun focusTo(on: Boolean) {
            isFocused = on
        }

        fun hasFocus(): Boolean = isFocused
        //?}

        fun fitTo(h: Int) {
            height = h
        }

        override fun scrollbarVisible(): Boolean = false

        fun contentHeight(): Int = innerHeight

        fun scrolled(): Double = scrollAmount()

        //? if <1.20.2 {
        fun maxScroll(): Int = maxScrollAmount
        //?} else {
        /*fun maxScroll(): Int = getMaxScrollAmount()
        *///?}
    }

    private val box = Box(font, x, y, w, hint)
    //?} else {
    /*private val box: MultiLineEditBox = MultiLineEditBox.builder()
        .setX(x)
        .setY(y)
        .setPlaceholder(Component.literal(hint))
        .setShowBackground(false)
        .setShowDecorations(false)
        .build(font, w, 0, Component.literal(hint))

    private fun MultiLineEditBox.contentHeight(): Int = innerHeight

    private fun MultiLineEditBox.scrolled(): Double = scrollAmount()

    private fun MultiLineEditBox.maxScroll(): Int = maxScrollAmount()

    private fun MultiLineEditBox.fitTo(h: Int) = setHeight(h)

    private fun MultiLineEditBox.focusTo(on: Boolean) {
        isFocused = on
    }

    private fun MultiLineEditBox.hasFocus(): Boolean = isFocused
    *///?}

    init {
        fit()
    }

    var value: String
        get() = box.value
        set(text) {
            box.value = text
        }

    val height: Int get() = box.height

    fun setCharacterLimit(limit: Int) = box.setCharacterLimit(limit)

    /** Moved, as tall as its text allows. */
    fun place(x: Int, y: Int) {
        box.x = x
        box.y = y
        fit()
    }

    /** Its height for the text it has now. */
    fun fit() {
        val lines = (box.contentHeight() / font.lineHeight).coerceIn(minLines, maxOf(minLines, maxLines))
        box.fitTo(lines * font.lineHeight + 2 * PAD)
    }

    override fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
        fit()
        val x = box.x
        val y = box.y
        val w = box.width
        val h = box.height
        g.fill(x, y, x + w, y + h, Theme.FIELD)
        if (box.hasFocus()) g.fill(x, y + h - 1, x + w, y + h, Theme.ACCENT)
        //? if <1.20 || >=1.21.9 && <26 {
        /*box.render(g.raw, mx, my, delta)
        *///?} else if >=26 {
        /*box.extractRenderState(g.raw)
        *///?} else {
        box.render(g, mx, my, delta)
        //?}
        // no count of what is left; a thin bar while it scrolls
        val inner = h - 2 * PAD
        val content = box.contentHeight()
        if (content <= inner) return
        val thumb = maxOf(4, inner * inner / content)
        val top = y + PAD + ((inner - thumb) * box.scrolled() / box.maxScroll().coerceAtLeast(1)).toInt()
        g.fill(x + w - 2, top, x + w - 1, top + thumb, Theme.FAINT)
    }

    override fun isMouseOver(x: Double, y: Double): Boolean = box.isMouseOver(x, y)

    override fun focus(on: Boolean) = box.focusTo(on)

    //? if >=1.21.9 {
    /*override fun mouseClicked(x: Double, y: Double, button: Int): Boolean = box.mouseClicked(Events.click(x, y, button), false)

    override fun keyPressed(key: Int, scan: Int, mods: Int): Boolean = box.keyPressed(Events.key(key, scan, mods))

    override fun charTyped(c: Char, mods: Int): Boolean = box.charTyped(Events.char(c, mods))
    *///?} else {
    override fun mouseClicked(x: Double, y: Double, button: Int): Boolean = box.mouseClicked(x, y, button)

    override fun keyPressed(key: Int, scan: Int, mods: Int): Boolean = box.keyPressed(key, scan, mods)

    override fun charTyped(c: Char, mods: Int): Boolean = box.charTyped(c, mods)
    //?}

    // the wheel on it: its text scrolls
    //? if <1.20.2 {
    fun mouseScrolled(x: Double, y: Double, delta: Double): Boolean = box.mouseScrolled(x, y, delta)
    //?} else {
    /*fun mouseScrolled(x: Double, y: Double, delta: Double): Boolean = box.mouseScrolled(x, y, 0.0, delta)
    *///?}

    private companion object {
        /** The game's padding inside a text area, on each side. */
        const val PAD = 4
    }
}
