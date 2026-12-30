package java.lang;

import java.math.BigDecimal;

/** The model of java.lang.Math. Transcendental and core intrinsics are lowered directly by MethodRust. */
public final class Math {
    public static final double E = 2.718281828459045;
    public static final double PI = 3.141592653589793;
    public static final double TAU = 6.283185307179586;

    private Math() {}

    // ---- Intrinsic methods lowered by MethodRust ----
    public static native double sin(double a);
    public static native double cos(double a);
    public static native double tan(double a);
    public static native double asin(double a);
    public static native double acos(double a);
    public static native double atan(double a);
    public static native double toRadians(double angdeg);
    public static native double toDegrees(double angrad);
    public static native double exp(double a);
    public static native double log(double a);
    public static native double log10(double a);
    public static native double sqrt(double a);
    public static native double cbrt(double a);
    public static native double ceil(double a);
    public static native double floor(double a);
    public static native double atan2(double y, double x);
    public static native double pow(double a, double b);
    public static native int round(float a);
    public static native long round(double a);
    public static native double random();
    public static native double sinh(double x);
    public static native double cosh(double x);
    public static native double tanh(double x);
    public static native double hypot(double x, double y);
    public static native double expm1(double x);
    public static native double log1p(double x);

    // ---- Basic arithmetic & exact operations ----
    public static int abs(int a) { return a < 0 ? -a : a; }
    public static long abs(long a) { return a < 0L ? -a : a; }
    public static float abs(float a) { return Float.intBitsToFloat(Float.floatToRawIntBits(a) & 0x7FFF_FFFF); }
    public static double abs(double a) { return Double.longBitsToDouble(Double.doubleToRawLongBits(a) & 0x7FFF_FFFF_FFFF_FFFFL); }

    public static int absExact(int a) {
        if (a == Integer.MIN_VALUE) throw new ArithmeticException("Overflow to represent absolute value of Integer.MIN_VALUE");
        return abs(a);
    }

    public static long absExact(long a) {
        if (a == Long.MIN_VALUE) throw new ArithmeticException("Overflow to represent absolute value of Long.MIN_VALUE");
        return abs(a);
    }

    public static int max(int a, int b) { return a >= b ? a : b; }
    public static long max(long a, long b) { return a >= b ? a : b; }
    public static native float max(float a, float b);
    public static native double max(double a, double b);
    public static int min(int a, int b) { return a <= b ? a : b; }
    public static long min(long a, long b) { return a <= b ? a : b; }
    public static native float min(float a, float b);
    public static native double min(double a, double b);

    public static int clamp(long value, int min, int max) {
        if (min > max) throw new IllegalArgumentException(min + " > " + max);
        return (int) Math.min(max, Math.max(value, min));
    }

    public static long clamp(long value, long min, long max) {
        if (min > max) throw new IllegalArgumentException(min + " > " + max);
        return Math.min(max, Math.max(value, min));
    }

    public static float clamp(float value, float min, float max) {
        if (!(min < max)) {
            if (Float.isNaN(min)) throw new IllegalArgumentException("min is NaN");
            if (Float.isNaN(max)) throw new IllegalArgumentException("max is NaN");
            if (Float.compare(min, max) > 0) throw new IllegalArgumentException(min + " > " + max);
        }
        return Math.min(max, Math.max(value, min));
    }

    public static double clamp(double value, double min, double max) {
        if (!(min < max)) {
            if (Double.isNaN(min)) throw new IllegalArgumentException("min is NaN");
            if (Double.isNaN(max)) throw new IllegalArgumentException("max is NaN");
            if (Double.compare(min, max) > 0) throw new IllegalArgumentException(min + " > " + max);
        }
        return Math.min(max, Math.max(value, min));
    }

    public static native int addExact(int x, int y);
    public static native long addExact(long x, long y);
    public static native int subtractExact(int x, int y);
    public static native long subtractExact(long x, long y);
    public static native int multiplyExact(int x, int y);
    public static native long multiplyExact(long x, int y);
    public static native long multiplyExact(long x, long y);
    public static native int incrementExact(int a);
    public static native long incrementExact(long a);
    public static native int decrementExact(int a);
    public static native long decrementExact(long a);
    public static native int negateExact(int a);
    public static native long negateExact(long a);
    public static native int toIntExact(long value);

