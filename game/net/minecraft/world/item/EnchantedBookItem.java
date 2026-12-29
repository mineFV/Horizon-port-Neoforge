package net.minecraft.world.item;

/** The stand-in for the game's EnchantedBookItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class EnchantedBookItem extends net.minecraft.world.item.Item {

    public EnchantedBookItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public boolean isEnchantable(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.isEnchantable(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.EnchantedBookItem.isEnchantable");
    }
}
