package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.phys.AABB;

/**
 * Not the game's: the entities of Horizon's world as the mod's Java knows them: one object for each, made the first time it is
 * met and kept until it is gone, which asks Horizon what it is asked itself (Entity, HorizonFacts). What it was told lasts until
 * the Java's turn ends or it changes something there. Stacks the Java was given (an item's on the ground, a player's) are the
 * game's own objects to it, which it changes in place: what it changed goes to Horizon as its turn ends (Touched).
 */
public final class HorizonEntities {
    private HorizonEntities() {}

    /** By Horizon's number. */
    private static final Map<Integer, Entity> KNOWN = new HashMap<>();
    /** Those the mod made itself, by their own number, while something may ask for them by it. */
    private static final Map<Integer, Entity> MADE = new HashMap<>();
    /** Those in the world that Horizon knows nothing of (Entity.horizonAlone), by their own number, the oldest first. */
    private static final Map<Integer, Entity> ALONE = new java.util.LinkedHashMap<>();
    private static int turn;
    private static final List<Touched> TOUCHED = new ArrayList<>();

    /** The turns so far: one more only as each ends. */
    private static int era;

    /** What has stacks of Horizon's that the mod's Java was given this turn. */
    public interface Touched {
        /** What the mod's Java changed of them goes to Horizon: before something there may look at it, and as the turn ends. */
        void horizonGivesBack();

        /** The turn ended: they are asked again. */
        void horizonEnds();
    }

    /** The turn of the mod's Java this is, from its call to its answer: another one each time Horizon calls it. */
    public static int era() {
        return era;
    }

    /** The turn of the mod's Java this is: another as each ends, and once something of an entity changed. */
    public static int turn() {
        return turn;
    }

    public static void touched(Touched one) {
        for (Touched t : TOUCHED) if (t == one) return;
        TOUCHED.add(one);
    }

    /** What the mod's Java changed in the stacks it was given goes to Horizon. */
    public static void flush() {
        for (int i = 0; i < TOUCHED.size(); i++) TOUCHED.get(i).horizonGivesBack();
    }

    /** The mod's Java goes back to Horizon (HorizonBridge.turnEnded). */
    public static void turnEnded() {
        try {
            flush();
        } finally {
            for (Touched t : TOUCHED) t.horizonEnds();
            TOUCHED.clear();
            turn++;
            era++;
        }
    }

    /** Something asked of Horizon that changes an entity: what is known of them is asked again. Its answer; null without a world. */
    public static String change(String question) {
        flush();
        String answer = HorizonAsk.ask(question);
        turn++;
        return answer;
    }

    /** As change, for what is done or not. */
    public static boolean did(String question) {
        String answer = change(question);
        if (answer == null) throw new IllegalStateException("no world answers: " + question);
        return answer.equals("true");
    }

    /** What Horizon says of one now; null when it has none. Where no world answers (a client's side), nothing is known of it. */
    static HorizonFacts facts(String key) {
        String says = HorizonAsk.ask("entity " + key);
        if (says == null) throw new UnsupportedOperationException("no world says where or how an entity is here (horizon-port-neoforge): " + key);
        return HorizonFacts.of(says);
    }

    /** What Horizon says of one now; null when it isn't there, or no world says. */
    static HorizonFacts now(String key) {
        return HorizonFacts.of(HorizonAsk.ask("entity " + key));
    }

    /** The object of one of Horizon's entities. */
    public static Entity of(HorizonFacts facts) {
        if (facts.is('P')) return net.minecraft.server.level.HorizonPlayer.of(facts.uuid, facts.name());
        Entity known = KNOWN.get(facts.id);
        if (known == null || !known.getUUID().equals(facts.uuid)) {
            known = own(facts);
            if (known == null) {
                known = HorizonKinds.make(facts);
                KNOWN.put(facts.id, known);
            }
        }
        known.horizonNow(facts);
        return known;
    }

