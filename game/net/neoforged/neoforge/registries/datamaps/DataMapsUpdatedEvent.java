package net.neoforged.neoforge.registries.datamaps;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class DataMapsUpdatedEvent extends net.neoforged.bus.api.Event {
    protected DataMapsUpdatedEvent() {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent.<init>");
    }
    public void ifRegistry(net.minecraft.resources.ResourceKey p0, java.util.function.Consumer p1) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent.ifRegistry");
    }
}
