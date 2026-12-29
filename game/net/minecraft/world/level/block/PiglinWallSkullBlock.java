package net.minecraft.world.level.block;

/** The stand-in for the game's PiglinWallSkullBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class PiglinWallSkullBlock extends net.minecraft.world.level.block.WallSkullBlock {

    public PiglinWallSkullBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(net.minecraft.world.level.block.SkullBlock.Types.PIGLIN, p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.PiglinWallSkullBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PiglinWallSkullBlock.codec");
    }
}
