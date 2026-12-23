package net.minecraft.world.item;

/**
 * Not the game's: what a mod's item leaves to the class of the game's it is of (a bow let go: BowItem.releaseUsing), which Horizon does itself once
 * the mod's Java has had its say. Horizon asks before it does it (HorizonBridge); any other asking is refused.
 */
public final class HorizonItems {
    private HorizonItems() {}

    private static boolean asked, left;

    /** Horizon asks. */
    public static void ask() {
        asked = true;
        left = false;
    }

    /** It has its answer: whether it goes on to the game's own. */
    public static boolean answered() {
        asked = false;
        return left;
    }

    public static void own(String what) {
        if (!asked) throw new UnsupportedOperationException(what + " is the game's own, Horizon's to do (horizon-port-neoforge)");
        left = true;
    }
}
