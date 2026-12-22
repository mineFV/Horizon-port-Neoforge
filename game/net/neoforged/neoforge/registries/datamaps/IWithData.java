package net.neoforged.neoforge.registries.datamaps;

/**
 * The stand-in for NeoForge's IWithData: what a value has in a data map (HorizonDataMaps). Nothing by itself (observed:
 * a holder of a value alone); a registry's holder (Holder.Reference, DeferredHolder) what the map gives its key.
 */
public interface IWithData<R> {
    default <T> T getData(DataMapType<R, T> type) {
        return null;
    }
}
