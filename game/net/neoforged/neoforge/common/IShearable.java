package net.neoforged.neoforge.common;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The stand-in for NeoForge's IShearable: what shears cut. One of Horizon's entities is asked of Horizon, which cuts it and says what falls of it, for who cut it to drop. */
public interface IShearable {
    default boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
        return this instanceof Entity entity && net.minecraft.world.entity.HorizonEntities.did("shearable " + entity.horizonKey());
    }

    default List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
        if (!(this instanceof Entity entity)) return List.of();
        net.minecraft.world.entity.HorizonEntities.flush();
        List<ItemStack> dropped = new java.util.ArrayList<>();
        if (net.minecraft.world.level.HorizonAsk.tag("shear " + entity.horizonKey()) instanceof net.minecraft.nbt.ListTag all) {
            for (int i = 0; i < all.size(); i++) dropped.add(ItemStack.parseOptional(net.minecraft.core.HorizonAccess.INSTANCE, all.getCompound(i)));
        }
        return dropped;
    }

    default void spawnShearedDrop(Level level, BlockPos pos, ItemStack drop) {
        if (this instanceof Entity entity) entity.spawnAtLocation(drop, 1.0F);
    }
}
