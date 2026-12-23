package net.minecraft.client.gui.navigation;

/** The stand-in for the game's ScreenRectangle: a part of the screen (observed, ClientProbe). */
public record ScreenRectangle(ScreenPosition position, int width, int height) {
    private static final ScreenRectangle EMPTY = new ScreenRectangle(0, 0, 0, 0);

    public ScreenRectangle(int x, int y, int width, int height) {
        this(new ScreenPosition(x, y), width, height);
    }

    public static ScreenRectangle empty() {
        return EMPTY;
    }

    public static ScreenRectangle of(ScreenAxis axis, int primary, int secondary, int primaryLength, int secondaryLength) {
        return axis == ScreenAxis.HORIZONTAL ? new ScreenRectangle(primary, secondary, primaryLength, secondaryLength) : new ScreenRectangle(secondary, primary, secondaryLength, primaryLength);
    }

    public ScreenRectangle step(ScreenDirection direction) {
        return new ScreenRectangle(position.step(direction), width, height);
    }

    public int getLength(ScreenAxis axis) {
        return axis == ScreenAxis.HORIZONTAL ? width : height;
    }

    public int getBoundInDirection(ScreenDirection direction) {
        ScreenAxis axis = direction.getAxis();
        return direction.isPositive() ? position.getCoordinate(axis) + getLength(axis) - 1 : position.getCoordinate(axis);
    }

    public ScreenRectangle getBorder(ScreenDirection direction) {
        int at = getBoundInDirection(direction);
        ScreenAxis across = direction.getAxis().orthogonal();
        return of(direction.getAxis(), at, getBoundInDirection(across.getNegative()), 1, getLength(across)).step(direction);
    }

    public boolean overlaps(ScreenRectangle other) {
        return overlapsInAxis(other, ScreenAxis.HORIZONTAL) && overlapsInAxis(other, ScreenAxis.VERTICAL);
    }

    public boolean overlapsInAxis(ScreenRectangle other, ScreenAxis axis) {
        int first = getBoundInDirection(axis.getNegative()), last = getBoundInDirection(axis.getPositive());
        int otherFirst = other.getBoundInDirection(axis.getNegative()), otherLast = other.getBoundInDirection(axis.getPositive());
        return Math.max(first, otherFirst) <= Math.min(last, otherLast);
    }

    public int getCenterInAxis(ScreenAxis axis) {
        return (getBoundInDirection(axis.getPositive()) + getBoundInDirection(axis.getNegative())) / 2;
    }

    public ScreenRectangle intersection(ScreenRectangle other) {
        int left = Math.max(left(), other.left()), top = Math.max(top(), other.top());
        int right = Math.min(right(), other.right()), bottom = Math.min(bottom(), other.bottom());
        return left < right && top < bottom ? new ScreenRectangle(left, top, right - left, bottom - top) : null;
    }

    public int top() {
        return position.y();
    }

    public int bottom() {
        return position.y() + height;
    }

    public int left() {
        return position.x();
    }

    public int right() {
        return position.x() + width;
    }

    public boolean containsPoint(int x, int y) {
        return x >= left() && x < right() && y >= top() && y < bottom();
    }
}
