package net.minecraft.client;

/** The stand-in for the game's DeltaTracker: how far a frame is between two ticks, as Horizon's client says it (HorizonScreens). */
public interface DeltaTracker {
    float getGameTimeDeltaTicks();

    float getGameTimeDeltaPartialTick(boolean runsNormally);

    float getRealtimeDeltaTicks();
}
