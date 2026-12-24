package net.minecraft.world.entity;

/** The stand-in for the game's Mob: one that thinks for itself, which is Horizon's. */
public abstract class Mob extends LivingEntity implements EquipmentUser, Leashable, Targeting {
    protected Mob(net.minecraft.world.entity.EntityType<? extends Mob> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
        goalSelector = new net.minecraft.world.entity.ai.goal.GoalSelector(null);
        targetSelector = new net.minecraft.world.entity.ai.goal.GoalSelector(null);
        lookControl = new net.minecraft.world.entity.ai.control.LookControl(this);
        jumpControl = new net.minecraft.world.entity.ai.control.JumpControl(this);
        navigation = createNavigation(level);
        if (level != null && !level.isClientSide) registerGoals();
    }

    /** What it sets itself to do; null for one of Horizon's world's, whose goals are Horizon's. */
    public final net.minecraft.world.entity.ai.goal.GoalSelector goalSelector;
    public final net.minecraft.world.entity.ai.goal.GoalSelector targetSelector;

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Mob(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
        goalSelector = null;
        targetSelector = null;
    }

    /** Whom it is after: Horizon's own answer; null for no one, and for one that isn't in the world. */
    @Override
    public LivingEntity getTarget() {
        if (!horizonThere()) return null;
        HorizonFacts after = HorizonFacts.of(net.minecraft.world.level.HorizonAsk.ask("target " + horizonKey()));
        return after != null && HorizonEntities.of(after) instanceof LivingEntity living ? living : null;
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public net.minecraft.world.entity.LivingEntity getControllingPassenger() {
        return super.getControllingPassenger();
    }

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

    /** Whether it picks up what it finds (Horizon's own flag of it). */
    public boolean canPickUpLoot() {
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("loots " + horizonKey()));
    }

    @Override
    public boolean canTakeItem(net.minecraft.world.item.ItemStack stack) {
        return canPickUpLoot() && super.canTakeItem(stack);
    }

    /** It stays in the world, however far players are. */
    public void setPersistenceRequired() {
        HorizonEntities.did("persists " + horizonKey());
    }

    // ---- where it wears things: observed on each of the game's kinds (essais' explore Bodies)
    @Override
    public boolean canUseSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.canUseSlot(slot);
    }

    // ---- one of the mod's: what it means to do is its Java's, its body Horizon's (observed: probe/OwnMobProbe, essais' explore Goals)

    protected net.minecraft.world.entity.ai.control.LookControl lookControl;
    protected net.minecraft.world.entity.ai.control.JumpControl jumpControl;
    protected net.minecraft.world.entity.ai.navigation.PathNavigation navigation;
    private final java.util.Map<net.minecraft.world.level.pathfinder.PathType, Float> pathfindingMalus = new java.util.EnumMap<>(net.minecraft.world.level.pathfinder.PathType.class);

    /** What it sets itself to do: called as it is made, before its class's own fields are. */
    protected void registerGoals() {}

    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createMobAttributes() {
        return LivingEntity.createLivingAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 16.0);
    }

    protected net.minecraft.world.entity.ai.navigation.PathNavigation createNavigation(net.minecraft.world.level.Level level) {
        return new net.minecraft.world.entity.ai.navigation.GroundPathNavigation(this, level);
    }

    public net.minecraft.world.entity.ai.navigation.PathNavigation getNavigation() {
        return navigation;
    }

    public net.minecraft.world.entity.ai.control.LookControl getLookControl() {
        return lookControl;
    }

    public net.minecraft.world.entity.ai.control.JumpControl getJumpControl() {
        return jumpControl;
    }

    public float getPathfindingMalus(net.minecraft.world.level.pathfinder.PathType pathType) {
        Float own = pathfindingMalus.get(pathType);
        return own == null ? pathType.getMalus() : own;
    }

    public void setPathfindingMalus(net.minecraft.world.level.pathfinder.PathType pathType, float malus) {
        pathfindingMalus.put(pathType, malus);
        horizonWants("navmalus", pathType + " " + malus);
    }

    /** Not the game's: its body in Horizon's world is told; nothing before it has one: horizonBorn says again what lasts. */
    public void horizonWants(String what, String words) {
        horizonAsked(what, words);
    }

    /** Not the game's: Horizon's answer about its body ("" before it has one). */
    public String horizonAsked(String what, String words) {
        if (!horizonThere()) return "";
        String answer = net.minecraft.world.level.HorizonAsk.ask(what + " " + horizonKey() + (words.isEmpty() ? "" : " " + words));
        if (answer == null) throw new IllegalStateException("no world answers: " + what);
        return answer;
    }

    /** Not the game's: whether it swims up: in lava, or in water deeper than it jumps from. */
    public boolean horizonFloats() {
        return horizonAsked("floats", "").equals("true");
    }

    @Override
    void horizonComes(int number) {
        super.horizonComes(number);
        horizonWants("nogoals", "");
        for (java.util.Map.Entry<net.minecraft.world.level.pathfinder.PathType, Float> e : pathfindingMalus.entrySet()) horizonWants("navmalus", e.getKey() + " " + e.getValue());
        horizonWants("navfloat", Boolean.toString(navigation.canFloat()));
    }

    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.addAdditionalSaveData(compound);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        super.readAdditionalSaveData(compound);
    }

    @Override
    public void tick() {
        super.tick();
    }

    @Override
    public void baseTick() {
        super.baseTick();
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    /** Observed: its goals think anew every second tick, by its number; those that ask for it are ticked between. */
    @Override
    protected final void serverAiStep() {
        super.serverAiStep();
        if (goalSelector == null) return;
        if ((tickCount + getId()) % 2 != 0 && tickCount > 1) {
            targetSelector.tickRunningGoals(false);
            goalSelector.tickRunningGoals(false);
        } else {
            targetSelector.tick();
            goalSelector.tick();
        }
        customServerAiStep();
    }

    protected void customServerAiStep() {}

    public int getMaxHeadXRot() {
        return 40;
    }

    public int getMaxHeadYRot() {
        return 75;
    }

    public int getHeadRotSpeed() {
        return 10;
    }

    /** Whether it goes when no one is near: Horizon's own do as their kind does; one of the mod's as its class says. */
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return true;
    }

    /** Whether it holds things in its left hand: Horizon's own say (its MobRef::left_handed). */
    public boolean isLeftHanded() {
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("lefthanded " + horizonKey()));
    }

    @Override
    public HumanoidArm getMainArm() {
        return isLeftHanded() ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    /** What its kind does of it (mobInteract); a lead, a name tag and a spawn egg used on it are Horizon's. */
    @Override
    public final net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        return isAlive() ? mobInteract(player, hand) : net.minecraft.world.InteractionResult.PASS;
    }

    protected net.minecraft.world.InteractionResult mobInteract(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /** The egg that makes one like it, in the game. */
    @Override
    public net.minecraft.world.item.ItemStack getPickResult() {
        throw new UnsupportedOperationException("the egg one picks of a mob isn't modelled (horizon-port-neoforge)");
    }
}
