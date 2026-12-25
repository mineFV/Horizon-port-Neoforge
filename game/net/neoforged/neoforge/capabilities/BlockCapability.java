package net.neoforged.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The stand-in for NeoForge's BlockCapability: one for each name, and its providers for each block, asked in the order
 * they were registered until one gives something (observed, `standins --horizon-src`).
 */
public final class BlockCapability<T, C> extends BaseCapability<T, C> {
    final Map<Block, List<IBlockCapabilityProvider<T, C>>> providers = new IdentityHashMap<>();
    private boolean proxyable;

    private BlockCapability(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
        super(name, typeClass, contextClass);
    }

    public static <T, C> BlockCapability<T, C> create(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
        return HorizonCapabilities.made("block", name, typeClass, contextClass, () -> new BlockCapability<>(name, typeClass, contextClass));
    }

    public static <T> BlockCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, void.class);
    }

    public static <T> BlockCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass) {
        return create(name, typeClass, Direction.class);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static synchronized List<BlockCapability<?, ?>> getAll() {
        return (List) HorizonCapabilities.all(BlockCapability.class);
    }

    public boolean isProxyable() {
        return proxyable;
    }

    void setProxyable(boolean proxyable) {
        this.proxyable = proxyable;
    }

    /**
     * The first non-null answer of the providers of the state's block. A state or block entity not given (null: the
     * caller doesn't know it, as NeoForge's API has it) is the level's: without a block entity, the state at the
     * position when none is given, then the block entity there when that state has one (Level.getBlockEntity: the one
     * the bridge keeps); with one, its state when none is given.
     */
    public T getCapability(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
        if (blockEntity == null) {
            if (state == null) state = level.getBlockState(pos);
            if (state.hasBlockEntity()) blockEntity = level.getBlockEntity(pos);
        } else if (state == null) {
            state = blockEntity.getBlockState();
        }
        List<IBlockCapabilityProvider<T, C>> list;
        synchronized (this) {
            list = providers.get(state.getBlock());
            list = list == null ? List.of() : new ArrayList<>(list);
        }
        for (IBlockCapabilityProvider<T, C> p : list) {
            T found = p.getCapability(level, pos, state, blockEntity, context);
            if (found != null) return found;
        }
        return HorizonCapabilities.neoForges(this, level, pos, state, context);
    }
}
