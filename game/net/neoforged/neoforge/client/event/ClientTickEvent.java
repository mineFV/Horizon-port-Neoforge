package net.neoforged.neoforge.client.event;

import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's ClientTickEvent: a tick of the client's. */
public abstract class ClientTickEvent extends Event {
    /** The stand-in for ClientTickEvent.Pre: is about to. */
    public static class Pre extends ClientTickEvent {}

    /** The stand-in for ClientTickEvent.Post: has. */
    public static class Post extends ClientTickEvent {}
}