    public static int divideExact(int x, int y) {
        int q = x / y;
        if ((x & y & q) >= 0) return q;
        throw new ArithmeticException("integer overflow");
    }

    public static long divideExact(long x, long y) {
        long q = x / y;
        if ((x & y & q) >= 0L) return q;
        throw new ArithmeticException("long overflow");
    }

    public static int floorDiv(int x, int y) {
        int r = x / y;
        if ((x ^ y) < 0 && (r * y != x)) r--;
        return r;
    }

    public static long floorDiv(long x, int y) {
        return floorDiv(x, (long) y);
    }

    public static long floorDiv(long x, long y) {
        long r = x / y;
        if ((x ^ y) < 0L && (r * y != x)) r--;
        return r;
    }

    public static int floorDivExact(int x, int y) {
        int q = x / y;
        if ((x & y & q) >= 0) {
            if ((x ^ y) < 0 && (q * y != x)) return q - 1;
            return q;
        }
        throw new ArithmeticException("integer overflow");
    }

    public static long floorDivExact(long x, long y) {
        long q = x / y;
        if ((x & y & q) >= 0L) {
            if ((x ^ y) < 0L && (q * y != x)) return q - 1L;
            return q;
        }
        throw new ArithmeticException("long overflow");
    }

    public static int floorMod(int x, int y) {
        int r = x % y;
        if ((x ^ y) < 0 && r != 0) r += y;
        return r;
    }

    public static int floorMod(long x, int y) {
        return (int) floorMod(x, (long) y);
    }

    public static long floorMod(long x, long y) {
        long r = x % y;
        if ((x ^ y) < 0L && r != 0L) r += y;
        return r;
    }

    public static int ceilDiv(int x, int y) {
        int r = x / y;
        if ((x ^ y) >= 0 && (r * y != x)) r++;
        return r;
    }

    public static long ceilDiv(long x, int y) {
        return ceilDiv(x, (long) y);
    }

    public static long ceilDiv(long x, long y) {
        long r = x / y;
        if ((x ^ y) >= 0L && (r * y != x)) r++;
        return r;
    }

    public static int ceilDivExact(int x, int y) {
        int q = x / y;
        if ((x & y & q) >= 0) {
            if ((x ^ y) >= 0 && (q * y != x)) return q + 1;
            return q;
        }
        throw new ArithmeticException("integer overflow");
    }

    public static long ceilDivExact(long x, long y) {
        long q = x / y;
        if ((x & y & q) >= 0L) {
            if ((x ^ y) >= 0L && (q * y != x)) return q + 1L;
            return q;
        }
        throw new ArithmeticException("long overflow");
    }

    public static int ceilMod(int x, int y) {
        int r = x % y;
        if ((x ^ y) >= 0 && r != 0) r -= y;
        return r;
    }

    public static int ceilMod(long x, int y) {
        return (int) ceilMod(x, (long) y);
    }

    public static long ceilMod(long x, long y) {
        long r = x % y;
        if ((x ^ y) >= 0L && r != 0L) r -= y;
        return r;
    }

    public static long multiplyFull(int x, int y) {
        return (long) x * (long) y;
    }

    public static long multiplyHigh(long x, long y) {
        long xh = x >> 32, xl = x & 0xFFFF_FFFFL;
        long yh = y >> 32, yl = y & 0xFFFF_FFFFL;
        long z0 = xl * yl;
        long mid1 = xh * yl + (z0 >>> 32);
        long mid2 = (mid1 & 0xFFFF_FFFFL) + xl * yh;
        return xh * yh + (mid1 >> 32) + (mid2 >> 32);
    }

