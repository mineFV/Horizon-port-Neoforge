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
 * The stand-in for the game's LivingEntityRenderer: a model turned as its entity's body is, its feet at the entity's, its head and its legs as they go, lying down as it dies, then its layers.
 * After Horizon's mobs/render.rs and mobs/riders.rs (MIT; compared: probe/client/ClientProbe).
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
        if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.RenderLivingEvent.Pre<T, M>(entity, this, partialTicks, poseStack, buffer, packedLight)).isCanceled()) return;
        poseStack.pushPose();
        net.minecraft.world.entity.Entity ridden = entity.isPassenger() ? entity.getVehicle() : null;
        boolean sits = ridden != null && ridden.shouldRiderSit();
        model.attackTime = getAttackAnim(entity, partialTicks);
        model.riding = sits;
        model.young = entity.isBaby();
        float body = Mth.rotLerp(partialTicks, entity.yBodyRotO, entity.horizonField_yBodyRot()), head = Mth.rotLerp(partialTicks, entity.yHeadRotO, entity.horizonField_yHeadRot());
        // One that rides turns with what it rides, as far as its head lets it.
        if (sits && ridden instanceof LivingEntity bearer) {
            float under = Mth.rotLerp(partialTicks, bearer.yBodyRotO, bearer.horizonField_yBodyRot()), aside = Mth.clamp(Mth.wrapDegrees(head - under), -85.0F, 85.0F);
            body = head - aside;
            if (aside * aside > 2500.0F) body += aside * 0.2F;
        }
        float aside = head - body, pitch = Mth.lerp(partialTicks, entity.xRotO, entity.getXRot());
        if (isEntityUpsideDown(entity)) {
            pitch *= -1.0F;
            aside *= -1.0F;
        }
        aside = Mth.wrapDegrees(aside);
        if (entity.hasPose(net.minecraft.world.entity.Pose.SLEEPING)) {
            net.minecraft.core.Direction bed = entity.getBedOrientation();
            if (bed != null) {
                float high = entity.getEyeHeight(net.minecraft.world.entity.Pose.STANDING) - 0.1F;
                poseStack.translate((float) -bed.getStepX() * high, 0.0F, (float) -bed.getStepZ() * high);
            }
        }
        float scale = entity.getScale(), age = getBob(entity, partialTicks);
        poseStack.scale(scale, scale, scale);
        setupRotations(entity, poseStack, age, body, partialTicks, scale);
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        scale(entity, poseStack, partialTicks);
        poseStack.translate(0.0F, -1.501F, 0.0F);
        float fast = 0.0F, far = 0.0F;
        if (!sits && entity.isAlive()) {
            fast = Math.min(entity.walkAnimation.speed(partialTicks), 1.0F);
            far = entity.walkAnimation.position(partialTicks);
            if (entity.isBaby()) far *= 3.0F;
        }
        model.prepareMobModel(entity, far, fast, partialTicks);
        model.setupAnim(entity, far, fast, age, aside, pitch);
        net.minecraft.client.Minecraft client = net.minecraft.client.Minecraft.getInstance();
        boolean shown = isBodyVisible(entity), through = !shown && client.player != null && !entity.isInvisibleTo(client.player);
        RenderType type = getRenderType(entity, shown, through, entity.isCurrentlyGlowing());
        if (type != null) model.renderToBuffer(poseStack, buffer.getBuffer(type), packedLight, getOverlayCoords(entity, getWhiteOverlayProgress(entity, partialTicks)), through ? 0x26FFFFFF : -1);
        if (!entity.isSpectator()) for (RenderLayer<T, M> layer : layers) layer.render(poseStack, buffer, packedLight, entity, far, fast, partialTicks, age, aside, pitch);
        poseStack.popPose();
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.RenderLivingEvent.Post<T, M>(entity, this, partialTicks, poseStack, buffer, packedLight));
    }

    protected RenderType getRenderType(T livingEntity, boolean bodyVisible, boolean translucent, boolean glowing) {
        ResourceLocation texture = getTextureLocation(livingEntity);
        if (translucent) return RenderType.itemEntityTranslucentCull(texture);
        return bodyVisible ? model.renderType(texture) : null;
    }

    /** Red as it is hurt, or dies. */
    public static int getOverlayCoords(LivingEntity livingEntity, float u) {
        return OverlayTexture.pack(OverlayTexture.u(u), OverlayTexture.v(livingEntity.hurtTime > 0 || livingEntity.deathTime > 0));
    }

    protected boolean isBodyVisible(T livingEntity) {
        return !livingEntity.isInvisible();
    }

    protected boolean isShaking(T entity) {
        return entity.isFullyFrozen();
    }

    private static float way(net.minecraft.core.Direction bed) {
        return switch (bed) {
            case SOUTH -> 90.0F;
            case NORTH -> 270.0F;
            case EAST -> 180.0F;
            default -> 0.0F;
        };
    }

    protected void setupRotations(T entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        if (isShaking(entity)) yBodyRot += (float) (Math.cos((double) entity.tickCount * 3.25) * Math.PI * 0.4F);
        boolean asleep = entity.hasPose(net.minecraft.world.entity.Pose.SLEEPING);
        if (!asleep) poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yBodyRot));
        if (entity.deathTime > 0) {
            float down = Math.min(Mth.sqrt(((float) entity.deathTime + partialTick - 1.0F) / 20.0F * 1.6F), 1.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(down * getFlipDegrees(entity)));
        } else if (entity.isAutoSpinAttack()) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F - entity.getXRot()));
            poseStack.mulPose(Axis.YP.rotationDegrees(((float) entity.tickCount + partialTick) * -75.0F));
        } else if (asleep) {
            net.minecraft.core.Direction bed = entity.getBedOrientation();
            poseStack.mulPose(Axis.YP.rotationDegrees(bed != null ? way(bed) : yBodyRot));
            poseStack.mulPose(Axis.ZP.rotationDegrees(getFlipDegrees(entity)));
            poseStack.mulPose(Axis.YP.rotationDegrees(270.0F));
        } else if (isEntityUpsideDown(entity)) {
            poseStack.translate(0.0F, (entity.getBbHeight() + 0.1F) / scale, 0.0F);
            poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    protected float getAttackAnim(T livingBase, float partialTickTime) {
        return livingBase.getAttackAnim(partialTickTime);
    }

    /** One named so is drawn head down. */
    public static boolean isEntityUpsideDown(LivingEntity entity) {
        // Whether a player shows their cape, which it takes of them, isn't known.
        if (entity instanceof net.minecraft.world.entity.player.Player || !entity.hasCustomName()) return false;
        String name = net.minecraft.ChatFormatting.stripFormatting(entity.getName().getString());
        return "Dinnerbone".equals(name) || "Grumm".equals(name);
    }

    @Override
    protected float getShadowRadius(T entity) {
        return super.getShadowRadius(entity) * entity.getScale();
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
