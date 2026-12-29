package net.minecraft.world.item.component;

/** The stand-in for the game's SuspiciousStewEffects, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public record SuspiciousStewEffects(java.util.List<SuspiciousStewEffects.Entry> effects) {
    public static final SuspiciousStewEffects EMPTY = new SuspiciousStewEffects(java.util.List.of());

    public SuspiciousStewEffects withEffectAdded(Entry entry) {
        java.util.List<Entry> all = new java.util.ArrayList<>(effects);
        all.add(entry);
        return new SuspiciousStewEffects(java.util.List.copyOf(all));
    }

    public record Entry(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int duration) {
    }
}
