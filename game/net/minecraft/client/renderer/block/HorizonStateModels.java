package net.minecraft.client.renderer.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.HorizonAssets;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.HorizonGameBlocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Not the game's: the model of a block's state by its block's file (blockstates/), the variant whose properties are the state's, the first of those it could be, turned as it says and baked as it
 * is first asked for. One made of several parts isn't read: nothing a mod outlines so has one.
 */
final class HorizonStateModels {
    private HorizonStateModels() {}

    private static final Map<BlockState, BakedModel> BAKED = new HashMap<>();

    /** The resources were read again. */
    static void forget() {
        BAKED.clear();
    }

    static BakedModel of(BlockState state) {
        BakedModel baked = BAKED.get(state);
        if (baked == null) {
            baked = bake(state);
            BAKED.put(state, baked);
        }
        return baked;
    }

    private static BakedModel bake(BlockState state) {
        ModelManager models = Minecraft.getInstance().getModelManager();
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        String file = HorizonAssets.find(id.withPrefix("blockstates/").withSuffix(".json"));
        if (file == null) return models.getMissingModel();
        JsonObject json = JsonParser.parseString(file).getAsJsonObject();
        if (!json.has("variants")) throw net.minecraft.HorizonRefused.of("the model of " + id + ", made of several parts");
        String text = HorizonGameBlocks.text(state);
        String properties = text.contains("[") ? "," + text.substring(text.indexOf('[') + 1, text.length() - 1) + "," : ",";
        for (Map.Entry<String, JsonElement> variant : json.getAsJsonObject("variants").entrySet()) {
            boolean its = true;
            for (String one : variant.getKey().split(",")) if (!one.isEmpty() && !properties.contains("," + one + ",")) its = false;
            if (!its) continue;
            JsonElement of = variant.getValue() instanceof JsonArray several ? several.get(0) : variant.getValue();
            JsonObject model = of.getAsJsonObject();
            int x = model.has("x") ? model.get("x").getAsInt() : 0, y = model.has("y") ? model.get("y").getAsInt() : 0;
            return models.horizonBaked(ResourceLocation.parse(model.get("model").getAsString()), BlockModelRotation.by(x, y));
        }
        return models.getMissingModel();
    }
}
