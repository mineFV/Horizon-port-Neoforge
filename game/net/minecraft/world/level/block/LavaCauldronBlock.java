package net.minecraft.world.level.block;

/** The stand-in for the game's LavaCauldronBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class LavaCauldronBlock extends net.minecraft.world.level.block.AbstractCauldronBlock {

    public LavaCauldronBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (net.minecraft.core.cauldron.CauldronInteraction.InteractionMap) null);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.LavaCauldronBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("LavaCauldronBlock.codec");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (horizonOther()) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LavaCauldronBlock.entityInside");
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LavaCauldronBlock.getAnalogOutputSignal");
    }

    protected double getContentHeight(net.minecraft.world.level.block.state.BlockState p0) {
        return 0.9375;
    }

    public boolean isFull(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }
}
