package net.neoforged.neoforge.event.level;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.ICancellableEvent;

/** The stand-in for NeoForge's BlockDropsEvent: what a broken block drops, before it is in the level. */
public class BlockDropsEvent extends BlockEvent implements ICancellableEvent {
    private final ServerLevel serverLevel;
    private final BlockEntity blockEntity;
    private final List<ItemEntity> drops;
    private final Entity breaker;
    private final ItemStack tool;
    private int experience;
    private boolean asked;

    public BlockDropsEvent(ServerLevel level, BlockPos pos, BlockState state, BlockEntity blockEntity, List<ItemEntity> drops, Entity breaker, ItemStack tool) {
        super(level, pos, state);
        this.serverLevel = level;
        this.blockEntity = blockEntity;
        this.drops = drops;
        this.breaker = breaker;
        this.tool = tool;
    }

    public List<ItemEntity> getDrops() {
        return drops;
    }

    public BlockEntity getBlockEntity() {
        return blockEntity;
    }

    public Entity getBreaker() {
        return breaker;
    }

    public ItemStack getTool() {
        return tool;
    }

    @Override
    public ServerLevel getLevel() {
        return serverLevel;
    }

    /** What the block gives by its state and its tool isn't modelled: only what a listener set. */
    public int getDroppedExperience() {
        if (!asked) throw new UnsupportedOperationException("the experience a block drops isn't modelled (horizon-port-neoforge)");
        return experience;
    }

    public void setDroppedExperience(int experience) {
        if (experience < 0) throw new IllegalArgumentException("Cannot set a negative experience value.");
        this.experience = experience;
        this.asked = true;
    }
}
