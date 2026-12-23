package net.minecraft.world.entity;

/** The stand-in for the game's LivingEntity: the type alone (entities aren't modelled). */
public abstract class LivingEntity extends Entity implements Attackable, net.neoforged.neoforge.common.extensions.ILivingEntityExtension {
    protected LivingEntity() {}

    public net.minecraft.world.item.ItemStack getMainHandItem() {
        return getItemBySlot(EquipmentSlot.MAINHAND);
    }

    public net.minecraft.world.item.ItemStack getOffhandItem() {
        return getItemBySlot(EquipmentSlot.OFFHAND);
    }

    public net.minecraft.world.item.ItemStack getItemInHand(net.minecraft.world.InteractionHand hand) {
        return getItemBySlot(hand == net.minecraft.world.InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    public void setItemInHand(net.minecraft.world.InteractionHand hand, net.minecraft.world.item.ItemStack stack) {
        setItemSlot(hand == net.minecraft.world.InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, stack);
    }

    /** Not modelled: an entity's equipment. */
    public void setItemSlot(EquipmentSlot slot, net.minecraft.world.item.ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.LivingEntity.setItemSlot");
    }

    /** Not modelled: an entity's attributes, but a player's as Horizon has them (HorizonPlayer). */
    public double getAttributeValue(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.LivingEntity.getAttributeValue");
    }

    public boolean hasInfiniteMaterials() {
        return false;
    }

    /** Not modelled: an entity's equipment. */
    public net.minecraft.world.item.ItemStack getItemBySlot(EquipmentSlot slot) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.LivingEntity.getItemBySlot");
    }

    public EquipmentSlot getEquipmentSlotForItem(net.minecraft.world.item.ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.LivingEntity.getEquipmentSlotForItem");
    }
}
