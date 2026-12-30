package java.math;

import java.util.Objects;

/**
 * The model of java.math.BigDecimal: arbitrary-precision signed decimal numbers represented as
 * (BigInteger unscaled, int scale), value = unscaled * 10^(-scale).
 */
public class BigDecimal extends Number implements Comparable<BigDecimal> {
    @Deprecated public static final int ROUND_UP = 0;
    @Deprecated public static final int ROUND_DOWN = 1;
    @Deprecated public static final int ROUND_CEILING = 2;
    @Deprecated public static final int ROUND_FLOOR = 3;
    @Deprecated public static final int ROUND_HALF_UP = 4;
    @Deprecated public static final int ROUND_HALF_DOWN = 5;
    @Deprecated public static final int ROUND_HALF_EVEN = 6;
    @Deprecated public static final int ROUND_UNNECESSARY = 7;

    public static final BigDecimal ZERO = new BigDecimal(BigInteger.ZERO, 0);
    public static final BigDecimal ONE = new BigDecimal(BigInteger.ONE, 0);
    public static final BigDecimal TWO = new BigDecimal(BigInteger.TWO, 0);
    public static final BigDecimal TEN = new BigDecimal(BigInteger.TEN, 0);

    private static final BigInteger[] TEN_POWS = buildTenPows();

    private static BigInteger[] buildTenPows() {
        BigInteger[] a = new BigInteger[39];
        a[0] = BigInteger.ONE;
        for (int i = 1; i < a.length; i++) a[i] = a[i - 1].multiply(BigInteger.TEN);
        return a;
    }

    private static BigInteger pow10(int n) {
        if (n < TEN_POWS.length) return TEN_POWS[n];
        return BigInteger.TEN.pow(n);
    }

    private final BigInteger unscaled;
    private final int scale;
    private transient int cachedPrecision;

    // ---- Constructors ----

    public BigDecimal(BigInteger unscaledVal, int scale) {
        this.unscaled = Objects.requireNonNull(unscaledVal);
        this.scale = scale;
    }

    public BigDecimal(BigInteger unscaledVal, int scale, MathContext mc) {
        BigDecimal rounded = new BigDecimal(unscaledVal, scale).round(mc);
        this.unscaled = rounded.unscaled;
        this.scale = rounded.scale;
    }

    public BigDecimal(BigInteger val) {
        this(val, 0);
    }

    public BigDecimal(BigInteger val, MathContext mc) {
        this(val, 0, mc);
    }

    public BigDecimal(int val) {
        this(BigInteger.valueOf(val), 0);
    }

    public BigDecimal(int val, MathContext mc) {
        this(BigInteger.valueOf(val), 0, mc);
    }

    public BigDecimal(long val) {
        this(BigInteger.valueOf(val), 0);
    }

    public BigDecimal(long val, MathContext mc) {
        this(BigInteger.valueOf(val), 0, mc);
    }

    public BigDecimal(double val) {
        this(val, MathContext.UNLIMITED);
    }

    public BigDecimal(double val, MathContext mc) {
        if (Double.isInfinite(val) || Double.isNaN(val)) {
            throw new NumberFormatException("Infinite or NaN");
        }
        long bits = Double.doubleToLongBits(val);
        int sign = (bits < 0L) ? -1 : 1;
        int rawExp = (int) ((bits >>> 52) & 0x7FFL);
        long mant = bits & 0xFFFFFFFFFFFFFL;
        int exp;
        if (rawExp == 0) {
            if (mant == 0L) {
                this.unscaled = BigInteger.ZERO;
                this.scale = 0;
                return;
            }
            exp = -1074;
        } else {
            mant |= (1L << 52);
            exp = rawExp - 1075;
        }
        int tz = Long.numberOfTrailingZeros(mant);
        mant >>>= tz;
        exp += tz;
        BigInteger u;
        int s;
        if (exp >= 0) {
            u = BigInteger.valueOf(mant).shiftLeft(exp);
            s = 0;
        } else {
            u = BigInteger.valueOf(mant).multiply(BigInteger.valueOf(5).pow(-exp));
            s = -exp;
        }
        if (sign < 0) u = u.negate();
        BigDecimal res = mc.getPrecision() > 0 ? new BigDecimal(u, s).round(mc) : new BigDecimal(u, s);
        this.unscaled = res.unscaled;
        this.scale = res.scale;
    }

