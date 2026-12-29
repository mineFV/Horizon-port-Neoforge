package net.minecraft.world.level.block;

/** The stand-in for the game's PlayerWallHeadBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class PlayerWallHeadBlock extends net.minecraft.world.level.block.WallSkullBlock {

    public PlayerWallHeadBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(net.minecraft.world.level.block.SkullBlock.Types.PLAYER, p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.PlayerWallHeadBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.PlayerWallHeadBlock.codec");
    }
}
