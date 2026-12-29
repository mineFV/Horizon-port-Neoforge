package net.minecraft.world.level.block.grower;

/** The stand-in for the game's TreeGrower, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public final class TreeGrower {
    public static final TreeGrower OAK = named("oak");
    public static final TreeGrower SPRUCE = named("spruce");
    public static final TreeGrower MANGROVE = named("mangrove");
    public static final TreeGrower AZALEA = named("azalea");
    public static final TreeGrower BIRCH = named("birch");
    public static final TreeGrower JUNGLE = named("jungle");
    public static final TreeGrower ACACIA = named("acacia");
    public static final TreeGrower CHERRY = named("cherry");
    public static final TreeGrower DARK_OAK = named("dark_oak");
    private final String name;

    /** The trees themselves are Horizon's to grow: what they are made of isn't kept. */
    public TreeGrower(String name, java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> megaTree, java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> tree, java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> flowers) {
        this.name = name;
    }

    public TreeGrower(String name, float secondaryChance, java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> megaTree, java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> secondaryMegaTree,
            java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> tree, java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> secondaryTree, java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> flowers,
            java.util.Optional<? extends net.minecraft.resources.ResourceKey<?>> secondaryFlowers) {
        this.name = name;
    }

    private static TreeGrower named(String name) {
        return new TreeGrower(name, java.util.Optional.empty(), java.util.Optional.empty(), java.util.Optional.empty());
    }
}
