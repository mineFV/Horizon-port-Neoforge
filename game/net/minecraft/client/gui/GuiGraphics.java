package net.minecraft.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.IGuiGraphicsExtension;
import org.joml.Vector2ic;

/**
 * The stand-in for the game's GuiGraphics: what each of its calls draws (the rectangles, the parts of textures, the letters' places
 * and colours, the clips), observed call by call on the game's own (ClientProbe), written down for Horizon to draw (HorizonDrawing).
 */
public class GuiGraphics implements IGuiGraphicsExtension {
    public static final float MAX_GUI_Z = 10000.0F;
    public static final float MIN_GUI_Z = -10000.0F;

    private final Minecraft minecraft;
    private final PoseStack pose = new PoseStack();
    private final MultiBufferSource.BufferSource bufferSource;
    private final List<ScreenRectangle> scissors = new ArrayList<>();

    public GuiGraphics(Minecraft minecraft, MultiBufferSource.BufferSource bufferSource) {
        this.minecraft = minecraft;
        this.bufferSource = bufferSource;
    }

    /** What it draws is drawn at once, in its order: as written down. */
    public void drawManaged(Runnable runnable) {
        runnable.run();
    }

    public int guiWidth() {
        return minecraft.getWindow().getGuiScaledWidth();
    }

    public int guiHeight() {
        return minecraft.getWindow().getGuiScaledHeight();
    }

    public PoseStack pose() {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return bufferSource;
    }

    public void flush() {
        bufferSource.endBatch();
    }

    public void hLine(int minX, int maxX, int y, int color) {
        hLine(RenderType.gui(), minX, maxX, y, color);
    }

    public void hLine(RenderType renderType, int minX, int maxX, int y, int color) {
        fill(renderType, Math.min(minX, maxX), y, Math.max(minX, maxX) + 1, y + 1, color);
    }

    public void vLine(int x, int minY, int maxY, int color) {
        vLine(RenderType.gui(), x, minY, maxY, color);
    }

    public void vLine(RenderType renderType, int x, int minY, int maxY, int color) {
        fill(renderType, x, Math.min(minY, maxY) + 1, x + 1, Math.max(minY, maxY), color);
    }

    public void enableScissor(int minX, int minY, int maxX, int maxY) {
        ScreenRectangle clip = new ScreenRectangle(minX, minY, maxX - minX, maxY - minY);
        if (!scissors.isEmpty()) {
            ScreenRectangle inside = scissors.get(scissors.size() - 1).intersection(clip);
            clip = inside == null ? ScreenRectangle.empty() : inside;
        }
        scissors.add(clip);
        HorizonDrawing.mark(HorizonDrawing.CLIP, clip.left(), clip.top(), clip.right(), clip.bottom());
    }

    public void disableScissor() {
        if (scissors.isEmpty()) throw new IllegalStateException("Scissor stack underflow");
        scissors.remove(scissors.size() - 1);
        HorizonDrawing.mark(HorizonDrawing.UNCLIP);
    }

    public boolean containsPointInScissor(int x, int y) {
        return scissors.isEmpty() || scissors.get(scissors.size() - 1).containsPoint(x, y);
    }

    public void setColor(float red, float green, float blue, float alpha) {
        RenderSystem.setShaderColor(red, green, blue, alpha);
    }

    public void fill(int minX, int minY, int maxX, int maxY, int color) {
        fill(minX, minY, maxX, maxY, 0, color);
    }

    public void fill(int minX, int minY, int maxX, int maxY, int z, int color) {
        fill(RenderType.gui(), minX, minY, maxX, maxY, z, color);
    }

    public void fill(RenderType renderType, int minX, int minY, int maxX, int maxY, int color) {
        fill(renderType, minX, minY, maxX, maxY, 0, color);
    }

    public void fill(RenderType renderType, int minX, int minY, int maxX, int maxY, int z, int color) {
        HorizonDrawing.fill(pose.last().pose(), Math.min(minX, maxX), Math.min(minY, maxY), Math.max(minX, maxX), Math.max(minY, maxY), z, color, color, HorizonDrawing.over(renderType));
    }

    public void fillGradient(int x1, int y1, int x2, int y2, int colorFrom, int colorTo) {
        fillGradient(x1, y1, x2, y2, 0, colorFrom, colorTo);
    }

    public void fillGradient(int x1, int y1, int x2, int y2, int z, int colorFrom, int colorTo) {
        fillGradient(RenderType.gui(), x1, y1, x2, y2, colorFrom, colorTo, z);
    }

    public void fillGradient(RenderType renderType, int x1, int y1, int x2, int y2, int colorFrom, int colorTo, int z) {
        HorizonDrawing.fill(pose.last().pose(), x1, y1, x2, y2, z, colorFrom, colorTo, HorizonDrawing.over(renderType));
    }

