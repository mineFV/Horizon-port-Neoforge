package net.minecraft.client.color.item;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.item.Item;

/** The stand-in for the game's ItemColors: the colours the mod gives its items; the game's own are Horizon's. */
public class ItemColors {
    private final Map<Item, ItemColor> colors = new HashMap<>();

    public void register(ItemColor color, ItemLike... of) {
        for (ItemLike one : of) colors.put(one.asItem(), color);
    }

    /** Not the game's: that item's; null when the mod gave it none. */
    public ItemColor horizonColor(Item of) {
        return colors.get(of);
    }
}
