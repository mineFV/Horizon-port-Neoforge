package net.minecraft.core.component;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Map;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CollectionTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Not the game's: the value of a component of the game's that this model doesn't read (a stack's fireworks, its stored
 * enchantments, what Minecraft 26.3 has and 1.21.1 hasn't): its data as they were saved, kept and written back as they
 * are, equal when they are. An item goes through the mod's slots with them, whatever they say; asking what they say isn't
 * possible, there being no type for it here.
 */
public record HorizonCarried(Tag data) {
    /** The codec of those values, over NBT and JSON. */
    static final Codec<HorizonCarried> CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<HorizonCarried, T>> decode(DynamicOps<T> ops, T input) {
            return DataResult.success(Pair.of(new HorizonCarried(tag(input)), ops.empty()));
        }

        @Override
        public <T> DataResult<T> encode(HorizonCarried input, DynamicOps<T> ops, T prefix) {
            return DataResult.success(write(ops, input.data));
        }
    };

    @Override
    public String toString() {
        return data.toString();
    }

    /** Saved data as a tag of its own: NBT copied, JSON as NBT writes it. */
    public static Tag tag(Object data) {
        if (data instanceof Tag tag) return tag.copy();
        if (data instanceof JsonObject object) {
            CompoundTag out = new CompoundTag();
            for (Map.Entry<String, JsonElement> e : object.entrySet()) if (!(e.getValue() instanceof JsonNull)) out.put(e.getKey(), tag(e.getValue()));
            return out;
        }
        if (data instanceof JsonArray array) {
            ListTag out = new ListTag();
            boolean one = true;
            java.util.List<Tag> tags = new java.util.ArrayList<>();
            for (JsonElement e : array) {
                Tag tag = tag(e);
                one &= tags.isEmpty() || tags.get(0).getId() == tag.getId();
                tags.add(tag);
            }
            for (Tag tag : tags) {
                if (!one && !(tag instanceof CompoundTag)) {
                    CompoundTag wrapped = new CompoundTag();
                    wrapped.put("", tag);
                    tag = wrapped;
                }
                out.addTag(out.size(), tag);
            }
            return out;
        }
        if (data instanceof JsonPrimitive primitive) {
            if (primitive.isBoolean()) return ByteTag.valueOf(primitive.getAsBoolean());
            if (primitive.isString()) return StringTag.valueOf(primitive.getAsString());
            double value = primitive.getAsDouble();
            if ((double) (long) value != value || Math.abs(value) >= 9.0E18) return DoubleTag.valueOf(value);
            return value == (int) value ? IntTag.valueOf((int) value) : LongTag.valueOf(primitive.getAsLong());
        }
        throw new UnsupportedOperationException("data of " + data.getClass().getName() + " can't be kept (horizon-port-neoforge)");
    }

    /** The data in the form of those ops: a tag of its own, or JSON. */
    @SuppressWarnings("unchecked")
    public static <T> T write(DynamicOps<T> ops, Tag data) {
        return ops.empty() instanceof Tag ? (T) data.copy() : (T) json(data);
    }

    private static JsonElement json(Tag data) {
        if (data instanceof CompoundTag compound) {
            JsonObject out = new JsonObject();
            for (String key : compound.getAllKeys()) out.add(key, json(compound.get(key)));
            return out;
        }
        if (data instanceof CollectionTag<?> list) {
            JsonArray out = new JsonArray();
            for (Tag tag : list) out.add(json(tag));
            return out;
        }
        return data instanceof NumericTag number ? new JsonPrimitive(number.getAsNumber()) : new JsonPrimitive(data.getAsString());
    }

    /**
     * A list no one here can read, of data kept: what a component of a class of its own (a tool, attribute modifiers) holds
     * in place of its elements. It isn't empty (nothing to keep is the class's own empty value) and equals another's of the
     * same data; its elements refuse.
     */
    static final class Unread<E> extends java.util.AbstractList<E> {
        final Tag data;
        private final String what;

        Unread(Tag data, String what) {
            this.data = data;
            this.what = what;
        }

        private UnsupportedOperationException refused() {
            return new UnsupportedOperationException(what + " aren't modelled (horizon-port-neoforge)");
        }

        @Override
        public E get(int index) {
            throw refused();
        }

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Unread<?> other && data.equals(other.data);
        }

        @Override
        public int hashCode() {
            return data.hashCode();
        }

        @Override
        public String toString() {
            return data.toString();
        }
    }
}
