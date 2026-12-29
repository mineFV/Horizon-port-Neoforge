import com.example.numbers.Boxes;
import com.example.numbers.Gathered;
import com.example.numbers.Numbers;
import com.example.numbers.Places;
import com.example.numbers.Shapes;
import com.example.numbers.Texts;
import com.example.numbers.Times;

/** Runs `Numbers` on the inputs `numbers_check.rs` gives its translation, and prints the results the same way. */
public final class NumbersCheck {
    static final int[] INTS = {0, 1, -1, 2, 7, 10, 11, -100, 1000000, 12345, -98765, Integer.MAX_VALUE, Integer.MIN_VALUE};
    static final long[] LONGS = {0, 1, -1, 27, 97, 1L << 40, -(1L << 50) + 3, Long.MAX_VALUE, Long.MIN_VALUE};
    static final float[] FLOATS = {0f, -0f, 1.5f, -1.5f, 2.5f, -2.5f, 0.49999997f, 3.4e38f, -7.25f, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, 1e-40f};
    static final double[] DOUBLES = {0d, -0d, 1.5, -2.5, 0.49999999999999994, 1e300, -3.75, 4.5e15, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 9.2e18, -9.3e18};

    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("paths")) {
            // Paths that aren't ASCII, which depend on the system's charset: run by the test in several environments.
            p("unicodePaths", "", com.example.numbers.Folders::unicode);
            return;
        }
        if (args.length > 0 && args[0].equals("today")) {
            // Now's date and time, which depend on the system's time zone: run by the test under several TZ.
            p("today", "", () -> Times.today(0));
            return;
        }
        if (args.length > 0 && args[0].equals("default")) {
            // The default locale's number formats: run by the test in several environments (lib/README.md).
            double[] dd = formatDoubles();
            for (int i = 0; i < dd.length; i++) {
                double d = dd[i];
                p("defaultFormat", i, () -> com.example.numbers.Formats.defaultDouble(d));
            }
            long[] ll = formatLongs();
            for (int i = 0; i < ll.length; i++) {
                long v = ll[i];
                p("defaultLong", i, () -> com.example.numbers.Formats.defaultLong(v));
            }
            p("defaultFacts", "", com.example.numbers.Formats::defaultFacts);
            return;
        }
        for (int a : INTS) {
            for (int b : INTS) {
                p("mix", a + " " + b, () -> Numbers.mix(a, b));
                p("div", a + " " + b, () -> Numbers.div(a, b));
                if (b != 0) p("floorMod", a + " " + b, () -> Numbers.floorMod(a, b));
                p("bounded", a + " " + b, () -> Numbers.bounded(1000L * a, b, 11));
                p("boundedLong", a + " " + b, () -> Numbers.boundedLong(a, -100, b));
            }
            for (int s : new int[] {0, 1, 5, 31, 32, 33, 63, 64, 65, -1}) {
                p("shl", a + " " + s, () -> Numbers.shl(a, s));
            }
            p("neg", a, () -> Numbers.neg(a));
            p("sign", a, () -> Numbers.sign(a));
            p("incBoth", a, () -> Numbers.incBoth(a));
            p("days", a, () -> Numbers.days(a));
            p("sparse", a, () -> Numbers.sparse(a));
            p("toByte", a, () -> Numbers.toByte(a));
            p("toChar", a, () -> (int) Numbers.toChar(a));
            p("toShort", a, () -> Numbers.toShort(a));
            p("iabs", a, () -> Numbers.iabs(a));
            p("twice", a, () -> Numbers.twice(a));
            p("pick", a, () -> Numbers.pick(a > 0, a, -a));
            p("isDigit", a, () -> Numbers.isDigit((char) (a & 0xFFFF)));
        }
        for (int m : range(0, 13)) p("days", m, () -> Numbers.days(m));
        for (int n : range(0, 25)) {
            p("sumTo", n, () -> Numbers.sumTo(n * 1000));
            p("fact", n, () -> Numbers.fact(n));
        }
        for (int c : range(40, 60)) p("isDigit", c, () -> Numbers.isDigit((char) c));
        for (long a : LONGS) {
            for (int s : new int[] {0, 1, 13, 63, 64, 70}) {
                p("lmix", a + " " + s, () -> Numbers.lmix(a, s));
                p("ushr", a + " " + s, () -> Numbers.ushr(a, s));
            }
            for (long b : LONGS) {
                p("cmpL", a + " " + b, () -> Numbers.cmpL(a, b));
                if (b != 0) p("floorDiv", a + " " + b, () -> Numbers.floorDiv(a, b));
            }
            p("collatz", a, () -> Numbers.collatz(a));
            p("l2f", a, () -> Float.floatToIntBits(Numbers.l2f(a)));
        }
        for (float a : FLOATS) {
            for (float b : FLOATS) {
                p("less", f(a) + " " + f(b), () -> Numbers.less(a, b));
                p("frem", f(a) + " " + f(b), () -> Float.floatToIntBits(Numbers.frem(a, b)));
                p("fmin", f(a) + " " + f(b), () -> Float.floatToIntBits(Numbers.fmin(a, b)));
            }
            p("f2i", f(a), () -> Numbers.f2i(a));
            p("roundF", f(a), () -> Numbers.roundF(a));
        }
        for (double a : DOUBLES) {
            for (double b : DOUBLES) {
                p("atLeast", d(a) + " " + d(b), () -> Numbers.atLeast(a, b));
                p("clamp", d(a) + " " + d(b), () -> Double.doubleToLongBits(Numbers.clamp(a, b, 10.0)));
            }
            p("poly", d(a), () -> Double.doubleToLongBits(Numbers.poly(a)));
            p("d2l", d(a), () -> Numbers.d2l(a));
            p("roundD", d(a), () -> Numbers.roundD(a));
            p("sig", d(a), () -> Double.doubleToLongBits(Numbers.sig(a)));
        }
        // Math's and StrictMath's transcendental functions, StrictMath's results for both in the translation: the
        // reference for Math's is StrictMath's (the maintainer's choice; HotSpot's own may differ by an ulp or two).
        double[] curves = {0.5, -0.75, 1.0, 2.0, 3.0, 10.0, 700.0, 1e-9, 1e22, -1e300};
        for (int f : range(0, 17)) {
            double[] ys = f >= 15 ? new double[] {2.0, -0.5, 3.0} : new double[] {0.0};
            for (double[] xs : new double[][] {DOUBLES, curves}) {
                for (double a : xs) {
                    for (double b : ys) {
                        p("strict", f + " " + d(a) + " " + d(b), () -> Double.doubleToLongBits(Numbers.strict(f, a, b)));
                        p("math", f + " " + d(a) + " " + d(b), () -> Double.doubleToLongBits(Numbers.strict(f, a, b)));
                    }
                }
            }
        }
        // Objects: built and answered with numbers inside Shapes.
        for (int n : range(0, 12)) {
            p("areas", n, () -> Shapes.areas(n));
            p("perimeters", n, () -> Shapes.perimeters(n));
            p("made", n, () -> Shapes.made(n));
            p("list", n, () -> Shapes.list(n));
            p("statics", n, () -> Shapes.statics(n));
            p("lambdas", n, () -> Shapes.lambdas(n));
            p("casts", n, () -> Shapes.casts(n));
            p("arrays", n, () -> Shapes.arrays(n));
            p("same", n, () -> Shapes.same(n));
            p("callNever", n, () -> Shapes.callNever(null, n));
        }
        // The game's positions and directions, through the translator's stand-ins (game/).
        for (int a : INTS) {
            p("packed", a, () -> Places.packed(a, a >> 1, -a));
            p("eastX", a, () -> Places.eastX(a));
            for (int b : INTS) p("compare", a + " " + b, () -> Places.compare(a, b));
        }
        // Horizon's own test of the packed form (position.rs, packed_signed_limits_and_java_overflow).
        p("packed", "limits", () -> Places.packed(-33554432, -2048, 33554431));
        for (long l : LONGS) {
            p("unpacked", l, () -> Places.unpackedX(l) + " " + Places.unpackedY(l) + " " + Places.unpackedZ(l));
            for (int d : range(0, 7)) p("walk", l + " " + d, () -> Places.walk(l, d));
        }
        for (int n : range(0, 12)) p("keys", n, () -> Places.keys(n));
        for (int n : range(-8, 8)) p("more", n, () -> Places.more(n));
        for (int n : range(0, 20)) p("nbt", n, () -> Places.nbt(n));
        for (int n : range(-10, 10)) p("ids", n, () -> Places.ids(n));
        for (int n : range(-12, 12)) p("mth", n, () -> Places.mth(n));
        for (int n : range(-9, 9)) p("vec", n, () -> Places.vec(n));
        for (int d : range(0, 5)) {
            p("opposite", d, () -> Places.opposite(d));
            p("steps", d, () -> Places.steps(d));
            p("nameLength", d, () -> Places.nameLength(d));
            p("sorted", d, () -> Places.sorted(d));
        }
        // Exceptions and texts.
        for (int n : range(0, 12)) {
            p("divide", n, () -> Texts.divide(10, n - 3));
            p("finallyCounts", n, () -> Texts.finallyCounts(n));
            p("finallyReturns", n, () -> Texts.finallyReturns(n));
            p("jvm", n, () -> Texts.jvm(n));
            p("uncaught", n, () -> Texts.uncaught(n));
            p("causes", n, () -> Texts.causes(n));
            p("initializers", n, () -> Texts.initializers(n));
            p("rethrow", n, () -> Texts.rethrow(n));
            p("join", n, () -> Texts.join(n));
            p("literals", n, () -> Texts.literals(n));
            p("methods", n, () -> Texts.methods(n));
            p("outOfBounds", n, () -> Texts.outOfBounds(n - 2));
        }
        // Records, enums, boxes, Objects, java.util.function; collections and Optional.
        for (int n : range(0, 12)) {
            p("records", n, () -> Boxes.records(n));
            p("enums", n, () -> Boxes.enums(n));
            p("boxes", n, () -> Boxes.boxes(n));
            p("bits", n, () -> Boxes.bits(n));
            p("objects", n, () -> Boxes.objects(n));
            p("functions", n, () -> Boxes.functions(n));
            p("lists", n, () -> Gathered.lists(n));
            p("maps", n, () -> Gathered.maps(n));
            p("sets", n, () -> Gathered.sets(n));
            p("immutables", n, () -> Gathered.immutables(n));
            p("optionals", n, () -> Gathered.optionals(n));
            p("arrayHelpers", n, () -> Gathered.arrays(n));
            p("builders", n, () -> Gathered.builders(n));
            p("classes", n, () -> Gathered.classes(n));
            p("enumCollections", n, () -> Gathered.enumCollections(n));
            p("streams", n, () -> Gathered.streams(n));
            p("misc", n, () -> Gathered.misc(n));
            p("patterns", n, () -> Gathered.patterns(n));
            p("monitors", n, () -> Gathered.monitors(n));
            p("queues", n, () -> Gathered.queues(n));
            p("bytes", n, () -> Gathered.bytes(n));
            p("randoms", n, () -> Gathered.randoms(n));
            p("trees", n, () -> Gathered.trees(n));
            p("buffers", n, () -> com.example.numbers.Buffers.buffers(n));
            p("threads", n, () -> Gathered.threads(n));
            p("executors", n, () -> Gathered.executors(n));
            p("dates", n, () -> Times.dates(n));
            p("clock", n, () -> Times.clock(n));
            p("today", n, () -> Times.today(n));
            p("timers", n, () -> Times.timers(n));
            p("unicode", n, () -> Gathered.unicode(n));
            p("concurrentMaps", n, () -> Gathered.concurrentMaps(n));
            p("futures", n, () -> Gathered.futures(n));
            p("extras", n, () -> Gathered.extras(n));
            p("splits", n, () -> Gathered.splits(n));
        }
        for (int n = 0; n <= 15; n++) {
            int which = n;
            p("odds", n, () -> {
                try {
                    return com.example.numbers.Odds.odds(which);
                } catch (CloneNotSupportedException e) {
                    return e.toString();
                }
            });
        }
        for (int n = 0; n <= 167; n++) {
            int which = n;
            p("regex", n, () -> com.example.numbers.Patterns.patterns(which));
        }
        for (int n = 0; n <= 8; n++) {
            int which = n;
            p("named", n, () -> {
                try {
                    return com.example.numbers.Named.named(which);
                } catch (RuntimeException | Error e) {
                    throw e;
                } catch (Throwable e) {
                    return e.toString();
                }
            });
        }
        for (double d : DOUBLES) p("doubleText", d(d), () -> Texts.doubleText(d));
        for (float f : FLOATS) p("floatText", f(f), () -> Texts.floatText(f));
        double[] edges = {1e-3, 9.999999999999998e-4, 1e7, 9999999.999999998, 1e-323, 4.9e-324, Double.MAX_VALUE, Double.MIN_NORMAL, 0.1, 0.3, 2e22, 1.0E23, 5e-324};
        for (double d : edges) p("doubleText", d(d), () -> Texts.doubleText(d));
        // The same random values on both sides: a 64-bit linear congruential generator, read as doubles and floats.
        long x = 0x2545F4914F6CDD1DL;
        for (int i = 0; i < 3000; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            double d = Double.longBitsToDouble(x);
            float f = Float.intBitsToFloat((int) (x >>> 32));
            p("doubleText", d(d), () -> Texts.doubleText(d));
            p("floatText", f(f), () -> Texts.floatText(f));
        }
        // ServiceLoader over the jar's services file, and class loaders.
        p("services", "", com.example.numbers.Services::report);
        p("loaders", "", com.example.numbers.Services::loaders);
        // The server's side: the client's branches aren't translated, and the answers are Java's.
        p("sides", "server", com.example.numbers.Sides::server);
        p("sides", "none", com.example.numbers.Sides::none);
        p("logs", "", com.example.numbers.Sides::logs);
        // NumberFormat of the model's locales (lib/README.md).
        double[] dd = formatDoubles();
        for (int i = 0; i < dd.length; i++) {
            double d = dd[i];
            p("formats", i, () -> com.example.numbers.Formats.doubles(d));
        }
        long[] ll = formatLongs();
        for (int i = 0; i < ll.length; i++) {
            long v = ll[i];
            p("formatLongs", i, () -> com.example.numbers.Formats.longs(v));
        }
        p("formatFacts", "", com.example.numbers.Formats::facts);
        // Paths, and a folder made under the one the test gives (HORIZONNEO_MADE: each side its own).
        for (int i = 0; i < com.example.numbers.Folders.count(); i++) {
            int a = i;
            p("pathParts", i, () -> com.example.numbers.Folders.parts(a));
            for (int j = 0; j < com.example.numbers.Folders.count(); j++) {
                int b = j;
                p("pathPair", i + " " + j, () -> com.example.numbers.Folders.pair(a, b));
            }
        }
        p("pathErrors", "", com.example.numbers.Folders::errors);
        p("lazy", "", com.example.numbers.Lazy::made);
        // Arrays of several dimensions made at once: a zero stops the ones below it, a negative count throws even below one.
        for (int[] n : new int[][] {{0, 0}, {0, 5}, {3, 0}, {1, 1}, {5, 5}, {2, 9}, {2, -1}, {-1, 2}, {-1, -2}, {0, -3}, {-4, 0}}) {
            p("grid", n[0] + " " + n[1], () -> com.example.numbers.Grids.grid(n[0], n[1]));
            p("partly", n[0] + " " + n[1], () -> com.example.numbers.Grids.partly(n[0], n[1]));
        }
        for (int[] n : new int[][] {{2, 3, 4}, {1, 0, 5}, {2, 3, 0}, {0, 0, 0}, {2, -1, -2}, {2, 0, -7}, {1, 1, 1}}) {
            p("cube", n[0] + " " + n[1] + " " + n[2], () -> com.example.numbers.Grids.cube(n[0], n[1], n[2]));
        }
        p("dimensions", "", com.example.numbers.Grids::types);
        // Texts read as numbers, awkward ones and ones made at random.
        for (int i = 0; i < com.example.numbers.Decimals.count(); i++) {
            int a = i;
            p("decimal", i, () -> com.example.numbers.Decimals.read(a));
        }
        p("decimalNone", "", com.example.numbers.Decimals::none);
        for (int seed = 0; seed < 40; seed++) {
            int a = seed;
            p("decimals", seed, () -> com.example.numbers.Decimals.made(a, 500));
        }
        // The game's libraries and arithmetic: fastutil's int list and map by identity, the sine table, turned points.
        for (int n : new int[] {0, 1, 2, 5, 12, 40}) p("slots", n, () -> com.example.numbers.Turns.slots(n));
        for (int n : new int[] {0, 1, 7, 30}) p("identity", n, () -> com.example.numbers.Turns.identity(n));
        for (int from = 0; from < 65536; from += 8192) {
            int a = from;
            p("sines", from, () -> com.example.numbers.Turns.sines(a, a + 8192));
        }
        for (float angle : new float[] {0f, -0f, 1.5707964f, 3.1415927f, -1.5707964f, 0.1f, 123.456f, 1e9f, Float.NaN, Float.POSITIVE_INFINITY}) {
            p("turned", f(angle), () -> com.example.numbers.Turns.turned(1.0, 2.0, 3.0, angle) + " " + com.example.numbers.Turns.turned(-0.5, 0.0, 1e10, angle));
        }
        String made = System.getenv("HORIZONNEO_MADE");
        if (made != null) p("made", "", () -> com.example.numbers.Folders.made(made));
        for (int n : new int[] {1, 2, 5, 100}) {
            p("ring", n, () -> com.example.numbers.Rings.ring(n));
            p("mixed", n, () -> com.example.numbers.Rings.mixed(n));
        }
        for (int n : new int[] {0, 1, 4}) {
            p("loopHandler", n, () -> com.example.numbers.Moves.loopHandler(n));
            p("reassigned", n, () -> com.example.numbers.Moves.reassigned(n));
        }
        p("twoThreads", 200, () -> com.example.numbers.Moves.twoThreads(200));
        p("allArrays", "", com.example.numbers.Moves::allArrays);
    }

    /**
     * NumberFormat's inputs, the same on both sides and below 1e16: edges, values of every size, multiples of 0.0005
     * (the number instance's ties) and of 0.5 (the integer instance's), and values just off them.
     */
    static double[] formatDoubles() {
        double[] edges = {0.0, -0.0, 0.5, -0.5, 1.5, 2.5, -2.5, 3.5, 0.0005, -0.0005, 0.0015, 0.0025, 2.675, 1.0005, 9.9995, 999.9995,
            -999.9995, 1234.5678, -1234567.891, 0.001, 0.1234567, 1e-9, 1e-300, 4.9e-324, 123456789012.345, 9.999999e15,
            9.999999999999998e15, 0.49999999999999994, 1e15 + 0.5, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        double[] tens = {1e-4, 1e-3, 1e-2, 1e-1, 1, 1e1, 1e2, 1e3, 1e4, 1e5, 1e6, 1e7, 1e8, 1e9, 1e10, 1e11, 1e12, 1e13, 1e14, 1e15};
        double[] out = new double[edges.length + 3000];
        System.arraycopy(edges, 0, out, 0, edges.length);
        long x = 0x9E3779B97F4A7C15L;
        for (int i = 0; i < 3000; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            double d;
            if (i % 3 == 0) d = (x >>> 11) * 0x1.0p-53 * tens[(int) ((x >>> 3) % tens.length)];
            else if (i % 3 == 1) d = ((x >> 20) % 2000001) / 2000.0;
            else d = ((x >> 20) % 20001) / 2.0 + ((x & 3) - 1) * 1e-12;
            out[edges.length + i] = (x & 4) != 0 ? -d : d;
        }
        return out;
    }

    static long[] formatLongs() {
        long[] edges = {0, 1, -1, 7, 12, 123, 1234, -12345, 123456, -1234567, 9876543210L, 1000, 999999, 1000000, Long.MAX_VALUE, Long.MIN_VALUE};
        long[] out = new long[edges.length + 200];
        System.arraycopy(edges, 0, out, 0, edges.length);
        long x = 0x2545F4914F6CDD1DL;
        for (int i = 0; i < 200; i++) {
            x = x * 6364136223846793005L + 1442695040888963407L;
            out[edges.length + i] = x >> (i % 64);
        }
        return out;
    }

    static int[] range(int from, int to) {
        int[] out = new int[to - from + 1];
        for (int i = 0; i < out.length; i++) out[i] = from + i;
        return out;
    }

    static String f(float x) {
        return Integer.toHexString(Float.floatToIntBits(x));
    }

    static String d(double x) {
        return Long.toHexString(Double.doubleToLongBits(x));
    }

    /** A call whose result is printed, or what it throws. */
    interface Call {
        Object run() throws Throwable;
    }

    /**
     * The result, or "throws" and the exception, then what brought it about, and what that (", caused by"): its class, and its message but for a NullPointerException or a
     * ClassCastException, whose messages the translation doesn't reproduce (lib/README.md).
     */
    static void p(String name, Object args, Call call) {
        String shown;
        try {
            shown = String.valueOf(call.run());
        } catch (Throwable t) {
            StringBuilder said = new StringBuilder("throws ");
            for (Throwable now = t; now != null; now = now.getCause()) {
                boolean bare = now instanceof NullPointerException || now instanceof ClassCastException || now.getMessage() == null;
                said.append(now == t ? "" : ", caused by ").append(now.getClass().getName()).append(bare ? "" : ": " + now.getMessage());
            }
            shown = said.toString();
        }
        System.out.println(name + " " + args + " -> " + shown);
    }
}
