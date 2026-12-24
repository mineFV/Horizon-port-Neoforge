package net.minecraft.network.protocol.game;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The stand-in for the game's ClientboundBlockEntityDataPacket: what a block entity shows the clients (observed: probe/ShownProbe). */
public class ClientboundBlockEntityDataPacket implements net.minecraft.network.protocol.Packet<ClientGamePacketListener> {
    private final BlockPos pos;
    private final BlockEntityType<?> type;
    private final CompoundTag tag;

    private ClientboundBlockEntityDataPacket(BlockPos pos, BlockEntityType<?> type, CompoundTag tag) {
        this.pos = pos;
        this.type = type;
        this.tag = tag;
    }

    public static ClientboundBlockEntityDataPacket create(BlockEntity blockEntity, BiFunction<BlockEntity, RegistryAccess, CompoundTag> dataGetter) {
        RegistryAccess registries = blockEntity.getLevel().registryAccess();
        return new ClientboundBlockEntityDataPacket(blockEntity.getBlockPos(), blockEntity.getType(), dataGetter.apply(blockEntity, registries));
    }

    /** What it gives a chunk's clients (getUpdateTag). */
    public static ClientboundBlockEntityDataPacket create(BlockEntity blockEntity) {
        return create(blockEntity, BlockEntity::getUpdateTag);
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockEntityType<?> getType() {
        return type;
    }

    public CompoundTag getTag() {
        return tag;
    }
}
