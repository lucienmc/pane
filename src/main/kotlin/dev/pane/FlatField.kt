package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style

/** A flat text field, Pane's: [Theme.FIELD], an accent line under it while typing in it, its hint [Theme.FAINT]. */
class FlatField(font: Font, x: Int, y: Int, w: Int, h: Int, hint: String) :
    EditBox(font, x + PAD, y, w - PAD * 2, h, Component.literal(hint)) {
    constructor(font: Font, x: Int, y: Int, w: Int, h: Int, message: Component) : this(font, x, y, w, h, message.string)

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
        width = w - PAD * 2
        height = h
    }

    override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) {
        if (!isVisible) return
        g.fill(x - PAD, y, x + width + PAD, y + height, Theme.FIELD)
        if (isFocused) g.fill(x - PAD, y + height - 1, x + width + PAD, y + height, Theme.ACCENT)
        // unbordered, the text is drawn at the top: centered here
        g.pose().pushPose()
        g.pose().translate(0f, ((height - 8) / 2).toFloat(), 0f)
        super.renderWidget(g, mx, my, delta)
        g.pose().popPose()
    }

    private companion object {
        const val PAD = 5
    }
}
