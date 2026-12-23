package net.minecraft.world.entity;

/** The stand-in for the game's EquipmentSlotGroup: where something counts, by its name (observed: probe/MatcherProbe). */
public enum EquipmentSlotGroup implements net.minecraft.util.StringRepresentable {
    ANY, MAINHAND, OFFHAND, HAND, FEET, LEGS, CHEST, HEAD, ARMOR, BODY;

    public java.lang.String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }
}
