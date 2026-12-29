package net.minecraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The stand-in for the game's Containers: what a container held, spilled where it was, as Horizon does it (MIT: crates/horizon-world/src/level/removal.rs, drop_item_stack_at): a spot within the
 * block, then piles of ten to thirty, each thrown its own way, all from the level's random numbers.
 */
public class Containers {
    /** How wide a dropped stack is. */
    private static final double WIDTH = 0.25F;
    private static final double SPREAD = 0.11485000171139836;

    public Containers() {}

    public static void dropContents(Level level, BlockPos pos, Container container) {
        dropContents(level, pos.getX(), pos.getY(), pos.getZ(), container);
    }

    public static void dropContents(Level level, Entity entity, Container container) {
        dropContents(level, entity.getX(), entity.getY(), entity.getZ(), container);
    }

    private static void dropContents(Level level, double x, double y, double z, Container container) {
        for (int i = 0; i < container.getContainerSize(); i++) dropItemStack(level, x, y, z, container.getItem(i));
    }

    public static void dropContents(Level level, BlockPos pos, NonNullList<ItemStack> stacks) {
        stacks.forEach(stack -> dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack));
    }

    public static void dropItemStack(Level level, double x, double y, double z, ItemStack stack) {
        RandomSource random = level.random;
        double atX = Math.floor(x) + random.nextDouble() * (1.0 - WIDTH) + WIDTH / 2.0;
        double atY = Math.floor(y) + random.nextDouble() * (1.0 - WIDTH);
        double atZ = Math.floor(z) + random.nextDouble() * (1.0 - WIDTH) + WIDTH / 2.0;
        while (!stack.isEmpty()) {
            ItemEntity pile = new ItemEntity(level, atX, atY, atZ, stack.split(random.nextInt(21) + 10));
            pile.setDeltaMovement(random.triangle(0.0, SPREAD), random.triangle(0.2, SPREAD), random.triangle(0.0, SPREAD));
            level.addFreshEntity(pile);
        }
    }

    public static void dropContentsOnDestroy(BlockState state, BlockState newState, Level level, BlockPos pos) {
        if (state.is(newState.getBlock()) || !(level.getBlockEntity(pos) instanceof Container container)) return;
        dropContents(level, pos, container);
        level.updateNeighbourForOutputSignal(pos, state.getBlock());
    }
}
