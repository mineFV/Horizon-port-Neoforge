package net.minecraft.world.level.block;

/** The stand-in for the game's LayeredCauldronBlock: how full it is. */
public class LayeredCauldronBlock extends AbstractCauldronBlock {
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty LEVEL = net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_CAULDRON;

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> builder) {
        builder.add(LEVEL);
    }

    private LayeredCauldronBlock() {
        super(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of());
    }

    /** Its own say in the game: Horizon's, for its game's blocks. */
    @Override
    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        throw new UnsupportedOperationException("what a comparator reads of a block of its kind isn't modelled (horizon-port-neoforge)");
    }
}
