package net.minecraft.world.level.block.entity;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HorizonAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.HorizonEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/** Not the game's: the block entity of one of the game's blocks (a chest, a spawner), which Horizon has: what it saves, read and written whole ("blockdata", "setblockdata"). */
public final class HorizonGameBlockEntity extends BlockEntity {
    private static final Map<ResourceLocation, Boolean> HAVE = new HashMap<>();

    private HorizonGameBlockEntity(Level level, BlockPos pos, BlockState state) {
        super(null, pos, state);
        this.level = level;
    }

    /** That of the game's block there; null when it has none. */
    static BlockEntity at(Level level, BlockPos pos, BlockState state) {
        if (!has(state.getBlock().horizonId())) return null;
        BaseContainerBlockEntity holds = switch (state.getBlock().horizonId().toString()) {
            case "minecraft:furnace" -> new FurnaceBlockEntity(pos, state);
            case "minecraft:blast_furnace" -> new BlastFurnaceBlockEntity(pos, state);
            case "minecraft:smoker" -> new SmokerBlockEntity(pos, state);
            case "minecraft:chest" -> new ChestBlockEntity(pos, state);
            case "minecraft:trapped_chest" -> new TrappedChestBlockEntity(pos, state);
            case "minecraft:barrel" -> new BarrelBlockEntity(pos, state);
            case "minecraft:dispenser" -> new DispenserBlockEntity(pos, state);
            case "minecraft:dropper" -> new DropperBlockEntity(pos, state);
            case "minecraft:hopper" -> new HopperBlockEntity(pos, state);
            default -> null;
        };
        if (holds == null) return new HorizonGameBlockEntity(level, pos, state);
        holds.level = level;
        holds.horizonThere = true;
        return holds;
    }

    // ---- of one of these that holds stacks, what Horizon has of it now

    static String idOf(Level level, BlockPos pos) {
        return known(level, pos).getString("id");
    }

    private static CompoundTag known(Level level, BlockPos pos) {
        CompoundTag saved = saved(level, pos);
        if (saved == null) throw new UnsupportedOperationException("Horizon doesn't say what the block at " + pos + " holds (horizon-port-neoforge)");
        return saved;
    }

    /** What it saves besides what every block entity does, added to `tag`. */
    static void saved(Level level, BlockPos pos, CompoundTag tag) {
        CompoundTag saved = known(level, pos);
        for (String key : saved.getAllKeys()) if (!key.equals("id") && !key.equals("x") && !key.equals("y") && !key.equals("z") && !key.equals("components")) tag.put(key, saved.get(key));
    }

    /** Its stacks, a list of the caller's own. */
    static net.minecraft.core.NonNullList<ItemStack> items(Level level, BlockPos pos, int size) {
        net.minecraft.core.NonNullList<ItemStack> items = net.minecraft.core.NonNullList.withSize(size, ItemStack.EMPTY);
        net.minecraft.world.ContainerHelper.loadAllItems(known(level, pos), items, HorizonAccess.INSTANCE);
        return items;
    }

    static void hold(Level level, BlockPos pos, net.minecraft.core.NonNullList<ItemStack> items) {
        write(level, pos, net.minecraft.world.ContainerHelper.saveAllItems(new CompoundTag(), items, HorizonAccess.INSTANCE));
    }

    /** None where no world says so. */
    private static boolean has(ResourceLocation id) {
        if (id == null) return false;
        Boolean known = HAVE.get(id);
        if (known != null) return known;
        String said = HorizonAsk.ask("blockentity " + id);
        if (said == null) return false;
        HAVE.put(id, said.equals("true"));
        return said.equals("true");
    }

    private static String place(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    /** Null when Horizon doesn't say (more than its answer holds: 4096 letters). */
    private static CompoundTag saved(Level level, BlockPos pos) {
        String said = net.minecraft.world.level.HorizonWorld.ask(level, "blockdata " + place(pos));
        if (said == null || said.equals("-")) return null;
        try {
            return TagParser.parseTag(said);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            return null;
        }
    }

    private static void write(Level level, BlockPos pos, CompoundTag data) {
        if (!"true".equals(net.minecraft.world.level.HorizonWorld.ask(level, "setblockdata " + place(pos) + " " + data))) throw new IllegalStateException("Horizon doesn't take what the block at " + pos + " is given to hold");
    }

    @Override
    String horizonSavedAs() {
        CompoundTag saved = saved(level, worldPosition);
        if (saved == null) throw new UnsupportedOperationException("Horizon doesn't say what the block at " + worldPosition + " holds (horizon-port-neoforge)");
        return saved.getString("id");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag saved = saved(level, worldPosition);
        if (saved == null) return;
        for (String key : saved.getAllKeys()) if (!key.equals("id") && !key.equals("x") && !key.equals("y") && !key.equals("z") && !key.equals("components")) tag.put(key, saved.get(key));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        CompoundTag data = tag.copy();
        for (String own : new String[] {"id", "x", "y", "z", "components"}) data.remove(own);
        if (!data.isEmpty()) write(level, worldPosition, data);
    }

    /**
     * The block there, one of the game's, is about to be another: what it holds falls out, which Horizon does; but what a listener of the mod's keeps out of the level as it falls
     * (EntityJoinLevelEvent) isn't there to fall any more.
     */
    public static void spills(Level level, BlockPos pos, String id) {
        ResourceLocation block = ResourceLocation.parse(id);
        if (!block.getNamespace().equals("minecraft") || !(NeoForge.EVENT_BUS instanceof HorizonEventBus bus) || !bus.heard(EntityJoinLevelEvent.class) || !has(block)) return;
        CompoundTag saved = saved(level, pos);
        if (saved == null || !(saved.get("Items") instanceof ListTag items) || items.isEmpty()) return;
        ListTag left = new ListTag();
        for (Tag item : items) {
            ItemStack stack = ItemStack.parseOptional(HorizonAccess.INSTANCE, (CompoundTag) item);
            if (stack.isEmpty() || !HorizonBridge.keptOut(new ItemEntity(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, stack), level, false)) left.add(item);
        }
        if (left.size() == items.size()) return;
        CompoundTag data = new CompoundTag();
        data.put("Items", left);
        write(level, pos, data);
    }
}
