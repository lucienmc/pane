package dev.pane

import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.renderer.RenderType
import org.joml.Matrix4f
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** A compact timer: an icon on a toast card, in a ring that fills clockwise from the top, a short text as its stack count. */
object Ring {
    /** Its width and height. */
    const val SIZE = Card.H
    private const val SEGMENTS = 64
    private const val R_OUT = 8.5f
    private const val R_IN = 7f

    /** Each segment's corner, clockwise from the top: sin and -cos, made once. */
    private val SIN = FloatArray(SEGMENTS + 1) { sin(2 * PI * it / SEGMENTS).toFloat() }
    private val COS = FloatArray(SEGMENTS + 1) { -cos(2 * PI * it / SEGMENTS).toFloat() }

    /**
     * @param a        its opacity, 0 to 1
     * @param progress how much of the ring is filled, 0 to 1
     * @param text     over the item as its count, or null
     */
    fun draw(g: GuiGraphics, font: Font, icon: Icon, x: Int, y: Int, a: Float, color: Int, progress: Float, text: String?) {
        val alpha = (a * 255).toInt()
        val cx = x + SIZE / 2f
        val cy = y + SIZE / 2f

        // a toast's card behind, as the full-size timers have
        g.setColor(1f, 1f, 1f, a)
        Theme.card(g, x, y, SIZE, SIZE)
        g.setColor(1f, 1f, 1f, 1f)

        val vc = g.bufferSource().getBuffer(RenderType.gui())
        val m = g.pose().last().pose()
        // the filled part, then the dark track for the rest
        val filled = (progress.coerceIn(0f, 1f) * SEGMENTS).roundToInt()
        arc(vc, m, cx, cy, 0, filled, Theme.alpha(color, alpha))
        arc(vc, m, cx, cy, filled, SEGMENTS, Theme.alpha(0x000000, alpha * 3 / 4))
        g.flush()

        val ix = x + SIZE / 2 - 8
        val iy = y + SIZE / 2 - 8
        g.setColor(1f, 1f, 1f, a)
        icon.draw(g, ix, iy)
        g.setColor(1f, 1f, 1f, 1f)

        // over the item, as its count is
        if (text == null) return
        g.pose().pushPose()
        g.pose().translate(0f, 0f, 200f)
        g.drawString(font, text, ix + 17 - font.width(text), iy + 9, Theme.alpha(color, alpha), true)
        g.pose().popPose()
    }

    /** Segments [from] to [to] of the ring, as quads. */
    private fun arc(vc: VertexConsumer, m: Matrix4f, cx: Float, cy: Float, from: Int, to: Int, argb: Int) {
        for (i in from until to) {
            // counter-clockwise on screen, as GuiGraphics.fill's quads, or they are culled
            vc.vertex(m, cx + R_OUT * SIN[i], cy + R_OUT * COS[i], 0f).color(argb).endVertex()
            vc.vertex(m, cx + R_IN * SIN[i], cy + R_IN * COS[i], 0f).color(argb).endVertex()
            vc.vertex(m, cx + R_IN * SIN[i + 1], cy + R_IN * COS[i + 1], 0f).color(argb).endVertex()
            vc.vertex(m, cx + R_OUT * SIN[i + 1], cy + R_OUT * COS[i + 1], 0f).color(argb).endVertex()
        }
    }
}
