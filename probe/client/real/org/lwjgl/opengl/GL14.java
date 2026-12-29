package org.lwjgl.opengl;

/** The client probe's OpenGL 1.4: how what is drawn is laid over what is there, which nothing here draws. */
public class GL14 extends GL11 {
    protected GL14() {}

    public static void glBlendFuncSeparate(int colors, int over, int alphas, int alphasOver) {}
}
