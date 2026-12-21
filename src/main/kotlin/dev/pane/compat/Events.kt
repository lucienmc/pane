package dev.pane.compat

// The game's input events from 1.21.9 on, made from and read into 1.20.1's numbers (PaneScreen, FlatField, FlatArea).

//? if >=1.21.9 && <26 {
/*import dev.pane.Input
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo

object Events {
    private fun held(): Int =
        (if (Input.shift()) Input.MOD_SHIFT else 0) or (if (Input.ctrl()) Input.MOD_CONTROL else 0) or (if (Input.alt()) Input.MOD_ALT else 0)

    fun click(x: Double, y: Double, button: Int): MouseButtonEvent = MouseButtonEvent(x, y, MouseButtonInfo(button, held()))

    fun key(key: Int, scan: Int, mods: Int): KeyEvent = KeyEvent(key, scan, mods)

    fun scancode(event: KeyEvent): Int = event.scancode()

    fun char(c: Char, mods: Int): CharacterEvent = CharacterEvent(c.code, mods)

    fun mods(event: CharacterEvent): Int = event.modifiers()
}
*///?} else if >=26 {
/*import dev.pane.Input
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import net.minecraft.client.input.MouseButtonInfo

object Events {
    private fun held(): Int =
        (if (Input.shift()) Input.MOD_SHIFT else 0) or (if (Input.ctrl()) Input.MOD_CONTROL else 0) or (if (Input.alt()) Input.MOD_ALT else 0)

    fun click(x: Double, y: Double, button: Int): MouseButtonEvent = MouseButtonEvent(x, y, MouseButtonInfo(button, held()))

    fun key(key: Int, scan: Int, mods: Int): KeyEvent = KeyEvent(key, scan, mods, false)

    fun scancode(event: KeyEvent): Int = event.keycode()

    fun char(c: Char, mods: Int): CharacterEvent = CharacterEvent(c.code)

    fun mods(event: CharacterEvent): Int = held()
}
*///?}