    public static long unsignedMultiplyHigh(long x, long y) {
        long xh = x >>> 32, xl = x & 0xFFFF_FFFFL;
        long yh = y >>> 32, yl = y & 0xFFFF_FFFFL;
        long z0 = xl * yl;
        long mid1 = xh * yl + (z0 >>> 32);
        long mid2 = (mid1 & 0xFFFF_FFFFL) + xl * yh;
        return xh * yh + (mid1 >>> 32) + (mid2 >>> 32);
    }

    // ---- Floating-point IEEE-754 utilities ----

    public static native float signum(float f);
    public static native double signum(double d);

    public static float copySign(float magnitude, float sign) {
        return Float.intBitsToFloat((Float.floatToRawIntBits(magnitude) & 0x7FFF_FFFF)
                | (Float.floatToRawIntBits(sign) & 0x8000_0000));
    }

    public static double copySign(double magnitude, double sign) {
        return Double.longBitsToDouble((Double.doubleToRawLongBits(magnitude) & 0x7FFF_FFFF_FFFF_FFFFL)
                | (Double.doubleToRawLongBits(sign) & 0x8000_0000_0000_0000L));
    }

    public static int getExponent(float f) {
        return ((Float.floatToRawIntBits(f) & 0x7F80_0000) >>> 23) - 127;
    }

    public static int getExponent(double d) {
        return (int) (((Double.doubleToRawLongBits(d) & 0x7FF0_0000_0000_0000L) >>> 52) - 1023L);
    }

    public static double rint(double a) {
        double two52 = 4503599627370496.0; // 2^52
        double sign = copySign(1.0, a);
        double mag = abs(a);
        if (mag < two52) {
            mag = (two52 + mag) - two52;
        }
        return copySign(mag, sign);
    }

    public static double IEEEremainder(double f1, double f2) {
        if (Double.isNaN(f1) || Double.isNaN(f2) || Double.isInfinite(f1) || f2 == 0.0) {
            return Double.NaN;
        }
        if (Double.isInfinite(f2)) return f1;
        if (f1 == 0.0) return f1;
        boolean neg = Double.doubleToRawLongBits(f1) < 0L;
        double x = abs(f1);
        double y = abs(f2);
        double rem = x % y;
        boolean halfExceeds;
        if (rem > y - rem) {
            halfExceeds = true;
        } else if (rem == y - rem) {
            boolean oddQuot = y <= Double.MAX_VALUE * 0.5 ? ((x % (2.0 * y)) >= y) : (x >= y);
            halfExceeds = oddQuot;
        } else {
            halfExceeds = false;
        }
        if (halfExceeds) rem -= y;
        if (rem == 0.0) return neg ? -0.0 : 0.0;
        return neg ? -rem : rem;
    }

    public static float ulp(float f) {
        int exp = getExponent(f);
        if (exp == 128) return abs(f); // NaN or Inf
        if (exp == -127) return Float.MIN_VALUE;
        int target = exp - 23;
        if (target >= -126) return Float.intBitsToFloat((target + 127) << 23);
        return Float.intBitsToFloat(1 << (target + 149));
    }

    public static double ulp(double d) {
        int exp = getExponent(d);
        if (exp == 1024) return abs(d); // NaN or Inf
        if (exp == -1023) return Double.MIN_VALUE;
        int target = exp - 52;
        if (target >= -1022) return Double.longBitsToDouble((long) (target + 1023) << 52);
        return Double.longBitsToDouble(1L << (target + 1074));
    }

    public static float nextUp(float f) {
        if (Float.isNaN(f) || f == Float.POSITIVE_INFINITY) return f;
        f += 0.0f; // normalize -0.0f to +0.0f
        int bits = Float.floatToRawIntBits(f);
        return Float.intBitsToFloat(bits + (f >= 0.0f ? 1 : -1));
    }

    public static double nextUp(double d) {
        if (Double.isNaN(d) || d == Double.POSITIVE_INFINITY) return d;
        d += 0.0;
        long bits = Double.doubleToRawLongBits(d);
        return Double.longBitsToDouble(bits + (d >= 0.0 ? 1L : -1L));
    }

