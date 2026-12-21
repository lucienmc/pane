package dev.pane

import net.minecraft.client.gui.GuiGraphics
//? if <1.21.6 {
import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
//?} else {
/*import net.minecraft.util.ARGB
*///?}

/** A color at the screen's edges, as the world border's warning draws it. */
object Vignette {
    private val TEX = Ids.vanilla("textures/misc/vignette.png")

    /** Each channel given is taken away at the edges: (0, s, s) is red, (0, s, 0) purple. */
    fun draw(g: GuiGraphics, r: Float, gr: Float, b: Float) {
        val w = g.guiWidth()
        val h = g.guiHeight()
        //? if <1.21.6 {
        RenderSystem.disableDepthTest()
        RenderSystem.depthMask(false)
        RenderSystem.enableBlend()
        RenderSystem.blendFuncSeparate(
            GlStateManager.SourceFactor.ZERO,
            GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO,
        )
        g.setColor(r, gr, b, 1f)
        g.blit(TEX, 0, 0, -90, 0f, 0f, w, h, w, h)
        g.setColor(1f, 1f, 1f, 1f)
        RenderSystem.defaultBlendFunc()
        RenderSystem.depthMask(true)
        RenderSystem.enableDepthTest()
        //?} else if <26 {
        /*g.raw.blit(net.minecraft.client.renderer.RenderPipelines.VIGNETTE, TEX, 0, 0, 0f, 0f, w, h, w, h, ARGB.colorFromFloat(1f, r, gr, b))
        *///?} else {
        /*g.raw.blit(net.minecraft.client.gui.GuiPipeline.VIGNETTE, TEX, 0, 0, 0f, 0f, w, h, w, h, ARGB.colorFromFloat(1f, r, gr, b))
        *///?}
    }
}
