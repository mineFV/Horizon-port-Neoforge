package net.minecraft.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.HumanoidArm;

/** The stand-in for the game's ArmedModel. */
public interface ArmedModel {
    void translateToHand(HumanoidArm side, PoseStack poseStack);
}
