package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * Counts its server ticks; every second (Counter.TICKS_PER_SECOND, 20 by default), adds a second to its total, notes the block below it, and marks itself changed.
 * All are saved, so the count goes on after the world is reloaded: what Horizon's save must carry over. The block
 * below is read from the level, and the block is lit or put out each second: what Horizon's world must answer and do.
 * It has two item slots, its own item handler's: each second it moves one item from the first to the second, which
 * takes none from outside; they are saved under "Items" when one holds something. What Horizon's slots must keep in
 * step with. Placed from a stack with its start component (ModComponents), it starts from there. Once the server's tick
 * listeners saw anything (ServerTicks), it saves what they saw; and what the mod saw of its loading, the server's data and
 * its levels' ticks (DataWatch) once a level ticked. It notes NeoForge's effective side at its tick, and on a
 * thread it makes there once (Counter.SIDES). Its item takes its seconds and how many items its first slot holds when it
 * is broken (its loot table copies its start component). The ones at x = 1000 and beyond note what they are told as they
 * come and go, in order (GOINGS), and save it.
 */
public class CounterBlockEntity extends BlockEntity implements IItemHandlerModifiable {
    private int ticks;
    private long seconds;
    private String below = "";
    private final ItemStack[] slots = {ItemStack.EMPTY, ItemStack.EMPTY};

    /** What the counters at x = 1000 and beyond were told, each followed by a space. */
    static final StringBuilder GOINGS = new StringBuilder();

    static void told(BlockPos pos, String what) {
        if (pos.getX() >= 1000) GOINGS.append(what).append(' ');
    }

    public CounterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COUNTER.get(), pos, state);
        told(pos, "made");
    }

    @Override
    public void setLevel(Level level) {
        told(worldPosition, "level");
        super.setLevel(level);
    }

    @Override
    public void clearRemoved() {
        told(worldPosition, "cleared");
        super.clearRemoved();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        told(worldPosition, "loaded:" + (level.getBlockEntity(worldPosition) == this));
    }

    @Override
    public void invalidateCapabilities() {
        told(worldPosition, "invalidated:" + isRemoved());
        super.invalidateCapabilities();
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        told(worldPosition, "unloaded:" + isRemoved());
    }

    @Override
    public void setRemoved() {
        told(worldPosition, "removed:" + isRemoved());
        super.setRemoved();
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, CounterBlockEntity counter) {
        Counter.side("tick");
        if (!Counter.SIDES.containsKey("thread")) {
            Thread made = new Thread(() -> Counter.side("thread"));
            made.start();
            try {
                made.join();
            } catch (InterruptedException e) {
                throw new IllegalStateException(e);
            }
        }
        counter.ticks++;
        if (pos.getX() == 1013 && level instanceof net.minecraft.server.level.ServerLevel there) GOINGS.append(Searcher.look(there));
        if (pos.getX() == 1014) GOINGS.append(Searcher.held(level, pos));
        if (pos.getX() == 1015) GOINGS.append(Searcher.asks(state));
        if (pos.getX() == 1012) GOINGS.append("herd: ").append(Herd.tend(level, pos));
        if (counter.ticks % Counter.TICKS_PER_SECOND.getAsInt() == 0) {
            counter.seconds++;
            counter.below = level.getBlockState(pos.below()).getBlock().toString();
            level.setBlock(pos, state.setValue(CounterBlock.LIT, !state.getValue(CounterBlock.LIT)), 3);
            counter.moveOne();
            counter.setChanged();
        }
    }

    /** Seconds added by something else (TallyItem, PileBlockEntity). */
    void add(int more) {
        seconds += more;
        setChanged();
    }

    long seconds() {
        return seconds;
    }

    /** One item from the first slot to the second, when the second has room for it. */
    private void moveOne() {
        if (slots[0].isEmpty()) return;
        if (!slots[1].isEmpty() && (slots[1].getItem() != slots[0].getItem() || slots[1].getCount() >= getSlotLimit(1))) return;
        if (slots[1].isEmpty()) slots[1] = slots[0].copyWithCount(1);
        else slots[1].grow(1);
        slots[0].shrink(1);
        if (slots[0].isEmpty()) slots[0] = ItemStack.EMPTY;
    }

    @Override
    public int getSlots() {
        return slots.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slots[slot];
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        slots[slot] = stack;
        setChanged();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStack.EMPTY;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 64;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot == 0;
    }

    /** Placed from a stack that says where to start (ModComponents.START): its seconds and note, as below. */
    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        told(worldPosition, "given");
        ModComponents.Start start = input.get(ModComponents.START.get());
        if (start != null) {
            seconds = start.seconds();
            below = start.note();
        }
    }

    /** What its item takes of it when it is broken: where it is, and how many items its first slot holds. */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(ModComponents.START.get(), new ModComponents.Start(seconds, "holding " + slots[0].getCount()));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        told(worldPosition, "read:" + hasLevel());
        ticks = tag.getInt("ticks");
        seconds = tag.getLong("seconds");
        below = tag.getString("below");
        slots[0] = ItemStack.EMPTY;
        slots[1] = ItemStack.EMPTY;
        ListTag items = tag.getList("Items", 10);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag item = items.getCompound(i);
            int slot = item.getByte("Slot");
            if (slot >= 0 && slot < slots.length) slots[slot] = ItemStack.parseOptional(registries, item);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("ticks", ticks);
        tag.putLong("seconds", seconds);
        tag.putString("below", below);
        tag.putInt("capabilities", Counter.capabilities);
        // What the server's tick listeners saw (ServerTicks), once they saw anything.
        if (!ServerTicks.SEEN.isEmpty()) tag.putString("server", ServerTicks.SEEN.toString());
        // What the mod saw of the server's data and its levels' ticks (DataWatch), once a level ticked.
        if (DataWatch.levelTicked) tag.putString("data", DataWatch.SEEN.toString());
        if (worldPosition.getX() >= 1000) tag.putString("goings", GOINGS.toString());
        ListTag items = new ListTag();
        for (int i = 0; i < slots.length; i++) {
            if (slots[i].isEmpty()) continue;
            CompoundTag item = (CompoundTag) slots[i].save(registries);
            item.putByte("Slot", (byte) i);
            items.add(item);
        }
        if (!items.isEmpty()) tag.put("Items", items);
    }

    /** What a client is shown of it: its count, with its chunk and each time it changes. */
    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
}
