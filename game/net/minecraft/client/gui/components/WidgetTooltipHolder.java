package net.minecraft.client.gui.components;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.MenuTooltipPositioner;

/**
 * The stand-in for the game's WidgetTooltipHolder: an element's tooltip, shown once more than its delay has gone by since the mouse
 * came over it (none: from the next frame) or, by the keyboard, the focus came to it (observed, ClientProbe). A delay isn't modelled.
 */
public class WidgetTooltipHolder {
    private Tooltip tooltip;
    private long displayStartTime;
    private boolean wasDisplayed;

    public void setDelay(java.time.Duration delay) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.WidgetTooltipHolder.setDelay");
    }

    public void set(Tooltip tooltip) {
        this.tooltip = tooltip;
    }

    public Tooltip get() {
        return tooltip;
    }

    public void refreshTooltipForNextRenderPass(boolean hovering, boolean focused, ScreenRectangle screenRectangle) {
        if (tooltip == null) {
            wasDisplayed = false;
            return;
        }
        boolean display = hovering || focused && Minecraft.getInstance().getLastInputType().isKeyboard();
        if (display != wasDisplayed) {
            if (display) displayStartTime = Util.getMillis();
            wasDisplayed = display;
        }
        if (display && Util.getMillis() - displayStartTime > 0) {
            net.minecraft.client.gui.screens.Screen screen = Minecraft.getInstance().screen;
            if (screen != null) screen.setTooltipForNextRenderPass(tooltip, positioner(screenRectangle, hovering, focused), focused);
        }
    }

    private static ClientTooltipPositioner positioner(ScreenRectangle screenRectangle, boolean hovering, boolean focused) {
        return !hovering && focused && Minecraft.getInstance().getLastInputType().isKeyboard() ? new BelowOrAboveWidgetTooltipPositioner(screenRectangle)
                : new MenuTooltipPositioner(screenRectangle);
    }

    public void updateNarration(NarrationElementOutput output) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.WidgetTooltipHolder.updateNarration");
    }
}
