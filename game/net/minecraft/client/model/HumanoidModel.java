package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/** The stand-in for the game's HumanoidModel: a body with a head, two arms and two legs, and how it walks, sits, swims, strikes and holds what it holds (after Horizon's mobs/anim.rs, MIT; compared:
 * probe/client/HumanoidProbe); under what the mod draws over one of Horizon's bodies, as Horizon has that one (HorizonWorn). */
public class HumanoidModel<T extends LivingEntity> extends AgeableListModel<T> implements ArmedModel, HeadedModel {
    public final ModelPart head;
    public final ModelPart hat;
    public final ModelPart body;
    public final ModelPart rightArm;
    public final ModelPart leftArm;
    public final ModelPart rightLeg;
    public final ModelPart leftLeg;
    public ArmPose leftArmPose = ArmPose.EMPTY;
    public ArmPose rightArmPose = ArmPose.EMPTY;
    public boolean crouching;
    public float swimAmount;

    public HumanoidModel(ModelPart root) {
        this(root, RenderType::entityCutoutNoCull);
    }

    public HumanoidModel(ModelPart root, Function<ResourceLocation, RenderType> renderType) {
        super(renderType, true, 16.0F, 0.0F, 2.0F, 2.0F, 24.0F);
        this.head = root.getChild("head");
        this.hat = root.getChild("hat");
        this.body = root.getChild("body");
        this.rightArm = root.getChild("right_arm");
        this.leftArm = root.getChild("left_arm");
        this.rightLeg = root.getChild("right_leg");
        this.leftLeg = root.getChild("left_leg");
    }

    @Override
    protected Iterable<ModelPart> headParts() {
        return List.of(head);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return List.of(body, rightArm, leftArm, rightLeg, leftLeg, hat);
    }

    public static final float OVERLAY_SCALE = 0.25F;
    public static final float HAT_OVERLAY_SCALE = 0.5F;
    public static final float LEGGINGS_OVERLAY_SCALE = -0.1F;
    public static final float TOOT_HORN_XROT_BASE = 1.4835298F;
    public static final float TOOT_HORN_YROT_BASE = (float) (Math.PI / 6);
    private static final float PI = (float) Math.PI;

    public static net.minecraft.client.model.geom.builders.MeshDefinition createMesh(net.minecraft.client.model.geom.builders.CubeDeformation cubeDeformation, float yOffset) {
        net.minecraft.client.model.geom.builders.MeshDefinition mesh = new net.minecraft.client.model.geom.builders.MeshDefinition();
        net.minecraft.client.model.geom.builders.PartDefinition root = mesh.getRoot();
        box(root, "head", 0, 0, false, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, cubeDeformation, 0.0F, 0.0F + yOffset);
        box(root, "hat", 32, 0, false, -4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, cubeDeformation.extend(0.5F), 0.0F, 0.0F + yOffset);
        box(root, "body", 16, 16, false, -4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, cubeDeformation, 0.0F, 0.0F + yOffset);
        box(root, "right_arm", 40, 16, false, -3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation, -5.0F, 2.0F + yOffset);
        box(root, "left_arm", 40, 16, true, -1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation, 5.0F, 2.0F + yOffset);
        box(root, "right_leg", 0, 16, false, -2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation, -1.9F, 12.0F + yOffset);
        box(root, "left_leg", 0, 16, true, -2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, cubeDeformation, 1.9F, 12.0F + yOffset);
        return mesh;
    }

