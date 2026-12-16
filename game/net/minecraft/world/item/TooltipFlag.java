package net.minecraft.world.item;

/**
 * The stand-in for TooltipFlag: whether a tooltip is the advanced one (F3+H) and a creative tab's own. NORMAL is
 * neither, ADVANCED the first; Default's members are a record's (observed, `standins --horizon-src`: TooltipProbe).
 */
public interface TooltipFlag extends net.neoforged.neoforge.common.extensions.TooltipFlagExtension {
    Default NORMAL = new Default(false, false);
    Default ADVANCED = new Default(true, false);

    boolean isAdvanced();

    boolean isCreative();

    /** The stand-in for TooltipFlag.Default. */
    record Default(boolean advanced, boolean creative) implements TooltipFlag {
        @Override
        public boolean isAdvanced() {
            return advanced;
        }

        @Override
        public boolean isCreative() {
            return creative;
        }

        /** Observed: the same, a creative tab's. */
        public Default asCreative() {
            return new Default(advanced, true);
        }
    }
}
