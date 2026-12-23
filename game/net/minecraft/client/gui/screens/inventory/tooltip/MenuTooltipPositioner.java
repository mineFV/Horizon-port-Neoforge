package net.minecraft.client.gui.screens.inventory.tooltip;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.joml.Vector2i;
import org.joml.Vector2ic;

/**
 * The stand-in for the game's MenuTooltipPositioner: a tooltip under an element, or over it without the room, that follows the mouse
 * from 3 pixels over its edge to 5 past it as the mouse goes across it (observed, ClientProbe: fitted on every place of the mouse
 * over elements of 1 to 60 pixels).
 */
public class MenuTooltipPositioner implements ClientTooltipPositioner {
    private static final int MARGIN = 5;
    private static final int MOUSE_OFFSET_X = 12;
    public static final int MAX_OVERLAP_WITH_WIDGET = 3;
    public static final int MAX_DISTANCE_TO_WIDGET = 5;

    private final ScreenRectangle screenRectangle;

    public MenuTooltipPositioner(ScreenRectangle screenRectangle) {
        this.screenRectangle = screenRectangle;
    }

    @Override
    public Vector2ic positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight) {
        int x = mouseX + MOUSE_OFFSET_X;
        if (x + tooltipWidth > screenWidth - MARGIN) x = Math.max(mouseX - MOUSE_OFFSET_X - tooltipWidth, 9);
        int from = mouseY + MAX_OVERLAP_WITH_WIDGET, height = screenRectangle.height();
        if (screenRectangle.bottom() + height + tooltipHeight + 10 < screenHeight) return new Vector2i(x, from + getOffset(from - screenRectangle.top(), height, height - MAX_OVERLAP_WITH_WIDGET, MAX_DISTANCE_TO_WIDGET));
        return new Vector2i(x, from - tooltipHeight - getOffset(from - screenRectangle.bottom(), height, height + MAX_OVERLAP_WITH_WIDGET, 11));
    }

    /** How far from the mouse: `edge` at the edge the distance is taken from, `far` a height of the element's away and further. */
    private static int getOffset(int distance, int height, int edge, int far) {
        float part = Math.min(Math.abs((float) distance) / height, 1.0F);
        return Math.round(edge + part * (far - edge));
    }
}
