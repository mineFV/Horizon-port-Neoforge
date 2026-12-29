package net.minecraft.server;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootTable;

/** The stand-in for the game's ReloadableServerRegistries: the loot tables of the world's data, which are Horizon's. */
public class ReloadableServerRegistries {
    public ReloadableServerRegistries() {}

    /** The stand-in for ReloadableServerRegistries.Holder. */
    public static class Holder {
        private final MinecraftServer server;

        /** Not the game's constructor. */
        public Holder(MinecraftServer server) {
            this.server = server;
        }

        public LootTable getLootTable(ResourceKey<LootTable> lootTableKey) {
            return LootTable.horizonOf(server.overworld(), lootTableKey.location());
        }
    }
}
