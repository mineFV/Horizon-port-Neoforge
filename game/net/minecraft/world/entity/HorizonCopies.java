package net.minecraft.world.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.HorizonAsk;

/**
 * Not the game's: a client's own copy of each of the mod's beings that live and that Horizon's client shows near it ("shown"), as a client's level has one of each its server tells it of: made by its type,
 * where Horizon shows it, with what the server's own shows its clients (its SynchedEntityData, its pose, what it uses), and ticked by the client. What draws it, and what its class does on a client, is of that one.
 */
public final class HorizonCopies {
    private HorizonCopies() {}

    private static final Map<Integer, Entity> COPIES = new LinkedHashMap<>();
    private static final Set<String> SAID = new HashSet<>();

    /** That one as this client has it; null before its first tick here. */
    public static Entity of(int number) {
        return COPIES.get(number);
    }

    // ---- what a server tells its clients of one besides its data: the game's own numbers, and these

    public static final int SWINGS = 1000, SWINGS_OFF_HAND = 1001, HURT = 1002;

    private record Happened(int number, int what) {}

    private static final List<Happened> HAPPENED = new ArrayList<>();

    /** Told by the server's own (Level.broadcastEntityEvent, LivingEntity): to this program's client, and to those of others' that are shown it. */
    static void happens(Entity entity, int what) {
        int number = Integer.parseInt(entity.horizonKey());
        happened(number, what);
        net.minecraft.world.level.block.entity.HorizonAfar.happens(number, what);
    }

    /** It is done at the client's next tick; a server without a client keeps none for long. */
    public static void happened(int number, int what) {
        if (HAPPENED.size() > 2000) HAPPENED.clear();
        HAPPENED.add(new Happened(number, what));
    }

    // ---- on another game's server: what it said, by their numbers, until the copy is there

    private static final Map<Integer, List<net.minecraft.network.RegistryFriendlyByteBuf>> DATA = new HashMap<>();
    private static final Map<Integer, CompoundTag> LOOKS = new HashMap<>();

    public static void data(int number, net.minecraft.network.RegistryFriendlyByteBuf values) {
        Entity there = COPIES.get(number);
        if (there != null) there.getEntityData().horizonRead(values);
        else DATA.computeIfAbsent(number, n -> new ArrayList<>()).add(values);
    }

    public static void look(int number, CompoundTag look) {
        LOOKS.put(number, look);
    }

    /** The client is in another world. */
    public static void forget() {
        COPIES.clear();
        HAPPENED.clear();
        DATA.clear();
        LOOKS.clear();
    }

    /** A tick of the client's: those Horizon shows now, each ticked; those it shows no more are gone. */
    public static void tick() {
        String said = HorizonAsk.ask("shown");
        if (said == null) return;
        Set<Integer> there = new HashSet<>();
        if (!said.isEmpty()) for (String one : said.split(";")) {
            int space = one.indexOf(' ');
            int number = Integer.parseInt(one.substring(0, space));
            float head = Float.parseFloat(one.substring(space + 1));
            if (tried("a copy of one of the mod's", () -> ticks(number, head))) there.add(number);
        }
        for (Integer gone : new ArrayList<>(COPIES.keySet())) {
            if (there.contains(gone)) continue;
            Entity copy = COPIES.remove(gone);
            tried("the going of one of the mod's", copy::onClientRemoval);
            copy.horizonGone();
            LOOKS.remove(gone);
            DATA.remove(gone);
        }
        List<Happened> now = new ArrayList<>(HAPPENED);
        HAPPENED.clear();
        for (Happened one : now) {
            Entity copy = COPIES.get(one.number);
            if (copy != null) tried("what is told of one of the mod's", () -> done(copy, one.what));
        }
    }

    private static void done(Entity copy, int what) {
        if (what < SWINGS) copy.handleEntityEvent((byte) what);
        else if (copy instanceof LivingEntity living) {
            if (what == HURT) living.horizonShowsHurt();
            else living.swing(what == SWINGS ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        }
    }

    private static boolean tried(String what, Runnable does) {
        try {
            does.run();
            return true;
        } catch (UnsupportedOperationException | IllegalStateException | LinkageError stopped) {
            String reason = what + " stopped: " + net.minecraft.HorizonRefused.why(stopped);
            if (SAID.add(reason)) com.mojang.logging.LogUtils.getLogger().warn(reason);
            return true;
        }
    }

    private static void ticks(int number, float shownHead) {
        HorizonFacts facts = HorizonEntities.now(Integer.toString(number));
        if (facts == null) return;
        Entity copy = COPIES.get(number);
        Entity server = net.neoforged.neoforge.network.registration.HorizonPayloads.away ? null : HorizonEntities.known(number);
        float head = server != null ? server.getYHeadRot() : shownHead;
        if (copy == null) {
            // Not before its server told of it: it would have no health, and lie there as one that died.
            if (server == null && !DATA.containsKey(number)) return;
            EntityType<?> type = net.neoforged.neoforge.registries.HorizonRegistries.knownEntityType(facts.kind);
            copy = type == null ? null : type.create(ClientLevel.HORIZON);
            if (copy == null) return;
            copy.horizonCopies(facts, head);
            COPIES.put(number, copy);
            for (net.minecraft.network.RegistryFriendlyByteBuf values : DATA.getOrDefault(number, List.of())) copy.getEntityData().horizonRead(values);
            DATA.remove(number);
            looks(copy, server, number);
            copy.onAddedToLevel();
        } else looks(copy, server, number);
        copy.horizonShown(facts, head);
        ClientLevel.HORIZON.tickNonPassenger(copy);
    }

    /** It is as its server's own is. */
    private static void looks(Entity copy, Entity server, int number) {
        if (server != null && server.getEntityData() != null) copy.getEntityData().horizonAs(server.getEntityData());
        CompoundTag look = server != null ? server.horizonLook() : LOOKS.get(number);
        if (look != null && !look.equals(copy.horizonLooked)) {
            copy.horizonLooked = look;
            copy.horizonLooks(look);
        }
    }
}
