package net.neoforged.neoforge.common.world.chunk;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.HorizonWorld;

/**
 * Not NeoForge's: the chunks the mod keeps loaded, which Horizon's own ticket controllers hold and save (ChunkRef::set_mod_forced, which its documentation names
 * TicketController.forceChunk): "forcechunk", "releasechunks" (EntitiesRust); and those it keeps for some ticks alone (ServerChunkCache.addRegionTicket).
 */
public final class HorizonTickets {
    private HorizonTickets() {}

    /** The controller Horizon holds the chunks kept for some ticks under, beside the mod's own. */
    private static final String REGION = "horizon_region";
    private static final Map<ResourceLocation, TicketController> CONTROLLERS = new LinkedHashMap<>();
    /** Those kept for some ticks: "owner x z dimension" to how many are left. */
    private static final Map<String, Long> LEFT = new LinkedHashMap<>();

    /** The mod registers its controllers. */
    public static RegisterTicketControllersEvent event() {
        return new RegisterTicketControllersEvent(controller -> {
            if (CONTROLLERS.putIfAbsent(controller.id(), controller) != null)
                throw new IllegalArgumentException("Attempted to register two controllers with the same ID " + controller.id());
        });
    }

    /** Each a line: its id and whether it validates its tickets. */
    public static String controllers() {
        StringBuilder out = new StringBuilder();
        for (TicketController c : CONTROLLERS.values()) out.append(c.id()).append(' ').append(c.callback() != null).append('\n');
        return out.toString();
    }

    static String owner(BlockPos pos) {
        return "b" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    static String owner(UUID uuid) {
        return "e" + uuid;
    }

    static boolean force(ServerLevel level, TicketController controller, String owner, int x, int z, boolean add, boolean ticking) {
        if (!CONTROLLERS.containsKey(controller.id())) throw new IllegalArgumentException("Controller with ID " + controller.id() + " is not registered!");
        return ask(level, controller.id(), owner, ChunkPos.asLong(x, z), add, ticking);
    }

    static boolean ask(ServerLevel level, Object controller, String owner, long chunk, boolean add, boolean ticking) {
        return "true".equals(HorizonWorld.ask(level, "forcechunk " + controller + " " + owner + " " + ChunkPos.getX(chunk) + " " + ChunkPos.getZ(chunk) + " " + add + " " + ticking));
    }

    static void release(ServerLevel level, ResourceLocation controller, String owner) {
        HorizonWorld.ask(level, "releasechunks " + controller + " " + owner);
    }

    /** The tickets of a controller a level has loaded, a line each ("owner x z ticking"): it validates them. */
    public static void validate(ServerLevel level, String id, String tickets) {
        TicketController controller = CONTROLLERS.get(ResourceLocation.parse(id));
        if (controller == null || controller.callback() == null) return;
        Map<BlockPos, TicketSet> blocks = new HashMap<>();
        Map<UUID, TicketSet> entities = new HashMap<>();
        for (String line : tickets.split("\n")) {
            String[] w = line.split(" ");
            if (w.length != 4) continue;
            TicketSet set;
            if (w[0].startsWith("b")) {
                String[] at = w[0].substring(1).split(",");
                set = blocks.computeIfAbsent(new BlockPos(Integer.parseInt(at[0]), Integer.parseInt(at[1]), Integer.parseInt(at[2])), p -> none());
            } else {
                set = entities.computeIfAbsent(UUID.fromString(w[0].substring(1)), u -> none());
            }
            (w[3].equals("true") ? set.ticking() : set.nonTicking()).add(ChunkPos.asLong(Integer.parseInt(w[1]), Integer.parseInt(w[2])));
        }
        controller.callback().validateTickets(level, new TicketHelper(level, controller.id(), blocks, entities));
    }

    private static TicketSet none() {
        return new TicketSet(new LongOpenHashSet(), new LongOpenHashSet());
    }

    /**
     * A chunk and those around it kept for as long as the ticket's type says: `distance` 2 is as a forced chunk (observed: essais' explore Region), the one Horizon has. The
     * same again starts its time again.
     */
    public static void region(ServerLevel level, TicketType<?> type, ChunkPos pos, int distance, Object value) {
        if (distance != 2 || type.timeout() <= 0) throw new UnsupportedOperationException("a ticket for the chunks " + distance + " around, for " + type.timeout() + " ticks, isn't modelled (horizon-port-neoforge)");
        String owner = owner(UUID.nameUUIDFromBytes((type + " " + value).getBytes(StandardCharsets.UTF_8)));
        if (LEFT.put(owner + " " + pos.x + " " + pos.z + " " + level.horizonName(), type.timeout()) == null) ask(level, REGION, owner, pos.toLong(), true, false);
    }

    /** A tick of the server's begins: those whose time is over go. */
    public static void tick() {
        for (Iterator<Map.Entry<String, Long>> all = LEFT.entrySet().iterator(); all.hasNext();) {
            Map.Entry<String, Long> e = all.next();
            if (e.getValue() > 0) {
                e.setValue(e.getValue() - 1);
                continue;
            }
            String[] w = e.getKey().split(" ");
            ServerLevel level = net.minecraft.world.level.block.entity.HorizonBridge.level(w[3]);
            if (level != null) ask(level, REGION, w[0], ChunkPos.asLong(Integer.parseInt(w[1]), Integer.parseInt(w[2])), false, false);
            all.remove();
        }
    }

    /** The server stops: nothing of it is left for the next. */
    public static void gone() {
        LEFT.clear();
    }
}
