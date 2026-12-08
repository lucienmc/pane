package dev.pane

import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack

/** A 16px icon, drawn with its top left at x, y: an item, or something cut from a texture. */
fun interface Icon {
    fun draw(g: GuiGraphics, x: Int, y: Int)

    companion object {
        private val TRADER_TEX = ResourceLocation("textures/entity/wandering_trader.png")

        fun of(stack: ItemStack) = Icon { g, x, y -> g.renderItem(stack, x, y) }

        fun of(item: Item) = of(Slots.icon(item))

        /**
         * The Wandering Trader's face, from its texture, as the villager model lays it out: the head's front
         * (8×10 at 8, 8), the hood over it (at 40, 8) and the nose (2×4 at 26, 2), hanging a pixel below the chin.
         */
        val TRADER = Icon { g, x, y ->
            val s = 1.2f
            RenderSystem.enableBlend()
            g.pose().pushPose()
            g.pose().translate(x + (16 - 8 * s) / 2, y + (16 - 11 * s) / 2, 0f)
            g.pose().scale(s, s, 1f)
            g.blit(TRADER_TEX, 0, 0, 8f, 8f, 8, 10, 64, 64)
            g.blit(TRADER_TEX, 0, 0, 40f, 8f, 8, 10, 64, 64)
            g.blit(TRADER_TEX, 3, 7, 26f, 2f, 2, 4, 64, 64)
            g.pose().popPose()
            RenderSystem.disableBlend()
        }
    }
}
