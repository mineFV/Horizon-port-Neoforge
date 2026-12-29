package net.minecraft.world.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

/** The stand-in for the game's AgeableMob: one that grows up, after Horizon's mobs/ai.rs (MIT; compared: probe/MindProbe). One of Horizon's own ages there: it is asked, and told. */
public abstract class AgeableMob extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> DATA_BABY_ID = SynchedEntityData.defineId(AgeableMob.class, EntityDataSerializers.BOOLEAN);
    public static final int BABY_START_AGE = -24000;
    protected int age;
    protected int forcedAge;
    protected int forcedAgeTimer;

    protected AgeableMob(EntityType<? extends AgeableMob> entityType, Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected AgeableMob(HorizonFacts facts) {
        super(facts);
    }

    /** One that comes with others may be young: not the first of them. */
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, SpawnGroupData spawnGroupData) {
        AgeableMobGroupData group = spawnGroupData == null ? new AgeableMobGroupData(true) : (AgeableMobGroupData) spawnGroupData;
        if (group.isShouldSpawnBaby() && group.getGroupSize() > 0 && level.getRandom().nextFloat() <= group.getBabySpawnChance()) setAge(BABY_START_AGE);
        group.increaseGroupSizeByOne();
        return super.finalizeSpawn(level, difficulty, spawnType, group);
    }

    public abstract AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent);

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_BABY_ID, false);
    }

    public boolean canBreed() {
        return false;
    }

    /** Its ticks: below zero until it is grown, above while it can't have young. A client knows only whether it is young. */
    public int getAge() {
        if (horizonTheirs()) return isBaby() ? -1 : 0;
        if (level().isClientSide) return entityData.get(DATA_BABY_ID) ? -1 : 1;
        return age;
    }

    public void ageUp(int amount, boolean forced) {
        int from = getAge(), to = Math.min(from + amount * 20, 0);
        setAge(to);
        if (forced) {
            forcedAge += to - from;
            if (forcedAgeTimer == 0) forcedAgeTimer = 40;
        }
        if (getAge() == 0) setAge(forcedAge);
    }

    public void ageUp(int amount) {
        ageUp(amount, false);
    }

    public void setAge(int age) {
        int before = getAge();
        this.age = age;
        if (before < 0 == age < 0) return;
        if (horizonTheirs()) {
            horizonWants("setbaby", Boolean.toString(age < 0));
            return;
        }
        entityData.set(DATA_BABY_ID, age < 0);
        ageBoundaryReached();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Age", getAge());
        compound.putInt("ForcedAge", forcedAge);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        setAge(compound.getInt("Age"));
        forcedAge = compound.getInt("ForcedAge");
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (DATA_BABY_ID.equals(key)) refreshDimensions();
        super.onSyncedDataUpdated(key);
    }

    /** It grows by a tick; what was fed shows it. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!horizonMoved()) return;
        if (level().isClientSide) {
            if (forcedAgeTimer <= 0) return;
            if (forcedAgeTimer % 4 == 0) level().addParticle(net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER, getRandomX(1.0), getRandomY() + 0.5, getRandomZ(1.0), 0.0, 0.0, 0.0);
            forcedAgeTimer--;
        } else if (isAlive()) {
            int now = getAge();
            if (now != 0) setAge(now < 0 ? now + 1 : now - 1);
        }
    }

    /** It is grown, or young again: one too large for the boat it is in leaves it. */
    protected void ageBoundaryReached() {
        if (!isBaby() && isPassenger() && getVehicle() instanceof net.minecraft.world.entity.vehicle.Boat && getBbWidth() >= getVehicle().getBbWidth()) stopRiding();
    }

    @Override
    public boolean isBaby() {
        return horizonTheirs() ? super.isBaby() : getAge() < 0;
    }

    @Override
    public void setBaby(boolean baby) {
        setAge(baby ? BABY_START_AGE : 0);
    }

    /** How many seconds a meal makes one grow that needs so many ticks: a tenth. */
    public static int getSpeedUpSecondsWhenFeeding(int ticksUntilAdult) {
        return (int) (ticksUntilAdult / 20 * 0.1F);
    }

    /** The stand-in for AgeableMob.AgeableMobGroupData: how many came together, and whether some are young. */
    public static class AgeableMobGroupData implements SpawnGroupData {
        private int groupSize;
        private final boolean shouldSpawnBaby;
        private final float babySpawnChance;

        private AgeableMobGroupData(boolean shouldSpawnBaby, float babySpawnChance) {
            this.shouldSpawnBaby = shouldSpawnBaby;
            this.babySpawnChance = babySpawnChance;
        }

        public AgeableMobGroupData(boolean shouldSpawnBaby) {
            this(shouldSpawnBaby, 0.05F);
        }

        public AgeableMobGroupData(float babySpawnChance) {
            this(true, babySpawnChance);
        }

        public int getGroupSize() {
            return groupSize;
        }

        public void increaseGroupSizeByOne() {
            groupSize++;
        }

        public boolean isShouldSpawnBaby() {
            return shouldSpawnBaby;
        }

        public float getBabySpawnChance() {
            return babySpawnChance;
        }
    }
}
