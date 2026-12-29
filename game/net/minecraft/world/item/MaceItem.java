package net.minecraft.world.item;

/** The stand-in for the game's MaceItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class MaceItem extends net.minecraft.world.item.Item {
    public static final float SMASH_ATTACK_FALL_THRESHOLD = 1.5F;
    public static final float SMASH_ATTACK_KNOCKBACK_RADIUS = 3.5F;

    public MaceItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public float getAttackDamageBonus(net.minecraft.world.entity.Entity p0, float p1, net.minecraft.world.damagesource.DamageSource p2) {
        if (horizonGames()) return super.getAttackDamageBonus(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.getAttackDamageBonus");
    }

    public boolean hurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.hurtEnemy(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.hurtEnemy");
    }

    public void postHurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) {
            super.postHurtEnemy(p0, p1, p2);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.postHurtEnemy");
    }

    public static net.minecraft.world.item.component.ItemAttributeModifiers createAttributes() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.createAttributes");
    }

    public boolean isValidRepairItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1) {
        if (horizonGames()) return super.isValidRepairItem(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.isValidRepairItem");
    }

    public int getEnchantmentValue() {
        return 15;
    }

    public static net.minecraft.world.item.component.Tool createToolProperties() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.createToolProperties");
    }

    public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonGames()) return super.canAttackBlock(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.canAttackBlock");
    }

    public static boolean canSmashAttack(net.minecraft.world.entity.LivingEntity p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.MaceItem.canSmashAttack");
    }
}
