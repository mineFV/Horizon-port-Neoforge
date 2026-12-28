package net.minecraft.network.codec;

/**
 * Not the game's: what the network's codecs are here. No network is modelled: a buffer holds values, not bytes (io.netty.buffer.HorizonValues), those the game's format writes one by one: a number, a
 * text, a UUID. A codec made of others (composite, optional, list, dispatch) encodes with each of them in the game's order (observed: StreamCodecProbe); one of a value the game writes in many parts (a
 * stack, its components) hands it over whole, a stack or a tag a copy of it.
 */
public final class HorizonStreamCodecs {
    private HorizonStreamCodecs() {}

    /** What a buffer holds. */
    static io.netty.buffer.HorizonValues held(Object buffer, String made) {
        if (buffer instanceof io.netty.buffer.ByteBuf bytes) return bytes.horizonValues;
        throw new UnsupportedOperationException("the network isn't modelled (horizon-port-neoforge): " + made);
    }

    @SuppressWarnings("unchecked")
    static <T> T taken(Object buffer) {
        return (T) held(buffer, "a value").take();
    }

    static int number(Object buffer) {
        return (Integer) held(buffer, "a number").take();
    }

    static void number(Object buffer, int number) {
        held(buffer, "a number").add(number);
    }

    /** A codec of one value, handed over as it is: what made it. */
    public static final class Opaque<B, V> implements StreamCodec<B, V> {
        private final String made;

        public Opaque(String made) {
            this.made = made;
        }

        @Override
        @SuppressWarnings("unchecked")
        public V decode(B input) {
            return (V) held(input, made).take();
        }

        @Override
        public void encode(B output, V value) {
            Object own = value;
            if (value instanceof net.minecraft.world.item.ItemStack stack) own = stack.copy();
            else if (value instanceof net.neoforged.neoforge.fluids.FluidStack stack) own = stack.copy();
            else if (value instanceof net.minecraft.nbt.CompoundTag tag) own = tag.copy();
            held(output, made).add(own);
        }

        @Override
        public String toString() {
            return "StreamCodec[" + made + "]";
        }
    }

    /** One made of what encodes and what decodes. */
    public static final class Made<B, V> implements StreamCodec<B, V> {
        private final StreamEncoder<B, V> encoder;
        private final StreamDecoder<B, V> decoder;

        public Made(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
            this.encoder = encoder;
            this.decoder = decoder;
        }

        @Override
        public V decode(B input) {
            return decoder.decode(input);
        }

        @Override
        public void encode(B output, V value) {
            encoder.encode(output, value);
        }
    }

    /** One for a kind of value, taken for one of what holds them all (dispatch), its buffer a kind of theirs. */
    @SuppressWarnings("unchecked")
    static <B, U> StreamCodec<B, U> of(StreamCodec<? super B, ? extends U> codec) {
        return (StreamCodec<B, U>) (StreamCodec<?, ?>) codec;
    }

    /** So many, then each. */
    static <B, V, C extends java.util.Collection<V>> StreamCodec<B, C> collection(java.util.function.IntFunction<C> maker, StreamCodec<? super B, V> codec, int max) {
        return new Made<>((buffer, values) -> {
            if (values.size() > max) throw new io.netty.handler.codec.EncoderException(values.size() + " elements exceeded max size of: " + max);
            number(buffer, values.size());
            for (V value : values) codec.encode(buffer, value);
        }, buffer -> {
            int size = number(buffer);
            if (size > max) throw new io.netty.handler.codec.DecoderException(size + " elements exceeded max size of: " + max);
            C values = maker.apply(Math.min(size, 65536));
            for (int i = 0; i < size; i++) values.add(codec.decode(buffer));
            return values;
        });
    }

    /** So many, then each key and its value. */
    static <B, K, V, M extends java.util.Map<K, V>> StreamCodec<B, M> map(java.util.function.IntFunction<? extends M> maker, StreamCodec<? super B, K> key, StreamCodec<? super B, V> value, int max) {
        return new Made<>((buffer, values) -> {
            if (values.size() > max) throw new io.netty.handler.codec.EncoderException(values.size() + " elements exceeded max size of: " + max);
            number(buffer, values.size());
            for (java.util.Map.Entry<K, V> e : values.entrySet()) {
                key.encode(buffer, e.getKey());
                value.encode(buffer, e.getValue());
            }
        }, buffer -> {
            int size = number(buffer);
            if (size > max) throw new io.netty.handler.codec.DecoderException(size + " elements exceeded max size of: " + max);
            M values = maker.apply(Math.min(size, 65536));
            for (int i = 0; i < size; i++) {
                K k = key.decode(buffer);
                values.put(k, value.decode(buffer));
            }
            return values;
        });
    }

    /** Whether there is one, then it. */
    static <B, V> StreamCodec<B, java.util.Optional<V>> optional(StreamCodec<B, V> codec) {
        return new Made<>((buffer, value) -> {
            held(buffer, "optional").add(value.isPresent());
            if (value.isPresent()) codec.encode(buffer, value.get());
        }, buffer -> (Boolean) held(buffer, "optional").take() ? java.util.Optional.of(codec.decode(buffer)) : java.util.Optional.empty());
    }
}
