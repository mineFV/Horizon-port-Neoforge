package net.minecraft.world.level.block;

/** The stand-in for the game's HayBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class HayBlock extends net.minecraft.world.level.block.RotatedPillarBlock {

    public HayBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.AXIS, net.minecraft.core.Direction.Axis.Y));
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.HayBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("HayBlock.codec");
    }

    public void fallOn(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3, float p4) {
        if (HorizonTouch.theirs(this, p3)) {
            super.fallOn(p0, p1, p2, p3, p4);
            return;
        }
        HorizonTouch.softens(p0, p3, p4, 0.2F);
    }
}
