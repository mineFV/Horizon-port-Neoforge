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

    /** Observed: nothing on a server's level (a model's data is the client's). */
    default void requestModelDataUpdate() {}

    /** Observed: its level's capabilities at its position invalidated, when it has a level. */
    default void invalidateCapabilities() {
        net.minecraft.world.level.block.entity.BlockEntity self = (net.minecraft.world.level.block.entity.BlockEntity) this;
        net.minecraft.world.level.Level level = self.getLevel();
        if (level != null) level.invalidateCapabilities(self.getBlockPos());
    }
}
