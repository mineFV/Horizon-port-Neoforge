package com.example.numbers;

import java.nio.ByteBuffer;
import java.util.function.Supplier;

/**
 * Made up for the translator's tests: java.nio.ByteBuffer (the library model's, beside the JDK's): allocated and
 * wrapped, read and written at its position and at an index, duplicated and sliced, compared, and what it throws.
 * Each case answers with a text, so that `NumbersCheck` and `numbers_check.rs` can compare them.
 */
public final class Buffers {
    private Buffers() {}

    static String tried(Supplier<Object> s) {
        try {
            return String.valueOf(s.get());
        } catch (RuntimeException e) {
            return e.getClass().getName() + ": " + e.getMessage();
        }
    }

    static String state(ByteBuffer b) {
        return b + " " + b.position() + " " + b.limit() + " " + b.capacity() + " " + b.remaining() + " " + b.hasRemaining();
    }

    public static String buffers(int n) {
        StringBuilder o = new StringBuilder();
        switch (n) {
            case 0 -> {
                ByteBuffer b = ByteBuffer.allocate(4);
                o.append(state(b)).append(" | ");
                b.put((byte) 1).put((byte) -2).put((byte) 127);
                o.append(state(b)).append(" | ");
                b.flip();
                o.append(state(b)).append(' ').append(b.get()).append(' ').append(b.get()).append(' ').append(state(b)).append(' ').append(b.hashCode());
            }
            case 1 -> {
                byte[] a = {10, 20, 30, 40, 50};
                ByteBuffer b = ByteBuffer.wrap(a, 1, 2);
                o.append(state(b)).append(' ').append(b.get()).append(' ').append(b.get(4)).append(' ').append(b.arrayOffset()).append(' ').append(b.hasArray())
                        .append(' ').append(b.array() == a).append(' ').append(b.isDirect()).append(' ').append(b.isReadOnly());
                b.put(0, (byte) 9);
                o.append(' ').append(a[0]).append(' ').append(state(ByteBuffer.wrap(a)));
            }
            case 2 -> {
                byte[] a = {1, 2, 3, 4, 5, 6};
                ByteBuffer b = ByteBuffer.wrap(a);
                b.position(2);
                b.limit(5);
                ByteBuffer d = b.duplicate(), s = b.slice();
                o.append(state(d)).append(" | ").append(state(s)).append(' ').append(s.get(0)).append(' ').append(s.arrayOffset()).append(" | ");
                s.put(1, (byte) 44);
                d.position(0);
                o.append(a[3]).append(' ').append(d.get()).append(' ').append(state(b)).append(' ').append(state(d));
            }
            case 3 -> {
                ByteBuffer b = ByteBuffer.allocate(2);
                o.append(tried(() -> b.get(2))).append(" | ").append(tried(() -> b.get(-1))).append(" | ").append(tried(() -> b.position(3))).append(" | ")
                        .append(tried(() -> b.position(-1))).append(" | ").append(tried(() -> b.limit(5))).append(" | ").append(tried(() -> b.limit(-2))).append(" | ")
                        .append(tried(() -> b.reset())).append(" | ").append(tried(() -> ByteBuffer.allocate(-1))).append(" | ")
                        .append(tried(() -> ByteBuffer.wrap(new byte[3], 2, 5))).append(" | ").append(tried(() -> ByteBuffer.wrap(new byte[3], -1, 1))).append(" | ")
                        .append(tried(() -> b.put(5, (byte) 1)));
                b.position(2);
                o.append(" | ").append(tried(() -> b.get())).append(" | ").append(tried(() -> b.put((byte) 1)));
            }
            case 4 -> {
                ByteBuffer x = ByteBuffer.wrap(new byte[] {1, 2, 3}), y = ByteBuffer.wrap(new byte[] {9, 1, 2, 3}, 1, 3), z = ByteBuffer.wrap(new byte[] {1, 2, 4});
                ByteBuffer w = ByteBuffer.wrap(new byte[] {1, 2}), v = ByteBuffer.wrap(new byte[] {-1, 2, 3});
                o.append(x.equals(y)).append(' ').append(x.hashCode() == y.hashCode()).append(' ').append(x.equals(z)).append(' ').append(x.compareTo(y)).append(' ')
                        .append(x.compareTo(z)).append(' ').append(z.compareTo(x)).append(' ').append(x.compareTo(w)).append(' ').append(w.compareTo(x)).append(' ')
                        .append(x.compareTo(v)).append(' ').append(x.equals("x")).append(' ').append(x.hashCode()).append(' ').append(v.hashCode()).append(' ')
                        .append(ByteBuffer.allocate(0).hashCode());
            }
            case 5 -> {
                ByteBuffer b = ByteBuffer.wrap(new byte[] {1, 2, 3, 4, 5});
                byte[] into = new byte[6];
                b.get(into, 1, 3);
                o.append(java.util.Arrays.toString(into)).append(' ').append(state(b)).append(" | ");
                o.append(tried(() -> b.get(new byte[4]))).append(' ').append(state(b)).append(" | ").append(tried(() -> b.get(into, 4, 3))).append(" | ");
                b.position(0);
                b.put(new byte[] {7, 8, 9}, 1, 2);
                o.append(java.util.Arrays.toString(b.array())).append(' ').append(state(b)).append(" | ").append(tried(() -> b.put(new byte[4])));
                b.get(new byte[0]);
                o.append(' ').append(state(b));
            }
            case 6 -> {
                ByteBuffer b = ByteBuffer.allocate(8);
                b.position(3);
                b.mark();
                b.position(6);
                b.reset();
                o.append(state(b)).append(' ');
                b.mark();
                b.limit(2);
                o.append(state(b)).append(' ').append(tried(() -> b.reset())).append(' ');
                b.clear();
                b.position(5);
                b.mark();
                b.rewind();
                o.append(state(b)).append(' ').append(tried(() -> b.reset())).append(' ');
                b.position(4);
                b.flip();
                o.append(state(b)).append(' ').append(tried(() -> b.reset()));
            }
            default -> o.append("");
        }
        return o.toString();
    }
}
