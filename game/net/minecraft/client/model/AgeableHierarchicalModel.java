package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Function;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** The stand-in for the game's AgeableHierarchicalModel: one that is drawn smaller while it is young (compared: probe/client/ClientProbe). */
public abstract class AgeableHierarchicalModel<E extends Entity> extends HierarchicalModel<E> {
    private final float youngScaleFactor;
    private final float bodyYOffset;

    public AgeableHierarchicalModel(float youngScaleFactor, float bodyYOffset) {
        this(youngScaleFactor, bodyYOffset, RenderType::entityCutoutNoCull);
    }

    public AgeableHierarchicalModel(float youngScaleFactor, float bodyYOffset, Function<ResourceLocation, RenderType> renderType) {
        super(renderType);
        this.youngScaleFactor = youngScaleFactor;
        this.bodyYOffset = bodyYOffset;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        if (!young) {
            root().render(poseStack, buffer, packedLight, packedOverlay, color);
            return;
        }
        poseStack.pushPose();
        poseStack.scale(youngScaleFactor, youngScaleFactor, youngScaleFactor);
        poseStack.translate(0.0F, bodyYOffset / 16.0F, 0.0F);
        root().render(poseStack, buffer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }
}
