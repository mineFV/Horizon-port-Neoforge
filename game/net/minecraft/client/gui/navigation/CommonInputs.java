package net.minecraft.client.gui.navigation;

/** The stand-in for the game's CommonInputs: the keys that press the focused button (GLFW's: space, Enter, the numeric pad's Enter; observed, ClientProbe). */
public class CommonInputs {
    public static boolean selected(int keyCode) {
        return keyCode == 257 || keyCode == 32 || keyCode == 335;
    }
}
