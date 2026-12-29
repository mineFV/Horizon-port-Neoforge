package net.minecraft.world.item;

/** The stand-in for the game's ChorusFruitItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class ChorusFruitItem extends net.minecraft.world.item.Item {

    public ChorusFruitItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.item.ItemStack finishUsingItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.finishUsingItem(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.ChorusFruitItem.finishUsingItem");
    }
}
