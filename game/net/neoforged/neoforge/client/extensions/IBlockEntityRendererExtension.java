package net.neoforged.neoforge.client.extensions;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

/** The stand-in for NeoForge's IBlockEntityRendererExtension: where a block entity's renderer draws: its block, unless it says otherwise. */
public interface IBlockEntityRendererExtension<T extends BlockEntity> {
    default AABB getRenderBoundingBox(T blockEntity) {
        return new AABB(blockEntity.getBlockPos());
    }
}
