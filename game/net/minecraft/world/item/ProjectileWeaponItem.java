package net.minecraft.world.item;

/**
 * The stand-in for the game's ProjectileWeaponItem, an item that shoots what it is loaded with (a bow, a crossbow):
 * made as an item is, from its properties, its constructor adding nothing to them (observed with a bow). What it does
 * in a world (which projectiles it takes, drawing, shooting) isn't modelled, so not declared.
 */
public abstract class ProjectileWeaponItem extends Item {
    public ProjectileWeaponItem(Item.Properties properties) {
        super(properties);
    }

    /** How well it takes enchantments (observed: probe/EnchantProbe). */
    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    /** What it shoots goes. */
    protected void shoot(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.LivingEntity shooter, net.minecraft.world.InteractionHand hand, ItemStack weapon, java.util.List<ItemStack> projectileItems,
            float velocity, float inaccuracy, boolean isCrit, net.minecraft.world.entity.LivingEntity target) {
        for (ItemStack one : projectileItems) if (!one.isEmpty()) HorizonBow.shoot(shooter, weapon, one, velocity, inaccuracy, isCrit);
    }
}
