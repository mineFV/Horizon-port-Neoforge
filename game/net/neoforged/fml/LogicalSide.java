package net.neoforged.fml;

/**
 * NeoForge's logical sides, the client's and the server's: isClient is true of CLIENT alone, isServer of SERVER alone
 * (observed in its server: essais/mekanism/trace-v118, and TickProbe).
 */
public enum LogicalSide {
    CLIENT, SERVER;

    public boolean isClient() {
        return this == CLIENT;
    }

    public boolean isServer() {
        return this == SERVER;
    }
}
