package net.minecraft.client.gui.screens.inventory.tooltip;

import org.joml.Vector2i;
import org.joml.Vector2ic;

/** The stand-in for the game's DefaultTooltipPositioner: a tooltip beside the mouse (observed, ClientProbe). */
public class DefaultTooltipPositioner implements ClientTooltipPositioner {
    public static final ClientTooltipPositioner INSTANCE = new DefaultTooltipPositioner();

    private DefaultTooltipPositioner() {}

    @Override
    public Vector2ic positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight) {
        int x = mouseX + 12, y = mouseY - 12;
        if (x + tooltipWidth > screenWidth) x = Math.max(mouseX - 12 - tooltipWidth, 4);
        if (y + tooltipHeight + 3 > screenHeight) y = screenHeight - tooltipHeight - 3;
        return new Vector2i(x, y);
    }
}
