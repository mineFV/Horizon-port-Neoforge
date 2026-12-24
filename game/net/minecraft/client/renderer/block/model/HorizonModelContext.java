package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;

/** Not the game's: what a mod's own loader reads the parts of a model file with: a box, or a whole model. */
final class HorizonModelContext implements JsonDeserializationContext {
    @Override
    @SuppressWarnings("unchecked")
    public <T> T deserialize(JsonElement json, java.lang.reflect.Type type) {
        if (type == BlockElement.class) return (T) HorizonModelFiles.element(json.getAsJsonObject());
        if (type == BlockModel.class) return (T) HorizonModelFiles.read(json.getAsJsonObject());
        throw net.minecraft.HorizonRefused.of("a model file's part read as " + type);
    }
}
