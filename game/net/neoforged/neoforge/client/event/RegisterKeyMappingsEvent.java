package net.neoforged.neoforge.client.event;

import net.minecraft.client.KeyMapping;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's RegisterKeyMappingsEvent: the mod names its keys. */
public class RegisterKeyMappingsEvent extends Event implements net.neoforged.fml.event.IModBusEvent {
    public RegisterKeyMappingsEvent(net.minecraft.client.Options options) {}

    public void register(KeyMapping key) {
        net.minecraft.client.HorizonClient.KEYS.add(key);
    }
}
