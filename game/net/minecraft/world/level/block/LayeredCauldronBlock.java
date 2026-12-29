package net.minecraft.world.level.block;

/** The stand-in for the game's LayeredCauldronBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class LayeredCauldronBlock extends net.minecraft.world.level.block.AbstractCauldronBlock {
    public static final int MIN_FILL_LEVEL = 1;
    public static final int MAX_FILL_LEVEL = 3;
    public static final net.minecraft.world.level.block.state.properties.IntegerProperty LEVEL = net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_CAULDRON;

    public LayeredCauldronBlock(net.minecraft.world.level.biome.Biome.Precipitation p0, net.minecraft.core.cauldron.CauldronInteraction.InteractionMap p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p2, p1);
    }

    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> p0) {
        p0.add(net.minecraft.world.level.block.state.properties.BlockStateProperties.LEVEL_CAULDRON);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.LayeredCauldronBlock> codec() {
        return com.mojang.serialization.HorizonCodecs.gameMap("LayeredCauldronBlock.codec");
    }

    protected void entityInside(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.Entity p3) {
        if (horizonOther()) {
            super.entityInside(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.entityInside");
    }

    public void handlePrecipitation(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.biome.Biome.Precipitation p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.handlePrecipitation");
    }

    protected int getAnalogOutputSignal(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        if (horizonOther()) return super.getAnalogOutputSignal(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.getAnalogOutputSignal");
    }

    protected boolean canReceiveStalactiteDrip(net.minecraft.world.level.material.Fluid p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.canReceiveStalactiteDrip");
    }

    protected void receiveStalactiteDrip(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.material.Fluid p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.receiveStalactiteDrip");
    }

    protected double getContentHeight(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.getContentHeight");
    }

    public static void lowerFillLevel(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.lowerFillLevel");
    }

    public boolean isFull(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.LayeredCauldronBlock.isFull");
    }
}
