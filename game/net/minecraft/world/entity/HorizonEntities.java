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

    /** The object of one of Horizon's entities. */
    public static Entity of(HorizonFacts facts) {
        if (facts.is('P')) return net.minecraft.server.level.HorizonPlayer.of(facts.uuid, facts.name());
        Entity known = KNOWN.get(facts.id);
        if (known == null || !known.getUUID().equals(facts.uuid)) {
            known = HorizonKinds.make(facts);
            KNOWN.put(facts.id, known);
        }
        known.horizonNow(facts);
        return known;
    }

    /** One of Horizon's entities, of what it says of it, kept nowhere (EntityKindProbe). */
    public static Entity horizonMade(String line) {
        return HorizonKinds.make(HorizonFacts.of(line));
    }

    /** One the mod made is in Horizon's world now, under that number. */
    static void joined(int number, Entity entity) {
        KNOWN.put(number, entity);
    }

    private static List<Entity> all(String answer) {
        List<Entity> found = new ArrayList<>();
        if (answer == null) throw new IllegalStateException("no world answers for its entities");
        for (String line : answer.split("\n")) if (!line.isEmpty()) found.add(of(HorizonFacts.of(line)));
        return found;
    }

    /** Those whose box meets that one, the spectators last. */
    public static List<Entity> in(AABB box) {
        flush();
        return all(HorizonAsk.ask("entitiesin " + box.minX + " " + box.minY + " " + box.minZ + " " + box.maxX + " " + box.maxY + " " + box.maxZ));
    }

    /** The players in the level. */
    public static List<Entity> players() {
        return all(HorizonAsk.ask("players"));
    }

    /** By its number, the mod's own or Horizon's; null for none. */
    public static Entity byNumber(int number) {
        Entity made = MADE.get(number);
        if (made != null) return made;
        HorizonFacts facts = facts(Integer.toString(number));
        return facts == null ? null : of(facts);
    }

    /** By its UUID; null for none loaded. */
    public static Entity byUuid(java.util.UUID uuid) {
        HorizonFacts facts = facts("u" + uuid);
        return facts == null ? null : of(facts);
    }

    static void made(int number, Entity entity) {
        MADE.put(number, entity);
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
        KNOWN.clear();
        MADE.clear();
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
