package net.minecraft.world.level.block;

/** The stand-in for the game's InfestedBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class InfestedBlock extends net.minecraft.world.level.block.Block {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.Block getHostBlock;

    public InfestedBlock(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        getHostBlock = p0;
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.InfestedBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.InfestedBlock.codec");
    }

    protected void spawnAfterBreak(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.world.item.ItemStack p3, boolean p4) {
        if (horizonOther()) {
            super.spawnAfterBreak(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.InfestedBlock.spawnAfterBreak");
    }

    public net.minecraft.world.level.block.Block getHostBlock() {
        return getHostBlock;
    }

    public static boolean isCompatibleHostBlock(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.InfestedBlock.isCompatibleHostBlock");
    }

    public static net.minecraft.world.level.block.state.BlockState infestedStateByHost(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.InfestedBlock.infestedStateByHost");
    }

    public net.minecraft.world.level.block.state.BlockState hostStateByInfested(net.minecraft.world.level.block.state.BlockState p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.InfestedBlock.hostStateByInfested");
    }
}
