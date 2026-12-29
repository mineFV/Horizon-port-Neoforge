package net.minecraft.world.item;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's CrossbowItem: one of a mod's is loaded and shoots as Horizon's own does (crossbow.rs, MIT; compared: probe/ShotProbe). */
public class CrossbowItem extends ProjectileWeaponItem {
    public static final int DEFAULT_RANGE = 8;
    public static final float MOB_ARROW_POWER = 1.6F;

    private boolean startSoundPlayed;
    private boolean midLoadSoundPlayed;

    public CrossbowItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public Predicate<ItemStack> getSupportedHeldProjectiles() {
        return ARROW_OR_FIREWORK;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY;
    }

    /** It shoots what it is loaded with, else is loaded, by one who has what to load. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ChargedProjectiles charged = stack.get(DataComponents.CHARGED_PROJECTILES);
        if (charged != null && !charged.isEmpty()) {
            performShooting(level, player, hand, stack, charged.contains(Items.FIREWORK_ROCKET) ? 1.6F : 3.15F, 1.0F, null);
            return InteractionResultHolder.consume(stack);
        }
        if (player.getProjectile(stack).isEmpty()) return InteractionResultHolder.fail(stack);
        startSoundPlayed = false;
        midLoadSoundPlayed = false;
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        if (charged(getUseDuration(stack, entityLiving) - timeLeft, stack, entityLiving) < 1.0F || isCharged(stack) || !load(entityLiving, stack)) return;
        level.playSound(null, entityLiving.getX(), entityLiving.getY(), entityLiving.getZ(), SoundEvents.CROSSBOW_LOADING_END.value(), entityLiving.getSoundSource(), 1.0F,
                1.0F / (level.getRandom().nextFloat() * 0.5F + 1.0F) + 0.2F);
    }

    private static boolean load(LivingEntity shooter, ItemStack crossbow) {
        List<ItemStack> drawn = draw(crossbow, shooter.getProjectile(crossbow), shooter);
        if (drawn.isEmpty()) return false;
        crossbow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(drawn));
        return true;
    }

    public static boolean isCharged(ItemStack crossbowStack) {
        return !crossbowStack.getOrDefault(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY).isEmpty();
    }

    /** Straight ahead, or off by that angle about the head's own upright; at one, a little over them for its fall. */
    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, LivingEntity target) {
        org.joml.Vector3f way;
        if (target != null) {
            double x = target.getX() - shooter.getX(), z = target.getZ() - shooter.getZ(), flat = Math.sqrt(x * x + z * z);
            way = off(shooter, new Vec3(x, target.getY(0.3333333333333333) - projectile.getY() + flat * 0.2F, z), angle);
        } else {
            Vec3 up = shooter.getUpVector(1.0F);
            org.joml.Quaternionf turn = new org.joml.Quaternionf().setAngleAxis(angle * (float) (Math.PI / 180.0), up.x, up.y, up.z);
            way = shooter.getViewVector(1.0F).toVector3f().rotate(turn);
        }
        projectile.shoot(way.x(), way.y(), way.z(), velocity, inaccuracy);
        shooter.level().playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(), SoundEvents.CROSSBOW_SHOOT, shooter.getSoundSource(), 1.0F, pitch(shooter.getRandom(), index));
    }

    private static org.joml.Vector3f off(LivingEntity shooter, Vec3 distance, float angle) {
        org.joml.Vector3f way = distance.toVector3f().normalize();
        org.joml.Vector3f side = new org.joml.Vector3f(way).cross(new org.joml.Vector3f(0.0F, 1.0F, 0.0F));
        if (side.lengthSquared() <= 1.0E-7) side = new org.joml.Vector3f(way).cross(shooter.getUpVector(1.0F).toVector3f());
        org.joml.Vector3f up = new org.joml.Vector3f(way).rotateAxis((float) (Math.PI / 2.0), side.x, side.y, side.z);
        return new org.joml.Vector3f(way).rotateAxis(angle * (float) (Math.PI / 180.0), up.x, up.y, up.z);
    }

    /** The first at its own pitch, the others by turns higher and lower. */
    private static float pitch(net.minecraft.util.RandomSource random, int index) {
        return index == 0 ? 1.0F : 1.0F / (random.nextFloat() * 0.5F + 1.8F) + ((index & 1) == 1 ? 0.63F : 0.43F);
    }

    @Override
    protected Projectile createProjectile(Level level, LivingEntity shooter, ItemStack weapon, ItemStack ammo, boolean isCrit) {
        if (ammo.is(Items.FIREWORK_ROCKET)) throw new UnsupportedOperationException("a rocket shot by a crossbow of the mod's isn't modelled (horizon-port-neoforge)");
        Projectile projectile = super.createProjectile(level, shooter, weapon, ammo, isCrit);
        if (projectile instanceof AbstractArrow arrow) arrow.setSoundEvent(SoundEvents.CROSSBOW_HIT);
        return projectile;
    }

    @Override
    protected int getDurabilityUse(ItemStack stack) {
        return stack.is(Items.FIREWORK_ROCKET) ? 3 : 1;
    }

    /** What it is loaded with flies off, always as hard as it may. */
    public void performShooting(Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, float velocity, float inaccuracy, LivingEntity target) {
        if (!(level instanceof ServerLevel server)) return;
        if (shooter instanceof Player player && net.neoforged.neoforge.event.EventHooks.onArrowLoose(weapon, shooter.level(), player, 1, true) < 0) return;
        ChargedProjectiles charged = weapon.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
        if (charged == null || charged.isEmpty()) return;
        shoot(server, shooter, hand, weapon, charged.getItems(), velocity, inaccuracy, shooter instanceof Player, target);
        if (shooter instanceof net.minecraft.server.level.ServerPlayer player) {
            net.minecraft.advancements.CriteriaTriggers.SHOT_CROSSBOW.trigger(player, weapon);
            player.awardStat(Stats.ITEM_USED.get(weapon.getItem()));
        }
    }

    /** As it is drawn: its sounds, each once, by how far it is. */
    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int count) {
        if (level.isClientSide()) return;
        SoundEvent[] sounds = sounds(stack);
        float drawn = (float) (stack.getUseDuration(livingEntity) - count) / getChargeDuration(stack, livingEntity);
        if (drawn < 0.2F) {
            startSoundPlayed = false;
            midLoadSoundPlayed = false;
        }
        if (drawn >= 0.2F && !startSoundPlayed) {
            startSoundPlayed = true;
            level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), sounds[0], SoundSource.PLAYERS, 0.5F, 1.0F);
        }
        if (drawn >= 0.5F && !midLoadSoundPlayed && sounds[1] != null) {
            midLoadSoundPlayed = true;
            level.playSound(null, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), sounds[1], SoundSource.PLAYERS, 0.5F, 1.0F);
        }
    }

    /** By Quick Charge's level: as it begins, half way (null: none). */
    private static SoundEvent[] sounds(ItemStack stack) {
        int quick = 0;
        for (var one : stack.getEnchantments().entrySet()) if (one.getKey().is(net.minecraft.world.item.enchantment.Enchantments.QUICK_CHARGE)) quick = one.getIntValue();
        return switch (quick) {
            case 0 -> new SoundEvent[] {SoundEvents.CROSSBOW_LOADING_START.value(), SoundEvents.CROSSBOW_LOADING_MIDDLE.value()};
            case 1 -> new SoundEvent[] {SoundEvents.CROSSBOW_QUICK_CHARGE_1.value(), null};
            case 2 -> new SoundEvent[] {SoundEvents.CROSSBOW_QUICK_CHARGE_2.value(), null};
            default -> new SoundEvent[] {SoundEvents.CROSSBOW_QUICK_CHARGE_3.value(), null};
        };
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return getChargeDuration(stack, entity) + 3;
    }

    /** A second and a quarter, less by its enchantments. */
    public static int getChargeDuration(ItemStack stack, LivingEntity shooter) {
        return Mth.floor(EnchantmentHelper.modifyCrossbowChargingTime(stack, shooter, 1.25F) * 20.0F);
    }

    private static float charged(int timeLeft, ItemStack stack, LivingEntity shooter) {
        return Math.min(1.0F, (float) timeLeft / getChargeDuration(stack, shooter));
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.CROSSBOW;
    }

    /** What it is loaded with (observed: probe/ShotProbe). */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<net.minecraft.network.chat.Component> tooltipComponents, TooltipFlag tooltipFlag) {
        ChargedProjectiles charged = stack.get(DataComponents.CHARGED_PROJECTILES);
        if (charged == null || charged.isEmpty()) return;
        ItemStack first = charged.getItems().get(0);
        tooltipComponents.add(net.minecraft.network.chat.Component.translatable("item.minecraft.crossbow.projectile").append(net.minecraft.network.chat.CommonComponents.SPACE).append(first.getDisplayName()));
        if (tooltipFlag.isAdvanced() && first.is(Items.FIREWORK_ROCKET)) throw new UnsupportedOperationException("what a loaded rocket says of itself isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public boolean useOnRelease(ItemStack stack) {
        return stack.is(this);
    }

    @Override
    public int getDefaultProjectileRange() {
        return DEFAULT_RANGE;
    }
}
