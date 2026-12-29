package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Entities of a mod's own classes: how they are made, what they show their clients, how they come to a level, tick in it and leave it; a
 * projectile's aim, flight, owner and hits; a mob's attributes and goals. In a server, its overworld; with the stand-ins, a world that
 * keeps them (probe/natives/HorizonAsk.java). Called by GameBlocksProbe, a world open.
 */
final class OwnEntityProbe {
    private OwnEntityProbe() {}

    private static final List<String> LOG = new ArrayList<>();
    static final DeferredHolder<EntityType<?>, EntityType<Dart>> DART = EntityTypeProbe.ENTITIES.register("dart",
            () -> EntityType.Builder.<Dart>of(Dart::new, MobCategory.MISC).sized(0.25F, 0.25F).eyeHeight(0.2125F).build("dart"));
    static final DeferredHolder<EntityType<?>, EntityType<Pet>> PET = EntityTypeProbe.ENTITIES.register("pet",
            () -> EntityType.Builder.<Pet>of(Pet::new, MobCategory.MISC).sized(0.9F, 1.4F).eyeHeight(1.3F).build("pet"));

    /** Named here so that they are registered with these. */
    static final Object BEINGS = BeingProbe.BEAST;

    /** With the mod's other listeners (InServer); the stand-ins are given them by run(). */
    static void attributes(EntityAttributeCreationEvent event) {
        event.put(PET.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 7.0).add(Attributes.MOVEMENT_SPEED, 0.3F).build());
        BeingProbe.attributes(event);
    }

    /** What was noted since last asked. */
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

    static class Dart extends Projectile {
        static final EntityDataAccessor<Integer> N = SynchedEntityData.defineId(Dart.class, EntityDataSerializers.INT);
        static final EntityDataAccessor<String> S = SynchedEntityData.defineId(Dart.class, EntityDataSerializers.STRING);
        int held = 5;
        Entity seen;
        double up;
        float[] looks;

        Dart(EntityType<? extends Projectile> type, Level level) {
            super(type, level);
            LOG.add("made " + held + " " + position() + getBoundingBox() + xo + yo + zo + " " + getEyeHeight() + " " + (entityData != null) + " " + tickCount);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            LOG.add("define " + held + " " + (getType() == DART.get()) + " " + (level() != null) + position() + (entityData != null));
            builder.define(N, 3).define(S, "x");
        }

        @Override
        public void onSyncedDataUpdated(EntityDataAccessor<?> which) {
            LOG.add("updated " + which.id() + " " + entityData.get(N) + entityData.get(S));
            super.onSyncedDataUpdated(which);
        }

        @Override
        public void tick() {
            LOG.add("tick " + tickCount + " from " + xo + " " + yo + " " + zo + " " + yRotO + " " + xRotO + " at " + position() + " old " + xOld + " " + yOld + " " + zOld);
            super.tick();
            if (up != 0) {
                setPos(getX(), getY() + up, getZ());
                setYRot(getYRot() + 10);
            }
        }

        @Override
        public void baseTick() {
            LOG.add("base" + (seen == null ? "" : " " + canHitEntity(seen)));
            super.baseTick();
        }

        @Override
        protected void onHit(HitResult result) {
            LOG.add("hit " + result.getType());
            super.onHit(result);
        }

        @Override
        protected void onHitEntity(EntityHitResult result) {
            LOG.add("hits entity");
            super.onHitEntity(result);
        }

        @Override
        protected void onHitBlock(BlockHitResult result) {
            LOG.add("hits block");
            super.onHitBlock(result);
        }

        @Override
        public void gameEvent(Holder<GameEvent> event, Entity by) {
            LOG.add("event " + event.getRegisteredName() + " " + (by == null ? "none" : by == this ? "itself" : by.getClass().getSimpleName()));
            super.gameEvent(event, by);
        }

        @Override
        public void setPos(double x, double y, double z) {
            LOG.add("put " + x + " " + y + " " + z);
            super.setPos(x, y, z);
        }

        @Override
        public void onAddedToLevel() {
            LOG.add("added");
            super.onAddedToLevel();
        }

        @Override
        public void onRemovedFromLevel() {
            LOG.add("let go");
            super.onRemovedFromLevel();
        }

        @Override
        public void remove(RemovalReason reason) {
            LOG.add("remove " + reason);
            super.remove(reason);
        }

        @Override
        public float getViewXRot(float partialTicks) {
            return looks == null ? super.getViewXRot(partialTicks) : looks[0] * partialTicks;
        }

        @Override
        public float getViewYRot(float partialTick) {
            return looks == null ? super.getViewYRot(partialTick) : looks[1] * partialTick;
        }

        void seed(long seed) {
            random.setSeed(seed);
        }

        void hits(HitResult result) {
            onHit(result);
        }

        boolean can(Entity entity) {
            return canHitEntity(entity);
        }

        boolean by(Entity entity) {
            return ownedBy(entity);
        }

        void turns() {
            updateRotation();
        }

        static float between(float a, float b) {
            return lerpRotation(a, b);
        }

        CompoundTag kept() {
            CompoundTag tag = new CompoundTag();
            addAdditionalSaveData(tag);
            return tag;
        }

        void given(CompoundTag tag) {
            readAdditionalSaveData(tag);
        }

        SynchedEntityData data() {
            return entityData;
        }
    }

    static class Pet extends PathfinderMob {
        static final EntityDataAccessor<Boolean> B = SynchedEntityData.defineId(Pet.class, EntityDataSerializers.BOOLEAN);
        int held = 5;

        Pet(EntityType<? extends PathfinderMob> type, Level level) {
            super(type, level);
            LOG.add("made " + held + " goals " + goalSelector.getAvailableGoals().size() + " floats " + getNavigation().canFloat() + " walks " + getNavigation().getClass().getSimpleName());
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            super.defineSynchedData(builder);
            LOG.add("define " + held);
            builder.define(B, true);
        }

        @Override
        protected void registerGoals() {
            super.registerGoals();
            LOG.add("goals " + held + " " + (level() != null) + (getNavigation() != null) + (goalSelector != null) + (entityData != null) + " " + getLookControl().getClass().getSimpleName());
            goalSelector.addGoal(1, new Aim("own", true, Goal.Flag.MOVE));
        }

        @Override
        public void tick() {
            LOG.add("tick " + tickCount);
            super.tick();
            LOG.add("ticked");
        }

        @Override
        public void baseTick() {
            LOG.add("base");
            super.baseTick();
        }

        @Override
        public void aiStep() {
            LOG.add("ai");
            super.aiStep();
        }

        @Override
        protected void customServerAiStep() {
            LOG.add("own ai");
            super.customServerAiStep();
        }

        @Override
        protected void pushEntities() {
            LOG.add("push");
            super.pushEntities();
        }
    }

    /** A goal that notes what it is asked. */
    static class Aim extends Goal {
        final String name;
        boolean use;
        boolean goes = true;
        boolean every;
        boolean lets = true;

        Aim(String name, boolean use, Flag... flags) {
            this.name = name;
            this.use = use;
            setFlags(flags.length == 0 ? EnumSet.noneOf(Flag.class) : EnumSet.copyOf(Arrays.asList(flags)));
        }

        @Override
        public boolean canUse() {
            LOG.add(name + "?" + use);
            return use;
        }

        @Override
        public boolean canContinueToUse() {
            LOG.add(name + "+" + goes);
            return goes;
        }

        @Override
        public boolean isInterruptable() {
            return lets;
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return every;
        }

        @Override
        public void start() {
            LOG.add(name + " starts");
        }

        @Override
        public void stop() {
            LOG.add(name + " stops");
        }

        @Override
        public void tick() {
            LOG.add(name + " ticks");
        }

        int whole(int ticks) {
            return adjustedTickDelay(ticks);
        }

        static int half(int ticks) {
            return reducedTickDelay(ticks);
        }
    }

    private static String turned(Entity e) {
        return e.getYRot() + " " + e.getXRot() + " " + e.yRotO + " " + e.xRotO;
    }

    static void run(ServerLevel level) {
        if (GameProbe.LEVEL == null) {
            // The bridge's part: the mod's listeners, then what they gave.
            Map<EntityType<? extends LivingEntity>, AttributeSupplier> given = new HashMap<>();
            attributes(new EntityAttributeCreationEvent(given));
            try {
                Class.forName("net.minecraft.world.entity.ai.attributes.DefaultAttributes").getMethod("horizonCreated", Map.class).invoke(null, given);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.EntityTickEvent.Pre.class, e -> {
            if (e.getEntity() instanceof Dart || e.getEntity() instanceof Pet) LOG.add("pre " + e.getEntity().tickCount);
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.EntityTickEvent.Post.class, e -> {
            if (e.getEntity() instanceof Dart || e.getEntity() instanceof Pet) LOG.add("post " + e.getEntity().tickCount);
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityEvent.EntityConstructing.class, e -> {
            if (e.getEntity() instanceof Dart d) LOG.add("constructing " + d.held + (d.getEntityData() != null));
        });
        BeingProbe.given();
        shown(level);
        serializers();
        aims(level);
        attributes(level);
        goals();
        inLevel(level);
        ArrowProbe.run(level);
        ShotProbe.run(level);
        BeingProbe.run(level);
        BeingProbe.taken();
    }

    private static void shown(ServerLevel level) {
        p("own entity made", () -> {
            LOG.clear();
            Dart d = DART.get().create(level);
            return noted() + " | " + d.isRemoved() + d.isAlive() + d.isPickable() + d.isPushable() + d.isAttackable() + d.canBeHitByProjectile() + d.isAddedToLevel() + d.fireImmune() + d.getRemainingFireTicks()
                    + " " + d.getName().getString();
        });
        p("own mob made", () -> {
            LOG.clear();
            Pet pet = PET.get().create(level);
            return noted() + " | " + pet.isPickable() + pet.isPushable() + pet.getMaxHeadXRot() + " " + pet.getMaxHeadYRot() + " " + pet.getHeadRotSpeed() + " " + pet.removeWhenFarAway(1000) + " "
                    + pet.getEyeHeight() + " " + pet.getNavigation().isDone() + pet.getNavigation().isInProgress() + pet.getNavigation().getTargetPos();
        });
        p("own entity between ticks", () -> {
            Dart at = DART.get().create(level);
            at.setPos(10, 20, 30);
            at.xo = 8;
            at.yo = 21;
            at.zo = 30;
            at.xOld = 6;
            at.yOld = 25;
            at.zOld = 34;
            at.setXRot(30);
            at.xRotO = 10;
            at.setYRot(10);
            at.yRotO = 350;
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 2; i++) {
                for (float t : new float[] {0, 0.25F, 0.5F, 1}) {
                    b.append(at.getViewXRot(t)).append(' ').append(at.getViewYRot(t)).append(at.getViewVector(t)).append(at.getUpVector(t)).append(at.getEyePosition(t)).append(at.getPosition(t)).append("; ");
                }
                at.looks = new float[] {-20, 75};
            }
            return b;
        });
        Dart d = DART.get().create(level);
        SynchedEntityData data = d.data();
        LOG.clear();
        p("own data numbers", () -> Dart.N.id() + " " + Dart.S.id() + " " + Pet.B.id() + " " + Dart.N + " " + Dart.N.equals(new EntityDataAccessor<>(Dart.N.id(), EntityDataSerializers.STRING)) + " " + Dart.N.hashCode()
                + " " + (Dart.N.serializer() == EntityDataSerializers.INT) + EntityDataSerializers.INT.createAccessor(4));
        p("own data", () -> {
            StringBuilder b = new StringBuilder().append(data.get(Dart.N)).append(data.get(Dart.S)).append(data.isDirty()).append(data.getNonDefaultValues()).append(data.packDirty());
            data.set(Dart.N, 3);
            b.append(" same ").append(noted()).append(data.isDirty());
            data.set(Dart.N, 4);
            b.append(" other ").append(noted()).append(data.isDirty()).append(data.getNonDefaultValues().size());
            data.set(Dart.N, 4, true);
            b.append(" forced ").append(noted()).append(data.isDirty());
            List<SynchedEntityData.DataValue<?>> packed = data.packDirty();
            b.append(" packed ").append(packed.size()).append(packed.get(0).id()).append(packed.get(0).value()).append(packed.get(0).serializer() == EntityDataSerializers.INT).append(data.isDirty()).append(data.packDirty());
            data.set(Dart.N, 3);
            data.set(Dart.S, "y");
            b.append(" back ").append(noted()).append(data.getNonDefaultValues().get(0).value());
            return b;
        });
        p("own data wrong", () -> threw(() -> new SynchedEntityData.Builder(d).define(Dart.N, 1).define(Dart.N, 1)) + " | " + threw(() -> new SynchedEntityData.Builder(d).define(Pet.B, true)) + " | "
                + threw(() -> data.get(Pet.B)));
        noted();
    }

    private static void serializers() {
        p("own data serializers", () -> {
            StringBuilder b = new StringBuilder();
            for (EntityDataSerializer<?> s : List.of(EntityDataSerializers.BYTE, EntityDataSerializers.INT, EntityDataSerializers.LONG, EntityDataSerializers.FLOAT, EntityDataSerializers.STRING,
                    EntityDataSerializers.COMPONENT, EntityDataSerializers.OPTIONAL_COMPONENT, EntityDataSerializers.ITEM_STACK, EntityDataSerializers.BOOLEAN, EntityDataSerializers.BLOCK_POS,
                    EntityDataSerializers.OPTIONAL_BLOCK_POS, EntityDataSerializers.DIRECTION, EntityDataSerializers.OPTIONAL_UUID, EntityDataSerializers.BLOCK_STATE, EntityDataSerializers.OPTIONAL_BLOCK_STATE,
                    EntityDataSerializers.COMPOUND_TAG, EntityDataSerializers.OPTIONAL_GLOBAL_POS, EntityDataSerializers.VECTOR3)) {
                int id = EntityDataSerializers.getSerializedId(s);
                b.append(id).append(EntityDataSerializers.getSerializer(id) == s).append(' ');
            }
            CompoundTag tag = new CompoundTag();
            tag.putInt("a", 1);
            CompoundTag copy = EntityDataSerializers.COMPOUND_TAG.copy(tag);
            net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 3), other = EntityDataSerializers.ITEM_STACK.copy(stack);
            EntityDataSerializer<String> own = EntityDataSerializer.forValueType(EntityDataSerializers.STRING.codec().cast());
            String text = new String("own");
            return b.append(copy.equals(tag)).append(copy == tag).append(other.getCount()).append(other == stack).append(own.copy(text) == text).append(own.codec() == EntityDataSerializers.STRING.codec())
                    .append(EntityDataSerializers.getSerializedId(own)).append(threw(() -> {
                        EntityDataSerializers.registerSerializer(own);
                        return "ok";
                    }));
        });
    }

    private static void aims(ServerLevel level) {
        double[][] ways = {{1, 0, 0}, {0, 1, 0}, {0, 0, -3}, {1, 2, 3}, {0, 0, 0}, {-0.3, -0.8, 0.1}, {1e-3, 5, -7}};
        for (double[] w : ways) {
            for (float off : new float[] {0, 1, 5.5F, 20}) {
                p("own aim " + Arrays.toString(w) + " " + off, () -> {
                    Dart d = DART.get().create(level);
                    d.seed(42);
                    Vec3 way = d.getMovementToShoot(w[0], w[1], w[2], 1.5F, off);
                    d.seed(42);
                    d.shoot(w[0], w[1], w[2], 1.5F, off);
                    return way + " " + d.getDeltaMovement() + " " + turned(d) + " " + d.hasImpulse;
                });
            }
        }
        Dart by = DART.get().create(level);
        by.setDeltaMovement(0.1, 0.2, 0.3);
        for (float[] a : new float[][] {{0, 0, 0}, {30, 45, 0}, {-60, 200, 5}, {89, -170, -20}, {-90, 720, 1}, {12.5F, -33.3F, 7}}) {
            p("own aim from " + Arrays.toString(a), () -> {
                Dart d = DART.get().create(level);
                d.seed(7);
                d.shootFromRotation(by, a[0], a[1], a[2], 0.5F, 1);
                return d.getDeltaMovement() + " " + turned(d) + " " + d.getOwner() + by.onGround();
            });
        }
        p("own turn between", () -> {
            StringBuilder b = new StringBuilder();
            for (float[] a : new float[][] {{0, 0}, {10, 350}, {-179, 179}, {400, 10}, {-900, 90}, {180, -180}, {0.1F, 179.95F}, {0, 180}, {0, -180}}) b.append(Dart.between(a[0], a[1])).append(' ');
            Dart d = DART.get().create(level);
            d.setDeltaMovement(1, 2, 3);
            d.xRotO = 10;
            d.yRotO = 300;
            d.turns();
            b.append(turned(d));
            for (float part : new float[] {0.2F, 0.5F, 1}) {
                d.xRotO = -170;
                d.yRotO = 300;
                ProjectileUtil.rotateTowardsMovement(d, part);
                b.append(" | ").append(turned(d));
            }
            Dart still = DART.get().create(level);
            still.yRotO = 40;
            ProjectileUtil.rotateTowardsMovement(still, 0.5F);
            return b.append(" | ").append(turned(still));
        });
        p("own kept", () -> {
            Dart d = DART.get().create(level), owner = DART.get().create(level), read = DART.get().create(level);
            StringBuilder b = new StringBuilder().append(d.kept()).append(d.getOwner()).append(d.getEffectSource() == d).append(threw(() -> d.by(null)).startsWith("threw NullPointerException")).append(d.by(owner));
            d.setOwner(null);
            d.setOwner(owner);
            b.append(d.getOwner() == owner).append(d.getEffectSource() == owner).append(d.by(owner)).append(d.by(read));
            d.setOwner(null);
            b.append(d.getOwner() == owner);
            CompoundTag kept = d.kept();
            b.append(kept.getAllKeys().size()).append(kept.getUUID("Owner").equals(owner.getUUID())).append(kept.contains("LeftOwner"));
            kept.putBoolean("LeftOwner", true);
            kept.putBoolean("HasBeenShot", true);
            read.given(kept);
            CompoundTag again = read.kept();
            return b.append(again.equals(kept)).append(again.getBoolean("LeftOwner"));
        });
    }

    private static void attributes(ServerLevel level) {
        AttributeSupplier mob = Mob.createMobAttributes().build(), living = LivingEntity.createLivingAttributes().build(), none = AttributeSupplier.builder().build();
        p("own attributes", () -> {
            StringBuilder b = new StringBuilder();
            for (Holder<net.minecraft.world.entity.ai.attributes.Attribute> h : List.of(Attributes.ARMOR, Attributes.ARMOR_TOUGHNESS, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_KNOCKBACK, Attributes.ATTACK_SPEED,
                    Attributes.BLOCK_INTERACTION_RANGE, Attributes.BURNING_TIME, Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, Attributes.FALL_DAMAGE_MULTIPLIER, Attributes.FOLLOW_RANGE, Attributes.GRAVITY,
                    Attributes.JUMP_STRENGTH, Attributes.KNOCKBACK_RESISTANCE, Attributes.MAX_ABSORPTION, Attributes.MAX_HEALTH, Attributes.MOVEMENT_EFFICIENCY, Attributes.MOVEMENT_SPEED, Attributes.OXYGEN_BONUS,
                    Attributes.SAFE_FALL_DISTANCE, Attributes.SCALE, Attributes.SNEAKING_SPEED, Attributes.STEP_HEIGHT, Attributes.SUBMERGED_MINING_SPEED, Attributes.WATER_MOVEMENT_EFFICIENCY,
                    net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED, net.neoforged.neoforge.common.NeoForgeMod.NAMETAG_DISTANCE)) {
                b.append(h.getRegisteredName()).append('=').append(living.hasAttribute(h) ? living.getBaseValue(h) + "/" + living.getValue(h) : "-").append(mob.hasAttribute(h) ? mob.getBaseValue(h) : "-").append(' ');
            }
            return b;
        });
        p("own attributes built", () -> {
            net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.parse("a:b");
            AttributeSupplier.Builder made = Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 5000).add(Attributes.ATTACK_DAMAGE);
            AttributeSupplier with = made.build();
            StringBuilder b = new StringBuilder().append(threw(() -> none.getValue(Attributes.MAX_HEALTH))).append(threw(() -> none.getBaseValue(Attributes.MAX_HEALTH)))
                    .append(threw(() -> none.getModifierValue(Attributes.MAX_HEALTH, id))).append(none.createInstance(x -> {}, Attributes.MAX_HEALTH)).append(with.getBaseValue(Attributes.MAX_HEALTH))
                    .append(' ').append(with.getValue(Attributes.MAX_HEALTH)).append(' ').append(with.getBaseValue(Attributes.ATTACK_DAMAGE)).append(made.hasAttribute(Attributes.SNEAKING_SPEED))
                    .append(made.hasAttribute(Attributes.MAX_HEALTH)).append(threw(() -> with.getModifierValue(Attributes.MAX_HEALTH, id))).append(with.hasModifier(Attributes.MAX_HEALTH, id));
            b.append(threw(() -> made.add(Attributes.SNEAKING_SPEED, 1))).append(with.hasAttribute(Attributes.SNEAKING_SPEED)).append(made.hasAttribute(Attributes.SNEAKING_SPEED));
            AttributeSupplier.Builder both = AttributeSupplier.builder().add(Attributes.SNEAKING_SPEED, 0.5);
            both.combine(made);
            return b.append(both.build().getBaseValue(Attributes.SNEAKING_SPEED)).append(both.build().getBaseValue(Attributes.MAX_HEALTH)).append(new AttributeSupplier.Builder(with).build().getBaseValue(Attributes.MAX_HEALTH));
        });
        p("own attributes twice", () -> {
            EntityAttributeCreationEvent e = new EntityAttributeCreationEvent(new HashMap<>());
            return threw(() -> {
                e.put(PET.get(), mob);
                return "ok";
            });
        });
        p("own mob minds", () -> {
            Pet pet = PET.get().create(level);
            StringBuilder b = new StringBuilder();
            for (PathType t : PathType.values()) b.append(pet.getPathfindingMalus(t)).append(' ');
            pet.setPathfindingMalus(PathType.WATER, -1);
            b.append(pet.getPathfindingMalus(PathType.WATER));
            new FloatGoal(pet);
            return b.append(pet.getNavigation().canFloat());
        });
        noted();
    }

    /** The server's profiler, which the game's selector tells where it is; the stand-ins' asks none. */
    @SuppressWarnings("unchecked")
    private static java.util.function.Supplier<net.minecraft.util.profiling.ProfilerFiller> profiler() {
        try {
            return (java.util.function.Supplier<net.minecraft.util.profiling.ProfilerFiller>) Level.class.getMethod("getProfilerSupplier").invoke(GameProbe.LEVEL);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void goals() {
        p("own goals", () -> {
            LOG.clear();
            StringBuilder b = new StringBuilder();
            Aim a = new Aim("a", true, Goal.Flag.MOVE, Goal.Flag.LOOK), d = new Aim("d", true, Goal.Flag.LOOK), e = new Aim("e", true, Goal.Flag.JUMP), f = new Aim("f", false), g = new Aim("g", true);
            b.append(a).append(a.getFlags()).append(f.getFlags()).append(a.whole(10)).append(' ').append(a.whole(7)).append(' ').append(Aim.half(10)).append(Aim.half(7)).append(Aim.half(0)).append(Aim.half(-3));
            GoalSelector goals = new GoalSelector(GameProbe.LEVEL == null ? null : profiler());
            goals.addGoal(3, a);
            goals.addGoal(2, d);
            goals.addGoal(1, e);
            goals.addGoal(0, f);
            goals.addGoal(5, g);
            for (WrappedGoal w : goals.getAvailableGoals()) b.append(((Aim) w.getGoal()).name).append(w.getPriority()).append(w.isRunning());
            goals.tick();
            b.append(" 1 ").append(noted());
            goals.tick();
            b.append(" 2 ").append(noted());
            d.goes = false;
            goals.tick();
            b.append(" d ends ").append(noted());
            d.use = false;
            goals.tick();
            b.append(" d won't ").append(noted());
            d.use = true;
            a.lets = false;
            goals.tick();
            b.append(" a holds ").append(noted());
            a.lets = true;
            goals.tick();
            b.append(" a lets ").append(noted());
            d.goes = true;
            goals.disableControlFlag(Goal.Flag.JUMP);
            goals.tick();
            b.append(" no jump ").append(noted());
            goals.setControlFlag(Goal.Flag.JUMP, true);
            goals.tick();
            b.append(" jump ").append(noted());
            e.every = true;
            goals.tickRunningGoals(false);
            b.append(" every ").append(noted());
            goals.tickRunningGoals(true);
            b.append(" all ").append(noted());
            goals.removeGoal(d);
            b.append(" without d ").append(noted());
            goals.removeAllGoals(x -> x == g || x == f);
            b.append(" without g and f ").append(noted()).append(goals.getAvailableGoals().size());
            goals.addGoal(1, a);
            return b.append(goals.getAvailableGoals().size());
        });
        p("own goals wrapped", () -> {
            Aim a = new Aim("a", true, Goal.Flag.MOVE);
            WrappedGoal one = new WrappedGoal(3, a), two = new WrappedGoal(1, a);
            StringBuilder b = new StringBuilder().append(one.equals(two)).append(one.hashCode() == a.hashCode()).append(one.canBeReplacedBy(two)).append(two.canBeReplacedBy(one)).append(one.canBeReplacedBy(one)).append(one.equals(a))
                    .append(one.getFlags()).append(one.isInterruptable()).append(one.requiresUpdateEveryTick());
            one.start();
            one.start();
            one.tick();
            one.stop();
            one.stop();
            return b.append(noted());
        });
    }

    private static void inLevel(ServerLevel level) {
        Pet pet = PET.get().create(level);
        pet.setPos(30.5, 150, 30.5);
        level.addFreshEntity(pet);
        LOG.clear();
        p("own mob there", () -> pet.isAddedToLevel() + " " + pet.isPickable() + pet.isPushable() + pet.canBeHitByProjectile() + pet.getMaxHealth() + " " + pet.getHealth() + " "
                + pet.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) + " " + pet.getAttributeValue(Attributes.FOLLOW_RANGE) + (level.getEntity(pet.getId()) == pet) + (level.getEntity(pet.getUUID()) == pet));
        p("own mob ticks", () -> {
            pet.tickCount = 0;
            // By its number, its goals think at the odd ticks or the even ones: told of both.
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 4; i++) {
                LOG.clear();
                level.tickNonPassenger(pet);
                String all = noted();
                boolean thinks = (pet.getId() + pet.tickCount) % 2 == 0 || pet.tickCount == 1;
                b.append(all.contains("own ticks") == thinks).append(all.replaceAll("own(\\?true|\\+true| starts| ticks); ", "")).append(" | ");
            }
            return b;
        });
        pet.setPos(30.5, 150, 30.5);
        Dart d = DART.get().create(level);
        for (double y : new double[] {150.1, 151.4, 151.5, 151.69, 151.71, 152}) {
            for (float wider : new float[] {-1, 0, 0.1F}) {
                p("own in its way " + y + " " + wider, () -> {
                    Vec3 from = new Vec3(27, y, 30.5), to = new Vec3(34, y, 30.5);
                    AABB box = new AABB(from, to).inflate(1);
                    EntityHitResult hit = wider < 0 ? ProjectileUtil.getEntityHitResult(level, d, from, to, box, e -> true) : ProjectileUtil.getEntityHitResult(level, d, from, to, box, e -> true, wider);
                    return hit == null ? "none" : (hit.getEntity() == pet) + " " + hit.getType() + hit.getLocation().equals(pet.position());
                });
            }
        }
        for (Vec3 way : new Vec3[] {Vec3.ZERO, new Vec3(1, 0, 0), new Vec3(-2, 0, 0), new Vec3(0, 3, 0)}) {
            p("own left " + way, () -> {
                StringBuilder b = new StringBuilder();
                double[][] sides = {{1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {-0.7, 0, 0.7}};
                for (double[] side : sides) {
                    for (int i = 0; i < 120; i++) {
                        Dart x = DART.get().create(level);
                        x.setOwner(pet);
                        x.setPos(30.5 + side[0] * i * 0.05, 150 + side[1] * i * 0.05, 30.5 + side[2] * i * 0.05);
                        x.setDeltaMovement(way);
                        x.seen = pet;
                        LOG.clear();
                        x.tick();
                        if (!x.can(pet)) continue;
                        b.append(i).append(noted().contains("base true")).append(' ');
                        break;
                    }
                }
                return b;
            });
        }
        p("own flight", () -> {
            StringBuilder b = new StringBuilder();
            Dart x = DART.get().create(level);
            x.setPos(3.5, 190, 3.5);
            x.setOwner(pet);
            x.up = 1;
            LOG.clear();
            b.append(level.addFreshEntity(x)).append(level.addFreshEntity(x)).append(noted()).append(x.isAddedToLevel()).append(level.getEntity(x.getId()) == x).append(x.getOwner() == pet);
            for (int i = 0; i < 3; i++) {
                level.tickNonPassenger(x);
                b.append(" | ").append(noted());
            }
            b.append(" | ").append(x.hurt(new net.minecraft.world.damagesource.DamageSource(level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                    .getHolderOrThrow(net.minecraft.world.damagesource.DamageTypes.GENERIC)), 3)).append(x.getPassengers()).append(x.isVehicle()).append(x.isPassenger()).append(x.getVehicle()).append(x.getRootVehicle() == x)
                    .append(x.isRemoved()).append(level.getEntity(x.getUUID()) == x).append(level.getEntities(pet, x.getBoundingBox().inflate(0.5)).contains(x)).append(level.getEntities(pet, x.getBoundingBox().move(3, 0, 0)).contains(x))
                    .append(level.getEntitiesOfClass(Dart.class, x.getBoundingBox()).size()).append(x.isInWater()).append(x.onGround()).append(x.isOnFire()).append(x.isSilent()).append(x.isNoGravity()).append(x.isCrouching())
                    .append(x.isSprinting()).append(x.isInvisible()).append(x.isInLava()).append(x.getAirSupply()).append(x.getMaxAirSupply()).append(noted());
            x.stopRiding();
            x.discard();
            b.append(" | ").append(noted()).append(x.isAddedToLevel()).append(x.isRemoved()).append(x.getRemovalReason()).append(level.getEntity(x.getId())).append(level.addFreshEntity(x));
            return b.append(noted());
        });
        p("own hits", () -> {
            StringBuilder b = new StringBuilder();
            BlockPos at = new BlockPos(3, 90, 3);
            level.setBlock(at, net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.parse("stone")).defaultBlockState(), 2);
            Dart x = DART.get().create(level);
            x.setPos(3.5, 92, 3.5);
            LOG.clear();
            x.hits(new BlockHitResult(new Vec3(3.5, 91, 3.5), Direction.UP, at, false));
            b.append(noted());
            x.hits(new EntityHitResult(pet));
            b.append(" | ").append(noted());
            x.hits(BlockHitResult.miss(new Vec3(1, 2, 3), Direction.UP, at));
            EntityHitResult hit = new EntityHitResult(pet, new Vec3(1, 2, 3));
            return b.append(" | ").append(noted()).append(hit.getLocation()).append(net.neoforged.neoforge.event.EventHooks.onProjectileImpact(x, hit));
        });
        p("own fire and depth", () -> {
            StringBuilder b = new StringBuilder();
            for (int fire : new int[] {-1, 0, 1, 3, 9, 41}) {
                Dart x = DART.get().create(level);
                x.setPos(3, 150, 3);
                x.setRemainingFireTicks(fire);
                x.baseTick();
                b.append(x.getRemainingFireTicks()).append(x.isRemoved()).append(' ');
            }
            for (double y : new double[] {-127.9, -128, -128.1}) {
                Dart x = DART.get().create(level);
                x.setPos(3, y, 3);
                x.baseTick();
                b.append(x.isRemoved()).append(x.getRemovalReason());
            }
            Dart x = DART.get().create(level);
            x.setPos(8.5, 120, 8.5);
            x.setPosRaw(1, 2, 3);
            return b.append(x.position()).append(x.getBoundingBox()).append(x.blockPosition());
        });
        p("own ways", () -> {
            Pet other = PET.get().create(level);
            other.setPos(4.5, 151, 4.5);
            StringBuilder b = new StringBuilder().append(other.getNavigation().createPath(pet, 0)).append(other.getNavigation().moveTo(pet, 1)).append(other.getNavigation().moveTo((net.minecraft.world.level.pathfinder.Path) null, 1));
            FloatGoal floats = new FloatGoal(other);
            LookAtPlayerGoal looks = new LookAtPlayerGoal(other, net.minecraft.world.entity.player.Player.class, 8);
            RandomLookAroundGoal round = new RandomLookAroundGoal(other);
            b.append(floats.getFlags()).append(floats.requiresUpdateEveryTick()).append(floats.canUse()).append(looks.getFlags()).append(looks.requiresUpdateEveryTick()).append(looks).append(looks.canUse())
                    .append(round.getFlags()).append(round.requiresUpdateEveryTick());
            round.start();
            round.tick();
            double dx = other.getLookControl().getWantedX() - other.getX(), dz = other.getLookControl().getWantedZ() - other.getZ();
            b.append(round.canContinueToUse()).append(Math.round(1000 * Math.sqrt(dx * dx + dz * dz))).append(other.getLookControl().getWantedY() == other.getEyeY());
            int ticks = 1;
            while (round.canContinueToUse()) {
                round.tick();
                ticks++;
            }
            b.append(ticks >= 21 && ticks <= 40);
            other.getLookControl().setLookAt(pet, 6, 4);
            b.append(other.getLookControl().getWantedX()).append(' ').append(other.getLookControl().getWantedY() == pet.getEyeY());
            other.getLookControl().setLookAt(d);
            return b.append(' ').append(other.getLookControl().getWantedY());
        });
        pet.discard();
        p("own owner gone", () -> {
            Dart x = DART.get().create(level);
            x.setOwner(pet);
            return x.getOwner() + " " + (x.getEffectSource() == x) + pet.isPickable() + pet.isPushable() + pet.canBeHitByProjectile() + x.can(pet) + pet.isAlive();
        });
        noted();
    }
}
