package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/**
 * The stand-in for the game's LivingEntityRenderer: a model turned as its entity's body is, its feet at the entity's, then its layers.
 * After Horizon's mobs/render.rs (MIT, base_transform). How it walks isn't modelled (its steps are 0), nor what is asleep or spins.
 */
public abstract class LivingEntityRenderer<T extends LivingEntity, M extends EntityModel<T>> extends EntityRenderer<T> implements RenderLayerParent<T, M> {
    protected M model;
    protected final List<RenderLayer<T, M>> layers = new ArrayList<>();

    public LivingEntityRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context);
        this.model = model;
        this.shadowRadius = shadowRadius;
    }

    public final boolean addLayer(RenderLayer<T, M> layer) {
        return layers.add(layer);
    }

    @Override
    public M getModel() {
        return model;
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        poseStack.pushPose();
        model.attackTime = 0.0F;
        model.riding = entity.isPassenger();
        model.young = entity.isBaby();
        float body = entity.horizonField_yBodyRot(), head = Mth.wrapDegrees(entity.horizonField_yHeadRot() - body), pitch = entity.getXRot(), age = getBob(entity, partialTicks);
        setupRotations(entity, poseStack, age, body, partialTicks, 1.0F);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        scale(entity, poseStack, partialTicks);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        model.prepareMobModel(entity, 0.0F, 0.0F, partialTicks);
        model.setupAnim(entity, 0.0F, 0.0F, age, head, pitch);
        RenderType type = getRenderType(entity, isBodyVisible(entity), false, false);
        if (type != null) model.renderToBuffer(poseStack, buffer.getBuffer(type), packedLight, getOverlayCoords(entity, getWhiteOverlayProgress(entity, partialTicks)), -1);
        if (!entity.isSpectator()) for (RenderLayer<T, M> layer : layers) layer.render(poseStack, buffer, packedLight, entity, 0.0F, 0.0F, partialTicks, age, head, pitch);
        poseStack.popPose();
    }

    protected RenderType getRenderType(T livingEntity, boolean bodyVisible, boolean translucent, boolean glowing) {
        ResourceLocation texture = getTextureLocation(livingEntity);
        if (translucent) return RenderType.itemEntityTranslucentCull(texture);
        return bodyVisible ? model.renderType(texture) : null;
    }

    /** What is hurt is drawn red by Horizon. */
    public static int getOverlayCoords(LivingEntity livingEntity, float u) {
        return OverlayTexture.pack(OverlayTexture.u(u), OverlayTexture.v(false));
    }

    protected boolean isBodyVisible(T livingEntity) {
        return !livingEntity.isInvisible();
    }

    protected void setupRotations(T entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
    }

    protected float getBob(T livingBase, float partialTick) {
        return (float) livingBase.tickCount + partialTick;
    }

    protected float getFlipDegrees(T livingEntity) {
        return 90.0F;
    }

    protected float getWhiteOverlayProgress(T livingEntity, float partialTicks) {
        return 0.0F;
    }

    protected void scale(T livingEntity, PoseStack poseStack, float partialTickTime) {}
}
