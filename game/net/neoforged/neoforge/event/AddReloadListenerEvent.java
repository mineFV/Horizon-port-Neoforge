package net.neoforged.neoforge.event;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class AddReloadListenerEvent extends net.neoforged.bus.api.Event {
    protected AddReloadListenerEvent() {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.AddReloadListenerEvent.<init>");
    }
    public void addListener(net.minecraft.server.packs.resources.PreparableReloadListener p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.event.AddReloadListenerEvent.addListener");
    }
}
