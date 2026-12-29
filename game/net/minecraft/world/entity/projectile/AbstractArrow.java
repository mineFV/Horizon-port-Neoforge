package net.minecraft.world.entity.projectile;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HorizonFacts;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The stand-in for the game's AbstractArrow, after Horizon's arrows (arrows.rs, MIT) as 1.21.1 has them (observed: probe/ArrowProbe): one of the mod's own flies, sticks, falls again and harms by its
 * Java; one of Horizon's world's is asked of it.
 */
public abstract class AbstractArrow extends Projectile {
    private static final EntityDataAccessor<Byte> ID_FLAGS = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Byte> PIERCE_LEVEL = SynchedEntityData.defineId(AbstractArrow.class, EntityDataSerializers.BYTE);
    private static final int CRIT = 1, NO_PHYSICS = 2;

    private BlockState lastState;
    protected boolean inGround;
    protected int inGroundTime;
    public Pickup pickup = Pickup.DISALLOWED;
    public int shakeTime;
    private int life;
    private double baseDamage = 2.0;
    private SoundEvent soundEvent;
    private IntOpenHashSet pierced;
    private ItemStack pickupItemStack;
    private ItemStack firedFromWeapon;

    protected AbstractArrow(EntityType<? extends AbstractArrow> entityType, Level level) {
        super(entityType, level);
        soundEvent = getDefaultHitGroundSoundEvent();
        pickupItemStack = getDefaultPickupItem();
    }

    protected AbstractArrow(EntityType<? extends AbstractArrow> entityType, double x, double y, double z, Level level, ItemStack pickupItemStack, ItemStack firedFromWeapon) {
        this(entityType, level);
        this.pickupItemStack = pickupItemStack.copy();
        setCustomName(pickupItemStack.get(DataComponents.CUSTOM_NAME));
        if (pickupItemStack.remove(DataComponents.INTANGIBLE_PROJECTILE) != null) pickup = Pickup.CREATIVE_ONLY;
        setPos(x, y, z);
        if (firedFromWeapon == null || !(level instanceof ServerLevel server)) return;
        if (firedFromWeapon.isEmpty()) throw new IllegalArgumentException("Invalid weapon firing an arrow");
        this.firedFromWeapon = firedFromWeapon.copy();
        int through = EnchantmentHelper.getPiercingCount(server, firedFromWeapon, this.pickupItemStack);
        if (through > 0) setPierceLevel((byte) through);
        EnchantmentHelper.onProjectileSpawned(server, firedFromWeapon, this, item -> this.firedFromWeapon = null);
    }

    protected AbstractArrow(EntityType<? extends AbstractArrow> entityType, LivingEntity owner, Level level, ItemStack pickupItemStack, ItemStack firedFromWeapon) {
        this(entityType, owner.getX(), owner.getEyeY() - 0.1F, owner.getZ(), level, pickupItemStack, firedFromWeapon);
        setOwner(owner);
    }

    /** Not the game's: one of Horizon's world's (HorizonKinds). */
    protected AbstractArrow(HorizonFacts facts) {
        super(facts);
    }

