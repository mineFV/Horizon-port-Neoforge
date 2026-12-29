package net.minecraft.network.protocol.game;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;

/** The stand-in for the game's ClientboundSetActionBarTextPacket: a line over their hotbar, shown by Horizon (PlayerRef). */
public record ClientboundSetActionBarTextPacket(Component text) implements Packet<ClientGamePacketListener> {}
