package net.minecraft.nbt;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;

/**
 * Not the game's by that name: CompoundTag.CODEC, a compound as it is, observed (probe/CompoundCodecProbe.java): what
 * DataFixerUpper's Codec.PASSTHROUGH (MIT) does with a compound's copy, and back, anything else refused.
 */
final class HorizonCompoundCodec implements Codec<CompoundTag> {
    @Override
    public <T> DataResult<T> encode(CompoundTag input, DynamicOps<T> ops, T prefix) {
        T casted = converted(NbtOps.INSTANCE, ops, input.copy());
        if (prefix == ops.empty()) return DataResult.success(casted, Lifecycle.experimental());
        java.util.Optional<T> merged = ops.getMap(casted).flatMap(map -> ops.mergeToMap(prefix, map)).result();
        if (merged.isPresent()) return DataResult.success(merged.get(), Lifecycle.experimental());
        return DataResult.error(() -> "Don't know how to merge " + prefix + " and " + casted, prefix, Lifecycle.experimental());
    }

    @Override
    public <T> DataResult<Pair<CompoundTag, T>> decode(DynamicOps<T> ops, T input) {
        Tag tag = converted(ops, NbtOps.INSTANCE, input);
        if (!(tag instanceof CompoundTag compound)) return DataResult.error(() -> "Not a compound tag: " + tag);
        return DataResult.success(Pair.of(compound == input ? compound.copy() : compound, ops.empty()));
    }

    @SuppressWarnings("unchecked")
    private static <S, T> T converted(DynamicOps<S> from, DynamicOps<T> to, S value) {
        return java.util.Objects.equals(from, to) ? (T) value : from.convertTo(to, value);
    }

    @Override
    public String toString() {
        return "passthrough[comapFlatMapped]";
    }
}
