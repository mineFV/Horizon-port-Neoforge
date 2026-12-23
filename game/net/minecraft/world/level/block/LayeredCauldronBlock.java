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
}
