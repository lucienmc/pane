package dev.pane

import net.minecraft.resources.ResourceLocation

/** The game's own resource ids, made the way the game version makes them. */
object Ids {
    // an id in the minecraft namespace: "textures/misc/vignette.png"
    //? if >=1.21 {
    /*fun vanilla(path: String): ResourceLocation = ResourceLocation.withDefaultNamespace(path)
    *///?} else {
    fun vanilla(path: String): ResourceLocation = ResourceLocation(path)
    //?}
}
