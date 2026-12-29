package net.minecraft.world.level.block;

/** The stand-in for the game's AbstractBannerBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public abstract class AbstractBannerBlock extends net.minecraft.world.level.block.BaseEntityBlock {

    protected AbstractBannerBlock(net.minecraft.world.item.DyeColor p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
    }

    public net.minecraft.world.level.block.entity.BlockEntity newBlockEntity(net.minecraft.core.BlockPos p0, net.minecraft.world.level.block.state.BlockState p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractBannerBlock.newBlockEntity");
    }

    protected abstract com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.AbstractBannerBlock> codec();

    public net.minecraft.world.item.DyeColor getColor() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractBannerBlock.getColor");
    }

    public boolean isPossibleToRespawnInThis(net.minecraft.world.level.block.state.BlockState p0) {
        return true;
    }

    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.AbstractBannerBlock.getCloneItemStack");
    }
}
