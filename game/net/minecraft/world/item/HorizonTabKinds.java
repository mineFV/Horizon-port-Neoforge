package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Not the game's: stacks in the order they came, one of each kind, an item and its components, whatever its count (what a creative tab holds). No collection of its own: every one there is may be asked by any iteration of the mod's,
 * and comparing stacks reaches the whole of the items.
 */
final class HorizonTabKinds {
    private final List<ItemStack> stacks = new ArrayList<>();
    private final Map<Integer, List<ItemStack>> byHash = new HashMap<>();

    boolean has(ItemStack stack) {
        List<ItemStack> alike = byHash.get(ItemStack.hashItemAndComponents(stack));
        if (alike != null) for (ItemStack other : alike) if (ItemStack.isSameItemSameComponents(stack, other)) return true;
        return false;
    }

    void add(ItemStack stack) {
        if (has(stack)) return;
        stacks.add(stack);
        byHash.computeIfAbsent(ItemStack.hashItemAndComponents(stack), hash -> new ArrayList<>()).add(stack);
    }

    List<ItemStack> all() {
        return Collections.unmodifiableList(stacks);
    }
}
