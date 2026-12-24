package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The stand-in for the game's LivingEntity (observed in a server: essais' explore Entities, Players, Shields). What one of
 * Horizon's world's wears, holds, feels and suffers is asked of it; the stacks it was asked for are the mod's to change in place
 * until its turn ends, and go back then.
 */
public abstract class LivingEntity extends Entity implements Attackable, net.neoforged.neoforge.common.extensions.ILivingEntityExtension {
    /** What it wears and holds, Horizon's, each once it was asked for. */
    private final Map<EquipmentSlot, HorizonStack> worn = new EnumMap<>(EquipmentSlot.class);
    /** What one that isn't in the world wears and holds. */
    private final Map<EquipmentSlot, ItemStack> own = new EnumMap<>(EquipmentSlot.class);

    protected LivingEntity(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    protected LivingEntity(HorizonFacts facts) {
        super(facts);
    }

    /** A player's (Entity). */
    protected LivingEntity() {}

    // ---- what one of the mod's does each tick, around what Horizon does of its body (observed, in this order: essais' explore Goals)

    /** The game's own data of what lives are Horizon's. */
    @Override
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
    }

    /** Its health, effects, attributes and what it wears are saved by Horizon. */
    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {}

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {}

    @Override
    public void tick() {
        super.tick();
        aiStep();
    }

    @Override
    public void baseTick() {
        super.baseTick();
    }

    /** How it walks, falls and is pushed is Horizon's. */
    public void aiStep() {
        serverAiStep();
        pushEntities();
    }

    protected void serverAiStep() {}

    protected void pushEntities() {}