    public BigDecimal(char[] in, int offset, int len) {
        this(in, offset, len, MathContext.UNLIMITED);
    }

    public BigDecimal(char[] in, int offset, int len, MathContext mc) {
        Objects.requireNonNull(in);
        if (offset < 0 || len < 0 || offset > in.length - len) {
            throw new NumberFormatException("Bad offset or len arguments for char[] input.");
        }
        BigDecimal parsed = parseText(new String(in, offset, len), mc);
        this.unscaled = parsed.unscaled;
        this.scale = parsed.scale;
    }

    public BigDecimal(char[] in) {
        this(in, 0, in.length, MathContext.UNLIMITED);
    }

    public BigDecimal(char[] in, MathContext mc) {
        this(in, 0, in.length, mc);
    }

    public BigDecimal(String val) {
        this(val, MathContext.UNLIMITED);
    }

    public BigDecimal(String val, MathContext mc) {
        BigDecimal parsed = parseText(val, mc);
        this.unscaled = parsed.unscaled;
        this.scale = parsed.scale;
    }

    private static BigDecimal parseText(String val, MathContext mc) {
        int at = 0, end = val.length();
        if (end == 0) throw new NumberFormatException();
        boolean minus = false;
        if (val.charAt(0) == '-' || val.charAt(0) == '+') {
            minus = val.charAt(0) == '-';
            at = 1;
        }
        StringBuilder digits = new StringBuilder();
        long after = 0L, exponent = 0L;
        boolean point = false;
        int found = 0;
        for (; at < end; at++) {
            char c = val.charAt(at);
            if (c == '.') {
                if (point) throw new NumberFormatException("Character array contains more than one decimal point.");
                point = true;
                continue;
            }
            if (c == 'e' || c == 'E') break;
            int d = Character.digit(c, 10);
            if (d < 0) {
                throw new NumberFormatException("Character " + c + " is neither a decimal digit number, decimal point, nor \"e\" notation exponential mark.");
            }
            found++;
            if (point) after++;
            if (d != 0 || digits.length() > 0) digits.append((char) ('0' + d));
        }
        if (at < end) exponent = parseExponent(val, at + 1);
        if (found == 0) throw new NumberFormatException("No digits found.");
        long s = after - exponent;
        if (s > Integer.MAX_VALUE || s < Integer.MIN_VALUE) throw new NumberFormatException("Exponent overflow.");
        BigInteger u = digits.length() == 0 ? BigInteger.ZERO : new BigInteger(minus ? "-".concat(digits.toString()) : digits.toString());
        BigDecimal bd = new BigDecimal(u, (int) s);
        return mc.getPrecision() > 0 ? bd.round(mc) : bd;
    }

    private static long parseExponent(String val, int at) {
        int end = val.length();
        boolean minus = false;
        if (at < end && (val.charAt(at) == '-' || val.charAt(at) == '+')) {
            minus = val.charAt(at) == '-';
            at++;
        }
        if (at >= end) throw new NumberFormatException();
        while (end - at > 10 && Character.digit(val.charAt(at), 10) == 0) at++;
        if (end - at > 10) throw new NumberFormatException("Too many nonzero exponent digits.");
        long e = 0L;
        for (; at < end; at++) {
            int d = Character.digit(val.charAt(at), 10);
            if (d < 0) throw new NumberFormatException("Not a digit.");
            e = e * 10L + d;
        }
        return minus ? -e : e;
    }

    // ---- Static Factories ----

    public static BigDecimal valueOf(long unscaledVal, int scale) {
        if (scale == 0) return valueOf(unscaledVal);
        if (unscaledVal == 0L) return new BigDecimal(BigInteger.ZERO, scale);
        return new BigDecimal(BigInteger.valueOf(unscaledVal), scale);
    }

    public static BigDecimal valueOf(long val) {
        if (val == 0L) return ZERO;
        if (val == 1L) return ONE;
        if (val == 2L) return TWO;
        if (val == 10L) return TEN;
        return new BigDecimal(BigInteger.valueOf(val), 0);
    }

    public static BigDecimal valueOf(double val) {
        return new BigDecimal(Double.toString(val));
    }

    // ---- Scale & Rounding Helpers ----

