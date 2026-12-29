package net.minecraft.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** The stand-in for the game's AbstractButton: a button drawn as the game's, pressed by a click, Enter or the space bar (after Horizon's screen_draw.rs, `button`; observed: probe/client/WidgetProbe). */
public abstract class AbstractButton extends AbstractWidget {
    protected static final int TEXT_MARGIN = 2;
    protected static final WidgetSprites SPRITES = new WidgetSprites(ResourceLocation.withDefaultNamespace("widget/button"), ResourceLocation.withDefaultNamespace("widget/button_disabled"),
            ResourceLocation.withDefaultNamespace("widget/button_highlighted"));

    public AbstractButton(int x, int y, int width, int height, Component message) {
        super(x, y, width, height, message);
    }

    public abstract void onPress();

    @Override
    protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, alpha);
        RenderSystem.enableBlend();
        RenderSystem.enableDepthTest();
        guiGraphics.blitSprite(SPRITES.get(active, isHoveredOrFocused()), getX(), getY(), getWidth(), getHeight());
        guiGraphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        renderString(guiGraphics, Minecraft.getInstance().font, getFGColor() | Mth.ceil(alpha * 255.0F) << 24);
    }

    public void renderString(GuiGraphics guiGraphics, Font font, int color) {
        renderScrollingString(guiGraphics, font, TEXT_MARGIN, color);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        onPress();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!active || !visible || !CommonInputs.selected(keyCode)) return false;
        playDownSound(Minecraft.getInstance().getSoundManager());
        onPress();
        return true;
    }
}
