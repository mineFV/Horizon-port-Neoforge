package net.minecraft.world.level.block;

/** The stand-in for the game's CauldronBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CauldronBlock extends net.minecraft.world.level.block.AbstractCauldronBlock {

    public CauldronBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0, (net.minecraft.core.cauldron.CauldronInteraction.InteractionMap) null);
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.CauldronBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CauldronBlock.codec");
    }

    public void handlePrecipitation(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.biome.Biome.Precipitation p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CauldronBlock.handlePrecipitation");
    }

    protected boolean canReceiveStalactiteDrip(net.minecraft.world.level.material.Fluid p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CauldronBlock.canReceiveStalactiteDrip");
    }

    protected void receiveStalactiteDrip(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.material.Fluid p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CauldronBlock.receiveStalactiteDrip");
    }

    protected static boolean shouldHandlePrecipitation(net.minecraft.world.level.Level p0, net.minecraft.world.level.biome.Biome.Precipitation p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.CauldronBlock.shouldHandlePrecipitation");
    }

    public boolean isFull(net.minecraft.world.level.block.state.BlockState p0) {
        return false;
    }
}
