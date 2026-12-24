package net.neoforged.neoforge.client.event.sound;

import net.minecraft.client.sounds.SoundEngine;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's SoundEvent: of what plays the client's sounds. */
public abstract class SoundEvent extends Event {
    private final SoundEngine engine;

    protected SoundEvent(SoundEngine engine) {
        this.engine = engine;
    }

    public SoundEngine getEngine() {
        return engine;
    }
}
