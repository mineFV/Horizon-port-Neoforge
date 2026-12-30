package judge;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Random;
import java.util.SplittableRandom;
import java.util.random.RandomGenerator;
import java.util.stream.Collectors;

public final class Numbers {
    private static final int KINDS = 48;

    private Numbers() {}

    @FunctionalInterface
    private interface Action {
        Object run() throws Exception;
    }

    private static final class Rng {
        private long s;

        Rng(int seed) {
            this.s = ((long) seed * 0x9E3779B97F4A7C15L) ^ 0xBF58476D1CE4E5B9L;
        }

        long nextLong() {
            long z = (s += 0x9E3779B97F4A7C15L);
            z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
            z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
            return z ^ (z >>> 31);
        }

        int nextInt(int bound) {
            return Math.floorMod(nextLong(), bound);
        }

        int range(int lo, int hi) {
            return lo + nextInt(hi - lo + 1);
        }

        boolean nextBool() {
            return (nextLong() & 1L) != 0;
        }

        <T> T pick(T[] arr) {
            return arr[nextInt(arr.length)];
        }
    }

    private static void rec(StringBuilder sb, String tag, Action act) {
        sb.append(tag).append('=');
        try {
            Object v = act.run();
            sb.append(v);
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName());
        }
        sb.append('\n');
    }

    private static BigInteger randBI(Rng r) {
        int c = r.nextInt(12);
        if (c == 0) return BigInteger.ZERO;
        if (c == 1) return BigInteger.ONE;
        if (c == 2) return BigInteger.TWO;
        if (c == 3) return BigInteger.TEN;
        if (c == 4) return BigInteger.valueOf(-1);
        if (c == 5) return BigInteger.valueOf(Long.MIN_VALUE);
        if (c == 6) return BigInteger.valueOf(Long.MAX_VALUE);
        if (c == 7) return BigInteger.ONE.shiftLeft(r.range(60, 140)).subtract(BigInteger.ONE);
        int len = r.range(1, 16);
        byte[] bs = new byte[len];
        for (int i = 0; i < len; i++) {
            bs[i] = (byte) r.nextInt(256);
        }
        return new BigInteger(bs);
    }

    private static BigDecimal randBD(Rng r) {
        int c = r.nextInt(12);
        if (c == 0) return BigDecimal.ZERO;
        if (c == 1) return BigDecimal.ONE;
        if (c == 2) return BigDecimal.TWO;
        if (c == 3) return BigDecimal.TEN;
        if (c == 4) return new BigDecimal("0.000");
        if (c == 5) return new BigDecimal("-0.5");
        if (c == 6) return new BigDecimal("2.5");
        if (c == 7) return new BigDecimal("-2.5");
        if (c == 8) return new BigDecimal("12345.67890");
        long unscaled = r.range(-999_999, 999_999);
        int scale = r.range(-4, 8);
        return BigDecimal.valueOf(unscaled, scale);
    }

    private static RoundingMode randRM(Rng r) {
        return RoundingMode.values()[r.nextInt(RoundingMode.values().length)];
    }

    private static MathContext randMC(Rng r) {
        int c = r.nextInt(6);
        if (c == 0) return MathContext.UNLIMITED;
        if (c == 1) return MathContext.DECIMAL32;
        if (c == 2) return MathContext.DECIMAL64;
        if (c == 3) return MathContext.DECIMAL128;
        return new MathContext(r.range(1, 12), randRM(r));
    }

    private static String dbl(double d) {
        return Double.toString(d) + "[" + Long.toHexString(Double.doubleToLongBits(d)) + "]";
    }

    private static String flt(float f) {
        return Float.toString(f) + "[" + Integer.toHexString(Float.floatToIntBits(f)) + "]";
    }

    public static String run(int n) {
        Rng r = new Rng(n);
        StringBuilder sb = new StringBuilder(1024);
        int kind = Math.floorMod(n, KINDS);
        sb.append("k=").append(kind).append('\n');

        switch (kind) {
            case 0 -> { // BigInteger constants, constructors (byte[], signum+byte[], String, radix, valueOf)
                byte[] b = new byte[r.range(1, 10)];
                for (int i = 0; i < b.length; i++) b[i] = (byte) r.nextInt(256);
                int off = r.range(0, b.length - 1);
                int len = r.range(1, b.length - off);
                int sign = r.range(-1, 1);
                rec(sb, "consts", () -> BigInteger.ZERO + "," + BigInteger.ONE + "," + BigInteger.TWO + "," + BigInteger.TEN);
                rec(sb, "b1", () -> new BigInteger(b) + "|" + new BigInteger(b, off, len));
                rec(sb, "b2", () -> new BigInteger(sign, b) + "|" + new BigInteger(sign, b, off, len));
                rec(sb, "s", () -> new BigInteger("-0012345678901234567890") + "|" + new BigInteger("+0")
                        + "|" + new BigInteger("ff", 16) + "|" + new BigInteger("-10110", 2) + "|" + new BigInteger("z", 36));
                rec(sb, "vo", () -> BigInteger.valueOf(r.nextLong()));
                rec(sb, "zeroM", () -> new BigInteger(0, new byte[]{0, 0}));
            }
            case 1 -> { // BigInteger add, subtract, multiply, parallelMultiply, divide, remainder, divideAndRemainder
                BigInteger a = randBI(r);
                BigInteger b = randBI(r);
                rec(sb, "add", () -> a.add(b));
                rec(sb, "sub", () -> a.subtract(b));
                rec(sb, "mul", () -> a.multiply(b));
                rec(sb, "pmul", () -> a.parallelMultiply(b).equals(a.multiply(b)));
                rec(sb, "div", () -> a.divide(b));
                rec(sb, "rem", () -> a.remainder(b));
                rec(sb, "dar", () -> Arrays.toString(a.divideAndRemainder(b)));
            }
            case 2 -> { // BigInteger pow, sqrt, sqrtAndRemainder, gcd, abs, negate, signum
                BigInteger a = randBI(r);
                BigInteger b = randBI(r);
                int exp = r.range(0, 8);
                BigInteger small = BigInteger.valueOf(r.range(-20, 20));
                rec(sb, "pow", () -> small.pow(exp) + "|" + BigInteger.ZERO.pow(0));
                rec(sb, "sqrt", () -> a.abs().sqrt() + "|" + Arrays.toString(a.abs().sqrtAndRemainder()));
                rec(sb, "sqrtNeg", () -> BigInteger.valueOf(-1).sqrt());
                rec(sb, "gcd", () -> a.gcd(b));
                rec(sb, "unary", () -> a.abs() + "|" + a.negate() + "|" + a.signum());
            }
            case 3 -> { // BigInteger mod, modPow, modInverse
                BigInteger a = BigInteger.valueOf(r.range(-500, 500));
                BigInteger m = BigInteger.valueOf(r.range(1, 200));
                BigInteger e = BigInteger.valueOf(r.range(-5, 25));
                rec(sb, "mod", () -> a.mod(m));
                rec(sb, "modPow", () -> a.modPow(e, m));
                rec(sb, "modInv", () -> a.modInverse(m));
                rec(sb, "modBad", () -> a.mod(BigInteger.ZERO));
                rec(sb, "modNeg", () -> a.mod(BigInteger.valueOf(-5)));
            }
            case 4 -> { // BigInteger bitwise ops & shifts
                BigInteger a = randBI(r);
                BigInteger b = randBI(r);
                int sh = r.range(-15, 20);
                rec(sb, "sh", () -> a.shiftLeft(sh) + "|" + a.shiftRight(sh));
                rec(sb, "and", () -> a.and(b));
                rec(sb, "or", () -> a.or(b));
                rec(sb, "xor", () -> a.xor(b));
                rec(sb, "not", () -> a.not());
                rec(sb, "andNot", () -> a.andNot(b));
            }
            case 5 -> { // BigInteger single-bit ops & bit metrics
                BigInteger a = randBI(r);
                int bit = r.range(0, 70);
                rec(sb, "test", () -> a.testBit(bit));
                rec(sb, "set", () -> a.setBit(bit));
                rec(sb, "clr", () -> a.clearBit(bit));
                rec(sb, "flip", () -> a.flipBit(bit));
                rec(sb, "metrics", () -> a.getLowestSetBit() + "," + a.bitLength() + "," + a.bitCount());
                rec(sb, "zMetrics", () -> BigInteger.ZERO.getLowestSetBit() + "," + BigInteger.ZERO.bitLength() + "," + BigInteger.ZERO.bitCount());
                rec(sb, "neg1M", () -> BigInteger.valueOf(-1).bitLength() + "," + BigInteger.valueOf(-1).bitCount());
                rec(sb, "badBit", () -> a.testBit(-1));
            }
            case 6 -> { // BigInteger primes of small numbers & seeded Random constructors
                int v = r.range(-5, 300);
                BigInteger bi = BigInteger.valueOf(v);
                rec(sb, "isp", () -> v + ":" + bi.isProbablePrime(20) + "," + bi.isProbablePrime(0));
                rec(sb, "next", () -> bi.nextProbablePrime());
                Random jr = new Random(n * 31L + 7);
                int bits = r.range(2, 16);
                rec(sb, "rand1", () -> new BigInteger(bits, jr));
                rec(sb, "rand2", () -> new BigInteger(bits, 20, new Random(n * 31L + 13)));
                rec(sb, "prob", () -> BigInteger.probablePrime(bits, new Random(n * 31L + 19)));
                rec(sb, "badP", () -> BigInteger.probablePrime(1, new Random(1)));
            }
            case 7 -> { // BigInteger comparisons, texts, byte array, conversions & exact conversions
                BigInteger a = randBI(r);
                BigInteger b = randBI(r);
                int radix = r.range(Character.MIN_RADIX, Character.MAX_RADIX);
                rec(sb, "cmp", () -> Integer.signum(a.compareTo(b)) + "," + a.equals(b) + "," + a.hashCode()
                        + "|" + a.min(b) + "|" + a.max(b));
                rec(sb, "str", () -> a.toString(radix) + "|rt=" + new BigInteger(a.toString(radix), radix).equals(a));
                rec(sb, "bytes", () -> Arrays.toString(a.toByteArray()) + "|rt=" + new BigInteger(a.toByteArray()).equals(a));
                rec(sb, "prim", () -> a.byteValue() + "," + a.shortValue() + "," + a.intValue() + "," + a.longValue()
                        + "," + flt(a.floatValue()) + "," + dbl(a.doubleValue()));
                rec(sb, "exB", () -> a.byteValueExact());
                rec(sb, "exS", () -> a.shortValueExact());
                rec(sb, "exI", () -> a.intValueExact());
                rec(sb, "exL", () -> a.longValueExact());
            }
            case 8 -> { // BigInteger wrong inputs & exceptions
                rec(sb, "e1", () -> new BigInteger(""));
                rec(sb, "e2", () -> new BigInteger("-"));
                rec(sb, "e3", () -> new BigInteger("12g", 16));
                rec(sb, "e4", () -> new BigInteger("10", 1));
                rec(sb, "e5", () -> new BigInteger("10", 37));
                rec(sb, "e6", () -> new BigInteger(new byte[0]));
                rec(sb, "e7", () -> new BigInteger(2, new byte[]{1}));
                rec(sb, "e8", () -> new BigInteger(0, new byte[]{1}));
                rec(sb, "e9", () -> BigInteger.TEN.pow(-1));
                rec(sb, "e10", () -> BigInteger.TEN.divide(BigInteger.ZERO));
                rec(sb, "e11", () -> BigInteger.valueOf(-1).nextProbablePrime());
                rec(sb, "e12", () -> new BigInteger(-1, new Random(1)));
            }
            case 9 -> { // BigInteger extreme conversions (float/double overflow & subnormal, large shift)
                BigInteger huge = BigInteger.ONE.shiftLeft(1025);
                BigInteger fHuge = BigInteger.ONE.shiftLeft(130);
                BigInteger exact53 = BigInteger.ONE.shiftLeft(53).add(BigInteger.ONE);
                rec(sb, "f", () -> flt(fHuge.floatValue()) + "|" + flt(fHuge.negate().floatValue()));
                rec(sb, "d", () -> dbl(huge.doubleValue()) + "|" + dbl(huge.negate().doubleValue()) + "|" + dbl(exact53.doubleValue()));
                rec(sb, "bi2", () -> BigInteger.valueOf(Integer.MIN_VALUE).intValueExact()
                        + "," + BigInteger.valueOf(Long.MIN_VALUE).longValueExact()
                        + "," + BigInteger.valueOf(Short.MIN_VALUE).shortValueExact()
                        + "," + BigInteger.valueOf(Byte.MIN_VALUE).byteValueExact());
                rec(sb, "sh0", () -> BigInteger.ZERO.shiftLeft(100) + "," + BigInteger.ZERO.shiftRight(100));
                rec(sb, "negSh", () -> BigInteger.valueOf(-5).shiftRight(1) + "," + BigInteger.valueOf(-1).shiftRight(100));
            }
            case 10 -> { // BigDecimal constructors (all non-deprecated overloads) & constants
                MathContext mc = randMC(r);
                char[] ch = "  +1234.567e-2  ".trim().toCharArray();
                double dv = r.pick(new Double[]{0.0, -0.0, 0.1, 0.25, -1.5, 1e-10, 1e20});
                BigInteger bi = BigInteger.valueOf(r.range(-10000, 10000));
                int sc = r.range(-3, 5);
                rec(sb, "consts", () -> BigDecimal.ZERO + "," + BigDecimal.ONE + "," + BigDecimal.TWO + "," + BigDecimal.TEN);
                rec(sb, "ch", () -> new BigDecimal(ch) + "|" + new BigDecimal(ch, mc)
                        + "|" + new BigDecimal(ch, 1, 7) + "|" + new BigDecimal(ch, 1, 7, mc));
                rec(sb, "str", () -> new BigDecimal("12.3400") + "|" + new BigDecimal("12.3400", mc));
                rec(sb, "dbl", () -> new BigDecimal(dv) + "|" + new BigDecimal(dv, mc) + "|" + BigDecimal.valueOf(dv));
                rec(sb, "bi", () -> new BigDecimal(bi) + "|" + new BigDecimal(bi, mc)
                        + "|" + new BigDecimal(bi, sc) + "|" + new BigDecimal(bi, sc, mc));
                rec(sb, "il", () -> new BigDecimal(42) + "|" + new BigDecimal(42, mc)
                        + "|" + new BigDecimal(123456789012L) + "|" + new BigDecimal(123456789012L, mc)
                        + "|" + BigDecimal.valueOf(12345L) + "|" + BigDecimal.valueOf(12345L, sc));
            }
            case 11 -> { // BigDecimal add, subtract, multiply (with and without MathContext)
                BigDecimal a = randBD(r);
                BigDecimal b = randBD(r);
                MathContext mc = randMC(r);
                rec(sb, "ab", () -> a + " ; " + b + " ; " + mc);
                rec(sb, "add", () -> a.add(b) + "|" + a.add(b, mc));
                rec(sb, "sub", () -> a.subtract(b) + "|" + a.subtract(b, mc));
                rec(sb, "mul", () -> a.multiply(b) + "|" + a.multiply(b, mc));
            }
            case 12 -> { // BigDecimal divide overloads & all RoundingModes
                BigDecimal a = randBD(r);
                BigDecimal b = randBD(r);
                int sc = r.range(-2, 6);
                rec(sb, "ab", () -> a + " / " + b);
                rec(sb, "exact", () -> a.divide(b));
                rec(sb, "mc", () -> a.divide(b, randMC(r)));
                for (RoundingMode rm : RoundingMode.values()) {
                    rec(sb, rm.name(), () -> a.divide(b, sc, rm) + "|" + a.divide(b, rm));
                }
            }
            case 13 -> { // BigDecimal divideToIntegralValue, remainder, divideAndRemainder
                BigDecimal a = randBD(r);
                BigDecimal b = randBD(r);
                MathContext mc = randMC(r);
                rec(sb, "ab", () -> a + " ; " + b);
                rec(sb, "dti", () -> a.divideToIntegralValue(b));
                rec(sb, "dtiMc", () -> a.divideToIntegralValue(b, mc));
                rec(sb, "rem", () -> a.remainder(b));
                rec(sb, "remMc", () -> a.remainder(b, mc));
                rec(sb, "dar", () -> Arrays.toString(a.divideAndRemainder(b)));
                rec(sb, "darMc", () -> Arrays.toString(a.divideAndRemainder(b, mc)));
            }
            case 14 -> { // BigDecimal sqrt & pow
                BigDecimal a = randBD(r);
                MathContext mc = new MathContext(r.range(1, 16), randRM(r));
                int p = r.range(-5, 6);
                rec(sb, "sqrt", () -> a.abs().sqrt(mc));
                rec(sb, "sqrt0", () -> new BigDecimal("0.0000").sqrt(mc));
                rec(sb, "sqrtNeg", () -> new BigDecimal("-4").sqrt(mc));
                rec(sb, "sqrtUnl", () -> new BigDecimal("2").sqrt(MathContext.UNLIMITED));
                rec(sb, "sqrtEx", () -> new BigDecimal("6.25").sqrt(MathContext.UNLIMITED));
                rec(sb, "pow", () -> a.pow(Math.abs(p)));
                rec(sb, "powMc", () -> a.pow(p, mc));
                rec(sb, "pow00", () -> BigDecimal.ZERO.pow(0) + "|" + BigDecimal.ZERO.pow(0, mc));
            }
            case 15 -> { // BigDecimal unary ops, properties, round, ulp
                BigDecimal a = randBD(r);
                MathContext mc = randMC(r);
                rec(sb, "a", () -> a + " sgn=" + a.signum() + " sc=" + a.scale() + " prec=" + a.precision()
                        + " un=" + a.unscaledValue() + " ulp=" + a.ulp());
                rec(sb, "abs", () -> a.abs() + "|" + a.abs(mc));
                rec(sb, "neg", () -> a.negate() + "|" + a.negate(mc));
                rec(sb, "plus", () -> a.plus() + "|" + a.plus(mc));
                rec(sb, "rnd", () -> a.round(mc));
            }
            case 16 -> { // BigDecimal scale operations: setScale, movePointLeft/Right, scaleByPowerOfTen, stripTrailingZeros
                BigDecimal a = randBD(r);
                int ns = r.range(-3, 6);
                int mv = r.range(-4, 4);
                rec(sb, "a", () -> a + " sc=" + a.scale());
                rec(sb, "ssExact", () -> a.setScale(ns));
                for (RoundingMode rm : RoundingMode.values()) {
                    rec(sb, "ss_" + rm.name(), () -> a.setScale(ns, rm));
                }
                rec(sb, "mv", () -> a.movePointLeft(mv) + "|" + a.movePointRight(mv)
                        + "|" + a.scaleByPowerOfTen(mv) + "|" + a.stripTrailingZeros());
            }
            case 17 -> { // BigDecimal comparison, equals vs compareTo, hashCode, min, max, strings
                BigDecimal a = new BigDecimal(r.pick(new String[]{"1.0", "1.00", "0.0", "0.000", "-0.0", "1E+2", "100", "1234567E-3", "1E-10"}));
                BigDecimal b = new BigDecimal(r.pick(new String[]{"1.0", "1.00", "0", "100.0", "1234.567", "0.0000000001"}));
                rec(sb, "cmp", () -> Integer.signum(a.compareTo(b)) + "|eq=" + a.equals(b)
                        + "|h=" + a.hashCode() + "," + b.hashCode() + "|min=" + a.min(b) + "|max=" + a.max(b));
                rec(sb, "strA", () -> a.toString() + "|" + a.toEngineeringString() + "|" + a.toPlainString());
                rec(sb, "strB", () -> b.toString() + "|" + b.toEngineeringString() + "|" + b.toPlainString());
            }
            case 18 -> { // BigDecimal conversions to BigInteger & primitives (inexact and exact)
                BigDecimal a = randBD(r);
                rec(sb, "a", () -> a);
                rec(sb, "bi", () -> a.toBigInteger());
                rec(sb, "biEx", () -> a.toBigIntegerExact());
                rec(sb, "prim", () -> a.byteValue() + "," + a.shortValue() + "," + a.intValue() + "," + a.longValue()
                        + "," + flt(a.floatValue()) + "," + dbl(a.doubleValue()));
                rec(sb, "exB", () -> a.byteValueExact());
                rec(sb, "exS", () -> a.shortValueExact());
                rec(sb, "exI", () -> a.intValueExact());
                rec(sb, "exL", () -> a.longValueExact());
            }
            case 19 -> { // BigDecimal wrong inputs & exceptions
                rec(sb, "e1", () -> new BigDecimal(""));
                rec(sb, "e2", () -> new BigDecimal("1.2.3"));
                rec(sb, "e3", () -> new BigDecimal("NaN"));
                rec(sb, "e4", () -> new BigDecimal(Double.NaN));
                rec(sb, "e5", () -> new BigDecimal(Double.POSITIVE_INFINITY));
                rec(sb, "e6", () -> BigDecimal.valueOf(Double.NEGATIVE_INFINITY));
                rec(sb, "e7", () -> BigDecimal.ONE.divide(BigDecimal.valueOf(3)));
                rec(sb, "e8", () -> BigDecimal.ONE.divide(BigDecimal.ZERO));
                rec(sb, "e9", () -> BigDecimal.ONE.pow(-1));
                rec(sb, "e10", () -> BigDecimal.ONE.pow(1_000_000_000));
                rec(sb, "e11", () -> new BigDecimal("1.5").setScale(0, RoundingMode.UNNECESSARY));
                rec(sb, "e12", () -> new BigDecimal("1.5").toBigIntegerExact());
            }
            case 20 -> { // Rounding boundary table: every RoundingMode on half-ties (+ and -)
                String[] vals = {"2.5", "3.5", "-2.5", "-3.5", "2.51", "-2.51", "2.49", "-2.49", "0.0", "2.0"};
                String v = vals[r.nextInt(vals.length)];
                BigDecimal bd = new BigDecimal(v);
                rec(sb, "v", () -> v);
                for (RoundingMode rm : RoundingMode.values()) {
                    rec(sb, rm.name(), () -> bd.setScale(0, rm));
                }
            }
            case 21 -> { // MathContext full API & wrong inputs
                int p = r.range(0, 15);
                RoundingMode rm = randRM(r);
                MathContext mc1 = new MathContext(p, rm);
                MathContext mc2 = new MathContext(mc1.toString());
                MathContext mc3 = new MathContext(p);
                rec(sb, "consts", () -> MathContext.UNLIMITED + "|" + MathContext.DECIMAL32
                        + "|" + MathContext.DECIMAL64 + "|" + MathContext.DECIMAL128);
                rec(sb, "mc", () -> mc1 + "|" + mc1.getPrecision() + "," + mc1.getRoundingMode()
                        + "|eq=" + mc1.equals(mc2) + "," + (mc1.hashCode() == mc2.hashCode())
                        + "|mc3=" + mc3);
                rec(sb, "bad1", () -> new MathContext(-1));
                rec(sb, "bad2", () -> new MathContext(5, null));
                rec(sb, "bad3", () -> new MathContext("precision=abc roundingMode=HALF_UP"));
                rec(sb, "bad4", () -> new MathContext("bad"));
            }
            case 22 -> { // RoundingMode full API & wrong inputs
                rec(sb, "vals", () -> Arrays.toString(RoundingMode.values()));
                int ord = r.range(-1, 9);
                rec(sb, "byInt", () -> RoundingMode.valueOf(ord));
                String nm = r.pick(new String[]{"UP", "DOWN", "CEILING", "FLOOR", "HALF_UP", "HALF_DOWN", "HALF_EVEN", "UNNECESSARY", "BAD"});
                rec(sb, "byStr", () -> RoundingMode.valueOf(nm));
            }
            case 23 -> { // SplittableRandom basic methods (seeded)
                SplittableRandom sr = new SplittableRandom((long) n * 0x1234567L);
                byte[] bs = new byte[r.range(0, 12)];
                sr.nextBytes(bs);
                rec(sb, "b", () -> sr.nextBoolean() + "|" + Arrays.toString(bs));
                rec(sb, "il", () -> sr.nextInt() + "," + sr.nextInt(100) + "," + sr.nextInt(-50, 50)
                        + "|" + sr.nextLong() + "," + sr.nextLong(1000L) + "," + sr.nextLong(-500L, 500L));
                rec(sb, "fd", () -> flt(sr.nextFloat()) + "|" + flt(sr.nextFloat(10.0f)) + "|" + flt(sr.nextFloat(-5.0f, 5.0f))
                        + "|" + dbl(sr.nextDouble()) + "|" + dbl(sr.nextDouble(10.0)) + "|" + dbl(sr.nextDouble(-5.0, 5.0)));
                rec(sb, "ge", () -> dbl(sr.nextGaussian()) + "|" + dbl(sr.nextGaussian(10.0, 2.5)) + "|" + dbl(sr.nextExponential()));
                rec(sb, "dep", () -> sr.isDeprecated());
            }
            case 24 -> { // SplittableRandom split & splits
                SplittableRandom sr = new SplittableRandom(n + 100L);
                SplittableRandom src = new SplittableRandom(n * 17L + 3);
                SplittableRandom s1 = sr.split();
                SplittableRandom s2 = sr.split(src);
                rec(sb, "s12", () -> s1.nextLong() + "," + s2.nextLong() + "," + sr.nextLong());
                rec(sb, "sp1", () -> sr.splits().limit(4).map(g -> Long.toString(g.nextLong())).collect(Collectors.joining(",")));
                rec(sb, "sp2", () -> sr.splits(3).map(g -> Long.toString(g.nextLong())).collect(Collectors.joining(",")));
                rec(sb, "sp3", () -> sr.splits(src).limit(3).map(g -> Long.toString(g.nextLong())).collect(Collectors.joining(",")));
                rec(sb, "sp4", () -> sr.splits(3, src).map(g -> Long.toString(g.nextLong())).collect(Collectors.joining(",")));
                rec(sb, "badSp", () -> sr.splits(-1));
            }
            case 25 -> { // SplittableRandom ints/longs/doubles streams (all overloads)
                SplittableRandom sr = new SplittableRandom(n * 97L);
                rec(sb, "i1", () -> sr.ints().limit(3).boxed().toList());
                rec(sb, "i2", () -> sr.ints(3).boxed().toList());
                rec(sb, "i3", () -> sr.ints(-10, 10).limit(4).boxed().toList());
                rec(sb, "i4", () -> sr.ints(4, 100, 200).boxed().toList());
                rec(sb, "l1", () -> sr.longs().limit(2).boxed().toList());
                rec(sb, "l2", () -> sr.longs(2).boxed().toList());
                rec(sb, "l3", () -> sr.longs(-100L, 100L).limit(3).boxed().toList());
                rec(sb, "l4", () -> sr.longs(3, 1000L, 2000L).boxed().toList());
                rec(sb, "d1", () -> sr.doubles().limit(2).mapToObj(Numbers::dbl).collect(Collectors.joining(",")));
                rec(sb, "d2", () -> sr.doubles(2).mapToObj(Numbers::dbl).collect(Collectors.joining(",")));
                rec(sb, "d3", () -> sr.doubles(-1.0, 1.0).limit(2).mapToObj(Numbers::dbl).collect(Collectors.joining(",")));
                rec(sb, "d4", () -> sr.doubles(2, 5.0, 10.0).mapToObj(Numbers::dbl).collect(Collectors.joining(",")));
            }
            case 26 -> { // RandomGenerator default methods on minimal custom implementation
                long[] state = {((long) n * 0x9E3779B97F4A7C15L) ^ 0xCAFEBABEL};
                RandomGenerator rg = () -> {
                    long z = (state[0] += 0x9E3779B97F4A7C15L);
                    z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
                    z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
                    return z ^ (z >>> 31);
                };
                byte[] buf = new byte[r.range(1, 11)];
                rg.nextBytes(buf);
                rec(sb, "dep", () -> rg.isDeprecated() + "|" + Arrays.toString(buf));
                rec(sb, "prims", () -> rg.nextBoolean() + "|" + rg.nextInt() + "," + rg.nextInt(50) + "," + rg.nextInt(-5, 5)
                        + "|" + rg.nextLong() + "," + rg.nextLong(50L) + "," + rg.nextLong(-5L, 5L));
                rec(sb, "fp", () -> flt(rg.nextFloat()) + "|" + flt(rg.nextFloat(3.0f)) + "|" + flt(rg.nextFloat(-2.0f, 2.0f))
                        + "|" + dbl(rg.nextDouble()) + "|" + dbl(rg.nextDouble(3.0)) + "|" + dbl(rg.nextDouble(-2.0, 2.0)));
                rec(sb, "ge", () -> dbl(rg.nextGaussian()) + "|" + dbl(rg.nextGaussian(-1.0, 0.5)) + "|" + dbl(rg.nextExponential()));
            }
            case 27 -> { // RandomGenerator default streams & static factory metadata/errors
                long[] state = {(long) n + 42L};
                RandomGenerator rg = () -> (state[0] = state[0] * 6364136223846793005L + 1442695040888963407L);
                rec(sb, "i", () -> rg.ints().limit(2).boxed().toList() + "|" + rg.ints(2).boxed().toList()
                        + "|" + rg.ints(0, 10).limit(2).boxed().toList() + "|" + rg.ints(2, -10, 10).boxed().toList());
                rec(sb, "l", () -> rg.longs().limit(2).boxed().toList() + "|" + rg.longs(2).boxed().toList()
                        + "|" + rg.longs(0, 10).limit(2).boxed().toList() + "|" + rg.longs(2, -10, 10).boxed().toList());
                rec(sb, "d", () -> rg.doubles().limit(2).mapToObj(Numbers::dbl).collect(Collectors.joining(","))
                        + "|" + rg.doubles(2).mapToObj(Numbers::dbl).collect(Collectors.joining(","))
                        + "|" + rg.doubles(0, 5).limit(2).mapToObj(Numbers::dbl).collect(Collectors.joining(","))
                        + "|" + rg.doubles(2, -5, 5).mapToObj(Numbers::dbl).collect(Collectors.joining(",")));
                rec(sb, "ofOk", () -> RandomGenerator.of("SplittableRandom").isDeprecated() + "," + RandomGenerator.getDefault().isDeprecated());
                rec(sb, "ofBad", () -> RandomGenerator.of("NoSuchAlgorithm"));
                rec(sb, "ofNull", () -> RandomGenerator.of(null));
            }
            case 28 -> { // RandomGenerator & SplittableRandom invalid bounds exceptions
                SplittableRandom sr = new SplittableRandom(n);
                rec(sb, "i0", () -> sr.nextInt(0));
                rec(sb, "in", () -> sr.nextInt(-5));
                rec(sb, "ir", () -> sr.nextInt(5, 5));
                rec(sb, "l0", () -> sr.nextLong(0));
                rec(sb, "lr", () -> sr.nextLong(10, 5));
                rec(sb, "f0", () -> sr.nextFloat(0.0f));
                rec(sb, "fnan", () -> sr.nextFloat(Float.NaN));
                rec(sb, "finf", () -> sr.nextFloat(0.0f, Float.POSITIVE_INFINITY));
                rec(sb, "d0", () -> sr.nextDouble(-1.0));
                rec(sb, "dr", () -> sr.nextDouble(2.0, 1.0));
                rec(sb, "gn", () -> sr.nextGaussian(0.0, -1.0));
                rec(sb, "nb", () -> { sr.nextBytes(null); return "ok"; });
            }
            case 29 -> { // BigInteger large Karatsuba/Toom-Cook multiply & divide identities
                BigInteger a = BigInteger.ONE.shiftLeft(200).add(BigInteger.valueOf(r.nextLong()));
                BigInteger b = BigInteger.ONE.shiftLeft(150).add(BigInteger.valueOf(r.nextLong()));
                BigInteger prod = a.multiply(b);
                BigInteger[] dr = prod.add(BigInteger.valueOf(17)).divideAndRemainder(b);
                rec(sb, "id1", () -> dr[0].equals(a) + "," + dr[1] + "," + prod.bitLength());
                rec(sb, "id2", () -> a.parallelMultiply(b).equals(prod));
                rec(sb, "gcd", () -> prod.gcd(b).equals(b.abs()));
            }
            case 30 -> { // BigInteger modPow negative exponent & edge moduli
                BigInteger a = BigInteger.valueOf(r.range(1, 50) * 2 + 1);
                BigInteger m = BigInteger.valueOf(r.pick(new Integer[]{1, 2, 16, 64, 97, 101}));
                rec(sb, "mp0", () -> a.modPow(BigInteger.ZERO, m));
                rec(sb, "mp1", () -> a.modPow(BigInteger.ONE, m));
                rec(sb, "mpNeg", () -> a.modPow(BigInteger.valueOf(-3), m));
                rec(sb, "mpBig", () -> a.modPow(BigInteger.valueOf(100), m));
                rec(sb, "zero0", () -> BigInteger.ZERO.modPow(BigInteger.ZERO, m));
            }
            case 31 -> { // BigDecimal extreme scales & zero normalization
                BigDecimal z1 = BigDecimal.valueOf(0, r.range(-5, 5));
                BigDecimal z2 = BigDecimal.valueOf(0, r.range(-5, 5));
                rec(sb, "z", () -> z1 + "|" + z2 + "|add=" + z1.add(z2) + "|mul=" + z1.multiply(z2)
                        + "|strip=" + z1.stripTrailingZeros() + "|eq=" + z1.equals(z2) + "|cmp=" + z1.compareTo(z2));
                rec(sb, "ulp", () -> z1.ulp() + "|" + BigDecimal.valueOf(1, 10).ulp() + "|" + BigDecimal.valueOf(1, -10).ulp());
                rec(sb, "eng", () -> new BigDecimal("1E+5").toEngineeringString() + "|" + new BigDecimal("1E+6").toEngineeringString()
                        + "|" + new BigDecimal("1E-5").toEngineeringString() + "|" + new BigDecimal("1E-6").toEngineeringString());
            }
            case 32 -> { // BigDecimal precision/scale interactions in arithmetic
                BigDecimal a = new BigDecimal("100.00");
                BigDecimal b = new BigDecimal("2.0");
                rec(sb, "add", () -> a.add(b) + " sc=" + a.add(b).scale());
                rec(sb, "sub", () -> a.subtract(b) + " sc=" + a.subtract(b).scale());
                rec(sb, "mul", () -> a.multiply(b) + " sc=" + a.multiply(b).scale());
                rec(sb, "div", () -> a.divide(b) + " sc=" + a.divide(b).scale());
                BigDecimal c = BigDecimal.valueOf(r.range(1, 500), r.range(0, 4));
                BigDecimal d = BigDecimal.valueOf(r.pick(new Integer[]{2, 4, 5, 8, 10, 25}), r.range(0, 2));
                rec(sb, "cd", () -> c.divide(d) + " sc=" + c.divide(d).scale());
            }
            case 33 -> { // BigDecimal sqrt across scales & precisions
                String[] nums = {"0", "0.00", "1", "2", "3", "0.0004", "10000", "123456.789", "1E-20", "1E+20"};
                BigDecimal x = new BigDecimal(nums[r.nextInt(nums.length)]);
                int prec = r.range(1, 20);
                RoundingMode rm = randRM(r);
                rec(sb, "in", () -> x + " p=" + prec + " rm=" + rm);
                rec(sb, "sq", () -> x.sqrt(new MathContext(prec, rm)));
                rec(sb, "sq64", () -> x.sqrt(MathContext.DECIMAL64));
            }
            case 34 -> { // BigDecimal floatValue / doubleValue edge cases (subnormals, overflow, rounding)
                String[] vals = {"0", "-0.0", "1e-325", "5e-324", "1.7976931348623157e308", "1.8e308",
                        "-1.8e308", "1e-46", "1.4e-45", "3.4028235e38", "3.5e38", "0.1", "9007199254740993"};
                BigDecimal x = new BigDecimal(vals[r.nextInt(vals.length)]);
                rec(sb, "x", () -> x);
                rec(sb, "f", () -> flt(x.floatValue()));
                rec(sb, "d", () -> dbl(x.doubleValue()));
            }
            case 35 -> { // BigInteger two's complement byte array edges
                long[] vals = {0L, 1L, -1L, 127L, 128L, -128L, -129L, 255L, 256L, -256L, 32767L, -32768L, Long.MAX_VALUE, Long.MIN_VALUE};
                BigInteger bi = BigInteger.valueOf(vals[r.nextInt(vals.length)]);
                byte[] ba = bi.toByteArray();
                rec(sb, "v", () -> bi + " ba=" + Arrays.toString(ba) + " bl=" + bi.bitLength() + " bc=" + bi.bitCount() + " lsb=" + bi.getLowestSetBit());
                rec(sb, "rt", () -> new BigInteger(ba).equals(bi));
            }
            case 36 -> { // BigInteger & BigDecimal null handling
                rec(sb, "bi1", () -> BigInteger.ONE.add(null));
                rec(sb, "bi2", () -> BigInteger.ONE.compareTo(null));
                rec(sb, "bi3", () -> new BigInteger((String) null));
                rec(sb, "bi4", () -> new BigInteger((byte[]) null));
                rec(sb, "bd1", () -> BigDecimal.ONE.add(null));
                rec(sb, "bd2", () -> BigDecimal.ONE.add(BigDecimal.ONE, null));
                rec(sb, "bd3", () -> BigDecimal.ONE.divide(BigDecimal.ONE, (RoundingMode) null));
                rec(sb, "bd4", () -> new BigDecimal((String) null));
                rec(sb, "bd5", () -> BigDecimal.ONE.setScale(2, null));
                rec(sb, "mc", () -> new MathContext((String) null));
            }
            case 37 -> { // BigInteger bit manipulation identities
                BigInteger x = randBI(r);
                int k = r.range(0, 65);
                BigInteger s = x.setBit(k);
                BigInteger c = x.clearBit(k);
                BigInteger f = x.flipBit(k);
                rec(sb, "id", () -> s.testBit(k) + "," + c.testBit(k) + "," + (f.testBit(k) != x.testBit(k))
                        + "," + f.flipBit(k).equals(x) + "," + s.and(c).equals(c) + "," + s.or(c).equals(s));
                rec(sb, "neg", () -> x.not().equals(x.negate().subtract(BigInteger.ONE)));
            }
            case 38 -> { // BigDecimal char[] constructor edge offsets & bad slices
                char[] buf = "xxx-987.65E+2yyy".toCharArray();
                rec(sb, "ok", () -> new BigDecimal(buf, 3, 10));
                rec(sb, "okMc", () -> new BigDecimal(buf, 3, 10, MathContext.DECIMAL32));
                rec(sb, "badOff", () -> new BigDecimal(buf, -1, 3));
                rec(sb, "badLen", () -> new BigDecimal(buf, 3, 20));
                rec(sb, "bad0", () -> new BigDecimal(buf, 3, 0));
                rec(sb, "badCh", () -> new BigDecimal(buf, 0, 5));
            }
            case 39 -> { // BigInteger byte[] slice constructor edge offsets & bad slices
                byte[] buf = {10, 20, -1, 0, 5, 127};
                rec(sb, "ok1", () -> new BigInteger(buf, 2, 3));
                rec(sb, "ok2", () -> new BigInteger(1, buf, 2, 3));
                rec(sb, "ok3", () -> new BigInteger(-1, buf, 2, 3));
                rec(sb, "okZ", () -> new BigInteger(0, buf, 3, 0));
                rec(sb, "bad1", () -> new BigInteger(buf, -1, 2));
                rec(sb, "bad2", () -> new BigInteger(buf, 4, 5));
                rec(sb, "bad3", () -> new BigInteger(buf, 2, 0));
            }
            case 40 -> { // BigDecimal movePoint & scaleByPowerOfTen overflow & edge cases
                BigDecimal x = randBD(r);
                rec(sb, "mv0", () -> x.movePointLeft(0) + "|" + x.movePointRight(0) + "|" + x.scaleByPowerOfTen(0));
                rec(sb, "mvNeg", () -> x.movePointLeft(-3).equals(x.movePointRight(3)));
                rec(sb, "ov1", () -> BigDecimal.ONE.scaleByPowerOfTen(Integer.MIN_VALUE));
                rec(sb, "ov2", () -> new BigDecimal("1e-2147483640").movePointLeft(100));
            }
            case 41 -> { // BigDecimal divideToIntegralValue & remainder edge cases
                BigDecimal a = new BigDecimal(r.pick(new String[]{"100", "100.00", "-100.5", "0.0", "1e10", "0.0001"}));
                BigDecimal b = new BigDecimal(r.pick(new String[]{"3", "3.0", "-7", "0.25", "1000"}));
                BigDecimal[] dr = a.divideAndRemainder(b);
                rec(sb, "dr", () -> dr[0] + " r=" + dr[1] + " chk=" + dr[0].multiply(b).add(dr[1]).compareTo(a));
                rec(sb, "dti", () -> a.divideToIntegralValue(b, new MathContext(2, RoundingMode.DOWN)));
                rec(sb, "rem", () -> a.remainder(b, new MathContext(2, RoundingMode.DOWN)));
            }
            case 42 -> { // BigInteger all radices roundtrip
                BigInteger x = BigInteger.valueOf(r.range(-1_000_000, 1_000_000));
                int r1 = r.range(2, 36);
                int r2 = r.range(2, 36);
                String s1 = x.toString(r1);
                String s2 = x.toString(r2);
                rec(sb, "r1", () -> r1 + ":" + s1 + "=" + new BigInteger(s1, r1).equals(x));
                rec(sb, "r2", () -> r2 + ":" + s2 + "=" + new BigInteger(s2, r2).equals(x));
                rec(sb, "oob", () -> x.toString(1) + "|" + x.toString(37));
            }
            case 43 -> { // SplittableRandom determinism across identical seeds & extreme bounds
                long seed = (long) n * 999983L;
                SplittableRandom a = new SplittableRandom(seed);
                SplittableRandom b = new SplittableRandom(seed);
                boolean eq = true;
                for (int i = 0; i < 8; i++) {
                    if (a.nextLong() != b.nextLong()) eq = false;
                }
                boolean eqFinal = eq;
                rec(sb, "eq", () -> eqFinal);
                rec(sb, "ext", () -> a.nextInt(Integer.MIN_VALUE, Integer.MAX_VALUE)
                        + "," + a.nextLong(Long.MIN_VALUE, Long.MAX_VALUE)
                        + "," + a.nextInt(1) + "," + a.nextLong(1L)
                        + "," + a.nextInt(5, 6) + "," + a.nextLong(-5L, -4L));
            }
            case 44 -> { // BigDecimal pow edge exponents & MathContext
                BigDecimal x = new BigDecimal(r.pick(new String[]{"0", "0.00", "1", "-1", "2.5", "-0.2", "10"}));
                int e = r.pick(new Integer[]{0, 1, 2, 3, -1, -2, 10});
                MathContext mc = new MathContext(r.range(1, 8), randRM(r));
                rec(sb, "x", () -> x + "^" + e + " " + mc);
                rec(sb, "p", () -> x.pow(e, mc));
                if (e >= 0) rec(sb, "pe", () -> x.pow(e));
            }
            case 45 -> { // BigInteger prime sequence around small numbers
                int start = r.range(0, 200);
                BigInteger p = BigInteger.valueOf(start);
                StringBuilder ps = new StringBuilder();
                for (int i = 0; i < 6; i++) {
                    p = p.nextProbablePrime();
                    if (i > 0) ps.append(',');
                    ps.append(p);
                }
                rec(sb, "seq", () -> start + "->" + ps);
            }
            case 46 -> { // BigDecimal double constructor vs valueOf(double)
                double[] ds = {0.1, 0.2, 0.3, 0.5, -0.0, 0.0, Double.MIN_VALUE, Double.MIN_NORMAL, 1.0 / 3.0, 1e-7, 1e7};
                double d = ds[r.nextInt(ds.length)];
                rec(sb, "d", () -> dbl(d));
                rec(sb, "ctor", () -> new BigDecimal(d).toString());
                rec(sb, "vo", () -> BigDecimal.valueOf(d).toString());
                rec(sb, "eq", () -> new BigDecimal(d).compareTo(BigDecimal.valueOf(d)));
            }
            default -> { // case 47: BigInteger gcd/modInverse/sqrt properties on random positive ints
                BigInteger a = BigInteger.valueOf(r.range(1, 10_000));
                BigInteger b = BigInteger.valueOf(r.range(1, 10_000));
                BigInteger g = a.gcd(b);
                BigInteger a0 = a.divide(g);
                BigInteger b0 = b.divide(g);
                rec(sb, "g", () -> a + "," + b + " g=" + g);
                if (b0.compareTo(BigInteger.ONE) > 0) {
                    rec(sb, "inv", () -> {
                        BigInteger inv = a0.modInverse(b0);
                        return inv + " chk=" + a0.multiply(inv).mod(b0);
                    });
                }
                BigInteger[] sr = a.multiply(b).sqrtAndRemainder();
                rec(sb, "sq", () -> sr[0] + "+" + sr[1] + " chk=" + sr[0].multiply(sr[0]).add(sr[1]).equals(a.multiply(b)));
            }
        }
        return sb.toString();
    }
}