    private static void box(net.minecraft.client.model.geom.builders.PartDefinition root, String name, int u, int v, boolean mirror, float x, float y, float z, float w, float h, float d,
            net.minecraft.client.model.geom.builders.CubeDeformation larger, float atX, float atY) {
        root.addOrReplaceChild(name, net.minecraft.client.model.geom.builders.CubeListBuilder.create().texOffs(u, v).mirror(mirror).addBox(x, y, z, w, h, d, larger),
                net.minecraft.client.model.geom.PartPose.offset(atX, atY, 0.0F));
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        swimAmount = entity.getSwimAmount(partialTick);
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (net.minecraft.client.HorizonWorn.posed(this)) return;
        boolean glides = entity.getFallFlyingTicks() > 4, swims = entity.isVisuallySwimming();
        head.yRot = netHeadYaw * (PI / 180.0F);
        if (glides) head.xRot = -PI / 4.0F;
        else if (swimAmount > 0.0F) head.xRot = rotlerpRad(swimAmount, head.xRot, swims ? -PI / 4.0F : headPitch * (PI / 180.0F));
        else head.xRot = headPitch * (PI / 180.0F);
        body.yRot = 0.0F;
        rightArm.z = 0.0F;
        rightArm.x = -5.0F;
        leftArm.z = 0.0F;
        leftArm.x = 5.0F;
        float slower = 1.0F;
        if (glides) {
            slower = (float) entity.getDeltaMovement().lengthSqr() / 0.2F;
            slower *= slower * slower;
        }
        if (slower < 1.0F) slower = 1.0F;
        rightArm.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F + PI) * 2.0F * limbSwingAmount * 0.5F / slower;
        leftArm.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F / slower;
        rightArm.zRot = 0.0F;
        leftArm.zRot = 0.0F;
        rightLeg.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount / slower;
        leftLeg.xRot = net.minecraft.util.Mth.cos(limbSwing * 0.6662F + PI) * 1.4F * limbSwingAmount / slower;
        rightLeg.yRot = 0.005F;
        leftLeg.yRot = -0.005F;
        rightLeg.zRot = 0.005F;
        leftLeg.zRot = -0.005F;
        if (riding) {
            rightArm.xRot += -PI / 5.0F;
            leftArm.xRot += -PI / 5.0F;
            rightLeg.xRot = -1.4137167F;
            rightLeg.yRot = PI / 10.0F;
            rightLeg.zRot = 0.07853982F;
            leftLeg.xRot = -1.4137167F;
            leftLeg.yRot = -PI / 10.0F;
            leftLeg.zRot = -0.07853982F;
        }
        rightArm.yRot = 0.0F;
        leftArm.yRot = 0.0F;
        boolean rightHanded = entity.getMainArm() == HumanoidArm.RIGHT;
        if (entity.isUsingItem()) {
            boolean main = entity.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND;
            if (main == rightHanded) poseRightArm(entity);
            else poseLeftArm(entity);
        } else if (rightHanded == (rightHanded ? leftArmPose : rightArmPose).isTwoHanded()) {
            // The other hand's first, unless what it holds takes both.
            poseRightArm(entity);
            poseLeftArm(entity);
        } else {
            poseLeftArm(entity);
            poseRightArm(entity);
        }
        setupAttackAnimation(entity, ageInTicks);
        if (crouching) {
            body.xRot = 0.5F;
            rightArm.xRot += 0.4F;
            leftArm.xRot += 0.4F;
            rightLeg.z = 4.0F;
            leftLeg.z = 4.0F;
            rightLeg.y = 12.2F;
            leftLeg.y = 12.2F;
            head.y = 4.2F;
            body.y = 3.2F;
            leftArm.y = 5.2F;
            rightArm.y = 5.2F;
        } else {
            body.xRot = 0.0F;
            rightLeg.z = 0.0F;
            leftLeg.z = 0.0F;
            rightLeg.y = 12.0F;
            leftLeg.y = 12.0F;
            head.y = 0.0F;
            body.y = 0.0F;
            leftArm.y = 2.0F;
            rightArm.y = 2.0F;
        }
        if (rightArmPose != ArmPose.SPYGLASS) AnimationUtils.bobModelPart(rightArm, ageInTicks, 1.0F);
        if (leftArmPose != ArmPose.SPYGLASS) AnimationUtils.bobModelPart(leftArm, ageInTicks, -1.0F);
        if (swimAmount > 0.0F) swims(entity, limbSwing);
        hat.copyFrom(head);
    }

    /** Both arms' stroke, over twenty-six of its walk's, and a slow kick. */
    private void swims(T entity, float limbSwing) {
        float at = limbSwing % 26.0F;
        HumanoidArm strikes = attackArm(entity);
        float right = strikes == HumanoidArm.RIGHT && attackTime > 0.0F ? 0.0F : swimAmount, left = strikes == HumanoidArm.LEFT && attackTime > 0.0F ? 0.0F : swimAmount;
        if (!entity.isUsingItem()) {
            if (at < 14.0F) {
                float stroke = 1.8707964F * reach(at) / reach(14.0F);
                strokes(left, right, 0.0F, PI + stroke, PI - stroke);
            } else if (at >= 14.0F && at < 22.0F) {
                float part = (at - 14.0F) / 8.0F;
                strokes(left, right, PI / 2.0F * part, 5.012389F - 1.8707964F * part, 1.2707963F + 1.8707964F * part);
            } else if (at >= 22.0F && at < 26.0F) {
                float part = (at - 22.0F) / 4.0F;
                strokes(left, right, PI / 2.0F - PI / 2.0F * part, PI, PI);
            }
        }
        leftLeg.xRot = net.minecraft.util.Mth.lerp(swimAmount, leftLeg.xRot, 0.3F * net.minecraft.util.Mth.cos(limbSwing * 0.33333334F + PI));
        rightLeg.xRot = net.minecraft.util.Mth.lerp(swimAmount, rightLeg.xRot, 0.3F * net.minecraft.util.Mth.cos(limbSwing * 0.33333334F));
    }

    private void strokes(float left, float right, float x, float leftZ, float rightZ) {
        leftArm.xRot = rotlerpRad(left, leftArm.xRot, x);
        rightArm.xRot = net.minecraft.util.Mth.lerp(right, rightArm.xRot, x);
        leftArm.yRot = rotlerpRad(left, leftArm.yRot, PI);
        rightArm.yRot = net.minecraft.util.Mth.lerp(right, rightArm.yRot, PI);
        leftArm.zRot = rotlerpRad(left, leftArm.zRot, leftZ);
        rightArm.zRot = net.minecraft.util.Mth.lerp(right, rightArm.zRot, rightZ);
    }

    private static float reach(float at) {
        return -65.0F * at + at * at;
    }

    private void poseRightArm(T entity) {
        poseArm(entity, rightArmPose, true);
    }

    private void poseLeftArm(T entity) {
        poseArm(entity, leftArmPose, false);
    }

    private void poseArm(T entity, ArmPose pose, boolean right) {
        ModelPart arm = right ? rightArm : leftArm;
        if (pose == ArmPose.EMPTY) arm.yRot = 0.0F;
        else if (pose == ArmPose.ITEM) {
            arm.xRot = arm.xRot * 0.5F - PI / 10.0F;
            arm.yRot = 0.0F;
        } else if (pose == ArmPose.BLOCK) {
            arm.xRot = arm.xRot * 0.5F - 0.9424779F + net.minecraft.util.Mth.clamp(head.xRot, -1.3962634F, 0.43633232F);
            arm.yRot = (right ? -30.0F : 30.0F) * (PI / 180.0F) + net.minecraft.util.Mth.clamp(head.yRot, -PI / 6.0F, PI / 6.0F);
        } else if (pose == ArmPose.BOW_AND_ARROW) {
            rightArm.yRot = right ? -0.1F + head.yRot : -0.1F + head.yRot - 0.4F;
            leftArm.yRot = right ? 0.1F + head.yRot + 0.4F : 0.1F + head.yRot;
            rightArm.xRot = -PI / 2.0F + head.xRot;
            leftArm.xRot = -PI / 2.0F + head.xRot;
        } else if (pose == ArmPose.THROW_SPEAR) {
            arm.xRot = arm.xRot * 0.5F - PI;
            arm.yRot = 0.0F;
        } else if (pose == ArmPose.CROSSBOW_CHARGE) AnimationUtils.animateCrossbowCharge(rightArm, leftArm, entity, right);
        else if (pose == ArmPose.CROSSBOW_HOLD) AnimationUtils.animateCrossbowHold(rightArm, leftArm, head, right);
        else if (pose == ArmPose.SPYGLASS) {
            arm.xRot = net.minecraft.util.Mth.clamp(head.xRot - 1.9198622F - (entity.isCrouching() ? PI / 12.0F : 0.0F), -2.4F, 3.3F);
            arm.yRot = head.yRot + (right ? -PI / 12.0F : PI / 12.0F);
        } else if (pose == ArmPose.TOOT_HORN) {
            arm.xRot = net.minecraft.util.Mth.clamp(head.xRot, -1.2F, 1.2F) - TOOT_HORN_XROT_BASE;
            arm.yRot = head.yRot + (right ? -TOOT_HORN_YROT_BASE : TOOT_HORN_YROT_BASE);
        } else if (pose == ArmPose.BRUSH) {
            arm.xRot = arm.xRot * 0.5F - PI / 5.0F;
            arm.yRot = 0.0F;
        } else pose.applyTransform(this, entity, right ? HumanoidArm.RIGHT : HumanoidArm.LEFT);
    }

    protected void setupAttackAnimation(T livingEntity, float ageInTicks) {
        if (attackTime <= 0.0F) return;
        HumanoidArm side = attackArm(livingEntity);
        ModelPart arm = getArm(side);
        body.yRot = net.minecraft.util.Mth.sin(net.minecraft.util.Mth.sqrt(attackTime) * (PI * 2.0F)) * 0.2F;
        if (side == HumanoidArm.LEFT) body.yRot *= -1.0F;
        rightArm.z = net.minecraft.util.Mth.sin(body.yRot) * 5.0F;
        rightArm.x = -net.minecraft.util.Mth.cos(body.yRot) * 5.0F;
        leftArm.z = -net.minecraft.util.Mth.sin(body.yRot) * 5.0F;
        leftArm.x = net.minecraft.util.Mth.cos(body.yRot) * 5.0F;
        rightArm.yRot += body.yRot;
        leftArm.yRot += body.yRot;
        leftArm.xRot += body.yRot;
        float left = 1.0F - attackTime;
        left *= left;
        left *= left;
        float swings = net.minecraft.util.Mth.sin((1.0F - left) * PI), dips = net.minecraft.util.Mth.sin(attackTime * PI) * -(head.xRot - 0.7F) * 0.75F;
        arm.xRot -= swings * 1.2F + dips;
        arm.yRot += body.yRot * 2.0F;
        arm.zRot += net.minecraft.util.Mth.sin(attackTime * PI) * -0.4F;
    }

    protected float rotlerpRad(float angle, float maxAngle, float mul) {
        float turn = (mul - maxAngle) % (PI * 2.0F);
        if (turn < -PI) turn += PI * 2.0F;
        if (turn >= PI) turn -= PI * 2.0F;
        return maxAngle + angle * turn;
    }

    private HumanoidArm attackArm(T entity) {
        HumanoidArm main = entity.getMainArm();
        return entity.swingingArm == net.minecraft.world.InteractionHand.MAIN_HAND ? main : main.getOpposite();
    }

    public void copyPropertiesTo(HumanoidModel<T> model) {
        super.copyPropertiesTo(model);
        model.leftArmPose = leftArmPose;
        model.rightArmPose = rightArmPose;
        model.crouching = crouching;
        model.head.copyFrom(head);
        model.hat.copyFrom(hat);
        model.body.copyFrom(body);
        model.rightArm.copyFrom(rightArm);
        model.leftArm.copyFrom(leftArm);
        model.rightLeg.copyFrom(rightLeg);
        model.leftLeg.copyFrom(leftLeg);
    }

    public void setAllVisible(boolean visible) {
        head.visible = visible;
        hat.visible = visible;
        body.visible = visible;
        rightArm.visible = visible;
        leftArm.visible = visible;
        rightLeg.visible = visible;
        leftLeg.visible = visible;
    }

    @Override
    public void translateToHand(HumanoidArm side, PoseStack poseStack) {
        getArm(side).translateAndRotate(poseStack);
    }

    protected ModelPart getArm(HumanoidArm side) {
        return side == HumanoidArm.LEFT ? leftArm : rightArm;
    }

    @Override
    public ModelPart getHead() {
        return head;
    }

    /** The stand-in for HumanoidModel.ArmPose: what an arm does; with two hands or one. */
    public enum ArmPose implements net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
        EMPTY(false), ITEM(false), BLOCK(false), BOW_AND_ARROW(true), THROW_SPEAR(false), CROSSBOW_CHARGE(true), CROSSBOW_HOLD(true), SPYGLASS(false), TOOT_HORN(false), BRUSH(false);

        private final boolean twoHanded;

        ArmPose(boolean twoHanded) {
            this.twoHanded = twoHanded;
        }

        public boolean isTwoHanded() {
            return twoHanded;
        }

        /** One of a mod's own moves the arms itself. TODO: what its extension says (IArmPoseTransformer) isn't read. */
        public <T extends LivingEntity> void applyTransform(HumanoidModel<T> model, T entity, HumanoidArm arm) {}
    }
}
