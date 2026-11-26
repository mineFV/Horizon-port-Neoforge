package net.minecraft.world.item;

/**
 * The stand-in for the game's DispensibleContainerItem: its extra content once emptied (nothing, the game's default,
 * observed) and emptying it in the world, which its classes do (refusing in BucketItem).
 */
public interface DispensibleContainerItem extends net.neoforged.neoforge.common.extensions.IDispensibleContainerItemExtension {
    default void checkExtraContent(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, ItemStack containerStack,
            net.minecraft.core.BlockPos pos) {
    }

    boolean emptyContents(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.phys.BlockHitResult result);
}
