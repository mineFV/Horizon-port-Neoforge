package com.mojang.blaze3d.platform;

import java.util.HashMap;
import java.util.Map;

/** The stand-in for the game's InputConstants: the keys by their numbers (GLFW's), and which are down now (HorizonScreens). */
public class InputConstants {
    /** No key. */
    public static final Key UNKNOWN = Type.KEYSYM.getOrCreate(-1);

    public static boolean isKeyDown(long window, int key) {
        return net.minecraft.client.gui.screens.HorizonScreens.isKeyDown(key);
    }

    public enum Type {
        KEYSYM, SCANCODE, MOUSE;

        private final Map<Integer, Key> keys = new HashMap<>();

        public Key getOrCreate(int keyCode) {
            Key key = keys.get(keyCode);
            if (key == null) {
                key = new Key(this, keyCode);
                keys.put(keyCode, key);
            }
            return key;
        }
    }

    public static final class Key {
        private final Type type;
        private final int value;

        private Key(Type type, int value) {
            this.type = type;
            this.value = value;
        }

        public Type getType() {
            return type;
        }

        public int getValue() {
            return value;
        }

        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof Key key && value == key.value && type == key.type;
        }

        @Override
        public int hashCode() {
            throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.InputConstants$Key.hashCode");
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.platform.InputConstants$Key.toString");
        }
    }
}
