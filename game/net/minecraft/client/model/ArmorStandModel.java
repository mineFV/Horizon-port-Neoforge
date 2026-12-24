package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.decoration.ArmorStand;

/** The stand-in for the game's ArmorStandModel: a body and its sticks. */
public class ArmorStandModel extends ArmorStandArmorModel {
    public final ModelPart rightBodyStick;
    public final ModelPart leftBodyStick;
    public final ModelPart shoulderStick;
    public final ModelPart basePlate;

    public ArmorStandModel(ModelPart root) {
        super(root);
        this.rightBodyStick = root.getChild("right_body_stick");
        this.leftBodyStick = root.getChild("left_body_stick");
        this.shoulderStick = root.getChild("shoulder_stick");
        this.basePlate = root.getChild("base_plate");
        this.hat.visible = false;
    }

    @Override
    public void prepareMobModel(ArmorStand entity, float limbSwing, float limbSwingAmount, float partialTick) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.ArmorStandModel.prepareMobModel");
    }

    @Override
    public void setupAnim(ArmorStand entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.ArmorStandModel.setupAnim");
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return List.of(body, rightArm, leftArm, rightLeg, leftLeg, hat, rightBodyStick, leftBodyStick, shoulderStick, basePlate);
    }

    @Override
    public void translateToHand(HumanoidArm side, PoseStack poseStack) {
        ModelPart arm = getArm(side);
        boolean was = arm.visible;
        arm.visible = true;
        super.translateToHand(side, poseStack);
        arm.visible = was;
    }
}
