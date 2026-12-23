package net.minecraft.client.gui.navigation;

/** The stand-in for the game's ScreenPosition: a point of the screen (observed, ClientProbe). */
public record ScreenPosition(int x, int y) {
    public static ScreenPosition of(ScreenAxis axis, int primary, int secondary) {
        return axis == ScreenAxis.HORIZONTAL ? new ScreenPosition(primary, secondary) : new ScreenPosition(secondary, primary);
    }

    public ScreenPosition step(ScreenDirection direction) {
        return switch (direction) {
            case UP -> new ScreenPosition(x, y - 1);
            case DOWN -> new ScreenPosition(x, y + 1);
            case LEFT -> new ScreenPosition(x - 1, y);
            case RIGHT -> new ScreenPosition(x + 1, y);
        };
    }

    public int getCoordinate(ScreenAxis axis) {
        return axis == ScreenAxis.HORIZONTAL ? x : y;
    }
}
