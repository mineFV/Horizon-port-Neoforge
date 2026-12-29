package net.minecraft.world.item;

/** The stand-in for the game's DiggerItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class DiggerItem extends net.minecraft.world.item.TieredItem {

    public DiggerItem(net.minecraft.world.item.Tier p0, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> p1, net.minecraft.world.item.Item.Properties p2) {
        super(p0, p2);
    }

    public boolean hurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.hurtEnemy(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DiggerItem.hurtEnemy");
    }

    public void postHurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) {
            super.postHurtEnemy(p0, p1, p2);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DiggerItem.postHurtEnemy");
    }

    public static net.minecraft.world.item.component.ItemAttributeModifiers createAttributes(net.minecraft.world.item.Tier p0, float p1, float p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.DiggerItem.createAttributes");
    }
}
