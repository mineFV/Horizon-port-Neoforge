package com.example.counter;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's own entities: a spark, which its own tick moves and which says where it is, and a helper, which lives: what it does is what its goals say. */
final class Beings {
    private Beings() {}

    static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Counter.MODID);
    static final DeferredHolder<EntityType<?>, EntityType<Spark>> SPARK = TYPES.register("spark",
            () -> EntityType.Builder.<Spark>of(Spark::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(4).updateInterval(10).fireImmune().build("spark"));
    static final DeferredHolder<EntityType<?>, EntityType<Helper>> HELPER = TYPES.register("helper",
            () -> EntityType.Builder.<Helper>of(Helper::new, MobCategory.CREATURE).sized(0.5F, 0.75F).build("helper"));

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(HELPER.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 3.0).add(Attributes.MOVEMENT_SPEED, 0.25).build());
    }

    /** It falls faster and faster, and is gone at its fourth tick; it saves how many it had. */
    static final class Spark extends Entity {
        private static final EntityDataAccessor<Integer> LIFE = SynchedEntityData.defineId(Spark.class, EntityDataSerializers.INT);

        Spark(EntityType<Spark> type, Level level) {
            super(type, level);
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder builder) {
            builder.define(LIFE, 0);
        }

        int life() {
            return entityData.get(LIFE);
        }

        @Override
        public void tick() {
            super.tick();
            entityData.set(LIFE, life() + 1);
            setDeltaMovement(getDeltaMovement().add(0.0, -0.25, 0.0));
            setPos(position().add(getDeltaMovement()));
            level().levelEvent(1500 + life(), blockPosition(), (int) Math.round(getY() * 100));
            if (life() == 4) discard();
        }

        @Override
        protected void readAdditionalSaveData(CompoundTag tag) {
            entityData.set(LIFE, tag.getInt("life"));
        }

        @Override
        protected void addAdditionalSaveData(CompoundTag tag) {
            tag.putInt("life", life());
        }
    }

    /** It goes to where it was told, and says so once it has; it saves how many times. */
    static final class Helper extends PathfinderMob {
        int trips;

        Helper(EntityType<Helper> type, Level level) {
            super(type, level);
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new Trip(this));
        }

        @Override
        public void readAdditionalSaveData(CompoundTag tag) {
            super.readAdditionalSaveData(tag);
            trips = tag.getInt("trips");
        }

        @Override
        public void addAdditionalSaveData(CompoundTag tag) {
            super.addAdditionalSaveData(tag);
            tag.putInt("trips", trips);
        }
    }

    static final class Trip extends Goal {
        private final Helper helper;

        Trip(Helper helper) {
            this.helper = helper;
        }

        @Override
        public boolean canUse() {
            return helper.trips < 2 && helper.onGround();
        }

        @Override
        public boolean canContinueToUse() {
            return !helper.getNavigation().isDone();
        }

        @Override
        public void start() {
            helper.trips++;
            helper.getNavigation().moveTo(helper.getX() + 3, helper.getY(), helper.getZ(), 1.0);
        }
    }
}