    public void renderOutline(int x, int y, int width, int height, int color) {
        fill(x, y, x + width, y + 1, color);
        fill(x, y + height - 1, x + width, y + height, color);
        fill(x, y + 1, x + 1, y + height - 1, color);
        fill(x + width - 1, y + 1, x + width, y + height - 1, color);
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color);
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color) {
        drawCenteredString(font, text.getVisualOrderText(), x, y, color);
    }

    public void drawCenteredString(Font font, FormattedCharSequence text, int x, int y, int color) {
        drawString(font, text, x - font.width(text) / 2, y, color);
    }

    public int drawString(Font font, String text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, String text, int x, int y, int color, boolean dropShadow) {
        return drawString(font, text, (float) x, (float) y, color, dropShadow);
    }

    public int drawString(Font font, String text, float x, float y, int color, boolean dropShadow) {
        if (text == null) return 0;
        return font.drawInBatch(text, x, y, color, dropShadow, pose.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, 15728880, font.isBidirectional());
    }

    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean dropShadow) {
        return drawString(font, text, (float) x, (float) y, color, dropShadow);
    }

    public int drawString(Font font, FormattedCharSequence text, float x, float y, int color, boolean dropShadow) {
        return font.drawInBatch(text, x, y, color, dropShadow, pose.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, 15728880);
    }

    public int drawString(Font font, Component text, int x, int y, int color) {
        return drawString(font, text, x, y, color, true);
    }

    public int drawString(Font font, Component text, int x, int y, int color, boolean dropShadow) {
        return drawString(font, text.getVisualOrderText(), x, y, color, dropShadow);
    }

    public void drawWordWrap(Font font, FormattedText text, int x, int y, int lineWidth, int color) {
        for (FormattedCharSequence line : font.split(text, lineWidth)) {
            drawString(font, line, x, y, color, false);
            y += 9;
        }
    }

    public void blit(int x, int y, int blitOffset, int width, int height, TextureAtlasSprite sprite) {
        HorizonDrawing.blit(sprite.atlasLocation(), pose.last().pose(), x, y, x + width, y + height, blitOffset, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(), -1);
    }

    /** As blit(x, y, blitOffset, width, height, sprite), every colour multiplied. */
    public void blit(int x, int y, int blitOffset, int width, int height, TextureAtlasSprite sprite, float red, float green, float blue, float alpha) {
        HorizonDrawing.blit(sprite.atlasLocation(), pose.last().pose(), x, y, x + width, y + height, blitOffset, sprite.getU0(), sprite.getV0(), sprite.getU1(), sprite.getV1(),
                Math.round(alpha * 255.0F) << 24 | Math.round(red * 255.0F) << 16 | Math.round(green * 255.0F) << 8 | Math.round(blue * 255.0F));
    }

    public void blitSprite(ResourceLocation sprite, int x, int y, int width, int height) {
        blitSprite(sprite, x, y, 0, width, height);
    }

    public void blitSprite(ResourceLocation sprite, int x, int y, int blitOffset, int width, int height) {
        HorizonDrawing.draw(HorizonDrawing.SPRITE, sprite.toString(), null, pose.last().pose(), new float[] {x, y, x + width, y + height, blitOffset}, HorizonDrawing.tint(-1));
    }

    public void blitSprite(ResourceLocation sprite, int textureWidth, int textureHeight, int uPosition, int vPosition, int x, int y, int uWidth, int vHeight) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.GuiGraphics.blitSprite, a part of a sprite");
    }

    public void blitSprite(ResourceLocation sprite, int textureWidth, int textureHeight, int uPosition, int vPosition, int x, int y, int blitOffset, int uWidth, int vHeight) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.GuiGraphics.blitSprite, a part of a sprite");
    }

    public void blit(ResourceLocation atlasLocation, int x, int y, int uOffset, int vOffset, int uWidth, int vHeight) {
        blit(atlasLocation, x, y, 0, (float) uOffset, (float) vOffset, uWidth, vHeight, 256, 256);
    }

    public void blit(ResourceLocation atlasLocation, int x, int y, int blitOffset, float uOffset, float vOffset, int uWidth, int vHeight, int textureWidth, int textureHeight) {
        blit(atlasLocation, x, x + uWidth, y, y + vHeight, blitOffset, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
    }

    public void blit(ResourceLocation atlasLocation, int x, int y, int width, int height, float uOffset, float vOffset, int uWidth, int vHeight, int textureWidth, int textureHeight) {
        blit(atlasLocation, x, x + width, y, y + height, 0, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
    }

    public void blit(ResourceLocation atlasLocation, int x, int y, float uOffset, float vOffset, int width, int height, int textureWidth, int textureHeight) {
        blit(atlasLocation, x, y, width, height, uOffset, vOffset, width, height, textureWidth, textureHeight);
    }

    void blit(ResourceLocation atlasLocation, int x1, int x2, int y1, int y2, int blitOffset, int uWidth, int vHeight, float uOffset, float vOffset, int textureWidth, int textureHeight) {
        HorizonDrawing.blit(atlasLocation, pose.last().pose(), x1, y1, x2, y2, blitOffset, (uOffset + 0.0F) / textureWidth, (vOffset + 0.0F) / textureHeight, (uOffset + uWidth) / textureWidth,
                (vOffset + vHeight) / textureHeight, -1);
    }

    public void renderItem(ItemStack stack, int x, int y) {
        item(stack, x, y, 1, null);
    }

    public void renderItem(ItemStack stack, int x, int y, int seed) {
        item(stack, x, y, 1, null);
    }

    public void renderItem(ItemStack stack, int x, int y, int seed, int guiOffset) {
        item(stack, x, y, 1, null);
    }

    public void renderFakeItem(ItemStack stack, int x, int y) {
        item(stack, x, y, 1, null);
    }

    public void renderFakeItem(ItemStack stack, int x, int y, int seed) {
        item(stack, x, y, 1, null);
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y) {
        renderItemDecorations(font, stack, x, y, null);
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y, String text) {
        item(stack, x, y, 2, text);
    }

    /** A stack as Horizon draws one: its icon, or what is over it (its count or the text given, its bar). */
    private void item(ItemStack stack, int x, int y, int what, String text) {
        if (stack.isEmpty()) return;
        HorizonDrawing.draw(HorizonDrawing.ITEM, text, stack.save(net.minecraft.core.HorizonAccess.INSTANCE), pose.last().pose(), new float[] {x, y}, what);
    }

    public void renderTooltip(Font font, ItemStack stack, int mouseX, int mouseY) {
        renderTooltip(font, net.minecraft.client.gui.screens.Screen.getTooltipFromItem(net.minecraft.client.Minecraft.getInstance(), stack), stack.getTooltipImage(), stack, mouseX, mouseY);
    }

    public void renderTooltip(Font font, List<Component> tooltipLines, Optional<TooltipComponent> visualTooltipComponent, ItemStack stack, int mouseX, int mouseY) {
        renderTooltip(font, tooltipLines, visualTooltipComponent, mouseX, mouseY);
    }

    public void renderTooltip(Font font, List<Component> tooltipLines, Optional<TooltipComponent> visualTooltipComponent, int mouseX, int mouseY) {
        // The picture isn't modelled: the lines are drawn all the same.
        visualTooltipComponent.ifPresent(image -> HorizonDrawing.unseen("a picture in a tooltip, " + image.getClass().getName()));
        renderComponentTooltip(font, tooltipLines, mouseX, mouseY);
    }

    public void renderTooltip(Font font, Component text, int mouseX, int mouseY) {
        renderTooltip(font, List.of(text.getVisualOrderText()), mouseX, mouseY);
    }

    public void renderComponentTooltip(Font font, List<Component> tooltipLines, int mouseX, int mouseY) {
        List<FormattedCharSequence> lines = new ArrayList<>();
        for (Component line : tooltipLines) lines.add(line.getVisualOrderText());
        renderTooltip(font, lines, mouseX, mouseY);
    }

    public void renderTooltip(Font font, List<? extends FormattedCharSequence> tooltipLines, int mouseX, int mouseY) {
        renderTooltip(font, new ArrayList<>(tooltipLines), DefaultTooltipPositioner.INSTANCE, mouseX, mouseY);
    }

    /** Its place: where the positioner puts a box as wide as its longest line and as high as its lines (10 pixels each, 2 more after the first when there are others; one alone 8). */
    public void renderTooltip(Font font, List<FormattedCharSequence> tooltipLines, ClientTooltipPositioner tooltipPositioner, int mouseX, int mouseY) {
        if (tooltipLines.isEmpty()) return;
        int width = 0, height = tooltipLines.size() == 1 ? -2 : 0;
        StringBuilder lines = new StringBuilder();
        for (FormattedCharSequence line : tooltipLines) {
            width = Math.max(width, font.width(line));
            height += 10;
            if (lines.length() > 0) lines.append('\n');
            lines.append(((HorizonLine) line).json());
        }
        Vector2ic at = tooltipPositioner.positionTooltip(guiWidth(), guiHeight(), mouseX, mouseY, width, height);
        HorizonDrawing.draw(HorizonDrawing.TOOLTIP, lines.toString(), null, pose.last().pose(), new float[] {at.x(), at.y()}, width, height);
    }
}
