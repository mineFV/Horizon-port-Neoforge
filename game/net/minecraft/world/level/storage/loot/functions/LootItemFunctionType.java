package net.minecraft.world.level.storage.loot.functions;

/** The stand-in for the game's LootItemFunctionType: a kind of loot function, by how it is written. */
public record LootItemFunctionType<T extends LootItemFunction>(com.mojang.serialization.MapCodec<T> codec) {}
