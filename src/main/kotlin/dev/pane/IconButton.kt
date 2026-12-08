package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.Button
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike

/** A vanilla button with an item for an icon beside its label. */
open class IconButton(x: Int, y: Int, w: Int, h: Int, icon: ItemLike, label: Component, onPress: OnPress) :
    Button(x, y, w, h, label, onPress, DEFAULT_NARRATION) {
    private val icon = ItemStack(icon)

    override fun renderString(g: GuiGraphics, font: Font, color: Int) {
        g.renderItem(icon, x + 3, y + (height - 16) / 2)
        renderScrollingString(g, font, message, x + 22, y, x + width - 4, y + height, color)
    }
}
