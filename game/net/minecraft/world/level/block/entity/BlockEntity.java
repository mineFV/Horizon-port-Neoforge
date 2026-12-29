package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.attachment.AttachmentHolder;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;

/**
 * The stand-in for the game's BlockEntity: its type, level, position, state and removal, and what a mod saves and
 * loads (saveAdditional, loadAdditional: nothing here, the mod's own say what). In Horizon the block entity is its
 * saved compound: HorizonBridge loads the mod's object from it and saves it back after each tick, so setChanged
 * has nothing more to do. The data components it holds: given from a stack (applyComponentsFromItemStack, as
 * BlockItem.place gives them), kept, collected, saved and read by their codecs (HorizonComponentCodecs). Not modelled:
 * NeoForge's persistent data and attachments.
 */
public abstract class BlockEntity extends AttachmentHolder implements IBlockEntityExtension {
    private final BlockEntityType<?> type;
    protected Level level;
    protected final BlockPos worldPosition;
    protected boolean remove;
    private BlockState blockState;
    private net.minecraft.core.component.DataComponentMap components = net.minecraft.core.component.DataComponentMap.EMPTY;

    public BlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this.type = type;
        this.worldPosition = pos.immutable();
        this.blockState = state;
    }

    /** Not yet: a block entity's attachments aren't saved. */
    @Override
    protected boolean horizonKeeps() {
        return false;
    }

    @Override
    public <T> T setData(net.neoforged.neoforge.attachment.AttachmentType<T> type, T data) {
        return super.setData(type, data);
    }

    @Override
    public <T> T removeData(net.neoforged.neoforge.attachment.AttachmentType<T> type) {
        return super.removeData(type);
    }

    public Level getLevel() {
        return level;
    }

    public void setLevel(Level level) {
        this.level = level;
    }

    public boolean hasLevel() {
        return level != null;
    }

    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {}

    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {}

    /**
     * What the mod loads, then the components saved with it, read by their codecs (observed): none without a
     * "components" entry; what can't be read of it left out; one that isn't a compound leaves what it held.
     */
    public final void loadWithComponents(CompoundTag tag, HolderLookup.Provider registries) {
        loadAdditional(tag, registries);
        net.minecraft.core.component.DataComponentMap read = net.minecraft.core.component.HorizonComponentCodecs.decodeMap(tag, registries);
        if (read != null) components = read;
    }

    /**
     * What the mod saves, then the components it holds under "components", by their codecs (observed): none written
     * when it holds none, nor when one of them can't be written.
     */
    public final CompoundTag saveWithoutMetadata(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        CompoundTag held = net.minecraft.core.component.HorizonComponentCodecs.encodeMap(components, registries);
        if (held != null) tag.merge(held);
        return tag;
    }

    /** What the mod saves, alone (observed: StorageProbe). */
    public final CompoundTag saveCustomOnly(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    public final void loadCustomOnly(CompoundTag tag, HolderLookup.Provider registries) {
        loadAdditional(tag, registries);
    }

    /**
     * What a block entity takes of the components it is given (applyComponents): a mod's own (Mekanism's energy,
     * configuration, upgrades...). The game's takes none.
     */
    protected void applyImplicitComponents(DataComponentInput input) {}

    /** The stack's components, as BlockItem.place gives them to the block entity it placed: applyComponents. */
    public final void applyComponentsFromItemStack(net.minecraft.world.item.ItemStack stack) {
        applyComponents(stack.getPrototype(), stack.getComponentsPatch());
    }

    /**
     * Observed in a server (probe/BlockItemProbe.java, applied): applyImplicitComponents is given the components with
     * the patch applied, each type it asks for noted; the block entity then holds the patch's own values it didn't ask
     * for (none of the prototype's, nor the block entity data's), in the patch's order.
     */
    public final void applyComponents(net.minecraft.core.component.DataComponentMap components, net.minecraft.core.component.DataComponentPatch patch) {
        net.minecraft.core.component.PatchedDataComponentMap all = new net.minecraft.core.component.PatchedDataComponentMap(components);
        all.applyPatch(patch);
        HorizonComponentInput input = new HorizonComponentInput(all);
        applyImplicitComponents(input);
        net.minecraft.core.component.DataComponentMap.Builder kept = net.minecraft.core.component.DataComponentMap.builder();
        for (java.util.Map.Entry<net.minecraft.core.component.DataComponentType<?>, java.util.Optional<?>> e : patch.entrySet()) {
            if (e.getValue().isEmpty() || input.asked.contains(e.getKey()) || HorizonComponentInput.blockEntityData(e.getKey())) continue;
            kept.set(cast(e.getKey()), e.getValue().get());
        }
        this.components = kept.build();
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.component.DataComponentType<Object> cast(net.minecraft.core.component.DataComponentType<?> type) {
        return (net.minecraft.core.component.DataComponentType<Object>) type;
    }

    /**
     * What applyImplicitComponents reads the components it is given through; NeoForge's own two take a type's holder
     * (a DeferredHolder, as Mekanism's are), its type asked then.
     */
    public interface DataComponentInput {
        <T> T get(net.minecraft.core.component.DataComponentType<T> type);

        <T> T getOrDefault(net.minecraft.core.component.DataComponentType<? extends T> type, T fallback);

        default <T> T get(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<T>> type) {
            return get(type.get());
        }

        default <T> T getOrDefault(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<T>> type, T fallback) {
            return getOrDefault(type.get(), fallback);
        }
    }

    /** The components a mod's block entity adds of its own to those it holds (collectComponents): none here. */
    protected void collectImplicitComponents(net.minecraft.core.component.DataComponentMap.Builder components) {}

    /** Observed: those it holds, then its own (collectImplicitComponents), as one map. */
    public final net.minecraft.core.component.DataComponentMap collectComponents() {
        net.minecraft.core.component.DataComponentMap.Builder builder = net.minecraft.core.component.DataComponentMap.builder();
        builder.addAll(components);
        collectImplicitComponents(builder);
        return builder.build();
    }

    public net.minecraft.core.component.DataComponentMap components() {
        return components;
    }

    public void setComponents(net.minecraft.core.component.DataComponentMap components) {
        this.components = components;
    }

    /** What it saves, with its type's id (observed in a server, probe/BlockItemProbe.java, saves). */
    public final CompoundTag saveWithId(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        saveId(tag);
        return tag;
    }

    /** What it saves, with its type's id and its position (observed in a server). */
    public final CompoundTag saveWithFullMetadata(HolderLookup.Provider registries) {
        CompoundTag tag = saveWithoutMetadata(registries);
        saveId(tag);
        tag.putInt("x", worldPosition.getX());
        tag.putInt("y", worldPosition.getY());
        tag.putInt("z", worldPosition.getZ());
        return tag;
    }

    private void saveId(CompoundTag tag) {
        tag.putString("id", horizonSavedAs());
    }

    /** Not the game's: its type's id. */
    String horizonSavedAs() {
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
        if (id == null) throw new RuntimeException(getClass() + " is missing a mapping! This is a bug!");
        return id.toString();
    }

    /** Horizon saves the compound HorizonBridge writes after each tick: nothing more to mark. */
    public void setChanged() {}

    /** Observed: a block event (a level's blockEvent) a block entity doesn't take, by default. */
    public boolean triggerEvent(int id, int type) {
        return false;
    }

    public BlockPos getBlockPos() {
        return worldPosition;
    }

    public BlockState getBlockState() {
        return blockState;
    }

    public void setBlockState(BlockState state) {
        this.blockState = state;
    }

    /** What a client is given of it with its chunk: nothing, unless its class says (observed: probe/ShownProbe). */
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return new CompoundTag();
    }

    /** What the clients near are sent of it when it changes: nothing, unless its class says. */
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return null;
    }

    /** What of its data its components stand for, taken out of them: none, unless its class says. */
    public void removeComponentsFromTag(CompoundTag tag) {}

    /** A name as it is saved; none, which is said, where it can't be read (observed: ContainerProbe). */
    public static net.minecraft.network.chat.Component parseCustomNameSafe(String name, HolderLookup.Provider registries) {
        try {
            return net.minecraft.network.chat.Component.Serializer.fromJson(name, registries);
        } catch (Exception e) {
            com.mojang.logging.LogUtils.getLogger().warn("Failed to parse custom name from string '{}', discarding", name, e);
            return null;
        }
    }

    /** The stand-in for BlockEntity.ComponentHelper: its components among its data, under "components". */
    static class ComponentHelper {
        public static final com.mojang.serialization.Codec<net.minecraft.core.component.DataComponentMap> COMPONENTS_CODEC = net.minecraft.core.component.DataComponentMap.CODEC.optionalFieldOf("components",
                net.minecraft.core.component.DataComponentMap.EMPTY).codec();
    }

    public boolean isRemoved() {
        return remove;
    }

    /** Observed (probe/RemovalProbe.java): marked removed, then its capabilities invalidated. */
    public void setRemoved() {
        remove = true;
        invalidateCapabilities();
    }

    /** Observed (probe/RemovalProbe.java): no longer removed, then its capabilities invalidated. */
    public void clearRemoved() {
        remove = false;
        invalidateCapabilities();
    }

    public BlockEntityType<?> getType() {
        return type;
    }
}
