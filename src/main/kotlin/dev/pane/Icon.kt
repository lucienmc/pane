package dev.pane

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

/** A 16px icon, drawn with its top left at x, y: for instance an item ([of]). */
fun interface Icon {
    fun draw(g: GuiGraphics, x: Int, y: Int)

    companion object {
        fun of(stack: ItemStack) = Icon { g, x, y -> g.renderItem(stack, x, y) }

        fun of(item: Item) = of(Slots.icon(item))
    }
}
