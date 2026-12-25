package net.minecraft.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/** Not the game's: the renderer of one of its mobs that wear armour. Horizon draws them: what the mod adds over one (its layers) is all that is drawn here, by HorizonWorn. */
public final class HorizonMobRenderer extends LivingEntityRenderer<LivingEntity, HumanoidModel<LivingEntity>> {
    public HorizonMobRenderer(EntityRendererProvider.Context context, HumanoidModel<LivingEntity> model) {
        super(context, model, 0.5F);
    }

    /** What is drawn over it. */
    public List<RenderLayer<LivingEntity, HumanoidModel<LivingEntity>>> horizonLayers() {
        return layers;
    }

    @Override
    public void render(LivingEntity entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        throw net.minecraft.HorizonRefused.of("the renderer of a mob of the game's");
    }

    @Override
    public ResourceLocation getTextureLocation(LivingEntity entity) {
        throw net.minecraft.HorizonRefused.of("the picture of a mob of the game's");
    }
}
