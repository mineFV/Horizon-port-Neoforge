package net.neoforged.neoforge.common.extensions;

/**
 * The stand-in for NeoForge's IBlockEntityExtension: on a server's level (the only kind the translation sees), what
 * loading and a model's refresh do (nothing), and its capabilities invalidated at its position (observed).
 */
public interface IBlockEntityExtension {
    /** What its model is drawn by: nothing, unless its class says (observed: probe/ShownProbe). */
    default net.neoforged.neoforge.client.model.data.ModelData getModelData() {
        return net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
    }

    /** Observed: nothing on a server's level, a block entity's own aside. */
    default void onLoad() {}

    /** Observed (probe/RemovalProbe.java): nothing, a block entity's own aside. */
    default void onChunkUnloaded() {}

    /** What its server's update tag brings a client's (observed: essais' explore UpdateTags): read as what it saves is, unless its class says. */
    default void handleUpdateTag(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider lookupProvider) {
        ((net.minecraft.world.level.block.entity.BlockEntity) this).loadWithComponents(tag, lookupProvider);
    }

    /** What its server's own packet brings a client's (observed: probe/ShownProbe): read as what it saves is, when it says something, unless its class says. */
    default void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, net.minecraft.core.HolderLookup.Provider lookupProvider) {
        net.minecraft.nbt.CompoundTag tag = pkt.getTag();
        if (!tag.isEmpty()) ((net.minecraft.world.level.block.entity.BlockEntity) this).loadWithComponents(tag, lookupProvider);
    }

    /** Observed: nothing on a server's level (a model's data is the client's). */
    default void requestModelDataUpdate() {}

    /** Observed: its level's capabilities at its position invalidated, when it has a level. */
    default void invalidateCapabilities() {
        net.minecraft.world.level.block.entity.BlockEntity self = (net.minecraft.world.level.block.entity.BlockEntity) this;
        net.minecraft.world.level.Level level = self.getLevel();
        if (level != null) level.invalidateCapabilities(self.getBlockPos());
    }
}
