package net.minecraft.world.entity;

/** The stand-in for the game's MobSpawnType: why a mob comes (observed: essais' explore Living). */
public enum MobSpawnType {
    NATURAL, CHUNK_GENERATION, SPAWNER, STRUCTURE, BREEDING, MOB_SUMMONED, JOCKEY, EVENT, CONVERSION, REINFORCEMENT, TRIGGERED, BUCKET, SPAWN_EGG, COMMAND, DISPENSER, PATROL, TRIAL_SPAWNER;

    public static boolean isSpawner(MobSpawnType spawnType) {
        return spawnType == SPAWNER || spawnType == TRIAL_SPAWNER;
    }

    public static boolean ignoresLightRequirements(MobSpawnType spawnType) {
        return spawnType == TRIAL_SPAWNER;
    }
}
