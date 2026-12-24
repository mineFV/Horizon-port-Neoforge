package com.example.counter;

import net.minecraft.world.entity.player.Player;

/** Fields of the game's own classes that a mod reads: how a player's body and head are turned. */
final class Turned {
    private Turned() {}

    static String of(Player player) {
        return player.yBodyRot + " " + player.yHeadRot;
    }
}
