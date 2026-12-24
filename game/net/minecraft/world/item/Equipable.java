package net.minecraft.world.item;

/** The stand-in for the game's Equipable: something worn, and where. */
public interface Equipable {
    net.minecraft.world.entity.EquipmentSlot getEquipmentSlot();

    default net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> getEquipSound() {
        return net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_GENERIC;
    }

    /** What a stack is worn as: its item, or its item's block; null for none. The game's own items aren't of their classes here: none of theirs. */
    static Equipable get(ItemStack stack) {
        if (stack.getItem() instanceof Equipable own) return own;
        return stack.getItem() instanceof BlockItem item && item.getBlock() instanceof Equipable block ? block : null;
    }
}
