package net.neoforged.neoforge.client.model.geometry;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for NeoForge's GeometryLoaderManager: the loaders model files may name: the mod's own, and NeoForge's OBJ one; its others aren't modelled. */
public final class GeometryLoaderManager {
    private static final Map<ResourceLocation, IGeometryLoader<?>> LOADERS = new HashMap<>();

    private GeometryLoaderManager() {}

    public static IGeometryLoader<?> get(ResourceLocation id) {
        IGeometryLoader<?> found = LOADERS.get(id);
        if (found == null && id.equals(ResourceLocation.fromNamespaceAndPath("neoforge", "obj"))) return net.neoforged.neoforge.client.model.obj.ObjLoader.INSTANCE;
        if (found == null && id.getNamespace().equals("neoforge")) throw net.minecraft.HorizonRefused.of("NeoForge's model loader " + id);
        return found;
    }

    /** Not NeoForge's: the mod's, as it registers them (ModelEvent.RegisterGeometryLoaders). */
    public static void horizonLoader(ResourceLocation id, IGeometryLoader<?> loader) {
        LOADERS.put(id, loader);
    }
}
