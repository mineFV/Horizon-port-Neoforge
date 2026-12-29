package net.minecraft.world.entity.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HorizonEntities;
import net.minecraft.world.entity.HorizonFacts;
import net.minecraft.world.entity.HorizonStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.Level;

/**
 * The stand-in for the game's ItemEntity (observed in a server: essais' explore Entities): one the mod makes holds its stack and how
 * long before it may be taken until the level has it (Entity.horizonJoined); one of Horizon's world's stack is the mod's to
 * change in place until its turn ends.
 */
public class ItemEntity extends Entity implements net.minecraft.world.entity.TraceableEntity {
    public static final float EYE_HEIGHT = 0.2125F;
    private static final int DEFAULT_PICKUP_DELAY = 10;
    private static final int INFINITE_PICKUP_DELAY = 32767;

    private ItemStack item = ItemStack.EMPTY;
    /** The stack as Horizon has it, once it is in its world. */
    private HorizonStack there;
    private int pickupDelay;
    private int age;
    private int health = 5;
    private Entity thrower;
    private java.util.UUID target;
    public int lifespan = 6000;
    /** Where its bobbing starts, at random. */
    public final float bobOffs;

    public ItemEntity(EntityType<? extends ItemEntity> entityType, Level level) {
        super(entityType, level);
        this.bobOffs = random.nextFloat() * (float) Math.PI * 2.0F;
        this.setYRot(random.nextFloat() * 360.0F);
    }

    /** Observed: it springs up, 0.2 a tick, and up to 0.1 either way across. */
    public ItemEntity(Level level, double x, double y, double z, ItemStack stack) {
        this(level, x, y, z, stack, level.random.nextDouble() * 0.2 - 0.1, 0.2, level.random.nextDouble() * 0.2 - 0.1);
    }

    @SuppressWarnings("unchecked")
    public ItemEntity(Level level, double x, double y, double z, ItemStack stack, double deltaX, double deltaY, double deltaZ) {
        this((EntityType<? extends ItemEntity>) (EntityType<?>) EntityType.ITEM, level);
        setPos(x, y, z);
        setDeltaMovement(deltaX, deltaY, deltaZ);
        this.item = stack;
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    public ItemEntity(HorizonFacts facts) {
        super(facts);
        this.bobOffs = 0.0F;
    }

    /** Horizon's own of it: its pick-up delay and its age ("itementity"). */
    private int says(int which) {
        String answer = HorizonAsk.ask("itementity " + horizonKey());
        if (answer == null || answer.equals("-")) throw new IllegalStateException("Horizon's world no longer has the item " + getId());
        return Integer.parseInt(answer.split(" ")[which]);
    }

    /** The game's own object, the same each time, which the mod may change in place (HorizonStack). */
    public ItemStack getItem() {
        if (!horizonThere() || isRemoved()) return item;
        if (there == null) there = new HorizonStack("itemstack " + horizonKey(), "setitem " + horizonKey());
        item = there.get();
        return item;
    }

    public void setItem(ItemStack stack) {
        if (horizonThere() && !isRemoved()) {
            getItem();
            there.set(stack);
        }
        item = stack;
    }

    /** Not the game's: put in Horizon's world, as the level takes it: "true" when it did. */
    public boolean horizonAdd() {
        String saved = item.save(net.minecraft.core.HorizonAccess.INSTANCE).toString();
        net.minecraft.world.phys.Vec3 at = position(), motion = getDeltaMovement();
        String number = HorizonEntities.change(net.minecraft.world.level.HorizonWorld.in(level()) + "additem " + at.x + " " + at.y + " " + at.z + " " + motion.x + " " + motion.y + " " + motion.z + " " + pickupDelay + " "
                + (target == null ? "-" : target) + " " + saved);
        if (number == null) throw new IllegalStateException("no world answers for an item to spawn");
        if (number.equals("-")) return false;
        horizonJoins(Integer.parseInt(number));
        there = new HorizonStack("itemstack " + horizonKey(), "setitem " + horizonKey(), item);
        return true;
    }

    public boolean hasPickUpDelay() {
        return (horizonThere() ? says(0) : pickupDelay) > 0;
    }

    public void setPickUpDelay(int pickupDelay) {
        if (horizonThere()) HorizonEntities.did("pickup " + horizonKey() + " " + pickupDelay);
        else this.pickupDelay = pickupDelay;
    }

    public void setDefaultPickUpDelay() {
        setPickUpDelay(DEFAULT_PICKUP_DELAY);
    }

    public void setNoPickUpDelay() {
        setPickUpDelay(0);
    }

    public void setNeverPickUp() {
        setPickUpDelay(INFINITE_PICKUP_DELAY);
    }

    /** Observed: how far it has turned, in radians: a twentieth of its age. */
    public float getSpin(float partialTicks) {
        return (getAge() + partialTicks) / 20.0F + bobOffs;
    }

    public int getAge() {
        return horizonThere() ? says(1) : age;
    }

    public void setTarget(java.util.UUID target) {
        if (horizonThere()) HorizonEntities.did("target " + horizonKey() + " " + (target == null ? "-" : target));
        this.target = target;
    }

    public java.util.UUID getTarget() {
        if (horizonThere()) throw new UnsupportedOperationException("whom an item of the world is for isn't modelled (horizon-port-neoforge)");
        return target;
    }

    public void setThrower(Entity thrower) {
        if (horizonThere()) throw new UnsupportedOperationException("who threw an item of the world can't be changed (horizon-port-neoforge)");
        this.thrower = thrower;
    }

    @Override
    public Entity getOwner() {
        return horizonThere() ? horizonOwner() : thrower;
    }

    /** Observed: its stack's too. */
    @Override
    public boolean fireImmune() {
        return getItem().has(net.minecraft.core.component.DataComponents.FIRE_RESISTANT) || super.fireImmune();
    }

    /** Observed: an item that isn't in the world yet stands 5 of harm. */
    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (horizonThere()) return super.hurt(source, amount);
        if (isInvulnerableTo(source)) return false;
        health = (int) (health - amount);
        if (health <= 0) discard();
        return true;
    }

