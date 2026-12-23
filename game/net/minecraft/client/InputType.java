package net.minecraft.client;

/** The stand-in for the game's InputType: what the player used last (observed, ClientProbe). */
public enum InputType {
    NONE, MOUSE, KEYBOARD_ARROW, KEYBOARD_TAB;

    public boolean isMouse() {
        return this == MOUSE;
    }

    public boolean isKeyboard() {
        return this == KEYBOARD_ARROW || this == KEYBOARD_TAB;
    }
}
