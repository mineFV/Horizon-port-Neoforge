package net.minecraft.client.renderer.entity.layers;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.world.entity.LivingEntity;

/**
 * The stand-in for the game's HumanoidArmorLayer: the armour someone wears: drawn by Horizon, but what a mod's own layer draws; and over Horizon's mobs, whose armour it draws of its own game's alone,
 * a mod's (`horizonPieces`).
 */
public class HumanoidArmorLayer<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>> extends RenderLayer<T, M> {
    public final A innerModel;
    public final A outerModel;

    public HumanoidArmorLayer(RenderLayerParent<T, M> renderer, A innerModel, A outerModel, ModelManager modelManager) {
        super(renderer);
        this.innerModel = innerModel;
        this.outerModel = outerModel;
    }

    /** The armour's model for each slot, of a mob that Horizon draws none of a mod's over (HorizonWorn); null for any other. */
    public java.util.Map<net.minecraft.world.entity.EquipmentSlot, A> horizonPieces;

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, T livingEntity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw,
            float headPitch) {
        if (horizonPieces == null) return;
        for (java.util.Map.Entry<net.minecraft.world.entity.EquipmentSlot, A> piece : horizonPieces.entrySet()) {
            net.minecraft.world.entity.EquipmentSlot slot = piece.getKey();
            if (!(livingEntity.getItemBySlot(slot).getItem() instanceof net.minecraft.world.item.ArmorItem armor) || armor.getEquipmentSlot() != slot) continue;
            if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(armor).getNamespace().equals("minecraft")) continue;
            A model = piece.getValue();
            getParentModel().copyPropertiesTo(model);
            setPartVisibility(model, slot);
            for (net.minecraft.world.item.ArmorMaterial.Layer layer : armor.getMaterial().value().layers()) {
                com.mojang.blaze3d.vertex.VertexConsumer into = buffer.getBuffer(net.minecraft.client.renderer.RenderType.armorCutoutNoCull(layer.texture(slot == net.minecraft.world.entity.EquipmentSlot.LEGS)));
                model.renderToBuffer(poseStack, into, packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, -1);
            }
        }
    }

    /** What of an armour's model is shown for a piece of it, the rest hidden (observed: DrawProbe). */
    protected void setPartVisibility(A model, net.minecraft.world.entity.EquipmentSlot slot) {
        model.setAllVisible(false);
        switch (slot) {
            case HEAD -> model.head.visible = model.hat.visible = true;
            case CHEST -> model.body.visible = model.rightArm.visible = model.leftArm.visible = true;
            case LEGS -> model.body.visible = model.rightLeg.visible = model.leftLeg.visible = true;
            case FEET -> model.rightLeg.visible = model.leftLeg.visible = true;
            default -> {}
        }
    }
}
