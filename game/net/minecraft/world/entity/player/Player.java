package net.minecraft.world.entity.player;

import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Player: who they are, the menu they have open and what their game mode lets them do, as Horizon tells
 * it (HorizonPlayer; a client's own, LocalPlayer). What they hold, do and feel otherwise isn't modelled, and refuses.
 */
public abstract class Player extends net.minecraft.world.entity.LivingEntity implements net.neoforged.neoforge.common.extensions.IPlayerExtension {
    private final Inventory inventory = new Inventory(this);
    private final Abilities abilities = new Abilities();
    /** The menu they have open: the one of their inventory when it is no other. */
    public AbstractContainerMenu containerMenu;
    public final net.minecraft.world.inventory.InventoryMenu inventoryMenu;

    protected Player() {
        this.inventoryMenu = new net.minecraft.world.inventory.InventoryMenu(inventory, true, this);
        this.containerMenu = inventoryMenu;
    }

    @Override
    public net.minecraft.world.entity.EntityType<?> getType() {
        return net.minecraft.world.entity.EntityType.PLAYER;
    }

    /** Observed: their name. */
    @Override
    public String getScoreboardName() {
        return getGameProfile().getName();
    }

    private net.minecraft.world.food.FoodData foodData;
    private net.minecraft.world.item.ItemCooldowns cooldowns;

    /** How fed they are: Horizon's, for one of its players. */
    public net.minecraft.world.food.FoodData getFoodData() {
        if (foodData == null) foodData = horizonThere() ? new net.minecraft.world.food.FoodData(horizonKey()) : new net.minecraft.world.food.FoodData();
        return foodData;
    }

    public net.minecraft.world.item.ItemCooldowns getCooldowns() {
        if (cooldowns == null) cooldowns = horizonThere() ? new net.minecraft.world.item.ItemCooldowns(horizonKey()) : new net.minecraft.world.item.ItemCooldowns();
        return cooldowns;
    }

    /** Observed: when they are hungry, or needn't be, or nothing they use is used up. */
    public boolean canEat(boolean canAlwaysEat) {
        return getAbilities().invulnerable || canAlwaysEat || getFoodData().needsFood();
    }

    /** Observed: players', as the game's. */
    @Override
    public net.minecraft.sounds.SoundSource getSoundSource() {
        return net.minecraft.sounds.SoundSource.PLAYERS;
    }

    /** What they wear and hold is in their inventory. */
    private Iterable<ItemStack> theirs(int first, int count) {
        java.util.List<ItemStack> all = new java.util.ArrayList<>();
        for (int i = 0; i < count; i++) all.add(getInventory().getItem(first + i));
        return all;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return theirs(Inventory.INVENTORY_SIZE, 4);
    }

    /** Whether they may harm that one: Horizon's own answer (its rules, their teams). */
    public boolean canHarmPlayer(Player other) {
        return net.minecraft.world.entity.HorizonEntities.did("canharm " + horizonKey() + " " + other.horizonKey());
    }

    public boolean hasContainerOpen() {
        return containerMenu != inventoryMenu;
    }

    /** What their game mode gives them told to their client: Horizon's own does. */
    public void onUpdateAbilities() {}

    /** Not the game's: the menu they have open besides their inventory's; null for none. */
    public final AbstractContainerMenu horizonMenu() {
        return containerMenu == inventoryMenu ? null : containerMenu;
    }

    /** How far they reach a block: the attribute's value. */
    public double blockInteractionRange() {
        return getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE);
    }

    /** Who they are (HorizonPlayer's). */
    public com.mojang.authlib.GameProfile getGameProfile() {
        throw new UnsupportedOperationException("a player's profile isn't modelled (horizon-port-neoforge)");
    }

    /** Not modelled: a player's name (its profile's). */
    @Override
    public Component getName() {
        throw new UnsupportedOperationException("a player's name isn't modelled (horizon-port-neoforge)");
    }

    public boolean isLocalPlayer() {
        return false;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Abilities getAbilities() {
        return abilities;
    }

    public OptionalInt openMenu(MenuProvider menu) {
        return OptionalInt.empty();
    }

    public void closeContainer() {
        this.containerMenu = inventoryMenu;
    }

    public void displayClientMessage(Component chatComponent, boolean actionBar) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.displayClientMessage");
    }

    /** Where their inventory has what they wear or hold (observed: probe/InventoryProbe.java); -1: nowhere (a body's). */
    private int place(net.minecraft.world.entity.EquipmentSlot slot) {
        if (slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND) return getInventory().selected;
        if (slot == net.minecraft.world.entity.EquipmentSlot.OFFHAND) return Inventory.SLOT_OFFHAND;
        return slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.HUMANOID_ARMOR ? Inventory.INVENTORY_SIZE + slot.getIndex() : -1;
    }

    @Override
    public ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        int place = place(slot);
        return place < 0 ? ItemStack.EMPTY : getInventory().getItem(place);
    }

    @Override
    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, ItemStack stack) {
        int place = place(slot);
        if (place >= 0) getInventory().setItem(place, stack);
    }

    /** Their experience's levels, as last asked (horizonLevels). */
    public int experienceLevel;

    /** How many levels of experience they have: Horizon's ("levels"), for one of its players. Not the game's API: that has the field alone. */
    public int horizonLevels() {
        String said = horizonThere() ? net.minecraft.world.level.HorizonAsk.ask("levels " + horizonKey()) : null;
        if (said != null) experienceLevel = Integer.parseInt(said);
        return experienceLevel;
    }

    /** So many more, or fewer: none below 0 (observed: probe/StationProbe). */
    public void giveExperienceLevels(int levels) {
        if (horizonThere()) {
            if (!net.minecraft.world.entity.HorizonEntities.did("givelevels " + horizonKey() + " " + levels)) throw new UnsupportedOperationException("Horizon doesn't change the experience of " + getScoreboardName() + " (horizon-port-neoforge)");
            horizonLevels();
            return;
        }
        experienceLevel = Math.max(0, experienceLevel + levels);
    }

    /** Observed: whether a block is within their reach and that much more, from their eyes to the nearest of it. */
    public boolean canInteractWithBlock(net.minecraft.core.BlockPos pos, double distance) {
        double reach = blockInteractionRange() + distance;
        return new net.minecraft.world.phys.AABB(pos).distanceToSqr(getEyePosition()) < reach * reach;
    }

    public boolean addItem(ItemStack stack) {
        return getInventory().add(stack);
    }

    /** What their creative mode lets them do: nothing they use is used up. */
    @Override
    public boolean hasInfiniteMaterials() {
        return getAbilities().instabuild;
    }

    public boolean isSecondaryUseActive() {
        return isShiftKeyDown();
    }

    public net.minecraft.world.entity.item.ItemEntity drop(ItemStack droppedItem, boolean includeThrowerName) {
        return drop(droppedItem, false, includeThrowerName);
    }

    public net.minecraft.world.entity.item.ItemEntity drop(ItemStack droppedItem, boolean dropAround, boolean includeThrowerName) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.drop");
    }

    @Override
    public abstract boolean isSpectator();

    public abstract boolean isCreative();

    /** A statistic of theirs goes up, by one when no number is given (observed: essais' explore StatAwards); how is their own (HorizonPlayer). */
    public void awardStat(net.minecraft.resources.ResourceLocation stat) {
        awardStat(net.minecraft.stats.Stats.CUSTOM.get(stat));
    }

    public void awardStat(net.minecraft.resources.ResourceLocation stat, int increment) {
        awardStat(net.minecraft.stats.Stats.CUSTOM.get(stat), increment);
    }

    public void awardStat(net.minecraft.stats.Stat<?> stat) {
        awardStat(stat, 1);
    }

    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {}

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    /** A sound for this player alone, where they are. TODO: those near hear it too, Horizon playing none for one player. */
    public void playNotifySound(net.minecraft.sounds.SoundEvent sound, net.minecraft.sounds.SoundSource source, float volume, float pitch) {
        level().playSound(null, getX(), getY(), getZ(), sound, source, volume, pitch);
    }

    @Override
    public void playSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        super.playSound(sound, volume, pitch);
    }

    @Override
    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
        return super.isInvulnerableTo(source);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    @Override
    protected void hurtCurrentlyUsedShield(float damage) {
        super.hurtCurrentlyUsedShield(damage);
    }

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
    }

    @Override
    public Iterable<net.minecraft.world.item.ItemStack> getHandSlots() {
        return super.getHandSlots();
    }

    @Override
    public boolean isSwimming() {
        return super.isSwimming();
    }

    @Override
    public net.minecraft.network.chat.Component getDisplayName() {
        return super.getDisplayName();
    }

    @Override
    public float getAbsorptionAmount() {
        return super.getAbsorptionAmount();
    }

    @Override
    public void setRemainingFireTicks(int ticks) {
        super.setRemainingFireTicks(ticks);
    }

    // ---- where it wears things: observed on each of the game's kinds (essais' explore Bodies)
    @Override
    public boolean canTakeItem(ItemStack stack) {
        return super.canTakeItem(stack);
    }

    @Override
    public boolean canUseSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return super.canUseSlot(slot);
    }

    /** Whether they may change the world: an adventurer and one who only watches may not. */
    /** None: a player of the server's alone has a book of recipes (HorizonPlayer). */
    public int awardRecipes(java.util.Collection<net.minecraft.world.item.crafting.RecipeHolder<?>> recipes) {
        return 0;
    }

    public void triggerRecipeCrafted(net.minecraft.world.item.crafting.RecipeHolder<?> recipe, java.util.List<net.minecraft.world.item.ItemStack> items) {}

    /** Whether they may use that on the block it is against: one who may build does; what else a stack is let on isn't modelled. */
    public boolean mayUseItemAt(net.minecraft.core.BlockPos pos, net.minecraft.core.Direction facing, net.minecraft.world.item.ItemStack stack) {
        if (mayBuild()) return true;
        throw new UnsupportedOperationException("what one who may not build may use on a block isn't modelled (horizon-port-neoforge)");
    }

    @Override
    protected void playStepSound(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        super.playStepSound(pos, state);
    }

    public boolean mayBuild() {
        return getAbilities().mayBuild;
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
    protected void serverAiStep() {
        super.serverAiStep();
    }

    @Override
    public void aiStep() {
        super.aiStep();
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.readAdditionalSaveData(a0);
    }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag a0) {
        super.addAdditionalSaveData(a0);
    }

    @Override
    public boolean canBeHitByProjectile() {
        return super.canBeHitByProjectile();
    }

    /** The right one, for one of no one's (observed: VirtualsProbe); a player's own choice is asked (HorizonPlayer). */
    @Override
    public net.minecraft.world.entity.HumanoidArm getMainArm() {
        return net.minecraft.world.entity.HumanoidArm.RIGHT;
    }

    /** What of the fluids it is in stands the highest: none's, for one of no one's (observed); a player's is asked (HorizonPlayer). */
    public net.neoforged.neoforge.fluids.FluidType getMaxHeightFluidType() {
        return net.neoforged.neoforge.common.NeoForgeMod.EMPTY_TYPE.value();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public net.minecraft.world.item.ItemStack getWeaponItem() {
        return super.getWeaponItem();
    }

    @Override
    protected net.minecraft.world.phys.Vec3 maybeBackOffFromEdge(net.minecraft.world.phys.Vec3 a0, net.minecraft.world.entity.MoverType a1) {
        return super.maybeBackOffFromEdge(a0, a1);
    }

    @Override
    public boolean causeFallDamage(float a0, float a1, net.minecraft.world.damagesource.DamageSource a2) {
        return super.causeFallDamage(a0, a1, a2);
    }

    @Override
    protected net.minecraft.world.entity.Entity.MovementEmission getMovementEmission() {
        return super.getMovementEmission();
    }

    @Override
    public net.minecraft.world.entity.SlotAccess getSlot(int a0) {
        return super.getSlot(a0);
    }

    @Override
    protected float getBlockSpeedFactor() {
        return super.getBlockSpeedFactor();
    }

    /** What they shoot with it: in a hand, what it takes there; else the first they carry of what it takes; else, in creative mode, an arrow (Horizon's crossbow.rs, `projectile_slot`; compared: probe/UsedProbe). */
    @Override
    public ItemStack getProjectile(ItemStack shootable) {
        if (!(shootable.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem weapon)) return ItemStack.EMPTY;
        ItemStack held = net.minecraft.world.item.ProjectileWeaponItem.getHeldProjectile(this, weapon.getSupportedHeldProjectiles(shootable));
        if (!held.isEmpty()) return net.neoforged.neoforge.common.CommonHooks.getProjectile(this, shootable, held);
        java.util.function.Predicate<ItemStack> takes = weapon.getAllSupportedProjectiles(shootable);
        for (int i = 0; i < getInventory().getContainerSize(); i++) {
            ItemStack one = getInventory().getItem(i);
            if (takes.test(one)) return net.neoforged.neoforge.common.CommonHooks.getProjectile(this, shootable, one);
        }
        return net.neoforged.neoforge.common.CommonHooks.getProjectile(this, shootable, hasInfiniteMaterials() ? weapon.getDefaultCreativeAmmo(this, shootable) : ItemStack.EMPTY);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void handleEntityEvent(byte a0) {
        super.handleEntityEvent(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected float getMaxHeadRotationRelativeToBody() {
        return super.getMaxHeadRotationRelativeToBody();
    }

    @Override
    public void die(net.minecraft.world.damagesource.DamageSource a0) {
        throw net.minecraft.HorizonRefused.of("a player's death by the mod's own code");
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getHurtSound(net.minecraft.world.damagesource.DamageSource a0) {
        return a0.type().effects().sound();
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getDeathSound() {
        return net.minecraft.sounds.SoundEvents.PLAYER_DEATH;
    }

    @Override
    public boolean canBeSeenAsEnemy() {
        return super.canBeSeenAsEnemy();
    }

    @Override
    protected void actuallyHurt(net.minecraft.world.damagesource.DamageSource a0, float a1) {
        super.actuallyHurt(a0, a1);
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile();
    }

    @Override
    protected boolean isAffectedByFluids() {
        return super.isAffectedByFluids();
    }

    @Override
    public void jumpFromGround() {
        super.jumpFromGround();
    }

    @Override
    public void travel(net.minecraft.world.phys.Vec3 a0) {
        super.travel(a0);
    }

    @Override
    public float getSpeed() {
        return super.getSpeed();
    }

    @Override
    protected int getBaseExperienceReward() {
        return super.getBaseExperienceReward();
    }

    @Override
    protected boolean isAlwaysExperienceDropper() {
        return true;
    }

    @Override
    protected float getFlyingSpeed() {
        return super.getFlyingSpeed();
    }

    // ---- observed (essais' explore Says)

    @Override
    protected net.minecraft.sounds.SoundEvent getSwimSound() {
        return net.minecraft.sounds.SoundEvents.PLAYER_SWIM;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getSwimSplashSound() {
        return net.minecraft.sounds.SoundEvents.PLAYER_SPLASH;
    }

    @Override
    protected net.minecraft.sounds.SoundEvent getSwimHighSpeedSplashSound() {
        return net.minecraft.sounds.SoundEvents.PLAYER_SPLASH_HIGH_SPEED;
    }

    @Override
    public net.minecraft.world.entity.LivingEntity.Fallsounds getFallSounds() {
        return new net.minecraft.world.entity.LivingEntity.Fallsounds(net.minecraft.sounds.SoundEvents.PLAYER_SMALL_FALL, net.minecraft.sounds.SoundEvents.PLAYER_BIG_FALL);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected void doWaterSplashEffect() {
        super.doWaterSplashEffect();
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    protected net.minecraft.world.entity.EntityDimensions getDefaultDimensions(net.minecraft.world.entity.Pose a0) {
        return super.getDefaultDimensions(a0);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void makeStuckInBlock(net.minecraft.world.level.block.state.BlockState a0, net.minecraft.world.phys.Vec3 a1) {
        super.makeStuckInBlock(a0, a1);
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public boolean shouldShowName() {
        return super.shouldShowName();
    }
}
