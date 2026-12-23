package net.minecraft.client.player;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class Input {
    public boolean jumping;
    public boolean shiftKeyDown;
    public Input() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.player.Input.<init>");
    }
}
