package net.minecraft.world.item;

/** The stand-in for the game's TieredItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TieredItem extends net.minecraft.world.item.Item {

    public TieredItem(net.minecraft.world.item.Tier p0, net.minecraft.world.item.Item.Properties p1) {
        super(p1);
    }

    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TieredItem.isValidRepairItem");
    }

    public int getEnchantmentValue() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TieredItem.getEnchantmentValue");
    }

    public net.minecraft.world.item.Tier getTier() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TieredItem.getTier");
    }
}
