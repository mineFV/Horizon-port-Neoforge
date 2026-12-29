package net.minecraft.world.level.block;

/** The stand-in for the game's DirectionalBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class DirectionalBlock extends net.minecraft.world.level.block.Block {
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty FACING = net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING;

    protected DirectionalBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.DirectionalBlock> codec();
}
