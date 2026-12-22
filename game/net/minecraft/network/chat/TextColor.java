package net.minecraft.network.chat;

import net.minecraft.ChatFormatting;

/** The stand-in for the game's TextColor: a colour and, for a legacy one, its name (observed, `standins --horizon-src`). */
public final class TextColor {
    private final int value;
    private final String name;

    private TextColor(int value, String name) {
        this.value = value & 0xFFFFFF;
        this.name = name;
    }

    /** By ordinal, not an EnumMap: an EnumMap asks every enum there may be for its constants, a translated mod's too. */
    private static final TextColor[] LEGACY = new TextColor[ChatFormatting.values().length];

    static {
        for (ChatFormatting f : ChatFormatting.values()) if (f.isColor()) LEGACY[f.ordinal()] = new TextColor(f.getColor(), f.getName());
    }

    public int getValue() {
        return value;
    }

    public String serialize() {
        if (name != null) return name;
        char[] out = new char[7];
        out[0] = '#';
        for (int i = 0; i < 6; i++) out[6 - i] = "0123456789ABCDEF".charAt((value >> (4 * i)) & 15);
        return new String(out);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof TextColor c && value == c.value;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(value, name);
    }

    @Override
    public String toString() {
        return serialize();
    }

    public static TextColor fromLegacyFormat(ChatFormatting formatting) {
        return formatting == null ? null : LEGACY[formatting.ordinal()];
    }

    public static TextColor fromRgb(int rgb) {
        return new TextColor(rgb, null);
    }

    /** Observed (TextCodecProbe): "#" and a number of base 16 up to six digits' worth, or a legacy colour's name. */
    public static com.mojang.serialization.DataResult<TextColor> parseColor(String text) {
        if (text.startsWith("#")) {
            try {
                int rgb = Integer.parseInt(text.substring(1), 16);
                if (rgb < 0 || rgb > 0xFFFFFF) return com.mojang.serialization.DataResult.error(() -> "Color value out of range: " + text);
                return com.mojang.serialization.DataResult.success(fromRgb(rgb), com.mojang.serialization.Lifecycle.stable());
            } catch (NumberFormatException e) {
                return com.mojang.serialization.DataResult.error(() -> "Invalid color value: " + text);
            }
        }
        for (TextColor legacy : LEGACY) if (legacy != null && legacy.name.equals(text)) return com.mojang.serialization.DataResult.success(legacy, com.mojang.serialization.Lifecycle.stable());
        return com.mojang.serialization.DataResult.error(() -> "Invalid color name: " + text);
    }
}
