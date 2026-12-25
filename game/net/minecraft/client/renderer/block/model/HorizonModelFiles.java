package net.minecraft.client.renderer.block.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Either;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.joml.Vector3f;

/** Not the game's: a model file read, after Horizon's own reader (crates/horizon-assets/src/model.rs, MIT), with what NeoForge adds to one. */
public final class HorizonModelFiles {
    private HorizonModelFiles() {}

    static BlockModel read(JsonObject json) {
        List<BlockElement> elements = new ArrayList<>();
        if (json.has("elements")) for (JsonElement e : json.getAsJsonArray("elements")) elements.add(element(e.getAsJsonObject()));
        String parent = text(json, "parent", "");
        Map<String, Either<Material, String>> textures = new HashMap<>();
        if (json.has("textures")) {
            for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("textures").entrySet()) textures.put(e.getKey(), texture(e.getValue().getAsString()));
        }
        Boolean occlusion = json.has("ambientocclusion") ? json.get("ambientocclusion").getAsBoolean() : null;
        ItemTransforms display = json.has("display") ? display(json.getAsJsonObject("display")) : ItemTransforms.NO_TRANSFORMS;
        BlockModel.GuiLight light = json.has("gui_light") ? BlockModel.GuiLight.getByName(json.get("gui_light").getAsString()) : null;
        BlockModel model = new BlockModel(parent.isEmpty() ? null : ResourceLocation.parse(parent), elements, textures, occlusion, light, display, List.of());
        if (json.has("loader")) {
            ResourceLocation loader = ResourceLocation.parse(json.get("loader").getAsString());
            net.neoforged.neoforge.client.model.geometry.IGeometryLoader<?> by = net.neoforged.neoforge.client.model.geometry.GeometryLoaderManager.get(loader);
            if (by == null) throw new JsonParseException("Model loader '" + loader + "' not found.");
            model.customData.setCustomGeometry(by.read(json, new HorizonModelContext()));
        }
        if (json.has("transform")) model.customData.setRootTransform(transform(json.get("transform")));
        if (json.has("render_type")) model.customData.setRenderTypeHint(ResourceLocation.parse(json.get("render_type").getAsString()));
        if (json.has("visibility")) {
            for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("visibility").entrySet()) model.customData.visibilityData.setVisibilityState(e.getKey(), e.getValue().getAsBoolean());
        }
        return model;
    }

    private static String text(JsonObject json, String name, String other) {
        return json.has(name) ? json.get(name).getAsString() : other;
    }

    private static Either<Material, String> texture(String text) {
        if (text.startsWith("#")) return Either.right(text.substring(1));
        ResourceLocation id = ResourceLocation.tryParse(text);
        if (id == null) throw new JsonParseException(text + " is not valid resource location");
        return Either.left(new Material(TextureAtlas.LOCATION_BLOCKS, id));
    }

    private static float[] numbers(JsonElement json, int n, String of) {
        JsonArray array = json.getAsJsonArray();
        if (array.size() != n) throw new JsonParseException("Expected " + n + " " + of + " values, found: " + array.size());
        float[] out = new float[n];
        for (int i = 0; i < n; i++) out[i] = array.get(i).getAsFloat();
        return out;
    }

    private static Vector3f vector(JsonObject json, String name) {
        float[] v = numbers(json.get(name), 3, name);
        return new Vector3f(v[0], v[1], v[2]);
    }

    /** A place of a box's: at most a block beyond the block's sides. */
    private static Vector3f within(JsonObject json, String name) {
        Vector3f v = vector(json, name);
        if (v.x() < -16.0F || v.y() < -16.0F || v.z() < -16.0F || v.x() > 32.0F || v.y() > 32.0F || v.z() > 32.0F) {
            throw new JsonParseException("'" + name + "' specifier exceeds the allowed boundaries: " + v);
        }
        return v;
    }

    /** One of a model's boxes. */
    public static BlockElement element(JsonObject json) {
        Vector3f from = within(json, "from"), to = within(json, "to");
        BlockElementRotation rotation = null;
        if (json.has("rotation")) {
            JsonObject of = json.getAsJsonObject("rotation");
            Vector3f origin = vector(of, "origin").mul(0.0625F);
            Direction.Axis axis = Direction.Axis.byName(of.get("axis").getAsString().toLowerCase(java.util.Locale.ROOT));
            if (axis == null) throw new JsonParseException("Invalid rotation axis: " + of.get("axis").getAsString());
            float angle = of.get("angle").getAsFloat();
            if (angle != 0.0F && Math.abs(angle) != 22.5F && Math.abs(angle) != 45.0F) throw new JsonParseException("Invalid rotation " + angle + " found, only -45/-22.5/0/22.5/45 allowed");
            rotation = new BlockElementRotation(origin, axis, angle, of.has("rescale") && of.get("rescale").getAsBoolean());
        }
        Map<Direction, BlockElementFace> faces = new EnumMap<>(Direction.class);
        for (Map.Entry<String, JsonElement> e : json.getAsJsonObject("faces").entrySet()) {
            Direction side = Direction.byName(e.getKey());
            if (side == null) throw new JsonParseException("Unknown facing: " + e.getKey());
            faces.put(side, face(e.getValue().getAsJsonObject()));
        }
        if (faces.isEmpty()) throw new JsonParseException("Expected between 1 and 6 unique faces, got 0");
        boolean shade = !json.has("shade") || json.get("shade").getAsBoolean();
        return new BlockElement(from, to, faces, rotation, shade, data(json.get("neoforge_data"), ExtraFaceData.DEFAULT));
    }

    private static BlockElementFace face(JsonObject json) {
        Direction cull = Direction.byName(text(json, "cullface", ""));
        int tint = json.has("tintindex") ? json.get("tintindex").getAsInt() : -1;
        int turned = json.has("rotation") ? json.get("rotation").getAsInt() : 0;
        if (turned < 0 || turned % 90 != 0 || turned / 90 > 3) throw new JsonParseException("Invalid rotation " + turned + " found, only 0/90/180/270 allowed");
        BlockFaceUV uv = new BlockFaceUV(json.has("uv") ? numbers(json.get("uv"), 4, "uv") : null, turned);
        return new BlockElementFace(cull, tint, json.get("texture").getAsString(), uv, data(json.get("neoforge_data"), null), new org.apache.commons.lang3.mutable.MutableObject<>());
    }

    /** What NeoForge adds to a box or a face; without it, `other`. */
    private static ExtraFaceData data(JsonElement json, ExtraFaceData other) {
        if (json == null) return other;
        JsonObject of = json.getAsJsonObject();
        int color = 0xFFFFFFFF;
        if (of.has("color")) {
            String text = of.get("color").getAsString();
            color = of.get("color").getAsJsonPrimitive().isString() ? (int) Long.parseLong(text, 16) : of.get("color").getAsInt();
        }
        return new ExtraFaceData(color, of.has("block_light") ? of.get("block_light").getAsInt() : 0, of.has("sky_light") ? of.get("sky_light").getAsInt() : 0,
                !of.has("ambient_occlusion") || of.get("ambient_occlusion").getAsBoolean());
    }

    /** How an item of the model is placed each way it is shown. */
    public static ItemTransforms display(JsonObject json) {
        ItemTransform right3 = placed(json, "thirdperson_righthand"), left3 = json.has("thirdperson_lefthand") ? placed(json, "thirdperson_lefthand") : right3;
        ItemTransform right1 = placed(json, "firstperson_righthand"), left1 = json.has("firstperson_lefthand") ? placed(json, "firstperson_lefthand") : right1;
        if (left3 == ItemTransform.NO_TRANSFORM) left3 = right3;
        if (left1 == ItemTransform.NO_TRANSFORM) left1 = right1;
        return new ItemTransforms(left3, right3, left1, right1, placed(json, "head"), placed(json, "gui"), placed(json, "ground"), placed(json, "fixed"));
    }

    private static ItemTransform placed(JsonObject json, String name) {
        if (!json.has(name)) return ItemTransform.NO_TRANSFORM;
        JsonObject of = json.getAsJsonObject(name);
        Vector3f rotation = of.has("rotation") ? vector(of, "rotation") : new Vector3f();
        Vector3f translation = (of.has("translation") ? vector(of, "translation") : new Vector3f()).mul(0.0625F);
        translation.set(within(translation.x, 5.0F), within(translation.y, 5.0F), within(translation.z, 5.0F));
        Vector3f scale = of.has("scale") ? vector(of, "scale") : new Vector3f(1.0F, 1.0F, 1.0F);
        scale.set(within(scale.x, 4.0F), within(scale.y, 4.0F), within(scale.z, 4.0F));
        Vector3f right = of.has("right_rotation") ? vector(of, "right_rotation") : new Vector3f();
        return new ItemTransform(rotation, translation, scale, right);
    }

    private static float within(float v, float most) {
        return net.minecraft.util.Mth.clamp(v, -most, most);
    }

    /** A model's own turn ("transform"): by its name for none; its other forms aren't read. */
    private static Transformation transform(JsonElement json) {
        if (json.isJsonPrimitive() && json.getAsString().equals("identity")) return Transformation.identity();
        throw net.minecraft.HorizonRefused.of("a model file's \"transform\" (NeoForge's TransformationHelper)");
    }
}
