package net.neoforged.neoforge.common.world.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;

/** The stand-in for NeoForge's TicketSet: the chunks one owner holds, by whether they tick with no player near (TicketHelper). */
public record TicketSet(LongSet nonTicking, LongSet ticking) {}
