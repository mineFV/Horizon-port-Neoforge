package com.example.libmod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.example.carried.CarriedTool;
import org.example.openlib.AbstractProcessor;
import org.example.openlib.Calc;
import org.example.openlib.Containers;
import org.example.openlib.CycleA;
import org.example.openlib.CycleB;
import org.example.openlib.Key;
import org.example.openlib.Lambdas;
import org.example.openlib.NativeAndReflect;
import org.example.openlib.Op;
import org.example.openlib.OpenContract;
import org.example.openlib.OpenFailure;
import org.example.openlib.Point;
import org.example.openlib.RangeIter;
import org.example.openlib.StringProcessor;
import org.joml.VectorHelper;

/** Test mod exercising open libraries from --server, carried jars, and model precedence. */
@Mod("libmod")
public final class LibMod {
    public LibMod(IEventBus bus) {
        // Touches an open library during mod construction so port sees it too.
        int init = CycleA.read();
        if (init < 0) throw new IllegalStateException();
    }

    public static String all() {
        StringBuilder out = new StringBuilder();

        // 1. Interfaces with default, private, private static, and static methods (mod implements & calls).
        OpenContract modA = new ModContract(5);
        OpenContract modB = new ModContract(-2);
        OpenContract lambdaC = x -> x * 4;
        out.append("contract.a=").append(modA.label(10)).append('\n');
        out.append("contract.b=").append(modB.label(10)).append('\n');
        out.append("contract.lambda=").append(lambdaC.label(7)).append('\n');
        out.append("contract.combine=").append(OpenContract.combine(modA, lambdaC, 6)).append('\n');

        // 2. Generic abstract bases with bridges and callbacks into mod.
        AbstractProcessor<String, Integer> sp = new StringProcessor("str", 3);
        AbstractProcessor<Integer, String> mp = new ModProcessor("mod", "px");
        out.append("proc.str=").append(sp.runAndFormat("hello")).append('\n');
        out.append("proc.str.null=").append(sp.runAndFormat(null)).append('\n');
        out.append("proc.mod=").append(mp.runAndFormat(21)).append('\n');
        out.append("proc.mod.null=").append(mp.runAndFormat(null)).append('\n');
        out.append("proc.str.hook=").append(sp.runWithHook("world", v -> v + 100)).append('\n');
        out.append("proc.mod.hook=").append(mp.runWithHook(9, s -> "[" + s + "]")).append('\n');

        // 3. Nested, inner, local, anonymous classes, arrays of library types, varargs.
        Containers cont = new Containers(11);
        out.append("inner=").append(cont.makeInner(7).total()).append('\n');
        out.append("localAnon=").append(cont.localAndAnonymous(4)).append('\n');
        Containers.Nested[] arr = Containers.makeArray(3, 5, 7, 11);
        out.append("array.len=").append(arr.length).append('\n');
        out.append("array.sum=").append(Containers.sumArray(arr)).append('\n');
        out.append("array.varargs=").append(Containers.sumArray(new Containers.Nested(2), new Containers.Nested(9))).append('\n');
        Containers.Nested[][] grid = Containers.makeGrid(3, 4);
        out.append("grid=").append(grid.length).append('x').append(grid[0].length).append(':')
                .append(grid[2][3].value).append('/').append(grid[1][2].doubled()).append('\n');

        // 4. Lambdas, method references (static, constructor, bound), callbacks.
        int applied = Lambdas.applyAll(4,
                Lambdas.makeAdder(3),
                Lambdas.staticRef(),
                x -> x - 5,
                x -> modA.base(x));
        out.append("lambdas.apply=").append(applied).append('\n');
        out.append("lambdas.fold=").append(Lambdas.fold(new int[] {2, 3, 5, 7}, 1, (a, b) -> a * b)).append('\n');
        Containers.Nested fromCtor = Lambdas.ctorRef().apply(19);
        out.append("lambdas.ctor=").append(fromCtor.value).append('/').append(Lambdas.boundRef(fromCtor).get()).append('\n');

        // 5. Enums with bodies and switch on them.
        for (Op op : Op.values()) {
            out.append("enum.").append(op.name()).append('=').append(Op.describe(op))
                    .append(':').append(op.apply(12L, 5L)).append('\n');
        }
        out.append("enum.valueOf=").append(Op.valueOf("MUL").apply(6L, 7L)).append('\n');

        // 6. Records.
        Point p1 = new Point(3, 4L, 2.5, "origin");
        Point p2 = new Point(3, 4L, 2.5, "origin");
        Point p3 = p1.translate(2, -1L);
        out.append("record.str=").append(p1).append('\n');
        out.append("record.eq=").append(p1.equals(p2)).append('/').append(p1.equals(p3)).append('\n');
        out.append("record.hash=").append(p1.hashCode() == p2.hashCode()).append(':').append(p1.hashCode()).append('\n');
        out.append("record.norm=").append(p3.normSq()).append('\n');

        // 7. Interdependent static initializers.
        out.append("cycle=").append(CycleA.FIRST).append(',').append(CycleB.SEEN_AFTER)
                .append(',').append(CycleB.VALUE).append(',').append(CycleA.FROM_B).append(',').append(CycleA.AFTER).append('\n');

        // 8. Exceptions of the library thrown through the mod and caught there.
        for (int n : new int[] {4, 0, -7}) {
            out.append("exc.").append(n).append('=').append(catchOpen(n)).append('\n');
        }

        // 9. clone, equals, hashCode used by model's HashMap.
        Key k1 = new Key("alpha", 1);
        Key k2 = k1.clone();
        k2.rank = 2;
        out.append("clone=").append(k1).append('/').append(k2).append('/').append(k1 == k2).append('\n');
        Map<Key, String> hmap = new HashMap<>();
        hmap.put(new Key("a", 1), "one");
        hmap.put(new Key("b", 2), "two");
        hmap.put(new Key("a", 1), "ONE");
        out.append("hashmap.size=").append(hmap.size()).append('\n');
        out.append("hashmap.a1=").append(hmap.get(new Key("a", 1))).append('\n');
        out.append("hashmap.b2=").append(hmap.get(new Key("b", 2))).append('\n');
        out.append("hashmap.miss=").append(hmap.get(new Key("c", 3))).append('\n');

        // 10. Custom Iterator / Iterable.
        StringBuilder itBuf = new StringBuilder();
        for (Key k : new RangeIter("r", 1, 10, 2)) {
            if (itBuf.length() > 0) itBuf.append(',');
            itBuf.append(k);
        }
        out.append("iter=").append(itBuf).append('\n');
        Iterator<Key> emptyIt = new RangeIter("e", 5, 5, 1).iterator();
        String exhausted;
        try {
            emptyIt.next();
            exhausted = "unexpected";
        } catch (java.util.NoSuchElementException e) {
            exhausted = e.getMessage();
        }
        out.append("iter.empty=").append(exhausted).append('\n');

        // 11. Comparator given to TreeMap.
        TreeMap<Key, Integer> tmap = new TreeMap<>(Key.byRankThenGroup());
        tmap.put(new Key("z", 3), 30);
        tmap.put(new Key("a", 3), 31);
        tmap.put(new Key("m", 1), 10);
        tmap.put(new Key("b", 2), 20);
        tmap.put(new Key("a", 3), 32);
        StringBuilder tmBuf = new StringBuilder();
        for (Map.Entry<Key, Integer> e : tmap.entrySet()) {
            if (tmBuf.length() > 0) tmBuf.append(';');
            tmBuf.append(e.getKey()).append('=').append(e.getValue());
        }
        out.append("treemap=").append(tmBuf).append('\n');

        // 12. String switches, long & double arithmetic, varargs.
        for (String w : new String[] {"alpha", "beta", "gamma", "delta", "omega", "", "other"}) {
            out.append("switch.").append(w).append('=').append(Calc.wordScore(w)).append('\n');
        }
        out.append("long.edge=").append(Calc.mixLongs(Long.MIN_VALUE, -1L, 7)).append('\n');
        out.append("long.zero=").append(Calc.mixLongs(1234567890123L, 0L, 13)).append('\n');
        out.append("double.edge=").append(Calc.mixDoubles(-0.0, 0.0)).append('/')
                .append(Calc.mixDoubles(Double.NaN, 1.5)).append('/')
                .append(Calc.mixDoubles(Double.POSITIVE_INFINITY, 2.0)).append('\n');
        out.append("varargs.d=").append(Calc.joinWeighted("|", 1.25, -3.5, 0.5, 4.0)).append('\n');

        // 13. Carried jar carrying a nested jar (v2.0 wins over v1.0) and a carried ServiceLoader service.
        out.append("carried=").append(CarriedTool.run(7)).append('\n');

        // 14. Seeded random cases: 180+ more lines covering ops, arithmetic, maps, records, contracts, switches.
        Random rng = new Random(0x5EED_CAFE_1234L);
        String[] words = {"alpha", "beta", "gamma", "delta", "omega", "", "foo", "barbaz"};
        Op[] ops = Op.values();
        for (int i = 0; i < 180; i++) {
            long a = rng.nextLong();
            long b = rng.nextInt(10) == 0 ? 0L : rng.nextLong();
            int shift = rng.nextInt(128);
            Op op = ops[rng.nextInt(ops.length)];
            double da = (rng.nextInt(200) - 100) / 4.0;
            double db = rng.nextInt(15) == 0 ? 0.0 : (rng.nextInt(200) - 100) / 8.0;
            String w = words[rng.nextInt(words.length)];
            int cval = modA.compute(rng.nextInt(50) - 25);
            Point pt = new Point(rng.nextInt(20), a & 0xFFFFL, da, w);
            out.append("rand.").append(i).append('=')
                    .append(op.apply(a, b)).append(',')
                    .append(Calc.mixLongs(a, b, shift)).append(',')
                    .append(Calc.mixDoubles(da, db)).append(',')
                    .append(Calc.wordScore(w)).append(',')
                    .append(cval).append(',')
                    .append(pt.hashCode()).append(',')
                    .append(CarriedTool.run(i % 13)).append('\n');
        }
        return out.toString();
    }

    private static String catchOpen(int n) {
        try {
            return "ok:" + OpenFailure.checkPositive(n);
        } catch (OpenFailure.Detailed d) {
            return "detailed:" + d.code() + ":" + d.getMessage() + ":" + d.detail();
        } catch (OpenFailure e) {
            return "failure:" + e.code() + ":" + e.getMessage();
        }
    }

    // ---- methods exercising refusals (translated with --refuse-when-run, dropped without it) ----

    public static int nativeSafe(int x) {
        return NativeAndReflect.maybeNative(false, x);
    }

    public static int nativeRun(int x) {
        return NativeAndReflect.maybeNative(true, x);
    }

    public static int reflectSafe(int x) {
        return NativeAndReflect.maybeReflect(false, x);
    }

    public static int reflectRun(int x) {
        return NativeAndReflect.maybeReflect(true, x);
    }

    public static int modelWins(int x, int y) {
        return VectorHelper.readX(x, y);
    }

    public static int missingModelMethod(int x, int y) {
        return VectorHelper.readSum(x, y);
    }
}
