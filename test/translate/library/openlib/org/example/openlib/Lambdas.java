package org.example.openlib;

import java.util.function.Function;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

/** Lambdas, method references (static, instance, constructor), and callbacks into callers. */
public final class Lambdas {
    private Lambdas() {}

    public static int applyAll(int start, IntUnaryOperator... ops) {
        int v = start;
        for (IntUnaryOperator op : ops) v = op.applyAsInt(v);
        return v;
    }

    public static int fold(int[] data, int init, IntBinaryOperator op) {
        int acc = init;
        for (int d : data) acc = op.applyAsInt(acc, d);
        return acc;
    }

    public static int triple(int x) {
        return x * 3;
    }

    public static IntUnaryOperator makeAdder(int k) {
        return x -> x + k;
    }

    public static IntUnaryOperator staticRef() {
        return Lambdas::triple;
    }

    public static Function<Integer, Containers.Nested> ctorRef() {
        return Containers.Nested::new;
    }

    public static Supplier<Integer> boundRef(Containers.Nested n) {
        return n::doubled;
    }
}
