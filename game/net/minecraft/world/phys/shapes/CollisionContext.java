package net.minecraft.world.phys.shapes;

/** The stand-in for the game's CollisionContext: whom a shape is asked for: no one (empty, observed) or an entity (EntityCollisionContext). */
public interface CollisionContext {
    static CollisionContext empty() {
        return EntityCollisionContext.EMPTY;
    }

    static CollisionContext of(net.minecraft.world.entity.Entity entity) {
        return new EntityCollisionContext(entity);
    }

    boolean isDescending();

    boolean isAbove(VoxelShape shape, net.minecraft.core.BlockPos pos, boolean canAscend);

    boolean isHoldingItem(net.minecraft.world.item.Item item);

    boolean canStandOnFluid(net.minecraft.world.level.material.FluidState above, net.minecraft.world.level.material.FluidState fluid);
}
