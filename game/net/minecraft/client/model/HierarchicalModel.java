package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3f;

/** The stand-in for the game's HierarchicalModel: a model that is one part and those under it, moved by animations, after Horizon's mobs/keyframes.rs (MIT; compared: probe/client/ClientProbe). */
public abstract class HierarchicalModel<E extends Entity> extends EntityModel<E> {
    private static final Vector3f CACHE = new Vector3f();

    public HierarchicalModel() {
        this(RenderType::entityCutoutNoCull);
    }

    public HierarchicalModel(Function<ResourceLocation, RenderType> renderType) {
        super(renderType);
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        root().render(poseStack, buffer, packedLight, packedOverlay, color);
    }

    public abstract ModelPart root();

    public Optional<ModelPart> getAnyDescendantWithName(String name) {
        if (name.equals("root")) return Optional.of(root());
        return root().getAllParts().filter(part -> part.hasChild(name)).findFirst().map(part -> part.getChild(name));
    }

    protected void animate(AnimationState animationState, AnimationDefinition animationDefinition, float ageInTicks) {
        animate(animationState, animationDefinition, ageInTicks, 1.0F);
    }

    protected void animateWalk(AnimationDefinition animationDefinition, float limbSwing, float limbSwingAmount, float maxAnimationSpeed, float animationScaleFactor) {
        KeyframeAnimations.animate(this, animationDefinition, (long) (limbSwing * 50.0F * maxAnimationSpeed), Math.min(limbSwingAmount * animationScaleFactor, 1.0F), CACHE);
    }

    protected void animate(AnimationState animationState, AnimationDefinition animationDefinition, float ageInTicks, float speed) {
        animationState.updateTime(ageInTicks, speed);
        animationState.ifStarted(started -> KeyframeAnimations.animate(this, animationDefinition, started.getAccumulatedTime(), 1.0F, CACHE));
    }

    protected void applyStatic(AnimationDefinition animationDefinition) {
        KeyframeAnimations.animate(this, animationDefinition, 0L, 1.0F, CACHE);
    }
}
