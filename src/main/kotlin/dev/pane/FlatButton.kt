package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack
*///?}
//? if >=26 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor
*///?}

/**
 * A flat button, Pane's: [Theme.RAISED], lighter under the mouse, the accent when [primary]. An item before its
 * label if given. [picked] marks the tab or choice in use with an accent line under it; inactive, it fades.
 */
//? if <1.20 {
/*open class FlatButton(x: Int, y: Int, w: Int, h: Int, label: Component, private val icon: ItemStack? = null, onPress: OnPress) :
    Button(x, y, w, h, label, onPress) {
*///?} else {
open class FlatButton(x: Int, y: Int, w: Int, h: Int, label: Component, private val icon: ItemStack? = null, onPress: OnPress) :
    Button(x, y, w, h, label, onPress, DEFAULT_NARRATION) {
//?}
    var primary = false
    var picked = false

    //? if <1.20 {
    /*private var tip: Component? = null

    /** Text shown while the mouse is on the button. */
    fun tooltip(text: Component) {
        tip = text
    }
    *///?} else {
    /** Text shown while the mouse is on the button. */
    fun tooltip(text: Component) = setTooltip(net.minecraft.client.gui.components.Tooltip.create(text))
    //?}

    private fun draw(g: GuiGraphics) {
        val hover = active && (isHovered || isFocused)
        val bg = when {
            !active -> Theme.alpha(Theme.RAISED, 0x90)
            primary && hover -> Theme.ACCENT_HOVER
            primary -> Theme.ACCENT
            hover -> Theme.RAISED_HOVER
            else -> Theme.RAISED
        }
        g.fill(x, y, x + width, y + height, bg)
        if (picked) g.fill(x, y + height - 2, x + width, y + height, Theme.ACCENT)
        val font = Minecraft.getInstance().font
        val color = if (active) Theme.TEXT else Theme.FAINT
        val ty = y + (height - 8) / 2
        if (icon != null && height >= 18) {
            g.renderItem(icon, x + 3, y + (height - 16) / 2)
            g.drawString(font, Theme.fit(font, message.string, width - 26), x + 22, ty, color, false)
        } else {
            val text = Theme.fit(font, message.string, width - 6)
            g.drawString(font, text, x + (width - font.width(text) + 1) / 2, ty, color, false)
        }
    }

    //? if <1.20 {
    /*override fun renderButton(pose: PoseStack, mx: Int, my: Int, delta: Float) {
        val g = GuiGraphics(pose)
        draw(g)
        // no tooltips on widgets before 1.19.3: drawn here, under what is drawn after the button
        tip?.let { if (isHovered) g.renderTooltip(Minecraft.getInstance().font, it, mx, my) }
    }
    *///?} else if <1.21.9 {
    override fun renderWidget(g: GuiGraphics, mx: Int, my: Int, delta: Float) = draw(g)
    //?} else if <26 {
    /*override fun renderContents(g: net.minecraft.client.gui.GuiGraphics, mx: Int, my: Int, delta: Float) = draw(GuiGraphics(g))
    *///?} else {
    /*override fun extractContents(g: GuiGraphicsExtractor) = draw(GuiGraphics(g))
    *///?}
}
