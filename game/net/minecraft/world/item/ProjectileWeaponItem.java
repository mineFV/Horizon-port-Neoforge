package net.minecraft.world.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/**
 * The stand-in for the game's ProjectileWeaponItem, an item that shoots what it is loaded with (a bow, a crossbow): what it takes, what is drawn of it and how it flies off, after Horizon's own bow and
 * crossbow (use_hand.rs, crossbow.rs, MIT; compared: probe/ShotProbe).
 */
public abstract class ProjectileWeaponItem extends Item {
    public static final Predicate<ItemStack> ARROW_ONLY = stack -> stack.is(net.minecraft.tags.ItemTags.ARROWS);
    public static final Predicate<ItemStack> ARROW_OR_FIREWORK = ARROW_ONLY.or(stack -> stack.is(Items.FIREWORK_ROCKET));

    public ProjectileWeaponItem(Item.Properties properties) {
        super(properties);
    }

    /** What it takes of a hand: what it takes, unless its class says. */
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return getAllSupportedProjectiles();
    }

    public abstract Predicate<ItemStack> getAllSupportedProjectiles();

    public Predicate<ItemStack> getSupportedHeldProjectiles(ItemStack stack) {
        return getSupportedHeldProjectiles();
    }

    public Predicate<ItemStack> getAllSupportedProjectiles(ItemStack stack) {
        return getAllSupportedProjectiles();
    }

    /** In the off hand first. */
    public static ItemStack getHeldProjectile(LivingEntity shooter, Predicate<ItemStack> isAmmo) {
        if (isAmmo.test(shooter.getItemInHand(InteractionHand.OFF_HAND))) return shooter.getItemInHand(InteractionHand.OFF_HAND);
        return isAmmo.test(shooter.getItemInHand(InteractionHand.MAIN_HAND)) ? shooter.getItemInHand(InteractionHand.MAIN_HAND) : ItemStack.EMPTY;
    }

    /** How well it takes enchantments (observed: probe/EnchantProbe). */
    @Override
    public int getEnchantmentValue() {
        return 1;
    }

    public abstract int getDefaultProjectileRange();

    /** What it is loaded with flies off, fanned out when there are several: the first straight, the others by turns on each side. */
    protected void shoot(ServerLevel level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, List<ItemStack> projectileItems, float velocity, float inaccuracy, boolean isCrit, LivingEntity target) {
        float spread = EnchantmentHelper.processProjectileSpread(level, weapon, shooter, 0.0F);
        float apart = projectileItems.size() == 1 ? 0.0F : 2.0F * spread / (projectileItems.size() - 1);
        float first = (projectileItems.size() - 1) % 2 * apart / 2.0F;
        float side = 1.0F;
        for (int i = 0; i < projectileItems.size(); i++) {
            ItemStack one = projectileItems.get(i);
            if (one.isEmpty()) continue;
            float angle = first + side * ((i + 1) / 2) * apart;
            side = -side;
            Projectile projectile = createProjectile(level, shooter, weapon, one, isCrit);
            shootProjectile(shooter, projectile, i, velocity, inaccuracy, angle, target);
            level.addFreshEntity(projectile);
            weapon.hurtAndBreak(getDurabilityUse(one), shooter, LivingEntity.getSlotForHand(hand));
            if (weapon.isEmpty()) return;
        }
    }

    protected int getDurabilityUse(ItemStack stack) {
        return 1;
    }

    protected abstract void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, LivingEntity target);

    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        ArrowItem of = (ArrowItem) (ammo.getItem() instanceof ArrowItem ? ammo.getItem() : Items.ARROW);
        AbstractArrow arrow = of.createArrow(level, ammo, shooter, weapon);
        if (isCrit) arrow.setCritArrow(true);
        return customArrow(arrow, ammo, weapon);
    }

    /** What is drawn of what one has to shoot: one, or as many as its enchantments give, the others for nothing. */
    protected static List<ItemStack> draw(ItemStack weapon, ItemStack ammo, LivingEntity shooter) {
        if (ammo.isEmpty()) return List.of();
        int count = shooter.level() instanceof ServerLevel level ? EnchantmentHelper.processProjectileCount(level, weapon, shooter, 1) : 1;
        List<ItemStack> drawn = new ArrayList<>(count);
        ItemStack more = ammo.copy();
        for (int i = 0; i < count; i++) {
            ItemStack one = useAmmo(weapon, i == 0 ? ammo : more, shooter, i > 0);
            if (!one.isEmpty()) drawn.add(one);
        }
        return drawn;
    }

    /** One of it, taken from there, or made for nothing, which nobody picks up but in creative mode. */
    protected static ItemStack useAmmo(ItemStack weapon, ItemStack ammo, LivingEntity shooter, boolean intangable) {
        int used = !intangable && shooter.level() instanceof ServerLevel level && !(shooter.hasInfiniteMaterials() || ammo.getItem() instanceof ArrowItem arrow && arrow.isInfinite(ammo, weapon, shooter))
                ? EnchantmentHelper.processAmmoUse(level, weapon, ammo, 1) : 0;
        if (used > ammo.getCount()) return ItemStack.EMPTY;
        if (used == 0) {
            ItemStack free = ammo.copyWithCount(1);
            free.set(DataComponents.INTANGIBLE_PROJECTILE, net.minecraft.util.Unit.INSTANCE);
            return free;
        }
        ItemStack taken = ammo.split(used);
        if (ammo.isEmpty() && shooter instanceof Player player) player.getInventory().removeItem(ammo);
        return taken;
    }

    /** The arrow it shoots, the mod's to change. */
    public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectileStack, ItemStack weaponStack) {
        return arrow;
    }

    public ItemStack getDefaultCreativeAmmo(Player player, ItemStack projectileWeaponItem) {
        return Items.ARROW.getDefaultInstance();
    }
}
