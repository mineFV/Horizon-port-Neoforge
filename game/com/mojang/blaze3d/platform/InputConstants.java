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

    /** The key pressed: by its number, or by its place when it has none. */
    public static Key getKey(int keyCode, int scanCode) {
        return keyCode == -1 ? Type.SCANCODE.getOrCreate(scanCode) : Type.KEYSYM.getOrCreate(keyCode);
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

        /** What the game calls it ("key.keyboard.n"), Horizon's table of them (observed for each kind: essais' explore Keys). */
        public String getName() {
            if (type == Type.SCANCODE) return "scancode." + value;
            if (type == Type.MOUSE) return "key.mouse." + (value == 0 ? "left" : value == 1 ? "right" : value == 2 ? "middle" : String.valueOf(value + 1));
            if (value == -1) return "key.keyboard.unknown";
            String name = net.minecraft.world.level.HorizonAsk.ask("keyname " + value);
            if (name == null) throw new IllegalStateException("no client says what the key " + value + " is called");
            return name;
        }

        /** As the player reads it: a mouse's button and a key without a sign by their words, the others by their sign. */
        public net.minecraft.network.chat.Component getDisplayName() {
            if (type == Type.MOUSE) return value < 3 ? net.minecraft.network.chat.Component.translatable(getName()) : net.minecraft.network.chat.Component.translatable("key.mouse", value + 1);
            if (type == Type.SCANCODE) throw net.minecraft.HorizonRefused.of("what the player reads for a key's place");
            String name = getName(), sign = value == -1 ? null : net.minecraft.world.level.HorizonAsk.ask("keysign " + value);
            return sign == null || sign.isEmpty() ? net.minecraft.network.chat.Component.translatable(name) : net.minecraft.network.chat.Component.literal(sign);
        }

        @Override
        public boolean equals(Object other) {
            return this == other || other instanceof Key key && value == key.value && type == key.type;
        }

        @Override
        public int hashCode() {
            return 31 * type.ordinal() + value;
        }

        @Override
        public String toString() {
            return getName();
        }
    }
}
