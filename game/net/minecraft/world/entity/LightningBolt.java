package net.minecraft.world.entity;

/** The stand-in for the game's LightningBolt: one the mod makes strikes as the level takes it (HorizonWorld.strike), Horizon's own; how hard isn't told. */
public class LightningBolt extends Entity {
    private boolean visualOnly;
    private float damage = 5.0F;

    public LightningBolt(EntityType<? extends LightningBolt> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    LightningBolt(HorizonFacts facts) {
        super(facts);
    }

    /** It only flashes and sounds. */
    public void setVisualOnly(boolean visualOnly) {
        this.visualOnly = visualOnly;
    }

    public float getDamage() {
        return damage;
    }

    public void setDamage(float damage) {
        this.damage = damage;
    }

    /** Not the game's: put in Horizon's world. */
    public boolean horizonAdd() {
        net.minecraft.world.phys.Vec3 at = position();
        return HorizonEntities.did(net.minecraft.world.level.HorizonWorld.in(level()) + "lightning " + at.x + " " + at.y + " " + at.z + " " + visualOnly);
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return horizonThere() ? super.getSoundSource() : net.minecraft.sounds.SoundSource.WEATHER;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder a0) {
        super.defineSynchedData(a0);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public boolean shouldRenderAtSqrDistance(double a0) {
        return super.shouldRenderAtSqrDistance(a0);
    }
}
