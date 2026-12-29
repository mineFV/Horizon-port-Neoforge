package net.minecraft.world.level.block;

/** The stand-in for the game's CaveVinesBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CaveVinesBlock extends net.minecraft.world.level.block.GrowingPlantHeadBlock implements net.minecraft.world.level.block.BonemealableBlock, net.minecraft.world.level.block.CaveVines {

    public CaveVinesBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (net.minecraft.core.Direction) null, (net.minecraft.world.phys.shapes.VoxelShape) null, false, 0.0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES, false));
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        super.createBlockStateDefinition(p0);
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.BERRIES);
    }

    public boolean isValidBonemealTarget(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.isValidBonemealTarget");
    }

    public boolean isBonemealSuccess(net.minecraft.world.level.Level p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.isBonemealSuccess");
    }

    public void performBonemeal(net.minecraft.server.level.ServerLevel p0, net.minecraft.util.RandomSource p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.performBonemeal");
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.CaveVinesBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.codec");
    }

    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        if (horizonOther()) return super.getCloneItemStack(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.getCloneItemStack");
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.useWithoutItem");
    }

    protected boolean canGrowInto(net.minecraft.world.level.block.state.BlockState p0) {
        return false;
    }

    protected net.minecraft.world.level.block.Block getBodyBlock() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.getBodyBlock");
    }

    protected int getBlocksToGrowWhenBonemealed(net.minecraft.util.RandomSource p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.getBlocksToGrowWhenBonemealed");
    }

    protected net.minecraft.world.level.block.state.BlockState getGrowIntoState(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.util.RandomSource p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.getGrowIntoState");
    }

    protected net.minecraft.world.level.block.state.BlockState updateBodyAfterConvertedFromHead(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CaveVinesBlock.updateBodyAfterConvertedFromHead");
    }
}
