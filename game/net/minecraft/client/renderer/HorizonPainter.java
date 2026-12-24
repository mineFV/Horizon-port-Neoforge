package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.HorizonDrawing;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

/**
 * Not the game's: what a mod's renderer draws in the world, written down for Horizon to draw (HorizonDrawing), from the corner of its block
 * or its entity's feet: corners one way after another, stacks and texts.
 */
public final class HorizonPainter extends MultiBufferSource.BufferSource {
    /** One for the client: its frames come one after another. */
    public static final HorizonPainter CLIENT = new HorizonPainter();

    private final List<HorizonVertices> batches = new ArrayList<>();

    private HorizonPainter() {}

    /** Corners of one way go together until that way is ended. */
    @Override
    public VertexConsumer getBuffer(RenderType renderType) {
        for (int i = batches.size() - 1; i >= 0; i--) if (batches.get(i).type == renderType) return batches.get(i);
        HorizonVertices made = new HorizonVertices(renderType);
        batches.add(made);
        return made;
    }

    @Override
    public void endLastBatch() {
        endBatch();
    }

    @Override
    public void endBatch() {
        for (HorizonVertices batch : batches) write(batch);
        batches.clear();
    }

    @Override
    public void endBatch(RenderType renderType) {
        for (int i = 0; i < batches.size(); i++) {
            if (batches.get(i).type == renderType) {
                write(batches.remove(i));
                return;
            }
        }
    }

    /** What was drawn and not written down is forgotten: its renderer stopped on the way. */
    public void forget() {
        batches.clear();
    }

    /** How corners are drawn, as Horizon is told it: 1 what is behind shows through by its alpha, 2 it is added to it, 4 lit by where it is, 8 only what faces the eye, 16 over all, 32 lines. */
    private static int way(RenderType type) {
        RenderType.CompositeState state = type.horizonState();
        if (state == null) throw net.minecraft.HorizonRefused.of("drawing the world with a way to draw of a mod's own class: " + type.horizonName());
        int blend = state.horizonBlend();
        return (blend == 1 || blend == 3 ? 1 : blend == 2 ? 2 : 0) | (state.horizonLit() ? 4 : 0) | (state.horizonCulled() ? 8 : 0) | (state.horizonThrough() ? 16 : 0)
                | (type.mode() == VertexFormat.Mode.LINES ? 32 : 0);
    }

    private static void write(HorizonVertices batch) {
        if (batch.count == 0) return;
        VertexFormat.Mode mode = batch.type.mode();
        if (mode != VertexFormat.Mode.QUADS && mode != VertexFormat.Mode.LINES) throw net.minecraft.HorizonRefused.of("drawing the world in " + mode);
        ResourceLocation texture = batch.type.horizonState() == null ? null : batch.type.horizonState().horizonTexture();
        int[] numbers = new int[1 + batch.count * 2];
        numbers[0] = way(batch.type);
        System.arraycopy(batch.numbers, 0, numbers, 1, batch.count * 2);
        String of = texture == null ? "" : texture.toString();
        if (texture != null && texture.getPath().startsWith("textures/atlas/")) of = sprites(batch);
        HorizonDrawing.world(HorizonDrawing.CORNERS, of, null, null, java.util.Arrays.copyOf(batch.places, batch.count * 5), numbers);
    }

    /** Of the blocks' atlas: each four corners' sprite by its name, and their places in it brought back to it, from 0 to 1. */
    private static String sprites(HorizonVertices batch) {
        StringBuilder names = new StringBuilder("atlas");
        for (int i = 0; i + 3 < batch.count; i += 4) {
            float middle = 0.0F;
            for (int k = 0; k < 4; k++) middle += batch.places[(i + k) * 5 + 3] / 4.0F;
            net.minecraft.client.renderer.texture.TextureAtlasSprite sprite = net.minecraft.client.renderer.texture.TextureAtlasSprite.at(middle);
            names.append('\n').append(sprite == null ? "" : name(sprite));
            for (int k = 0; k < 4 && sprite != null; k++) batch.places[(i + k) * 5 + 3] -= sprite.getU0();
        }
        return names.toString();
    }

    /** A sprite's name, as its texture's file is named: a particle's is in a folder of its own. */
    private static String name(net.minecraft.client.renderer.texture.TextureAtlasSprite sprite) {
        ResourceLocation id = sprite.horizonName();
        return sprite.atlasLocation().equals(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES) ? id.getNamespace() + ":particle/" + id.getPath() : id.toString();
    }

    /** A stack drawn (ItemRenderer.renderStatic): after what was drawn before it. */
    public void item(ItemStack stack, ItemDisplayContext context, int light, PoseStack pose, int seed) {
        if (stack.isEmpty()) return;
        endBatch();
        HorizonDrawing.world(HorizonDrawing.WORLD_ITEM, context.getSerializedName(), stack.save(net.minecraft.core.HorizonAccess.INSTANCE), pose.last().pose(), null, new int[] {light, seed});
    }

    /** A block drawn as its model is (HorizonBlockModel): which, and what its data says (HorizonModelData). */
    public void block(net.minecraft.world.level.block.state.BlockState state, net.neoforged.neoforge.client.model.data.ModelData data, PoseStack pose, int light) {
        endBatch();
        HorizonDrawing.world(HorizonDrawing.WORLD_BLOCK, net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()) + "\n" + net.neoforged.neoforge.client.model.data.HorizonModelData.text(data),
                null, pose.last().pose(), null, new int[] {light});
    }

    /** A line of text drawn (Font.drawInBatch): its JSON, its place, its colour, whether it has a shadow, seen through walls, drawn a little before what it is on, and its light. */
    public void text(String json, float x, float y, int color, boolean shadow, Matrix4f pose, boolean through, boolean before, int behind, int light) {
        endBatch();
        HorizonDrawing.world(HorizonDrawing.WORLD_TEXT, json, null, pose, new float[] {x, y}, new int[] {color, (shadow ? 1 : 0) | (through ? 2 : 0) | (before ? 4 : 0), behind, light});
    }
}
