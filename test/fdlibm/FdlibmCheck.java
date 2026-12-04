import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.DoubleBinaryOperator;
import java.util.function.DoubleUnaryOperator;

/**
 * The inputs `fdlibm_check.rs` runs the translation's fdlibm (src/horizonneo/fdlibm.rs) on, with StrictMath's results:
 * special values (every pair of them for the functions of two arguments) and random ones, from every range of bits and
 * from the ranges each function's code tells apart. Writes, on its standard output, a line of the functions' names,
 * then a record per input: the function's index (a byte), x, y and the result, as raw bits (big-endian longs). Writes,
 * in the file given, how often HotSpot's Math differs from StrictMath on the same inputs (for information: the
 * translation gives StrictMath's for both).
 */
public final class FdlibmCheck {
    record Unary(String name, DoubleUnaryOperator strict, DoubleUnaryOperator math) {}

    record Binary(String name, DoubleBinaryOperator strict, DoubleBinaryOperator math) {}

    static final List<Unary> UNARY = List.of(
            new Unary("sin", StrictMath::sin, Math::sin),
            new Unary("cos", StrictMath::cos, Math::cos),
            new Unary("tan", StrictMath::tan, Math::tan),
            new Unary("asin", StrictMath::asin, Math::asin),
            new Unary("acos", StrictMath::acos, Math::acos),
            new Unary("atan", StrictMath::atan, Math::atan),
            new Unary("exp", StrictMath::exp, Math::exp),
            new Unary("log", StrictMath::log, Math::log),
            new Unary("log10", StrictMath::log10, Math::log10),
            new Unary("cbrt", StrictMath::cbrt, Math::cbrt),
            new Unary("sinh", StrictMath::sinh, Math::sinh),
            new Unary("cosh", StrictMath::cosh, Math::cosh),
            new Unary("tanh", StrictMath::tanh, Math::tanh),
            new Unary("expm1", StrictMath::expm1, Math::expm1),
            new Unary("log1p", StrictMath::log1p, Math::log1p));

    static final List<Binary> BINARY = List.of(
            new Binary("atan2", StrictMath::atan2, Math::atan2),
            new Binary("pow", StrictMath::pow, Math::pow),
            new Binary("hypot", StrictMath::hypot, Math::hypot));

    /** Random inputs per function, beside the special values. */
    static final int RANDOM = 40_000;

    static final long MANTISSA = 0xFFFFFFFFFFFFFL;

    public static void main(String[] args) throws IOException {
        List<Double> special = special();
        SplittableRandom r = new SplittableRandom(0x5EEDF00DL);
        List<String> info = new ArrayList<>();
        DataOutputStream out = new DataOutputStream(new BufferedOutputStream(System.out, 1 << 16));
        List<String> names = new ArrayList<>();
        UNARY.forEach(u -> names.add(u.name()));
        BINARY.forEach(b -> names.add(b.name()));
        out.write((String.join(" ", names) + "\n").getBytes(StandardCharsets.US_ASCII));
        int index = 0;
        for (Unary u : UNARY) {
            List<Double> in = new ArrayList<>(special);
            for (int i = 0; i < RANDOM; i++) in.add(i % 2 == 0 ? any(r) : ranged(r, u.name()));
            int differs = 0;
            for (double x : in) {
                double strict = u.strict().applyAsDouble(x);
                if (!same(strict, u.math().applyAsDouble(x))) differs++;
                record(out, index, x, 0.0, strict);
            }
            info.add("Math." + u.name() + " differs from StrictMath." + u.name() + " on " + differs + " of " + in.size() + " inputs");
            index++;
        }
        for (Binary b : BINARY) {
            List<double[]> in = new ArrayList<>();
            for (double x : special) for (double y : special) in.add(new double[] {x, y});
            for (int i = 0; i < RANDOM; i++) in.add(pair(r, b.name(), i));
            int differs = 0;
            for (double[] xy : in) {
                double strict = b.strict().applyAsDouble(xy[0], xy[1]);
                if (!same(strict, b.math().applyAsDouble(xy[0], xy[1]))) differs++;
                record(out, index, xy[0], xy[1], strict);
            }
            info.add("Math." + b.name() + " differs from StrictMath." + b.name() + " on " + differs + " of " + in.size() + " inputs");
            index++;
        }
        out.flush();
        try (PrintStream p = new PrintStream(Files.newOutputStream(Path.of(args[0])), true, StandardCharsets.UTF_8)) {
            info.forEach(p::println);
        }
    }

    static void record(DataOutputStream out, int index, double x, double y, double result) throws IOException {
        out.writeByte(index);
        out.writeLong(Double.doubleToRawLongBits(x));
        out.writeLong(Double.doubleToRawLongBits(y));
        out.writeLong(Double.doubleToRawLongBits(result));
    }

    /** The same value, NaNs all one (as Java's equality of doubles and Double.equals take them). */
    static boolean same(double a, double b) {
        return Double.doubleToLongBits(a) == Double.doubleToLongBits(b);
    }

