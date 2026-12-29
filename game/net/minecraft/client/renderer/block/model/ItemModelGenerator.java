package net.minecraft.client.renderer.block.model;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

/**
 * The stand-in for the game's ItemModelGenerator: a flat texture given the depth of a sixteenth (after Horizon's item_bake.rs, MIT, but for its edges): its front and its back, and, for each row
 * and each column that has an edge there, one strip from its first pixel with one to its last, whatever is between (observed: FlatProbe).
 */
public class ItemModelGenerator {
    public static final List<String> LAYERS = List.of("layer0", "layer1", "layer2", "layer3", "layer4");
    private static final float FRONT = 7.5F, BACK = 8.5F;

    public ItemModelGenerator() {}

    public BlockModel generateBlockModel(Function<Material, TextureAtlasSprite> spriteGetter, BlockModel model) {
        Map<String, Either<Material, String>> textures = new HashMap<>();
        List<BlockElement> elements = new ArrayList<>();
        for (int layer = 0; layer < LAYERS.size(); layer++) {
            String name = LAYERS.get(layer);
            if (!model.hasTexture(name)) break;
            Material material = model.getMaterial(name);
            textures.put(name, Either.left(material));
            elements.addAll(processFrames(layer, name, spriteGetter.apply(material).contents()));
        }
        textures.put("particle", model.hasTexture("particle") ? Either.left(model.getMaterial("particle")) : textures.get("layer0"));
        BlockModel made = new BlockModel(null, elements, textures, false, model.getGuiLight(), model.getTransforms(), model.getOverrides());
        made.name = model.name;
        made.customData.copyFrom(model.customData);
        made.customData.setGui3d(false);
        return made;
    }

    public List<BlockElement> processFrames(int tintIndex, String texture, SpriteContents sprite) {
        Map<Direction, BlockElementFace> both = new EnumMap<>(Direction.class);
        both.put(Direction.SOUTH, new BlockElementFace(null, tintIndex, texture, new BlockFaceUV(new float[] {0.0F, 0.0F, 16.0F, 16.0F}, 0)));
        both.put(Direction.NORTH, new BlockElementFace(null, tintIndex, texture, new BlockFaceUV(new float[] {16.0F, 0.0F, 0.0F, 16.0F}, 0)));
        List<BlockElement> all = new ArrayList<>();
        all.add(new BlockElement(new Vector3f(0.0F, 0.0F, FRONT), new Vector3f(16.0F, 16.0F, BACK), both, null, true));
        for (HorizonStrip one : strips(sprite)) all.add(element(one, sprite.width(), sprite.height(), tintIndex, texture));
        return all;
    }

    /** In the order they are met, row after row: above, below, left, right of each pixel. */
    private static List<HorizonStrip> strips(SpriteContents sprite) {
        List<HorizonStrip> all = new ArrayList<>();
        int width = sprite.width(), height = sprite.height();
        sprite.getUniqueFrames().forEach(frame -> {
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    if (clear(sprite, frame, x, y, width, height)) continue;
                    if (clear(sprite, frame, x, y - 1, width, height)) edge(all, Direction.UP, y, x);
                    if (clear(sprite, frame, x, y + 1, width, height)) edge(all, Direction.DOWN, y, x);
                    if (clear(sprite, frame, x - 1, y, width, height)) edge(all, Direction.EAST, x, y);
                    if (clear(sprite, frame, x + 1, y, width, height)) edge(all, Direction.WEST, x, y);
                }
            }
        });
        return all;
    }

    private static boolean clear(SpriteContents sprite, int frame, int x, int y, int width, int height) {
        return x < 0 || y < 0 || x >= width || y >= height || sprite.isTransparent(frame, x, y);
    }

    private static void edge(List<HorizonStrip> all, Direction side, int of, int at) {
        for (HorizonStrip one : all) {
            if (one.side != side || one.of != of) continue;
            one.first = Math.min(one.first, at);
            one.last = Math.max(one.last, at);
            return;
        }
        all.add(new HorizonStrip(side, of, at));
    }

    private static BlockElement element(HorizonStrip one, int width, int height, int tintIndex, String texture) {
        float across = 16.0F / width, down = 16.0F / height;
        Vector3f from, to;
        float[] uv;
        if (one.side == Direction.UP || one.side == Direction.DOWN) {
            float left = one.first * across, right = (one.last + 1) * across, top = one.of * down, bottom = (one.of + 1) * down, y = 16.0F - (one.side == Direction.UP ? top : bottom);
            from = new Vector3f(left, y, FRONT);
            to = new Vector3f(right, y, BACK);
            uv = new float[] {left, top, right, bottom};
        } else {
            float left = one.of * across, right = (one.of + 1) * across, top = one.first * down, bottom = (one.last + 1) * down, x = one.side == Direction.EAST ? left : right;
            from = new Vector3f(x, 16.0F - top, FRONT);
            to = new Vector3f(x, 16.0F - bottom, BACK);
            uv = new float[] {left, bottom, right, top};
        }
        Map<Direction, BlockElementFace> face = new EnumMap<>(Direction.class);
        face.put(one.side, new BlockElementFace(null, tintIndex, texture, new BlockFaceUV(uv, 0)));
        return new BlockElement(from, to, face, null, true);
    }
}
