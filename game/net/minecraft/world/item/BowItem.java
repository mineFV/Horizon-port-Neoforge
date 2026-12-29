package net.minecraft.world.item;

import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

/**
 * The stand-in for the game's BowItem: made as an item is, from its properties, its constructor adding nothing to them (observed in a server: a bow and a plain item made with the same properties have the
 * same components). One of a mod's is drawn and shoots as Horizon's own does (use_hand.rs, `release_bow`; compared: probe/ShotProbe).
 */
public class BowItem extends ProjectileWeaponItem {
    public static final int MAX_DRAW_DURATION = 20;
    public static final int DEFAULT_RANGE = 15;

    public BowItem(Item.Properties properties) {
        super(properties);
    }

    /** Let go: its arrow flies off, as far as it was drawn. */
    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity entityLiving, int timeLeft) {
        if (!(entityLiving instanceof Player player)) return;
        ItemStack ammo = player.getProjectile(stack);
        if (ammo.isEmpty()) return;
        int charge = net.neoforged.neoforge.event.EventHooks.onArrowLoose(stack, level, player, getUseDuration(stack, entityLiving) - timeLeft, true);
        if (charge < 0) return;
        float power = getPowerForTime(charge);
        if (power < 0.1) return;
        List<ItemStack> drawn = draw(stack, ammo, player);
        if (level instanceof ServerLevel server && !drawn.isEmpty()) shoot(server, player, player.getUsedItemHand(), stack, drawn, power * 3.0F, 1.0F, power == 1.0F, null);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
        player.awardStat(Stats.ITEM_USED.get(this));
    }

    @Override
    protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, LivingEntity target) {
        projectile.shootFromRotation(shooter, shooter.getXRot(), shooter.getYRot() + angle, 0.0F, velocity, inaccuracy);
    }

    /** How far it is drawn after that many ticks, up to 1 (observed for each: AttributeProbe). */
    public static float getPowerForTime(int charge) {
        float drawn = charge / 20.0F;
        drawn = (drawn * drawn + drawn * 2.0F) / 3.0F;
        return Math.min(drawn, 1.0F);
    }

    /** As long as it is held (observed: VirtualsProbe). */
    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    /** It is drawn, by one who has an arrow or needs none. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        boolean has = !player.getProjectile(stack).isEmpty();
        InteractionResultHolder<ItemStack> said = net.neoforged.neoforge.event.EventHooks.onArrowNock(stack, level, player, usedHand, has);
        if (said != null) return said;
        if (!player.hasInfiniteMaterials() && !has) return InteractionResultHolder.fail(stack);
        player.startUsingItem(usedHand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return ARROW_ONLY;
    }

    @Override
    public int getDefaultProjectileRange() {
        return DEFAULT_RANGE;
    }
}
