package com.example.counter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** A plume over the head of whoever wears something there: added to every renderer of a body as a player's, as Mekanism adds its own gear's. */
final class PlumeLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final ResourceLocation GLOW = ResourceLocation.fromNamespaceAndPath(Counter.MODID, "textures/entity/glow.png");

    private PlumeLayer(RenderLayerParent<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (entity.getItemBySlot(EquipmentSlot.HEAD).isEmpty() || !(getParentModel() instanceof HumanoidModel<?> body)) return;
        pose.pushPose();
        body.head.translateAndRotate(pose);
        VertexConsumer to = buffers.getBuffer(RenderType.entityCutout(GLOW));
        for (float[] c : new float[][] {{0, 0}, {0, 1}, {1, 1}, {1, 0}}) {
            to.addVertex(pose.last(), 0, -0.5F - c[1], c[0]).setColor(-1).setUv(c[0], c[1]).setOverlay(0).setLight(light).setNormal(pose.last(), 1, 0, 0);
        }
        pose.popPose();
    }

    @EventBusSubscriber(modid = Counter.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    static final class Added {
        private Added() {}

        @SubscribeEvent
        static void layers(EntityRenderersEvent.AddLayers event) {
            for (PlayerSkin.Model skin : event.getSkins()) if (event.getSkin(skin) instanceof LivingEntityRenderer<?, ?> renderer) over(renderer);
            for (EntityType<?> type : event.getEntityTypes()) if (event.getRenderer(type) instanceof LivingEntityRenderer<?, ?> renderer) over(renderer);
        }

        private static <T extends LivingEntity, M extends EntityModel<T>> void over(LivingEntityRenderer<T, M> renderer) {
            if (renderer.getModel() instanceof HumanoidModel<?>) renderer.addLayer(new PlumeLayer<>(renderer));
        }
    }
}
