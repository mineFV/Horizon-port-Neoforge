package net.minecraft.world.entity;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The stand-in for the game's Entity (observed in a server: essais' explore Entities and Kinds). One of Horizon's world's asks it
 * what it is asked, and has it do what it is told (HorizonEntities, HorizonFacts); one the mod made that isn't in the world yet
 * holds its own (where it is, its motion, its fire), until the level takes it (Level.addFreshEntity). How it moves, ticks, is
 * saved and is drawn is Horizon's.
 */
public abstract class Entity extends net.neoforged.neoforge.attachment.AttachmentHolder implements net.minecraft.network.syncher.SyncedDataHolder, net.minecraft.world.Nameable,
        net.minecraft.world.level.entity.EntityAccess, net.minecraft.commands.CommandSource, net.minecraft.world.scores.ScoreHolder, net.neoforged.neoforge.common.extensions.IEntityExtension {
    /** The numbers of those the mod makes: apart from Horizon's own, which count up from 1. */
    private static int horizonNumbers = 1 << 30;

    private EntityType<?> type;
    private Level level;
    private final int id;
    protected UUID uuid;
    private Vec3 position = Vec3.ZERO;
    private Vec3 deltaMovement = Vec3.ZERO;
    private AABB box;
    private float yRot;
    private float xRot;
    /** Observed: -1 for each type of the game's but a player. */
    private int remainingFireTicks = -1;
    private RemovalReason removalReason;
    /** A random generator of its own. */
    protected final net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create();
    /** How many ticks it has lived: one of Horizon's as it was when the mod's Java met it this turn. */
    public int tickCount;
    public boolean hasImpulse;
    public boolean noPhysics;

    /** Horizon's number for it, -1 while it isn't in its world; and what Horizon last said of it. */
    private int horizonId = -1;
    private HorizonFacts facts;
    private boolean gone;

    /** One the mod makes, as the game's own constructor: nowhere yet (0, 0, 0). */
    public Entity(EntityType<?> entityType, Level level) {
        this.type = entityType;
        this.level = level;
        this.id = horizonNumbers++;
        this.uuid = Mth.createInsecureUUID(random);
    }

    /** One of Horizon's world's (HorizonEntities). */
    protected Entity(HorizonFacts facts) {
        this.id = facts.id;
        this.uuid = facts.uuid;
        this.horizonId = facts.id;
        this.facts = facts;
    }

    /** A player: who they are, and their number, HorizonPlayer's to say. */
    protected Entity() {
        this.id = horizonNumbers++;
    }

    // ---- what Horizon says of it

    /** Not the game's: Horizon has just said it. */
    void horizonNow(HorizonFacts facts) {
        this.facts = facts;
        this.gone = false;
        this.tickCount = facts.ticks();
    }

    void horizonGone() {
        gone = true;
        if (removalReason == null) removalReason = RemovalReason.DISCARDED;
    }

    /** Not the game's: Horizon's world has it now, under that number: what it held is asked of it from now on. */
    protected void horizonJoins(int number) {
        horizonId = number;
        facts = null;
        HorizonEntities.joined(number, this);
    }

    /** Not the game's: whether it is one of Horizon's world's. */
    public boolean horizonThere() {
        return horizonId >= 0;
    }

    /** Not the game's: what Horizon's questions name it by. */
    public String horizonKey() {
        if (!horizonThere()) throw new UnsupportedOperationException("an entity that isn't in the world is asked of Horizon (horizon-port-neoforge)");
        return Integer.toString(horizonId);
    }

    /** Not the game's: what Horizon says of it this turn; as it last said once it is gone; null for one that isn't in its world. */
    protected HorizonFacts horizonFacts() {
        if (!horizonThere()) return null;
        if (!gone && (facts == null || facts.turn != HorizonEntities.turn())) {
            HorizonFacts now = HorizonEntities.facts(horizonKey());
            if (now == null) horizonGone();
            else horizonNow(now);
        }
        return facts;
    }

    /** Not the game's: whose it is (who shot it, threw it, lit it): Horizon's own answer; null for no one known. */
    protected Entity horizonOwner() {
        HorizonFacts whose = HorizonFacts.of(net.minecraft.world.level.HorizonAsk.ask("owner " + horizonKey()));
        return whose == null ? null : HorizonEntities.of(whose);
    }

    /** Horizon has it do something ("key words"): whether it did. */
    private boolean told(String what, String words) {
        return HorizonEntities.did(what + " " + horizonKey() + (words.isEmpty() ? "" : " " + words));
    }

    private static UnsupportedOperationException unknown(String what) {
        return new UnsupportedOperationException(what + " isn't modelled (horizon-port-neoforge)");
    }

    // ---- who it is

    /** Not yet: an entity's attachments aren't saved. */
    @Override
    protected boolean horizonKeeps() {
        return false;
    }

    @Override
    public <T> T setData(net.neoforged.neoforge.attachment.AttachmentType<T> type, T data) {
        return super.setData(type, data);
    }

    public EntityType<?> getType() {
        if (type == null) type = HorizonEntities.type(facts.kind);
        return type;
    }

    public int getId() {
        return id;
    }

    /** Observed: by their numbers. */
    @Override
    public boolean equals(Object object) {
        return object instanceof Entity e && e.getId() == getId();
    }

    @Override
    public int hashCode() {
        return getId();
    }

    public boolean is(Entity entity) {
        return this == entity;
    }

    @Override
    public UUID getUUID() {
        return uuid;
    }

    public String getStringUUID() {
        return getUUID().toString();
    }

    /** Observed: its UUID's text, but a player's, whose name it is. */
    @Override
    public String getScoreboardName() {
        return getStringUUID();
    }

    /** Its class's name for what the game's own is called: by its type for one of Horizon's. */
    private String horizonClass() {
        String name = getClass().getSimpleName();
        if (!name.startsWith("Horizon")) return name;
        StringBuilder b = new StringBuilder();
        for (String word : facts.kind.substring(facts.kind.indexOf(':') + 1).split("_")) if (!word.isEmpty()) b.append(Character.toUpperCase(word.charAt(0))).append(word, 1, word.length());
        return b.toString();
    }

    private static String hundredths(double value) {
        long all = Math.round(Math.abs(value) * 100);
        String cents = Long.toString(all % 100);
        return (value < 0 && all > 0 ? "-" : "") + all / 100 + "." + (cents.length() < 2 ? "0" : "") + cents;
    }

    /** Observed: its class, its name and number, its level, where it is, and why it went. */
    @Override
    public String toString() {
        Vec3 at = position();
        return horizonClass() + "['" + getName().getString() + "'/" + getId() + ", l='" + (level() == null ? "~NULL~" : level().toString()) + "', x=" + hundredths(at.x) + ", y=" + hundredths(at.y) + ", z="
                + hundredths(at.z) + (removalReason == null ? "]" : ", removed=" + removalReason + "]");
    }

    /** Observed: the one it was given, else its type's. */
    @Override
    public Component getName() {
        HorizonFacts now = horizonFacts();
        if (now != null && now.named()) return Component.literal(now.name());
        return getTypeName();
    }

    protected Component getTypeName() {
        return getType().getDescription();
    }

    @Override
    public boolean hasCustomName() {
        HorizonFacts now = horizonFacts();
        return now != null && now.named();
    }

    @Override
    public Component getCustomName() {
        return hasCustomName() ? getName() : null;
    }

    /** Its name, which the game's own also has say who it is as one points at it and clicks it: not modelled. */
    @Override
    public Component getDisplayName() {
        return getName();
    }

    // ---- where it is

    /** The level it is in: the one the mod's machines are in, for Horizon's. */
    public Level level() {
        return level != null ? level : net.minecraft.world.level.block.entity.HorizonBridge.level();
    }

    protected void setLevel(Level level) {
        this.level = level;
    }

    public Level getCommandSenderWorld() {
        return level();
    }

    public net.minecraft.server.MinecraftServer getServer() {
        return level().getServer();
    }

    public net.minecraft.core.RegistryAccess registryAccess() {
        return level().registryAccess();
    }

    public Vec3 position() {
        HorizonFacts now = horizonFacts();
        return now == null ? position : now.position;
    }

    public final double getX() {
        return position().x;
    }

    /** Observed: a part of its width from it. */
    public double getX(double scale) {
        return getX() + getBbWidth() * scale;
    }

    public final double getY() {
        return position().y;
    }

    public double getY(double scale) {
        return getY() + getBbHeight() * scale;
    }

    public final double getZ() {
        return position().z;
    }

    public double getZ(double scale) {
        return getZ() + getBbWidth() * scale;
    }

    public final int getBlockX() {
        return blockPosition().getX();
    }

    public final int getBlockY() {
        return blockPosition().getY();
    }

    public final int getBlockZ() {
        return blockPosition().getZ();
    }

    public BlockPos blockPosition() {
        return BlockPos.containing(position());
    }

    public net.minecraft.world.level.ChunkPos chunkPosition() {
        return new net.minecraft.world.level.ChunkPos(blockPosition());
    }

    /** Its place alone, its box left where it was (observed). */
    public final void setPosRaw(double x, double y, double z) {
        if (horizonThere()) throw unknown("placing an entity of the world without its box");
        box = getBoundingBox();
        position = new Vec3(x, y, z);
    }

    public final void setPos(Vec3 at) {
        setPos(at.x, at.y, at.z);
    }

    public void setPos(double x, double y, double z) {
        if (horizonThere()) {
            told("teleport", x + " " + y + " " + z);
            return;
        }
        position = new Vec3(x, y, z);
        box = makeBoundingBox();
    }

    public void teleportTo(double x, double y, double z) {
        setPos(x, y, z);
    }

    public void teleportRelative(double dx, double dy, double dz) {
        teleportTo(getX() + dx, getY() + dy, getZ() + dz);
    }

    public void moveTo(Vec3 at) {
        moveTo(at.x, at.y, at.z);
    }

    public void moveTo(double x, double y, double z) {
        moveTo(x, y, z, getYRot(), getXRot());
    }

    public void moveTo(BlockPos pos, float yRot, float xRot) {
        moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, yRot, xRot);
    }

    public void moveTo(double x, double y, double z, float yRot, float xRot) {
        if (horizonThere()) {
            told("teleport", x + " " + y + " " + z + " " + yRot + " " + xRot);
            return;
        }
        setPos(x, y, z);
        setYRot(yRot);
        setXRot(xRot);
    }

    public float getYRot() {
        HorizonFacts now = horizonFacts();
        return now == null ? yRot : now.yaw();
    }

    /** Observed: one that isn't a number is left out. */
    public void setYRot(float yRot) {
        if (Float.isFinite(yRot)) turned(yRot, getXRot());
    }

    public float getXRot() {
        HorizonFacts now = horizonFacts();
        return now == null ? xRot : now.pitch();
    }

    public void setXRot(float xRot) {
        if (Float.isFinite(xRot)) turned(getYRot(), xRot);
    }

    protected void setRot(float yRot, float xRot) {
        turned(yRot % 360.0F, xRot % 360.0F);
    }

    private void turned(float yaw, float pitch) {
        if (horizonThere()) {
            told("turn", yaw + " " + pitch);
            return;
        }
        this.yRot = yaw;
        this.xRot = pitch;
    }

    public float getYHeadRot() {
        HorizonFacts now = horizonFacts();
        return now == null ? 0.0F : now.headYaw();
    }

    /** Only what lives has a head of its own (LivingEntity). */
    public void setYHeadRot(float yHeadRot) {}

    /** Where it looks (observed: probe/PlacingProbe): its own turn; what lives, its head's (LivingEntity). Between two ticks, its last: Horizon tells of no other. */
    public float getViewXRot(float partialTicks) {
        return getXRot();
    }

    public float getViewYRot(float partialTick) {
        return getYRot();
    }

    public final AABB getBoundingBox() {
        HorizonFacts now = horizonFacts();
        if (now != null) return now.box;
        if (box == null) box = makeBoundingBox();
        return box;
    }

    /** Its type's size about where it is (observed: a half of its width, a float's, each way). */
    protected AABB makeBoundingBox() {
        double half = getType().getWidth() / 2.0F, height = getType().getHeight();
        return new AABB(position.x - half, position.y, position.z - half, position.x + half, position.y + height, position.z + half);
    }

    public final float getBbWidth() {
        HorizonFacts now = horizonFacts();
        return now == null ? getType().getWidth() : (float) (now.box.maxX - now.box.minX);
    }

    public final float getBbHeight() {
        HorizonFacts now = horizonFacts();
        return now == null ? getType().getHeight() : (float) (now.box.maxY - now.box.minY);
    }

    /** How high its eyes are above its feet. */
    public final float getEyeHeight() {
        return horizonEyes();
    }

    /** Observed, for one the mod made: 0.85 of its height, where its type doesn't say. */
    protected float horizonEyes() {
        HorizonFacts now = horizonFacts();
        return now == null ? getType().getHeight() * 0.85F : now.eyes();
    }

    public double getEyeY() {
        return position().y + getEyeHeight();
    }

    public final Vec3 getEyePosition() {
        return new Vec3(getX(), getEyeY(), getZ());
    }

    /** Between two ticks isn't modelled: at the tick alone. */
    public final Vec3 getEyePosition(float partialTicks) {
        if (partialTicks != 1.0F) throw unknown("where an entity's eyes are between two ticks");
        return getEyePosition();
    }

    public final Vec3 getPosition(float partialTicks) {
        if (partialTicks != 1.0F) throw unknown("where an entity is between two ticks");
        return position();
    }

    /** Where it looks, of a length of 1: from its two angles, through the game's sine table (observed: probe/InventoryProbe.java). */
    public final Vec3 calculateViewVector(float xRot, float yRot) {
        float down = xRot * (float) (Math.PI / 180), round = -yRot * (float) (Math.PI / 180), level = Mth.cos(down);
        return new Vec3(Mth.sin(round) * level, -Mth.sin(down), Mth.cos(round) * level);
    }

    public Vec3 getLookAngle() {
        return calculateViewVector(getXRot(), getYRot());
    }

    /** Between two ticks its angles are its last ones' too, which aren't modelled: where it looks at the tick alone. */
    public final Vec3 getViewVector(float partialTicks) {
        if (partialTicks != 1.0F) throw unknown("where an entity looks between two ticks");
        return calculateViewVector(getXRot(), getYRot());
    }

    /** The one of the four it faces most. */
    public net.minecraft.core.Direction getDirection() {
        return net.minecraft.core.Direction.fromYRot(getYRot());
    }

    /** In floats, each way's before they are squared (observed: probe/EntityProbe). */
    public float distanceTo(Entity entity) {
        Vec3 here = position(), there = entity.position();
        float dx = (float) (here.x - there.x), dy = (float) (here.y - there.y), dz = (float) (here.z - there.z);
        return Mth.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public double distanceToSqr(double x, double y, double z) {
        Vec3 at = position();
        double dx = at.x - x, dy = at.y - y, dz = at.z - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distanceToSqr(Entity entity) {
        return distanceToSqr(entity.position());
    }

    public double distanceToSqr(Vec3 vec) {
        return distanceToSqr(vec.x, vec.y, vec.z);
    }

    public Vec3 getDeltaMovement() {
        HorizonFacts now = horizonFacts();
        return now == null ? deltaMovement : now.motion();
    }

    public void setDeltaMovement(Vec3 deltaMovement) {
        if (horizonThere()) told("motion", deltaMovement.x + " " + deltaMovement.y + " " + deltaMovement.z);
        else this.deltaMovement = deltaMovement;
    }

    public void setDeltaMovement(double x, double y, double z) {
        setDeltaMovement(new Vec3(x, y, z));
    }

    public void addDeltaMovement(Vec3 addend) {
        setDeltaMovement(getDeltaMovement().add(addend));
    }

    public void push(double x, double y, double z) {
        setDeltaMovement(getDeltaMovement().add(x, y, z));
        hasImpulse = true;
    }

    public void push(Vec3 vector) {
        push(vector.x, vector.y, vector.z);
    }

    // ---- how it is

    /** A letter of Horizon's (HorizonFacts.is); `without` for one that isn't in its world. */
    private boolean says(char what, boolean without) {
        HorizonFacts now = horizonFacts();
        return now == null ? without : now.is(what);
    }

    public boolean isSpectator() {
        return says('S', false);
    }

    public boolean isShiftKeyDown() {
        return says('K', false);
    }

    public boolean isCrouching() {
        return says('C', false);
    }

    public boolean isSprinting() {
        return says('R', false);
    }

    public boolean isSwimming() {
        return says('w', false);
    }

    public boolean isDescending() {
        return isShiftKeyDown();
    }

    public boolean isDiscrete() {
        return isShiftKeyDown();
    }

    public boolean isInWater() {
        return says('W', false);
    }

    public boolean isInLava() {
        return says('V', false);
    }

    public boolean onGround() {
        return says('G', false);
    }

    public boolean isNoGravity() {
        return says('N', false);
    }

    public boolean isInvulnerable() {
        return says('U', false);
    }

    public boolean isSilent() {
        return says('Q', false);
    }

    public boolean isInvisible() {
        return says('Y', false);
    }

    /** Observed: its type's; an item's too (ItemEntity). One of Horizon's: its own. */
    public boolean fireImmune() {
        HorizonFacts now = horizonFacts();
        return now == null ? getType().fireImmune() : now.is('F');
    }

    public int getRemainingFireTicks() {
        HorizonFacts now = horizonFacts();
        return now == null ? remainingFireTicks : now.fire();
    }

    public void setRemainingFireTicks(int ticks) {
        if (horizonThere()) told("fire", Integer.toString(ticks));
        else remainingFireTicks = ticks;
    }

    /** Observed: what doesn't burn isn't on fire, whatever its ticks. */
    public boolean isOnFire() {
        return !fireImmune() && getRemainingFireTicks() > 0;
    }

    /** Observed: never less than it burns for already. */
    public void igniteForTicks(int ticks) {
        if (getRemainingFireTicks() < ticks) setRemainingFireTicks(ticks);
    }

    public final void igniteForSeconds(float seconds) {
        igniteForTicks(Mth.floor(seconds * 20.0F));
    }

    public void clearFire() {
        setRemainingFireTicks(0);
    }

    public int getAirSupply() {
        HorizonFacts now = horizonFacts();
        return now == null ? getMaxAirSupply() : now.air();
    }

    public void setAirSupply(int air) {
        if (!horizonThere()) throw unknown("the air of an entity that isn't in the world");
        told("air", Integer.toString(air));
    }

    public int getMaxAirSupply() {
        HorizonFacts now = horizonFacts();
        return now == null ? 300 : now.mostAir();
    }

    public void resetFallDistance() {
        if (horizonThere()) told("resetfall", "");
    }

    /** Whether what harms by that source harms it: Horizon's own answer; what isn't in the world: observed, fire for what doesn't burn. */
    public boolean isInvulnerableTo(DamageSource source) {
        if (horizonThere()) return HorizonEntities.did("immune " + horizonKey() + " " + source.horizonType());
        return isRemoved() || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) && fireImmune();
    }

    /** Harmed by that, Horizon's own way: whether it was. */
    public boolean hurt(DamageSource source, float amount) {
        if (!horizonThere()) throw unknown("harming an entity that isn't in the world");
        return told("hurt", source.horizonType() + " " + Float.floatToRawIntBits(amount) + " " + key(source.getEntity()) + " " + key(source.getDirectEntity()));
    }

    /** Another's key for a question that names two, "-" for none and for one Horizon's world hasn't. */
    static String key(Entity entity) {
        return entity == null || !entity.horizonThere() ? "-" : entity.horizonKey();
    }

    /** Observed: neutral, but for those that say otherwise. */
    public net.minecraft.sounds.SoundSource getSoundSource() {
        HorizonFacts now = horizonFacts();
        if (now == null) return net.minecraft.sounds.SoundSource.NEUTRAL;
        for (net.minecraft.sounds.SoundSource s : net.minecraft.sounds.SoundSource.values()) if (s.getName().equals(now.sounds())) return s;
        throw new IllegalStateException(now.sounds());
    }

    public void playSound(net.minecraft.sounds.SoundEvent sound, float volume, float pitch) {
        if (!isSilent()) level().playSound(null, getX(), getY(), getZ(), sound, getSoundSource(), volume, pitch);
    }

    public void playSound(net.minecraft.sounds.SoundEvent sound) {
        playSound(sound, 1.0F, 1.0F);
    }

    public void gameEvent(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent, Entity entity) {
        level().gameEvent(entity, gameEvent, position());
    }

    public void gameEvent(net.minecraft.core.Holder<net.minecraft.world.level.gameevent.GameEvent> gameEvent) {
        gameEvent(gameEvent, this);
    }

    // ---- it goes

    public final boolean isRemoved() {
        if (removalReason == null && horizonThere()) horizonFacts();
        return removalReason != null;
    }

    public RemovalReason getRemovalReason() {
        isRemoved();
        return removalReason;
    }

    public boolean isAlive() {
        return !isRemoved();
    }

    /** Observed: what one may hit, but an item, an orb, an arrow and the like. */
    public boolean isAttackable() {
        return true;
    }

    public final void discard() {
        remove(RemovalReason.DISCARDED);
    }

    /** Gone, Horizon's own way. */
    public void remove(RemovalReason reason) {
        if (horizonThere() && !isRemoved()) {
            if (reason != RemovalReason.DISCARDED) throw unknown("an entity of the world going by " + reason);
            told("discard", "");
            gone = true;
        }
        if (removalReason == null) removalReason = reason;
    }

    // ---- whom it rides, and who rides it

    private List<Entity> riders(String how) {
        if (!horizonThere()) return List.of();
        String all = net.minecraft.world.level.HorizonAsk.ask(how + " " + horizonKey());
        List<Entity> found = new java.util.ArrayList<>();
        if (all != null) for (String line : all.split("\n")) if (!line.isEmpty()) found.add(HorizonEntities.of(HorizonFacts.of(line)));
        return found;
    }

    public final List<Entity> getPassengers() {
        return java.util.Collections.unmodifiableList(riders("riders"));
    }

    public Entity getFirstPassenger() {
        List<Entity> all = getPassengers();
        return all.isEmpty() ? null : all.get(0);
    }

    /** Observed: each of its riders, theirs right after them. */
    public Iterable<Entity> getIndirectPassengers() {
        List<Entity> all = new java.util.ArrayList<>();
        for (Entity rider : getPassengers()) {
            all.add(rider);
            for (Entity next : rider.getIndirectPassengers()) all.add(next);
        }
        return all;
    }

    public boolean hasPassenger(Entity entity) {
        return getPassengers().contains(entity);
    }

    public boolean hasIndirectPassenger(Entity entity) {
        for (Entity rider : getIndirectPassengers()) if (rider.equals(entity)) return true;
        return false;
    }

    public LivingEntity getControllingPassenger() {
        List<Entity> one = riders("rider");
        return one.isEmpty() || !(one.get(0) instanceof LivingEntity living) ? null : living;
    }

    public Entity getVehicle() {
        List<Entity> one = riders("ridden");
        return one.isEmpty() ? null : one.get(0);
    }

    public Entity getRootVehicle() {
        Entity root = this;
        for (Entity under = getVehicle(); under != null; under = under.getVehicle()) root = under;
        return root;
    }

    public boolean isPassenger() {
        return says('T', false);
    }

    public boolean isVehicle() {
        return says('O', false);
    }

    public void stopRiding() {
        if (horizonThere()) told("unride", "");
    }

    /** Observed: when it is alive, and rides nothing unless riders may. */
    public boolean canUsePortal(boolean allowPassengers) {
        return (allowPassengers || !isPassenger()) && isAlive();
    }

    /** Observed: any may (but the wither's and the dragon's own rules, Horizon's). */
    public boolean canChangeDimensions(Level oldLevel, Level newLevel) {
        return true;
    }

    // ---- what it is asked besides

    /** Not modelled: how an entity is saved. */
    @Override
    public net.minecraft.nbt.CompoundTag serializeNBT(net.minecraft.core.HolderLookup.Provider provider) {
        throw unknown("saving an entity");
    }

    @Override
    public void deserializeNBT(net.minecraft.core.HolderLookup.Provider provider, net.minecraft.nbt.CompoundTag nbt) {
        throw unknown("loading an entity");
    }

    /** What the first of the providers registered for its type that has one gives (NeoForge's documentation of capabilities). */
    public final <T, C> T getCapability(net.neoforged.neoforge.capabilities.EntityCapability<T, C> capability, C context) {
        return capability.getCapability(this, context);
    }

    public final <T> T getCapability(net.neoforged.neoforge.capabilities.EntityCapability<T, Void> capability) {
        return capability.getCapability(this, null);
    }

    /** A message for a player alone. */
    @Override
    public void sendSystemMessage(Component component) {}

    /** The stand-in for Entity.RemovalReason. */
    public enum RemovalReason {
        KILLED(true, false),
        DISCARDED(true, false),
        UNLOADED_TO_CHUNK(false, true),
        UNLOADED_WITH_PLAYER(false, false),
        CHANGED_DIMENSION(false, false);

        private final boolean destroy;
        private final boolean save;

        RemovalReason(boolean destroy, boolean save) {
            this.destroy = destroy;
            this.save = save;
        }

        public boolean shouldDestroy() {
            return destroy;
        }

        public boolean shouldSave() {
            return save;
        }
    }

    // ---- what it drops where it is (observed: probe/EntityProbe)

    public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.level.ItemLike item) {
        return spawnAtLocation(item, 0);
    }

    public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.level.ItemLike item, int offsetY) {
        return spawnAtLocation(new net.minecraft.world.item.ItemStack(item), offsetY);
    }

    public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.item.ItemStack stack) {
        return spawnAtLocation(stack, 0.0F);
    }

    /** That much above it, which may be taken after half a second; nothing for an empty stack. */
    public net.minecraft.world.entity.item.ItemEntity spawnAtLocation(net.minecraft.world.item.ItemStack stack, float offsetY) {
        if (stack.isEmpty()) return null;
        net.minecraft.world.entity.item.ItemEntity dropped = new net.minecraft.world.entity.item.ItemEntity(level(), getX(), getY() + offsetY, getZ(), stack);
        dropped.setDefaultPickUpDelay();
        level().addFreshEntity(dropped);
        return dropped;
    }
}
