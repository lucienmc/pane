package dev.pane

import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation

/** Where a HUD block sits on the screen. */
enum class HudAnchor { HOTBAR, TOP_LEFT, TOP_CENTER, TOP_RIGHT, LEFT, RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT }

/**
 * Vanilla's look: panels cut from Minecraft's own GUI textures, so that a resource pack (Unique Dark)
 * restyles them like the rest of the game, and text in chat colors.
 */
object Theme {
    private val WINDOW_TEX = ResourceLocation("textures/gui/advancements/window.png")
    private val TOAST_TEX = ResourceLocation("textures/gui/toasts.png")

    const val TEXT = 0xFFFFFFFF.toInt()
    /** Labels. */
    const val MUTED = 0xFFA0A3A9.toInt()

    /** Headings and meta: times, coordinates. Light enough to read on a panel. */
    const val FAINT = 0xFF8A8D93.toInt()
    const val GREEN = 0xFF55FF55.toInt()
    const val RED = 0xFFFF5555.toInt()
    const val GOLD = 0xFFFFAA00.toInt()
    const val YELLOW = 0xFFFFFF55.toInt()
    const val AQUA = 0xFF55FFFF.toInt()
    const val PURPLE = 0xFFFF55FF.toInt()

    /** The advancements window: an 18px title bar, the content area inside the frame. */
    fun window(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int) {
        // its middle is see-through: darken what shows through
        g.fill(x + 9, y + 18, x + w - 9, y + h - 9, 0xC0000000.toInt())
        g.blitNineSliced(WINDOW_TEX, x, y, w, h, 9, 18, 9, 9, 252, 140, 0, 0)
    }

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

    // ---- each mod's color, and each kind of stat's: a value, its icon and its bar in it

    /** Skynet; levels, gold. */
    const val SKYNET = 0xFFFFC857.toInt()

    /** The mob arena; danger, kills. */
    const val ARENA = 0xFFFF6B6B.toInt()

    /** DMs; votes. */
    const val DM = 0xFFC17BFF.toInt()

    /** Money; online, done. */
    const val MONEY = 0xFF5EE38A.toInt()

    /** Quests, SkyWars, information. */
    const val INFO = 0xFF55D6FF.toInt()

    /** Clocks and timers. */
    const val TIME = 0xFFFFE066.toInt()

    /** Tokens, warnings. */
    const val WARN = 0xFFFF8A5C.toInt()

    /** The skyblocknet-bot. */
    const val BOT = 0xFF3DD6B8.toInt()

    /** Chest memory. */
    const val CHEST = 0xFFFFBF33.toInt()

    /** A flat panel, with a 2px stripe of [accent] on its left if given. */
    fun panel(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int, accent: Int? = null) {
        g.fill(x, y, x + w, y + h, PANEL)
        if (accent != null) g.fill(x, y, x + 2, y + h, accent)
    }

    /** A box on a panel, as cards and lists are. */
    fun box(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int) = g.fill(x, y, x + w, y + h, CARD)

    /** A small heading in capitals, as the panels' sections have. */
    fun heading(g: GuiGraphics, font: Font, text: String, x: Int, y: Int) = g.drawString(font, text.uppercase(), x, y, FAINT, false)

    /** A flat button: its label centered, the accent when [primary], lighter under the mouse. */
    fun button(g: GuiGraphics, font: Font, label: String, x: Int, y: Int, w: Int, h: Int, hover: Boolean, primary: Boolean = false) {
        val bg = when {
            primary && hover -> ACCENT_HOVER
            primary -> ACCENT
            hover -> RAISED_HOVER
            else -> RAISED
        }
        g.fill(x, y, x + w, y + h, bg)
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, TEXT, false)
    }

    /** A toast's panel, as a card. */
    fun card(g: GuiGraphics, x: Int, y: Int, w: Int, h: Int) = g.blitNineSliced(TOAST_TEX, x, y, w, h, 4, 4, 160, 32, 0, 0)

    fun alpha(color: Int, alpha: Int): Int = (alpha shl 24) or (color and 0xFFFFFF)

    fun big(g: GuiGraphics, font: Font, text: String, x: Float, y: Float, color: Int, scale: Float, shadow: Boolean) {
        g.pose().pushPose()
        g.pose().translate(x, y, 0f)
        g.pose().scale(scale, scale, 1f)
        g.drawString(font, text, 0, 0, color, shadow)
        g.pose().popPose()
    }

    /** A label on the left and its value on the right. */
    fun row(g: GuiGraphics, font: Font, x: Int, y: Int, w: Int, label: String, value: String, color: Int) {
        g.drawString(font, label, x, y, MUTED, false)
        g.drawString(font, value, x + w - font.width(value), y, color, false)
    }

    fun fit(font: Font, text: String, width: Int): String {
        if (font.width(text) <= width) return text
        return font.plainSubstrByWidth(text, maxOf(0, width - font.width("…"))) + "…"
    }

    /**
     * Where a w×h HUD block goes: at its anchor ([HudAnchor.HOTBAR] is right of it, where the offhand
     * slot would be, mirrored), moved by the offsets, kept on screen. Returns its x and y.
     */
    fun place(g: GuiGraphics, anchor: HudAnchor, w: Int, h: Int, offX: Int, offY: Int): Pair<Int, Int> {
        val sw = g.guiWidth()
        val sh = g.guiHeight()
        val m = 4
        val (x, y) = when (anchor) {
            HudAnchor.HOTBAR -> sw / 2 + 91 + 6 to sh - h - 1
            HudAnchor.TOP_LEFT -> m to m
            HudAnchor.TOP_CENTER -> (sw - w) / 2 to m
            HudAnchor.TOP_RIGHT -> sw - w - m to m
            HudAnchor.LEFT -> m to (sh - h) / 2
            HudAnchor.RIGHT -> sw - w - m to (sh - h) / 2
            HudAnchor.BOTTOM_LEFT -> m to sh - h - m
            HudAnchor.BOTTOM_RIGHT -> sw - w - m to sh - h - m
        }
        return (x + offX).coerceIn(0, maxOf(0, sw - w)) to (y + offY).coerceIn(0, maxOf(0, sh - h))
    }
}
