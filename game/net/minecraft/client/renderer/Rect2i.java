package net.minecraft.client.renderer;

/** The stand-in for the game's Rect2i: a rectangle of whole numbers (observed, ClientProbe: its right and bottom edges are in it). */
public class Rect2i {
    private int xPos;
    private int yPos;
    private int width;
    private int height;

    public Rect2i(int xPos, int yPos, int width, int height) {
        this.xPos = xPos;
        this.yPos = yPos;
        this.width = width;
        this.height = height;
    }

    /** What of it the other one covers: this one is cut to it, and given. */
    public Rect2i intersect(Rect2i other) {
        int left = Math.max(xPos, other.xPos), top = Math.max(yPos, other.yPos);
        int right = Math.min(xPos + width, other.xPos + other.width), bottom = Math.min(yPos + height, other.yPos + other.height);
        this.xPos = left;
        this.yPos = top;
        this.width = Math.max(right - left, 0);
        this.height = Math.max(bottom - top, 0);
        return this;
    }

    public int getX() {
        return xPos;
    }

    public int getY() {
        return yPos;
    }

    public void setX(int x) {
        this.xPos = x;
    }

    public void setY(int y) {
        this.yPos = y;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setPosition(int x, int y) {
        this.xPos = x;
        this.yPos = y;
    }

    public boolean contains(int x, int y) {
        return x >= xPos && x <= xPos + width && y >= yPos && y <= yPos + height;
    }
}
