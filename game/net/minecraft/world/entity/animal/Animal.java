package net.minecraft.world.entity.animal;

import java.util.UUID;
import net.minecraft.HorizonRefused;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.HorizonFacts;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent;

/** The stand-in for the game's Animal: one that is fed, loves and has young, after Horizon's mobs/ai.rs, goals.rs and game/creatures.rs (MIT; compared: probe/MindProbe). What one of Horizon's own does is its game's. */
public abstract class Animal extends AgeableMob {
    protected static final int PARENT_AGE_AFTER_BREEDING = 6000;
    private int inLove;
    private UUID loveCause;

    protected Animal(EntityType<? extends Animal> entityType, Level level) {
        super(entityType, level);
        setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DANGER_FIRE, 16.0F);
        setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType.DAMAGE_FIRE, -1.0F);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Animal(HorizonFacts facts) {
        super(facts);
    }

    @Override
    protected void customServerAiStep() {
        if (getAge() != 0) inLove = 0;
        super.customServerAiStep();
    }

    /** Its love goes, a tick at a time, with a heart now and then. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (!horizonMoved()) return;
        if (getAge() != 0) inLove = 0;
        if (inLove <= 0) return;
        inLove--;
        if (inLove % 10 == 0) hearts(1);
    }

    private void hearts(int count) {
        for (int i = 0; i < count; i++) {
            double x = random.nextGaussian() * 0.02, y = random.nextGaussian() * 0.02, z = random.nextGaussian() * 0.02;
            level().addParticle(ParticleTypes.HEART, getRandomX(1.0), getRandomY() + 0.5, getRandomZ(1.0), x, y, z);
        }
    }

    @Override
    protected void actuallyHurt(DamageSource damageSource, float damageAmount) {
        resetLove();
        super.actuallyHurt(damageSource, damageAmount);
    }

    /** Grass best, else the light. */
    @Override
    public float getWalkTargetValue(BlockPos pos, LevelReader level) {
        return level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK) ? 10.0F : level.getPathfindingCostFromLightLevels(pos);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("InLove", inLove);
        if (loveCause != null) compound.putUUID("LoveCause", loveCause);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        inLove = compound.getInt("InLove");
        loveCause = compound.hasUUID("LoveCause") ? compound.getUUID("LoveCause") : null;
    }

    public static boolean checkAnimalSpawnRules(EntityType<? extends Animal> animal, LevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random) {
        return level.getBlockState(pos.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON) && (MobSpawnType.ignoresLightRequirements(spawnType) || isBrightEnoughToSpawn(level, pos));
    }

    protected static boolean isBrightEnoughToSpawn(BlockAndTintGetter level, BlockPos pos) {
        return level.getRawBrightness(pos, 0) > 8;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected int getBaseExperienceReward() {
        return 1 + level().random.nextInt(3);
    }

    public abstract boolean isFood(ItemStack stack);

    /** Not the game's: whether one of its own kinds eats that: what its tag of foods has (observed: essais' explore Foods). */
    protected final boolean horizonEats(ItemStack stack) {
        String kind = EntityType.getKey(getType()).getPath(), of = switch (kind) {
            case "donkey", "mule", "skeleton_horse", "zombie_horse" -> "horse";
            case "trader_llama" -> "llama";
            case "mooshroom" -> "cow";
            default -> kind;
        };
        return !kind.equals("parrot") && !kind.equals("polar_bear") && stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, net.minecraft.resources.ResourceLocation.withDefaultNamespace(of + "_food")));
    }

    /** A grown one that is given what it eats falls in love, a young one grows by a tenth of what it lacks. What one of Horizon's own does as it is clicked is its game's. */
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (horizonTheirs()) throw HorizonRefused.of("net.minecraft.world.entity.animal.Animal.mobInteract");
        ItemStack held = player.getItemInHand(hand);
        if (isFood(held)) {
            int age = getAge();
            if (!level().isClientSide && age == 0 && canFallInLove()) {
                usePlayerItem(player, hand, held);
                setInLove(player);
                return InteractionResult.SUCCESS;
            }
            if (isBaby()) {
                usePlayerItem(player, hand, held);
                ageUp(getSpeedUpSecondsWhenFeeding(-age), true);
                return InteractionResult.sidedSuccess(level().isClientSide);
            }
            if (level().isClientSide) return InteractionResult.CONSUME;
        }
        return super.mobInteract(player, hand);
    }

    protected void usePlayerItem(Player player, InteractionHand hand, ItemStack stack) {
        stack.consume(1, player);
    }

    public boolean canFallInLove() {
        return inLove <= 0;
    }

    public void setInLove(Player player) {
        inLove = 600;
        if (player != null) loveCause = player.getUUID();
        level().broadcastEntityEvent(this, (byte) 18);
    }

    public void setInLoveTime(int inLove) {
        this.inLove = inLove;
    }

    public int getInLoveTime() {
        return inLove;
    }

    public ServerPlayer getLoveCause() {
        return loveCause != null && level().getPlayerByUUID(loveCause) instanceof ServerPlayer player ? player : null;
    }

    public boolean isInLove() {
        return inLove > 0;
    }

    public void resetLove() {
        inLove = 0;
    }

    public boolean canMate(Animal otherAnimal) {
        return otherAnimal != this && otherAnimal.getClass() == getClass() && isInLove() && otherAnimal.isInLove();
    }

    /** Their young one comes where this one stands, unless a mod's listener keeps it; both rest. */
    public void spawnChildFromBreeding(ServerLevel level, Animal mate) {
        AgeableMob child = getBreedOffspring(level, mate);
        BabyEntitySpawnEvent event = new BabyEntitySpawnEvent(this, mate, child);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            rest(mate);
            return;
        }
        child = event.getChild();
        if (child == null) return;
        child.setBaby(true);
        child.moveTo(getX(), getY(), getZ(), 0.0F, 0.0F);
        finalizeSpawnChildFromBreeding(level, mate, child);
        level.addFreshEntityWithPassengers(child);
    }

    private void rest(Animal mate) {
        setAge(PARENT_AGE_AFTER_BREEDING);
        mate.setAge(PARENT_AGE_AFTER_BREEDING);
        resetLove();
        mate.resetLove();
    }

    /** What comes with it: who fed them is told, hearts, experience. */
    public void finalizeSpawnChildFromBreeding(ServerLevel level, Animal animal, AgeableMob baby) {
        ServerPlayer cause = getLoveCause() != null ? getLoveCause() : animal.getLoveCause();
        if (cause != null) {
            cause.awardStat(Stats.ANIMALS_BRED);
            CriteriaTriggers.BRED_ANIMALS.trigger(cause, this, animal, baby);
        }
        rest(animal);
        level.broadcastEntityEvent(this, (byte) 18);
        if (level.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) level.addFreshEntity(new ExperienceOrb(level, getX(), getY(), getZ(), random.nextInt(7) + 1));
    }

    @Override
    public void handleEntityEvent(byte id) {
        if (id == 18) hearts(7);
        else super.handleEntityEvent(id);
    }
}
