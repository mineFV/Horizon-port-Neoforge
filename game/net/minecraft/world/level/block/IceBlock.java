package net.minecraft.world.level.block;

/** The stand-in for the game's IceBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class IceBlock extends net.minecraft.world.level.block.HalfTransparentBlock {

    public IceBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(p0);
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.IceBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IceBlock.codec");
    }

    public void playerDestroy(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.state.BlockState p3, net.minecraft.world.level.block.entity.BlockEntity p4, net.minecraft.world.item.ItemStack p5) {
        if (horizonOther()) {
            super.playerDestroy(p0, p1, p2, p3, p4, p5);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IceBlock.playerDestroy");
    }

    protected void randomTick(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.util.RandomSource p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IceBlock.randomTick");
    }

    public static net.minecraft.world.level.block.state.BlockState meltsInto() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IceBlock.meltsInto");
    }

    protected void melt(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.IceBlock.melt");
    }
}
