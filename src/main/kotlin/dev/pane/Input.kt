package dev.pane

import net.minecraft.client.KeyMapping
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen

/**
 * The keyboard, the mouse and the open screen, asked the same way on every game version: what moved between them
 * (the modifier keys from Screen to Minecraft, the screen to the Gui in 26) is looked up here.
 */
object Input {
    /** The Shift, Control and Alt bits of a key's or a click's modifiers, as GLFW and SDL both give them. */
    const val MOD_SHIFT = 1
    const val MOD_CONTROL = 2
    const val MOD_ALT = 4

    private val mc get() = Minecraft.getInstance()

    //? if >=1.21.9 {
    /*fun ctrl(): Boolean = mc.hasControlDown()

    fun shift(): Boolean = mc.hasShiftDown()

    fun alt(): Boolean = mc.hasAltDown()
    *///?} else {
    fun ctrl(): Boolean = Screen.hasControlDown()

    fun shift(): Boolean = Screen.hasShiftDown()

    fun alt(): Boolean = Screen.hasAltDown()
    //?}

    //? if >=26 {
    /*/** Whether the left mouse button is held: the game keeps no such state from 26, SDL does. */
    fun leftHeld(): Boolean = org.lwjgl.sdl.SDLMouse.nSDL_GetMouseState(0L, 0L) and org.lwjgl.sdl.SDLMouse.SDL_BUTTON_LMASK != 0
    *///?} else {
    /** Whether the left mouse button is held. */
    fun leftHeld(): Boolean = mc.mouseHandler.isLeftPressed
    //?}

    //? if >=26 {
    /*/** The screen open, null in the game. */
    fun screen(): Screen? = mc.gui.screen()

    /** Opens [screen], or closes the one open for null. */
    fun open(screen: Screen?) = mc.gui.setScreen(screen)
    *///?} else {
    /** The screen open, null in the game. */
    fun screen(): Screen? = mc.screen

    /** Opens [screen], or closes the one open for null. */
    fun open(screen: Screen?) = mc.setScreen(screen)
    //?}

    /** Whether [key] (a key code and scancode, as screens get them) is the one [mapping] is bound to. */
    //? if >=1.21.9 {
    /*fun matches(mapping: KeyMapping, key: Int, scan: Int): Boolean = mapping.matches(dev.pane.compat.Events.key(key, scan, 0))
    *///?} else {
    fun matches(mapping: KeyMapping, key: Int, scan: Int): Boolean = mapping.matches(key, scan)
    //?}
}
