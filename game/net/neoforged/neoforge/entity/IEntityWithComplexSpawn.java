package net.neoforged.neoforge.entity;

/** The stand-in for NeoForge's IEntityWithComplexSpawn: an entity that writes more of itself for a client it is shown to, and reads it there (HorizonEntities.loose). */
public interface IEntityWithComplexSpawn {
    void writeSpawnData(net.minecraft.network.RegistryFriendlyByteBuf buffer);

    void readSpawnData(net.minecraft.network.RegistryFriendlyByteBuf additionalData);
}
