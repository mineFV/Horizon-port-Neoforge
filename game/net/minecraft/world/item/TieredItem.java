package net.minecraft.world.item;

/** The stand-in for the game's TieredItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TieredItem extends net.minecraft.world.item.Item {
    /** What it was made with (observed: KindProbe). */
    private final net.minecraft.world.item.Tier getTier;

    public TieredItem(net.minecraft.world.item.Tier p0, net.minecraft.world.item.Item.Properties p1) {
        super(p1);
        getTier = p0;
    }

    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1) {
        if (horizonGames()) return super.isValidRepairItem(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TieredItem.isValidRepairItem");
    }

    public int getEnchantmentValue() {
        return getTier().getEnchantmentValue();
    }

    public net.minecraft.world.item.Tier getTier() {
        return getTier;
    }
}
