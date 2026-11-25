package net.minecraft.world.entity;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public enum EquipmentSlotGroup implements net.minecraft.util.StringRepresentable {
    ANY, MAINHAND, OFFHAND, HAND, FEET, LEGS, CHEST, HEAD, ARMOR, BODY;

    public java.lang.String getSerializedName() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.EquipmentSlotGroup.getSerializedName");
    }
}
