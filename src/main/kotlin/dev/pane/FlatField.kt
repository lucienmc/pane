package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.EditBox
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack
*///?}
//? if >=1.21.9 {
/*import dev.pane.compat.Events
import net.minecraft.client.input.MouseButtonEvent
*///?}
//? if >=26 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor
*///?}

/**
 * A flat text field, Pane's: [Theme.FIELD], an accent line under it while typing in it, its hint [Theme.FAINT];
 * [clearable], a cross at its end that empties it.
 */
class FlatField(font: Font, x: Int, y: Int, w: Int, h: Int, private val hint: String) :
    EditBox(font, x + PAD, y, w - PAD * 2, h, Component.literal(hint)),
    TextBox {
    constructor(font: Font, x: Int, y: Int, w: Int, h: Int, message: Component) : this(font, x, y, w, h, message.string)

    /** A cross at its end while it has text: a click on it empties it. */
    var clearable = false
        set(value) {
            if (field == value) return
            field = value
            width += if (value) -CROSS else CROSS
        }

    /** Whether it is drawn and takes clicks. */
    var shown: Boolean
        get() = visible
        set(value) {
            visible = value
        }

    init {
        setBordered(false)
        setTextColor(Theme.TEXT)
        setTextColorUneditable(Theme.FAINT)
        //? if >=1.20 {
        setHint(Component.literal(hint).withStyle(Style.EMPTY.withColor(Theme.FAINT and 0xFFFFFF)))
        //?}
    }

    /** Moved and sized as [FlatField]'s constructor places it: x and w its box's, with the padding. */
    fun place(x: Int, y: Int, w: Int, h: Int) {
        this.x = x + PAD
        this.y = y
        width = w - PAD * 2 - end()
        height = h
    }

    override fun focus(on: Boolean) {
        isFocused = on
    }

    /** Room at its end for the cross. */
    private fun end() = if (clearable) CROSS else 0

    private fun onCross(mx: Double, my: Double) =
        clearable && value.isNotEmpty() && mx >= x + width && mx < x + width + CROSS + PAD && my >= y && my < y + height

    /** A click on the cross empties it. True if it was. */
    private fun cross(mx: Double, my: Double): Boolean {
        if (!visible || !onCross(mx, my)) return false
        value = ""
        isFocused = true
        return true
    }

    /** Its box, the accent line, the cross, then the game's text, centered: unbordered, it draws at the top. */
    private fun draw(g: GuiGraphics, mx: Int, my: Int, text: () -> Unit) {
        if (!visible) return
        val right = x + width + end() + PAD
        g.fill(x - PAD, y, right, y + height, Theme.FIELD)
        if (isFocused) g.fill(x - PAD, y + height - 1, right, y + height, Theme.ACCENT)
        val font = Minecraft.getInstance().font
        if (clearable && value.isNotEmpty()) {
            val over = onCross(mx.toDouble(), my.toDouble())
            g.drawString(font, "✕", x + width + 1, y + (height - 8) / 2, if (over) Theme.TEXT else Theme.MUTED, false)
        }
        g.pose().pushPose()
        g.pose().translate(0f, ((height - 8) / 2).toFloat(), 0f)
        text()
        //? if <1.20 {
        /*if (value.isEmpty() && !isFocused) g.drawString(font, hint, x, y, Theme.FAINT, false)
        *///?}
        g.pose().popPose()
    }

    // as a TextBox: the game's own, by names of Pane's
    override fun over(x: Double, y: Double): Boolean = isMouseOver(x, y)

    override fun click(x: Double, y: Double, button: Int): Boolean = mouseClicked(x, y, button)

    override fun key(key: Int, scan: Int, mods: Int): Boolean = keyPressed(key, scan, mods)

    override fun char(c: Char, mods: Int): Boolean = charTyped(c, mods)

    override fun draw(g: GuiGraphics, mx: Int, my: Int, delta: Float) = render(g, mx, my, delta)

    //? if <1.20 {
    /*override fun renderButton(pose: PoseStack, mx: Int, my: Int, delta: Float) = draw(GuiGraphics(pose), mx, my) { super.renderButton(pose, mx, my, delta) }

    fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) = render(g.raw, mx, my, delta)
    *///?} else if <1.21.9 {
    override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) = draw(g, mx, my) { super.renderWidget(g, mx, my, delta) }
    //?} else if <26 {
    /*override fun renderWidget(g: net.minecraft.client.gui.GuiGraphics, mx: Int, my: Int, delta: Float) =
        draw(GuiGraphics(g), mx, my) { super.renderWidget(g, mx, my, delta) }

    fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) = render(g.raw, mx, my, delta)
    *///?} else {
    /*override fun extractWidgetRenderState(g: GuiGraphicsExtractor) = draw(GuiGraphics(g), g.mouseX(), g.mouseY()) { super.extractWidgetRenderState(g) }

    fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) = extractRenderState(g.raw)
    *///?}

    //? if >=1.21.9 {
    /*override fun mouseClicked(event: MouseButtonEvent, doubled: Boolean): Boolean = cross(event.x(), event.y()) || super.mouseClicked(event, doubled)

    fun mouseClicked(x: Double, y: Double, button: Int): Boolean = mouseClicked(Events.click(x, y, button), false)

    fun keyPressed(key: Int, scan: Int, mods: Int): Boolean = keyPressed(Events.key(key, scan, mods))

    fun charTyped(c: Char, mods: Int): Boolean = charTyped(Events.char(c, mods))
    *///?} else {
    override fun mouseClicked(x: Double, y: Double, button: Int): Boolean = cross(x, y) || super.mouseClicked(x, y, button)
    //?}

    private companion object {
        const val PAD = 5
        const val CROSS = 9
    }
}
