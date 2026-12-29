package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** The stand-in for the game's RenderLayer: something drawn over an entity's model. */
public abstract class RenderLayer<T extends Entity, M extends EntityModel<T>> {
    private final RenderLayerParent<T, M> renderer;

    public RenderLayer(RenderLayerParent<T, M> renderer) {
        this.renderer = renderer;
    }

    public M getParentModel() {
        return renderer.getModel();
    }

    protected ResourceLocation getTextureLocation(T entity) {
        return renderer.getTextureLocation(entity);
    }

    public abstract void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
            float netHeadYaw, float headPitch);

    /** Another model over it, that goes as it goes, unless it isn't seen (compared: probe/client/BeingDrawnProbe). */
    protected static <T extends net.minecraft.world.entity.LivingEntity> void coloredCutoutModelCopyLayerRender(net.minecraft.client.model.EntityModel<T> modelParent, net.minecraft.client.model.EntityModel<T> model,
            net.minecraft.resources.ResourceLocation textureLocation, PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
            float headPitch, float partialTick, int color) {
        if (entity.isInvisible()) return;
        modelParent.copyPropertiesTo(model);
        model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        renderColoredCutoutModel(model, textureLocation, poseStack, buffer, packedLight, entity, color);
    }

    protected static <T extends net.minecraft.world.entity.LivingEntity> void renderColoredCutoutModel(net.minecraft.client.model.EntityModel<T> model, net.minecraft.resources.ResourceLocation textureLocation,
            PoseStack poseStack, MultiBufferSource buffer, int packedLight, T entity, int color) {
        model.renderToBuffer(poseStack, buffer.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(textureLocation)), packedLight,
                net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(entity, 0.0F), color);
    }
}
