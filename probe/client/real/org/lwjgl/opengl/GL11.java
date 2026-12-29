package org.lwjgl.opengl;

/** The client probe's OpenGL: the switches a screen turns do nothing, there being no window. */
public class GL11 {
    protected GL11() {}

    public static void glEnable(int cap) {}

    public static void glDisable(int cap) {}

    public static void glScissor(int x, int y, int width, int height) {}
}
