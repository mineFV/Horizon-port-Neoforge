package net.neoforged.neoforge.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for NeoForge's NamedRenderTypeManager: the ways to draw a model file may name ("render_type"); a mod's own (RegisterNamedRenderTypesEvent) aren't modelled. */
public final class NamedRenderTypeManager {
    private static Map<ResourceLocation, RenderTypeGroup> types;

    private NamedRenderTypeManager() {}

    public static RenderTypeGroup get(ResourceLocation name) {
        if (types == null) init();
        return types.getOrDefault(name, RenderTypeGroup.EMPTY);
    }

    public static void init() {
        types = new HashMap<>();
        RenderType solid = NeoForgeRenderTypes.ITEM_LAYERED_SOLID.get(), cutout = NeoForgeRenderTypes.ITEM_LAYERED_CUTOUT.get(), mipped = NeoForgeRenderTypes.ITEM_LAYERED_CUTOUT_MIPPED.get(),
                translucent = NeoForgeRenderTypes.ITEM_LAYERED_TRANSLUCENT.get();
        types.put(ResourceLocation.withDefaultNamespace("solid"), new RenderTypeGroup(RenderType.solid(), solid));
        types.put(ResourceLocation.withDefaultNamespace("cutout"), new RenderTypeGroup(RenderType.cutout(), cutout));
        types.put(ResourceLocation.withDefaultNamespace("cutout_mipped"), new RenderTypeGroup(RenderType.cutoutMipped(), cutout));
        types.put(ResourceLocation.withDefaultNamespace("cutout_mipped_all"), new RenderTypeGroup(RenderType.cutoutMipped(), mipped));
        types.put(ResourceLocation.withDefaultNamespace("translucent"), new RenderTypeGroup(RenderType.translucent(), translucent));
        types.put(ResourceLocation.withDefaultNamespace("tripwire"), new RenderTypeGroup(RenderType.tripwire(), translucent));
    }
}