    public void setSoundEvent(SoundEvent soundEvent) {
        this.soundEvent = soundEvent;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double far = getBoundingBox().getSize() * 10.0;
        if (Double.isNaN(far)) far = 1.0;
        far *= 64.0 * getViewScale();
        return distance < far * far;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ID_FLAGS, (byte) 0);
        builder.define(PIERCE_LEVEL, (byte) 0);
    }

    @Override
    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        super.shoot(x, y, z, velocity, inaccuracy);
        life = 0;
    }

    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        setPos(x, y, z);
        setRot(yRot, xRot);
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        super.lerpMotion(x, y, z);
        life = 0;
    }

    @Override
    public void tick() {
        super.tick();
        boolean free = isNoPhysics();
        Vec3 way = getDeltaMovement();
        if (xRotO == 0.0F && yRotO == 0.0F) {
            setYRot(turned(way.x, way.z));
            setXRot(turned(way.y, way.horizontalDistance()));
            yRotO = getYRot();
            xRotO = getXRot();
        }
        BlockPos at = blockPosition();
        BlockState state = level().getBlockState(at);
        if (!state.isAir() && !free) {
            VoxelShape shape = state.getCollisionShape(level(), at);
            if (!shape.isEmpty()) {
                Vec3 here = position();
                for (AABB box : shape.toAabbs()) {
                    if (box.move(at).contains(here)) {
                        inGround = true;
                        break;
                    }
                }
            }
        }
        if (shakeTime > 0) shakeTime--;
        if (isInWaterOrRain() || state.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW)) clearFire();
        if (inGround && !free) {
            if (lastState != state && shouldFall()) startFalling();
            else if (!level().isClientSide()) tickDespawn();
            inGroundTime++;
            return;
        }
        inGroundTime = 0;
        Vec3 from = position(), to = from.add(way);
        HitResult met = level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (met.getType() != HitResult.Type.MISS) to = met.getLocation();
        while (!isRemoved()) {
            EntityHitResult one = findHitEntity(from, to);
            if (one != null) met = one;
            if (met instanceof EntityHitResult hit && hit.getEntity() instanceof Player other && getOwner() instanceof Player own && !own.canHarmPlayer(other)) {
                met = null;
                one = null;
            }
            if (met != null && met.getType() != HitResult.Type.MISS && !free) {
                if (net.neoforged.neoforge.event.EventHooks.onProjectileImpact(this, met)) break;
                ProjectileDeflection turned = hitTargetOrDeflectSelf(met);
                hasImpulse = true;
                if (turned != ProjectileDeflection.NONE) break;
            }
            if (one == null || getPierceLevel() <= 0) break;
            met = null;
        }
        way = getDeltaMovement();
        if (isCritArrow()) {
            for (int i = 0; i < 4; i++) {
                level().addParticle(net.minecraft.core.particles.ParticleTypes.CRIT, getX() + way.x * i / 4.0, getY() + way.y * i / 4.0, getZ() + way.z * i / 4.0, -way.x, -way.y + 0.2, -way.z);
            }
        }
        double x = getX() + way.x, y = getY() + way.y, z = getZ() + way.z;
        double flat = way.horizontalDistance();
        setYRot(free ? turned(-way.x, -way.z) : turned(way.x, way.z));
        setXRot(turned(way.y, flat));
        setXRot(lerpRotation(xRotO, getXRot()));
        setYRot(lerpRotation(yRotO, getYRot()));
        float slows = 0.99F;
        if (isInWater()) {
            for (int i = 0; i < 4; i++) level().addParticle(net.minecraft.core.particles.ParticleTypes.BUBBLE, x - way.x * 0.25, y - way.y * 0.25, z - way.z * 0.25, way.x, way.y, way.z);
            slows = getWaterInertia();
        }
        setDeltaMovement(way.scale(slows));
        if (!free) applyGravity();
        setPos(x, y, z);
        checkInsideBlocks();
    }

    private static float turned(double y, double x) {
        return (float) (Mth.atan2(y, x) * 180.0F / (float) Math.PI);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.05;
    }

    /** Whether nothing holds it any more. */
    private boolean shouldFall() {
        return inGround && level().noCollision(new AABB(position(), position()).inflate(0.06));
    }

    private void startFalling() {
        inGround = false;
        Vec3 way = getDeltaMovement();
        setDeltaMovement(way.multiply(random.nextFloat() * 0.2F, random.nextFloat() * 0.2F, random.nextFloat() * 0.2F));
        life = 0;
    }

    @Override
    public void move(MoverType type, Vec3 pos) {
        super.move(type, pos);
        if (type != MoverType.SELF && shouldFall()) startFalling();
    }

    protected void tickDespawn() {
        life++;
        if (life >= 1200) discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        Entity target = result.getEntity();
        double base = baseDamage;
        Entity owner = getOwner();
        DamageSource source = damageSources().arrow(this, owner != null ? owner : this);
        if (getWeaponItem() != null && level() instanceof ServerLevel server) base = EnchantmentHelper.modifyDamage(server, getWeaponItem(), target, source, (float) base);
        int damage = Mth.ceil(Mth.clamp(getDeltaMovement().length() * base, 0.0, 2.147483647E9));
        if (getPierceLevel() > 0) {
            if (pierced == null) pierced = new IntOpenHashSet(5);
            if (pierced.size() >= getPierceLevel() + 1) {
                discard();
                return;
            }
            pierced.add(target.getId());
        }
        if (isCritArrow()) damage = (int) Math.min((long) random.nextInt(damage / 2 + 2) + damage, 2147483647L);
        if (owner instanceof LivingEntity living) living.setLastHurtMob(target);
        boolean dodges = target.getType() == EntityType.ENDERMAN;
        int burnt = target.getRemainingFireTicks();
        if (isOnFire() && !dodges) target.igniteForSeconds(5.0F);
        if (target.hurt(source, damage)) {
            if (dodges) return;
            if (target instanceof LivingEntity living) {
                if (!level().isClientSide() && getPierceLevel() <= 0) living.setArrowCount(living.getArrowCount() + 1);
                doKnockback(living, source);
                if (level() instanceof ServerLevel server) EnchantmentHelper.doPostAttackEffectsWithItemSource(server, living, source, getWeaponItem());
                doPostHurtEffects(living);
            }
            playSound(soundEvent, 1.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));
            if (getPierceLevel() <= 0) discard();
        } else {
            target.setRemainingFireTicks(burnt);
            deflect(ProjectileDeflection.REVERSE, target, getOwner(), false);
            setDeltaMovement(getDeltaMovement().scale(0.2));
            if (!level().isClientSide() && getDeltaMovement().lengthSqr() < 1.0E-7) {
                if (pickup == Pickup.ALLOWED) spawnAtLocation(getPickupItem(), 0.1F);
                discard();
            }
        }
    }

    protected void doKnockback(LivingEntity entity, DamageSource damageSource) {
        double strength = firedFromWeapon != null && level() instanceof ServerLevel server ? EnchantmentHelper.modifyKnockback(server, firedFromWeapon, entity, damageSource, 0.0F) : 0.0;
        if (strength <= 0.0) return;
        double holds = Math.max(0.0, 1.0 - entity.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
        Vec3 pushed = getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(strength * 0.6 * holds);
        if (pushed.lengthSqr() > 0.0) entity.push(pushed.x, 0.1, pushed.z);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        lastState = level().getBlockState(result.getBlockPos());
        super.onHitBlock(result);
        Vec3 left = result.getLocation().subtract(getX(), getY(), getZ());
        setDeltaMovement(left);
        ItemStack weapon = getWeaponItem();
        if (level() instanceof ServerLevel server && weapon != null) hitBlockEnchantmentEffects(server, result, weapon);
        Vec3 back = left.normalize().scale(0.05F);
        setPosRaw(getX() - back.x, getY() - back.y, getZ() - back.z);
        playSound(getHitGroundSoundEvent(), 1.0F, 1.2F / (random.nextFloat() * 0.2F + 0.9F));
        inGround = true;
        shakeTime = 7;
        setCritArrow(false);
        setPierceLevel((byte) 0);
        setSoundEvent(net.minecraft.sounds.SoundEvents.ARROW_HIT);
        if (pierced != null) pierced.clear();
    }

    protected void hitBlockEnchantmentEffects(ServerLevel level, BlockHitResult hitResult, ItemStack stack) {
        Vec3 at = hitResult.getBlockPos().clampLocationWithin(hitResult.getLocation());
        EnchantmentHelper.onHitBlock(level, stack, getOwner() instanceof LivingEntity living ? living : null, this, null, at, level.getBlockState(hitResult.getBlockPos()), item -> firedFromWeapon = null);
    }

    @Override
    public ItemStack getWeaponItem() {
        return firedFromWeapon;
    }

    protected SoundEvent getDefaultHitGroundSoundEvent() {
        return net.minecraft.sounds.SoundEvents.ARROW_HIT;
    }

    protected final SoundEvent getHitGroundSoundEvent() {
        return soundEvent;
    }

    protected void doPostHurtEffects(LivingEntity target) {}

    protected EntityHitResult findHitEntity(Vec3 startVec, Vec3 endVec) {
        return ProjectileUtil.getEntityHitResult(level(), this, startVec, endVec, getBoundingBox().expandTowards(getDeltaMovement()).inflate(1.0), this::canHitEntity);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && (pierced == null || !pierced.contains(target.getId()));
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.Registry<SoundEvent> sounds() {
        return (net.minecraft.core.Registry<SoundEvent>) BuiltInRegistries.SOUND_EVENT;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putShort("life", (short) life);
        if (lastState != null) compound.put("inBlockState", net.minecraft.nbt.NbtUtils.writeBlockState(lastState));
        compound.putByte("shake", (byte) shakeTime);
        compound.putBoolean("inGround", inGround);
        compound.putByte("pickup", (byte) pickup.ordinal());
        compound.putDouble("damage", baseDamage);
        compound.putBoolean("crit", isCritArrow());
        compound.putByte("PierceLevel", getPierceLevel());
        compound.putString("SoundEvent", sounds().getKey(soundEvent).toString());
        compound.put("item", pickupItemStack.save(registryAccess()));
        if (firedFromWeapon != null) compound.put("weapon", firedFromWeapon.save(registryAccess(), new CompoundTag()));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        life = compound.getShort("life");
        if (compound.contains("inBlockState", 10)) lastState = net.minecraft.nbt.NbtUtils.readBlockState(registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.BLOCK), compound.getCompound("inBlockState"));
        shakeTime = compound.getByte("shake") & 255;
        inGround = compound.getBoolean("inGround");
        if (compound.contains("damage", 99)) baseDamage = compound.getDouble("damage");
        pickup = Pickup.byOrdinal(compound.getByte("pickup"));
        setCritArrow(compound.getBoolean("crit"));
        setPierceLevel(compound.getByte("PierceLevel"));
        if (compound.contains("SoundEvent", 8)) soundEvent = sounds().getOptional(ResourceLocation.parse(compound.getString("SoundEvent"))).orElse(getDefaultHitGroundSoundEvent());
        if (compound.contains("item", 10)) setPickupItemStack(ItemStack.parse(registryAccess(), compound.getCompound("item")).orElse(getDefaultPickupItem()));
        else setPickupItemStack(getDefaultPickupItem());
        firedFromWeapon = compound.contains("weapon", 10) ? ItemStack.parse(registryAccess(), compound.getCompound("weapon")).orElse(null) : null;
    }

    @Override
    public void setOwner(Entity entity) {
        super.setOwner(entity);
        if (entity instanceof Player && pickup == Pickup.DISALLOWED) pickup = Pickup.ALLOWED;
    }

    @Override
    public void playerTouch(Player entity) {
        if (level().isClientSide() || !inGround && !isNoPhysics() || shakeTime > 0 || !tryPickup(entity)) return;
        entity.take(this, 1);
        discard();
    }

    protected boolean tryPickup(Player player) {
        return switch (pickup) {
            case DISALLOWED -> false;
            case ALLOWED -> player.getInventory().add(getPickupItem());
            case CREATIVE_ONLY -> player.hasInfiniteMaterials();
        };
    }

    protected ItemStack getPickupItem() {
        return pickupItemStack.copy();
    }

    protected abstract ItemStack getDefaultPickupItem();

    @Override
    protected MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }

    /** Whether it is one of Horizon's world's: what it is made of is asked there. */
    private boolean theirs() {
        return horizonThere() && !horizonAlone();
    }

    /** What Horizon says of it: whether it is critical, how many it goes through, who may pick it up, what it harms by ("arrow key"). */
    private String[] says() {
        String said = net.minecraft.world.level.HorizonAsk.ask("arrow " + horizonKey());
        if (said == null) throw new IllegalStateException("Horizon's world no longer has the arrow " + horizonKey());
        return said.split(" ");
    }

    private void set(String what, Object value) {
        net.minecraft.world.entity.HorizonEntities.did("setarrow " + horizonKey() + " " + what + " " + value);
    }

    /** Not the game's: who may pick it up now (`pickup`, which a mod reads as a field). */
    public Pickup horizonField_pickup() {
        return theirs() ? Pickup.valueOf(says()[2]) : pickup;
    }

    public void horizonPut_pickup(Pickup pickup) {
        if (theirs()) set("pickup", pickup);
        else this.pickup = pickup;
    }

    /** Of one of Horizon's world's: what it saves of it there. */
    public ItemStack getPickupItemStackOrigin() {
        if (!theirs()) return pickupItemStack;
        CompoundTag saved = horizonNbt();
        return saved.contains("item", 10) ? ItemStack.parse(registryAccess(), saved.getCompound("item")).orElseGet(this::getDefaultPickupItem) : getDefaultPickupItem();
    }

    public void setBaseDamage(double baseDamage) {
        if (theirs()) set("damage", Double.doubleToRawLongBits(baseDamage));
        else this.baseDamage = baseDamage;
    }

    public double getBaseDamage() {
        return theirs() ? Double.longBitsToDouble(Long.parseLong(says()[3])) : baseDamage;
    }

    @Override
    public boolean isAttackable() {
        return getType().is(net.minecraft.tags.EntityTypeTags.REDIRECTABLE_PROJECTILE);
    }

    public void setCritArrow(boolean critArrow) {
        if (theirs()) set("critical", critArrow);
        else flag(CRIT, critArrow);
    }

    public void setPierceLevel(byte pierceLevel) {
        if (theirs()) set("pierce", pierceLevel);
        else entityData.set(PIERCE_LEVEL, pierceLevel);
    }

    private void flag(int id, boolean value) {
        byte flags = entityData.get(ID_FLAGS);
        entityData.set(ID_FLAGS, (byte) (value ? flags | id : flags & ~id));
    }

    protected void setPickupItemStack(ItemStack pickupItemStack) {
        if (!pickupItemStack.isEmpty()) this.pickupItemStack = pickupItemStack;
        else this.pickupItemStack = getDefaultPickupItem();
    }

    public boolean isCritArrow() {
        return theirs() ? says()[0].equals("true") : (entityData.get(ID_FLAGS) & CRIT) != 0;
    }

    public boolean shotFromCrossbow() {
        return firedFromWeapon != null && firedFromWeapon.is(net.minecraft.world.item.Items.CROSSBOW);
    }

    public byte getPierceLevel() {
        return theirs() ? Byte.parseByte(says()[1]) : entityData.get(PIERCE_LEVEL);
    }

    public void setBaseDamageFromMob(float velocity) {
        setBaseDamage(velocity * 2.0F + random.triangle(level().getDifficulty().getId() * 0.11, 0.57425));
    }

    protected float getWaterInertia() {
        return 0.6F;
    }

    public void setNoPhysics(boolean noPhysics) {
        this.noPhysics = noPhysics;
        flag(NO_PHYSICS, noPhysics);
    }

    public boolean isNoPhysics() {
        return level().isClientSide() ? (entityData.get(ID_FLAGS) & NO_PHYSICS) != 0 : noPhysics;
    }

    @Override
    public boolean isPickable() {
        return super.isPickable() && !inGround;
    }

    @Override
    public SlotAccess getSlot(int slot) {
        return slot == 0 ? SlotAccess.of(this::getPickupItemStackOrigin, this::setPickupItemStack) : super.getSlot(slot);
    }

    /** Who may pick it up. */
    public enum Pickup {
        DISALLOWED, ALLOWED, CREATIVE_ONLY;

        public static Pickup byOrdinal(int ordinal) {
            return values()[ordinal < 0 || ordinal > values().length ? 0 : ordinal];
        }
    }
}
