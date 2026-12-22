package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IBucketPickupExtension: a state's pickup sound, its block's. */
public interface IBucketPickupExtension {
    default java.util.Optional<net.minecraft.sounds.SoundEvent> getPickupSound(net.minecraft.world.level.block.state.BlockState state) {
        return ((net.minecraft.world.level.block.BucketPickup) this).getPickupSound();
    }
}
