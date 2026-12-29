package net.minecraft.world.level.block;

/** The stand-in for the game's WeepingVinesPlantBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WeepingVinesPlantBlock extends net.minecraft.world.level.block.GrowingPlantBodyBlock {

    public WeepingVinesPlantBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (net.minecraft.core.Direction) null, (net.minecraft.world.phys.shapes.VoxelShape) null, false);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WeepingVinesPlantBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeepingVinesPlantBlock.codec");
    }

    protected net.minecraft.world.level.block.GrowingPlantHeadBlock getHeadBlock() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WeepingVinesPlantBlock.getHeadBlock");
    }
}
