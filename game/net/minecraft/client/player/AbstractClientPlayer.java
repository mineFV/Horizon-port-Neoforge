package net.minecraft.client.player;

/** The stand-in for the game's AbstractClientPlayer: a player a client sees. */
public abstract class AbstractClientPlayer extends net.minecraft.world.entity.player.Player {
    public float elytraRotX;
    public float elytraRotY;
    public float elytraRotZ;

    AbstractClientPlayer() {}

    @Override
    public boolean isSpectator() {
        return false;
    }

    @Override
    public boolean isCreative() {
        return getAbilities().instabuild;
    }

    // ---- what the game's own says again of itself: here, as its supertype does

    @Override
    public void tick() {
        super.tick();
    }
}