    public static float nextDown(float f) {
        if (Float.isNaN(f) || f == Float.NEGATIVE_INFINITY) return f;
        if (f == 0.0f) return -Float.MIN_VALUE;
        int bits = Float.floatToRawIntBits(f);
        return Float.intBitsToFloat(bits + (f > 0.0f ? -1 : 1));
    }

    public static double nextDown(double d) {
        if (Double.isNaN(d) || d == Double.NEGATIVE_INFINITY) return d;
        if (d == 0.0) return -Double.MIN_VALUE;
        long bits = Double.doubleToRawLongBits(d);
        return Double.longBitsToDouble(bits + (d > 0.0 ? -1L : 1L));
    }

    public static float nextAfter(float start, double direction) {
        if (Float.isNaN(start) || Double.isNaN(direction)) return Float.NaN;
        if (start == direction) return (float) direction;
        if (direction > start) return nextUp(start);
        return nextDown(start);
    }

    public static double nextAfter(double start, double direction) {
        if (Double.isNaN(start) || Double.isNaN(direction)) return Double.NaN;
        if (start == direction) return direction;
        if (direction > start) return nextUp(start);
        return nextDown(start);
    }

    public static float scalb(float f, int scaleFactor) {
        if (Float.isNaN(f) || Float.isInfinite(f) || f == 0.0f || scaleFactor == 0) return f;
        int s = Math.max(-278, Math.min(278, scaleFactor));
        return (float) ((double) f * pow2Double(s));
    }

    public static double scalb(double d, int scaleFactor) {
        if (Double.isNaN(d) || Double.isInfinite(d) || d == 0.0 || scaleFactor == 0) return d;
        int rem = Math.max(-2099, Math.min(2099, scaleFactor));
        double res = d;
        while (rem > 512) { res *= 0x1.0p512; rem -= 512; }
        while (rem < -512) { res *= 0x1.0p-512; rem += 512; }
        return res * pow2Double(rem);
    }

    private static double pow2Double(int exp) {
        return Double.longBitsToDouble((long) (exp + 1023) << 52);
    }

    public static double fma(double a, double b, double c) {
        if (Double.isNaN(a) || Double.isNaN(b) || Double.isNaN(c)) return Double.NaN;
        boolean infA = Double.isInfinite(a), infB = Double.isInfinite(b), infC = Double.isInfinite(c);
        if (infA || infB || infC) {
            if ((infA && b == 0.0) || (infB && a == 0.0)) return Double.NaN;
            double prod = a * b;
            if (Double.isInfinite(prod) && infC && (Double.doubleToRawLongBits(prod) ^ Double.doubleToRawLongBits(c)) < 0L) {
                return Double.NaN;
            }
            return prod + c;
        }
        if (a == 0.0 || b == 0.0) return (a * b) + c;
        BigDecimal exact = new BigDecimal(a).multiply(new BigDecimal(b)).add(new BigDecimal(c));
        if (exact.signum() == 0) {
            // Exact cancellation: +0.0 unless both product and c are -0.0 (which only happens if both zero, handled above)
            return 0.0;
        }
        return exact.doubleValue();
    }

    public static float fma(float a, float b, float c) {
        if (Float.isNaN(a) || Float.isNaN(b) || Float.isNaN(c)) return Float.NaN;
        boolean infA = Float.isInfinite(a), infB = Float.isInfinite(b), infC = Float.isInfinite(c);
        if (infA || infB || infC) {
            if ((infA && b == 0.0f) || (infB && a == 0.0f)) return Float.NaN;
            float prod = a * b;
            if (Float.isInfinite(prod) && infC && (Float.floatToRawIntBits(prod) ^ Float.floatToRawIntBits(c)) < 0) {
                return Float.NaN;
            }
            return prod + c;
        }
        if (a == 0.0f || b == 0.0f) return (a * b) + c;
        BigDecimal exact = new BigDecimal((double) a).multiply(new BigDecimal((double) b)).add(new BigDecimal((double) c));
        if (exact.signum() == 0) return 0.0f;
        return exact.floatValue();
    }
}