    @Override
    protected void onBelowWorld() {
        super.onBelowWorld();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    /** Observed, once it is in the world: alive, no spectator. One on a ladder isn't: Horizon's own answer. */
    public boolean isPushable() {
        return isAlive() && !isSpectator() && !(horizonThere() && "true".equals(HorizonAsk.ask("climbing " + horizonKey())));
    }

    /** Whether nothing solid is between its eyes and that one's: Horizon's own answer. */
    public boolean hasLineOfSight(Entity entity) {
        String sees = HorizonAsk.ask("sees " + horizonKey() + " " + entity.horizonKey());
        if (sees == null) throw unknown("what an entity sees");
        return sees.equals("true");
    }

    /** What each living thing is made with (observed). */
    public static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder createLivingAttributes() {
        return net.minecraft.world.entity.ai.attributes.AttributeSupplier.builder()
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_ABSORPTION)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.SCALE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.GRAVITY)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.SAFE_FALL_DISTANCE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.FALL_DAMAGE_MULTIPLIER)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.OXYGEN_BONUS)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.BURNING_TIME)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.EXPLOSION_KNOCKBACK_RESISTANCE)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.WATER_MOVEMENT_EFFICIENCY)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_EFFICIENCY)
                .add(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_KNOCKBACK)
                .add(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED)
                .add(net.neoforged.neoforge.common.NeoForgeMod.NAMETAG_DISTANCE);
    }

    /** Not the game's: a new one of the mod's in Horizon's world has the attributes its type was given, and its health whole. */
    @SuppressWarnings("unchecked")
    void horizonBorn() {
        net.minecraft.world.entity.ai.attributes.AttributeSupplier with = net.minecraft.world.entity.ai.attributes.DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) getType());
        if (with == null) return;
        for (Map.Entry<Holder<Attribute>, Double> e : with.horizonBases().entrySet()) {
            net.minecraft.world.entity.ai.attributes.AttributeInstance there = getAttribute(e.getKey());
            if (there != null && there.getBaseValue() != e.getValue()) there.setBaseValue(e.getValue());
        }
        setHealth(getMaxHealth());
    }

    private static UnsupportedOperationException unknown(String what) {
        return new UnsupportedOperationException(what + " isn't modelled (horizon-port-neoforge)");
    }

    // ---- what it wears and holds

    /** One of Horizon's, by the slot's name (Minecraft 26.3's are the same words). */
    private HorizonStack worn(EquipmentSlot slot) {
        HorizonStack there = worn.get(slot);
        if (there == null) {
            String where = horizonKey() + " " + slot.getName();
            there = new HorizonStack("equipment " + where, "equip " + where);
            worn.put(slot, there);
        }
        return there;
    }

    /** What it has there, the game's own object, which the mod may change in place (HorizonStack). */
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return horizonThere() ? worn(slot).get() : own.getOrDefault(slot, ItemStack.EMPTY);
    }

    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        if (horizonThere()) worn(slot).set(stack);
        else own.put(slot, stack);
    }

    public ItemStack getMainHandItem() {
        return getItemBySlot(EquipmentSlot.MAINHAND);
    }

    public ItemStack getOffhandItem() {
        return getItemBySlot(EquipmentSlot.OFFHAND);
    }

    public ItemStack getItemInHand(InteractionHand hand) {
        return getItemBySlot(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
    }

    public void setItemInHand(InteractionHand hand, ItemStack stack) {
        setItemSlot(hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, stack);
    }

    public boolean hasItemInSlot(EquipmentSlot slot) {
        return !getItemBySlot(slot).isEmpty();
    }

    public boolean isHolding(net.minecraft.world.item.Item item) {
        return isHolding(stack -> stack.is(item));
    }

    public boolean isHolding(java.util.function.Predicate<ItemStack> predicate) {
        return predicate.test(getMainHandItem()) || predicate.test(getOffhandItem());
    }

    private List<ItemStack> slots(EquipmentSlot... slots) {
        List<ItemStack> all = new ArrayList<>();
        for (EquipmentSlot slot : slots) all.add(getItemBySlot(slot));
        return all;
    }

    /** Observed: its feet's first, its head's last. */
    public Iterable<ItemStack> getArmorSlots() {
        return slots(EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    }

    public Iterable<ItemStack> getHandSlots() {
        return slots(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND);
    }

    public Iterable<ItemStack> getAllSlots() {
        return slots(EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD);
    }

    public static EquipmentSlot getSlotForHand(InteractionHand hand) {
        return hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
    }

    /**
     * Where a stack is worn or held (observed: a helmet's its head, a shield's its other hand, any other's its main one): what a mod's
     * item says of itself, else its armour's place; one of the game's, by what Horizon says of it (HorizonWorld.worn).
     */
    /** Observed: whether its place for that is empty, for those that wear things (a player, an armour stand, a mob that picks things up); not what isn't alive. */
    public boolean canTakeItem(ItemStack stack) {
        return isAlive() && getItemBySlot(getEquipmentSlotForItem(stack)).isEmpty();
    }

    public EquipmentSlot getEquipmentSlotForItem(ItemStack stack) {
        EquipmentSlot said = stack.getItem().getEquipmentSlot(stack);
        if (said != null) return said;
        EquipmentSlot slot = stack.getItem() instanceof net.minecraft.world.item.Equipable equipable ? equipable.getEquipmentSlot() : null;
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (slot == null && id.getNamespace().equals("minecraft") && !stack.isEmpty()) slot = net.minecraft.world.level.HorizonWorld.worn(id.toString());
        return slot != null && canUseSlot(slot) ? slot : EquipmentSlot.MAINHAND;
    }

    /** Observed: any but an animal's armour; a horse's or a wolf's own isn't modelled. */
    public boolean canUseSlot(EquipmentSlot slot) {
        return slot != EquipmentSlot.BODY;
    }

    public boolean hasInfiniteMaterials() {
        return false;
    }

    // ---- what it uses

    /** What Horizon says it uses ("using"): the hand (main_hand, off_hand; "-" for none) and the ticks left. */
    private String[] using() {
        if (!horizonThere()) return ownUse;
        String answer = HorizonAsk.ask("using " + horizonKey());
        return answer == null || answer.equals("-") ? null : answer.split(" ");
    }

    /** What one that isn't in the world uses: which hand, and for how many ticks more; no tick passes for it. */
    private String[] ownUse;

    public boolean isUsingItem() {
        return using() != null;
    }

    public InteractionHand getUsedItemHand() {
        String[] now = using();
        return now != null && now[0].equals("off_hand") ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    }

    public ItemStack getUseItem() {
        String[] now = using();
        return now == null ? ItemStack.EMPTY : getItemBySlot(now[0].equals("off_hand") ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
    }

    public int getUseItemRemainingTicks() {
        String[] now = using();
        return now == null ? 0 : Integer.parseInt(now[1]);
    }

    public void startUsingItem(InteractionHand hand) {
        String which = hand == InteractionHand.OFF_HAND ? "off_hand" : "main_hand";
        if (horizonThere()) HorizonEntities.did("use " + horizonKey() + " " + which);
        else if (!getItemInHand(hand).isEmpty()) ownUse = new String[] {which, "0"};
    }

    public void releaseUsingItem() {
        if (horizonThere()) HorizonEntities.did("release " + horizonKey());
        else ownUse = null;
    }

    public void swing(InteractionHand hand) {
        swing(hand, false);
    }

    public void swing(InteractionHand hand, boolean updateSelf) {
        HorizonEntities.did("swing " + horizonKey() + " " + (hand == InteractionHand.OFF_HAND ? "off_hand" : "main_hand") + " " + updateSelf);
    }

    // ---- how it fares

    private HorizonFacts there(String what) {
        HorizonFacts now = horizonFacts();
        if (now == null) throw unknown(what + " of a living entity that isn't in the world");
        return now;
    }

    public float getHealth() {
        return there("the health").health();
    }

    public void setHealth(float health) {
        HorizonEntities.did("health " + horizonKey() + " " + Float.floatToRawIntBits(health));
    }

    public void heal(float healAmount) {
        HorizonEntities.did("heal " + horizonKey() + " " + Float.floatToRawIntBits(healAmount));
    }

    public final float getMaxHealth() {
        return there("the most health").mostHealth();
    }

    public float getAbsorptionAmount() {
        return there("the absorption").absorption();
    }

    public boolean isDeadOrDying() {
        return getHealth() <= 0.0F;
    }

    @Override
    public boolean isAlive() {
        return !isRemoved() && (!horizonThere() || horizonFacts().is('A'));
    }

    public boolean isBaby() {
        return horizonThere() && horizonFacts().is('B');
    }

    public boolean isSleeping() {
        return horizonThere() && horizonFacts().is('Z');
    }

    public boolean isFallFlying() {
        return horizonThere() && horizonFacts().is('H');
    }

    /** Holding up a shield, for long enough: Horizon's own answer. */
    public boolean isBlocking() {
        return horizonThere() && horizonFacts().is('E');
    }

    /** Observed: asleep, it can't. */
    @Override
    public boolean canUsePortal(boolean allowPassengers) {
        return super.canUsePortal(allowPassengers) && !isSleeping();
    }

    /** Observed: what it burns for, by its attribute, rounded up. */
    @Override
    public void igniteForTicks(int ticks) {
        super.igniteForTicks(net.minecraft.util.Mth.ceil(ticks * getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.BURNING_TIME)));
    }

    /**
     * Whether the shield it holds up stops that (observed): from somewhere, not what goes through shields, and from before it: less
     * than a quarter turn from where its head faces, seen from above. An arrow that pierces isn't modelled.
     */
    public boolean isDamageSourceBlocked(DamageSource source) {
        if (source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.Projectile) throw unknown("whether a shield stops a projectile");
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD) || !isBlocking()) return false;
        Vec3 from = source.getSourcePosition();
        if (from == null) return false;
        Vec3 looks = calculateViewVector(0.0F, getYHeadRot()), at = position();
        return (from.x - at.x) * looks.x + (from.z - at.z) * looks.z > 0.0;
    }

    /** Observed: only a player's shield wears (ServerPlayer). */
    protected void hurtCurrentlyUsedShield(float damage) {}

    // ---- its attributes and effects

    /** By the name Minecraft 26.3 gives it: 1.21.1's without its first part (generic., player., zombie.). */
    static String horizonAttribute(Holder<Attribute> attribute) {
        net.minecraft.resources.ResourceLocation id = attribute.unwrapKey().orElseThrow().location();
        String path = id.getNamespace().equals("minecraft") ? id.getPath().substring(id.getPath().indexOf('.') + 1) : id.getPath();
        return id.getNamespace() + ":" + path;
    }

    /** Its attribute; null for one it hasn't (observed). */
    public net.minecraft.world.entity.ai.attributes.AttributeInstance getAttribute(Holder<Attribute> attribute) {
        String key = horizonKey(), name = horizonAttribute(attribute);
        return HorizonAsk.ask("attribute " + key + " " + name) == null ? null : net.minecraft.world.entity.ai.attributes.AttributeInstance.horizonOf(attribute, key + " " + name);
    }

    /** Observed: one it hasn't can't be told. */
    public double getAttributeValue(Holder<Attribute> attribute) {
        if (!horizonThere()) return attribute.value().getDefaultValue();
        String value = HorizonAsk.ask("attribute " + horizonKey() + " " + horizonAttribute(attribute));
        if (value == null || value.isEmpty()) throw new IllegalArgumentException("Can't find attribute " + attribute.getRegisteredName());
        return Double.longBitsToDouble(Long.parseLong(value));
    }

    public double getAttributeBaseValue(Holder<Attribute> attribute) {
        net.minecraft.world.entity.ai.attributes.AttributeInstance there = getAttribute(attribute);
        if (there == null) throw new IllegalArgumentException("Can't find attribute " + attribute.getRegisteredName());
        return there.getBaseValue();
    }

    // ---- what the game's own says again of itself: here, as its supertype does (Horizon's own answer, for one of its world's)

    @Override
    public void remove(RemovalReason reason) {
        super.remove(reason);
    }

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return super.hurt(source, amount);
    }

    /** How it swims, as it is drawn: its pose. */
    public boolean isVisuallySwimming() {
        return horizonThere() && horizonFacts().is('w');
    }

    /** How many ticks it has been gliding. */
    public int getFallFlyingTicks() {
        String ticks = horizonThere() ? HorizonAsk.ask("glidingticks " + horizonKey()) : "0";
        if (ticks == null) throw new IllegalStateException("no world says how long it glides");
        return Integer.parseInt(ticks);
    }

    /** It takes something up: its clients see it fly to it. Horizon has no such thing for a mod's own: it is just gone. */
    public void take(Entity entity, int quantity) {}

    /** It puts on, or takes off, what is said: what goes there by itself sounds as it is put on (Horizon's armor_stands.rs, dispenser.rs); a game event for each. */
    public void onEquipItem(EquipmentSlot slot, ItemStack oldItem, ItemStack newItem) {
        if (newItem.isEmpty() && oldItem.isEmpty() || ItemStack.isSameItemSameComponents(oldItem, newItem)) return;
        if (isSpectator()) return;
        net.minecraft.world.item.Equipable equipable = net.minecraft.world.item.Equipable.get(newItem);
        if (!isSilent() && equipable != null && equipable.getEquipmentSlot() == slot) {
            level().playSound(null, getX(), getY(), getZ(), equipable.getEquipSound().value(), getSoundSource(), 1.0F, 1.0F);
        }
        gameEvent(equipable != null ? net.minecraft.world.level.gameevent.GameEvent.EQUIP : net.minecraft.world.level.gameevent.GameEvent.UNEQUIP);
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
    }

    /** Where the head of one that isn't in the world is turned. */
    private float ownHead;

    // ---- fields of the game's class that a mod reads and writes itself: what Horizon says of them each time (the translator's JavaWorld.standsFor)

    /** How its body is turned while a screen draws it otherwise than it is (Mekanism's GuiEntityPreview), and the Java's turn that is so in. */
    private float drawnBody;
    private int drawnBodyIn = -1;

    public final float horizonField_yBodyRot() {
        if (drawnBodyIn == HorizonEntities.era() && drawing()) return drawnBody;
        return horizonThere() ? horizonFacts().bodyYaw() : ownHead;
    }

    public final void horizonPut_yBodyRot(float yBodyRot) {
        if (!drawing()) throw unknown("turning the body of one of Horizon's entities");
        drawnBody = yBodyRot;
        drawnBodyIn = HorizonEntities.era();
    }

    public final float horizonField_yHeadRot() {
        return getYHeadRot();
    }

    @Override
    public float getYHeadRot() {
        return horizonThere() ? super.getYHeadRot() : ownHead;
    }

    @Override
    public void setYHeadRot(float yHeadRot) {
        if (horizonThere()) throw unknown("turning the head of one of Horizon's entities");
        else ownHead = yHeadRot;
    }

    @Override
    public float getViewYRot(float partialTicks) {
        return getYHeadRot();
    }

    @Override
    public float getViewXRot(float partialTicks) {
        return getXRot();
    }

    @Override
    public boolean isInvulnerableTo(net.minecraft.world.damagesource.DamageSource source) {
        return super.isInvulnerableTo(source);
    }

    // ---- effects: those of one of Horizon's, the mod's Java's to change in place (HorizonEffects)

    /** What the game marks when they changed, for its next look; Horizon looks by itself. */
    public boolean effectsDirty = true;
    private net.minecraft.world.effect.HorizonEffects effects;

    private Map<Holder<net.minecraft.world.effect.MobEffect>, net.minecraft.world.effect.MobEffectInstance> effects() {
        if (!horizonThere()) throw unknown("the effects of an entity that isn't in the world");
        if (effects == null) effects = new net.minecraft.world.effect.HorizonEffects(horizonKey());
        return effects.all();
    }

    public java.util.Collection<net.minecraft.world.effect.MobEffectInstance> getActiveEffects() {
        return effects().values();
    }

    public boolean hasEffect(Holder<net.minecraft.world.effect.MobEffect> effect) {
        return effects().containsKey(effect);
    }

    /** Null when it hasn't it. */
    public net.minecraft.world.effect.MobEffectInstance getEffect(Holder<net.minecraft.world.effect.MobEffect> effect) {
        return effects().get(effect);
    }

    /** As Horizon gives one: whether anything changed. */
    public final boolean addEffect(net.minecraft.world.effect.MobEffectInstance effectInstance) {
        return addEffect(effectInstance, null);
    }

    public boolean addEffect(net.minecraft.world.effect.MobEffectInstance effectInstance, Entity entity) {
        effects();
        return HorizonEntities.did("addeffect " + horizonKey() + " " + effectInstance.getEffect().unwrapKey().orElseThrow().location() + " " + effectInstance.getDuration() + " " + effectInstance.getAmplifier() + " "
                + effectInstance.isAmbient() + " " + effectInstance.isVisible() + " " + effectInstance.showIcon());
    }

    public boolean removeEffect(Holder<net.minecraft.world.effect.MobEffect> effect) {
        effects();
        return HorizonEntities.did("removeeffect " + horizonKey() + " " + effect.unwrapKey().orElseThrow().location());
    }

    /** Its attributes whole; each by itself, getAttribute. */
    public net.minecraft.world.entity.ai.attributes.AttributeMap getAttributes() {
        return new net.minecraft.world.entity.ai.attributes.AttributeMap(this);
    }

    /** Whether its arm swings: a client's players', told of each of its ticks (HorizonClient). */
    public boolean swinging;

    /** What its attributes changed is Horizon's to see. */
    public void refreshDirtyAttributes() {}

    /** Its riders' clients are Horizon's to tell. */
    public void sendEffectToPassengers(net.minecraft.world.effect.MobEffectInstance effectInstance) {}

    public abstract HumanoidArm getMainArm();

    /** How far into swimming it is, and was a tick before: a client's own player's, told of its ticks (HorizonClient). */
    private float swimAmount, swimAmountO;

    /** Not the game's: a tick of it went by: 0.09 more while it swims, less while it doesn't (observed on a server: essais' explore Tools). */
    public void horizonSwims() {
        swimAmountO = swimAmount;
        swimAmount = isVisuallySwimming() ? Math.min(1.0F, swimAmount + 0.09F) : Math.max(0.0F, swimAmount - 0.09F);
    }

    public float getSwimAmount(float partialTicks) {
        return net.minecraft.util.Mth.lerp(partialTicks, swimAmountO, swimAmount);
    }
}
