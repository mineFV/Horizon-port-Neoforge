package net.neoforged.neoforge.common.world.chunk;

/** Refusing stand-in, made from the game's signatures (its API): the chunks of one owner's tickets, never made here (TicketHelper). */
public record TicketSet(it.unimi.dsi.fastutil.longs.LongSet nonTicking, it.unimi.dsi.fastutil.longs.LongSet ticking) {
    public TicketSet {
        if (true) throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.common.world.chunk.TicketSet.<init>");
    }
}
