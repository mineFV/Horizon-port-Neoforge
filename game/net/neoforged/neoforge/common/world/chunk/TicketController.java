package net.neoforged.neoforge.common.world.chunk;

import java.util.Objects;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * The stand-in for NeoForge's TicketController: a record of a controller's id and the callback it validates its tickets
 * with, as a mod makes one (Mekanism's chunk loaders, in their class initializers), observed (TicketProbe; essais' explore Tickets2): a null id
 * refused, a null callback taken; the chunks it keeps loaded, Horizon keeps (HorizonTickets).
 */
public record TicketController(ResourceLocation id, LoadingValidationCallback callback) {
    public TicketController {
        Objects.requireNonNull(id, "id must not be null");
    }

    public TicketController(ResourceLocation id) {
        this(id, null);
    }

    /** Whether that changed what is held. */
    public boolean forceChunk(ServerLevel level, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        return HorizonTickets.force(level, this, HorizonTickets.owner(owner), chunkX, chunkZ, add, ticking);
    }

    public boolean forceChunk(ServerLevel level, Entity owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        return forceChunk(level, owner.getUUID(), chunkX, chunkZ, add, ticking);
    }

    public boolean forceChunk(ServerLevel level, UUID owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        return HorizonTickets.force(level, this, HorizonTickets.owner(owner), chunkX, chunkZ, add, ticking);
    }
}
