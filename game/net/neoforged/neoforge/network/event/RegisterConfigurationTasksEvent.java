package net.neoforged.neoforge.network.event;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class RegisterConfigurationTasksEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
    public RegisterConfigurationTasksEvent(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener p0) {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent.<init>");
    }
    public net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener getListener() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent.getListener");
    }
    public void register(net.minecraft.server.network.ConfigurationTask p0) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.network.event.RegisterConfigurationTasksEvent.register");
    }
}
