package net.minecraft.world.ticks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Not the game's: the blocks the mod's Java has asked to tick later in a level (LevelAccessor.scheduleTick), kept with the mod's own data of that level, where the game keeps them with their chunk:
 * Horizon takes none from a whole server's turn. One for each block and place, the first asked; each runs as the level's turn comes, once its time has and where its chunk is there, if that
 * block still is: the mod's own by its Java, the game's by Horizon.
 */
public final class HorizonBlockTicks extends SavedData implements LevelTickAccess<Block> {
    private record Where(BlockPos pos, Block block) {}

    private final Map<Where, ScheduledTick<Block>> waiting = new HashMap<>();
    /** Those of the turn that runs. */
    private List<ScheduledTick<Block>> now = List.of();

    private static final String NAME = "horizon_block_ticks";
    private static final SavedData.Factory<HorizonBlockTicks> FACTORY = new SavedData.Factory<>(HorizonBlockTicks::new, HorizonBlockTicks::load, null);

    public static HorizonBlockTicks of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    /** The turn of a level that may have none. */
    public static void turns(ServerLevel level) {
        HorizonBlockTicks there = level.getDataStorage().get(FACTORY, NAME);
        if (there != null) there.turn(level);
    }

    private static HorizonBlockTicks load(CompoundTag tag, HolderLookup.Provider registries) {
        HorizonBlockTicks ticks = new HorizonBlockTicks();
        ListTag all = tag.getList("ticks", Tag.TAG_COMPOUND);
        for (int i = 0; i < all.size(); i++) {
            CompoundTag one = all.getCompound(i);
            Block block = net.neoforged.neoforge.registries.HorizonRegistries.block(one.getString("i"));
            ticks.schedule(new ScheduledTick<>(block, new BlockPos(one.getInt("x"), one.getInt("y"), one.getInt("z")), one.getLong("t"), TickPriority.byValue(one.getInt("p")), i));
        }
        return ticks;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag all = new ListTag();
        List<ScheduledTick<Block>> sorted = new ArrayList<>(waiting.values());
        sorted.sort(ScheduledTick.DRAIN_ORDER);
        for (ScheduledTick<Block> tick : sorted) {
            CompoundTag one = new CompoundTag();
            one.putString("i", BuiltInRegistries.BLOCK.getKey(tick.type()).toString());
            one.putInt("x", tick.pos().getX());
            one.putInt("y", tick.pos().getY());
            one.putInt("z", tick.pos().getZ());
            one.putLong("t", tick.triggerTick());
            one.putInt("p", tick.priority().getValue());
            all.add(one);
        }
        tag.put("ticks", all);
        return tag;
    }

    @Override
    public void schedule(ScheduledTick<Block> tick) {
        if (waiting.putIfAbsent(new Where(tick.pos(), tick.type()), tick) == null) setDirty();
    }

    @Override
    public boolean hasScheduledTick(BlockPos pos, Block type) {
        return waiting.containsKey(new Where(pos.immutable(), type));
    }

    @Override
    public boolean willTickThisTick(BlockPos pos, Block type) {
        for (ScheduledTick<Block> tick : now) if (tick.pos().equals(pos) && tick.type() == type) return true;
        return false;
    }

    @Override
    public int count() {
        return waiting.size();
    }

    /** The level's turn begins, its clock not moved on yet. */
    private void turn(ServerLevel level) {
        if (waiting.isEmpty()) return;
        long time = level.getGameTime() + 1;
        List<ScheduledTick<Block>> due = new ArrayList<>();
        for (ScheduledTick<Block> tick : waiting.values()) if (tick.triggerTick() <= time && level.isLoaded(tick.pos())) due.add(tick);
        if (due.isEmpty()) return;
        due.sort(ScheduledTick.DRAIN_ORDER);
        for (ScheduledTick<Block> tick : due) waiting.remove(new Where(tick.pos(), tick.type()));
        setDirty();
        now = new ArrayList<>(due);
        try {
            for (ScheduledTick<Block> tick : due) {
                now.remove(0);
                BlockState there = level.getBlockState(tick.pos());
                if (!there.is(tick.type())) continue;
                if (there.getBlock().horizonOther()) HorizonWorld.ticks(level, tick.pos());
                else there.tick(level, tick.pos(), level.random);
            }
        } finally {
            now = List.of();
        }
    }
}
