package net.neoforged.neoforge.client.event;

import net.minecraft.client.player.Input;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** The stand-in for NeoForge's MovementInputUpdateEvent: the keys a client's player goes by were read, and they haven't gone yet. */
public class MovementInputUpdateEvent extends PlayerEvent {
    private final Input input;

    public MovementInputUpdateEvent(Player player, Input input) {
        super(player);
        this.input = input;
    }

    public Input getInput() {
        return input;
    }
}
