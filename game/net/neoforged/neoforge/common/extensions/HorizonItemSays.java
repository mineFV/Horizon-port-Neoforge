package net.neoforged.neoforge.common.extensions;

import net.minecraft.world.item.ItemStack;

/** Not NeoForge's: what its item extension answers of the game's own items, by their ids. */
final class HorizonItemSays {
    private HorizonItemSays() {}

    static boolean is(ItemStack stack, String... ids) {
        String id = String.valueOf(stack.getItem().horizonId());
        for (String one : ids) if (one.equals(id)) return true;
        return false;
    }
}
