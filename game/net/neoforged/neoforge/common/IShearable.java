package net.neoforged.neoforge.common;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The stand-in for NeoForge's IShearable: what shears cut. One of Horizon's entities is asked of Horizon, which cuts it and drops what
 * falls of it itself.
 */
public interface IShearable {
    default boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
        return this instanceof Entity entity && net.minecraft.world.entity.HorizonEntities.did("shearable " + entity.horizonKey());
    }

    default List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
        if (this instanceof Entity entity) net.minecraft.world.entity.HorizonEntities.did("shear " + entity.horizonKey() + " " + (player == null ? "-" : player.horizonKey()));
        return List.of();
    }

    default void spawnShearedDrop(Level level, BlockPos pos, ItemStack drop) {
        if (this instanceof Entity entity) entity.spawnAtLocation(drop, 1.0F);
    }
}
