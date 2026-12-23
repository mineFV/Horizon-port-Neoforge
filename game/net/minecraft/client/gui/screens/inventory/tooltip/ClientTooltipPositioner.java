package net.minecraft.client.gui.screens.inventory.tooltip;

/** The stand-in for the game's ClientTooltipPositioner: where a tooltip goes. */
public interface ClientTooltipPositioner {
    org.joml.Vector2ic positionTooltip(int screenWidth, int screenHeight, int mouseX, int mouseY, int tooltipWidth, int tooltipHeight);
}
