package net.minecraft.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

/** The stand-in for the game's RandomizableContainer: a container a loot table fills when it is first opened (what it saves, observed: ContainerProbe). Filling it isn't modelled. */
public interface RandomizableContainer extends Container {
    String LOOT_TABLE_TAG = "LootTable";
    String LOOT_TABLE_SEED_TAG = "LootTableSeed";

    ResourceKey<LootTable> getLootTable();

    void setLootTable(ResourceKey<LootTable> lootTable);

    default void setLootTable(ResourceKey<LootTable> lootTable, long seed) {
        setLootTable(lootTable);
        setLootTableSeed(seed);
    }

    long getLootTableSeed();

    void setLootTableSeed(long seed);

    BlockPos getBlockPos();

    Level getLevel();

    default boolean tryLoadLootTable(CompoundTag tag) {
        if (!tag.contains(LOOT_TABLE_TAG, Tag.TAG_STRING)) return false;
        setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(tag.getString(LOOT_TABLE_TAG))));
        setLootTableSeed(tag.contains(LOOT_TABLE_SEED_TAG, Tag.TAG_LONG) ? tag.getLong(LOOT_TABLE_SEED_TAG) : 0);
        return true;
    }

    default boolean trySaveLootTable(CompoundTag tag) {
        ResourceKey<LootTable> table = getLootTable();
        if (table == null) return false;
        tag.putString(LOOT_TABLE_TAG, table.location().toString());
        long seed = getLootTableSeed();
        if (seed != 0) tag.putLong(LOOT_TABLE_SEED_TAG, seed);
        return true;
    }

    default void unpackLootTable(Player player) {
        if (getLevel() == null || getLootTable() == null) return;
        throw new UnsupportedOperationException("filling a container from " + getLootTable().location() + " isn't modelled (horizon-port-neoforge)");
    }
}
