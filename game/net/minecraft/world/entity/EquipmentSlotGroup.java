package net.minecraft.world.entity;

/** The stand-in for the game's EquipmentSlotGroup: where something counts, by its name, and which slots it holds (observed: probe/MatcherProbe, AttributeProbe). */
public enum EquipmentSlotGroup implements net.minecraft.util.StringRepresentable {
    ANY, MAINHAND, OFFHAND, HAND, FEET, LEGS, CHEST, HEAD, ARMOR, BODY;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    public static EquipmentSlotGroup bySlot(EquipmentSlot slot) {
        return switch (slot) {
            case MAINHAND -> MAINHAND;
            case OFFHAND -> OFFHAND;
            case FEET -> FEET;
            case LEGS -> LEGS;
            case CHEST -> CHEST;
            case HEAD -> HEAD;
            case BODY -> BODY;
        };
    }

    public boolean test(EquipmentSlot slot) {
        return switch (this) {
            case ANY -> true;
            case HAND -> slot == EquipmentSlot.MAINHAND || slot == EquipmentSlot.OFFHAND;
            case ARMOR -> slot.isArmor();
            default -> this == bySlot(slot);
        };
    }
}
