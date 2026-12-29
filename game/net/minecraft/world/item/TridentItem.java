package net.minecraft.world.item;

/** The stand-in for the game's TridentItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class TridentItem extends net.minecraft.world.item.Item implements net.minecraft.world.item.ProjectileItem {
    public static final int THROW_THRESHOLD_TIME = 10;
    public static final float BASE_DAMAGE = 8.0F;
    public static final float SHOOT_POWER = 2.5F;

    public TridentItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.use");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        if (horizonGames()) return super.getUseDuration(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getUseAnimation(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.getUseAnimation");
    }

    public void releaseUsing(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2, int p3) {
        if (horizonGames()) {
            super.releaseUsing(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.releaseUsing");
    }

    public net.minecraft.world.entity.projectile.Projectile asProjectile(net.minecraft.world.level.Level p0, net.minecraft.core.Position p1, net.minecraft.world.item.ItemStack p2, net.minecraft.core.Direction p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.asProjectile");
    }

    public boolean hurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) return super.hurtEnemy(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.hurtEnemy");
    }

    public void postHurtEnemy(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.entity.LivingEntity p2) {
        if (horizonGames()) {
            super.postHurtEnemy(p0, p1, p2);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.postHurtEnemy");
    }

    public boolean canPerformAction(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.ItemAbility p1) {
        if (horizonGames()) return super.canPerformAction(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.canPerformAction");
    }

    public static net.minecraft.world.item.component.ItemAttributeModifiers createAttributes() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.createAttributes");
    }

    public int getEnchantmentValue() {
        return 1;
    }

    public static net.minecraft.world.item.component.Tool createToolProperties() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.createToolProperties");
    }

    public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.world.level.Level p1, net.minecraft.core.BlockPos p2, net.minecraft.world.entity.player.Player p3) {
        if (horizonGames()) return super.canAttackBlock(p0, p1, p2, p3);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.TridentItem.canAttackBlock");
    }
}