    private static int checkScale(long s) {
        if (s > Integer.MAX_VALUE) throw new ArithmeticException("Underflow");
        if (s < Integer.MIN_VALUE) throw new ArithmeticException("Overflow");
        return (int) s;
    }

    private static int decimalDigits(BigInteger bi) {
        if (bi.signum() == 0) return 1;
        return bi.abs().toString().length();
    }

    private static BigDecimal divideAndRound(BigInteger num, BigInteger den, int targetScale, RoundingMode rm) {
        BigInteger[] qr = num.divideAndRemainder(den);
        BigInteger q = qr[0];
        BigInteger r = qr[1];
        if (r.signum() == 0) return new BigDecimal(q, targetScale);
        if (rm == RoundingMode.UNNECESSARY) throw new ArithmeticException("Rounding necessary");
        int resSign = (num.signum() == den.signum()) ? 1 : -1;
        int halfCmp = r.abs().shiftLeft(1).compareTo(den.abs());
        boolean inc = switch (rm) {
            case UP -> true;
            case DOWN -> false;
            case CEILING -> resSign > 0;
            case FLOOR -> resSign < 0;
            case HALF_UP -> halfCmp >= 0;
            case HALF_DOWN -> halfCmp > 0;
            case HALF_EVEN -> halfCmp > 0 || (halfCmp == 0 && q.testBit(0));
            case UNNECESSARY -> false;
        };
        if (inc) q = resSign > 0 ? q.add(BigInteger.ONE) : q.subtract(BigInteger.ONE);
        return new BigDecimal(q, targetScale);
    }

    // ---- Accessors ----

    public BigInteger unscaledValue() {
        return unscaled;
    }

    public int scale() {
        return scale;
    }

    public int precision() {
        int p = cachedPrecision;
        if (p == 0) {
            p = decimalDigits(unscaled);
            cachedPrecision = p;
        }
        return p;
    }

    public int signum() {
        return unscaled.signum();
    }

    public BigDecimal ulp() {
        return valueOf(1L, scale);
    }

    // ---- Rounding & Scale Operations ----

    public BigDecimal round(MathContext mc) {
        int prec = mc.getPrecision();
        if (prec == 0) return this;
        int curPrec = precision();
        int drop = curPrec - prec;
        if (drop <= 0) return this;
        int newScale = checkScale((long) scale - drop);
        BigDecimal res = divideAndRound(unscaled, pow10(drop), newScale, mc.getRoundingMode());
        if (res.precision() > prec) {
            res = divideAndRound(res.unscaled, BigInteger.TEN, checkScale((long) res.scale - 1L), mc.getRoundingMode());
        }
        return res;
    }

    public BigDecimal setScale(int newScale, RoundingMode roundingMode) {
        Objects.requireNonNull(roundingMode);
        if (newScale == scale) return this;
        if (unscaled.signum() == 0) return new BigDecimal(BigInteger.ZERO, newScale);
        if (newScale > scale) {
            int diff = checkScale((long) newScale - scale);
            return new BigDecimal(unscaled.multiply(pow10(diff)), newScale);
        }
        int drop = checkScale((long) scale - newScale);
        return divideAndRound(unscaled, pow10(drop), newScale, roundingMode);
    }

    @Deprecated
    public BigDecimal setScale(int newScale, int roundingMode) {
        return setScale(newScale, RoundingMode.valueOf(roundingMode));
    }

    public BigDecimal setScale(int newScale) {
        return setScale(newScale, RoundingMode.UNNECESSARY);
    }

    public BigDecimal movePointLeft(int n) {
        int newScale = checkScale((long) scale + n);
        BigDecimal bd = new BigDecimal(unscaled, newScale);
        return bd.scale < 0 ? bd.setScale(0, RoundingMode.UNNECESSARY) : bd;
    }

    public BigDecimal movePointRight(int n) {
        int newScale = checkScale((long) scale - n);
        BigDecimal bd = new BigDecimal(unscaled, newScale);
        return bd.scale < 0 ? bd.setScale(0, RoundingMode.UNNECESSARY) : bd;
    }

    public BigDecimal scaleByPowerOfTen(int n) {
        return new BigDecimal(unscaled, checkScale((long) scale - n));
    }

