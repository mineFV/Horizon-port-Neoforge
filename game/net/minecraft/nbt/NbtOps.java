package net.minecraft.nbt;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/**
 * The stand-in for the game's NbtOps: what a codec writes NBT with and reads it from, its text "NBT". Every behaviour
 * here observed against the game (`standins`, CodecRunProbe), its code never read:
 * <ul>
 * <li>the empty value EndTag; numbers any numeric tag (as its own Number), else "Not a number"; strings a StringTag,
 * else "Not a string"; any number made a DoubleTag by createNumeric;</li>
 * <li>maps: a compound, read as a live view whose keys are made strings, else "Not a map: " the tag; merged into a
 * copy of the compound (or a new one for the empty value), a key that isn't a string an error keeping the map;</li>
 * <li>lists: bytes, ints and longs alone an array tag; other tags of one kind a list of them; mixed kinds, or any
 * compound, a list of compounds, each tag that isn't a compound (or is one of a single "" key) wrapped in a compound
 * of the key ""; read back unwrapped; merged into a copy;</li>
 * <li>remove: a copy of a compound without the key; any other tag itself.</li>
 * </ul>
 * Converting to other ops isn't modelled, and refused.
 */
public class NbtOps implements DynamicOps<Tag> {
    public static final NbtOps INSTANCE = new NbtOps();

    protected NbtOps() {}

    @Override
    public Tag empty() {
        return EndTag.INSTANCE;
    }

    /** Observed (probe/CompoundCodecProbe.java): each kind of tag made again by the other ops. */
    @Override
    public <U> U convertTo(DynamicOps<U> outOps, Tag tag) {
        if (tag instanceof EndTag) return outOps.empty();
        if (tag instanceof ByteTag t) return outOps.createByte(t.getAsByte());
        if (tag instanceof ShortTag t) return outOps.createShort(t.getAsShort());
        if (tag instanceof IntTag t) return outOps.createInt(t.getAsInt());
        if (tag instanceof LongTag t) return outOps.createLong(t.getAsLong());
        if (tag instanceof FloatTag t) return outOps.createFloat(t.getAsFloat());
        if (tag instanceof DoubleTag t) return outOps.createDouble(t.getAsDouble());
        if (tag instanceof StringTag t) return outOps.createString(t.getAsString());
        if (tag instanceof CompoundTag) return convertMap(outOps, tag);
        if (tag instanceof ByteArrayTag t) return outOps.createByteList(java.nio.ByteBuffer.wrap(t.getAsByteArray()));
        if (tag instanceof IntArrayTag t) return outOps.createIntList(java.util.Arrays.stream(t.getAsIntArray()));
        if (tag instanceof LongArrayTag t) return outOps.createLongList(java.util.Arrays.stream(t.getAsLongArray()));
        return convertList(outOps, tag);
    }

    @Override
    public DataResult<Number> getNumberValue(Tag tag) {
        return tag instanceof NumericTag n ? DataResult.success(n.getAsNumber()) : DataResult.error(() -> "Not a number");
    }

    @Override
    public Tag createNumeric(Number i) {
        return DoubleTag.valueOf(i.doubleValue());
    }

    @Override
    public Tag createByte(byte value) {
        return ByteTag.valueOf(value);
    }

    @Override
    public Tag createShort(short value) {
        return ShortTag.valueOf(value);
    }

    @Override
    public Tag createInt(int value) {
        return IntTag.valueOf(value);
    }

    @Override
    public Tag createLong(long value) {
        return LongTag.valueOf(value);
    }

    @Override
    public Tag createFloat(float value) {
        return FloatTag.valueOf(value);
    }

    @Override
    public Tag createDouble(double value) {
        return DoubleTag.valueOf(value);
    }

    @Override
    public Tag createBoolean(boolean value) {
        return ByteTag.valueOf(value);
    }

    @Override
    public DataResult<String> getStringValue(Tag tag) {
        return tag instanceof StringTag s ? DataResult.success(s.getAsString()) : DataResult.error(() -> "Not a string");
    }

    @Override
    public Tag createString(String value) {
        return StringTag.valueOf(value);
    }

