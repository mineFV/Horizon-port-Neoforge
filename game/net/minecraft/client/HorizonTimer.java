package net.minecraft.client;

/** Not the game's: the client's timer (Minecraft.getTimer), how far the frame Horizon's client draws is between two ticks. */
final class HorizonTimer implements DeltaTracker {
    float partialTick;

    @Override
    public float getGameTimeDeltaTicks() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.DeltaTracker.getGameTimeDeltaTicks");
    }

    @Override
    public float getGameTimeDeltaPartialTick(boolean runsNormally) {
        return partialTick;
    }

    @Override
    public float getRealtimeDeltaTicks() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.DeltaTracker.getRealtimeDeltaTicks");
    }
}