    public BigDecimal stripTrailingZeros() {
        if (unscaled.signum() == 0) return ZERO;
        BigInteger u = unscaled;
        long s = scale;
        while (true) {
            BigInteger[] qr = u.divideAndRemainder(BigInteger.TEN);
            if (qr[1].signum() != 0) break;
            u = qr[0];
            s--;
        }
        return new BigDecimal(u, checkScale(s));
    }

    // ---- Arithmetic ----

    public BigDecimal add(BigDecimal augend) {
        if (scale == augend.scale) {
            return new BigDecimal(unscaled.add(augend.unscaled), scale);
        }
        if (scale > augend.scale) {
            int diff = checkScale((long) scale - augend.scale);
            return new BigDecimal(unscaled.add(augend.unscaled.multiply(pow10(diff))), scale);
        }
        int diff = checkScale((long) augend.scale - scale);
        return new BigDecimal(unscaled.multiply(pow10(diff)).add(augend.unscaled), augend.scale);
    }

    public BigDecimal add(BigDecimal augend, MathContext mc) {
        if (mc.getPrecision() == 0) return add(augend);
        // Handle wildly differing exponents without allocating huge powers of 10
        BigDecimal a = this, b = augend;
        if (a.signum() == 0) return b.round(mc);
        if (b.signum() == 0) return a.round(mc);
        long aTop = (long) a.precision() - a.scale;
        long bTop = (long) b.precision() - b.scale;
        if (aTop < bTop) {
            BigDecimal t = a; a = b; b = t;
            long tmp = aTop; aTop = bTop; bTop = tmp;
        }
        int prec = mc.getPrecision();
        long gap = aTop - bTop;
        if (gap > Math.max(a.precision(), prec) + 2L) {
            // b only acts as a tiny sticky perturbation beyond precision+2
            int shiftScale = checkScale((long) a.scale + Math.max(0, prec + 2 - a.precision()));
            BigInteger aScaled = a.scale == shiftScale ? a.unscaled : a.unscaled.multiply(pow10(shiftScale - a.scale));
            BigInteger bumped = b.signum() > 0 ? aScaled.add(BigInteger.ONE) : aScaled.subtract(BigInteger.ONE);
            return new BigDecimal(bumped, shiftScale).round(mc);
        }
        return a.add(b).round(mc);
    }

    public BigDecimal subtract(BigDecimal subtrahend) {
        return add(subtrahend.negate());
    }

    public BigDecimal subtract(BigDecimal subtrahend, MathContext mc) {
        return add(subtrahend.negate(), mc);
    }

    public BigDecimal multiply(BigDecimal multiplicand) {
        return new BigDecimal(unscaled.multiply(multiplicand.unscaled), checkScale((long) scale + multiplicand.scale));
    }

    public BigDecimal multiply(BigDecimal multiplicand, MathContext mc) {
        return multiply(multiplicand).round(mc);
    }

    public BigDecimal divide(BigDecimal divisor, int scale, RoundingMode roundingMode) {
        Objects.requireNonNull(roundingMode);
        if (divisor.signum() == 0) {
            throw new ArithmeticException(signum() == 0 ? "Division undefined" : "Division by zero");
        }
        if (signum() == 0) return new BigDecimal(BigInteger.ZERO, scale);
        long shift = (long) scale - this.scale + divisor.scale;
        BigInteger num = unscaled;
        BigInteger den = divisor.unscaled;
        if (shift > 0L) num = num.multiply(pow10(checkScale(shift)));
        else if (shift < 0L) den = den.multiply(pow10(checkScale(-shift)));
        return divideAndRound(num, den, scale, roundingMode);
    }

    @Deprecated
    public BigDecimal divide(BigDecimal divisor, int scale, int roundingMode) {
        return divide(divisor, scale, RoundingMode.valueOf(roundingMode));
    }

    public BigDecimal divide(BigDecimal divisor, RoundingMode roundingMode) {
        return divide(divisor, this.scale, roundingMode);
    }

    @Deprecated
    public BigDecimal divide(BigDecimal divisor, int roundingMode) {
        return divide(divisor, this.scale, RoundingMode.valueOf(roundingMode));
    }

