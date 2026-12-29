package net.minecraft.client.renderer.block;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;

/** The stand-in for the game's BlockRenderDispatcher: blocks are drawn by Horizon; a block's model as its files have it, for what looks at its faces (HorizonStateModels). */
public class BlockRenderDispatcher implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    /** Not the game's: the client's own (Minecraft.getBlockRenderer). */
    public static final BlockRenderDispatcher HORIZON = new BlockRenderDispatcher();

    private BlockRenderDispatcher() {}

    public BlockModelShaper getBlockModelShaper() {
        return net.minecraft.client.Minecraft.getInstance().getModelManager().getBlockModelShaper();
    }

    public BakedModel getBlockModel(BlockState state) {
        return HorizonStateModels.of(state);
    }

    public ModelBlockRenderer getModelRenderer() {
        return ModelBlockRenderer.HORIZON;
    }

    public void renderSingleBlock(BlockState state, com.mojang.blaze3d.vertex.PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        renderSingleBlock(state, poseStack, bufferSource, packedLight, packedOverlay, net.neoforged.neoforge.client.model.data.ModelData.EMPTY, null);
    }

    /** One block by itself, in no chunk: Horizon draws it from its own model; none that draws nothing. */
    public void renderSingleBlock(BlockState state, com.mojang.blaze3d.vertex.PoseStack poseStack, net.minecraft.client.renderer.MultiBufferSource bufferSource, int packedLight, int packedOverlay,
            net.neoforged.neoforge.client.model.data.ModelData modelData, net.minecraft.client.renderer.RenderType renderType) {
        if (state.getRenderShape() == net.minecraft.world.level.block.RenderShape.INVISIBLE) return;
        if (!(bufferSource instanceof net.minecraft.client.renderer.HorizonPainter to)) throw net.minecraft.HorizonRefused.of("a block drawn anywhere but in the world");
        to.block(state, modelData, poseStack, packedLight);
    }

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {
        HorizonStateModels.forget();
    }
}