    @Override
    public DataResult<Tag> mergeToList(Tag list, Tag value) {
        HorizonListCollectors.ListCollector collector = HorizonListCollectors.collector(list);
        if (collector == null) return DataResult.error(() -> "mergeToList called with not a list: " + list, list);
        return DataResult.success(collector.accept(value).result());
    }

    @Override
    public DataResult<Tag> mergeToList(Tag list, List<Tag> values) {
        HorizonListCollectors.ListCollector collector = HorizonListCollectors.collector(list);
        if (collector == null) return DataResult.error(() -> "mergeToList called with not a list: " + list, list);
        for (Tag value : values) collector = collector.accept(value);
        return DataResult.success(collector.result());
    }

    @Override
    public DataResult<Tag> mergeToMap(Tag map, Tag key, Tag value) {
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) return DataResult.error(() -> "mergeToMap called with not a map: " + map, map);
        if (!(key instanceof StringTag)) return DataResult.error(() -> "key is not a string: " + key, map);
        CompoundTag out = map instanceof CompoundTag c ? c.horizonShallowCopy() : new CompoundTag();
        out.put(key.getAsString(), value);
        return DataResult.success(out);
    }

    @Override
    public DataResult<Tag> mergeToMap(Tag map, MapLike<Tag> values) {
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) return DataResult.error(() -> "mergeToMap called with not a map: " + map, map);
        CompoundTag out = map instanceof CompoundTag c ? c.horizonShallowCopy() : new CompoundTag();
        List<Tag> missed = new ArrayList<>();
        values.entries().forEach(pair -> {
            Tag key = pair.getFirst();
            if (key instanceof StringTag) out.put(key.getAsString(), pair.getSecond());
            else missed.add(key);
        });
        return !missed.isEmpty() ? DataResult.error(() -> "some keys are not strings: " + missed, out) : DataResult.success(out);
    }

    @Override
    public DataResult<Tag> mergeToMap(Tag map, Map<Tag, Tag> values) {
        if (!(map instanceof CompoundTag) && !(map instanceof EndTag)) return DataResult.error(() -> "mergeToMap called with not a map: " + map, map);
        CompoundTag out = map instanceof CompoundTag c ? c.horizonShallowCopy() : new CompoundTag();
        List<Tag> missed = new ArrayList<>();
        for (Map.Entry<Tag, Tag> entry : values.entrySet()) {
            Tag key = entry.getKey();
            if (key instanceof StringTag) out.put(key.getAsString(), entry.getValue());
            else missed.add(key);
        }
        return !missed.isEmpty() ? DataResult.error(() -> "some keys are not strings: " + missed, out) : DataResult.success(out);
    }

    @Override
    public DataResult<Stream<Pair<Tag, Tag>>> getMapValues(Tag tag) {
        if (!(tag instanceof CompoundTag c)) return DataResult.error(() -> "Not a map: " + tag);
        return DataResult.success(c.horizonEntries().stream().map(e -> Pair.of(createString(e.getKey()), e.getValue())));
    }

    @Override
    public DataResult<Consumer<BiConsumer<Tag, Tag>>> getMapEntries(Tag tag) {
        if (!(tag instanceof CompoundTag c)) return DataResult.error(() -> "Not a map: " + tag);
        return DataResult.success(consumer -> {
            for (Map.Entry<String, Tag> e : c.horizonEntries()) consumer.accept(createString(e.getKey()), e.getValue());
        });
    }

    @Override
    public DataResult<MapLike<Tag>> getMap(Tag tag) {
        if (!(tag instanceof CompoundTag c)) return DataResult.error(() -> "Not a map: " + tag);
        return DataResult.success(new MapLike<Tag>() {
            @Override
            public Tag get(Tag key) {
                return c.get(key.getAsString());
            }

            @Override
            public Tag get(String key) {
                return c.get(key);
            }

            @Override
            public Stream<Pair<Tag, Tag>> entries() {
                return c.horizonEntries().stream().map(e -> Pair.of(createString(e.getKey()), e.getValue()));
            }

            @Override
            public String toString() {
                return "MapLike[" + c + "]";
            }
        });
    }

    /** Observed: each key's text (getAsString), the last value of a key kept. */
    @Override
    public Tag createMap(Stream<Pair<Tag, Tag>> map) {
        CompoundTag c = new CompoundTag();
        map.forEach(p -> c.put(p.getFirst().getAsString(), p.getSecond()));
        return c;
    }

    @Override
    public DataResult<Stream<Tag>> getStream(Tag tag) {
        if (tag instanceof ListTag l && l.getElementType() == 10) return DataResult.success(l.stream().map(t -> HorizonListCollectors.unwrapped((CompoundTag) t)));
        if (tag instanceof CollectionTag<?> c) return DataResult.success(c.stream().map(t -> (Tag) t));
        return DataResult.error(() -> "Not a list");
    }

    @Override
    public DataResult<Consumer<Consumer<Tag>>> getList(Tag tag) {
        if (tag instanceof ListTag l && l.getElementType() == 10) {
            return DataResult.success(consumer -> {
                for (Tag t : l) consumer.accept(HorizonListCollectors.unwrapped((CompoundTag) t));
            });
        }
        if (tag instanceof CollectionTag<?> c) {
            return DataResult.success(consumer -> {
                for (Tag t : c) consumer.accept(t);
            });
        }
        return DataResult.error(() -> "Not a list: " + tag);
    }

    @Override
    public DataResult<ByteBuffer> getByteBuffer(Tag tag) {
        return tag instanceof ByteArrayTag b ? DataResult.success(ByteBuffer.wrap(b.getAsByteArray())) : DynamicOps.super.getByteBuffer(tag);
    }

    /** Observed: the buffer's whole array, whatever its position. */
    @Override
    public Tag createByteList(ByteBuffer input) {
        if (input.hasArray()) return new ByteArrayTag(input.array());
        ByteBuffer whole = input.duplicate().clear();
        byte[] array = new byte[whole.capacity()];
        whole.get(array, 0, array.length);
        return new ByteArrayTag(array);
    }

    @Override
    public DataResult<IntStream> getIntStream(Tag tag) {
        return tag instanceof IntArrayTag i ? DataResult.success(IntStream.of(i.getAsIntArray())) : DynamicOps.super.getIntStream(tag);
    }

    @Override
    public Tag createIntList(IntStream input) {
        return new IntArrayTag(input.toArray());
    }

    @Override
    public DataResult<LongStream> getLongStream(Tag tag) {
        return tag instanceof LongArrayTag l ? DataResult.success(LongStream.of(l.getAsLongArray())) : DynamicOps.super.getLongStream(tag);
    }

    @Override
    public Tag createLongList(LongStream input) {
        return new LongArrayTag(input.toArray());
    }

    @Override
    public Tag createList(Stream<Tag> input) {
        HorizonListCollectors.ListCollector collector = new HorizonListCollectors.Initial();
        for (Tag t : input.toList()) collector = collector.accept(t);
        return collector.result();
    }

    @Override
    public Tag remove(Tag tag, String key) {
        if (!(tag instanceof CompoundTag c)) return tag;
        CompoundTag copy = c.horizonShallowCopy();
        copy.remove(key);
        return copy;
    }

    @Override
    public String toString() {
        return "NBT";
    }

    @Override
    public RecordBuilder<Tag> mapBuilder() {
        return new NbtRecordBuilder(this);
    }

    /** Observed: the builder's entries put into a copy of a compound prefix, or alone for the empty value (or none). */
    static final class NbtRecordBuilder extends RecordBuilder.AbstractStringBuilder<Tag, CompoundTag> {
        NbtRecordBuilder(NbtOps ops) {
            super(ops);
        }

        @Override
        protected CompoundTag initBuilder() {
            return new CompoundTag();
        }

        @Override
        protected CompoundTag append(String key, Tag value, CompoundTag builder) {
            builder.put(key, value);
            return builder;
        }

        @Override
        protected DataResult<Tag> build(CompoundTag builder, Tag prefix) {
            if (prefix == null || prefix == EndTag.INSTANCE) return DataResult.success(builder);
            if (!(prefix instanceof CompoundTag c)) return DataResult.error(() -> "mergeToMap called with not a map: " + prefix, prefix);
            CompoundTag out = c.horizonShallowCopy();
            for (Map.Entry<String, Tag> e : builder.horizonEntries()) out.put(e.getKey(), e.getValue());
            return DataResult.success(out);
        }
    }
}