    public BigDecimal divide(BigDecimal divisor) {
        if (divisor.signum() == 0) {
            throw new ArithmeticException(signum() == 0 ? "Division undefined" : "Division by zero");
        }
        int prefScale = checkScale((long) this.scale - divisor.scale);
        if (signum() == 0) return new BigDecimal(BigInteger.ZERO, prefScale);

        BigInteger g = unscaled.abs().gcd(divisor.unscaled.abs());
        BigInteger num = unscaled.divide(g);
        BigInteger den = divisor.unscaled.divide(g);
        if (den.signum() < 0) {
            num = num.negate();
            den = den.negate();
        }
        // Check if reduced denominator has only prime factors 2 and 5
        int twos = den.getLowestSetBit();
        BigInteger rem = den.shiftRight(twos);
        int fives = 0;
        BigInteger five = BigInteger.valueOf(5);
        while (true) {
            BigInteger[] qr = rem.divideAndRemainder(five);
            if (qr[1].signum() != 0) break;
            rem = qr[0];
            fives++;
        }
        if (!rem.equals(BigInteger.ONE)) {
            throw new ArithmeticException("Non-terminating decimal expansion; no exact representable decimal result.");
        }
        int extra = Math.max(twos, fives);
        BigInteger factor = twos >= fives ? five.pow(twos - fives) : BigInteger.ONE.shiftLeft(fives - twos);
        BigInteger q = num.multiply(factor);
        long qScale = (long) this.scale - divisor.scale + extra;
        // Strip trailing zeros down to prefScale
        while (qScale > prefScale) {
            BigInteger[] qr = q.divideAndRemainder(BigInteger.TEN);
            if (qr[1].signum() != 0) break;
            q = qr[0];
            qScale--;
        }
        return new BigDecimal(q, checkScale(qScale));
    }

    public BigDecimal divide(BigDecimal divisor, MathContext mc) {
        if (mc.getPrecision() == 0) return divide(divisor);
        if (divisor.signum() == 0) {
            throw new ArithmeticException(signum() == 0 ? "Division undefined" : "Division by zero");
        }
        long prefScale = (long) this.scale - divisor.scale;
        if (signum() == 0) {
            int clamped = prefScale > Integer.MAX_VALUE ? Integer.MAX_VALUE
                    : prefScale < Integer.MIN_VALUE ? Integer.MIN_VALUE : (int) prefScale;
            return new BigDecimal(BigInteger.ZERO, clamped);
        }
        int prec = mc.getPrecision();
        // Estimate quotient digit shift so we produce exactly `prec` significant digits
        int pDiff = divisor.precision() - this.precision();
        long targetScale = prefScale + pDiff + prec;
        // Adjust targetScale by +1 if normalized dividend < normalized divisor so quotient has >= prec digits
        long shift = targetScale - this.scale + divisor.scale;
        BigInteger num = unscaled;
        BigInteger den = divisor.unscaled;
        if (shift > 0L) num = num.multiply(pow10(checkScale(shift)));
        else if (shift < 0L) den = den.multiply(pow10(checkScale(-shift)));

        BigInteger lowBound = pow10(prec - 1);
        BigInteger highBound = pow10(prec);
        BigInteger absNum = num.abs(), absDen = den.abs();
        while (absNum.compareTo(absDen.multiply(lowBound)) < 0) {
            num = num.multiply(BigInteger.TEN);
            absNum = num.abs();
            targetScale++;
        }
        while (absNum.compareTo(absDen.multiply(highBound)) >= 0) {
            den = den.multiply(BigInteger.TEN);
            absDen = den.abs();
            targetScale--;
        }
        BigDecimal res = divideAndRound(num, den, checkScale(targetScale), mc.getRoundingMode());
        if (res.precision() > prec) {
            res = divideAndRound(res.unscaled, BigInteger.TEN, checkScale((long) res.scale - 1L), mc.getRoundingMode());
        }
        // If division was exact, strip trailing zeros down to prefScale
        if (num.remainder(den).signum() == 0 && res.scale > prefScale) {
            BigInteger u = res.unscaled;
            long s = res.scale;
            while (s > prefScale) {
                BigInteger[] qr = u.divideAndRemainder(BigInteger.TEN);
                if (qr[1].signum() != 0) break;
                u = qr[0];
                s--;
            }
            res = new BigDecimal(u, checkScale(s));
        }
        return res;
    }

