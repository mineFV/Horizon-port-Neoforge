package io.netty.buffer;

import java.util.ArrayList;
import java.util.List;

/**
 * Not Netty's: what a buffer holds here. No network is between a server and its client in one program, so nothing is written in bytes: a buffer holds the values written, themselves, in their order,
 * and gives them back in that order to who reads as it was written. Their bytes (FriendlyByteBufUtil.writeCustomData) are an array that stands for them, known by itself, not by what is in it.
 */
public final class HorizonValues {
    private final List<Object> values = new ArrayList<>();
    private int next;

    public void add(Object value) {
        values.add(value);
    }

    public Object take() {
        if (next >= values.size()) throw new UnsupportedOperationException("a network buffer read past what was written in it (horizon-port-neoforge)");
        Object value = values.get(next++);
        return value instanceof Registered one ? one.value() : value;
    }

    /** Whether something is left to read. */
    public boolean more() {
        return next < values.size();
    }

    /** A value of a registry's, with which: its name is all another game needs of it (HorizonWire). */
    public record Registered(net.minecraft.resources.ResourceKey<?> registry, Object value) {
        @SuppressWarnings({"unchecked", "rawtypes"})
        net.minecraft.resources.ResourceLocation id() {
            return ((net.minecraft.core.Registry) net.neoforged.neoforge.registries.HorizonRegistries.registry(registry)).getKey(value);
        }
    }

    /** All it holds, in its order. */
    List<Object> all() {
        return new ArrayList<>(values);
    }

    private static final int MOST = 256;
    private static final List<byte[]> ARRAYS = new ArrayList<>();
    private static final List<HorizonValues> THEIRS = new ArrayList<>();

    /** An array that stands for all it holds: the last few are kept. */
    public byte[] bytes() {
        byte[] array = new byte[values.size()];
        synchronized (ARRAYS) {
            if (ARRAYS.size() >= MOST) {
                ARRAYS.remove(0);
                THEIRS.remove(0);
            }
            ARRAYS.add(array);
            THEIRS.add(this);
        }
        return array;
    }

    /** The values an array stands for; null for one of plain bytes. */
    static HorizonValues standsFor(byte[] array) {
        synchronized (ARRAYS) {
            for (int i = ARRAYS.size() - 1; i >= 0; i--) if (ARRAYS.get(i) == array) return THEIRS.get(i);
        }
        return null;
    }

    /** What such an array stands for, read from its start. */
    public static HorizonValues of(byte[] array) {
        synchronized (ARRAYS) {
            for (int i = ARRAYS.size() - 1; i >= 0; i--) {
                if (ARRAYS.get(i) != array) continue;
                HorizonValues again = new HorizonValues();
                again.values.addAll(THEIRS.get(i).values);
                return again;
            }
        }
        throw new UnsupportedOperationException("a network buffer over bytes that weren't written here isn't modelled (horizon-port-neoforge)");
    }
}
