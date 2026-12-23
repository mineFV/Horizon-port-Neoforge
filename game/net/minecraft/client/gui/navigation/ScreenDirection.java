package net.minecraft.client.gui.navigation;

/** The stand-in for the game's ScreenDirection: the four ways an arrow key goes (observed, ClientProbe). */
public enum ScreenDirection {
    UP, DOWN, LEFT, RIGHT;

    public ScreenAxis getAxis() {
        return this == UP || this == DOWN ? ScreenAxis.VERTICAL : ScreenAxis.HORIZONTAL;
    }

    public ScreenDirection getOpposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }

    public boolean isPositive() {
        return this == DOWN || this == RIGHT;
    }

    public boolean isAfter(int first, int second) {
        return isPositive() ? first > second : second > first;
    }

    public boolean isBefore(int first, int second) {
        return isPositive() ? first < second : second < first;
    }

    public it.unimi.dsi.fastutil.ints.IntComparator coordinateValueComparator() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.navigation.ScreenDirection.coordinateValueComparator");
    }
}
