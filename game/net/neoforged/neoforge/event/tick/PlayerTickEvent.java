package net.neoforged.neoforge.event.tick;

import net.minecraft.world.entity.player.Player;

/** The stand-in for NeoForge's PlayerTickEvent: a player ticks. */
public abstract class PlayerTickEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
    protected PlayerTickEvent(Player player) {
        super(player);
    }

    /** The stand-in for PlayerTickEvent.Pre: is about to. */
    public static class Pre extends PlayerTickEvent {
        public Pre(Player player) {
            super(player);
        }
    }

    /** The stand-in for PlayerTickEvent.Post: has. */
    public static class Post extends PlayerTickEvent {
        public Post(Player player) {
            super(player);
        }
    }
}
