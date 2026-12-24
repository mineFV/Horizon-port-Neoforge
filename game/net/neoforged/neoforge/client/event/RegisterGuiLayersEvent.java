package net.neoforged.neoforge.client.event;

import java.util.List;
import net.minecraft.client.HorizonClient;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's RegisterGuiLayersEvent: the mod says what it draws over the world, and under or over which of the game's. */
public class RegisterGuiLayersEvent extends Event implements net.neoforged.fml.event.IModBusEvent {
    private final List<HorizonClient.Layer> layers;

    /** Not NeoForge's, which is given its own names of layers. */
    public RegisterGuiLayersEvent(List<HorizonClient.Layer> layers) {
        this.layers = layers;
    }

    public void registerBelowAll(ResourceLocation id, LayeredDraw.Layer layer) {
        layers.add(new HorizonClient.Layer(id, null, false, layer));
    }

    public void registerBelow(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        layers.add(new HorizonClient.Layer(id, other, false, layer));
    }

    public void registerAbove(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        layers.add(new HorizonClient.Layer(id, other, true, layer));
    }

    public void registerAboveAll(ResourceLocation id, LayeredDraw.Layer layer) {
        layers.add(new HorizonClient.Layer(id, null, true, layer));
    }
}
