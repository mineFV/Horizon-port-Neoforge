package net.neoforged.neoforge.common.world.chunk;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for NeoForge's TicketHelper: the tickets of a controller a level has loaded, given to it to validate; those it takes back go, the maps stay as they were (observed: essais' explore Tickets2). */
public class TicketHelper {
    private final Map<BlockPos, TicketSet> blockTickets;
    private final Map<UUID, TicketSet> entityTickets;
    private final ResourceLocation controllerId;
    private final net.minecraft.server.level.ServerLevel level;

    /** Not NeoForge's: its own takes where the level saves them. */
    TicketHelper(net.minecraft.server.level.ServerLevel level, ResourceLocation controllerId, Map<BlockPos, TicketSet> blockTickets, Map<UUID, TicketSet> entityTickets) {
        this.level = level;
        this.controllerId = controllerId;
        this.blockTickets = Collections.unmodifiableMap(blockTickets);
        this.entityTickets = Collections.unmodifiableMap(entityTickets);
    }

    public Map<BlockPos, TicketSet> getBlockTickets() {
        return blockTickets;
    }

    public Map<UUID, TicketSet> getEntityTickets() {
        return entityTickets;
    }

    public void removeAllTickets(BlockPos owner) {
        HorizonTickets.release(level, controllerId, HorizonTickets.owner(owner));
    }

    public void removeAllTickets(UUID owner) {
        HorizonTickets.release(level, controllerId, HorizonTickets.owner(owner));
    }

    public void removeTicket(BlockPos owner, long chunk, boolean ticking) {
        HorizonTickets.ask(level, controllerId, HorizonTickets.owner(owner), chunk, false, ticking);
    }

    public void removeTicket(UUID owner, long chunk, boolean ticking) {
        HorizonTickets.ask(level, controllerId, HorizonTickets.owner(owner), chunk, false, ticking);
    }
}
