package net.neoforged.neoforge.client.extensions;

/** The stand-in for NeoForge's IMenuProviderExtension (observed: MenuProbe). */
public interface IMenuProviderExtension {
    default boolean shouldTriggerClientSideContainerClosingOnOpen() {
        return true;
    }

    default void writeClientSideData(net.minecraft.world.inventory.AbstractContainerMenu menu, net.minecraft.network.RegistryFriendlyByteBuf buffer) {}
}
