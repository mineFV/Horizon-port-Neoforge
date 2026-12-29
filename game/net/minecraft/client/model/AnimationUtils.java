package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CrossbowItem;

/** The stand-in for the game's AnimationUtils: how arms move that hold a crossbow, a weapon, or nothing (after Horizon's mobs/anim.rs, MIT; compared: probe/client/HumanoidProbe). */
public class AnimationUtils {
    private static final float PI = (float) Math.PI;

    public AnimationUtils() {}

    public static void animateCrossbowHold(ModelPart rightArm, ModelPart leftArm, ModelPart head, boolean rightHanded) {
        ModelPart holds = rightHanded ? rightArm : leftArm, shoots = rightHanded ? leftArm : rightArm;
        holds.yRot = (rightHanded ? -0.3F : 0.3F) + head.yRot;
        shoots.yRot = (rightHanded ? 0.6F : -0.6F) + head.yRot;
        holds.xRot = -PI / 2.0F + head.xRot + 0.1F;
        shoots.xRot = -1.5F + head.xRot;
    }

    public static void animateCrossbowCharge(ModelPart rightArm, ModelPart leftArm, LivingEntity livingEntity, boolean rightHanded) {
        ModelPart holds = rightHanded ? rightArm : leftArm, pulls = rightHanded ? leftArm : rightArm;
        holds.yRot = rightHanded ? -0.8F : 0.8F;
        holds.xRot = -0.97079635F;
        pulls.xRot = holds.xRot;
        float most = CrossbowItem.getChargeDuration(livingEntity.getUseItem(), livingEntity);
        float drawn = Mth.clamp(livingEntity.getTicksUsingItem(), 0.0F, most) / most;
        pulls.yRot = Mth.lerp(drawn, 0.4F, 0.85F) * (rightHanded ? 1 : -1);
        pulls.xRot = Mth.lerp(drawn, pulls.xRot, -PI / 2.0F);
    }

    public static <T extends Mob> void swingWeaponDown(ModelPart rightArm, ModelPart leftArm, T mob, float attackTime, float ageInTicks) {
        float out = Mth.sin(attackTime * PI), down = Mth.sin((1.0F - (1.0F - attackTime) * (1.0F - attackTime)) * PI);
        rightArm.zRot = 0.0F;
        leftArm.zRot = 0.0F;
        rightArm.yRot = PI / 20.0F;
        leftArm.yRot = -PI / 20.0F;
        boolean right = mob.getMainArm() == HumanoidArm.RIGHT;
        ModelPart main = right ? rightArm : leftArm, other = right ? leftArm : rightArm;
        main.xRot = -1.8849558F + Mth.cos(ageInTicks * 0.09F) * 0.15F;
        other.xRot = Mth.cos(ageInTicks * 0.19F) * 0.5F;
        main.xRot += out * 2.2F - down * 0.4F;
        other.xRot += out * 1.2F - down * 0.4F;
        bobArms(rightArm, leftArm, ageInTicks);
    }

    public static void bobModelPart(ModelPart modelPart, float ageInTicks, float multiplier) {
        modelPart.zRot += multiplier * (Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F);
        modelPart.xRot += multiplier * Mth.sin(ageInTicks * 0.067F) * 0.05F;
    }

    public static void bobArms(ModelPart rightArm, ModelPart leftArm, float ageInTicks) {
        bobModelPart(rightArm, ageInTicks, 1.0F);
        bobModelPart(leftArm, ageInTicks, -1.0F);
    }

    public static void animateZombieArms(ModelPart leftArm, ModelPart rightArm, boolean isAggressive, float attackTime, float ageInTicks) {
        float out = Mth.sin(attackTime * PI), down = Mth.sin((1.0F - (1.0F - attackTime) * (1.0F - attackTime)) * PI);
        rightArm.zRot = 0.0F;
        leftArm.zRot = 0.0F;
        rightArm.yRot = -(0.1F - out * 0.6F);
        leftArm.yRot = 0.1F - out * 0.6F;
        float raised = -PI / (isAggressive ? 1.5F : 2.25F);
        rightArm.xRot = raised;
        leftArm.xRot = raised;
        rightArm.xRot += out * 1.2F - down * 0.4F;
        leftArm.xRot += out * 1.2F - down * 0.4F;
        bobArms(rightArm, leftArm, ageInTicks);
    }
}
