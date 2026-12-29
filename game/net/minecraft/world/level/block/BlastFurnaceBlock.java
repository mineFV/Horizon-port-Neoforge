package net.minecraft.world.level.block;

/** The stand-in for the game's BlastFurnaceBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BlastFurnaceBlock extends net.minecraft.world.level.block.AbstractFurnaceBlock {

    public BlastFurnaceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT, false));
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BlastFurnaceBlock.newBlockEntity");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.BlastFurnaceBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BlastFurnaceBlock.codec");
    }

    public void animateTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        if (horizonOther()) {
            super.animateTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BlastFurnaceBlock.animateTick");
    }

    public net.minecraft.world.level.block.entity.BlockEntityTicker getTicker(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.block.entity.BlockEntityType p2) {
        if (horizonOther()) return super.getTicker(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BlastFurnaceBlock.getTicker");
    }

    protected void openContainer(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.entity.player.Player p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.BlastFurnaceBlock.openContainer");
    }
}
