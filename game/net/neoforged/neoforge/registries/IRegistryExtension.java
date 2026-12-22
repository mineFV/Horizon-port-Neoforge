package net.neoforged.neoforge.registries;

/** The stand-in for NeoForge's IRegistryExtension: whether a value is registered, its id or null, and the data maps. */
public interface IRegistryExtension<T> {
    boolean containsValue(T value);

    /** What a data map gives a key, null when it gives it nothing (HorizonDataMaps). */
    <A> A getData(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> type, net.minecraft.resources.ResourceKey<T> key);

    /** What a data map gives the registry's keys: nothing for a type it hasn't (HorizonDataMaps). */
    <A> java.util.Map<net.minecraft.resources.ResourceKey<T>, A> getDataMap(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> type);

    /** Observed (`standins --horizon-src`): its id when it is registered, else null (where getKey gives a defaulted registry's default). */
    default net.minecraft.resources.ResourceLocation getKeyOrNull(T value) {
        return containsValue(value) ? ((net.minecraft.core.Registry<T>) this).getKey(value) : null;
    }
}