    public BigDecimal divideToIntegralValue(BigDecimal divisor) {
        int prefScale = checkScale((long) this.scale - divisor.scale);
        if (divisor.signum() == 0) {
            throw new ArithmeticException(signum() == 0 ? "Division undefined" : "Division by zero");
        }
        if (abs().compareTo(divisor.abs()) < 0) {
            return new BigDecimal(BigInteger.ZERO, prefScale);
        }
        BigDecimal q = divide(divisor, 0, RoundingMode.DOWN);
        if (q.scale != prefScale) {
            if (prefScale > 0) {
                q = new BigDecimal(q.unscaled.multiply(pow10(prefScale)), prefScale);
            } else {
                // Trim trailing zeros up to -prefScale
                BigInteger u = q.unscaled;
                int s = 0;
                while (s > prefScale) {
                    BigInteger[] qr = u.divideAndRemainder(BigInteger.TEN);
                    if (qr[1].signum() != 0) break;
                    u = qr[0];
                    s--;
                }
                q = new BigDecimal(u, s);
            }
        }
        return q;
    }

    public BigDecimal divideToIntegralValue(BigDecimal divisor, MathContext mc) {
        if (mc.getPrecision() == 0) return divideToIntegralValue(divisor);
        BigDecimal q = divideToIntegralValue(divisor);
        if (q.precision() > mc.getPrecision()) {
            BigDecimal stripped = q.stripTrailingZeros();
            if (stripped.precision() > mc.getPrecision()) throw new ArithmeticException("Division impossible");
            return stripped;
        }
        return q;
    }

    public BigDecimal remainder(BigDecimal divisor) {
        return divideAndRemainder(divisor)[1];
    }

    public BigDecimal remainder(BigDecimal divisor, MathContext mc) {
        return divideAndRemainder(divisor, mc)[1];
    }

    public BigDecimal[] divideAndRemainder(BigDecimal divisor) {
        BigDecimal q = divideToIntegralValue(divisor);
        BigDecimal r = subtract(q.multiply(divisor));
        return new BigDecimal[]{q, r};
    }

    public BigDecimal[] divideAndRemainder(BigDecimal divisor, MathContext mc) {
        if (mc.getPrecision() == 0) return divideAndRemainder(divisor);
        BigDecimal q = divideToIntegralValue(divisor, mc);
        BigDecimal r = subtract(q.multiply(divisor)).round(mc);
        return new BigDecimal[]{q, r};
    }

