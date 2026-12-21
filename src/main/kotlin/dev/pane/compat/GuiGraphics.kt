package dev.pane.compat

// 1.20.1's GuiGraphics, on a game version that draws another way: Pane's and Parley's drawing is written for 1.20.1,
// and Stonecutter points their GuiGraphics import here where the game's differs (stonecutter.gradle.kts). Only what
// they use is here. 1.20.1 and 1.21.1 draw with the game's own, so this file is empty for them.
//
// Where the GUI has no depth (1.21.6 on), a positive z translate starts a new layer above what is drawn (cards, menus,
// the palette), and setColor tints what is drawn after it, as the shader color did.

//? if <1.20 {
/*import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.PoseStack
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiComponent
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.resources.ResourceLocation
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.item.ItemStack

class GuiGraphics(val raw: PoseStack) {
    private val mc get() = Minecraft.getInstance()
    private val pose = Pose(raw)

    fun pose(): Pose = pose

    fun guiWidth(): Int = mc.window.guiScaledWidth

    fun guiHeight(): Int = mc.window.guiScaledHeight

    fun flush() {}

    fun setColor(r: Float, g: Float, b: Float, a: Float) = RenderSystem.setShaderColor(r, g, b, a)

    fun fill(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) = GuiComponent.fill(raw, x0, y0, x1, y1, color)

    fun drawString(font: Font, text: String, x: Int, y: Int, color: Int, shadow: Boolean = true): Int =
        if (shadow) font.drawShadow(raw, text, x.toFloat(), y.toFloat(), color) else font.draw(raw, text, x.toFloat(), y.toFloat(), color)

    fun drawString(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int, shadow: Boolean = true): Int =
        if (shadow) font.drawShadow(raw, text, x.toFloat(), y.toFloat(), color) else font.draw(raw, text, x.toFloat(), y.toFloat(), color)

    fun drawString(font: Font, text: Component, x: Int, y: Int, color: Int, shadow: Boolean = true): Int =
        if (shadow) font.drawShadow(raw, text, x.toFloat(), y.toFloat(), color) else font.draw(raw, text, x.toFloat(), y.toFloat(), color)

    fun drawCenteredString(font: Font, text: String, x: Int, y: Int, color: Int) = GuiComponent.drawCenteredString(raw, font, text, x, y, color)

    fun drawCenteredString(font: Font, text: Component, x: Int, y: Int, color: Int) = GuiComponent.drawCenteredString(raw, font, text, x, y, color)

    fun enableScissor(x0: Int, y0: Int, x1: Int, y1: Int) = GuiComponent.enableScissor(x0, y0, x1, y1)

    fun disableScissor() = GuiComponent.disableScissor()

    fun renderOutline(x: Int, y: Int, w: Int, h: Int, color: Int) {
        fill(x, y, x + w, y + 1, color)
        fill(x, y + h - 1, x + w, y + h, color)
        fill(x, y + 1, x + 1, y + h - 1, color)
        fill(x + w - 1, y + 1, x + w, y + h - 1, color)
    }

    // items are drawn with the model view stack, not the pose: the pose is put on it for them
    private inline fun posed(draw: () -> Unit) {
        val view = RenderSystem.getModelViewStack()
        view.pushPose()
        view.mulPoseMatrix(raw.last().pose())
        RenderSystem.applyModelViewMatrix()
        draw()
        view.popPose()
        RenderSystem.applyModelViewMatrix()
    }

    fun renderItem(stack: ItemStack, x: Int, y: Int) = posed { mc.itemRenderer.renderGuiItem(stack, x, y) }

    fun renderItemDecorations(font: Font, stack: ItemStack, x: Int, y: Int) = posed { mc.itemRenderer.renderGuiItemDecorations(font, stack, x, y) }

    fun renderTooltip(font: Font, text: Component, x: Int, y: Int) {
        mc.screen?.renderTooltip(raw, text, x, y)
    }

    fun renderComponentTooltip(font: Font, lines: List<Component>, x: Int, y: Int) {
        mc.screen?.renderComponentTooltip(raw, lines, x, y)
    }

    fun renderComponentHoverEffect(font: Font, style: Style?, x: Int, y: Int) {
        style?.hoverEvent?.getValue(HoverEvent.Action.SHOW_TEXT)?.let { renderTooltip(font, it, x, y) }
    }

    private fun texture(tex: ResourceLocation) {
        RenderSystem.setShaderTexture(0, tex)
        RenderSystem.enableBlend()
        RenderSystem.defaultBlendFunc()
    }

    fun blit(tex: ResourceLocation, x: Int, y: Int, u: Int, v: Int, w: Int, h: Int) {
        texture(tex)
        GuiComponent.blit(raw, x, y, 0, u.toFloat(), v.toFloat(), w, h, 256, 256)
    }

    fun blit(tex: ResourceLocation, x: Int, y: Int, z: Int, u: Float, v: Float, w: Int, h: Int, texW: Int, texH: Int) {
        texture(tex)
        GuiComponent.blit(raw, x, y, z, u, v, w, h, texW, texH)
    }

    fun blit(tex: ResourceLocation, x: Int, y: Int, w: Int, h: Int, u: Float, v: Float, uW: Int, vH: Int, texW: Int, texH: Int) {
        texture(tex)
        GuiComponent.blit(raw, x, y, w, h, u, v, uW, vH, texW, texH)
    }

    fun blit(x: Int, y: Int, z: Int, w: Int, h: Int, sprite: TextureAtlasSprite) {
        texture(sprite.atlas().location())
        GuiComponent.blit(raw, x, y, z, w, h, sprite)
    }
}

class Pose(private val raw: PoseStack) {
    fun pushPose() = raw.pushPose()

    fun popPose() = raw.popPose()

    fun translate(x: Float, y: Float, z: Float) = raw.translate(x.toDouble(), y.toDouble(), z.toDouble())

    fun translate(x: Double, y: Double, z: Double) = raw.translate(x, y, z)

    fun scale(x: Float, y: Float, z: Float) = raw.scale(x, y, z)
}
*///?} else if >=1.21.6 && <26 {
/*import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.item.ItemStack

class GuiGraphics(val raw: net.minecraft.client.gui.GuiGraphics) {
    private val pose = Pose(this)
    private var tint = -1

    fun pose(): Pose = pose

    fun guiWidth(): Int = raw.guiWidth()

    fun guiHeight(): Int = raw.guiHeight()

    fun flush() {}

    fun setColor(r: Float, g: Float, b: Float, a: Float) {
        tint = ARGB.colorFromFloat(a, r, g, b)
    }

    private fun c(color: Int): Int = if (tint == -1) color else ARGB.multiply(color, tint)

    // the shader color took text whose alpha was below 4 as opaque; the multiplied color must too
    private fun t(color: Int): Int = c(if (color and 0xFC000000.toInt() == 0) color or 0xFF000000.toInt() else color)

    fun fill(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) = raw.fill(x0, y0, x1, y1, c(color))

    fun drawString(font: Font, text: String, x: Int, y: Int, color: Int, shadow: Boolean = true): Int {
        raw.drawString(font, text, x, y, t(color), shadow)
        return x + font.width(text) + if (shadow) 1 else 0
    }

    fun drawString(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int, shadow: Boolean = true): Int {
        raw.drawString(font, text, x, y, t(color), shadow)
        return x + font.width(text) + if (shadow) 1 else 0
    }

    fun drawString(font: Font, text: Component, x: Int, y: Int, color: Int, shadow: Boolean = true): Int {
        raw.drawString(font, text, x, y, t(color), shadow)
        return x + font.width(text) + if (shadow) 1 else 0
    }

    fun drawCenteredString(font: Font, text: String, x: Int, y: Int, color: Int) = raw.drawCenteredString(font, text, x, y, t(color))

    fun drawCenteredString(font: Font, text: Component, x: Int, y: Int, color: Int) = raw.drawCenteredString(font, text, x, y, t(color))

    fun enableScissor(x0: Int, y0: Int, x1: Int, y1: Int) = raw.enableScissor(x0, y0, x1, y1)

    fun disableScissor() = raw.disableScissor()

    fun renderOutline(x: Int, y: Int, w: Int, h: Int, color: Int) = raw.renderOutline(x, y, w, h, c(color))

    fun renderItem(stack: ItemStack, x: Int, y: Int) = raw.renderItem(stack, x, y)

    fun renderItemDecorations(font: Font, stack: ItemStack, x: Int, y: Int) = raw.renderItemDecorations(font, stack, x, y)

    fun renderTooltip(font: Font, text: Component, x: Int, y: Int) = raw.setTooltipForNextFrame(font, text, x, y)

    fun renderComponentTooltip(font: Font, lines: List<Component>, x: Int, y: Int) = raw.setComponentTooltipForNextFrame(font, lines, x, y)

    fun renderComponentHoverEffect(font: Font, style: Style?, x: Int, y: Int) = raw.renderComponentHoverEffect(font, style, x, y)

    fun blit(tex: Identifier, x: Int, y: Int, u: Int, v: Int, w: Int, h: Int) =
        raw.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u.toFloat(), v.toFloat(), w, h, 256, 256, c(-1))

    fun blit(tex: Identifier, x: Int, y: Int, z: Int, u: Float, v: Float, w: Int, h: Int, texW: Int, texH: Int) =
        raw.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, texW, texH, c(-1))

    fun blit(tex: Identifier, x: Int, y: Int, w: Int, h: Int, u: Float, v: Float, uW: Int, vH: Int, texW: Int, texH: Int) =
        raw.blit(RenderPipelines.GUI_TEXTURED, tex, x, y, u, v, w, h, uW, vH, texW, texH, c(-1))

    fun blit(x: Int, y: Int, z: Int, w: Int, h: Int, sprite: TextureAtlasSprite) = raw.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, x, y, w, h, c(-1))

    fun blitSprite(id: Identifier, x: Int, y: Int, w: Int, h: Int) = raw.blitSprite(RenderPipelines.GUI_TEXTURED, id, x, y, w, h, c(-1))
}

class Pose(private val g: GuiGraphics) {
    fun pushPose() {
        g.raw.pose().pushMatrix()
    }

    fun popPose() {
        g.raw.pose().popMatrix()
    }

    fun translate(x: Float, y: Float, z: Float) {
        g.raw.pose().translate(x, y)
        if (z > 0) g.raw.nextStratum()
    }

    fun translate(x: Double, y: Double, z: Double) = translate(x.toFloat(), y.toFloat(), z.toFloat())

    fun scale(x: Float, y: Float, z: Float) {
        g.raw.pose().scale(x, y)
    }
}
*///?} else if >=26 {
/*import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.texture.TextureAtlasSprite
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.HoverEvent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import net.minecraft.util.FormattedCharSequence
import net.minecraft.world.item.ItemStack

class GuiGraphics(val raw: GuiGraphicsExtractor) {
    private val pose = Pose(this)
    private var tint = -1

    fun pose(): Pose = pose

    fun guiWidth(): Int = raw.guiWidth()

    fun guiHeight(): Int = raw.guiHeight()

    fun flush() {}

    fun setColor(r: Float, g: Float, b: Float, a: Float) {
        tint = ARGB.colorFromFloat(a, r, g, b)
    }

    private fun c(color: Int): Int = if (tint == -1) color else ARGB.multiply(color, tint)

    // the shader color took text whose alpha was below 4 as opaque; the multiplied color must too
    private fun t(color: Int): Int = c(if (color and 0xFC000000.toInt() == 0) color or 0xFF000000.toInt() else color)

    fun fill(x0: Int, y0: Int, x1: Int, y1: Int, color: Int) = raw.fill(x0, y0, x1, y1, c(color))

    fun drawString(font: Font, text: String, x: Int, y: Int, color: Int, shadow: Boolean = true): Int {
        raw.text(font, text, x, y, t(color), shadow)
        return x + font.width(text) + if (shadow) 1 else 0
    }

    fun drawString(font: Font, text: FormattedCharSequence, x: Int, y: Int, color: Int, shadow: Boolean = true): Int {
        raw.text(font, text, x, y, t(color), shadow)
        return x + font.width(text) + if (shadow) 1 else 0
    }

    fun drawString(font: Font, text: Component, x: Int, y: Int, color: Int, shadow: Boolean = true): Int {
        raw.text(font, text, x, y, t(color), shadow)
        return x + font.width(text) + if (shadow) 1 else 0
    }

    fun drawCenteredString(font: Font, text: String, x: Int, y: Int, color: Int) = raw.centeredText(font, text, x, y, t(color))

    fun drawCenteredString(font: Font, text: Component, x: Int, y: Int, color: Int) = raw.centeredText(font, text, x, y, t(color))

    fun enableScissor(x0: Int, y0: Int, x1: Int, y1: Int) = raw.enableScissor(x0, y0, x1, y1)

    fun disableScissor() = raw.disableScissor()

    fun renderOutline(x: Int, y: Int, w: Int, h: Int, color: Int) = raw.outline(x, y, w, h, c(color))

    fun renderItem(stack: ItemStack, x: Int, y: Int) = raw.item(stack, x, y)

    fun renderItemDecorations(font: Font, stack: ItemStack, x: Int, y: Int) = raw.itemDecorations(font, stack, x, y)

    fun renderTooltip(font: Font, text: Component, x: Int, y: Int) = raw.setTooltipForNextFrame(font, text, x, y)

    fun renderComponentTooltip(font: Font, lines: List<Component>, x: Int, y: Int) = raw.setComponentTooltipForNextFrame(font, lines, x, y)

    fun renderComponentHoverEffect(font: Font, style: Style?, x: Int, y: Int) {
        (style?.hoverEvent as? HoverEvent.ShowText)?.let { renderTooltip(font, it.value(), x, y) }
    }

    fun blit(tex: Identifier, x: Int, y: Int, u: Int, v: Int, w: Int, h: Int) =
        raw.blit(GuiPipeline.TEXTURED, tex, x, y, u.toFloat(), v.toFloat(), w, h, 256, 256, c(-1))

    fun blit(tex: Identifier, x: Int, y: Int, z: Int, u: Float, v: Float, w: Int, h: Int, texW: Int, texH: Int) =
        raw.blit(GuiPipeline.TEXTURED, tex, x, y, u, v, w, h, texW, texH, c(-1))

    fun blit(tex: Identifier, x: Int, y: Int, w: Int, h: Int, u: Float, v: Float, uW: Int, vH: Int, texW: Int, texH: Int) =
        raw.blit(GuiPipeline.TEXTURED, tex, x, y, u, v, w, h, uW, vH, texW, texH, c(-1))

    fun blit(x: Int, y: Int, z: Int, w: Int, h: Int, sprite: TextureAtlasSprite) = raw.blitSprite(GuiPipeline.TEXTURED, sprite, x, y, w, h, c(-1))

    fun blitSprite(id: Identifier, x: Int, y: Int, w: Int, h: Int) = raw.blitSprite(GuiPipeline.TEXTURED, id, x, y, w, h, c(-1))
}

class Pose(private val g: GuiGraphics) {
    fun pushPose() {
        g.raw.pose().pushMatrix()
    }

    fun popPose() {
        g.raw.pose().popMatrix()
    }

    fun translate(x: Float, y: Float, z: Float) {
        g.raw.pose().translate(x, y)
        if (z > 0) g.raw.nextStratum()
    }

    fun translate(x: Double, y: Double, z: Double) = translate(x.toFloat(), y.toFloat(), z.toFloat())

    fun scale(x: Float, y: Float, z: Float) {
        g.raw.pose().scale(x, y)
    }
}
*///?}
