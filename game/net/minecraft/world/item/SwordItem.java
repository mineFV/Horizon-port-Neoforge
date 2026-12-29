package net.minecraft.world.item;

/** The stand-in for the game's SwordItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class SwordItem extends net.minecraft.world.item.TieredItem {

    public SwordItem(net.minecraft.world.item.Tier p0, net.minecraft.world.item.Item.Properties p1) {
        super(p0, p1);
    }

    public SwordItem(net.minecraft.world.item.Tier p0, net.minecraft.world.item.Item.Properties p1, net.minecraft.world.item.component.Tool p2) {
        super(p0, p1);
    }

    public boolean hurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.hurtEnemy(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SwordItem.hurtEnemy");
    }

    public void postHurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) {
            super.postHurtEnemy(p0, p1, p2);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SwordItem.postHurtEnemy");
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SwordItem.canPerformAction");
    }

    public static net.minecraft.world.item.component.ItemAttributeModifiers createAttributes(net.minecraft.world.item.Tier p0, float p1, float p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SwordItem.createAttributes");
    }

    public static net.minecraft.world.item.component.ItemAttributeModifiers createAttributes(net.minecraft.world.item.Tier p0, int p1, float p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SwordItem.createAttributes");
    }

    public static net.minecraft.world.item.component.Tool createToolProperties() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SwordItem.createToolProperties");
    }

    public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonGames()) return super.canAttackBlock(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.SwordItem.canAttackBlock");
    }
}
