package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;

/** An arrow of a mod's own class (2026-12-29): how it is made, flies, sticks, falls again, hits what lives, goes through it, is turned back, is kept. Called by OwnEntityProbe, a world open. */
final class ArrowProbe {
    private ArrowProbe() {}

    private static final List<String> LOG = new ArrayList<>();
    static final DeferredHolder<EntityType<?>, EntityType<Shaft>> SHAFT = EntityTypeProbe.ENTITIES.register("shaft",
            () -> EntityType.Builder.<Shaft>of(Shaft::new, MobCategory.MISC).sized(0.5F, 0.5F).eyeHeight(0.13F).clientTrackingRange(4).updateInterval(20).build("shaft"));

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

    static class Shaft extends AbstractArrow {
        boolean quiet = true;

        Shaft(EntityType<? extends Shaft> type, Level level) {
            super(type, level);
        }

        Shaft(double x, double y, double z, Level level, ItemStack pickup, ItemStack weapon) {
            super(SHAFT.get(), x, y, z, level, pickup, weapon);
        }

        Shaft(LivingEntity owner, Level level, ItemStack pickup, ItemStack weapon) {
            super(SHAFT.get(), owner, level, pickup, weapon);
        }

        private void note(String what) {
            LOG.add(what);
        }

        @Override
        protected ItemStack getDefaultPickupItem() {
            note("default pickup");
            return new ItemStack(Items.ARROW);
        }

        @Override
        protected SoundEvent getDefaultHitGroundSoundEvent() {
            note("default sound");
            return super.getDefaultHitGroundSoundEvent();
        }

        @Override
        protected double getDefaultGravity() {
            return super.getDefaultGravity();
        }

        @Override
        protected void tickDespawn() {
            note("despawns");
            super.tickDespawn();
        }

        @Override
        protected void onHit(HitResult result) {
            note("hit " + result.getType());
            super.onHit(result);
        }

        @Override
        protected void onHitEntity(EntityHitResult result) {
            note("hits entity " + result.getLocation().equals(result.getEntity().position()));
            super.onHitEntity(result);
        }

        @Override
        protected void onHitBlock(BlockHitResult result) {
            note("hits block " + result.getLocation() + " " + result.getDirection() + " " + result.isInside());
            super.onHitBlock(result);
        }

        @Override
        protected void hitBlockEnchantmentEffects(ServerLevel level, BlockHitResult result, ItemStack stack) {
            note("block enchantments " + stack);
            super.hitBlockEnchantmentEffects(level, result, stack);
        }

        @Override
        protected void doKnockback(LivingEntity entity, DamageSource source) {
            note("knocks back");
            super.doKnockback(entity, source);
        }

        @Override
        protected void doPostHurtEffects(LivingEntity target) {
            note("post hurt");
            super.doPostHurtEffects(target);
        }

        @Override
        protected EntityHitResult findHitEntity(Vec3 from, Vec3 to) {
            EntityHitResult found = super.findHitEntity(from, to);
            note("looks " + from + " to " + to + (found == null ? " nothing" : " " + found.getEntity().getClass().getSimpleName()));
            return found;
        }

        @Override
        protected float getWaterInertia() {
            return super.getWaterInertia();
        }

        @Override
        protected void setPickupItemStack(ItemStack stack) {
            note("pickup set " + stack);
            super.setPickupItemStack(stack);
        }

        @Override
        protected ItemStack getPickupItem() {
            note("pickup asked");
            return super.getPickupItem();
        }

        @Override
        public void playSound(SoundEvent sound, float volume, float pitch) {
            note("sound " + sound.getLocation() + " " + volume + " " + pitch);
        }

        @Override
        public void move(MoverType type, Vec3 way) {
            note("moves " + type + " " + way);
            super.move(type, way);
        }

        @Override
        public void remove(RemovalReason reason) {
            note("remove " + reason);
            super.remove(reason);
        }

        @Override
        public void setOwner(Entity owner) {
            note("owner");
            super.setOwner(owner);
        }

        void seed(long seed) {
            random.setSeed(seed);
        }

        boolean stuck() {
            return inGround;
        }

        int stuckFor() {
            return inGroundTime;
        }

        CompoundTag kept() {
            CompoundTag tag = new CompoundTag();
            addAdditionalSaveData(tag);
            return tag;
        }

        void given(CompoundTag tag) {
            readAdditionalSaveData(tag);
        }

        EntityHitResult looks(Vec3 from, Vec3 to) {
            return findHitEntity(from, to);
        }

