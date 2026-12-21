package dev.pane

import net.minecraft.client.gui.components.EditBox
//? if >=1.21.9 {
/*import dev.pane.compat.Events
*///?}

/** The keys to a game text box (the chat's own input), or taken from it. Pane's own boxes have [TextBox.focus]. */
fun EditBox.focus(on: Boolean) {
    //? if <1.19.4 {
    /*setFocus(on)
    *///?} else {
    isFocused = on
    //?}
}

/** A key pressed in a game text box, as screens get it before 1.21.9. */
fun EditBox.press(key: Int, scan: Int, mods: Int): Boolean {
    //? if >=1.21.9 {
    /*return keyPressed(Events.key(key, scan, mods))
    *///?} else {
    return keyPressed(key, scan, mods)
    //?}
}

/** A character typed in a game text box, as screens get it before 1.21.9. */
fun EditBox.type(c: Char, mods: Int): Boolean {
    //? if >=1.21.9 {
    /*return charTyped(Events.char(c, mods))
    *///?} else {
    return charTyped(c, mods)
    //?}
}
