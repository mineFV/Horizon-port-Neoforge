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
    private int id;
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
        HorizonEntities.away(this, false);
        // One that was dead has lain there its second.
        if (removalReason == null) removalReason = this instanceof LivingEntity living && living.horizonDied() ? RemovalReason.KILLED : RemovalReason.DISCARDED;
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

    /** Whether its Java moves it, its body in Horizon's world following (horizonFollow): a living one of the mod's own. */
    private boolean moved;

    /** Not the game's: from now on its Java says where it is and how it goes. */
    final void horizonMoves() {
        moved = true;
    }

    /** Whether it is a client's own copy of one of the mod's that live (HorizonCopies): Horizon shows where it is, its server's Java what it is; it asks no more and changes nothing there. */
    private boolean copy;
    /** Where its head is turned, as Horizon shows it; and what was last told of how it looks. */
    private float shownHead;
    net.minecraft.nbt.CompoundTag horizonLooked;

    /** Not the game's. */
    public final boolean horizonCopy() {
        return copy;
    }

    /** Not the game's: from now on it is a client's copy of the one Horizon shows there. */
    final void horizonCopies(HorizonFacts shown, float head) {
        copy = moved = true;
        horizonId = id = shown.id;
        uuid = shown.uuid;
        horizonShown(shown, head);
        horizonPlaces();
        setOldPosAndRot();
        horizonTurnedBefore();
    }

    /** Not the game's: what Horizon shows of it this tick. */
    final void horizonShown(HorizonFacts shown, float head) {
        facts = shown;
        shownHead = head;
    }

    /** Not the game's: it goes where Horizon shows it, in the middle of its tick, as a client's goes to where its server has it. */
    final void horizonPlaces() {
        position = facts.position;
        box = makeBoundingBox();
        stands = facts.is('G');
        deltaMovement = facts.motion();
        setYRot(facts.yaw());
        setXRot(facts.pitch());
        setYHeadRot(shownHead);
    }

    /** A client's own is in its level no more. */
    public void onClientRemoval() {}

    /** What lives has a head and a body of its own (LivingEntity). */
    void horizonTurnedBefore() {}

    /** Not the game's: what its clients are told of how it looks, besides its data: its number, its pose. */
    net.minecraft.nbt.CompoundTag horizonLook() {
        net.minecraft.nbt.CompoundTag look = new net.minecraft.nbt.CompoundTag();
        look.putInt("id", id);
        look.putString("pose", getPose().name());
        if (frozen > 0) look.putInt("frozen", frozen);
        return look;
    }

    void horizonLooks(net.minecraft.nbt.CompoundTag look) {
        id = look.getInt("id");
        setPose(Pose.valueOf(look.getString("pose")));
        frozen = look.getInt("frozen");
    }

    /** Not the game's: whether its Java moves it. */
    public final boolean horizonMoved() {
        return moved;
    }

    /** What Horizon says of where it is and how it goes: null for one its Java moves. */
    private HorizonFacts placed() {
        return moved ? null : horizonFacts();
    }

    /** Whether Horizon is asked where it is, and moves it. */
    private boolean follows() {
        return asked() && !moved;
    }

    /** Where its body was last put, how it went, and what was said of it (horizonFollow). */
    private Vec3 bodyAt;
    private Vec3 bodyGoes = Vec3.ZERO;
    private String bodyTold = "";

    /** Not the game's: what its body was just done is its own at once. */
    final void horizonTakes() {
        if (!moved || !asked()) return;
        HorizonFacts now = HorizonEntities.facts(horizonKey());
        if (now == null) return;
        horizonNow(now);
        horizonBody(now);
    }

    /** Not the game's: before its tick, what became of its body in Horizon's world: put elsewhere (a command, a vehicle), pushed (a blow, others, a current). */
    void horizonBody(HorizonFacts now) {
        if (bodyAt == null || !bodyAt.equals(now.position)) {
            position = now.position;
            box = makeBoundingBox();
            bodyAt = now.position;
            bodyTold = "";
        }
        // It has the velocity it was given, less what is too small to move it, but for what pushed it meanwhile: a blow halves what it had, others add to it.
        Vec3 goes = now.motion();
        double x = pushed(goes.x, bodyGoes.x, deltaMovement.x), y = pushed(goes.y, bodyGoes.y, deltaMovement.y), z = pushed(goes.z, bodyGoes.z, deltaMovement.z);
        if (x != deltaMovement.x || y != deltaMovement.y || z != deltaMovement.z) deltaMovement = new Vec3(x, y, z);
    }

    private static double pushed(double now, double told, double own) {
        return now == told || now == 0.0 && Math.abs(told) < 0.003 ? own : now;
    }

    /** Not the game's: after its tick, its body goes where it went and turns as it turned ("follow"). One that rides is where what it rides puts it. */
    void horizonFollow() {
        HorizonEntities.away(this, false);
        if (!moved || isRemoved()) return;
        tellsSize();
        if (isPassenger()) return;
        String now = position.x + " " + position.y + " " + position.z + " " + yRot + " " + xRot + " " + getYHeadRot() + " " + stands + " " + deltaMovement.x + " " + deltaMovement.y + " " + deltaMovement.z;
        if (now.equals(bodyTold)) return;
        bodyTold = now;
        bodyAt = position;
        bodyGoes = deltaMovement;
        told("follow", now);
    }

    /** How large its body was last told to be ("size"): its type's until then. */
    private String bodySize = "";

    private void tellsSize() {
        String now = getBbWidth() + " " + getBbHeight() + " " + getEyeHeight();
        if (now.equals(bodySize)) return;
        EntityDimensions first = getType().getDimensions();
        if (!bodySize.isEmpty() || !now.equals(first.width() + " " + first.height() + " " + first.eyeHeight())) told("size", now);
        bodySize = now;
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
        if (moved) return;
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
        if (copy) return facts;
        if (!asked()) return null;
        if (!gone && (facts == null || facts.turn != HorizonEntities.turn())) {
            String says = net.minecraft.world.level.HorizonAsk.ask("entity " + horizonKey());
            // In the middle of a blow no world can be asked: as it was last said.
            if (says == null && facts != null) return facts;
            HorizonFacts now = says == null ? HorizonEntities.facts(horizonKey()) : HorizonFacts.of(says);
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
        // A client's copy changes nothing there.
        if (copy) return false;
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
        HorizonFacts now = placed();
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
        if (follows()) throw unknown("placing an entity of the world without its box");
        box = getBoundingBox();
        position = new Vec3(x, y, z);
        if (moved && asked()) HorizonEntities.away(this, true);
    }

    public final void setPos(Vec3 at) {
        setPos(at.x, at.y, at.z);
    }

    public void setPos(double x, double y, double z) {
        if (follows()) {
            told("teleport", x + " " + y + " " + z);
            return;
        }
        position = new Vec3(x, y, z);
        box = makeBoundingBox();
        if (moved && asked()) HorizonEntities.away(this, true);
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
        if (follows()) {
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
        HorizonFacts now = placed();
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
        HorizonFacts now = placed();
        return now == null ? xRot : now.pitch();
    }

    public void setXRot(float xRot) {
        if (Float.isFinite(xRot)) turned(getYRot(), xRot);
    }

    protected void setRot(float yRot, float xRot) {
        turned(yRot % 360.0F, xRot % 360.0F);
    }

    private void turned(float yaw, float pitch) {
        if (follows()) {
            told("turn", yaw + " " + pitch);
            return;
        }
        this.yRot = yaw;
        this.xRot = pitch;
    }

    /** How it is turned as it is drawn. */
    public float getVisualRotationYInDegrees() {
        return getYRot();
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
        HorizonFacts now = placed();
        if (now != null) return now.box;
        if (box == null) box = makeBoundingBox();
        return box;
    }

    /** Its type's size about where it is (observed: a half of its width, a float's, each way). */
    protected AABB makeBoundingBox() {
        return size().makeBoundingBox(position);
    }

    /** How large it is as it stands (refreshDimensions). */
    private EntityDimensions dimensions;

    private EntityDimensions size() {
        if (dimensions == null) dimensions = getType().getDimensions();
        return dimensions;
    }

    /** How large it is as it would stand so: its type's, unless its class says. */
    public EntityDimensions getDimensions(Pose pose) {
        return getType().getDimensions();
    }

    /** Its size is taken anew: its box about its feet; one that grew is where it was, or as near as it fits. */
    public void refreshDimensions() {
        EntityDimensions was = size();
        dimensions = getDimensions(getPose());
        reapplyPosition();
        boolean small = dimensions.width() <= 4.0F && dimensions.height() <= 4.0F, grew = dimensions.width() > was.width() || dimensions.height() > was.height();
        if (!follows() && !level().isClientSide && !firstTick && !noPhysics && small && grew && !(this instanceof net.minecraft.world.entity.player.Player)) fudgePositionAfterSizeChange(was);
    }

    /** It is moved to where it fits, the nearest to where its middle was: as high as it is now, or as it was. Whether there is such a place. */
    public boolean fudgePositionAfterSizeChange(EntityDimensions oldDimensions) {
        EntityDimensions now = getDimensions(getPose());
        Vec3 middle = position().add(0.0, oldDimensions.height() / 2.0, 0.0);
        double wider = Math.max(0.0F, now.width() - oldDimensions.width()) + 1.0E-6, higher = Math.max(0.0F, now.height() - oldDimensions.height()) + 1.0E-6;
        java.util.Optional<Vec3> free = level().findFreePosition(this, net.minecraft.world.phys.shapes.Shapes.create(AABB.ofSize(middle, wider, higher, wider)), middle, now.width(), now.height(), now.width());
        if (free.isPresent()) {
            setPos(free.get().add(0.0, -now.height() / 2.0, 0.0));
            return true;
        }
        if (now.width() > oldDimensions.width() && now.height() > oldDimensions.height()) {
            free = level().findFreePosition(this, net.minecraft.world.phys.shapes.Shapes.create(AABB.ofSize(middle, wider, 1.0E-6, wider)), middle, now.width(), oldDimensions.height(), now.width());
            if (free.isPresent()) {
                setPos(free.get().add(0.0, -oldDimensions.height() / 2.0 + 1.0E-6, 0.0));
                return true;
            }
        }
        return false;
    }

    /** One of the mod's own is as it is told to be; one of Horizon's as it lies, glides, swims or crouches there. */
    public Pose getPose() {
        if (asked() && !moved) {
            HorizonFacts now = horizonFacts();
            return now == null ? Pose.STANDING : now.is('Z') ? Pose.SLEEPING : now.is('H') ? Pose.FALL_FLYING : now.is('w') ? Pose.SWIMMING : now.is('C') ? Pose.CROUCHING : Pose.STANDING;
        }
        return pose;
    }

    private Pose pose = Pose.STANDING;

    public void setPose(Pose pose) {
        if (asked() && !moved) throw unknown("the pose given to one of Horizon's own");
        if (pose == this.pose) return;
        this.pose = pose;
        refreshDimensions();
    }

    public boolean hasPose(Pose pose) {
        return getPose() == pose;
    }

    public final EntityAttachments getAttachments() {
        return size().attachments();
    }

    public final float getBbWidth() {
        HorizonFacts now = placed();
        return now == null ? size().width() : (float) (now.box.maxX - now.box.minX);
    }

    public final float getBbHeight() {
        HorizonFacts now = placed();
        return now == null ? size().height() : (float) (now.box.maxY - now.box.minY);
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
        if (!follows()) return getDimensions(pose).eyeHeight();
        return pose == Pose.SLEEPING && this instanceof LivingEntity ? 0.2F : getEyeHeight();
    }

    /** Observed, for one the mod made: 0.85 of its height, where its type doesn't say. */
    protected float horizonEyes() {
        HorizonFacts now = placed();
        return now == null ? size().eyeHeight() : now.eyes();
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

    /** What holds one up that its Java moves, looked for as it comes to stand; null when nothing does. */
    private BlockPos holds;
    private boolean onNothing;

    private BlockPos horizonHolds() {
        if (!onGround()) return null;
        return follows() ? holding(getBoundingBox()) : holds;
    }

    /** Where nothing does, what does where it came from: once, as it goes over an edge (Horizon's mobs/living.rs, `supporting_block`). */
    private void holds(boolean onGround, Vec3 movement) {
        if (!onGround) {
            onNothing = false;
            holds = null;
            return;
        }
        net.minecraft.world.phys.AABB box = getBoundingBox();
        BlockPos under = holding(box);
        holds = under != null || onNothing || movement == null ? under : holding(box.move(-movement.x, 0.0, -movement.z));
        onNothing = under == null;
    }

    /** The nearest of the blocks whose boxes hold that up; null when none does. */
    private BlockPos holding(net.minecraft.world.phys.AABB box) {
        net.minecraft.world.phys.AABB under = new net.minecraft.world.phys.AABB(box.minX, box.minY - 1.0E-6, box.minZ, box.maxX, box.minY, box.maxZ);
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

    // ---- how one of the mod's own is moved (Horizon's entity_move.rs; compared: probe/MoveProbe); one of Horizon's world's, by Horizon

    private boolean stands;
    private boolean bumpsAside, bumpsUp, bumpsDown;

    public final boolean horizonField_horizontalCollision() {
        return follows() ? number("horizontalcollision", 0) != 0 : bumpsAside;
    }

    public final void horizonPut_horizontalCollision(boolean is) {
        bumpsAside = is;
    }

    public final boolean horizonField_verticalCollision() {
        return follows() ? number("verticalcollision", 0) != 0 : bumpsUp;
    }

    public final void horizonPut_verticalCollision(boolean is) {
        bumpsUp = is;
    }

    public final boolean horizonField_verticalCollisionBelow() {
        return follows() ? onGround() : bumpsDown;
    }

    public final void horizonPut_verticalCollisionBelow(boolean is) {
        bumpsDown = is;
    }

    public void setOnGround(boolean onGround) {
        setOnGroundWithMovement(onGround, null);
    }

    public void setOnGroundWithMovement(boolean onGround, Vec3 movement) {
        stands = onGround;
        if (!follows()) holds(onGround, movement);
    }

    /** How high a step it goes up by itself. */
    public float maxUpStep() {
        return 0.0F;
    }

    public void move(MoverType type, Vec3 pos) {
        if (follows()) {
            if (type != MoverType.SELF) throw unknown("moving " + getType() + " by " + type);
            told("moveself", pos.x + " " + pos.y + " " + pos.z);
            return;
        }
        if (noPhysics) {
            setPos(getX() + pos.x, getY() + pos.y, getZ() + pos.z);
            return;
        }
        // What it is stuck in slows this move, and stops it.
        if (stuckSpeedMultiplier.lengthSqr() > 1.0E-7) {
            pos = pos.multiply(stuckSpeedMultiplier);
            stuckSpeedMultiplier = Vec3.ZERO;
            setDeltaMovement(Vec3.ZERO);
        }
        Vec3 way = maybeBackOffFromEdge(pos, type);
        Vec3 goes = HorizonMoves.collide(this, way, maxUpStep(), stands);
        if (goes.lengthSqr() > 1.0E-7) setPos(getX() + goes.x, getY() + goes.y, getZ() + goes.z);
        boolean x = !Mth.equal(way.x, goes.x), z = !Mth.equal(way.z, goes.z);
        bumpsAside = x || z;
        bumpsUp = way.y != goes.y;
        bumpsDown = bumpsUp && way.y < 0.0;
        setOnGroundWithMovement(bumpsDown, goes);
        BlockPos on = getOnPosLegacy();
        net.minecraft.world.level.block.state.BlockState state = level().getBlockState(on);
        checkFallDamage(goes.y, stands, state, on);
        if (isRemoved()) return;
        if (bumpsAside) {
            Vec3 speed = getDeltaMovement();
            setDeltaMovement(x ? 0.0 : speed.x, speed.y, z ? 0.0 : speed.z);
        }
        net.minecraft.world.level.block.Block block = state.getBlock();
        if (way.y != goes.y) block.updateEntityAfterFallOn(level(), this);
        if (stands) block.stepOn(level(), on, state, this);
        steps(goes);
        tryCheckInsideBlocks();
        float slows = getBlockSpeedFactor();
        setDeltaMovement(getDeltaMovement().multiply(slows, 1.0, slows));
    }

    // ---- what is heard of its way (after Horizon's mobs/living.rs, `movement_emission`, and motion.rs; compared: probe/MoveProbe)

    public float walkDist;
    public float walkDistO;
    public float moveDist;
    public float flyDist;
    private float nextStep = 1.0F;
    private float chimes;
    private int chimed;

    private void steps(Vec3 goes) {
        MovementEmission heard = getMovementEmission();
        if (!heard.emitsAnything() || isPassenger()) return;
        BlockPos on = getOnPos(), under = getOnPosLegacy();
        net.minecraft.world.level.block.state.BlockState state = level().getBlockState(on), below = level().getBlockState(under);
        boolean climbs = state.is(net.minecraft.tags.BlockTags.CLIMBABLE) || state.is(net.minecraft.world.level.block.Blocks.POWDER_SNOW);
        double flat = goes.horizontalDistance(), all = goes.length();
        walkDist += (float) flat * 0.6F;
        moveDist += (float) (climbs ? all : flat) * 0.6F;
        flyDist += (float) all * 0.6F;
        if (state.isAir()) {
            processFlappingMovement();
            return;
        }
        if (moveDist <= nextStep) return;
        if ((stands || climbs) && !isSwimming() && !below.isAir()) {
            if (heard.emitsSounds()) walkingStepSound(under, below);
            if (heard.emitsEvents()) level().gameEvent(net.minecraft.world.level.gameevent.GameEvent.STEP, position(), new net.minecraft.world.level.gameevent.GameEvent.Context(this, under.equals(on) ? below : state));
            nextStep = nextStep();
        } else if (isInWater()) {
            nextStep = nextStep();
            if (heard.emitsSounds()) waterSwimSound();
            if (heard.emitsEvents()) gameEvent(net.minecraft.world.level.gameevent.GameEvent.SWIM);
        }
    }

    protected float nextStep() {
        return (int) moveDist + 1;
    }

    private void walkingStepSound(BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        playStepSound(pos, state);
        if (!state.is(net.minecraft.tags.BlockTags.CRYSTAL_SOUND_BLOCKS) || tickCount < chimed + 20) return;
        chimes = Math.min(1.0F, chimes * (float) Math.pow(0.997, tickCount - chimed) + 0.07F);
        playSound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, 0.1F + chimes * 1.2F, 0.5F + chimes * random.nextFloat() * 1.2F);
        chimed = tickCount;
    }

    protected void processFlappingMovement() {
        if (!isFlapping()) return;
        onFlap();
        if (getMovementEmission().emitsEvents()) gameEvent(net.minecraft.world.level.gameevent.GameEvent.FLAP);
    }

    protected boolean isFlapping() {
        return false;
    }

    protected void onFlap() {}

    protected void waterSwimSound() {
        Entity who = getControllingPassenger() != null ? getControllingPassenger() : this;
        Vec3 goes = who.getDeltaMovement();
        playSwimSound(Math.min(1.0F, (float) Math.sqrt(goes.x * goes.x * 0.2F + goes.y * goes.y + goes.z * goes.z * 0.2F) * (who == this ? 0.35F : 0.4F)));
    }

    protected void playSwimSound(float volume) {
        playSound(getSwimSound(), volume, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.4F);
    }

    protected net.minecraft.sounds.SoundEvent getSwimSound() {
        return net.minecraft.sounds.SoundEvents.GENERIC_SWIM;
    }

    protected net.minecraft.sounds.SoundEvent getSwimSplashSound() {
        return net.minecraft.sounds.SoundEvents.GENERIC_SPLASH;
    }

    protected net.minecraft.sounds.SoundEvent getSwimHighSpeedSplashSound() {
        return net.minecraft.sounds.SoundEvents.GENERIC_SPLASH;
    }

    /** It comes into the water (after Horizon's horizon-world/water_splash.rs). */
    protected void doWaterSplashEffect() {
        Entity who = getControllingPassenger() != null ? getControllingPassenger() : this;
        Vec3 goes = who.getDeltaMovement();
        float loud = Math.min(1.0F, (float) Math.sqrt(goes.x * goes.x * 0.2F + goes.y * goes.y + goes.z * goes.z * 0.2F) * (who == this ? 0.2F : 0.9F));
        playSound(loud < 0.25F ? getSwimSplashSound() : getSwimHighSpeedSplashSound(), loud, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.4F);
        float over = Mth.floor(getY()) + 1.0F;
        for (int kind = 0; kind < 2; kind++) for (int i = 0; i < 1.0F + getBbWidth() * 20.0F; i++) {
            double x = (random.nextDouble() * 2.0 - 1.0) * getBbWidth(), z = (random.nextDouble() * 2.0 - 1.0) * getBbWidth();
            if (kind == 0) level().addParticle(net.minecraft.core.particles.ParticleTypes.BUBBLE, getX() + x, over, getZ() + z, goes.x, goes.y - random.nextDouble() * 0.2F, goes.z);
            else level().addParticle(net.minecraft.core.particles.ParticleTypes.SPLASH, getX() + x, over, getZ() + z, goes.x, goes.y, goes.z);
        }
        gameEvent(net.minecraft.world.level.gameevent.GameEvent.SPLASH);
    }

    protected Vec3 maybeBackOffFromEdge(Vec3 vec, MoverType mover) {
        return vec;
    }

    public BlockPos getOnPosLegacy() {
        return getOnPos(0.2F);
    }

    protected float getBlockSpeedFactor() {
        net.minecraft.world.level.block.state.BlockState in = level().getBlockState(blockPosition());
        float here = in.getBlock().getSpeedFactor();
        return here == 1.0F ? level().getBlockState(getOnPos(0.500001F)).getBlock().getSpeedFactor() : here;
    }

    protected void checkFallDamage(double y, boolean onGround, net.minecraft.world.level.block.state.BlockState state, BlockPos pos) {
        if (onGround) {
            if (fell > 0.0F) state.getBlock().fallOn(level(), state, pos, this, fell);
            resetFallDistance();
        } else if (y < 0.0) fell -= (float) y;
    }

    public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
        return false;
    }

    protected void tryCheckInsideBlocks() {
        checkInsideBlocks();
    }

    /** Each block it is in is told so. */
    protected void checkInsideBlocks() {
        net.minecraft.world.phys.AABB box = getBoundingBox();
        BlockPos from = BlockPos.containing(box.minX + 1.0E-7, box.minY + 1.0E-7, box.minZ + 1.0E-7), to = BlockPos.containing(box.maxX - 1.0E-7, box.maxY - 1.0E-7, box.maxZ - 1.0E-7);
        for (int x = from.getX(); x <= to.getX(); x++) for (int y = from.getY(); y <= to.getY(); y++) for (int z = from.getZ(); z <= to.getZ(); z++) {
            if (!isAlive()) return;
            BlockPos pos = new BlockPos(x, y, z);
            net.minecraft.world.level.block.state.BlockState state = level().getBlockState(pos);
            if (state.isAir()) continue;
            state.entityInside(level(), pos, this);
            onInsideBlock(state);
        }
    }

    protected void onInsideBlock(net.minecraft.world.level.block.state.BlockState state) {}

    protected Vec3 stuckSpeedMultiplier = Vec3.ZERO;

    /** What holds it slows its next move, and it forgets its fall: of one Horizon moves, Horizon's to do ("stuck"). */
    public void makeStuckInBlock(net.minecraft.world.level.block.state.BlockState state, Vec3 motionMultiplier) {
        if (follows()) {
            told("stuck", motionMultiplier.x + " " + motionMultiplier.y + " " + motionMultiplier.z);
            return;
        }
        resetFallDistance();
        stuckSpeedMultiplier = motionMultiplier;
    }

    public void setIsInPowderSnow(boolean isInPowderSnow) {
        this.isInPowderSnow = isInPowderSnow;
    }

    /** A bubble column carries it: over its top, and inside. */
    public void onAboveBubbleCol(boolean downwards) {
        Vec3 goes = getDeltaMovement();
        setDeltaMovement(goes.x, downwards ? Math.max(-0.9, goes.y - 0.03) : Math.min(1.8, goes.y + 0.1), goes.z);
    }

    public void onInsideBubbleColumn(boolean downwards) {
        Vec3 goes = getDeltaMovement();
        setDeltaMovement(goes.x, downwards ? Math.max(-0.3, goes.y - 0.03) : Math.min(0.7, goes.y + 0.06), goes.z);
        resetFallDistance();
    }

    /** Whether it may change what is there: anyone may, but what one threw, which may as its owner may (Projectile). */
    public boolean mayInteract(net.minecraft.world.level.Level level, BlockPos pos) {
        return true;
    }

    // ---- the frost it takes

    private int frozen;

    /** One its Java moves counts it as its body in Horizon's world does, which is harmed and slowed by it. */
    public int getTicksFrozen() {
        if (!asked() || moved) return frozen;
        String said = net.minecraft.world.level.HorizonAsk.ask("number " + horizonKey() + " frozen");
        return said == null || said.equals("-") ? 0 : Integer.parseInt(said);
    }

    public void setTicksFrozen(int ticksFrozen) {
        frozen = ticksFrozen;
        if (asked() && !copy) told("setnumber", "frozen " + ticksFrozen);
    }

    /** A tick of its own in the frost, or out of it. */
    final void horizonFreezes() {
        frozen = isInPowderSnow && canFreeze() ? Math.min(getTicksRequiredToFreeze(), frozen + 1) : Math.max(0, frozen - 2);
    }

    public int getTicksRequiredToFreeze() {
        return 140;
    }

    public float getPercentFrozen() {
        return (float) Math.min(getTicksFrozen(), getTicksRequiredToFreeze()) / (float) getTicksRequiredToFreeze();
    }

    public boolean isFullyFrozen() {
        return getTicksFrozen() >= getTicksRequiredToFreeze();
    }

    public boolean isFreezing() {
        return getTicksFrozen() > 0;
    }

    public boolean canFreeze() {
        return !getType().is(net.minecraft.tags.EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES);
    }

    /** What teams see of each other isn't known. */
    public boolean isInvisibleTo(net.minecraft.world.entity.player.Player player) {
        return !player.isSpectator() && isInvisible();
    }

    public boolean isSuppressingBounce() {
        return isShiftKeyDown();
    }

    public boolean isSteppingCarefully() {
        return isShiftKeyDown();
    }

    /** Whether it is in powder snow this tick, and was the one before: known of one of the mod's own, which its Java moves. */
    public boolean isInPowderSnow;
    public boolean wasInPowderSnow;

    // ---- somewhere in it, by chance

    public double getRandomX(double scale) {
        return getX((2.0 * random.nextDouble() - 1.0) * scale);
    }

    public double getRandomY() {
        return getY(random.nextDouble());
    }

    public double getRandomZ(double scale) {
        return getZ((2.0 * random.nextDouble() - 1.0) * scale);
    }

    public final boolean hasControllingPassenger() {
        return getControllingPassenger() != null;
    }

    public boolean isInWaterOrBubble() {
        return isInWater() || level().getBlockState(blockPosition()).is(net.minecraft.world.level.block.Blocks.BUBBLE_COLUMN);
    }

    /** What it strikes with: nothing, unless its class says. */
    public net.minecraft.world.item.ItemStack getWeaponItem() {
        return null;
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

    /** Where it is lit: its eyes. */
    public net.minecraft.world.phys.Vec3 getLightProbePosition(float partialTicks) {
        return getEyePosition(partialTicks);
    }

    /** Whether its name shows from afar, not to who looks at it alone. */
    public boolean isCustomNameVisible() {
        return asked() ? "true".equals(net.minecraft.world.level.HorizonAsk.ask("nameshown " + horizonKey())) : customNameVisible;
    }

    public boolean shouldShowName() {
        return isCustomNameVisible();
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
        HorizonFacts now = placed();
        return now == null ? deltaMovement : now.motion();
    }

    public void setDeltaMovement(Vec3 deltaMovement) {
        if (follows()) {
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
        return asked() ? moved ? told.indexOf('R') >= 0 : says('R', false) : told.indexOf('R') >= 0;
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

    /** How deep one that its Java moves is in each fluid, looked at as its tick begins and as it falls into one; null for any other. */
    private java.util.Map<net.minecraft.world.level.material.Fluid, Double> deep;

    private java.util.Map<net.minecraft.world.level.material.Fluid, Double> fluids() {
        java.util.Map<net.minecraft.world.level.material.Fluid, Double> all = new java.util.HashMap<>();
        String said = asked() ? net.minecraft.world.level.HorizonWorld.fluidsIn(level(), getBoundingBox().deflate(0.001)) : null;
        if (said != null) for (String one : said.split(";")) {
            int space = one.indexOf(' ');
            if (space >= 0) all.put(net.minecraft.core.registries.BuiltInRegistries.FLUID.get(net.minecraft.resources.ResourceLocation.parse(one.substring(0, space))), Double.parseDouble(one.substring(space + 1)));
        }
        return all;
    }

    public boolean isInWater() {
        return deep != null ? getFluidHeight(net.minecraft.tags.FluidTags.WATER) > 0.0 : says('W', false);
    }

    public boolean isInLava() {
        return deep != null ? !firstTick && getFluidHeight(net.minecraft.tags.FluidTags.LAVA) > 0.0 : says('V', false);
    }

    public boolean isInLiquid() {
        return isInWater() || isInLava();
    }

    /** How deep in it its feet are. */
    public double getFluidHeight(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> fluidTag) {
        for (java.util.Map.Entry<net.minecraft.world.level.material.Fluid, Double> e : (deep != null ? deep : fluids()).entrySet()) if (e.getKey().is(fluidTag)) return e.getValue();
        return 0.0;
    }

    public double getFluidJumpThreshold() {
        return getEyeHeight() < 0.4 ? 0.0 : 0.4;
    }

    /** Whether it would meet nothing there, block or fluid. */
    public boolean isFree(double x, double y, double z) {
        AABB there = getBoundingBox().move(x, y, z);
        return level().noCollision(this, there) && !horizonLiquid(there);
    }

    private boolean horizonLiquid(AABB box) {
        for (BlockPos pos : BlockPos.betweenClosed(Mth.floor(box.minX), Mth.floor(box.minY), Mth.floor(box.minZ), Mth.ceil(box.maxX) - 1, Mth.ceil(box.maxY) - 1, Mth.ceil(box.maxZ) - 1)) {
            if (!level().getBlockState(pos).getFluidState().isEmpty()) return true;
        }
        return false;
    }

    public BlockPos getBlockPosBelowThatAffectsMyMovement() {
        return getOnPos(0.500001F);
    }

    /** The block its feet are in. */
    public net.minecraft.world.level.block.state.BlockState getInBlockState() {
        return level().getBlockState(blockPosition());
    }

    protected float getBlockJumpFactor() {
        float here = level().getBlockState(blockPosition()).getBlock().getJumpFactor();
        return here == 1.0F ? level().getBlockState(getBlockPosBelowThatAffectsMyMovement()).getBlock().getJumpFactor() : here;
    }

    public void setSprinting(boolean sprinting) {
        tells('R', "sprinting", sprinting);
    }

    /** Whether this side moves it: a player that steers it does so in their own game. */
    public boolean isControlledByLocalInstance() {
        return isEffectiveAi();
    }

    public boolean isEffectiveAi() {
        return !level().isClientSide;
    }

    public boolean onGround() {
        return follows() ? says('G', false) : stands;
    }

    /** What one of the mod's own was told of itself, as Horizon's letters say it (HorizonFacts.is). */
    private String told = "";

    /** One of its own flags told ("flag key which on" to Horizon, for one of its world's). */
    private void tells(char which, String named, boolean on) {
        if (asked()) told("flag", named + " " + on);
        else told = on ? told.indexOf(which) >= 0 ? told : told + which : told.replace(String.valueOf(which), "");
    }

    private boolean hears(char which) {
        return asked() ? says(which, false) : told.indexOf(which) >= 0;
    }

    public boolean isNoGravity() {
        return moved ? told.indexOf('N') >= 0 : hears('N');
    }

    public void setNoGravity(boolean noGravity) {
        if (moved) told = noGravity ? told.indexOf('N') >= 0 ? told : told + 'N' : told.replace("N", "");
        else tells('N', "nogravity", noGravity);
    }

    /** How much it falls more each tick: one of its own class says. */
    protected double getDefaultGravity() {
        return 0.0;
    }

    public final double getGravity() {
        return isNoGravity() ? 0.0 : getDefaultGravity();
    }

    protected void applyGravity() {
        double falls = getGravity();
        if (falls != 0.0) setDeltaMovement(getDeltaMovement().add(0.0, -falls, 0.0));
    }

    public boolean isInvulnerable() {
        return hears('U');
    }

    public void setInvulnerable(boolean invulnerable) {
        tells('U', "invulnerable", invulnerable);
    }

    /** One its Java moves is heard through it alone, its body there silent. */
    public boolean isSilent() {
        return moved ? told.indexOf('Q') >= 0 : hears('Q');
    }

    public void setSilent(boolean silent) {
        if (moved) told = silent ? told.indexOf('Q') >= 0 ? told : told + 'Q' : told.replace("Q", "");
        else tells('Q', "silent", silent);
    }

    public boolean isInvisible() {
        return hears('Y');
    }

    public void setInvisible(boolean invisible) {
        tells('Y', "invisible", invisible);
    }

    /** Horizon's harms one that glows by a potion as by its own mark: this one's mark alone. */
    public final boolean hasGlowingTag() {
        return hears('g');
    }

    public final void setGlowingTag(boolean glowing) {
        tells('g', "glowing", glowing);
    }

    public boolean isCurrentlyGlowing() {
        return hasGlowingTag();
    }

    /** A number of Horizon's of it ("number key which"); of one of the mod's own, what it was told. */
    private double number(String which, double own) {
        if (!asked() || moved && which.equals("falldistance")) return own;
        String said = net.minecraft.world.level.HorizonAsk.ask("number " + horizonKey() + " " + which);
        if (said == null) throw unknown("the " + which + " of " + getType());
        return Double.parseDouble(said);
    }

    private float fell;
    private int unharmed;

    public final float horizonField_fallDistance() {
        return (float) number("falldistance", fell);
    }

    public final void horizonPut_fallDistance(float fallDistance) {
        if (follows()) told("setnumber", "falldistance " + fallDistance);
        else fell = fallDistance;
    }

    public final int horizonField_invulnerableTime() {
        return (int) number("invulnerabletime", unharmed);
    }

    public final void horizonPut_invulnerableTime(int invulnerableTime) {
        if (asked()) told("setnumber", "invulnerabletime " + invulnerableTime);
        else unharmed = invulnerableTime;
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
        if (follows()) told("resetfall", "");
        else fell = 0.0F;
    }

    public net.minecraft.world.damagesource.DamageSources damageSources() {
        return level().damageSources();
    }

    /** What it holds in a place of its own: nothing, unless its class says. */
    public SlotAccess getSlot(int slot) {
        return SlotAccess.NULL;
    }

    /** A player is in it, each tick: nothing, unless its class says. */
    public void playerTouch(net.minecraft.world.entity.player.Player player) {}

    /** A player's client comes to know of it, or no more: nothing, unless its class says. */
    public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer serverPlayer) {}

    public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer serverPlayer) {}

    /** How it turns what is shot at it: not at all, unless its class says. */
    public net.minecraft.world.entity.projectile.ProjectileDeflection deflection(net.minecraft.world.entity.projectile.Projectile projectile) {
        return getType().is(net.minecraft.tags.EntityTypeTags.DEFLECTS_PROJECTILES) ? net.minecraft.world.entity.projectile.ProjectileDeflection.REVERSE : net.minecraft.world.entity.projectile.ProjectileDeflection.NONE;
    }

    /** Where a client is told it goes, in so many ticks: at once here. */
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        setPos(x, y, z);
        setRot(yRot, xRot);
    }

    private static double viewScale = 1.0;

    public static double getViewScale() {
        return viewScale;
    }

    public static void setViewScale(double renderDistWeight) {
        viewScale = renderDistWeight;
    }

    /** Observed (probe/ArrowProbe): as far as sixty-four times its size. */
    public boolean shouldRenderAtSqrDistance(double distance) {
        double far = getBoundingBox().getSize();
        if (Double.isNaN(far)) far = 1.0;
        far *= 64.0 * viewScale;
        return distance < far * far;
    }

    public boolean isInWaterOrRain() {
        return isInWater() || isInRain();
    }

    public boolean isInWaterRainOrBubble() {
        return isInWaterOrRain() || isInWaterOrBubble();
    }

    /** The team it is of in its world's scoreboard. */
    public net.minecraft.world.scores.PlayerTeam getTeam() {
        return level().getScoreboard().getPlayersTeam(getScoreboardName());
    }

    protected MovementEmission getMovementEmission() {
        return MovementEmission.ALL;
    }

    /** What its steps give: sounds, game events, both, none. */
    public enum MovementEmission {
        NONE(false, false), SOUNDS(true, false), EVENTS(false, true), ALL(true, true);

        private final boolean sounds, events;

        MovementEmission(boolean sounds, boolean events) {
            this.sounds = sounds;
            this.events = events;
        }

        public boolean emitsAnything() {
            return events || sounds;
        }

        public boolean emitsEvents() {
            return events;
        }

        public boolean emitsSounds() {
            return sounds;
        }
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

    /** What it rides, when it steers it. */
    public Entity getControlledVehicle() {
        Entity under = getVehicle();
        return under != null && under.getControllingPassenger() == this ? under : null;
    }

    /** Whether they are of one team. */
    public boolean isAlliedTo(Entity entity) {
        return entity != null && asked() && entity.asked() && "true".equals(net.minecraft.world.level.HorizonAsk.ask("allied " + horizonKey() + " " + entity.horizonKey()));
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
    /** Whether it goes by itself, before each of its ticks: a mob may. */
    public void checkDespawn() {}

    public void tick() {
        baseTick();
    }

    /** Fire, and the bottom of the world, for one its own Java moves: what else the game does there (water, portals, frost) isn't modelled. */
    public void baseTick() {
        walkDistO = walkDist;
        wasInPowderSnow = isInPowderSnow;
        isInPowderSnow = false;
        if (moved && !copy) comesIntoWater();
        if (asked()) {
            firstTick = false;
            return;
        }
        if (remainingFireTicks > 0) {
            if (fireImmune()) setRemainingFireTicks(Math.max(remainingFireTicks - 4, 0));
            else setRemainingFireTicks(remainingFireTicks - 1);
        }
        checkBelowWorld();
        firstTick = false;
    }

    private boolean wasWet;

    /** The fluids it is in, looked at again. */
    final void comesIntoWater() {
        deep = fluids();
        boolean wet = isInWater();
        if (isInLava()) fell *= 0.5F;
        if (wet && !wasWet && !firstTick) doWaterSplashEffect();
        wasWet = wet;
        if (wet) resetFallDistance();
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

    // ---- kept whole: what the game saves of any of them (probe/ArrowProbe), and one of the game's kinds that the mod makes given to Horizon so

    /** NeoForge's: what mods keep on it, by their names. One of Horizon's world's has its own as long as the Java's object of it lives. */
    private net.minecraft.nbt.CompoundTag persistentData;

    public net.minecraft.nbt.CompoundTag getPersistentData() {
        if (persistentData == null) persistentData = new net.minecraft.nbt.CompoundTag();
        return persistentData;
    }

    private final java.util.Set<String> tags = new java.util.LinkedHashSet<>();

    /** The marks commands put on it: Horizon's own, of one of its world's ("entitytags"). */
    public java.util.Set<String> getTags() {
        if (!asked()) return tags;
        String said = net.minecraft.world.level.HorizonAsk.ask("entitytags " + horizonKey());
        return said == null || said.isEmpty() ? new java.util.LinkedHashSet<>() : new java.util.LinkedHashSet<>(java.util.Arrays.asList(said.split("\n")));
    }

    public boolean addTag(String tag) {
        return asked() ? told("tagentity", "add " + tag) : tags.size() < 1024 && tags.add(tag);
    }

    public boolean removeTag(String tag) {
        return asked() ? told("tagentity", "remove " + tag) : tags.remove(tag);
    }

    public final String getEncodeId() {
        return getType().canSerialize() ? EntityType.getKey(getType()).toString() : null;
    }

    /** Not the game's: all that Horizon saves of one of its world's, in Minecraft 26's form ("entitydata"). */
    public net.minecraft.nbt.CompoundTag horizonNbt() {
        net.minecraft.nbt.Tag saved = net.minecraft.world.level.HorizonAsk.tag("entitydata " + horizonKey());
        if (!(saved instanceof net.minecraft.nbt.CompoundTag all)) throw new IllegalStateException("Horizon's world no longer has " + this);
        return all;
    }

    public net.minecraft.nbt.CompoundTag saveWithoutId(net.minecraft.nbt.CompoundTag compound) {
        if (asked()) {
            compound.merge(horizonNbt());
            if (persistentData != null) compound.put("NeoForgeData", persistentData.copy());
            return compound;
        }
        compound.put("Pos", newDoubleList(getX(), getY(), getZ()));
        Vec3 way = getDeltaMovement();
        compound.put("Motion", newDoubleList(way.x, way.y, way.z));
        compound.put("Rotation", newFloatList(getYRot(), getXRot()));
        compound.putFloat("FallDistance", fell);
        compound.putShort("Fire", (short) remainingFireTicks);
        compound.putShort("Air", (short) getAirSupply());
        compound.putBoolean("OnGround", stands);
        compound.putBoolean("Invulnerable", isInvulnerable());
        compound.putInt("PortalCooldown", 0);
        compound.putUUID("UUID", getUUID());
        if (getCustomName() != null) compound.putString("CustomName", Component.Serializer.toJson(getCustomName(), registryAccess()));
        if (customNameVisible) compound.putBoolean("CustomNameVisible", true);
        if (isSilent()) compound.putBoolean("Silent", true);
        if (isNoGravity()) compound.putBoolean("NoGravity", true);
        if (hasGlowingTag()) compound.putBoolean("Glowing", true);
        if (!tags.isEmpty()) {
            net.minecraft.nbt.ListTag all = new net.minecraft.nbt.ListTag();
            for (String tag : tags) all.add(net.minecraft.nbt.StringTag.valueOf(tag));
            compound.put("Tags", all);
        }
        net.minecraft.nbt.CompoundTag attached = serializeAttachments(registryAccess());
        if (attached != null) compound.put("neoforge:attachments", attached);
        if (persistentData != null) compound.put("NeoForgeData", persistentData.copy());
        addAdditionalSaveData(compound);
        return compound;
    }

    public boolean save(net.minecraft.nbt.CompoundTag compound) {
        return !isPassenger() && saveAsPassenger(compound);
    }

    public boolean saveAsPassenger(net.minecraft.nbt.CompoundTag compound) {
        if (removalReason != null && !removalReason.shouldSave()) return false;
        String id = getEncodeId();
        if (id == null) return false;
        compound.putString("id", id);
        saveWithoutId(compound);
        return true;
    }

    public void load(net.minecraft.nbt.CompoundTag compound) {
        if (asked()) {
            told("mergedata", compound.toString());
            return;
        }
        net.minecraft.nbt.ListTag at = compound.getList("Pos", 6), way = compound.getList("Motion", 6), turned = compound.getList("Rotation", 5);
        double x = way.getDouble(0), y = way.getDouble(1), z = way.getDouble(2);
        setDeltaMovement(Math.abs(x) > 10.0 ? 0.0 : x, Math.abs(y) > 10.0 ? 0.0 : y, Math.abs(z) > 10.0 ? 0.0 : z);
        setPosRaw(Mth.clamp(at.getDouble(0), -3.0000512E7, 3.0000512E7), Mth.clamp(at.getDouble(1), -2.0E7, 2.0E7), Mth.clamp(at.getDouble(2), -3.0000512E7, 3.0000512E7));
        setYRot(turned.getFloat(0));
        setXRot(turned.getFloat(1));
        setOldPosAndRot();
        setYHeadRot(getYRot());
        fell = compound.getFloat("FallDistance");
        remainingFireTicks = compound.getShort("Fire");
        stands = compound.getBoolean("OnGround");
        setInvulnerable(compound.getBoolean("Invulnerable"));
        if (compound.hasUUID("UUID")) uuid = compound.getUUID("UUID");
        reapplyPosition();
        setRot(getYRot(), getXRot());
        if (compound.contains("CustomName", 8)) setCustomName(Component.Serializer.fromJson(compound.getString("CustomName"), registryAccess()));
        setCustomNameVisible(compound.getBoolean("CustomNameVisible"));
        setSilent(compound.getBoolean("Silent"));
        setNoGravity(compound.getBoolean("NoGravity"));
        setGlowingTag(compound.getBoolean("Glowing"));
        if (compound.contains("NeoForgeData", 10)) persistentData = compound.getCompound("NeoForgeData").copy();
        if (compound.contains("neoforge:attachments", 10)) deserializeAttachments(registryAccess(), compound.getCompound("neoforge:attachments"));
        tags.clear();
        net.minecraft.nbt.ListTag all = compound.getList("Tags", 8);
        for (int i = 0; i < Math.min(all.size(), 1024); i++) tags.add(all.getString(i));
        readAdditionalSaveData(compound);
    }

    protected net.minecraft.nbt.ListTag newDoubleList(double... numbers) {
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (double one : numbers) list.add(net.minecraft.nbt.DoubleTag.valueOf(one));
        return list;
    }

    protected net.minecraft.nbt.ListTag newFloatList(float... numbers) {
        net.minecraft.nbt.ListTag list = new net.minecraft.nbt.ListTag();
        for (float one : numbers) list.add(net.minecraft.nbt.FloatTag.valueOf(one));
        return list;
    }

    protected void reapplyPosition() {
        setPos(getX(), getY(), getZ());
    }

    /** What its server tells its clients by a number: nothing, unless its class says. */
    public void handleEntityEvent(byte id) {}

    public boolean canRiderInteract() {
        return false;
    }

    public float getPickRadius() {
        return 0.0F;
    }

    /** Not the game's: one of the game's kinds the mod made, into Horizon's world as a command summons it, by what the game saves of it: Horizon's from then on. */
    public boolean horizonSummon() {
        net.minecraft.nbt.CompoundTag saved = saveWithoutId(new net.minecraft.nbt.CompoundTag());
        saved.remove("Pos");
        // Minecraft 26.3's name for it.
        saved.put("fall_distance", net.minecraft.nbt.DoubleTag.valueOf(fell));
        saved.remove("FallDistance");
        saved.remove("NeoForgeData");
        saved.remove("neoforge:attachments");
        String told = net.minecraft.world.level.HorizonAsk.ask(net.minecraft.world.level.HorizonWorld.in(level()) + "summon " + EntityType.getKey(getType()) + " " + getX() + " " + getY() + " " + getZ() + " " + saved);
        if (told == null) throw new IllegalStateException("no world answers for " + getType() + " to come");
        if (!told.equals("true")) return false;
        HorizonFacts there = HorizonFacts.of(net.minecraft.world.level.HorizonAsk.ask(net.minecraft.world.level.HorizonWorld.in(level()) + "entity u" + getUUID()));
        if (there == null) return false;
        horizonJoins(there.id);
        onAddedToLevel();
        return true;
    }
}
