package net.minecraft.world.entity.ai.attributes;

import java.text.DecimalFormat;

/** Not the game's: the way the numbers of a change of an attribute are written: two decimals at the most, none where they are zero. */
public final class HorizonAttributeText {
    private HorizonAttributeText() {}

    public static DecimalFormat format() {
        return new DecimalFormat("#.##", java.text.DecimalFormatSymbols.getInstance(java.util.Locale.ROOT));
    }
}
