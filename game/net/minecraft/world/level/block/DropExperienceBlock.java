package net.minecraft.world.level.block;

/** The stand-in for the game's DropExperienceBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DropExperienceBlock extends net.minecraft.world.level.block.Block {

    public DropExperienceBlock(net.minecraft.util.valueproviders.IntProvider p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
    }

    public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.DropExperienceBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DropExperienceBlock.codec");
    }

    public int getExpDrop(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.LevelAccessor p1, net.minecraft.core.BlockPos p2, net.minecraft.world.level.block.entity.BlockEntity p3, net.minecraft.world.entity.Entity p4, net.minecraft.world.item.ItemStack p5) {
        if (horizonOther()) return super.getExpDrop(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DropExperienceBlock.getExpDrop");
    }

    protected void spawnAfterBreak(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.core.BlockPos p2, net.minecraft.world.item.ItemStack p3, boolean p4) {
        if (horizonOther()) {
            super.spawnAfterBreak(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.DropExperienceBlock.spawnAfterBreak");
    }
}
