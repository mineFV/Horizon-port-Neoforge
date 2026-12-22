package net.minecraft.world.level.block;

/** The stand-in for the game's BucketPickup: a block a bucket takes a fluid from (the game's own: HorizonGameBlocks). */
public interface BucketPickup extends net.neoforged.neoforge.common.extensions.IBucketPickupExtension {
    net.minecraft.world.item.ItemStack pickupBlock(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.state.BlockState state);

    java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound();
}
