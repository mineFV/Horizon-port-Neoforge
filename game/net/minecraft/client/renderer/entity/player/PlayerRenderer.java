package net.minecraft.client.renderer.entity.player;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's PlayerRenderer: the players are drawn by Horizon: none is made here. */
public class PlayerRenderer extends LivingEntityRenderer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    public PlayerRenderer(EntityRendererProvider.Context context, boolean useSlimModel) {
        super(context, new PlayerModel<>(context.bakeLayer(useSlimModel ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), useSlimModel), 0.5F);
    }

    private PlayerRenderer(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model) {
        super(context, model, 0.5F);
    }

    /** Not the game's: over that model (HorizonWorn). */
    public static PlayerRenderer horizonOf(EntityRendererProvider.Context context, PlayerModel<AbstractClientPlayer> model) {
        return new PlayerRenderer(context, model);
    }

    /** Not the game's: what is drawn over it. */
    public java.util.List<net.minecraft.client.renderer.entity.layers.RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>> horizonLayers() {
        return layers;
    }

    @Override
    public void render(AbstractClientPlayer entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.player.PlayerRenderer.render");
    }

    @Override
    public Vec3 getRenderOffset(AbstractClientPlayer entity, float partialTicks) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.player.PlayerRenderer.getRenderOffset");
    }

    @Override
    public ResourceLocation getTextureLocation(AbstractClientPlayer entity) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.player.PlayerRenderer.getTextureLocation");
    }

    @Override
    protected void scale(AbstractClientPlayer livingEntity, PoseStack poseStack, float partialTickTime) {
        poseStack.scale(0.9375F, 0.9375F, 0.9375F);
    }

    @Override
    protected void setupRotations(AbstractClientPlayer entity, PoseStack poseStack, float bob, float yBodyRot, float partialTick, float scale) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.renderer.entity.player.PlayerRenderer.setupRotations");
    }
}