    /**
     * One of a type of the mod's that its Java didn't add itself: loaded with its chunk, or summoned. Its class's own object, with what it
     * saved of itself; null for one of the game's types.
     */
    private static Entity own(HorizonFacts facts) {
        if (facts.kind.startsWith("minecraft:")) return null;
        EntityType<?> type = net.neoforged.neoforge.registries.HorizonRegistries.knownEntityType(facts.kind);
        if (type == null) return null;
        Entity made = type.create(net.neoforged.neoforge.network.registration.HorizonPayloads.there != null ? net.neoforged.neoforge.network.registration.HorizonPayloads.there : net.minecraft.world.level.block.entity.HorizonBridge.level());
        if (made == null) return null;
        made.horizonLoaded(facts, HorizonAsk.tag("ownsaved " + facts.id));
        return made;
    }

    /**
     * A tick of one of the mod's (HorizonBridge.entityTick), as a server's level ticks one: where it was is kept, its count goes up, and
     * its tick is between NeoForge's two events. What it saves of itself when that changed, for Horizon to save with it; null else.
     */
    public static net.minecraft.nbt.CompoundTag tick(int number) {
        HorizonFacts now = facts(Integer.toString(number));
        if (now == null) {
            Entity was = known(number);
            if (was != null) was.horizonGone();
            return null;
        }
        Entity entity = of(now);
        // One that has lain dead for its second is gone, though its body is still there.
        if (entity.horizonMoved() && entity.isRemoved()) return null;
        entity.horizonPut(now.position.x, now.position.y, now.position.z);
        if (entity.horizonMoved()) {
            entity.horizonBody(now);
            // As a server's level does before each one's tick: one that is far from everyone may go, and one near someone isn't idle.
            entity.checkDespawn();
            if (entity.isRemoved()) return null;
        }
        ((net.minecraft.server.level.ServerLevel) entity.level()).tickNonPassenger(entity);
        entity.horizonFollow();
        return entity.isRemoved() ? null : entity.horizonSavedAnew();
    }

    /**
     * A tick of those of a level that are its Java's alone, before the level's own (HorizonBridge.levelTick), as a server's level ticks its entities: where its chunk does, unless the world stands
     * still. One whose chunk isn't there any more goes with it, and isn't there again when it comes back: the game saves it with its chunk. One that stops on the way goes too, said once.
     */
    public static void tickAlone(net.minecraft.server.level.ServerLevel level) {
        if (ALONE.isEmpty()) return;
        for (Entity entity : new ArrayList<>(ALONE.values())) {
            if (entity.isRemoved() || !entity.level().dimension().equals(level.dimension())) continue;
            if (!level.isLoaded(entity.blockPosition())) {
                entity.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
                continue;
            }
            if (level.getServer() != null && level.tickRateManager().isEntityFrozen(entity)) continue;
            try {
                level.tickNonPassenger(entity);
            } catch (RuntimeException | LinkageError e) {
                String reason = EntityType.getKey(entity.getType()) + ": gone, its tick stopped: " + net.minecraft.HorizonRefused.why(e);
                if (STOPPED.add(reason)) com.mojang.logging.LogUtils.getLogger().warn(reason);
                entity.discard();
            }
        }
    }

    private static final java.util.Set<String> STOPPED = new java.util.HashSet<>();

    /** Those that are its Java's alone, in that level: what its client draws itself. */
    public static List<Entity> alone(net.minecraft.world.level.Level level) {
        List<Entity> there = new ArrayList<>();
        for (Entity entity : ALONE.values()) if (entity.level().dimension().equals(level.dimension())) there.add(entity);
        return there;
    }

    /** What each of the mod's own saves of itself when that changed since it last did, by Horizon's number (HorizonBridge.entitySaves). */
    public static net.minecraft.nbt.CompoundTag saves() {
        net.minecraft.nbt.CompoundTag all = new net.minecraft.nbt.CompoundTag();
        for (Map.Entry<Integer, Entity> e : KNOWN.entrySet()) {
            Entity entity = e.getValue();
            if (!ours(entity) || entity.isRemoved()) continue;
            net.minecraft.nbt.CompoundTag saved = entity.horizonSavedAnew();
            if (saved != null) all.put(e.getKey().toString(), saved);
        }
        return all;
    }

