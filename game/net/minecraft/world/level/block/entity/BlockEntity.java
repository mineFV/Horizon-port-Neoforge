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
 * has nothing more to do. Not modelled: NeoForge's persistent data and attachments; the data components it holds are
 * kept and collected, but neither saved nor read.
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
     * What the mod loads, then the components saved with it: none without a "components" entry (observed); one is read
     * with the components' codec, which doesn't decode here.
     */
    public final void loadWithComponents(CompoundTag tag, HolderLookup.Provider registries) {
        loadAdditional(tag, registries);
        if (tag.contains("components")) throw new UnsupportedOperationException("a block entity's saved components aren't read (horizon-port-neoforge)");
        components = net.minecraft.core.component.DataComponentMap.EMPTY;
    }

    /** What the mod saves, then the components it holds: none written when it holds none (observed); codecs don't encode here. */
    public final CompoundTag saveWithoutMetadata(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        if (!components.isEmpty()) throw new UnsupportedOperationException("a block entity's components aren't saved (horizon-port-neoforge)");
        return tag;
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
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
        if (id == null) throw new RuntimeException(getClass() + " is missing a mapping! This is a bug!");
        tag.putString("id", id.toString());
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

    public boolean isRemoved() {
        return remove;
    }

    public void setRemoved() {
        remove = true;
    }

    public void clearRemoved() {
        remove = false;
    }

    public BlockEntityType<?> getType() {
        return type;
    }
}
