package dev.pane

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TextBoxTest {
    /**
     * A released jar has the game's methods renamed: one of [TextBox]'s that a game class declares too would be
     * missing from [FlatField] there, and only there.
     */
    @Test
    fun sharesNoMethodWithTheGame() {
        val own = TextBox::class.java.declaredMethods.map { it.name to it.parameterTypes.toList() }
        val game = generateSequence<Class<*>>(FlatField::class.java.superclass) { it.superclass }.filter { it != Any::class.java }
            .flatMap { c -> (c.declaredMethods + c.interfaces.flatMap { it.methods.toList() }).asSequence() }
            .map { it.name to it.parameterTypes.toList() }.toSet()
        assertEquals(emptyList<Any>(), own.filter { it in game })
    }
}
