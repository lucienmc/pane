package dev.pane

import net.minecraft.client.gui.GuiGraphics

/**
 * A text box a hand-drawn view places and feeds itself ([FlatField], [FlatArea]): drawn where it was placed, given
 * the clicks and keys while it has them, in 1.20.1's numbers whatever the game version.
 *
 * None of its methods may be named as one of the game's: in a released jar the game's are renamed, so a box that is
 * a game widget would have the renamed one and not this (TextBoxTest).
 */
interface TextBox {
    fun over(x: Double, y: Double): Boolean

    fun click(x: Double, y: Double, button: Int): Boolean

    fun key(key: Int, scan: Int, mods: Int): Boolean

    fun char(c: Char, mods: Int): Boolean

    /** Takes the keys, or gives them back. */
    fun focus(on: Boolean)

    fun draw(g: GuiGraphics, mx: Int, my: Int, delta: Float)
}
