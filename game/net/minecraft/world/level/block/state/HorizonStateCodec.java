package net.minecraft.world.level.block.state;

import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.Property;

/** Not the game's: a block's state by its properties' values, each by its name (observed: CodecRunProbe): one that isn't there, isn't a text or isn't one of its values leaves the default's; none is written for a block without any. */
final class HorizonStateCodec extends MapCodec<BlockState> {
    private static final String PROPERTIES = "Properties";
    private final Block block;

    HorizonStateCodec(Block block) {
        this.block = block;
    }

    @Override
    public <T> Stream<T> keys(DynamicOps<T> ops) {
        return Stream.of(ops.createString(PROPERTIES));
    }

    @Override
    public <T> DataResult<BlockState> decode(DynamicOps<T> ops, MapLike<T> input) {
        // A block of the game's, met while no world said its states, gets them.
        BlockState state = block.horizonOther() ? net.minecraft.world.level.block.HorizonGameBlocks.state(String.valueOf(block.horizonId())) : block.defaultBlockState();
        T given = input.get(PROPERTIES);
        MapLike<T> values = given == null ? null : ops.getMap(given).result().orElse(null);
        if (values == null) return DataResult.success(state);
        for (Property<?> property : state.getValues().keySet()) {
            T value = values.get(property.getName());
            if (value != null) state = with(state, property, ops.getStringValue(value).result().orElse(null));
        }
        return DataResult.success(state);
    }

    private static <V extends Comparable<V>> BlockState with(BlockState state, Property<V> property, String value) {
        return value == null ? state : property.getValue(value).map(v -> state.setValue(property, v)).orElse(state);
    }

    @Override
    public <T> RecordBuilder<T> encode(BlockState state, DynamicOps<T> ops, RecordBuilder<T> prefix) {
        if (state.getValues().isEmpty()) return prefix;
        RecordBuilder<T> all = ops.mapBuilder();
        for (Map.Entry<Property<?>, Comparable<?>> e : state.getValues().entrySet()) all.add(e.getKey().getName(), ops.createString(name(e.getKey(), e.getValue())));
        return prefix.add(PROPERTIES, all.build(ops.empty()));
    }

    @SuppressWarnings("unchecked")
    private static <V extends Comparable<V>> String name(Property<V> property, Comparable<?> value) {
        return property.getName((V) value);
    }

    @Override
    public String toString() {
        return "StateCodec[" + block + "]";
    }
}