        boolean can(Entity entity) {
            return canHitEntity(entity);
        }

        SoundEvent ground() {
            return getHitGroundSoundEvent();
        }

        ItemStack picked() {
            return getPickupItem();
        }

        double gravity() {
            return getDefaultGravity();
        }

        float wet() {
            return getWaterInertia();
        }

        void picks(ItemStack stack) {
            setPickupItemStack(stack);
        }

        String how() {
            return position() + " " + getDeltaMovement() + " " + getYRot() + " " + getXRot() + " " + yRotO + " " + xRotO + " " + inGround + inGroundTime + " " + shakeTime + " " + isCritArrow() + hasImpulse + isRemoved()
                    + getPierceLevel();
        }
    }

    /** One that takes a blow as it is told. */
    static final class Mark extends OwnEntityProbe.Pet {
        boolean takes = true;
        boolean dies;

        Mark(Level level) {
            super(OwnEntityProbe.PET.get(), level);
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            LOG.add("blow " + amount + " " + source.getMsgId() + " " + (source.getDirectEntity() == null ? "none" : source.getDirectEntity().getClass().getSimpleName()) + " by "
                    + (source.getEntity() == null ? "none" : source.getEntity().getClass().getSimpleName()) + " fire " + getRemainingFireTicks());
            return takes;
        }

        @Override
        public void push(double x, double y, double z) {
            LOG.add("pushed " + x + " " + y + " " + z);
        }

        @Override
        public void knockback(double strength, double x, double z) {
            LOG.add("knocked " + strength + " " + x + " " + z);
        }

        @Override
        public void setRemainingFireTicks(int ticks) {
            LOG.add("burns " + ticks);
            super.setRemainingFireTicks(ticks);
        }
    }

    private static Shaft made(ServerLevel level, double x, double y, double z) {
        Shaft s = SHAFT.get().create(level);
        s.setPos(x, y, z);
        s.seed(42);
        return s;
    }

    private static BlockState block(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
    }

    static void run(ServerLevel level) {
        made(level);
        flies(level);
        sticks(level);
        hits(level);
        kept(level);
        noted();
    }

