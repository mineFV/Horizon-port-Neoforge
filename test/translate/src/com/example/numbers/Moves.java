package com.example.numbers;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Corner cases for reference moves, borrowed parameters, atomic primitive fields/arrays, and final leaf fields:
 * a local taken in a loop with a handler, a parameter reassigned, an int/long field shared between two threads,
 * and every kind of array (plus object clones across small/large layouts).
 */
public final class Moves {
    private Moves() {}

    static final class Link {
        final String label;
        Link next;

        Link(String label) {
            this.label = label;
        }
    }

    static final class Shared {
        final String tag;
        int data;
        int flag;
        long sum;

        Shared(String tag) {
            this.tag = tag;
        }
    }

    static final class BigObj implements Cloneable {
        int i0, i1, i2, i3, i4;
        long j0, j1, j2;
        final String f0;
        final int[] f1;
        Object a0, a1, a2, a3, a4, a5;

        BigObj(String f0, int[] f1) {
            this.f0 = f0;
            this.f1 = f1;
        }

        BigObj copy() throws CloneNotSupportedException {
            return (BigObj) clone();
        }
    }

    private static final String STATIC_FINAL = "sf";
    private static final int[] STATIC_INTS = {3, 1, 4};

    private static String maybeThrow(Link x, int i) {
        if (i % 2 == 1) throw new IllegalStateException("odd:" + x.label);
        return x.label;
    }

    /** A Ref local live across a loop and read in catch/finally, alongside dead locals, self-links, and dup/astore. */
    public static String loopHandler(int n) {
        StringBuilder out = new StringBuilder();
        Link kept = new Link("kept");
        for (int i = 0; i < n; i++) {
            Link step = new Link("s" + i);
            Link dead = new Link("d" + i);
            // Self-reference into own field right before dead goes out of scope (borrows and moves in one statement).
            dead.next = dead;
            String got;
            try {
                got = maybeThrow(step, i) + "/" + kept.label;
                if (i == 2) {
                    Link local = kept;
                    out.append(local.label).append('!');
                }
            } catch (IllegalStateException e) {
                got = "caught:" + step.label + ":" + kept.label + ":" + e.getMessage();
            } finally {
                out.append('[').append(kept.label).append(']');
            }
            out.append(got).append(';');
        }
        return out.toString();
    }

    private static String swapAndReassign(String a, String b, int n) {
        for (int i = 0; i < n; i++) {
            String t = a;
            a = b + i;
            b = t;
        }
        return a + "|" + b;
    }

    private synchronized String syncedReassign(String a, int n) {
        if (n > 0) a = a + ":" + n;
        return a;
    }

    /** Parameters reassigned in a static loop and in a synchronized instance method. */
    public static String reassigned(int n) {
        Moves m = new Moves();
        return swapAndReassign("x", "y", n) + " " + m.syncedReassign("p", n) + " " + m.syncedReassign("q", 0);
    }

    /** Two threads handing values through plain int/long fields (Acquire/Release) plus Atomic* classes. */
    public static String twoThreads(int rounds) throws InterruptedException {
        Shared s = new Shared("ok");
        AtomicInteger ai = new AtomicInteger(0);
        AtomicLong al = new AtomicLong(0);
        AtomicBoolean ab = new AtomicBoolean(false);
        AtomicReference<String> ar = new AtomicReference<>("init");
        Thread writer = new Thread(() -> {
            for (int i = 1; i <= rounds; i++) {
                while (s.flag != 0) {}
                s.data = i;
                s.flag = 1;
                ai.getAndAdd(1);
                al.getAndAdd(i);
            }
            ab.compareAndSet(false, true);
            ar.compareAndSet("init", "done");
        });
        Thread reader = new Thread(() -> {
            for (int i = 1; i <= rounds; i++) {
                while (s.flag != 1) {}
                s.sum += s.data;
                s.flag = 0;
                ai.getAndAdd(2);
            }
        });
        writer.start();
        reader.start();
        writer.join();
        reader.join();
        return s.tag + " " + s.sum + " " + ai.get() + " " + al.get() + " " + ab.get() + " " + ar.get() + " " + STATIC_FINAL + " " + STATIC_INTS[2];
    }

    /** Every primitive array kind, reference arrays, multi-dimensional arrays, clones, overlapping arraycopy, and BigObj clone. */
    public static String allArrays() throws CloneNotSupportedException {
        boolean[] zs = {true, false, true, false};
        byte[] bs = {-128, -1, 0, 127};
        char[] cs = {0, 'A', '\u00ff', '\uffff'};
        short[] ss = {-32768, -1, 0, 32767};
        int[] is = {Integer.MIN_VALUE, -5, 0, Integer.MAX_VALUE};
        long[] js = {Long.MIN_VALUE, -7L, 0L, Long.MAX_VALUE};
        float[] fs = {-0.0f, 1.5f, Float.NaN, Float.POSITIVE_INFINITY};
        double[] ds = {-0.0, -2.5, Double.NaN, Double.NEGATIVE_INFINITY};
        String[] as = {"a", null, "c", "d"};

        // Overlapping right-shift and left-shift arraycopy on each primitive kind and on references.
        System.arraycopy(zs, 0, zs, 1, 3);
        System.arraycopy(bs, 0, bs, 1, 3);
        System.arraycopy(cs, 0, cs, 1, 3);
        System.arraycopy(ss, 0, ss, 1, 3);
        System.arraycopy(is, 0, is, 1, 3);
        System.arraycopy(js, 0, js, 1, 3);
        System.arraycopy(fs, 1, fs, 0, 3);
        System.arraycopy(ds, 1, ds, 0, 3);
        System.arraycopy(as, 0, as, 1, 3);

        int[] isClone = is.clone();
        isClone[0] = 99;
        char[][] c2 = new char[2][3];
        c2[1][2] = 'Z';
        boolean[][] z2 = new boolean[2][2];
        z2[0][1] = true;

        String storeErr;
        try {
            Object[] oa = as;
            oa[0] = Integer.valueOf(1);
            storeErr = "ok";
        } catch (ArrayStoreException e) {
            storeErr = e.getClass().getSimpleName();
        }

        BigObj big = new BigObj("bf", is);
        big.i4 = 42;
        big.j2 = 999L;
        big.a5 = "end";
        BigObj big2 = big.copy();
        big2.i4 = 7;
        big2.a5 = "other";

        return Arrays.toString(zs) + " " + Arrays.toString(bs) + " " + (int) cs[0] + "," + (int) cs[2] + "," + (int) cs[3]
                + " " + Arrays.toString(ss) + " " + Arrays.toString(is) + " " + isClone[0]
                + " " + Arrays.toString(js) + " " + Float.floatToIntBits(fs[1]) + " " + Double.doubleToLongBits(ds[1])
                + " " + Arrays.toString(as) + " " + c2[1][2] + " " + z2[0][1] + " " + storeErr
                + " " + big.f0 + ":" + big.i4 + ":" + big.j2 + ":" + big.a5 + "/" + big2.f0 + ":" + big2.i4 + ":" + big2.j2 + ":" + big2.a5 + ":" + big2.f1[1];
    }
}
