package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** The stand-in for the game's AgeableListModel: a model whose young have a bigger head for their body. */
public abstract class AgeableListModel<E extends Entity> extends EntityModel<E> {
    public final boolean scaleHead;
    public final float babyYHeadOffset;
    public final float babyZHeadOffset;
    public final float babyHeadScale;
    public final float babyBodyScale;
    public final float bodyYOffset;

    protected AgeableListModel(boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset) {
        this(scaleHead, babyYHeadOffset, babyZHeadOffset, 2.0F, 2.0F, 24.0F);
    }

    protected AgeableListModel(boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset, float babyHeadScale, float babyBodyScale, float bodyYOffset) {
        this(RenderType::entityCutoutNoCull, scaleHead, babyYHeadOffset, babyZHeadOffset, babyHeadScale, babyBodyScale, bodyYOffset);
    }

    protected AgeableListModel(Function<ResourceLocation, RenderType> renderType, boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset, float babyHeadScale, float babyBodyScale, float bodyYOffset) {
        super(renderType);
        this.scaleHead = scaleHead;
        this.babyYHeadOffset = babyYHeadOffset;
        this.babyZHeadOffset = babyZHeadOffset;
        this.babyHeadScale = babyHeadScale;
        this.babyBodyScale = babyBodyScale;
        this.bodyYOffset = bodyYOffset;
    }

    protected AgeableListModel() {
        this(false, 5.0F, 2.0F);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        // A young one's head and body are each made smaller, and put where they meet (observed: probe/client/ClientProbe).
        if (young) {
            poseStack.pushPose();
            if (scaleHead) {
                float much = 1.5F / babyHeadScale;
                poseStack.scale(much, much, much);
            }
            poseStack.translate(0.0F, babyYHeadOffset / 16.0F, babyZHeadOffset / 16.0F);
            for (ModelPart part : headParts()) part.render(poseStack, buffer, packedLight, packedOverlay, color);
            poseStack.popPose();
            poseStack.pushPose();
            float much = 1.0F / babyBodyScale;
            poseStack.scale(much, much, much);
            poseStack.translate(0.0F, bodyYOffset / 16.0F, 0.0F);
            for (ModelPart part : bodyParts()) part.render(poseStack, buffer, packedLight, packedOverlay, color);
            poseStack.popPose();
            return;
        }
        for (ModelPart part : headParts()) part.render(poseStack, buffer, packedLight, packedOverlay, color);
        for (ModelPart part : bodyParts()) part.render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    protected abstract Iterable<ModelPart> headParts();

    protected abstract Iterable<ModelPart> bodyParts();
}
