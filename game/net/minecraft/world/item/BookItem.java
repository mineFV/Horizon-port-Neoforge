package net.minecraft.world.item;

/** The stand-in for the game's BookItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class BookItem extends net.minecraft.world.item.Item {

    public BookItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public boolean isEnchantable(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BookItem.isEnchantable");
    }

    public int getEnchantmentValue() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.BookItem.getEnchantmentValue");
    }
}
