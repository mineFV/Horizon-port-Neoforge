package net.neoforged.neoforge.client.model.geometry;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;

/** The stand-in for NeoForge's IGeometryLoader: reads a model file that names it as its loader. */
public interface IGeometryLoader<T extends IUnbakedGeometry<T>> {
    T read(JsonObject jsonObject, JsonDeserializationContext deserializationContext) throws JsonParseException;
}
