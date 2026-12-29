package net.minecraft.world.entity;

import net.minecraft.world.item.ItemStack;

/** The stand-in for the game's Crackiness: how cracked a golem or a wolf's armour looks, by what is left of it (observed: LoadingProbe). */
public class Crackiness {
    public static final Crackiness GOLEM = new Crackiness(0.75F, 0.5F, 0.25F), WOLF_ARMOR = new Crackiness(0.95F, 0.69F, 0.32F);

    private final float low;
    private final float medium;
    private final float high;

    private Crackiness(float low, float medium, float high) {
        this.low = low;
        this.medium = medium;
        this.high = high;
    }

    public Level byFraction(float fraction) {
        return fraction < high ? Level.HIGH : fraction < medium ? Level.MEDIUM : fraction < low ? Level.LOW : Level.NONE;
    }

    public Level byDamage(ItemStack stack) {
        return stack.isDamageableItem() ? byDamage(stack.getDamageValue(), stack.getMaxDamage()) : Level.NONE;
    }

    public Level byDamage(int damage, int durability) {
        return byFraction((float) (durability - damage) / (float) durability);
    }

    /** The stand-in for Crackiness.Level. */
    public enum Level {
        NONE, LOW, MEDIUM, HIGH;
    }
}
