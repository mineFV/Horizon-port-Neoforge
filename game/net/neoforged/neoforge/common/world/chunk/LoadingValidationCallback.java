package net.neoforged.neoforge.common.world.chunk;

/** The stand-in for NeoForge's LoadingValidationCallback: what a ticket controller asks when a level loads its tickets. */
public interface LoadingValidationCallback {
    void validateTickets(net.minecraft.server.level.ServerLevel level, TicketHelper ticketHelper);
}
