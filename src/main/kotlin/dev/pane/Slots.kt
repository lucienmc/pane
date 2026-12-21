package dev.pane

import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import kotlin.math.ceil
//? if <1.21.9 {
import net.minecraft.world.inventory.InventoryMenu
//?}
//? if <1.20.2 {
import com.mojang.blaze3d.systems.RenderSystem
//?}
//? if >=1.20.5 {
/*import com.mojang.authlib.GameProfile
import net.minecraft.core.UUIDUtil
import net.minecraft.core.component.DataComponents
import net.minecraft.world.item.component.ResolvableProfile
*///?}

/** Inventory slots as vanilla draws them, from its textures, so that the resource pack restyles them. */
object Slots {
    const val SIZE = 18

    private val INVENTORY_TEX = Ids.vanilla("textures/gui/container/inventory.png")

    //? if <1.20.2 {
    private val WIDGETS_TEX = Ids.vanilla("textures/gui/widgets.png")
    private val ICONS_TEX = Ids.vanilla("textures/gui/icons.png")
    //?}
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
            //? if <1.21.9 {
            val sprite = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(emptyIcon)
            g.blit(x + 1, y + 1, 0, 16, 16, sprite)
            //?} else {
            /*// from 1.21.2 the empty slots' icons are GUI sprites
            g.blitSprite(emptyIcon, x + 1, y + 1, 16, 16)
            *///?}
        }
    }

    /** Vanilla's white wash over the slot under the mouse. */
    fun hover(g: GuiGraphics, x: Int, y: Int) = g.fill(x + 1, y + 1, x + 17, y + 17, 0x80FFFFFF.toInt())

    /** An item as an icon, made once. */
    fun icon(item: Item): ItemStack = ICONS.getOrPut(item) { ItemStack(item) }

    /**
     * Someone's head, made once per name: its skin is looked up the first time it is drawn and kept in the
     * stack, so a new stack each frame would look it up each frame.
     */
    fun head(name: String): ItemStack = HEADS.getOrPut(name) {
        //? if <1.20.5 {
        ItemStack(Items.PLAYER_HEAD).apply { orCreateTag.putString("SkullOwner", name) }
        //?} else if <1.21.9 {
        /*ItemStack(Items.PLAYER_HEAD).apply { set(DataComponents.PROFILE, ResolvableProfile(GameProfile(UUIDUtil.createOfflinePlayerUUID(name), name))) }
        *///?} else {
        /*ItemStack(Items.PLAYER_HEAD).apply { set(DataComponents.PROFILE, ResolvableProfile.createUnresolved(name)) }
        *///?}
    }

    /** Someone's face, flat, as the player list draws it: their skin from [Faces], the default one until it comes. */
    fun face(g: GuiGraphics, name: String, x: Int, y: Int, size: Int) {
        val skin = Faces.skin(name)
        //? if <1.20.2 {
        RenderSystem.enableBlend()
        //?}
        // the face, then the hat over it: an 8px square each of the 64px skin
        g.blit(skin, x, y, size, size, 8f, 8f, 8, 8, 64, 64)
        g.blit(skin, x, y, size, size, 40f, 8f, 8, 8, 64, 64)
    }

    /** The hotbar's frame around the selected slot. */
    fun selected(g: GuiGraphics, x: Int, y: Int) {
        g.pose().pushPose()
        g.pose().translate(0f, 0f, 250f)
        //? if <1.20.2 {
        g.blit(WIDGETS_TEX, x - 3, y - 3, 0, 22, 24, 24)
        //?} else {
        /*g.blitSprite(Ids.vanilla("hud/hotbar_selection"), x - 3, y - 3, 24, 23)
        *///?}
        g.pose().popPose()
    }

    fun inside(x: Int, y: Int, mx: Double, my: Double): Boolean = mx >= x && mx < x + SIZE && my >= y && my < y + SIZE

    /** Ten hearts, or ten drumsticks, as the HUD draws them. Returns the width. */
    fun hearts(g: GuiGraphics, x: Int, y: Int, value: Double, food: Boolean): Int {
        val v = if (food) 27 else 0
        val points = ceil(value).toInt()
        for (i in 0 until 10) {
            val ix = x + i * 8
            //? if <1.20.2 {
            g.blit(ICONS_TEX, ix, y, 16, v, 9, 9)
            if (i * 2 + 1 < points) {
                g.blit(ICONS_TEX, ix, y, 52, v, 9, 9)
            } else if (i * 2 + 1 == points) {
                g.blit(ICONS_TEX, ix, y, 61, v, 9, 9)
            }
            //?} else {
            /*g.blitSprite(Ids.vanilla(if (food) "hud/food_empty" else "hud/heart/container"), ix, y, 9, 9)
            if (i * 2 + 1 < points) {
                g.blitSprite(Ids.vanilla(if (food) "hud/food_full" else "hud/heart/full"), ix, y, 9, 9)
            } else if (i * 2 + 1 == points) {
                g.blitSprite(Ids.vanilla(if (food) "hud/food_half" else "hud/heart/half"), ix, y, 9, 9)
            }
            *///?}
        }
        return 10 * 8 + 1
    }
}
