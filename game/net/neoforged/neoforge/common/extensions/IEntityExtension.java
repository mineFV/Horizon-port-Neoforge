package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's IEntityExtension: what an entity is told as a level takes it and lets it go. */
public interface IEntityExtension extends net.neoforged.neoforge.common.util.INBTSerializable<net.minecraft.nbt.CompoundTag> {
    boolean isAddedToLevel();

    void onAddedToLevel();

    void onRemovedFromLevel();

    /** What one picks of it: as its own code says without one who looks (observed: SaysProbe). */
    default net.minecraft.world.item.ItemStack getPickedResult(net.minecraft.world.phys.HitResult target) {
        return ((net.minecraft.world.entity.Entity) this).getPickResult();
    }

    default boolean shouldRiderSit() {
        return true;
    }
}
