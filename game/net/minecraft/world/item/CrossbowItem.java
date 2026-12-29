package net.minecraft.world.item;

/** The stand-in for the game's CrossbowItem, from its signatures and what a server answered of it (essais' explore Kinds, tools/kinds.py): what it does besides refuses. */
public class CrossbowItem extends net.minecraft.world.item.ProjectileWeaponItem {
    public static final int DEFAULT_RANGE = 8;
    public static final float MOB_ARROW_POWER = 1.6F;

    public CrossbowItem(net.minecraft.world.item.Item.Properties p0) {
        super(p0);
    }

    public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> use(net.minecraft.world.level.Level p0, net.minecraft.world.entity.player.Player p1, net.minecraft.world.InteractionHand p2) {
        if (horizonGames()) return super.use(p0, p1, p2);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.use");
    }

    public void onUseTick(net.minecraft.world.level.Level p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.item.ItemStack p2, int p3) {
        if (horizonGames()) {
            super.onUseTick(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.onUseTick");
    }

    public boolean useOnRelease(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.useOnRelease");
    }

    public int getUseDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        if (horizonGames()) return super.getUseDuration(p0, p1);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.getUseDuration");
    }

    public net.minecraft.world.item.UseAnim getUseAnimation(net.minecraft.world.item.ItemStack p0) {
        if (horizonGames()) return super.getUseAnimation(p0);
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.getUseAnimation");
    }

    public void releaseUsing(net.minecraft.world.item.ItemStack p0, net.minecraft.world.level.Level p1, net.minecraft.world.entity.LivingEntity p2, int p3) {
        if (horizonGames()) {
            super.releaseUsing(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.releaseUsing");
    }

    public java.util.function.Predicate<net.minecraft.world.item.ItemStack> getSupportedHeldProjectiles() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.getSupportedHeldProjectiles");
    }

    public java.util.function.Predicate<net.minecraft.world.item.ItemStack> getAllSupportedProjectiles() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.getAllSupportedProjectiles");
    }

    public void appendHoverText(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.List<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
        if (horizonGames()) {
            super.appendHoverText(p0, p1, p2, p3);
            return;
        }
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.appendHoverText");
    }

    protected void shootProjectile(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.entity.projectile.Projectile p1, int p2, float p3, float p4, float p5, net.minecraft.world.entity.LivingEntity p6) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.shootProjectile");
    }

    public int getDefaultProjectileRange() {
        return 8;
    }

    protected net.minecraft.world.entity.projectile.Projectile createProjectile(net.minecraft.world.level.Level p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.item.ItemStack p2, net.minecraft.world.item.ItemStack p3, boolean p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.createProjectile");
    }

    protected int getDurabilityUse(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.getDurabilityUse");
    }

    public void performShooting(net.minecraft.world.level.Level p0, net.minecraft.world.entity.LivingEntity p1, net.minecraft.world.InteractionHand p2, net.minecraft.world.item.ItemStack p3, float p4, float p5, net.minecraft.world.entity.LivingEntity p6) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.performShooting");
    }

    public static boolean isCharged(net.minecraft.world.item.ItemStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.isCharged");
    }

    public static int getChargeDuration(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.LivingEntity p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.CrossbowItem.getChargeDuration");
    }
}
