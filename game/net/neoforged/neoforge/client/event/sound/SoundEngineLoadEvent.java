package net.neoforged.neoforge.client.event.sound;

import net.minecraft.client.sounds.SoundEngine;

/** The stand-in for NeoForge's SoundEngineLoadEvent: the client's sounds were read. */
public class SoundEngineLoadEvent extends SoundEvent implements net.neoforged.fml.event.IModBusEvent {
    public SoundEngineLoadEvent(SoundEngine engine) {
        super(engine);
    }
}
