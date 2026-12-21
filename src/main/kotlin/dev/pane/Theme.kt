package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics

/**
 * The flat look's tokens and its simplest drawing: colors (surfaces, text, the accent, one per mod or kind of stat),
 * panels with an owner's stripe, headings, buttons, text cut or scaled to fit.
 */
object Theme {
    const val TEXT = 0xFFFFFFFF.toInt()

    /** Labels. */
    const val MUTED = 0xFFA0A3A9.toInt()

    /** Headings and meta: times, coordinates. Light enough to read on a panel. */
    const val FAINT = 0xFF8A8D93.toInt()

    // ---- the flat look: the mob arena's panel, the chest preview, the chat app

    /** A panel's background. */
    const val PANEL = 0xE0111214.toInt()

    /** A box on a panel: a card, a list, a preview. Darker than what is in it. */
    const val CARD = 0xFF1B1C21.toInt()

    /** A row or tab picked, on a panel; a button. */
    const val RAISED = 0xFF26272D.toInt()

    /** Under the mouse, on a panel. */
    const val HOVER = 0x18FFFFFF

    /** A button under the mouse. */
    const val RAISED_HOVER = 0xFF3A3C43.toInt()

    /** The primary button under the mouse. */
    const val ACCENT_HOVER = 0xFF6D79F5.toInt()

    /** A text field's background. */
    const val FIELD = 0xFF2B2D31.toInt()

    /** The accent: picked, progress, buttons; Parley's color. */
    const val ACCENT = 0xFF5865F2.toInt()

    /** A bar's empty part. */
    const val TRACK = 0xFF2C2C33.toInt()

    /** Under the mouse on what deletes or can't be undone: a menu item's, a button's. */
    const val DANGER = 0xFFDA373C.toInt()

    /** The game's own tooltip: its background, opaque so text under it doesn't show through, and its edge. */
    const val TOOLTIP = 0xFF100010.toInt()
    const val TOOLTIP_EDGE = 0xFF2D0A63.toInt()

    /** The game's own button: its face, lighter under the mouse, its lit and shaded edges. */
    const val BUTTON = 0xFF6B6B6B.toInt()
    const val BUTTON_HOVER = 0xFF7C84A8.toInt()
    const val BUTTON_LIGHT = 0xFFA8A8A8.toInt()
    const val BUTTON_SHADE = 0xFF4A4A4A.toInt()

    /** The edge of the game's text boxes and picked list rows; [TEXT] on a box that has the keys. */
    const val EDGE = 0xFFA0A0A0.toInt()

    /** Text the game lights up under the mouse. */
    const val LIT = 0xFFFFFFA0.toInt()

    // ---- the hues: each mod's color, and each kind of stat's (a value, its icon and its bar in it), named by hue

    /** Skynet; levels, gold. */
    const val GOLD = 0xFFFFC857.toInt()

    /** The mob arena; danger, kills. */
    const val RED = 0xFFFF6B6B.toInt()

    /** DMs; votes. */
    const val PURPLE = 0xFFC17BFF.toInt()

    /** Money; online, done. */
    const val GREEN = 0xFF5EE38A.toInt()

    /** Quests, SkyWars, information. */
    const val CYAN = 0xFF55D6FF.toInt()

    /** Clocks and timers. */
    const val YELLOW = 0xFFFFE066.toInt()

    /** Tokens, warnings. */
    const val ORANGE = 0xFFFF8A5C.toInt()

    /** The skyblocknet-bot. */
    const val TEAL = 0xFF3DD6B8.toInt()

    /** Chest memory. */
    const val AMBER = 0xFFFFBF33.toInt()

    /**
     * Whether controls look as the game's own now, not as Pane's: text boxes, buttons, icons, boxes on panels, menus.
     * A mod drawing over the game in its look says so.
     */
    var gameLook: () -> Boolean = { false }

    /** A text box's background, [focused] when it has the keys. */
    internal fun field(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, focused: Boolean) {
        if (gameLook()) {
            well(g, x, y, w, h, if (focused) TEXT else EDGE)
            return
        }
        g.fill(x, y, x + w, y + h, FIELD)
        if (focused) g.fill(x, y + h - 1, x + w, y + h, ACCENT)
    }

    /** Black in a line of [edge]: the game's text boxes and picked rows. */
    fun well(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, edge: Int = EDGE) {
        g.fill(x, y, x + w, y + h, alpha(0, 0xFF))
        g.renderOutline(x, y, w, h, edge)
    }

    /** The game's button, without its label. */
    internal fun gameButton(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, hover: Boolean) {
        g.fill(x, y, x + w, y + h, alpha(0, 0xFF))
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, if (hover) BUTTON_HOVER else BUTTON)
        g.fill(x + 1, y + 1, x + w - 1, y + 2, BUTTON_LIGHT)
        g.fill(x + 1, y + 1, x + 2, y + h - 1, BUTTON_LIGHT)
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, BUTTON_SHADE)
    }

    /** A flat panel, with a 2px stripe of [accent] on its left if given. */
    fun panel(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, accent: Int? = null) {
        g.fill(x, y, x + w, y + h, PANEL)
        if (accent != null) g.fill(x, y, x + 2, y + h, accent)
    }

    /** A box on a panel, as cards and lists are. */
    fun box(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int) = g.fill(x, y, x + w, y + h, if (gameLook()) alpha(TEXT, 0x14) else CARD)

    /** A small heading in capitals, as the panels' sections have. */
    fun heading(g: GuiGraphics, font: Font, text: String, x: Int, y: Int) = g.drawString(font, text.uppercase(), x, y, FAINT, false)

    /** A flat button: its label centered, the accent when [primary], lighter under the mouse. */
    fun button(g: GuiGraphics, font: Font, label: String, x: Int, y: Int, w: Int, h: Int, hover: Boolean, primary: Boolean = false) {
        if (gameLook()) {
            gameButton(g, x, y, w, h, hover)
            g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, if (hover) LIT else TEXT, true)
            return
        }
        val bg = when {
            primary && hover -> ACCENT_HOVER
            primary -> ACCENT
            hover -> RAISED_HOVER
            else -> RAISED
        }
        g.fill(x, y, x + w, y + h, bg)
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, TEXT, false)
    }

    /** A card over the game (a HUD timer, a toast): a flat panel, with its owner's stripe if given. */
    fun card(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, accent: Int? = null) = panel(g, x, y, w, h, accent)

    /** A box as the game's tooltips are, its edge just outside [x], [y], [w], [h]. */
    fun tooltip(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int) {
        g.fill(x - 1, y - 2, x + w + 1, y + h + 2, TOOLTIP)
        g.fill(x - 2, y - 1, x + w + 2, y + h + 1, TOOLTIP)
        g.renderOutline(x - 1, y - 1, w + 2, h + 2, TOOLTIP_EDGE)
    }

    fun alpha(color: Int, alpha: Int): Int = (alpha shl 24) or (color and 0xFFFFFF)

    fun big(g: GuiGraphics, font: Font, text: String, x: Float, y: Float, color: Int, scale: Float, shadow: Boolean) {
        g.pose().pushPose()
        g.pose().translate(x, y, 0f)
        g.pose().scale(scale, scale, 1f)
        g.drawString(font, text, 0, 0, color, shadow)
        g.pose().popPose()
    }

    fun fit(font: Font, text: String, width: Int): String {
        if (font.width(text) <= width) return text
        return font.plainSubstrByWidth(text, maxOf(0, width - font.width("…"))) + "…"
    }
}
