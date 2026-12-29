package net.minecraft.world.level.block;

/** The stand-in for the game's CaveVines, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py). */
public interface CaveVines {
    static net.minecraft.world.InteractionResult use(net.minecraft.world.entity.Entity p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVines.use");
    }

    static java.util.function.ToIntFunction<net.minecraft.world.level.block.state.BlockState> emission(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVines.emission");
    }

    static boolean hasGlowBerries(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVines.hasGlowBerries");
    }
}
