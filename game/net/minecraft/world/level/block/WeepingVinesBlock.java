package net.minecraft.world.level.block;

/** The stand-in for the game's WeepingVinesBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WeepingVinesBlock extends net.minecraft.world.level.block.GrowingPlantHeadBlock {

    public WeepingVinesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (net.minecraft.core.Direction) null, (net.minecraft.world.phys.shapes.VoxelShape) null, false, 0.0);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WeepingVinesBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeepingVinesBlock.codec");
    }

    protected boolean canGrowInto(net.minecraft.world.level.block.state.BlockState p0) {
        return false;
    }

    protected net.minecraft.world.level.block.Block getBodyBlock() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeepingVinesBlock.getBodyBlock");
    }

    protected int getBlocksToGrowWhenBonemealed(net.minecraft.util.RandomSource p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeepingVinesBlock.getBlocksToGrowWhenBonemealed");
    }
}
