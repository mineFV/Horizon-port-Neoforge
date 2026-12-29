package net.minecraft.world.level.block;

/** The stand-in for the game's FlowerPotBlock, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class FlowerPotBlock extends net.minecraft.world.level.block.Block {
    public static final float AABB_SIZE = 3.0F;
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.level.block.Block getPotted;

    public FlowerPotBlock(java.util.function.Supplier<net.minecraft.world.level.block.FlowerPotBlock> p0, java.util.function.Supplier<? extends net.minecraft.world.level.block.Block> p1, net.minecraft.world.level.block.state.BlockBehaviour.Properties p2) {
        super(p2);
        getPotted = null;
    }

    public FlowerPotBlock(net.minecraft.world.level.block.Block p0, net.minecraft.world.level.block.state.BlockBehaviour.Properties p1) {
        super(p1);
        getPotted = p0;
    }

    protected net.minecraft.world.phys.shapes.VoxelShape getShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.BlockGetter p1, net.minecraft.core.BlockPos p2, net.minecraft.world.phys.shapes.CollisionContext p3) {
        return net.minecraft.world.level.block.HorizonTurns.shape(p0, p1, p2, false);
    }

    public net.minecraft.world.level.block.Block getPotted() {
        return getPotted;
    }

    public com.mojang.serialization.MapCodec<net.minecraft.world.level.block.FlowerPotBlock> codec() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.codec");
    }

    protected net.minecraft.world.level.block.state.BlockState updateShape(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.world.level.LevelAccessor p3, net.minecraft.core.BlockPos p4, net.minecraft.core.BlockPos p5) {
        if (horizonOther()) return super.updateShape(p0, p1, p2, p3, p4, p5);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.updateShape");
    }

    public net.minecraft.world.item.ItemStack getCloneItemStack(net.minecraft.world.level.LevelReader p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
        if (horizonOther()) return super.getCloneItemStack(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.getCloneItemStack");
    }

    protected boolean isPathfindable(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.pathfinder.PathComputationType p1) {
        return false;
    }

    protected net.minecraft.world.InteractionResult useWithoutItem(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3, net.minecraft.world.phys.BlockHitResult p4) {
        if (horizonOther()) return super.useWithoutItem(p0, p1, p2, p3, p4);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.useWithoutItem");
    }

    protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.block.state.BlockState p1, net.minecraft.world.level.Level p2, net.minecraft.core.BlockPos p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.InteractionHand p5, net.minecraft.world.phys.BlockHitResult p6) {
        if (horizonOther()) return super.useItemOn(p0, p1, p2, p3, p4, p5, p6);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.useItemOn");
    }

    public net.minecraft.world.level.block.FlowerPotBlock getEmptyPot() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.getEmptyPot");
    }

    public java.util.Map<net.minecraft.resources.ResourceLocation, java.util.function.Supplier<? extends net.minecraft.world.level.block.Block>> getFullPotsView() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.getFullPotsView");
    }

    public void addPlant(net.minecraft.resources.ResourceLocation p0, java.util.function.Supplier<? extends net.minecraft.world.level.block.Block> p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.block.FlowerPotBlock.addPlant");
    }
}
