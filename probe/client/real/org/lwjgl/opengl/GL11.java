package org.lwjgl.opengl;

/** The client probe's OpenGL: the switches a screen turns do nothing, there being no window. */
public final class GL11 {
    private GL11() {}

    public static void glEnable(int cap) {}

    public static void glDisable(int cap) {}

    public static void glScissor(int x, int y, int width, int height) {}
}
