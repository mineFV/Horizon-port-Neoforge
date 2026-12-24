package net.minecraft.client.player;

/** The stand-in for the game's Input: which of the keys a player moves by are down, as Horizon's client says each tick (HorizonEvents). */
public class Input {
    public boolean jumping;
    public boolean shiftKeyDown;

    /** Not the game's: as they are now. */
    public void horizonNow(boolean jumping, boolean shiftKeyDown) {
        this.jumping = jumping;
        this.shiftKeyDown = shiftKeyDown;
    }
}
