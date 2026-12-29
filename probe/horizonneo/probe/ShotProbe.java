package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.registries.DeferredHolder;

/** A mod's own bow, crossbow and arrows, shot by a player it makes, and what a mod's own class of thrown things and of balls of fire does (2026-12-29). Called by OwnEntityProbe, a world open. */
final class ShotProbe {
    private ShotProbe() {}

    private static final List<String> LOG = new ArrayList<>();
    static final DeferredHolder<EntityType<?>, EntityType<Ball>> BALL = EntityTypeProbe.ENTITIES.register("ball",
            () -> EntityType.Builder.<Ball>of(Ball::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).build("ball"));
    static final DeferredHolder<EntityType<?>, EntityType<Flame>> FLAME = EntityTypeProbe.ENTITIES.register("flame",
            () -> EntityType.Builder.<Flame>of(Flame::new, MobCategory.MISC).sized(1, 1).clientTrackingRange(4).updateInterval(10).build("flame"));
    static final DeferredHolder<Item, Bow> BOW = ComponentProbe.ITEMS.register("own_bow", () -> new Bow(new Item.Properties().durability(50)));
    static final DeferredHolder<Item, Cross> CROSS = ComponentProbe.ITEMS.register("own_crossbow",
            () -> new Cross(new Item.Properties().durability(40).component(DataComponents.CHARGED_PROJECTILES, net.minecraft.world.item.component.ChargedProjectiles.EMPTY)));
    static final DeferredHolder<Item, Dart> DART = ComponentProbe.ITEMS.register("own_dart", () -> new Dart(new Item.Properties()));

    private static String noted() {
        String all = String.join("; ", LOG);
        LOG.clear();
        return all;
    }

    private static String threw(java.util.function.Supplier<Object> asked) {
        try {
            return String.valueOf(asked.get());
        } catch (RuntimeException e) {
            return "threw " + e.getClass().getSimpleName() + " " + e.getMessage();
        }
    }

    private static String said(ItemStack s) {
        return s + (s.has(DataComponents.INTANGIBLE_PROJECTILE) ? "~" : "") + (s.isDamaged() ? "*" + s.getDamageValue() : "");
    }

    /** Its own arrow, which stays where it is made. */
    static final class Dart extends ArrowItem {
        Dart(Item.Properties p) {
            super(p);
        }

