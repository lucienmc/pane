package dev.pane

import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
//? if <1.20 {
/*import com.mojang.blaze3d.vertex.PoseStack
*///?}
//? if >=1.21.9 {
/*import dev.pane.compat.Events
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
*///?}
//? if >=26 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor
*///?}

/**
 * A screen with 1.20.1's methods on every game version: drawn in [render] with Pane's [GuiGraphics], its background
 * only when [renderBackground] is asked for, and mouse, wheel and keys as numbers. A screen of Pane's or a mod's
 * extends this, not Screen, and overrides those; what the game gives (events, an extractor) is turned into them here.
 */
abstract class PaneScreen(title: Component) : Screen(title) {
    //? if <1.20 {
    /*override fun render(pose: PoseStack, mx: Int, my: Int, delta: Float) = render(GuiGraphics(pose), mx, my, delta)

    open fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) = super.render(g.raw, mx, my, delta)

    open fun renderBackground(g: GuiGraphics) = super.renderBackground(g.raw)
    *///?} else if >=1.20.2 && <1.21.9 {
    /*// the game draws the background before render: here only when the screen asks for it
    override fun renderBackground(g: GuiGraphics, mx: Int, my: Int, delta: Float) {}

    open fun renderBackground(g: GuiGraphics) = super.renderBackground(g, 0, 0, 0f)

    override fun mouseScrolled(x: Double, y: Double, dx: Double, dy: Double): Boolean = mouseScrolled(x, y, dy)

    open fun mouseScrolled(x: Double, y: Double, delta: Double): Boolean = super.mouseScrolled(x, y, 0.0, delta)
    *///?} else if >=1.21.9 && <26 {
    /*override fun render(g: net.minecraft.client.gui.GuiGraphics, mx: Int, my: Int, delta: Float) = render(GuiGraphics(g), mx, my, delta)

    open fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) = super.render(g.raw, mx, my, delta)

    // the game draws the background before render: here only when the screen asks for it
    override fun renderBackground(g: net.minecraft.client.gui.GuiGraphics, mx: Int, my: Int, delta: Float) {}

    open fun renderBackground(g: GuiGraphics) = super.renderBackground(g.raw, 0, 0, 0f)
    *///?} else if >=26 {
    /*override fun extractRenderState(g: GuiGraphicsExtractor) = render(GuiGraphics(g), g.mouseX(), g.mouseY(), g.partialTicks())

    open fun render(g: GuiGraphics, mx: Int, my: Int, delta: Float) = super.extractRenderState(g.raw)

    // the game draws the background before render: here only when the screen asks for it
    override fun extractBackground(g: GuiGraphicsExtractor) {}

    open fun renderBackground(g: GuiGraphics) = super.extractBackground(g.raw)
    *///?}

    //? if >=1.21.9 {
    /*override fun mouseClicked(event: MouseButtonEvent, doubled: Boolean): Boolean = mouseClicked(event.x(), event.y(), event.button())

    open fun mouseClicked(x: Double, y: Double, button: Int): Boolean = super.mouseClicked(Events.click(x, y, button), false)

    override fun mouseReleased(event: MouseButtonEvent): Boolean = mouseReleased(event.x(), event.y(), event.button())

    open fun mouseReleased(x: Double, y: Double, button: Int): Boolean = super.mouseReleased(Events.click(x, y, button))

    override fun mouseDragged(event: MouseButtonEvent, dx: Double, dy: Double): Boolean = mouseDragged(event.x(), event.y(), event.button(), dx, dy)

    open fun mouseDragged(x: Double, y: Double, button: Int, dx: Double, dy: Double): Boolean = super.mouseDragged(Events.click(x, y, button), dx, dy)

    override fun mouseScrolled(x: Double, y: Double, dx: Double, dy: Double): Boolean = mouseScrolled(x, y, dy)

    open fun mouseScrolled(x: Double, y: Double, delta: Double): Boolean = super.mouseScrolled(x, y, 0.0, delta)

    override fun keyPressed(event: KeyEvent): Boolean = keyPressed(event.key(), Events.scancode(event), event.modifiers())

    open fun keyPressed(key: Int, scan: Int, mods: Int): Boolean = super.keyPressed(Events.key(key, scan, mods))

    override fun keyReleased(event: KeyEvent): Boolean = keyReleased(event.key(), Events.scancode(event), event.modifiers())

    open fun keyReleased(key: Int, scan: Int, mods: Int): Boolean = super.keyReleased(Events.key(key, scan, mods))

    override fun charTyped(event: CharacterEvent): Boolean {
        var used = false
        for (c in Character.toChars(event.codepoint())) used = charTyped(c, Events.mods(event)) || used
        return used
    }

    open fun charTyped(c: Char, mods: Int): Boolean = super.charTyped(Events.char(c, mods))

    /** Whether Control is held: on Screen before 1.21.9, kept here for the screens that ask it so. */
    fun hasControlDown(): Boolean = Input.ctrl()

    fun hasShiftDown(): Boolean = Input.shift()

    fun hasAltDown(): Boolean = Input.alt()
    *///?}
}
