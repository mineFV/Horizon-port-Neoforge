package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Vector2i;
import org.joml.Vector2ic;

/** The stand-in for the game's BelowOrAboveWidgetTooltipPositioner: a tooltip under an element, or over it without the room (observed, ClientProbe). */
public class BelowOrAboveWidgetTooltipPositioner implements ClientTooltipPositioner {
    private final ScreenRectangle screenRectangle;

    public BelowOrAboveWidgetTooltipPositioner(ScreenRectangle screenRectangle) {
        this.screenRectangle = screenRectangle;
    }

    @Override
    public Vector2ic positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight) {
        int x = screenRectangle.left() + 3, y = screenRectangle.bottom() + 4;
        if (y + tooltipHeight + 3 > screenHeight) y = screenRectangle.top() - tooltipHeight - 4;
        if (x + tooltipWidth > screenWidth) x = Math.max(screenRectangle.right() - tooltipWidth - 3, 4);
        return new Vector2i(x, y);
    }
}
