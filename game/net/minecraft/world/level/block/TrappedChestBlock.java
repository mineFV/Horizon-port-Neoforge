package net.minecraft.world.level.block;

/** The stand-in for the game's TrappedChestBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TrappedChestBlock extends net.minecraft.world.level.block.ChestBlock {

    public TrappedChestBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (java.util.function.Supplier) null);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WATERLOGGED, false));
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrappedChestBlock.newBlockEntity");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.TrappedChestBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrappedChestBlock.codec");
    }

    protected boolean isSignalSource(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    protected int getSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        return 0;
    }

    protected int getDirectSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.core.Direction p3) {
        return 0;
    }

    protected net.minecraft.stats.Stat<net.minecraft.resources.ResourceLocation> getOpenChestStat() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.TrappedChestBlock.getOpenChestStat");
    }
}
