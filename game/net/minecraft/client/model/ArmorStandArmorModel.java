package net.minecraft.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.decoration.ArmorStand;

/** The stand-in for the game's ArmorStandArmorModel: how it stands is Horizon's. */
public class ArmorStandArmorModel extends HumanoidModel<ArmorStand> {
    public ArmorStandArmorModel(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(ArmorStand entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.ArmorStandArmorModel.setupAnim");
    }
}
