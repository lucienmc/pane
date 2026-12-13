package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import org.lwjgl.glfw.GLFW

/**
 * A column's scroll: how far down it is ([scroll], in pixels), and the thin bar on its right edge that shows it,
 * dragged or clicked to jump. [place] it each frame with the view and how tall its content is, then [render] it.
 */
class ScrollBar {
    var scroll = 0

    private var top = 0
    private var bottom = 0
    private var content = 0
    private var dragging = false

    /** As far down as it goes. */
    val max get() = maxOf(0, content - (bottom - top))

    /** This frame's view, from [top] to [bottom], of [content] pixels in all: [scroll] kept within. */
    fun place(top: Int, bottom: Int, content: Int) {
        this.top = top
        this.bottom = bottom
        this.content = content
        scroll = scroll.coerceIn(0, max)
    }

    /** Moved by [px], down for more than 0, as the wheel moves it. */
    fun by(px: Int) {
        scroll = (scroll + px).coerceIn(0, max)
    }

    /** Back to the top, not held. */
    fun reset() {
        scroll = 0
        dragging = false
    }

    /** The thumb's top and height; null when it all fits. */
    private fun thumb(): IntArray? {
        val visible = bottom - top
        if (content <= visible || visible <= 0) return null
        val h = maxOf(MIN_THUMB, visible * visible / content)
        val at = top + ((visible - h).toLong() * scroll / (content - visible)).toInt().coerceIn(0, visible - h)
        return intArrayOf(at, h)
    }

    private fun follow(my: Double) {
        val (_, h) = thumb() ?: return
        val visible = bottom - top
        scroll = ((my - top - h / 2.0) * (content - visible) / (visible - h)).toInt().coerceIn(0, max)
    }

    /** The bar along the column's right edge [x1]; while the button is held on it, the thumb follows the mouse. */
    fun render(g: GuiGraphics, x1: Int, mx: Int, my: Int) {
        if (dragging) {
            val window = Minecraft.getInstance().window.window
            if (GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS) follow(my.toDouble()) else dragging = false
        }
        val (at, h) = thumb() ?: return
        val over = dragging || mx in x1 - HIT until x1 && my in top until bottom
        g.fill(x1 - 3, at, x1 - 1, at + h, if (over) Theme.MUTED else Theme.alpha(Theme.FAINT, 0x90))
    }

    /** A press by the column's right edge [x1]: the thumb jumps there and follows while held. True if it was on the bar. */
    fun press(x1: Int, mx: Double, my: Double): Boolean {
        if (thumb() == null || mx < x1 - HIT || mx >= x1 || my < top || my >= bottom) return false
        dragging = true
        follow(my)
        return true
    }

    private companion object {
        /** How wide a strip by the edge takes a press. */
        const val HIT = 5
        const val MIN_THUMB = 10
    }
}
