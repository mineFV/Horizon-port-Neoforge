package net.minecraft.world.level.block;

/** The stand-in for the game's WitherSkullBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class WitherSkullBlock extends net.minecraft.world.level.block.SkullBlock {

    public WitherSkullBlock(net.minecraft.world.level.block.state.BlockBehaviour.Properties p0) {
        super(net.minecraft.world.level.block.SkullBlock.Types.WITHER_SKELETON, p0);
        if (!horizonOther()) registerDefaultState(getStateDefinition().any().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.POWERED, false));
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.WitherSkullBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WitherSkullBlock.codec");
    }

    public void setPlacedBy(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.entity.LivingEntity p3, net.minecraft.world.item.ItemStack p4) {
        if (horizonOther()) {
            super.setPlacedBy(p0, p1, p2, p3, p4);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WitherSkullBlock.setPlacedBy");
    }

    public static void checkSpawn(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WitherSkullBlock.checkSpawn");
    }

    public static boolean canSpawnMob(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.item.ItemStack p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.WitherSkullBlock.canSpawnMob");
    }
}
