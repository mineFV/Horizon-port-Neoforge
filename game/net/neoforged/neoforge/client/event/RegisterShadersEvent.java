package net.neoforged.neoforge.client.event;

import java.util.function.Consumer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's RegisterShadersEvent: the mod's own ways to colour what it draws: each kept by its name, for Horizon to draw as near as it can. */
public class RegisterShadersEvent extends Event implements net.neoforged.fml.event.IModBusEvent {
    private final ResourceProvider resourceProvider;

    /** Not NeoForge's, which keeps them in a list of its own. */
    public RegisterShadersEvent(ResourceProvider resourceProvider) {
        this.resourceProvider = resourceProvider;
    }

    public ResourceProvider getResourceProvider() {
        return resourceProvider;
    }

    public void registerShader(ShaderInstance shaderInstance, Consumer<ShaderInstance> onLoaded) {
        onLoaded.accept(shaderInstance);
    }
}
