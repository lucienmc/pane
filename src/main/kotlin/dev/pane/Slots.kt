package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.PlayerFaceRenderer
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.inventory.InventoryMenu
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import kotlin.math.ceil

/** Inventory slots as vanilla draws them, from its textures, so that the resource pack restyles them. */
object Slots {
    const val SIZE = 18

    private val INVENTORY_TEX = ResourceLocation("textures/gui/container/inventory.png")
    private val WIDGETS_TEX = ResourceLocation("textures/gui/widgets.png")
    private val ICONS_TEX = ResourceLocation("textures/gui/icons.png")
    private val ICONS = HashMap<Item, ItemStack>()
    private val HEADS = HashMap<String, ItemStack>()

    /** An 18px slot at x, y holding the item, if any, at x + 1, y + 1. */
    fun slot(g: GuiGraphics, font: Font, x: Int, y: Int, stack: ItemStack, emptyIcon: ResourceLocation?) {
        // the inventory texture's first main slot
        g.blit(INVENTORY_TEX, x, y, 7, 83, SIZE, SIZE)
        if (!stack.isEmpty) {
            g.renderItem(stack, x + 1, y + 1)
            g.renderItemDecorations(font, stack, x + 1, y + 1)
        } else if (emptyIcon != null) {
            val sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(emptyIcon)
            g.blit(x + 1, y + 1, 0, 16, 16, sprite)
        }
    }

    /** Vanilla's white wash over the slot under the mouse. */
    fun hover(g: GuiGraphics, x: Int, y: Int) = AbstractContainerScreen.renderSlotHighlight(g, x + 1, y + 1, 0)

    /** An item as an icon, made once. */
    fun icon(item: Item): ItemStack = ICONS.getOrPut(item) { ItemStack(item) }

    /**
     * Someone's head, made once per name: its skin is looked up the first time it is drawn and kept in the
     * stack, so a new stack each frame would look it up each frame.
     */
    fun head(name: String): ItemStack = HEADS.getOrPut(name) {
        ItemStack(Items.PLAYER_HEAD).apply { orCreateTag.putString("SkullOwner", name) }
    }

    /** Someone's face, flat, as the player list draws it: their skin from [Faces], the default one until it comes. */
    fun face(g: GuiGraphics, name: String, x: Int, y: Int, size: Int) = PlayerFaceRenderer.draw(g, Faces.skin(name), x, y, size)

    /** The hotbar's frame around the selected slot. */
    fun selected(g: GuiGraphics, x: Int, y: Int) {
        g.pose().pushPose()
        g.pose().translate(0f, 0f, 250f)
        g.blit(WIDGETS_TEX, x - 3, y - 3, 0, 22, 24, 24)
        g.pose().popPose()
    }

    fun inside(x: Int, y: Int, mx: Double, my: Double): Boolean = mx >= x && mx < x + SIZE && my >= y && my < y + SIZE

    /** Ten hearts, or ten drumsticks, as the HUD draws them. Returns the width. */
    fun hearts(g: GuiGraphics, x: Int, y: Int, value: Double, food: Boolean): Int {
        val v = if (food) 27 else 0
        val points = ceil(value).toInt()
        for (i in 0 until 10) {
            val ix = x + i * 8
            g.blit(ICONS_TEX, ix, y, 16, v, 9, 9)
            if (i * 2 + 1 < points) {
                g.blit(ICONS_TEX, ix, y, 52, v, 9, 9)
            } else if (i * 2 + 1 == points) {
                g.blit(ICONS_TEX, ix, y, 61, v, 9, 9)
            }
        }
        return 10 * 8 + 1
    }
}
