package org.lwjgl.glfw;

import java.util.HashSet;
import java.util.Set;

/** The client probe's keyboard: the keys it holds down, there being no window. */
public final class GLFW {
    private GLFW() {}

    public static final Set<Integer> DOWN = new HashSet<>();

    public static int glfwGetKey(long window, int key) {
        return DOWN.contains(key) ? 1 : 0;
    }
}