    public BigDecimal sqrt(MathContext mc) {
        if (signum() < 0) throw new ArithmeticException("Attempted square root of negative BigDecimal");
        int prefScale = Math.floorDiv(scale, 2);
        if (signum() == 0) return new BigDecimal(BigInteger.ZERO, prefScale);
        int prec = mc.getPrecision();
        if (prec == 0) {
            // Exact square root required
            BigInteger u = unscaled;
            int s = scale;
            if ((s & 1) != 0) {
                u = u.multiply(BigInteger.TEN);
                s++;
            }
            BigInteger[] sr = u.sqrtAndRemainder();
            if (sr[1].signum() != 0) throw new ArithmeticException("Rounding necessary");
            BigDecimal exact = new BigDecimal(sr[0], s >> 1);
            return exact.scale > prefScale ? exact.stripTrailingZeros() : exact;
        }
        // Scale input to even scale so integer sqrt has prec + 2 digits, then round with exact sticky bit
        int targetDigits = prec + 2;
        int curDigits = precision();
        int extraPairs = Math.max(0, (2 * targetDigits - curDigits + 2) >>> 1);
        long workScale = (long) scale + 2L * extraPairs;
        BigInteger workU = unscaled;
        if ((workScale & 1L) != 0L) {
            workU = workU.multiply(BigInteger.TEN);
            workScale++;
        }
        if (extraPairs > 0) workU = workU.multiply(pow10(2 * extraPairs));

        BigInteger[] sr = workU.sqrtAndRemainder();
        BigInteger root = sr[0];
        boolean exact = sr[1].signum() == 0;
        int rootScale = checkScale(workScale >>> 1);
        if (exact) {
            BigDecimal bd = new BigDecimal(root, rootScale);
            BigInteger u = bd.unscaled;
            long s = bd.scale;
            while (s > prefScale) {
                BigInteger[] qr = u.divideAndRemainder(BigInteger.TEN);
                if (qr[1].signum() != 0) break;
                u = qr[0];
                s--;
            }
            return new BigDecimal(u, checkScale(s)).round(mc);
        }
        // Compute exact rounded root to `prec` digits using exact comparison against (q + 0.5)^2
        int rootPrec = decimalDigits(root);
        int drop = rootPrec - prec;
        if (drop <= 0) {
            // Shouldn't happen with targetDigits = prec + 2, but safe fallback
            return new BigDecimal(root, rootScale).round(mc);
        }
        int finalScale = checkScale((long) rootScale - drop);
        BigInteger scalePow = pow10(drop);
        BigInteger q = root.divide(scalePow);
        if (mc.getRoundingMode() == RoundingMode.UNNECESSARY) {
            throw new ArithmeticException("Rounding necessary");
        }
        // Compare workU against (2*q + 1)^2 * (10^(2*drop)) / 4
        BigInteger twoQPlus1 = q.shiftLeft(1).add(BigInteger.ONE);
        BigInteger midSq = twoQPlus1.multiply(twoQPlus1).multiply(pow10(2 * drop));
        int halfCmp = workU.shiftLeft(2).compareTo(midSq);
        boolean inc = switch (mc.getRoundingMode()) {
            case UP, CEILING -> true;
            case DOWN, FLOOR -> false;
            case HALF_UP -> halfCmp >= 0;
            case HALF_DOWN -> halfCmp > 0;
            case HALF_EVEN -> halfCmp > 0 || (halfCmp == 0 && q.testBit(0));
            case UNNECESSARY -> false;
        };
        if (inc) {
            q = q.add(BigInteger.ONE);
            if (decimalDigits(q) > prec) {
                q = q.divide(BigInteger.TEN);
                finalScale = checkScale((long) finalScale - 1L);
            }
        }
        long s = finalScale;
        while (s > prefScale) {
            BigInteger[] qr = q.divideAndRemainder(BigInteger.TEN);
            if (qr[1].signum() != 0) break;
            q = qr[0];
            s--;
        }
        return new BigDecimal(q, checkScale(s));
    }

    public BigDecimal pow(int n) {
        if (n < 0 || n > 999999999) throw new ArithmeticException("Invalid operation");
        int newScale = checkScale((long) scale * n);
        return new BigDecimal(unscaled.pow(n), newScale);
    }

    public BigDecimal pow(int n, MathContext mc) {
        if (mc.getPrecision() == 0) return pow(n);
        if (n < -999999999 || n > 999999999) throw new ArithmeticException("Invalid operation");
        if (n == 0) return ONE;
        MathContext work = new MathContext(mc.getPrecision() + 6, RoundingMode.HALF_EVEN);
        int exp = Math.abs(n);
        BigDecimal base = this;
        BigDecimal acc = ONE;
        while (exp > 0) {
            if ((exp & 1) != 0) acc = acc.multiply(base, work);
            exp >>>= 1;
            if (exp > 0) base = base.multiply(base, work);
        }
        if (n < 0) acc = ONE.divide(acc, mc);
        else acc = acc.round(mc);
        return acc;
    }

    public BigDecimal abs() {
        return signum() < 0 ? negate() : this;
    }

    public BigDecimal abs(MathContext mc) {
        return signum() < 0 ? negate(mc) : plus(mc);
    }

    public BigDecimal negate() {
        return new BigDecimal(unscaled.negate(), scale);
    }

    public BigDecimal negate(MathContext mc) {
        return negate().round(mc);
    }

    public BigDecimal plus() {
        return this;
    }

    public BigDecimal plus(MathContext mc) {
        return mc.getPrecision() == 0 ? this : round(mc);
    }

    // ---- Comparison, Equality, Hashing ----

    @Override
    public int compareTo(BigDecimal val) {
        int s1 = signum(), s2 = val.signum();
        if (s1 != s2) return s1 < s2 ? -1 : 1;
        if (s1 == 0) return 0;
        if (scale == val.scale) return unscaled.compareTo(val.unscaled);
        long top1 = (long) precision() - scale;
        long top2 = (long) val.precision() - val.scale;
        if (top1 != top2) return (top1 < top2 ? -1 : 1) * s1;
        if (scale > val.scale) {
            return unscaled.compareTo(val.unscaled.multiply(pow10(scale - val.scale)));
        }
        return unscaled.multiply(pow10(val.scale - scale)).compareTo(val.unscaled);
    }

