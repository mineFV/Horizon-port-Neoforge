package net.minecraft.world.entity;

/** The stand-in for the game's ExperienceOrb: one the mod makes, for Horizon's world to have (Entity.horizonSummon). */
public class ExperienceOrb extends Entity {
    public ExperienceOrb(net.minecraft.world.entity.EntityType<? extends ExperienceOrb> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public ExperienceOrb(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    /** As much in one, of itself thrown up a little (after Horizon's game/item_entities.rs, MIT). */
    public ExperienceOrb(net.minecraft.world.level.Level level, double x, double y, double z, int value) {
        this(EntityType.EXPERIENCE_ORB, level);
        setPos(x, y, z);
        setYRot((float) (random.nextDouble() * 360.0));
        setDeltaMovement((random.nextDouble() * 0.2F - 0.1F) * 2.0, random.nextDouble() * 0.2 * 2.0, (random.nextDouble() * 0.2F - 0.1F) * 2.0);
        this.value = value;
    }

    public int value;

    public int getValue() {
        return value;
    }

    private static final int[] SIZES = {3, 7, 17, 37, 73, 149, 307, 617, 1237, 2477};

    /** Observed (essais' explore Lights): the larger, the farther down its picture. */
    public int getIcon() {
        int at = 0;
        while (at < SIZES.length && value >= SIZES[at]) at++;
        return at;
    }

    /** The largest orb there is of no more than that. */
    public static int getExperienceValue(int expValue) {
        for (int i = SIZES.length - 1; i >= 0; i--) if (expValue >= SIZES[i]) return SIZES[i];
        return 1;
    }

    /** So much experience at a point, in orbs of the game's sizes: Horizon's own do it (LevelRef::award_experience). */
    public static void award(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 pos, int amount) {
        if (amount > 0) net.minecraft.world.level.HorizonWorld.ask(level, "award " + pos.x + " " + pos.y + " " + pos.z + " " + amount);
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return super.getSoundSource();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder a0) {
        super.defineSynchedData(a0);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
        a0.putShort("Value", (short) value);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
        value = a0.getShort("Value");
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.world.entity.Entity.MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.03;
    }

    @Override
    public void playerTouch(net.minecraft.world.entity.player.Player a0) {
        super.playerTouch(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public net.minecraft.core.BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return super.getBlockPosBelowThatAffectsMyMovement();
    }

    @Override
    protected void doWaterSplashEffect() {}
}
