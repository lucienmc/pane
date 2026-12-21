package dev.pane

import net.minecraft.client.gui.GuiGraphics

/**
 * A text box a hand-drawn view places and feeds itself ([FlatField], [FlatArea]): drawn where it was placed, given
 * the clicks and keys while it has them, in 1.20.1's numbers whatever the game version.
 */
interface TextBox {
    fun isMouseOver(x: Double, y: Double): Boolean

    fun mouseClicked(x: Double, y: Double, button: Int): Boolean

    fun keyPressed(key: Int, scan: Int, mods: Int): Boolean

    fun charTyped(c: Char, mods: Int): Boolean

    /** Takes the keys, or gives them back. */
    fun focus(on: Boolean)

    fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float)
}
