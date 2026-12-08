package dev.pane

import com.mojang.blaze3d.platform.GlStateManager
import com.mojang.blaze3d.systems.RenderSystem
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.resources.ResourceLocation

/** A color at the screen's edges, as the world border's warning draws it. */
object Vignette {
    private val TEX = ResourceLocation("textures/misc/vignette.png")

    /** Each channel given is taken away at the edges: (0, s, s) is red, (0, s, 0) purple. */
    fun draw(g: GuiGraphics, r: Float, gr: Float, b: Float) {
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
        g.blit(TEX, 0, 0, -90, 0f, 0f, g.guiWidth(), g.guiHeight(), g.guiWidth(), g.guiHeight())
        g.setColor(1f, 1f, 1f, 1f)
        RenderSystem.defaultBlendFunc()
        RenderSystem.depthMask(true)
        RenderSystem.enableDepthTest()
    }
}
