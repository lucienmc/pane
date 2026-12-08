package dev.pane

import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.ItemLike

/** A [FlatButton] with an item for an icon beside its label. */
open class IconButton(x: Int, y: Int, w: Int, h: Int, icon: ItemLike, label: Component, onPress: OnPress) :
    FlatButton(x, y, w, h, label, ItemStack(icon), onPress)
