package net.minecraft.nbt;

import java.util.Optional;
import net.minecraft.core.BlockPos;

/** The stand-in for the game's NbtUtils: what Mekanism uses of it, observed (`standins`). */
public final class NbtUtils {
    private NbtUtils() {}

    /** A state by its block's id and its properties (observed: probe/ArrowProbe). */
    public static CompoundTag writeBlockState(net.minecraft.world.level.block.state.BlockState state) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Name", net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString());
        if (!state.getValues().isEmpty()) {
            CompoundTag has = new CompoundTag();
            for (java.util.Map.Entry<net.minecraft.world.level.block.state.properties.Property<?>, Comparable<?>> e : state.getValues().entrySet()) has.putString(e.getKey().getName(), name(e.getKey(), e.getValue()));
            tag.put("Properties", has);
        }
        return tag;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Comparable<T>> String name(net.minecraft.world.level.block.state.properties.Property<T> property, Comparable<?> value) {
        return property.getName((T) value);
    }

    /** That of a compound: air for what isn't one. */
    public static net.minecraft.world.level.block.state.BlockState readBlockState(net.minecraft.core.HolderGetter<net.minecraft.world.level.block.Block> blocks, CompoundTag tag) {
        net.minecraft.world.level.block.state.BlockState air = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        if (!tag.contains("Name", 8)) return air;
        Optional<? extends net.minecraft.core.Holder<net.minecraft.world.level.block.Block>> named = blocks.get(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BLOCK, net.minecraft.resources.ResourceLocation.parse(tag.getString("Name"))));
        if (named.isEmpty()) return air;
        net.minecraft.world.level.block.state.BlockState state = named.get().value().defaultBlockState();
        CompoundTag has = tag.getCompound("Properties");
        for (String key : has.getAllKeys()) {
            net.minecraft.world.level.block.state.properties.Property<?> property = named.get().value().getStateDefinition().getProperty(key);
            if (property != null) state = with(state, property, has.getString(key));
        }
        return state;
    }

    private static <T extends Comparable<T>> net.minecraft.world.level.block.state.BlockState with(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.state.properties.Property<T> property, String value) {
        return property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }

    /** Observed: an IntArrayTag of x, y, z. */
    /** A structure's compound and its text: what Mekanism's answers to computers alone ask, of mods that aren't there. */
    public static String structureToSnbt(CompoundTag tag) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.nbt.NbtUtils.structureToSnbt");
    }

    public static CompoundTag snbtToStructure(String text) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.nbt.NbtUtils.snbtToStructure");
    }

    /**
     * Whether what `asked` says is in `tag` (observed: StorageProbe): each of a compound's keys, within what is there; with `compareListTag`, each of a list's in one of its, an empty list in an empty one alone; anything else the same.
     */
    public static boolean compareNbt(Tag asked, Tag tag, boolean compareListTag) {
        if (asked == tag || asked == null) return true;
        if (tag == null || asked.getClass() != tag.getClass()) return false;
        if (asked instanceof CompoundTag all) {
            for (String key : all.getAllKeys()) if (!compareNbt(all.get(key), ((CompoundTag) tag).get(key), compareListTag)) return false;
            return true;
        }
        if (compareListTag && asked instanceof ListTag all) {
            ListTag there = (ListTag) tag;
            if (all.isEmpty()) return there.isEmpty();
            for (Tag one : all) {
                boolean found = false;
                for (int i = 0; i < there.size() && !found; i++) found = compareNbt(one, there.get(i), true);
                if (!found) return false;
            }
            return true;
        }
        return asked.equals(tag);
    }

    public static Tag writeBlockPos(BlockPos pos) {
        return new IntArrayTag(new int[] {pos.getX(), pos.getY(), pos.getZ()});
    }

    /** Observed: the position when the key holds three ints, else empty. */
    public static Optional<BlockPos> readBlockPos(CompoundTag tag, String key) {
        int[] a = tag.getIntArray(key);
        return a.length == 3 ? Optional.of(new BlockPos(a[0], a[1], a[2])) : Optional.empty();
    }
}
