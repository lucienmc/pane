package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style

/**
 * A flat text field, Pane's: [Theme.FIELD], an accent line under it while typing in it, its hint [Theme.FAINT];
 * [clearable], a cross at its end that empties it.
 */
class FlatField(font: Font, x: Int, y: Int, w: Int, h: Int, hint: String) :
    EditBox(font, x + PAD, y, w - PAD * 2, h, Component.literal(hint)) {
    constructor(font: Font, x: Int, y: Int, w: Int, h: Int, message: Component) : this(font, x, y, w, h, message.string)

    /** A cross at its end while it has text: a click on it empties it. */
    var clearable = false
        set(value) {
            if (field == value) return
            field = value
            width += if (value) -CROSS else CROSS
        }

    init {
        setBordered(false)
        setTextColor(Theme.TEXT)
        setTextColorUneditable(Theme.FAINT)
        setHint(Component.literal(hint).withStyle(Style.EMPTY.withColor(Theme.FAINT and 0xFFFFFF)))
    }

    /** Moved and sized as [FlatField]'s constructor places it: x and w its box's, with the padding. */
    fun place(x: Int, y: Int, w: Int, h: Int) {
        this.x = x + PAD
        this.y = y
        width = w - PAD * 2 - end()
        height = h
    }

    /** Room at its end for the cross. */
    private fun end() = if (clearable) CROSS else 0

    private fun onCross(mx: Double, my: Double) =
        clearable && value.isNotEmpty() && mx >= x + width && mx < x + width + CROSS + PAD && my >= y && my < y + height

    override fun mouseClicked(mx: Double, my: Double, button: Int): Boolean {
        if (isVisible && onCross(mx, my)) {
            value = ""
            isFocused = true
            return true
        }
        return super.mouseClicked(mx, my, button)
    }

    override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
        if (!isVisible) return
        val right = x + width + end() + PAD
        g.fill(x - PAD, y, right, y + height, Theme.FIELD)
        if (isFocused) g.fill(x - PAD, y + height - 1, right, y + height, Theme.ACCENT)
        if (clearable && value.isNotEmpty()) {
            val over = onCross(mx.toDouble(), my.toDouble())
            g.drawString(Minecraft.getInstance().font, "✕", x + width + 1, y + (height - 8) / 2, if (over) Theme.TEXT else Theme.MUTED, false)
        }
        // unbordered, the text is drawn at the top: centered here
        g.pose().pushPose()
        g.pose().translate(0f, ((height - 8) / 2).toFloat(), 0f)
        super.renderWidget(g, mx, my, delta)
        g.pose().popPose()
    }

    private companion object {
        const val PAD = 5
        const val CROSS = 9
    }
}
