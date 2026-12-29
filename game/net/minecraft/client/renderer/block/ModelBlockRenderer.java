package net.minecraft.client.renderer.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/** The stand-in for the game's ModelBlockRenderer: a model's faces drawn where a mod's renderer wants them; a block in its chunk is Horizon's to draw. */
public class ModelBlockRenderer {
    /** Not the game's: the client's own (BlockRenderDispatcher.getModelRenderer). */
    static final ModelBlockRenderer HORIZON = new ModelBlockRenderer(null);

    public ModelBlockRenderer(net.minecraft.client.color.block.BlockColors blockColors) {}

    public void renderModel(PoseStack.Pose pose, VertexConsumer consumer, BlockState state, BakedModel model, float red, float green, float blue, int packedLight, int packedOverlay) {
        renderModel(pose, consumer, state, model, red, green, blue, packedLight, packedOverlay, ModelData.EMPTY, null);
    }

    /** Each side's faces, then those of none, in that colour where they take one. */
    public void renderModel(PoseStack.Pose pose, VertexConsumer consumer, BlockState state, BakedModel model, float red, float green, float blue, int packedLight, int packedOverlay, ModelData modelData, RenderType renderType) {
        RandomSource random = RandomSource.create();
        for (Direction side : Direction.values()) {
            random.setSeed(42L);
            faces(pose, consumer, red, green, blue, model.getQuads(state, side, random, modelData, renderType), packedLight, packedOverlay);
        }
        random.setSeed(42L);
        faces(pose, consumer, red, green, blue, model.getQuads(state, null, random, modelData, renderType), packedLight, packedOverlay);
    }

    private static void faces(PoseStack.Pose pose, VertexConsumer consumer, float red, float green, float blue, List<BakedQuad> quads, int packedLight, int packedOverlay) {
        if (quads instanceof HorizonBlockQuads block) {
            // Horizon's own model of it, drawn whole once: with those of no side.
            return;
        }
        for (BakedQuad quad : quads) {
            boolean takes = quad.isTinted();
            consumer.putBulkData(pose, quad, takes ? Mth.clamp(red, 0.0F, 1.0F) : 1.0F, takes ? Mth.clamp(green, 0.0F, 1.0F) : 1.0F, takes ? Mth.clamp(blue, 0.0F, 1.0F) : 1.0F, 1.0F, packedLight, packedOverlay);
        }
    }
}
