package net.neoforged.neoforge.common.world.chunk;

/**
 * The stand-in for NeoForge's TicketController: a record of a controller's id and the callback it validates its tickets
 * with, as a mod makes one (Mekanism's chunk loaders, in their class initializers), observed (TicketProbe): a null id
 * refused, a null callback taken.
 * Forcing a chunk refuses: a mod's chunk tickets aren't wired to Horizon's yet (ChunkRef::set_mod_forced, which its
 * documentation names TicketController.forceChunk).
 */
public record TicketController(net.minecraft.resources.ResourceLocation id, LoadingValidationCallback callback) {
    public TicketController {
        java.util.Objects.requireNonNull(id, "id must not be null");
    }

    public TicketController(net.minecraft.resources.ResourceLocation id) {
        this(id, null);
    }

    public boolean forceChunk(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        throw new UnsupportedOperationException("a mod's chunk tickets aren't modelled yet: " + id + " forcing chunk " + chunkX + ", " + chunkZ + " for " + owner + " (horizon-port-neoforge)");
    }
}
