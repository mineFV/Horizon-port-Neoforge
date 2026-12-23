package net.neoforged.neoforge.client.event;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/**
 * The stand-in for NeoForge's TextureAtlasStitchedEvent: an atlas has its sprites. Horizon stitches them; the bridge posts it for
 * the blocks' before the mod's first screen, which keeps from it the sprites its gauges are drawn with (HorizonBridge.screens).
 */
public class TextureAtlasStitchedEvent extends Event implements IModBusEvent {
    private final TextureAtlas atlas;

    public TextureAtlasStitchedEvent(TextureAtlas atlas) {
        this.atlas = atlas;
    }

    public TextureAtlas getAtlas() {
        return atlas;
    }
}
