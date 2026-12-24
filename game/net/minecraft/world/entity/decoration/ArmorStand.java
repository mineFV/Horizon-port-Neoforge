package net.minecraft.world.entity.decoration;

/** The stand-in for the game's ArmorStand: the type alone, and what one made by the mod wears. */
public class ArmorStand extends net.minecraft.world.entity.LivingEntity {
    public ArmorStand(net.minecraft.world.entity.EntityType<? extends ArmorStand> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public ArmorStand(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    public ArmorStand(net.minecraft.world.level.Level level, double x, double y, double z) {
        this(net.minecraft.world.entity.EntityType.ARMOR_STAND, level);
        setPos(x, y, z);
    }

    private boolean noBasePlate;

    public void setNoBasePlate(boolean noBasePlate) {
        if (horizonThere()) throw new UnsupportedOperationException("an armor stand of the world's plate isn't modelled (horizon-port-neoforge)");
        this.noBasePlate = noBasePlate;
    }

    public boolean isNoBasePlate() {
        if (horizonThere()) throw new UnsupportedOperationException("an armor stand of the world's plate isn't modelled (horizon-port-neoforge)");
        return noBasePlate;
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public Iterable<net.minecraft.world.item.ItemStack> getHandSlots() {
        return super.getHandSlots();
    }

    @Override
    public Iterable<net.minecraft.world.item.ItemStack> getArmorSlots() {
        return super.getArmorSlots();
    }

    @Override
    public net.minecraft.world.item.ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.getItemBySlot(slot);
    }

    @Override
    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.item.ItemStack stack) {
        super.setItemSlot(slot, stack);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    public boolean isBaby() {
        return super.isBaby();
    }

    // ---- where it wears things: observed on each of the game's kinds (essais' explore Bodies)
    @Override
    public boolean canTakeItem(net.minecraft.world.item.ItemStack stack) {
        return super.canTakeItem(stack);
    }

    @Override
    public boolean canUseSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.canUseSlot(slot);
    }

    @Override
    public void setYHeadRot(float yHeadRot) {
        super.setYHeadRot(yHeadRot);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder a0) {
        super.defineSynchedData(a0);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
        super.pushEntities();
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public boolean isPickable() {
        return super.isPickable();
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> a0) {
        super.onSyncedDataUpdated(a0);
    }

    /** Lightning does nothing to one (observed: VirtualsProbe). */
    @Override
    public void thunderHit(net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.LightningBolt lightning) {}

    /** Its right one, as it is made (observed). */
    @Override
    public net.minecraft.world.entity.HumanoidArm getMainArm() {
        return net.minecraft.world.entity.HumanoidArm.RIGHT;
    }

    /** What Horizon's own does as it is clicked is its game's. */
    @Override
    public net.minecraft.world.InteractionResult interactAt(net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.Vec3 vec, net.minecraft.world.InteractionHand hand) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.decoration.ArmorStand.interactAt");
    }

    /** Its item, in the game. */
    @Override
    public net.minecraft.world.item.ItemStack getPickResult() {
        throw new UnsupportedOperationException("what one picks of an armour stand isn't modelled (horizon-port-neoforge)");
    }
}
