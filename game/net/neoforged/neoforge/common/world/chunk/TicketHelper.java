package net.neoforged.neoforge.common.world.chunk;

/**
 * Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. A
 * controller's tickets aren't given back to a mod when a level loads them (TicketController).
 */
public class TicketHelper {
    TicketHelper() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketHelper.<init>");
    }
    public java.util.Map<net.minecraft.core.BlockPos, TicketSet> getBlockTickets() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketHelper.getBlockTickets");
    }
    public java.util.Map<java.util.UUID, TicketSet> getEntityTickets() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketHelper.getEntityTickets");
    }
    public void removeAllTickets(net.minecraft.core.BlockPos owner) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketHelper.removeAllTickets");
    }
    public void removeAllTickets(java.util.UUID owner) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketHelper.removeAllTickets");
    }
    public void removeTicket(net.minecraft.core.BlockPos owner, long chunk, boolean ticking) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketHelper.removeTicket");
    }
    public void removeTicket(java.util.UUID owner, long chunk, boolean ticking) {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketHelper.removeTicket");
    }
}