    /** Observed: its stack's, unless it was named. */
    @Override
    public Component getName() {
        Component named = getCustomName();
        return named != null ? named : Component.translatable(getItem().getItem().getDescriptionId(getItem()));
    }

    /** Observed: ambient. */
    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return net.minecraft.sounds.SoundSource.AMBIENT;
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    // ---- two stacks on the ground that become one (observed: probe/PlacingProbe)

    /** Whether they may: of the same kind, and one stack holds both. */
    public static boolean areMergable(ItemStack destinationStack, ItemStack originStack) {
        return originStack.getCount() + destinationStack.getCount() <= originStack.getMaxStackSize() && ItemStack.isSameItemSameComponents(destinationStack, originStack);
    }

    /** The first with as much of the second as it holds, `amount` in all at most, which the second then hasn't. */
    public static ItemStack merge(ItemStack destinationStack, ItemStack originStack, int amount) {
        int moved = Math.min(Math.min(destinationStack.getMaxStackSize(), amount) - destinationStack.getCount(), originStack.getCount());
        ItemStack merged = destinationStack.copyWithCount(destinationStack.getCount() + moved);
        originStack.shrink(moved);
        return merged;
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
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> a0) {
        super.onSyncedDataUpdated(a0);
    }

    @Override
    public net.minecraft.world.entity.Entity changeDimension(net.minecraft.world.level.portal.DimensionTransition transition) {
        return super.changeDimension(transition);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.world.entity.Entity.MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    @Override
    protected double getDefaultGravity() {
        return 0.04;
    }

    @Override
    public void playerTouch(net.minecraft.world.entity.player.Player a0) {
        super.playerTouch(a0);
    }

    @Override
    public net.minecraft.world.entity.SlotAccess getSlot(int a0) {
        return super.getSlot(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public net.minecraft.core.BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return super.getBlockPosBelowThatAffectsMyMovement();
    }

    /** As it turns on the ground. */
    @Override
    public float getVisualRotationYInDegrees() {
        return super.getVisualRotationYInDegrees();
    }
}
