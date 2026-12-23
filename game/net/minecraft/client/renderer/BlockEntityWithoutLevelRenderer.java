package net.minecraft.client.renderer;

/** The stand-in for the game's BlockEntityWithoutLevelRenderer: a mod's renderer of an item, made and kept; Horizon draws items from their models, so drawing one refuses. */
public class BlockEntityWithoutLevelRenderer implements net.minecraft.server.packs.resources.ResourceManagerReloadListener {
    public BlockEntityWithoutLevelRenderer(net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher dispatcher, net.minecraft.client.model.geom.EntityModelSet models) {}

    @Override
    public void onResourceManagerReload(net.minecraft.server.packs.resources.ResourceManager resourceManager) {}

    public void renderByItem(net.minecraft.world.item.ItemStack stack, net.minecraft.world.item.ItemDisplayContext displayContext, com.mojang.blaze3d.vertex.PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer.renderByItem");
    }
}