    private static void made(ServerLevel level) {
        p("arrow made", () -> {
            LOG.clear();
            Shaft s = SHAFT.get().create(level);
            return noted() + " | " + s.how() + " " + s.pickup + " " + s.getBaseDamage() + " " + s.isNoPhysics() + s.shotFromCrossbow() + s.isAttackable() + s.isPickable() + s.canBeHitByProjectile() + s.getWeaponItem() + " "
                    + s.getPickupItemStackOrigin() + " " + s.ground().getLocation() + " " + s.gravity() + " " + s.wet() + " " + s.getGravity() + " " + s.getBoundingBox() + s.getEyeHeight() + " " + s.getSoundSource() + noted();
        });
        OwnEntityProbe.Pet owner = OwnEntityProbe.PET.get().create(level);
        owner.setPos(1.5, 160, 2.5);
        ItemStack bow = new ItemStack(Items.BOW), crossbow = new ItemStack(Items.CROSSBOW), named = new ItemStack(Items.SPECTRAL_ARROW, 5), intangible = new ItemStack(Items.TIPPED_ARROW);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("Long"));
        intangible.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);
        ItemStack[] weapons = {null, bow, crossbow, ItemStack.EMPTY};
        for (ItemStack weapon : weapons) {
            for (ItemStack picked : new ItemStack[] {new ItemStack(Items.ARROW), named, intangible}) {
                p("arrow made of " + picked + " by " + weapon, () -> threw(() -> {
                    ItemStack given = picked.copy();
                    LOG.clear();
                    Shaft s = new Shaft(1, 2, 3, level, given, weapon);
                    ItemStack back = s.getPickupItemStackOrigin();
                    return noted() + " | " + s.position() + s.pickup + back + (back == given) + back.has(DataComponents.INTANGIBLE_PROJECTILE) + given.has(DataComponents.INTANGIBLE_PROJECTILE) + given.getCount() + s.getCustomName()
                            + s.getWeaponItem() + (s.getWeaponItem() == weapon) + s.shotFromCrossbow() + s.getPierceLevel() + s.getOwner() + s.getRemainingFireTicks();
                }));
                p("arrow made by one of " + picked + " by " + weapon, () -> threw(() -> {
                    ItemStack given = picked.copy();
                    LOG.clear();
                    Shaft s = new Shaft(owner, level, given, weapon);
                    return noted() + " | " + s.position() + s.pickup + s.getPickupItemStackOrigin() + s.getCustomName() + s.getWeaponItem() + s.shotFromCrossbow() + (s.getOwner() == owner) + s.kept().getAllKeys().size();
                }));
            }
        }
        p("arrow told", () -> {
            Shaft s = SHAFT.get().create(level);
            LOG.clear();
            StringBuilder b = new StringBuilder();
            s.setCritArrow(true);
            b.append(s.isCritArrow()).append(s.isNoPhysics());
            s.setNoPhysics(true);
            b.append(s.isCritArrow()).append(s.isNoPhysics()).append(s.noPhysics);
            s.setCritArrow(false);
            b.append(s.isCritArrow()).append(s.isNoPhysics());
            s.setBaseDamage(3.5);
            b.append(s.getBaseDamage());
            s.setSoundEvent(SoundEvents.ANVIL_LAND);
            b.append(s.ground().getLocation());
            s.setOwner(owner);
            b.append(s.pickup);
            s.pickup = AbstractArrow.Pickup.ALLOWED;
            s.setOwner(owner);
            s.setOwner(null);
            b.append(s.pickup).append(s.getOwner() == owner);
            s.picks(new ItemStack(Items.SPECTRAL_ARROW));
            b.append(s.getPickupItemStackOrigin()).append(s.picked()).append(s.picked() == s.getPickupItemStackOrigin());
            s.picks(ItemStack.EMPTY);
            b.append(s.getPickupItemStackOrigin()).append(s.getSlot(0).get()).append(s.getSlot(1).get());
            for (AbstractArrow.Pickup one : AbstractArrow.Pickup.values()) b.append(one).append(one.ordinal());
            for (int i = -2; i < 6; i++) {
                int n = i;
                b.append(threw(() -> AbstractArrow.Pickup.byOrdinal(n)));
            }
            return b.append(" | ").append(noted());
        });
        for (float power : new float[] {0, 1, 1.6F, 3}) {
            p("arrow of a mob " + power, () -> {
                Shaft s = SHAFT.get().create(level);
                s.seed(5);
                s.setBaseDamageFromMob(power);
                return s.getBaseDamage();
            });
        }
        for (double far : new double[] {0, 10, 63.9, 64.1, 127, 129, 200}) p("arrow seen from " + far, () -> SHAFT.get().create(level).shouldRenderAtSqrDistance(far * far));
    }

    private static void flies(ServerLevel level) {
        Vec3[] ways = {new Vec3(1.5, 0.5, 0), new Vec3(0, 0, 0), new Vec3(0, -2, 0), new Vec3(-0.3, 0.2, 2.5), new Vec3(1e-4, 0, -1e-4), new Vec3(3, 3, -3)};
        for (Vec3 way : ways) {
            for (int kind = 0; kind < 5; kind++) {
                int k = kind;
                p("arrow flies " + way + " " + k, () -> {
                    Shaft s = made(level, 4.5, 200, 4.5);
                    s.setDeltaMovement(way);
                    if (k == 1) s.setCritArrow(true);
                    if (k == 2) s.setNoPhysics(true);
                    if (k == 3) s.setNoGravity(true);
                    if (k == 4) s.setRemainingFireTicks(60);
                    LOG.clear();
                    StringBuilder b = new StringBuilder();
                    for (int i = 0; i < 12; i++) {
                        level.tickNonPassenger(s);
                        b.append(s.how()).append(' ').append(s.getRemainingFireTicks()).append(" | ");
                    }
                    return b.append(noted());
                });
            }
        }
        for (float[] a : new float[][] {{0, 0, 0}, {30, 45, 0}, {-60, 200, 5}}) {
            p("arrow shot from " + a[0] + " " + a[1], () -> {
                Shaft s = made(level, 4.5, 200, 4.5);
                OwnEntityProbe.Pet by = OwnEntityProbe.PET.get().create(level);
                s.shootFromRotation(by, a[0], a[1], a[2], 3, 1);
                return s.how() + s.kept().getShort("life");
            });
        }
    }

    private static void sticks(ServerLevel level) {
        BlockPos at = new BlockPos(8, 180, 8);
        Object[][] shots = {{8.5, 183.0, 8.5, 0.0, -1.0, 0.0}, {5.2, 180.4, 8.3, 1.9, 0.1, 0.05}, {8.6, 180.5, 11.0, -0.02, -0.01, -3.0}, {8.5, 178.0, 8.5, 0.0, 1.4, 0.0}, {8.5, 180.5, 8.5, 0.0, 0.0, 0.0},
                {8.5, 180.5, 8.5, 1.0, 0.3, 0.0}, {7.0, 181.5, 7.0, 0.9, -0.6, 0.9}};
        for (String what : List.of("stone", "chest", "repeater")) {
            for (Object[] shot : shots) {
                p("arrow at a " + what + " " + java.util.Arrays.toString(shot), () -> {
                    level.setBlock(at, block(what), 2);
                    Shaft s = made(level, (double) shot[0], (double) shot[1], (double) shot[2]);
                    s.setDeltaMovement((double) shot[3], (double) shot[4], (double) shot[5]);
                    s.setCritArrow(true);
                    LOG.clear();
                    StringBuilder b = new StringBuilder();
                    for (int i = 0; i < 10; i++) {
                        level.tickNonPassenger(s);
                        b.append(s.how()).append(" [").append(noted()).append("] ");
                    }
                    return b;
                });
            }
        }
        p("arrow falls once its block is gone", () -> {
            level.setBlock(at, block("stone"), 2);
            Shaft s = made(level, 8.5, 183, 8.5);
            s.setDeltaMovement(0.1, -1, 0.05);
            for (int i = 0; i < 6; i++) level.tickNonPassenger(s);
            LOG.clear();
            StringBuilder b = new StringBuilder(s.how()).append(s.kept().getShort("life"));
            level.setBlock(at, block("glowstone"), 2);
            level.tickNonPassenger(s);
            b.append(" other ").append(s.how()).append(s.kept().getShort("life")).append(noted());
            s.setDeltaMovement(1, 2, 3);
            level.setBlock(at, block("air"), 2);
            for (int i = 0; i < 3; i++) {
                level.tickNonPassenger(s);
                b.append(" gone ").append(s.how()).append(s.kept().getShort("life")).append(noted());
            }
            return b;
        });
        p("arrow stuck for long", () -> {
            level.setBlock(at, block("stone"), 2);
            Shaft s = made(level, 8.5, 183, 8.5);
            s.setDeltaMovement(0, -1, 0);
            int n = 0;
            while (!s.isRemoved() && n < 2000) {
                level.tickNonPassenger(s);
                n++;
            }
            LOG.clear();
            return n + " " + s.stuckFor() + " " + s.kept().getShort("life") + s.getRemovalReason();
        });
        p("arrow moved", () -> {
            level.setBlock(at, block("stone"), 2);
            Shaft s = made(level, 8.5, 183, 8.5);
            s.setDeltaMovement(0, -1, 0);
            for (int i = 0; i < 6; i++) level.tickNonPassenger(s);
            LOG.clear();
            StringBuilder b = new StringBuilder().append(s.stuck());
            s.move(MoverType.SHULKER, new Vec3(0, 0.5, 0));
            b.append(s.stuck()).append(s.position());
            s.move(MoverType.SELF, new Vec3(0, 0.5, 0));
            return b.append(s.stuck()).append(s.position());
        });
        level.setBlock(at, block("air"), 2);
    }

    private static void hits(ServerLevel level) {
        for (int kind = 0; kind < 12; kind++) {
            int k = kind;
            p("arrow hits " + k, () -> {
                Mark mark = new Mark(level);
                mark.setPos(12.5, 170, 12.5);
                level.addFreshEntity(mark);
                Mark second = null;
                OwnEntityProbe.Pet owner = OwnEntityProbe.PET.get().create(level);
                owner.setPos(5.5, 170, 12.5);
                Shaft s = made(level, 10, 170.8, 12.5);
                s.setDeltaMovement(2, 0.02, 0.01);
                if (k == 1) mark.takes = false;
                if (k == 2) s.setCritArrow(true);
                if (k == 3) s.setOwner(owner);
                if (k == 4) s.setRemainingFireTicks(100);
                if (k == 5) {
                    s.setRemainingFireTicks(100);
                    mark.takes = false;
                }
                if (k >= 6 && k <= 8) {
                    CompoundTag tag = s.kept();
                    tag.putByte("PierceLevel", (byte) (k - 6));
                    s.given(tag);
                    second = new Mark(level);
                    second.setPos(13.8, 170, 12.5);
                    level.addFreshEntity(second);
                    s.setDeltaMovement(5, 0.02, 0.01);
                }
                if (k == 9) s.setBaseDamage(7.3);
                if (k == 10) {
                    s.setDeltaMovement(0.0001, 0, 0);
                    s.setPos(12.5, 170.8, 12.5);
                    mark.takes = false;
                    s.pickup = AbstractArrow.Pickup.DISALLOWED;
                }
                if (k == 11) s.setOwner(mark);
                LOG.clear();
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 4 && !s.isRemoved(); i++) {
                    level.tickNonPassenger(s);
                    b.append(s.how()).append(" [").append(noted()).append("] ");
                }
                b.append(mark.getArrowCount()).append(s.getRemovalReason()).append(s.can(mark));
                mark.discard();
                if (second != null) second.discard();
                LOG.clear();
                return b;
            });
        }
        p("arrow looks for one", () -> {
            Mark mark = new Mark(level);
            mark.setPos(12.5, 170, 12.5);
            level.addFreshEntity(mark);
            Shaft s = made(level, 10, 170.8, 12.5);
            s.setDeltaMovement(4, 0, 0);
            StringBuilder b = new StringBuilder();
            for (double y : new double[] {169.5, 169.69, 169.71, 170, 171, 171.4, 171.69, 171.71}) b.append(s.looks(new Vec3(10, y, 12.5), new Vec3(14, y, 12.5)) == null ? '0' : '1');
            s.setPos(10, 175, 12.5);
            b.append(s.looks(new Vec3(10, 170.5, 12.5), new Vec3(14, 170.5, 12.5)) == null ? '0' : '1');
            mark.discard();
            LOG.clear();
            return b;
        });
    }

    private static void kept(ServerLevel level) {
        p("arrow kept", () -> {
            Shaft s = made(level, 1, 200, 1);
            CompoundTag tag = s.kept();
            StringBuilder b = new StringBuilder();
            for (String key : new TreeSet<>(tag.getAllKeys())) b.append(key).append('=').append(tag.get(key)).append(tag.get(key).getId()).append(' ');
            s.setCritArrow(true);
            s.shakeTime = 5;
            s.setBaseDamage(4.25);
            s.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            s.setSoundEvent(SoundEvents.ANVIL_LAND);
            s.picks(new ItemStack(Items.TIPPED_ARROW));
            CompoundTag all = s.kept();
            b.append("| ");
            for (String key : new TreeSet<>(all.getAllKeys())) b.append(key).append('=').append(all.get(key)).append(' ');
            Shaft read = made(level, 2, 200, 2);
            LOG.clear();
            read.given(all);
            b.append(noted()).append(read.kept().equals(all)).append(read.how()).append(read.pickup).append(read.getBaseDamage()).append(read.ground().getLocation()).append(read.getPickupItemStackOrigin()).append(read.getWeaponItem());
            return b;
        });
        for (String change : List.of("{}", "{pickup:1b}", "{pickup:7b}", "{pickup:-1b}", "{damage:3}", "{damage:3.5f}", "{PierceLevel:4b}", "{inGround:1b,shake:300b}", "{SoundEvent:\"minecraft:block.anvil.land\"}",
                "{SoundEvent:\"minecraft:nope\"}", "{item:{id:\"minecraft:spectral_arrow\",count:3}}", "{item:{id:\"minecraft:nope\",count:3}}", "{weapon:{id:\"minecraft:crossbow\",count:1}}", "{life:1199s}",
                "{inBlockState:{Name:\"minecraft:stone\"}}", "{crit:1b,ShotFromCrossbow:1b}")) {
            p("arrow read " + change, () -> threw(() -> {
                Shaft s = made(level, 1, 200, 1);
                s.setBaseDamage(9);
                s.setSoundEvent(SoundEvents.ANVIL_BREAK);
                LOG.clear();
                CompoundTag tag;
                try {
                    tag = net.minecraft.nbt.TagParser.parseTag(change);
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                    throw new IllegalStateException(e);
                }
                s.given(tag);
                CompoundTag back = s.kept();
                StringBuilder b = new StringBuilder(noted()).append(" | ").append(s.pickup).append(s.getBaseDamage()).append(s.getPierceLevel()).append(s.stuck()).append(s.shakeTime).append(s.isCritArrow()).append(s.shotFromCrossbow())
                        .append(s.ground().getLocation()).append(s.getPickupItemStackOrigin()).append(s.getWeaponItem());
                for (String key : new TreeSet<>(back.getAllKeys())) b.append(' ').append(key).append('=').append(back.get(key));
                return b;
            }));
        }
    }
}
