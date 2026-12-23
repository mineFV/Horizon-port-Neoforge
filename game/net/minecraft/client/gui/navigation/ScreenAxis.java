package net.minecraft.client.gui.navigation;

/** The stand-in for the game's ScreenAxis: a direction's axis on the screen (observed, ClientProbe). */
public enum ScreenAxis {
    HORIZONTAL, VERTICAL;

    public ScreenAxis orthogonal() {
        return this == HORIZONTAL ? VERTICAL : HORIZONTAL;
    }

    public ScreenDirection getPositive() {
        return this == HORIZONTAL ? ScreenDirection.RIGHT : ScreenDirection.DOWN;
    }

    public ScreenDirection getNegative() {
        return this == HORIZONTAL ? ScreenDirection.LEFT : ScreenDirection.UP;
    }

    public ScreenDirection getDirection(boolean positive) {
        return positive ? getPositive() : getNegative();
    }
}
