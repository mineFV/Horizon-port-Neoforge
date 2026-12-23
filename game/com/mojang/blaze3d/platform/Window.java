package com.mojang.blaze3d.platform;

/** The stand-in for the game's Window: its size in the interface's pixels, as Horizon's client says it for each frame (HorizonScreens). */
public final class Window implements AutoCloseable {
    private final int width;
    private final int height;

    /** Not the game's: a window of that size, in the interface's pixels. */
    public Window(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getGuiScaledWidth() {
        return width;
    }

    public int getGuiScaledHeight() {
        return height;
    }

    /** GLFW's handle, which only InputConstants.isKeyDown is given here. */
    public long getWindow() {
        return 0L;
    }

    @Override
    public void close() {}
}
