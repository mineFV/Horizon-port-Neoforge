package net.minecraft.world.item;

import java.util.List;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Not the game's: what the game's bow does, for a bow of the mod's, which Horizon knows none of (its own goes by the name minecraft:bow). Written after Horizon's code for its bow: which arrow goes
 * (crossbow.rs, projectile_slot), how it is let go (use_hand.rs, release_bow; item_use.rs, bow_release_power), how it flies off (projectiles.rs, shoot_from_rotation and shoot), what is saved of it
 * (entity_nbt.rs, arrow_from_nbt).
 */
final class HorizonBow {
    private HorizonBow() {}

    private static boolean arrow(ItemStack stack) {
        String id = stack.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return id.equals("minecraft:arrow") || id.equals("minecraft:spectral_arrow") || id.equals("minecraft:tipped_arrow");
    }

    /** Where the arrow they would shoot is: in their off hand, in the other, then the first of what they carry; -1 for none. */
    static int slot(Player player) {
        net.minecraft.world.entity.player.Inventory has = player.getInventory();
        if (arrow(has.getItem(net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND))) return net.minecraft.world.entity.player.Inventory.SLOT_OFFHAND;
        if (arrow(has.getItem(has.selected))) return has.selected;
        for (int i = 0; i < 36; i++) if (arrow(has.getItem(i))) return i;
        return -1;
    }

    private static int level(ItemStack stack, ResourceKey<Enchantment> enchantment) {
        return stack.getEnchantmentLevel(HorizonAccess.INSTANCE.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment));
    }

    /** A bow let go, drawn for so many ticks. */
    static void release(BowItem bow, ItemStack stack, Level level, Player player, int charge) {
        int slot = slot(player);
        if (slot < 0 && !player.hasInfiniteMaterials()) return;
        float power = BowItem.getPowerForTime(charge);
        if (charge < 0 || power < 0.1F) return;
        ItemStack ammo = slot < 0 ? new ItemStack(BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("arrow"))) : player.getInventory().getItem(slot);
        boolean free = player.hasInfiniteMaterials() || level(stack, Enchantments.INFINITY) > 0 && BuiltInRegistries.ITEM.getKey(ammo.getItem()).getPath().equals("arrow");
        ItemStack drawn = ammo.copyWithCount(1);
        shooting = free;
        try {
            if (level instanceof ServerLevel server) bow.shoot(server, player, player.getUsedItemHand(), stack, List.of(drawn), power * 3.0F, 1.0F, power >= 1.0F, null);
        } finally {
            shooting = false;
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvent.createVariableRangeEvent(net.minecraft.resources.ResourceLocation.withDefaultNamespace("entity.arrow.shoot")),
                SoundSource.PLAYERS, 1.0F, 1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);
        player.awardStat(Stats.ITEM_USED.get(bow));
        if (!free) ammo.shrink(1);
    }

    /** Whether what is shot now was made for it, and is for no one to pick up but in creative. */
    private static boolean shooting;

    /** One of them flies off, from their eyes, a little under, the way they look. */
    static void shoot(LivingEntity shooter, ItemStack weapon, ItemStack arrow, float velocity, float inaccuracy, boolean critical) {
        CompoundTag saved = new CompoundTag();
        int power = level(weapon, Enchantments.POWER);
        saved.putDouble("damage", 2.0 + (power > 0 ? 1.0 + 0.5 * (power - 1) : 0.0));
        saved.putBoolean("crit", critical);
        saved.putByte("pickup", (byte) (shooting ? 2 : 1));
        saved.put("item", arrow.save(HorizonAccess.INSTANCE));
        saved.put("weapon", weapon.save(HorizonAccess.INSTANCE));
        saved.putUUID("Owner", shooter.getUUID());
        // Flame: a hundred seconds of fire.
        if (level(weapon, Enchantments.FLAME) > 0) saved.putShort("Fire", (short) 2000);
        float pitch = (float) Math.toRadians(shooter.getXRot()), yaw = (float) Math.toRadians(shooter.getYRot());
        double x = -Math.sin(yaw) * Math.cos(pitch), y = -Math.sin(pitch), z = Math.cos(yaw) * Math.cos(pitch), spread = 0.0172275 * inaccuracy;
        net.minecraft.util.RandomSource random = shooter.level().getRandom();
        Vec3 along = shooter.getDeltaMovement();
        double mx = (x + random.triangle(0.0, spread)) * velocity + along.x, my = (y + random.triangle(0.0, spread)) * velocity + (shooter.onGround() ? 0.0 : along.y), mz = (z + random.triangle(0.0, spread)) * velocity + along.z;
        saved.put("Motion", doubles(mx, my, mz));
        net.minecraft.nbt.ListTag turned = new net.minecraft.nbt.ListTag();
        turned.add(net.minecraft.nbt.FloatTag.valueOf((float) Math.toDegrees(Math.atan2(mx, mz))));
        turned.add(net.minecraft.nbt.FloatTag.valueOf((float) Math.toDegrees(Math.atan2(my, Math.sqrt(mx * mx + mz * mz)))));
        saved.put("Rotation", turned);
        String kind = BuiltInRegistries.ITEM.getKey(arrow.getItem()).getPath().equals("spectral_arrow") ? "minecraft:spectral_arrow" : "minecraft:arrow";
        String told = HorizonAsk.ask(net.minecraft.world.level.HorizonWorld.in(shooter.level()) + "summon " + kind + " " + shooter.getX() + " " + (shooter.getEyeY() - 0.1F) + " " + shooter.getZ() + " " + saved);
        if (!"true".equals(told)) throw new IllegalStateException("Horizon made no arrow: " + told);
    }

    private static Tag doubles(double... all) {
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (double v : all) list.add(net.minecraft.nbt.DoubleTag.valueOf(v));
        return list;
    }
}
