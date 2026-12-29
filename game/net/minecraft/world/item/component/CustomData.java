package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapDecoder;
import com.mojang.serialization.MapEncoder;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The stand-in for the game's CustomData: a compound a stack keeps for whoever put it there, never changed in place (observed: StorageProbe). */
public final class CustomData {
    public static final CustomData EMPTY = new CustomData(new CompoundTag());
    /** A compound, or its text. */
    public static final Codec<CustomData> CODEC = Codec.withAlternative(CompoundTag.CODEC, Codec.STRING.<CompoundTag>comapFlatMap(CustomData::parsed, CompoundTag::toString)).xmap(CustomData::new, data -> data.tag);
    public static final Codec<CustomData> CODEC_WITH_ID = CODEC.validate(data -> data.getUnsafe().contains("id", Tag.TAG_STRING) ? DataResult.success(data) : DataResult.error(() -> "Missing id for entity in: " + data));
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final StreamCodec<io.netty.buffer.ByteBuf, CustomData> STREAM_CODEC = (StreamCodec) net.minecraft.network.codec.ByteBufCodecs.TRUSTED_COMPOUND_TAG.map(CustomData::new, data -> data.tag);

    private final CompoundTag tag;

    private CustomData(CompoundTag tag) {
        this.tag = tag;
    }

    private static DataResult<CompoundTag> parsed(String text) {
        try {
            return DataResult.success(TagParser.parseTag(text), com.mojang.serialization.Lifecycle.stable());
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            return DataResult.error(e::getMessage);
        }
    }

    public static CustomData of(CompoundTag tag) {
        return new CustomData(tag.copy());
    }

    public static Predicate<ItemStack> itemMatcher(DataComponentType<CustomData> type, CompoundTag tag) {
        return stack -> stack.getOrDefault(type, EMPTY).matchedBy(tag);
    }

    public boolean matchedBy(CompoundTag tag) {
        return NbtUtils.compareNbt(tag, this.tag, true);
    }

    public static void update(DataComponentType<CustomData> type, ItemStack stack, Consumer<CompoundTag> change) {
        CustomData now = stack.getOrDefault(type, EMPTY).update(change);
        if (now.tag.isEmpty()) stack.remove(type);
        else stack.set(type, now);
    }

    public static void set(DataComponentType<CustomData> type, ItemStack stack, CompoundTag tag) {
        if (tag.isEmpty()) stack.remove(type);
        else stack.set(type, of(tag));
    }

    public CustomData update(Consumer<CompoundTag> change) {
        CompoundTag copy = tag.copy();
        change.accept(copy);
        return new CustomData(copy);
    }

    public void loadInto(Entity entity) {
        throw new UnsupportedOperationException("an entity's data taken from a stack's isn't modelled (horizon-port-neoforge)");
    }

    /** Whether it changed anything of it. */
    public boolean loadInto(BlockEntity blockEntity, HolderLookup.Provider registries) {
        CompoundTag before = blockEntity.saveCustomOnly(registries), now = before.copy();
        now.merge(tag);
        if (now.equals(before)) return false;
        blockEntity.loadCustomOnly(now, registries);
        blockEntity.setChanged();
        return true;
    }

    public <T> DataResult<CustomData> update(DynamicOps<Tag> ops, MapEncoder<T> encoder, T value) {
        return encoder.encode(value, ops, ops.mapBuilder()).build(tag).map(written -> new CustomData((CompoundTag) written));
    }

    public <T> DataResult<T> read(MapDecoder<T> decoder) {
        return read(net.minecraft.nbt.NbtOps.INSTANCE, decoder);
    }

    public <T> DataResult<T> read(DynamicOps<Tag> ops, MapDecoder<T> decoder) {
        return ops.getMap(tag).flatMap(map -> decoder.decode(ops, map));
    }

    public int size() {
        return tag.size();
    }

    public boolean isEmpty() {
        return tag.isEmpty();
    }

    public CompoundTag copyTag() {
        return tag.copy();
    }

    public boolean contains(String key) {
        return tag.contains(key);
    }

    @Override
    public boolean equals(Object o) {
        return o == this || o instanceof CustomData other && tag.equals(other.tag);
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }

    @Override
    public String toString() {
        return tag.toString();
    }

    /** The compound itself, not to be changed. */
    @Deprecated
    public CompoundTag getUnsafe() {
        return tag;
    }
}