    /** The values the functions' specifications and code name: zeros, ones, limits, thresholds, hard reductions. */
    static List<Double> special() {
        List<Double> s = new ArrayList<>(List.of(0.0, 1.0, 2.0, 0.5, 3.0, 10.0, 100.0, 1e22, 1e15, 1e-300, 1e300, Math.PI, Math.PI / 2,
                Math.PI / 4, 3 * Math.PI / 4, Math.E, 22.0, 0.25, 0.75, 0.975, 0.4375, 0.6875, 1.1875, 2.4375, 1.5,
                709.782712893383973096, 709.79, 710.0, 710.4758600739439, 710.476, 745.13321910194110842, 746.0, 1075.0, 1024.0,
                1023.9999999999999, 0.34657359027997264, 1.0397207708399179, 0.41422, 0.2929, 56.0, 20.0,
                Double.MIN_VALUE, Double.MIN_NORMAL, Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN,
                Math.scalb(1.0, -28), Math.scalb(1.0, -29), Math.scalb(1.0, -54), Math.scalb(1.0, -1022), Math.scalb(1.0, 27),
                Math.scalb(1.0, 31), Math.scalb(1.0, 31) + 1, Math.scalb(1.0, 53), Math.scalb(1.0, 53) + 2, Math.scalb(1.0, 63),
                Math.scalb(1.0, 64), Math.scalb(1.0, 66), Math.scalb(1.0, 500), Math.scalb(1.0, -500), Math.scalb(1.0, 1023),
                Math.scalb(1.0, 19) * Math.PI / 2, Math.scalb(6381956970095103.0, 797), Math.scalb(5146734398542893.0, -1021),
                Math.nextUp(1.0), Math.nextDown(1.0), Math.nextDown(0.5), Math.nextUp(Math.PI / 4)));
        int n = s.size();
        for (int i = 0; i < n; i++) s.add(-s.get(i));
        s.add(Double.longBitsToDouble(0x7FF0000000000001L)); // a signalling NaN's bits
        return s;
    }

    /** A value from any range of bits: every exponent, subnormals, infinities, NaNs, near the points functions turn at. */
    static double any(SplittableRandom r) {
        long sign = r.nextBoolean() ? Long.MIN_VALUE : 0;
        long mantissa = r.nextLong() & MANTISSA;
        return switch (r.nextInt(10)) {
            case 0, 1 -> Double.longBitsToDouble(r.nextLong());
            case 2, 3, 4 -> Double.longBitsToDouble(sign | (long) (1013 + r.nextInt(40)) << 52 | mantissa); // |x| in [2^-10, 2^30)
            case 5 -> Double.longBitsToDouble(sign | (long) r.nextInt(64) << 52 | mantissa); // subnormal or tiny
            case 6 -> Double.longBitsToDouble(sign | (long) (2046 - r.nextInt(64)) << 52 | mantissa); // huge
            case 7 -> nudge(r, (r.nextInt(4001) - 2000) * (Math.PI / 4)); // near a multiple of pi/4
            case 8 -> nudge(r, r.nextBoolean() ? 1.0 : -1.0);
            default -> (r.nextInt(161) - 80) * 0.25;
        };
    }

    /** x moved by up to 16 units in its last place, either way (by its bits: a zero may become a NaN, which is fine). */
    static double nudge(SplittableRandom r, double x) {
        return Double.longBitsToDouble(Double.doubleToRawLongBits(x) + r.nextInt(33) - 16);
    }

    /** A value from the ranges a function's own code tells apart, uniformly. */
    static double ranged(SplittableRandom r, String f) {
        return switch (f) {
            case "asin", "acos" -> r.nextDouble(-1.0, 1.0);
            case "atan", "tanh" -> r.nextDouble(-3.0, 3.0);
            case "exp", "expm1", "sinh", "cosh" -> r.nextDouble(-760.0, 760.0);
            case "log", "log10", "cbrt" -> r.nextDouble(0.0, 4.0);
            case "log1p" -> r.nextDouble(-1.0, 3.0);
            case "sin", "cos", "tan" -> r.nextInt(2) == 0 ? r.nextDouble(-8.0, 8.0) : r.nextDouble(-1e6, 1e6);
            default -> r.nextDouble(-100.0, 100.0);
        };
    }

    /** Two arguments: from any range, or from the ranges the function's own code tells apart. */
    static double[] pair(SplittableRandom r, String f, int i) {
        if (i % 2 == 0) return new double[] {any(r), any(r)};
        return switch (f) {
            case "pow" -> switch (r.nextInt(5)) {
                case 0 -> new double[] {r.nextDouble(0.0, 3.0), r.nextDouble(-1100.0, 1100.0)}; // over- and underflow edges
                case 1 -> new double[] {-r.nextDouble(0.0, 3.0), r.nextInt(-80, 81)}; // a negative base, an integral power
                case 2 -> new double[] {nudge(r, 1.0), (r.nextBoolean() ? 1 : -1) * Math.scalb(1.0 + r.nextDouble(), r.nextInt(25, 70))}; // near 1, |y| > 2^31
                case 3 -> new double[] {r.nextInt(-12, 13), r.nextInt(-40, 41)}; // integers: exact where representable
                default -> new double[] {any(r), r.nextDouble(-3.0, 3.0)};
            };
            case "hypot" -> {
                double x = any(r);
                yield new double[] {x, Math.scalb(x, r.nextInt(-70, 71)) * r.nextDouble(0.5, 2.0)}; // magnitudes close enough to matter
            }
            default -> new double[] {r.nextDouble(-10.0, 10.0), r.nextDouble(-10.0, 10.0)};
        };
    }
}
