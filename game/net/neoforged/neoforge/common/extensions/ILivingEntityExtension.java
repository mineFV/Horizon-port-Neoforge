package net.neoforged.neoforge.common.extensions;

/** The stand-in for NeoForge's ILivingEntityExtension: what a living thing does once a harm was taken off its health: nothing, but what it says itself (observed: SaysProbe). */
public interface ILivingEntityExtension extends IEntityExtension {
    default void onDamageTaken(net.neoforged.neoforge.common.damagesource.DamageContainer damageContainer) {}
}
