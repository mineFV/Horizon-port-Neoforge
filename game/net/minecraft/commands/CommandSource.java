package net.minecraft.commands;

/** The stand-in for the game's CommandSource: the type alone (entities aren't modelled). */
public interface CommandSource {
    void sendSystemMessage(net.minecraft.network.chat.Component component);
}
