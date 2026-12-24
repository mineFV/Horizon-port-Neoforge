package net.neoforged.neoforge.client.model.obj;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.resources.model.HorizonAssets;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;

/** The stand-in for NeoForge's ObjLoader: OBJ files as models, each kept once read. */
public class ObjLoader implements IGeometryLoader<ObjModel>, net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    public static ObjLoader INSTANCE = new ObjLoader();

    private final Map<ObjModel.ModelSettings, ObjModel> modelCache = new HashMap<>();
    private final Map<ResourceLocation, ObjMaterialLibrary> materialCache = new HashMap<>();

    @Override
    public ObjModel read(JsonObject json, JsonDeserializationContext context) {
        if (!json.has("model")) throw new com.google.gson.JsonParseException("OBJ Loader requires a 'model' key that points to a valid .OBJ model.");
        return loadModel(new ObjModel.ModelSettings(ResourceLocation.parse(json.get("model").getAsString()), is(json, "automatic_culling", true), is(json, "shade_quads", true), is(json, "flip_v", false),
                is(json, "emissive_ambient", true), json.has("mtl_override") ? json.get("mtl_override").getAsString() : null));
    }

    private static boolean is(JsonObject json, String name, boolean other) {
        return json.has(name) ? json.get(name).getAsBoolean() : other;
    }

    public ObjModel loadModel(ObjModel.ModelSettings settings) {
        ObjModel model = modelCache.get(settings);
        if (model == null) {
            model = ObjModel.horizonRead(HorizonAssets.text(settings.modelLocation()), settings);
            modelCache.put(settings, model);
        }
        return model;
    }

    ObjMaterialLibrary library(ResourceLocation id) {
        ObjMaterialLibrary found = materialCache.get(id);
        if (found == null) {
            found = ObjMaterialLibrary.horizonRead(HorizonAssets.text(id));
            materialCache.put(id, found);
        }
        return found;
    }

    /** The files are to be read again. */
    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {
        modelCache.clear();
        materialCache.clear();
    }
}
