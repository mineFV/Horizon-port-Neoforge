package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/** The stand-in for the game's PlayerModel: a player's body and what is over it: sleeves, trousers, a jacket. */
public class PlayerModel<T extends LivingEntity> extends HumanoidModel<T> {
    public final ModelPart leftSleeve;
    public final ModelPart rightSleeve;
    public final ModelPart leftPants;
    public final ModelPart rightPants;
    public final ModelPart jacket;
    public final ModelPart cloak;
    public final ModelPart ear;
    private final boolean slim;

    public PlayerModel(ModelPart root, boolean slim) {
        super(root, RenderType::entityTranslucent);
        this.slim = slim;
        this.ear = root.getChild("ear");
        this.cloak = root.getChild("cloak");
        this.leftSleeve = root.getChild("left_sleeve");
        this.rightSleeve = root.getChild("right_sleeve");
        this.leftPants = root.getChild("left_pants");
        this.rightPants = root.getChild("right_pants");
        this.jacket = root.getChild("jacket");
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        return List.of(body, rightArm, leftArm, rightLeg, leftLeg, hat, leftPants, rightPants, leftSleeve, rightSleeve, jacket);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        if (!net.minecraft.client.HorizonWorn.posed(this)) throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.PlayerModel.setupAnim");
    }

    @Override
    public void setAllVisible(boolean visible) {
        super.setAllVisible(visible);
        leftSleeve.visible = visible;
        rightSleeve.visible = visible;
        leftPants.visible = visible;
        rightPants.visible = visible;
        jacket.visible = visible;
        cloak.visible = visible;
        ear.visible = visible;
    }

    @Override
    public void translateToHand(HumanoidArm side, PoseStack poseStack) {
        ModelPart arm = getArm(side);
        if (!slim) {
            arm.translateAndRotate(poseStack);
            return;
        }
        float by = 0.5F * (float) (side == HumanoidArm.RIGHT ? 1 : -1);
        arm.x += by;
        arm.translateAndRotate(poseStack);
        arm.x -= by;
    }
}