    /** Whether it is of a type of the mod's: one of the game's that it made is Horizon's to save, and to say it left. */
    private static boolean ours(Entity entity) {
        return entity.getEntityData() != null && !EntityType.getKey(entity.getType()).getNamespace().equals("minecraft");
    }

    /** As left(number, reason), Horizon not saying why: its chunk was unloaded when it is no more, else it died or was taken away. */
    public static void left(int number) {
        Entity entity = KNOWN.get(number);
        if (entity == null || !ours(entity)) return;
        Entity.RemovalReason reason = !entity.level().isLoaded(entity.blockPosition()) ? Entity.RemovalReason.UNLOADED_TO_CHUNK
                : entity instanceof LivingEntity && !entity.isAlive() ? Entity.RemovalReason.KILLED : Entity.RemovalReason.DISCARDED;
        left(number, reason);
    }

    /** Horizon's world has one of the mod's no more, its Java's doing or not: its level lets it go. Told twice of one, it is once. */
    public static void left(int number, Entity.RemovalReason reason) {
        Entity entity = ALONE.containsKey(number) ? ALONE.get(number) : KNOWN.get(number);
        if (entity == null || entity.getEntityData() == null) return;
        ALONE.remove(number);
        KNOWN.remove(number);
        MADE.remove(entity.getId());
        entity.horizonLeaves(reason);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent(entity, entity.level()));
    }

    /** One of Horizon's entities, of what it says of it, kept nowhere (EntityKindProbe). */
    public static Entity horizonMade(String line) {
        return HorizonKinds.make(HorizonFacts.of(line));
    }

    /** One the mod made is in Horizon's world now, under that number. */
    static void joined(int number, Entity entity) {
        if (entity.horizonAlone()) {
            ALONE.put(number, entity);
            MADE.put(number, entity);
            return;
        }
        KNOWN.put(number, entity);
        if (entity.getId() != number) MADE.put(entity.getId(), entity);
    }

    private static List<Entity> all(String answer) {
        List<Entity> found = new ArrayList<>();
        if (answer == null) throw new IllegalStateException("no world answers for its entities");
        for (String line : answer.split("\n")) if (!line.isEmpty()) found.add(of(HorizonFacts.of(line)));
        return found;
    }

    /** Those whose box meets that one, the spectators last. */
    public static List<Entity> in(net.minecraft.world.level.Level level, AABB box) {
        flush();
        List<Entity> there = all(net.minecraft.world.level.HorizonWorld.ask(level, "entitiesin " + box.minX + " " + box.minY + " " + box.minZ + " " + box.maxX + " " + box.maxY + " " + box.maxZ));
        for (Entity own : ALONE.values()) if (own.level().dimension().equals(level.dimension()) && own.getBoundingBox().intersects(box)) there.add(own);
        for (Entity away : AWAY) {
            there.remove(away);
            if (!away.isRemoved() && away.level().dimension().equals(level.dimension()) && away.getBoundingBox().intersects(box)) there.add(away);
        }
        return there;
    }

    /** Those the mod's Java has put elsewhere than their bodies are, until these follow (Entity.horizonFollow). */
    private static final List<Entity> AWAY = new ArrayList<>();

    static void away(Entity one, boolean is) {
        if (!is) AWAY.remove(one);
        else if (!AWAY.contains(one)) AWAY.add(one);
    }

    /** The players in the level. */
    public static List<Entity> players(net.minecraft.world.level.Level level) {
        return all(net.minecraft.world.level.HorizonWorld.ask(level, "players"));
    }

    /** Those on the server, whatever level they are in (PlayerList). */
    public static List<net.minecraft.server.level.ServerPlayer> online() {
        List<net.minecraft.server.level.ServerPlayer> found = new ArrayList<>();
        for (Entity player : all(HorizonAsk.ask("online"))) if (player instanceof net.minecraft.server.level.ServerPlayer server) found.add(server);
        return found;
    }

    /** By its number, the mod's own or Horizon's; null for none. */
    public static Entity byNumber(int number) {
        Entity made = MADE.get(number);
        if (made != null) return made;
        HorizonFacts facts = facts(Integer.toString(number));
        return facts == null ? null : of(facts);
    }

    /**
     * One that Horizon only says the number and the type of, where it gives no world to ask of: the one known by that number, else a mob of that type: what else is asked of it isn't answered there.
     * Null for one of the mod's its Java hasn't met.
     */
    public static Entity told(int number, String kind) {
        Entity known = MADE.containsKey(number) ? MADE.get(number) : KNOWN.get(number);
        if (known != null || !kind.startsWith("minecraft:")) return known;
        return HorizonKinds.make(HorizonFacts.of(number + " " + kind + " 0 0 LMA 0 0 0 0 0 0 0 0 0"));
    }

    /** The one the Java knows by that number, no world asked; null for one it hasn't met. */
    public static Entity known(int number) {
        Entity made = MADE.get(number);
        return made != null ? made : KNOWN.get(number);
    }

    /** How one of the mod's that live looks, as its clients are told; null for any other. */
    public static net.minecraft.nbt.CompoundTag look(Entity entity) {
        return entity.horizonMoved() ? entity.horizonLook() : null;
    }

    /** What clients are told of one of the mod's that live (HorizonCopies). */
    public static void happens(Entity entity, int what) {
        if (entity.horizonThere() && !entity.horizonCopy()) HorizonCopies.happens(entity, what);
    }

    /** What Horizon's world did to the body of one its Java moves, taken over at once: nothing for any other. */
    public static void takes(int number) {
        Entity entity = known(number);
        if (entity != null) entity.horizonTakes();
    }

    /** As byNumber, on a client: one of the mod's that its server's Java hasn't met yet, which makes it, isn't there. */
    public static Entity seen(int number) {
        if (ALONE.containsKey(number)) return ALONE.get(number);
        HorizonFacts facts = facts(Integer.toString(number));
        if (facts == null) return null;
        if (facts.kind.equals("minecraft:player")) return net.minecraft.client.player.RemotePlayer.horizonOf(facts);
        Entity known = KNOWN.get(facts.id);
        // On another game's server the client makes its own of it (HorizonAfar).
        if (net.neoforged.neoforge.network.registration.HorizonPayloads.away) return of(facts);
        return !facts.kind.startsWith("minecraft:") && (known == null || !known.getUUID().equals(facts.uuid)) ? null : of(facts);
    }

    /** By its UUID; null for none loaded. */
    public static Entity byUuid(java.util.UUID uuid) {
        for (Entity own : ALONE.values()) if (own.getUUID().equals(uuid)) return own;
        HorizonFacts facts = facts("u" + uuid);
        return facts == null ? null : of(facts);
    }

    /** By its number, where there may be no world to ask of it: the one known, or one that says nothing of itself (HorizonUnknown); null when Horizon says it has none. */
    public static Entity whoever(int number) {
        Entity known = known(number);
        if (known != null) return known;
        String says = HorizonAsk.ask("entity " + number);
        if (says == null) return new HorizonUnknown(number);
        HorizonFacts facts = HorizonFacts.of(says);
        return facts == null ? null : of(facts);
    }

    static void made(int number, Entity entity) {
        MADE.put(number, entity);
    }

    /**
     * Those Horizon knows nothing of (alone) that one who plays from another game sees, written for it: each its number, its type, where it is and goes; one of which it wasn't told yet (`told`: those it was, kept up
     * to date), with what it shows. False when there is none, nor was any the last time.
     */
    public static boolean loose(net.minecraft.world.entity.player.Player player, java.util.Set<Integer> told, net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        List<Entity> there = new ArrayList<>();
        for (Entity entity : ALONE.values()) if (!entity.isRemoved() && entity.level() == player.level() && entity.distanceToSqr(player) < 96 * 96) there.add(entity);
        if (there.isEmpty() && told.isEmpty()) return false;
        java.util.Set<Integer> now = new java.util.HashSet<>();
        buffer.horizonValues.add(there.size());
        for (Entity entity : there) {
            int number = entity.getId();
            now.add(number);
            buffer.horizonValues.add(number);
            buffer.horizonValues.add(EntityType.getKey(entity.getType()));
            net.minecraft.world.phys.Vec3 goes = entity.getDeltaMovement();
            for (double d : new double[] {entity.getX(), entity.getY(), entity.getZ(), goes.x, goes.y, goes.z}) buffer.horizonValues.add(d);
            buffer.horizonValues.add(entity.getYRot());
            buffer.horizonValues.add(entity.getXRot());
            boolean fresh = !told.contains(number);
            buffer.horizonValues.add(fresh);
            if (!fresh) continue;
            if (entity instanceof net.neoforged.neoforge.entity.IEntityWithComplexSpawn more) more.writeSpawnData(buffer);
            List<net.minecraft.network.syncher.SynchedEntityData.DataValue<?>> shows = entity.getEntityData().getNonDefaultValues();
            net.minecraft.network.syncher.SynchedEntityData.horizonWrite(shows == null ? List.of() : shows, buffer);
        }
        told.clear();
        told.addAll(now);
        return true;
    }

    /** What another game's server wrote so: the client has those, and no other. */
    public static void looseNow(net.minecraft.network.RegistryFriendlyByteBuf buffer) {
        java.util.Set<Integer> now = new java.util.HashSet<>();
        for (int n = (Integer) buffer.horizonValues.take(); n > 0; n--) {
            int number = (Integer) buffer.horizonValues.take();
            net.minecraft.resources.ResourceLocation kind = (net.minecraft.resources.ResourceLocation) buffer.horizonValues.take();
            double[] at = new double[6];
            for (int i = 0; i < 6; i++) at[i] = (Double) buffer.horizonValues.take();
            float yaw = (Float) buffer.horizonValues.take(), pitch = (Float) buffer.horizonValues.take();
            Entity entity = ALONE.get(number);
            if ((Boolean) buffer.horizonValues.take()) {
                entity = net.neoforged.neoforge.registries.HorizonRegistries.knownEntityType(kind.toString()).create(net.neoforged.neoforge.network.registration.HorizonPayloads.there);
                if (entity == null) throw new IllegalStateException("no " + kind + " made");
                entity.setPos(at[0], at[1], at[2]);
                if (entity instanceof net.neoforged.neoforge.entity.IEntityWithComplexSpawn more) more.readSpawnData(buffer);
                entity.getEntityData().horizonRead(buffer);
                ALONE.put(number, entity);
            }
            now.add(number);
            if (entity == null) continue;
            entity.setPos(at[0], at[1], at[2]);
            entity.setDeltaMovement(at[3], at[4], at[5]);
            entity.setYRot(yaw);
            entity.setXRot(pitch);
            entity.tickCount++;
        }
        ALONE.keySet().removeIf(number -> !now.contains(number));
    }

    /** Those that are gone, let go (HorizonBridge.serverTick, now and then). */
    public static void purge() {
        List<Integer> gone = new ArrayList<>();
        for (Map.Entry<Integer, Entity> e : KNOWN.entrySet()) if (facts(Integer.toString(e.getKey())) == null) gone.add(e.getKey());
        for (Integer number : gone) {
            Entity entity = KNOWN.remove(number);
            entity.horizonGone();
            MADE.remove(entity.getId());
        }
    }

    /** Their world is gone. */
    public static void forgetAll() {
        HorizonCopies.forget();
        KNOWN.clear();
        MADE.clear();
        ALONE.clear();
        TOUCHED.clear();
        turn++;
    }

    /** The type of one of Horizon's: the mod's or the game's, else one of a later version's, of which only what Horizon says is known. */
    static EntityType<?> type(String kind) {
        EntityType<?> known = net.neoforged.neoforge.registries.HorizonRegistries.knownEntityType(kind);
        if (known != null) return known;
        String says = HorizonAsk.ask("entitytype " + kind);
        if (says == null) throw new IllegalStateException("no world answers for the entity type " + kind);
        return EntityType.horizonOther(net.minecraft.resources.ResourceLocation.parse(kind), says);
    }
}
