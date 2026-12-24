package net.minecraft.network;

/** The stand-in for the game's Connection: a player's to its server, as a type: here the two are one program. */
public class Connection extends io.netty.channel.SimpleChannelInboundHandler<Object> {
    /** Not the game's: the one there is. */
    public static final Connection HORIZON = new Connection();

    private Connection() {}

    public boolean isMemoryConnection() {
        return true;
    }
}
