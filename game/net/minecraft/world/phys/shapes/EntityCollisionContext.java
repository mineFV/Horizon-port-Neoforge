package net.minecraft.world.phys.shapes;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FluidState;

/** The stand-in for the game's EntityCollisionContext (observed: essais' explore Entities): where an entity's feet are, whether it goes down, what it holds. */
public class EntityCollisionContext implements CollisionContext {
    /** Observed: no one's, below everything, holding nothing. */
    protected static final CollisionContext EMPTY = new EntityCollisionContext(false, -Double.MAX_VALUE, ItemStack.EMPTY, null) {
        @Override
        public boolean isAbove(VoxelShape shape, BlockPos pos, boolean canAscend) {
            return canAscend;
        }
    };

    private final boolean descending;
    private final double entityBottom;
    private final ItemStack heldItem;
    private final Entity entity;

    private EntityCollisionContext(boolean descending, double entityBottom, ItemStack heldItem, Entity entity) {
        this.descending = descending;
        this.entityBottom = entityBottom;
        this.heldItem = heldItem;
        this.entity = entity;
    }

    protected EntityCollisionContext(Entity entity) {
        this(entity.isDescending(), entity.getY(), entity instanceof LivingEntity living ? living.getMainHandItem() : ItemStack.EMPTY, entity);
    }

    @Override
    public boolean isHoldingItem(net.minecraft.world.item.Item item) {
        return heldItem.is(item);
    }

    /** Observed: no one can; what a strider can isn't modelled. */
    @Override
    public boolean canStandOnFluid(FluidState above, FluidState fluid) {
        return false;
    }

    @Override
    public boolean isDescending() {
        return descending;
    }

    /** Its feet no lower than the shape's top there, but for a hair. */
    @Override
    public boolean isAbove(VoxelShape shape, BlockPos pos, boolean canAscend) {
        return entityBottom > pos.getY() + shape.max(net.minecraft.core.Direction.Axis.Y) - (double) 1.0E-5F;
    }

    public Entity getEntity() {
        return entity;
    }
}
