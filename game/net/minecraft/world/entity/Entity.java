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
    /** A server's player: that their client is to go as they were made to here (HorizonPlayer). */
    public boolean hurtMarked;
    public boolean noPhysics;
    /** Where it was and how it was turned as its tick began (setOldPosAndRot). */
    public double xo;
    public double yo;
    public double zo;
    public double xOld;
    public double yOld;
    public double zOld;
    public float yRotO;
    public float xRotO;
    protected boolean firstTick = true;
    /** Whether no block is put where it is: what lives, for one of the mod's; Horizon's own, by its kind (horizonBlocksBuilding). */
    public boolean blocksBuilding = this instanceof LivingEntity;
    /** What one of the mod's shows its clients; null for one of Horizon's world's, whose data are Horizon's. */
    protected final net.minecraft.network.syncher.SynchedEntityData entityData;
    private boolean isAddedToLevel;

    /** Horizon's number for it, -1 while it isn't in its world; and what Horizon last said of it. */
    private int horizonId = -1;
    private HorizonFacts facts;
    private boolean gone;
    /**
     * Whether it is its Java's alone once it is there: one of a type of the mod's that doesn't live. Horizon has a kind for those (a general entity type), but one stays where it was
     * put and never goes, whatever it is told (observed: EntityRef.teleport_to and discard answer that they did, 2026-12-24). So it holds itself where it is and how it goes, its level's
     * Java ticks it (HorizonEntities.tickAlone) and its client's draws it (HorizonClient.entities): Horizon knows nothing of it.
     */
    private boolean horizonAlone;

    /**
     * One the mod makes, as the game's own constructor (observed, in that order: probe/OwnEntityProbe): what its class shows its clients
     * is defined before its own fields are, then it is put nowhere (0, 0, 0).
     */
    public Entity(EntityType<?> entityType, Level level) {
        this.type = entityType;
        this.level = level;
        this.id = horizonNumbers++;
        this.uuid = Mth.createInsecureUUID(random);
        net.minecraft.network.syncher.SynchedEntityData.Builder data = new net.minecraft.network.syncher.SynchedEntityData.Builder(this);
        defineSynchedData(data);
        this.entityData = data.build();
        setPos(0.0, 0.0, 0.0);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityEvent.EntityConstructing(this));
    }

    /** One of Horizon's world's (HorizonEntities). */
    protected Entity(HorizonFacts facts) {
        this.id = facts.id;
        this.uuid = facts.uuid;
        this.horizonId = facts.id;
        this.facts = facts;
        this.entityData = null;
    }

    /** A player: who they are, and their number, HorizonPlayer's to say. */
    protected Entity() {
        this.id = horizonNumbers++;
        this.entityData = null;
    }

    // ---- what Horizon says of it

    /** Not the game's: Horizon has just said it. */
    void horizonNow(HorizonFacts facts) {
        if (facts != this.facts) facts.after(this.facts);
        this.facts = facts;
        this.gone = false;
        // The mod's own count theirs themselves (ServerLevel.tickNonPassenger).
        if (entityData == null) this.tickCount = facts.ticks(tickCount);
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

    /** Whether Horizon is asked about it: one of its world's, not its Java's alone. */
    private boolean asked() {
        return horizonThere() && !horizonAlone;
    }

    /** Not the game's: whether Horizon knows nothing of it. */
    public boolean horizonAlone() {
        return horizonAlone;
    }

    private String horizonPlace() {
        return position.x + " " + position.y + " " + position.z + " " + yRot + " " + xRot + " " + deltaMovement.x + " " + deltaMovement.y + " " + deltaMovement.z;
    }

    /** Not the game's: into Horizon's world, one of a type of the mod's own (ServerLevel.addFreshEntity): whether it is there. */
    public boolean horizonAddOwn() {
        if (!(this instanceof LivingEntity)) {
            horizonAlone = true;
            horizonJoins(id);
            onAddedToLevel();
            return true;
        }
        String number = HorizonEntities.change(net.minecraft.world.level.HorizonWorld.in(level()) + "addown " + EntityType.getKey(getType()) + " " + uuid.getMostSignificantBits() + " " + uuid.getLeastSignificantBits() + " " + horizonPlace());
        if (number == null) throw new IllegalStateException("no world answers for an entity of the mod's to come");
        if (number.equals("-")) return false;
        horizonComes(Integer.parseInt(number));
        horizonBorn();
        return true;
    }

    /** Not the game's: Horizon's world has one of the mod's, just added or loaded (HorizonEntities.loaded), under that number. */
    void horizonComes(int number) {
        horizonJoins(number);
        onAddedToLevel();
    }

    /** Not the game's: blocksBuilding, and those of the game's that don't live and stand in the way all the same. */
    public boolean horizonBlocksBuilding() {
        return blocksBuilding || asked() && HorizonKinds.blocks(horizonFacts().kind);
    }

    /** Not the game's: it is new there: what Horizon gives those of its kind that its type gives otherwise (LivingEntity). */
    void horizonBorn() {}

    /** Not the game's: Horizon put it there itself since its last tick (a command, a portal). */
    void horizonPut(double x, double y, double z) {
        if (x == position.x && y == position.y && z == position.z) return;
        position = new Vec3(x, y, z);
        box = makeBoundingBox();
    }

    /** Not the game's: Horizon's world has it no more, for that reason: as the level lets one go. */
    void horizonLeaves(RemovalReason reason) {
        gone = true;
        if (removalReason == null) removalReason = reason;
        if (isAddedToLevel) onRemovedFromLevel();
    }

    /** Not the game's: what the mod's Java saves of it (HorizonEntities.saved); Horizon saves the rest: where it is, its name, its health. */
    net.minecraft.nbt.CompoundTag horizonSaved() {
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        addAdditionalSaveData(tag);
        net.minecraft.nbt.CompoundTag attached = serializeAttachments(registryAccess());
        if (attached != null) tag.put("neoforge:attachments", attached);
        return tag;
    }

    /** What it last saved (horizonSavedAnew). */
    private net.minecraft.nbt.CompoundTag horizonLastSaved;

    /** What it saves when it isn't what it saved last; null else. */
    net.minecraft.nbt.CompoundTag horizonSavedAnew() {
        net.minecraft.nbt.CompoundTag now = horizonSaved();
        if (now.equals(horizonLastSaved)) return null;
        horizonLastSaved = now;
        return now.copy();
    }

    /** Not the game's: Horizon's world had it before the mod's Java met it: who it is, where, and what it saved of itself (HorizonEntities.own). */
    void horizonLoaded(HorizonFacts now, net.minecraft.nbt.Tag saved) {
        uuid = now.uuid;
        setPos(now.position.x, now.position.y, now.position.z);
        setYRot(now.yaw());
        setXRot(now.pitch());
        setDeltaMovement(now.motion());
        if (saved instanceof net.minecraft.nbt.CompoundTag tag && !tag.isEmpty()) horizonLoad(tag);
        horizonComes(now.id);
    }

    void horizonLoad(net.minecraft.nbt.CompoundTag tag) {
        if (tag.contains("neoforge:attachments", 10)) deserializeAttachments(registryAccess(), tag.getCompound("neoforge:attachments"));
        readAdditionalSaveData(tag);
    }

    /** Not the game's: what Horizon's questions name it by. */
    public String horizonKey() {
        if (!horizonThere()) throw new UnsupportedOperationException("an entity that isn't in the world is asked of Horizon (horizon-port-neoforge)");
        return Integer.toString(horizonId);
    }

    /** Not the game's: what Horizon says of it this turn; as it last said once it is gone; null for one that isn't in its world. */
    protected HorizonFacts horizonFacts() {
        if (!asked()) return null;
        if (!gone && (facts == null || facts.turn != HorizonEntities.turn())) {
            HorizonFacts now = HorizonEntities.facts(horizonKey());
            if (now == null) horizonGone();
            else horizonNow(now);
        }
        return facts;
    }

    /** Not the game's: the dimension Horizon's world has it in; null when it isn't there, or no world says where. */
    private String horizonDimension() {
        if (!asked()) return null;
        if (facts != null && facts.turn == HorizonEntities.turn()) return facts.dimension;
        // Where no world answers of entities, what was last said.
        HorizonFacts now = HorizonEntities.now(horizonKey());
        if (now != null) horizonNow(now);
        return facts == null ? null : facts.dimension;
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

    /** One of the mod's own keeps what is attached to it (horizonSaved); not yet: the game's. */
    @Override
    protected boolean horizonKeeps() {
        return entityData != null && !EntityType.getKey(getType()).getNamespace().equals("minecraft");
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
        return now == null ? customName != null : now.named();
    }

    @Override
    public Component getCustomName() {
        return customName != null ? customName : hasCustomName() ? getName() : null;
    }

    /** Its name, which the game's own also has say who it is as one points at it and clicks it: not modelled. */
    @Override
    public Component getDisplayName() {
        return getName();
    }

    // ---- where it is

    /** The level it is in: the one the mod's machines are in, for Horizon's. */
    public Level level() {
        if (level != null) return level;
        String in = horizonDimension();
        net.minecraft.world.level.Level there = in == null ? null : net.minecraft.world.level.block.entity.HorizonBridge.level(in);
        return there != null ? there : net.minecraft.world.level.block.entity.HorizonBridge.level();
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
        if (asked()) throw unknown("placing an entity of the world without its box");
        box = getBoundingBox();
        position = new Vec3(x, y, z);
    }

    public final void setPos(Vec3 at) {
        setPos(at.x, at.y, at.z);
    }

    public void setPos(double x, double y, double z) {
        if (asked()) {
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
        if (asked()) {
            told("teleport", x + " " + y + " " + z + " " + yRot + " " + xRot);
            return;
        }
        setPos(x, y, z);
        setYRot(yRot);
        setXRot(xRot);
    }

    /** How it is turned while a screen draws it otherwise than it is (Mekanism's GuiEntityPreview), and the Java's turn that is so in: its client's own copy. */
    private float drawnYaw;
    private int drawnYawIn = -1;

    /** Not the game's: a screen is drawn: what is set of an entity then is its client's alone. */
    static boolean drawing() {
        return net.neoforged.fml.util.thread.HorizonSide.client();
    }

    public float getYRot() {
        if (drawnYawIn == HorizonEntities.era() && drawing()) return drawnYaw;
        HorizonFacts now = horizonFacts();
        return now == null ? yRot : now.yaw();
    }

    /** Observed: one that isn't a number is left out. */
    public void setYRot(float yRot) {
        if (asked() && drawing()) {
            drawnYaw = yRot;
            drawnYawIn = HorizonEntities.era();
        } else if (Float.isFinite(yRot)) turned(yRot, getXRot());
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
        if (asked()) {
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

    /** Where it looks (observed: probe/PlacingProbe, OwnEntityProbe): its own turn, between its last two; what lives, its head's (LivingEntity). One of Horizon's, its last: it tells of no other. */
    public float getViewXRot(float partialTicks) {
        return partialTicks == 1.0F || entityData == null ? getXRot() : Mth.lerp(partialTicks, xRotO, getXRot());
    }

    public float getViewYRot(float partialTick) {
        return partialTick == 1.0F || entityData == null ? getYRot() : Mth.lerp(partialTick, yRotO, getYRot());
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

    /** As it would stand so (observed: a player's; one that lies, whoever it is, but what isn't alive): any other's are where they are however it stands. */
    public final float getEyeHeight(Pose pose) {
        if (this instanceof net.minecraft.world.entity.player.Player) {
            return switch (pose) {
                case SLEEPING -> 0.2F;
                case FALL_FLYING, SWIMMING, SPIN_ATTACK -> 0.4F;
                case CROUCHING -> 1.27F;
                default -> 1.62F;
            };
        }
        return pose == Pose.SLEEPING && this instanceof LivingEntity ? 0.2F : getEyeHeight();
    }

    /** Observed, for one the mod made: 0.85 of its height, where its type doesn't say. */
    protected float horizonEyes() {
        HorizonFacts now = horizonFacts();
        return now == null ? getType().horizonEyes() : now.eyes();
    }

    public double getEyeY() {
        return position().y + getEyeHeight();
    }

    public final Vec3 getEyePosition() {
        return new Vec3(getX(), getEyeY(), getZ());
    }

    /** Between two ticks isn't modelled: at the tick alone. */
    /** Pushed that way by so much, as it is turned: at most 1 long, turned by the game's sine table (Horizon's dragon.rs, `getInputVector`; observed: VirtualsProbe). */
    public void moveRelative(float amount, Vec3 relative) {
        double length = relative.lengthSqr();
        if (length < 1.0E-7) {
            setDeltaMovement(getDeltaMovement().add(Vec3.ZERO));
            return;
        }
        Vec3 way = (length > 1.0 ? relative.normalize() : relative).scale(amount);
        float sin = Mth.sin(getYRot() * (float) (Math.PI / 180)), cos = Mth.cos(getYRot() * (float) (Math.PI / 180));
        setDeltaMovement(getDeltaMovement().add(new Vec3(way.x * cos - way.z * sin, way.y, way.z * cos + way.x * sin)));
    }

    /** What is up for it as it looks. */
    public final Vec3 getUpVector(float partialTicks) {
        return calculateViewVector(getViewXRot(partialTicks) - 90.0F, getViewYRot(partialTicks));
    }

    /** Its server sends its client this. */
    public void lerpMotion(double x, double y, double z) {
        setDeltaMovement(x, y, z);
    }

    public void dismountTo(double x, double y, double z) {
        teleportTo(x, y, z);
    }

    /** Rained on: at its feet or at the top of its box (Horizon's arrows.rs). Opened by NeoForge's access transformer. */
    public boolean isInRain() {
        BlockPos at = blockPosition();
        return level().isRainingAt(at) || level().isRainingAt(BlockPos.containing(at.getX(), getBoundingBox().maxY, at.getZ()));
    }

    /** The steps on a block, as it sounds: a seventh of its loudness or so (0.15). */
    protected void playStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.level.block.SoundType sound = state.getSoundType(level(), pos, this);
        playSound(sound.getStepSound(), sound.getVolume() * 0.15F, sound.getPitch());
    }

    /** The block it stands on: the one that holds it up, else the one just below its feet (Horizon's entities.rs, `on_pos_legacy`, for its 0.2). */
    public BlockPos getOnPos() {
        return getOnPos(1.0E-5F);
    }

    protected BlockPos getOnPos(float yOffset) {
        Vec3 at = position();
        int y = Mth.floor(at.y - (double) yOffset);
        BlockPos holds = horizonHolds();
        if (holds == null) return new BlockPos(Mth.floor(at.x), y, Mth.floor(at.z));
        if (yOffset <= 1.0E-5F) return holds;
        return holds.atY(y);
    }

    /** The nearest of the blocks whose boxes hold it up; null when none does. */
    private BlockPos horizonHolds() {
        if (!onGround()) return null;
        net.minecraft.world.phys.AABB box = getBoundingBox(), under = new net.minecraft.world.phys.AABB(box.minX, box.minY - 1.0E-6, box.minZ, box.maxX, box.minY, box.maxZ);
        BlockPos found = null;
        double nearest = Double.MAX_VALUE;
        for (int x = Mth.floor(under.minX - 1.0E-7); x <= Mth.floor(under.maxX + 1.0E-7); x++) for (int y = Mth.floor(under.minY) - 1; y <= Mth.floor(under.maxY); y++) {
            for (int z = Mth.floor(under.minZ - 1.0E-7); z <= Mth.floor(under.maxZ + 1.0E-7); z++) {
                BlockPos pos = new BlockPos(x, y, z);
                net.minecraft.world.phys.shapes.VoxelShape shape = level().getBlockState(pos).getCollisionShape(level(), pos);
                boolean holds = false;
                for (net.minecraft.world.phys.AABB one : shape.toAabbs()) holds |= one.move(x, y, z).intersects(under);
                double far = holds ? pos.distToCenterSqr(position()) : Double.MAX_VALUE;
                if (holds && (far < nearest || far == nearest && (found == null || found.compareTo(pos) < 0))) {
                    found = pos;
                    nearest = far;
                }
            }
        }
        return found;
    }

    /** What a lightning bolt does to one of no kind of its own (Horizon's entity.rs, `thunderHit`): it burns for 8 seconds, and is hurt. */
    public void thunderHit(net.minecraft.server.level.ServerLevel level, LightningBolt lightning) {
        setRemainingFireTicks(getRemainingFireTicks() + 1);
        if (getRemainingFireTicks() == 0) igniteForSeconds(8.0F);
        hurt(new net.minecraft.world.damagesource.DamageSource(net.minecraft.world.damagesource.HorizonDamageTypes.REGISTRY.getHolderOrThrow(net.minecraft.world.damagesource.DamageTypes.LIGHTNING_BOLT)), lightning.getDamage());
    }

    /** It goes to that level, there, so turned and moving; then what the one who sent it asked for. Horizon's own (`teleport_to_level`): null when it can't. */
    public Entity changeDimension(net.minecraft.world.level.portal.DimensionTransition transition) {
        Vec3 at = transition.pos(), speed = transition.speed();
        if (!asked()) throw unknown("sending elsewhere an entity that isn't in the world");
        if (!told("teleportlevel", transition.newLevel().dimension().location() + " " + at.x + " " + at.y + " " + at.z + " " + transition.yRot() + " " + transition.xRot())) return null;
        setDeltaMovement(speed);
        transition.postDimensionTransition().onTransition(this);
        return this;
    }

    /** How much it may do: none that isn't a player's (HorizonPlayer). */
    protected int getPermissionLevel() {
        return 0;
    }

    public boolean hasPermissions(int level) {
        return getPermissionLevel() >= level;
    }

    /** The name it is given; not in the world yet, it is born with it. */
    public void setCustomName(Component name) {
        customName = name;
        if (asked()) told("setname", name == null ? "" : net.minecraft.network.chat.HorizonText.json(name));
    }

    public void setCustomNameVisible(boolean alwaysRenderNameTag) {
        customNameVisible = alwaysRenderNameTag;
        if (asked()) told("showname", String.valueOf(alwaysRenderNameTag));
    }

    /** The name one that isn't in the world yet was given, and whether it is always shown. */
    protected Component customName;
    protected boolean customNameVisible;

    /** Between where it was as its tick began and where it is (observed: probe/OwnEntityProbe). Of one of Horizon's only where it is is known. */
    public final Vec3 getEyePosition(float partialTicks) {
        if (partialTicks == 1.0F) return getEyePosition();
        if (entityData == null) throw unknown("where an entity's eyes are between two ticks");
        return new Vec3(Mth.lerp((double) partialTicks, xo, getX()), Mth.lerp((double) partialTicks, yo, getY()) + getEyeHeight(), Mth.lerp((double) partialTicks, zo, getZ()));
    }

    public final Vec3 getPosition(float partialTicks) {
        if (partialTicks == 1.0F) return position();
        if (entityData == null) throw unknown("where an entity is between two ticks");
        return new Vec3(Mth.lerp((double) partialTicks, xo, getX()), Mth.lerp((double) partialTicks, yo, getY()), Mth.lerp((double) partialTicks, zo, getZ()));
    }

    /** Where it looks, of a length of 1: from its two angles, through the game's sine table (observed: probe/InventoryProbe.java). */
    public final Vec3 calculateViewVector(float xRot, float yRot) {
        float down = xRot * (float) (Math.PI / 180), round = -yRot * (float) (Math.PI / 180), level = Mth.cos(down);
        return new Vec3(Mth.sin(round) * level, -Mth.sin(down), Mth.cos(round) * level);
    }

    public Vec3 getLookAngle() {
        return calculateViewVector(getXRot(), getYRot());
    }

    /** Observed (probe/OwnEntityProbe): by the two angles above, as its class has them. */
    public final Vec3 getViewVector(float partialTicks) {
        return calculateViewVector(getViewXRot(partialTicks), getViewYRot(partialTicks));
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
        if (asked()) {
            told("motion", deltaMovement.x + " " + deltaMovement.y + " " + deltaMovement.z);
            return;
        }
        this.deltaMovement = deltaMovement;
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
        if (asked()) told("fire", Integer.toString(ticks));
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
        if (!asked()) throw unknown("the air of an entity that isn't in the world");
        told("air", Integer.toString(air));
    }

    public int getMaxAirSupply() {
        HorizonFacts now = horizonFacts();
        return now == null ? 300 : now.mostAir();
    }

    public void resetFallDistance() {
        if (asked()) told("resetfall", "");
    }

    /** Whether what harms by that source harms it: Horizon's own answer; what isn't in the world: observed, fire for what doesn't burn. */
    public boolean isInvulnerableTo(DamageSource source) {
        if (asked()) return HorizonEntities.did("immune " + horizonKey() + " " + source.horizonType());
        return isRemoved() || source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) && fireImmune();
    }

    /** Harmed by that, Horizon's own way: whether it was. One that doesn't live isn't but by its own class (observed: probe/OwnEntityProbe). */
    public boolean hurt(DamageSource source, float amount) {
        if (horizonAlone) return false;
        if (!horizonThere()) throw unknown("harming an entity that isn't in the world");
        return told("hurt", source.horizonType() + " " + Float.floatToRawIntBits(amount) + " " + key(source.getEntity()) + " " + key(source.getDirectEntity()));
    }

    /** Another's key for a question that names two, "-" for none and for one Horizon's world hasn't. */
    static String key(Entity entity) {
        return entity == null || !entity.asked() ? "-" : entity.horizonKey();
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
        if (removalReason == null && asked()) horizonFacts();
        return removalReason != null;
    }

    public RemovalReason getRemovalReason() {
        isRemoved();
        return removalReason;
    }

    /** A player right-clicks it: nothing by itself (a lead tied to it is Horizon's to untie). */
    public net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /** At a point of it, from its feet: nothing by itself. */
    public net.minecraft.world.InteractionResult interactAt(net.minecraft.world.entity.player.Player player, net.minecraft.world.phys.Vec3 vec, net.minecraft.world.InteractionHand hand) {
        return net.minecraft.world.InteractionResult.PASS;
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
        if (asked() && !isRemoved()) {
            if (reason != RemovalReason.DISCARDED) throw unknown("an entity of the world going by " + reason);
            told("discard", "");
            gone = true;
        }
        if (removalReason == null) removalReason = reason;
        if (isAddedToLevel) HorizonEntities.left(horizonId, reason);
    }

    // ---- whom it rides, and who rides it

    private List<Entity> riders(String how) {
        if (!asked()) return List.of();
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
        if (asked()) told("unride", "");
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

    // ---- what the mod's own does of itself (observed: probe/OwnEntityProbe); Horizon's own do it in Horizon

    /** What its class shows its clients, each value once: called as it is made. The game's own data are Horizon's: none is defined here. */
    protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    public net.minecraft.network.syncher.SynchedEntityData getEntityData() {
        return entityData;
    }

    @Override
    public void onSyncedDataUpdated(net.minecraft.network.syncher.EntityDataAccessor<?> dataAccessor) {}

    @Override
    public void onSyncedDataUpdated(List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> newData) {}

    /** What it saves besides what each entity does: nothing of Horizon's own, which it saves itself. */
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {}

    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {}

    /** Where it is as its tick begins. */
    public final void setOldPosAndRot() {
        Vec3 at = position();
        xo = xOld = at.x;
        yo = yOld = at.y;
        zo = zOld = at.z;
        yRotO = getYRot();
        xRotO = getXRot();
    }

    /** A tick of one of the mod's (HorizonEntities.tick): Horizon ticks its own, and the bodies of the mod's that live, itself. */
    public void tick() {
        baseTick();
    }

    /** Fire, and the bottom of the world, for one its own Java moves: what else the game does there (water, portals, frost) isn't modelled. */
    public void baseTick() {
        if (asked()) return;
        if (remainingFireTicks > 0) {
            if (fireImmune()) setRemainingFireTicks(Math.max(remainingFireTicks - 4, 0));
            else setRemainingFireTicks(remainingFireTicks - 1);
        }
        checkBelowWorld();
        firstTick = false;
    }

    /** Observed: more than 64 blocks under the world, it goes. */
    public void checkBelowWorld() {
        if (getY() < level().getMinBuildHeight() - 64) onBelowWorld();
    }

    protected void onBelowWorld() {
        discard();
    }

    public net.minecraft.util.RandomSource getRandom() {
        return random;
    }

    /** How it goes, as a player's client says it does. */
    public Vec3 getKnownMovement() {
        return getDeltaMovement();
    }

    @Override
    public final boolean isAddedToLevel() {
        return isAddedToLevel;
    }

    @Override
    public void onAddedToLevel() {
        isAddedToLevel = true;
    }

    @Override
    public void onRemovedFromLevel() {
        isAddedToLevel = false;
    }

    /** Observed: when it is alive and one may point at it. */
    public boolean canBeHitByProjectile() {
        return isAlive() && isPickable();
    }

    /** Whether one may point at it, and hit it: by its kind for one of Horizon's (HorizonKinds); not one of the mod's, unless it says so. */
    public boolean isPickable() {
        return asked() && !isRemoved() && HorizonKinds.pointed(horizonFacts().kind);
    }

    /** The stack one picks of it: none (observed: SaysProbe), but what it says itself. */
    public net.minecraft.world.item.ItemStack getPickResult() {
        return null;
    }

    public boolean isPushable() {
        return false;
    }

    public boolean isPassengerOfSameVehicle(Entity entity) {
        return getRootVehicle() == entity.getRootVehicle();
    }

    /** Where one holds on to what it rides, from its feet: of a player, by how they are (observed: essais' explore Tools): lying in the air, in the water or asleep, at them. */
    public net.minecraft.world.phys.Vec3 getVehicleAttachmentPoint(Entity entity) {
        if (!(this instanceof net.minecraft.world.entity.player.Player player)) throw net.minecraft.HorizonRefused.of("where " + getType() + " holds on to what it rides");
        return player.isFallFlying() || player.isSleeping() || player.isVisuallySwimming() ? net.minecraft.world.phys.Vec3.ZERO : new net.minecraft.world.phys.Vec3(0.0, 0.6, 0.0);
    }
}