    @Override
    public boolean equals(Object x) {
        return x instanceof BigDecimal o && scale == o.scale && unscaled.equals(o.unscaled);
    }

    public BigDecimal min(BigDecimal val) {
        return compareTo(val) <= 0 ? this : val;
    }

    public BigDecimal max(BigDecimal val) {
        return compareTo(val) >= 0 ? this : val;
    }

    @Override
    public int hashCode() {
        return 31 * unscaled.hashCode() + scale;
    }

    // ---- Formatting ----

    public String toPlainString() {
        String digits = unscaled.abs().toString();
        String signStr = unscaled.signum() < 0 ? "-" : "";
        if (scale == 0) return signStr.concat(digits);
        if (scale < 0) {
            if (unscaled.signum() == 0) return "0";
            StringBuilder b = new StringBuilder(signStr).append(digits);
            for (long i = scale; i < 0L; i++) b.append('0');
            return b.toString();
        }
        int before = digits.length() - scale;
        if (before > 0) {
            return new StringBuilder(signStr).append(digits, 0, before).append('.')
                    .append(digits, before, digits.length()).toString();
        }
        StringBuilder b = new StringBuilder(signStr).append("0.");
        for (int i = before; i < 0; i++) b.append('0');
        return b.append(digits).toString();
    }

    @Override
    public String toString() {
        String digits = unscaled.abs().toString();
        long adjusted = -(long) scale + (digits.length() - 1);
        if (scale >= 0 && adjusted >= -6L) return toPlainString();
        StringBuilder b = new StringBuilder(unscaled.signum() < 0 ? "-" : "");
        b.append(digits.charAt(0));
        if (digits.length() > 1) b.append('.').append(digits, 1, digits.length());
        if (adjusted != 0L) b.append('E').append(adjusted > 0L ? "+" : "").append(adjusted);
        return b.toString();
    }

    public String toEngineeringString() {
        String digits = unscaled.abs().toString();
        long adjusted = -(long) scale + (digits.length() - 1);
        if (scale >= 0 && adjusted >= -6L) return toPlainString();
        int rem = (int) Math.floorMod(adjusted, 3L);
        long engExp = adjusted - rem;
        int intDigits = rem + 1;
        StringBuilder b = new StringBuilder(unscaled.signum() < 0 ? "-" : "");
        if (unscaled.signum() == 0) {
            // Special case for 0 with scale outside plain range
            int zeroShift = (int) Math.floorMod(-(long) scale, 3L);
            engExp = -(long) scale - zeroShift;
            if (zeroShift == 0) {
                b.append('0');
            } else {
                b.append("0.");
                for (int i = 0; i < 3 - zeroShift; i++) b.append('0');
                engExp += 3L;
            }
        } else if (intDigits >= digits.length()) {
            b.append(digits);
            for (int i = digits.length(); i < intDigits; i++) b.append('0');
        } else {
            b.append(digits, 0, intDigits).append('.').append(digits, intDigits, digits.length());
        }
        if (engExp != 0L) b.append('E').append(engExp > 0L ? "+" : "").append(engExp);
        return b.toString();
    }

    // ---- Numeric Conversions ----

    public BigInteger toBigInteger() {
        return setScale(0, RoundingMode.DOWN).unscaled;
    }

    public BigInteger toBigIntegerExact() {
        return setScale(0, RoundingMode.UNNECESSARY).unscaled;
    }

    @Override
    public long longValue() {
        return toBigInteger().longValue();
    }

    public long longValueExact() {
        return toBigIntegerExact().longValueExact();
    }

    @Override
    public int intValue() {
        return toBigInteger().intValue();
    }

    public int intValueExact() {
        return toBigIntegerExact().intValueExact();
    }

    public short shortValueExact() {
        return toBigIntegerExact().shortValueExact();
    }

    public byte byteValueExact() {
        return toBigIntegerExact().byteValueExact();
    }

    @Override
    public float floatValue() {
        return Float.parseFloat(toString());
    }

    @Override
    public double doubleValue() {
        return Double.parseDouble(toString());
    }
}
