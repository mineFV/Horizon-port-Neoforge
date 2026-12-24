package net.minecraft.world.level.levelgen.placement;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record PlacedFeature(net.minecraft.core.Holder feature, java.util.List placement) {
    public PlacedFeature {
        if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.placement.PlacedFeature.<init>");
    }
    public boolean placeWithContext(net.minecraft.world.level.levelgen.placement.PlacementContext p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.levelgen.placement.PlacedFeature.placeWithContext");
    }
}
