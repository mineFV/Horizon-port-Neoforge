package net.minecraft.world.item;

/** The stand-in for the game's Equipable: something worn, and where. */
public interface Equipable {
    net.minecraft.world.entity.EquipmentSlot getEquipmentSlot();
}
