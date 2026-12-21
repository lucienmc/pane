package dev.pane

import net.minecraft.client.gui.screens.ConfirmScreen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component

/** "Are you sure?" before what can't be taken back with a click: the game's own yes/no screen. */
object Ask {
    /** Asks; on yes, back where it was asked from, then [action]; on no, only back. */
    fun confirm(title: String, message: String, yes: String, action: () -> Unit) {
        val back = Input.screen()
        Input.open(
            ConfirmScreen(
                { ok ->
                    Input.open(back)
                    if (ok) action()
                },
                Component.literal(title),
                Component.literal(message),
                Component.literal(yes),
                CommonComponents.GUI_CANCEL,
            ),
        )
    }
}