        @Override
        public AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, ItemStack weapon) {
            LOG.add("arrow of " + said(ammo) + " by " + said(weapon));
            ArrowProbe.Shaft s = new ArrowProbe.Shaft(shooter, level, ammo.copyWithCount(1), weapon);
            s.seed(11);
            return s;
        }
    }

    static final class Bow extends BowItem {
        Bow(Item.Properties p) {
            super(p);
        }

        @Override
        protected void shoot(ServerLevel level, LivingEntity shooter, InteractionHand hand, ItemStack weapon, List<ItemStack> ammo, float velocity, float inaccuracy, boolean crit, LivingEntity target) {
            LOG.add("shoot " + hand + " " + said(weapon) + ammo.stream().map(ShotProbe::said).toList() + velocity + " " + inaccuracy + crit + target);
            super.shoot(level, shooter, hand, weapon, ammo, velocity, inaccuracy, crit, target);
        }

        @Override
        protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, LivingEntity target) {
            super.shootProjectile(shooter, projectile, index, velocity, inaccuracy, angle, target);
            LOG.add("flies " + index + " " + velocity + " " + inaccuracy + " " + angle + " " + projectile.getClass().getSimpleName() + " " + projectile.position() + (projectile instanceof ArrowProbe.Shaft ? projectile.getDeltaMovement() : "") + (projectile.getOwner() == shooter)
                    + (projectile instanceof AbstractArrow a ? a.isCritArrow() + " " + a.pickup + a.getPierceLevel() + a.shotFromCrossbow() + a.getRemainingFireTicks() + a.getBaseDamage() : ""));
        }

        @Override
        public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon) {
            LOG.add("own arrow " + arrow.isCritArrow() + said(projectile) + said(weapon));
            return super.customArrow(arrow, projectile, weapon);
        }

        @Override
        public java.util.function.Predicate<ItemStack> getAllSupportedProjectiles() {
            return s -> s.is(DART.get()) || s.is(Items.ARROW);
        }

        static List<ItemStack> drawn(ItemStack weapon, ItemStack ammo, LivingEntity shooter) {
            return draw(weapon, ammo, shooter);
        }

        static ItemStack used(ItemStack weapon, ItemStack ammo, LivingEntity shooter, boolean free) {
            return useAmmo(weapon, ammo, shooter, free);
        }
    }

    static final class Cross extends CrossbowItem {
        Cross(Item.Properties p) {
            super(p);
        }

        @Override
        public java.util.function.Predicate<ItemStack> getAllSupportedProjectiles() {
            return s -> s.is(DART.get()) || s.is(Items.ARROW);
        }

        @Override
        public java.util.function.Predicate<ItemStack> getSupportedHeldProjectiles() {
            return getAllSupportedProjectiles();
        }

        @Override
        protected void shootProjectile(LivingEntity shooter, Projectile projectile, int index, float velocity, float inaccuracy, float angle, LivingEntity target) {
            super.shootProjectile(shooter, projectile, index, velocity, inaccuracy, angle, target);
            LOG.add("flies " + index + " " + velocity + " " + inaccuracy + " " + angle + " " + projectile.getClass().getSimpleName() + " " + projectile.position() + (projectile instanceof ArrowProbe.Shaft ? projectile.getDeltaMovement() : "") + (projectile.getOwner() == shooter)
                    + (projectile instanceof AbstractArrow a ? a.isCritArrow() + " " + a.pickup + a.getPierceLevel() + a.shotFromCrossbow() : ""));
        }
    }

    static class Ball extends ThrowableItemProjectile {
        Ball(EntityType<? extends Ball> type, Level level) {
            super(type, level);
        }

        @Override
        protected Item getDefaultItem() {
            LOG.add("default");
            return Items.DIAMOND;
        }

        @Override
        protected void onHit(HitResult result) {
            LOG.add("hit " + result.getType() + result.getLocation());
            super.onHit(result);
        }

        @Override
        protected void onHitEntity(EntityHitResult result) {
            LOG.add("hits entity");
            super.onHitEntity(result);
        }

        @Override
        protected void onHitBlock(BlockHitResult result) {
            LOG.add("hits block " + result.getDirection());
            super.onHitBlock(result);
        }

        CompoundTag kept() {
            CompoundTag tag = new CompoundTag();
            addAdditionalSaveData(tag);
            return tag;
        }

        void given(CompoundTag tag) {
            readAdditionalSaveData(tag);
        }
    }

    static class Flame extends AbstractHurtingProjectile {
        Flame(EntityType<? extends Flame> type, Level level) {
            super(type, level);
        }

        Flame(double x, double y, double z, Vec3 way, Level level) {
            super(FLAME.get(), x, y, z, way, level);
        }

        Flame(LivingEntity owner, Vec3 way, Level level) {
            super(FLAME.get(), owner, way, level);
        }

        @Override
        protected void onHit(HitResult result) {
            LOG.add("hit " + result.getType() + result.getLocation());
            super.onHit(result);
        }

        @Override
        protected void onDeflection(Entity by, boolean player) {
            LOG.add("turned " + player);
            super.onDeflection(by, player);
        }

        CompoundTag kept() {
            CompoundTag tag = new CompoundTag();
            addAdditionalSaveData(tag);
            return tag;
        }
    }

    private static String how(Entity e) {
        return e.position() + " " + e.getDeltaMovement() + " " + e.getYRot() + " " + e.getXRot() + " " + e.yRotO + " " + e.xRotO + " " + e.hasImpulse + e.isRemoved() + e.getRemainingFireTicks();
    }

    private static BlockState block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
    }

    private static FakePlayer shooter(ServerLevel level, boolean creative) {
        FakePlayer who = new FakePlayer(level, new com.mojang.authlib.GameProfile(new UUID(5, creative ? 6 : 7), "Shooter"));
        InventoryProbe.having(who);
        InventoryProbe.looking(who, new Vec3(3.5, 150, 4.5), 30, -10);
        who.getAbilities().instabuild = creative;
        return who;
    }

    static void run(ServerLevel level) {
        thrown(level);
        flames(level);
        shots(level);
        noted();
    }

    private static void thrown(ServerLevel level) {
        p("thrown thing made", () -> {
            LOG.clear();
            Ball b = BALL.get().create(level);
            CompoundTag kept = b.kept();
            StringBuilder s = new StringBuilder(noted()).append(b.getItem()).append(b.getGravity()).append(b.canUsePortal(false)).append(b.isPickable()).append(b.shouldRenderAtSqrDistance(63 * 63)).append(b.shouldRenderAtSqrDistance(65 * 65));
            for (String key : new TreeSet<>(kept.getAllKeys())) s.append(' ').append(key).append('=').append(kept.get(key));
            b.setItem(new ItemStack(Items.COAL, 5));
            s.append(b.getItem());
            CompoundTag none = new CompoundTag();
            b.given(none);
            return s.append(b.getItem()).append(noted());
        });
        for (Vec3 way : new Vec3[] {new Vec3(1.5, 0.5, 0), new Vec3(0, 0, 0), new Vec3(-0.3, -1.2, 0.8)}) {
            p("thrown thing flies " + way, () -> {
                Ball b = BALL.get().create(level);
                b.setPos(4.5, 200, 4.5);
                b.setDeltaMovement(way);
                LOG.clear();
                StringBuilder s = new StringBuilder();
                for (int i = 0; i < 8; i++) {
                    level.tickNonPassenger(b);
                    s.append(how(b)).append(" | ");
                }
                return s.append(noted());
            });
        }
        p("thrown thing hits", () -> {
            BlockPos at = new BlockPos(8, 180, 8);
            level.setBlock(at, block("stone"), 2);
            Ball b = BALL.get().create(level);
            b.setPos(8.5, 183, 8.5);
            b.setDeltaMovement(0.1, -1, 0.05);
            LOG.clear();
            StringBuilder s = new StringBuilder();
            for (int i = 0; i < 4; i++) {
                level.tickNonPassenger(b);
                s.append(how(b)).append(" [").append(noted()).append("] ");
            }
            level.setBlock(at, block("air"), 2);
            return s;
        });
        p("thrown at one", () -> {
            OwnEntityProbe.Pet pet = OwnEntityProbe.PET.get().create(level);
            pet.setPos(12.5, 170, 12.5);
            level.addFreshEntity(pet);
            StringBuilder s = new StringBuilder();
            Ball b = BALL.get().create(level);
            b.setPos(10, 170.8, 12.5);
            b.setDeltaMovement(3, 0, 0);
            LOG.clear();
            level.tickNonPassenger(b);
            s.append(how(b)).append(noted());
            for (double y : new double[] {169.5, 169.69, 169.71, 170, 171.4, 171.69, 171.71}) {
                b.setPos(10, y, 12.5);
                b.setDeltaMovement(3, 0, 0);
                HitResult met = ProjectileUtil.getHitResultOnMoveVector(b, e -> true);
                s.append(' ').append(met.getType()).append(met.getLocation());
            }
            net.minecraft.world.phys.AABB box = new net.minecraft.world.phys.AABB(9, 169, 11, 15, 172, 14);
            for (double far : new double[] {1, 4, 5, 100}) {
                EntityHitResult at = ProjectileUtil.getEntityHitResult(b, new Vec3(10, 170.5, 12.5), new Vec3(14, 170.5, 12.5), box, e -> true, far);
                s.append(' ').append(at == null ? "none" : at.getLocation().toString());
            }
            pet.discard();
            return s;
        });
    }

    private static void flames(ServerLevel level) {
        p("ball of fire made", () -> {
            LOG.clear();
            Flame f = FLAME.get().create(level), aimed = new Flame(1, 2, 3, new Vec3(3, 4, 0), level);
            OwnEntityProbe.Pet owner = OwnEntityProbe.PET.get().create(level);
            owner.setPos(5, 160, 6);
            owner.setYRot(30);
            owner.setXRot(-20);
            Flame by = new Flame(owner, new Vec3(0, 0, -2), level);
            return how(f) + f.accelerationPower + f.kept() + how(aimed) + how(by) + (by.getOwner() == owner) + f.isPickable() + f.getPickRadius() + f.getGravity() + f.shouldRenderAtSqrDistance(255 * 255) + f.shouldRenderAtSqrDistance(257 * 257)
                    + f.getLightLevelDependentMagicValue() + noted();
        });
        for (double power : new double[] {0.1, 0, 0.5}) {
            p("ball of fire flies " + power, () -> {
                Flame f = new Flame(4.5, 200, 4.5, new Vec3(1, 0.4, -2), level);
                f.accelerationPower = power;
                LOG.clear();
                StringBuilder s = new StringBuilder();
                for (int i = 0; i < 8; i++) {
                    level.tickNonPassenger(f);
                    s.append(how(f)).append(" | ");
                }
                return s.append(noted());
            });
        }
    }

    private static ItemStack enchanted(Item item, String name, int level) {
        ItemStack s = new ItemStack(item);
        if (name != null) s.enchant(GameProbe.registries().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENCHANTMENT,
                ResourceLocation.withDefaultNamespace(name))), level);
        return s;
    }

    private static void shots(ServerLevel level) {
        p("bows by themselves", () -> {
            StringBuilder b = new StringBuilder();
            OwnEntityProbe.Pet pet = OwnEntityProbe.PET.get().create(level);
            for (ProjectileWeaponItem w : List.of(BOW.get(), CROSS.get())) {
                ItemStack s = new ItemStack(w);
                b.append(w.getDefaultProjectileRange()).append(w.getUseDuration(s, pet)).append(w.getUseAnimation(s)).append(w.getEnchantmentValue()).append(w.useOnRelease(s)).append(' ');
                for (Item ammo : List.of(Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW)) b.append(ProjectileWeaponItem.ARROW_ONLY.test(new ItemStack(ammo)) ? 1 : 0).append(ProjectileWeaponItem.ARROW_OR_FIREWORK.test(new ItemStack(ammo)) ? 1 : 0);
                for (Item ammo : List.of(Items.ARROW, Items.SPECTRAL_ARROW, DART.get())) {
                    b.append(w.getAllSupportedProjectiles().test(new ItemStack(ammo)) ? 1 : 0).append(w.getSupportedHeldProjectiles().test(new ItemStack(ammo)) ? 1 : 0);
                }
                b.append(w.getDefaultCreativeAmmo(shooter(level, true), s)).append("; ");
            }
            return b.append(CrossbowItem.getChargeDuration(new ItemStack(CROSS.get()), pet)).append(CrossbowItem.isCharged(new ItemStack(CROSS.get())));
        });
        for (boolean creative : new boolean[] {false, true}) {
            for (int kind = 0; kind < 7; kind++) {
                int k = kind;
                p("a bow is drawn and let go " + creative + " " + k, () -> {
                    FakePlayer who = shooter(level, creative);
                    ItemStack bow = switch (k) {
                        case 1 -> enchanted(BOW.get(), "power", 3);
                        case 2 -> enchanted(BOW.get(), "flame", 1);
                        case 3 -> enchanted(BOW.get(), "infinity", 1);
                        case 4 -> enchanted(BOW.get(), "punch", 2);
                        default -> new ItemStack(BOW.get());
                    };
                    who.setItemInHand(InteractionHand.MAIN_HAND, bow);
                    if (k != 5) who.getInventory().setItem(12, new ItemStack(DART.get(), 3));
                    if (k == 6) who.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(DART.get(), 1));
                    LOG.clear();
                    StringBuilder b = new StringBuilder().append(said(who.getProjectile(bow)));
                    b.append(bow.use(level, who, InteractionHand.MAIN_HAND).getResult()).append(who.isUsingItem());
                    for (int ticks : new int[] {1, 3, 10, 20, 40}) {
                        bow.releaseUsing(level, who, 72000 - ticks);
                        b.append(" | ").append(ticks).append(' ').append(noted()).append(said(bow)).append(said(who.getInventory().getItem(12))).append(said(who.getOffhandItem()));
                    }
                    return b;
                });
            }
        }
        for (boolean creative : new boolean[] {false, true}) {
            for (int kind = 0; kind < 5; kind++) {
                int k = kind;
                p("a crossbow is loaded and shot " + creative + " " + k, () -> {
                    FakePlayer who = shooter(level, creative);
                    ItemStack bow = switch (k) {
                        case 1 -> enchanted(CROSS.get(), "multishot", 1);
                        case 2 -> enchanted(CROSS.get(), "piercing", 3);
                        case 3 -> enchanted(CROSS.get(), "quick_charge", 2);
                        default -> new ItemStack(CROSS.get());
                    };
                    who.setItemInHand(InteractionHand.MAIN_HAND, bow);
                    if (k != 4) who.getInventory().setItem(12, new ItemStack(DART.get(), 5));
                    LOG.clear();
                    StringBuilder b = new StringBuilder().append(CrossbowItem.getChargeDuration(bow, who)).append(' ').append(bow.getUseDuration(who));
                    b.append(bow.use(level, who, InteractionHand.MAIN_HAND).getResult()).append(CrossbowItem.isCharged(bow));
                    bow.releaseUsing(level, who, bow.getUseDuration(who) - 5);
                    b.append(CrossbowItem.isCharged(bow));
                    bow.releaseUsing(level, who, 0);
                    b.append(CrossbowItem.isCharged(bow)).append(bow.getOrDefault(DataComponents.CHARGED_PROJECTILES, net.minecraft.world.item.component.ChargedProjectiles.EMPTY).getItems().stream().map(ShotProbe::said).toList())
                            .append(said(who.getInventory().getItem(12)));
                    List<net.minecraft.network.chat.Component> lines = new ArrayList<>();
                    bow.getItem().appendHoverText(bow, Item.TooltipContext.EMPTY, lines, net.minecraft.world.item.TooltipFlag.NORMAL);
                    // Without what a click or the mouse over it does, which the stand-ins have none of.
                    for (net.minecraft.network.chat.Component l : lines) b.append(l.getContents()).append(l.getSiblings().size()).append(l.getSiblings().get(1).getContents()).append(l.getSiblings().get(1).getStyle().getColor());
                    b.append(bow.use(level, who, InteractionHand.MAIN_HAND).getResult());
                    return b.append(" | ").append(noted()).append(said(bow)).append(CrossbowItem.isCharged(bow));
                });
            }
        }
        p("what is drawn", () -> {
            StringBuilder b = new StringBuilder();
            for (boolean creative : new boolean[] {false, true}) {
                FakePlayer who = shooter(level, creative);
                for (ItemStack ammo : new ItemStack[] {new ItemStack(DART.get(), 2), new ItemStack(DART.get(), 1), ItemStack.EMPTY}) {
                    ItemStack one = ammo.copy(), two = ammo.copy();
                    b.append(Bow.drawn(new ItemStack(BOW.get()), one, who).stream().map(ShotProbe::said).toList()).append(said(one)).append(threw(() -> said(Bow.used(new ItemStack(BOW.get()), two, who, true)))).append(said(two)).append(' ');
                }
            }
            return b;
        });
    }
}
