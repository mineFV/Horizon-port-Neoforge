package java.math;

import java.util.Arrays;
import java.util.Objects;
import java.util.Random;

/**
 * The model of java.math.BigInteger: arbitrary-precision signed integers stored as little-endian
 * unsigned 32-bit limbs (limbs[0] least significant, trimmed with no trailing zeros) and a sign
 * in {-1, 0, 1}. Uses 64-bit word arithmetic, Karatsuba multiplication for large operands, Knuth
 * Algorithm D for multi-limb division, binary/Euclidean gcd, Newton sqrt, and Miller-Rabin primality.
 */
public class BigInteger extends Number implements Comparable<BigInteger> {
    private static final int[] NO_LIMBS = new int[0];
    private static final long WORD_MASK = 0xFFFFFFFFL;
    private static final int KARATSUBA_CUTOFF = 48;

    private static final BigInteger[] SMALL_POS = new BigInteger[17];
    private static final BigInteger[] SMALL_NEG = new BigInteger[17];

    static {
        for (int i = 1; i <= 16; i++) {
            SMALL_POS[i] = new BigInteger(1, new int[]{i});
            SMALL_NEG[i] = new BigInteger(-1, new int[]{i});
        }
    }

    public static final BigInteger ZERO = new BigInteger(0, NO_LIMBS);
    public static final BigInteger ONE = SMALL_POS[1];
    public static final BigInteger TWO = SMALL_POS[2];
    public static final BigInteger TEN = SMALL_POS[10];

    /** -1, 0, or +1. */
    final int sign;
    /** Little-endian unsigned 32-bit limbs; empty iff sign == 0; top limb always non-zero. */
    final int[] limbs;

    private BigInteger(int sign, int[] limbs) {
        int len = trimLen(limbs);
        if (len == 0 || sign == 0) {
            this.sign = 0;
            this.limbs = NO_LIMBS;
        } else {
            this.sign = sign < 0 ? -1 : 1;
            this.limbs = len == limbs.length ? limbs : Arrays.copyOf(limbs, len);
        }
    }

    private static int trimLen(int[] a) {
        int n = a.length;
        while (n > 0 && a[n - 1] == 0) n--;
        return n;
    }

    private static BigInteger ofLimbs(int sign, int[] limbs) {
        int len = trimLen(limbs);
        if (len == 0 || sign == 0) return ZERO;
        if (len == 1 && (limbs[0] & WORD_MASK) <= 16L) {
            int v = limbs[0];
            return sign > 0 ? SMALL_POS[v] : SMALL_NEG[v];
        }
        return new BigInteger(sign, len == limbs.length ? limbs : Arrays.copyOf(limbs, len));
    }

    public static BigInteger valueOf(long val) {
        if (val == 0L) return ZERO;
        if (val > 0L && val <= 16L) return SMALL_POS[(int) val];
        if (val < 0L && val >= -16L) return SMALL_NEG[(int) -val];
        int s = val < 0L ? -1 : 1;
        long mag = val < 0L ? -val : val;
        int lo = (int) mag;
        int hi = (int) (mag >>> 32);
        return hi == 0 ? new BigInteger(s, new int[]{lo}) : new BigInteger(s, new int[]{lo, hi});
    }

    // ---- Constructors ----

    public BigInteger(byte[] val, int off, int len) {
        Objects.requireNonNull(val);
        if (off < 0 || len < 0 || off > val.length - len) {
            throw new IndexOutOfBoundsException();
        }
        if (len == 0) {
            this.sign = 0;
            this.limbs = NO_LIMBS;
            return;
        }
        if (val[off] < 0) {
            this.sign = -1;
            this.limbs = decodeNegativeBytes(val, off, len);
        } else {
            int[] mag = decodeUnsignedBytes(val, off, len);
            if (mag.length == 0) {
                this.sign = 0;
                this.limbs = NO_LIMBS;
            } else {
                this.sign = 1;
                this.limbs = mag;
            }
        }
    }

    public BigInteger(byte[] val) {
        this(requireNonEmpty(val), 0, val.length);
    }

    private static byte[] requireNonEmpty(byte[] val) {
        if (val.length == 0) throw new NumberFormatException("Zero length BigInteger");
        return val;
    }

    public BigInteger(int signum, byte[] magnitude, int off, int len) {
        Objects.requireNonNull(magnitude);
        if (off < 0 || len < 0 || off > magnitude.length - len) {
            throw new IndexOutOfBoundsException();
        }
        if (signum < -1 || signum > 1) throw new NumberFormatException("Invalid signum value");
        int[] mag = decodeUnsignedBytes(magnitude, off, len);
        if (mag.length == 0) {
            this.sign = 0;
            this.limbs = NO_LIMBS;
        } else {
            if (signum == 0) throw new NumberFormatException("signum-magnitude mismatch");
            this.sign = signum;
            this.limbs = mag;
        }
    }

    public BigInteger(int signum, byte[] magnitude) {
        this(signum, magnitude, 0, magnitude.length);
    }

    public BigInteger(String val, int radix) {
        if (radix < Character.MIN_RADIX || radix > Character.MAX_RADIX) {
            throw new NumberFormatException("Radix out of range");
        }
        int len = val.length();
        if (len == 0) throw new NumberFormatException("Zero length BigInteger");
        int pos = 0;
        int s = 1;
        char first = val.charAt(0);
        if (first == '-' || first == '+') {
            if (first == '-') s = -1;
            pos = 1;
            if (pos == len) throw new NumberFormatException("Zero length BigInteger");
        }
        while (pos < len && Character.digit(val.charAt(pos), radix) == 0) pos++;
        if (pos == len) {
            this.sign = 0;
            this.limbs = NO_LIMBS;
            return;
        }
        // Choose chunk width so radix^chunkDigits fits in signed positive int (< 2^31)
        int chunkDigits = 1;
        long chunkRadix = radix;
        while (chunkRadix * radix <= 0x7FFFFFFFL) {
            chunkRadix *= radix;
            chunkDigits++;
        }
        int[] acc = new int[Math.max(1, (len - pos) / chunkDigits + 2)];
        int accLen = 0;
        int i = pos;
        while (i < len) {
            int end = Math.min(len, i + chunkDigits);
            int chunkVal = 0;
            long mult = 1L;
            for (int k = i; k < end; k++) {
                int d = Character.digit(val.charAt(k), radix);
                if (d < 0) throw new NumberFormatException("For input string: \"" + val + "\"");
                chunkVal = chunkVal * radix + d;
                mult *= radix;
            }
            // acc = acc * mult + chunkVal
            long carry = chunkVal & WORD_MASK;
            for (int j = 0; j < accLen; j++) {
                long prod = (acc[j] & WORD_MASK) * mult + carry;
                acc[j] = (int) prod;
                carry = prod >>> 32;
            }
            if (carry != 0L) {
                if (accLen == acc.length) acc = Arrays.copyOf(acc, acc.length * 2);
                acc[accLen++] = (int) carry;
            }
            i = end;
        }
        this.sign = s;
        this.limbs = Arrays.copyOf(acc, trimLen(acc));
    }

    public BigInteger(String val) {
        this(val, 10);
    }

    public BigInteger(int numBits, Random rnd) {
        if (numBits < 0) throw new IllegalArgumentException("numBits must be non-negative");
        if (numBits == 0) {
            this.sign = 0;
            this.limbs = NO_LIMBS;
            return;
        }
        int nBytes = (numBits + 7) >>> 3;
        byte[] raw = new byte[nBytes];
        rnd.nextBytes(raw);
        int excess = (nBytes << 3) - numBits;
        raw[0] &= (byte) (0xFF >>> excess);
        int[] mag = decodeUnsignedBytes(raw, 0, nBytes);
        if (mag.length == 0) {
            this.sign = 0;
            this.limbs = NO_LIMBS;
        } else {
            this.sign = 1;
            this.limbs = mag;
        }
    }

    public BigInteger(int bitLength, int certainty, Random rnd) {
        if (bitLength < 2) throw new ArithmeticException("bitLength < 2");
        BigInteger candidate = findProbablePrime(bitLength, certainty, rnd);
        this.sign = candidate.sign;
        this.limbs = candidate.limbs;
    }

    public static BigInteger probablePrime(int bitLength, Random rnd) {
        if (bitLength < 2) throw new ArithmeticException("bitLength < 2");
        return findProbablePrime(bitLength, 100, rnd);
    }

    private static int[] decodeUnsignedBytes(byte[] src, int off, int len) {
        int end = off + len;
        while (off < end && src[off] == 0) off++;
        int sigBytes = end - off;
        if (sigBytes == 0) return NO_LIMBS;
        int nLimbs = (sigBytes + 3) >>> 2;
        int[] res = new int[nLimbs];
        int bytePos = end;
        for (int i = 0; i < nLimbs; i++) {
            int w = 0;
            for (int shift = 0; shift < 32 && bytePos > off; shift += 8) {
                w |= (src[--bytePos] & 0xFF) << shift;
            }
            res[i] = w;
        }
        return res;
    }

    private static int[] decodeNegativeBytes(byte[] src, int off, int len) {
        int end = off + len;
        while (off < end && src[off] == -1) off++;
        if (off == end) return new int[]{1};
        int sigBytes = end - off;
        int nLimbs = (sigBytes + 3) >>> 2;
        int[] res = new int[nLimbs];
        int bytePos = end;
        // Invert bits and add 1 (two's complement negation)
        long carry = 1L;
        for (int i = 0; i < nLimbs; i++) {
            int w = 0;
            for (int shift = 0; shift < 32 && bytePos > off; shift += 8) {
                int inverted = (~src[--bytePos]) & 0xFF;
                w |= inverted << shift;
            }
            long sum = (w & WORD_MASK) + carry;
            res[i] = (int) sum;
            carry = sum >>> 32;
        }
        if (carry != 0L) {
            int[] bigger = Arrays.copyOf(res, nLimbs + 1);
            bigger[nLimbs] = (int) carry;
            return bigger;
        }
        int trimmed = trimLen(res);
        return trimmed == res.length ? res : Arrays.copyOf(res, trimmed);
    }

    // ---- Low-level unsigned limb arithmetic ----

    private static int cmpMag(int[] a, int[] b) {
        if (a.length != b.length) return a.length < b.length ? -1 : 1;
        for (int i = a.length - 1; i >= 0; i--) {
            int c = Integer.compareUnsigned(a[i], b[i]);
            if (c != 0) return c;
        }
        return 0;
    }

    private static int[] addMag(int[] a, int[] b) {
        if (a.length < b.length) {
            int[] t = a; a = b; b = t;
        }
        int[] out = new int[a.length + 1];
        long carry = 0L;
        int i = 0;
        for (; i < b.length; i++) {
            long sum = (a[i] & WORD_MASK) + (b[i] & WORD_MASK) + carry;
            out[i] = (int) sum;
            carry = sum >>> 32;
        }
        for (; i < a.length; i++) {
            long sum = (a[i] & WORD_MASK) + carry;
            out[i] = (int) sum;
            carry = sum >>> 32;
        }
        if (carry != 0L) {
            out[a.length] = (int) carry;
            return out;
        }
        return Arrays.copyOf(out, a.length);
    }

    /** Assumes |a| >= |b|. */
    private static int[] subMag(int[] a, int[] b) {
        int[] out = new int[a.length];
        long borrow = 0L;
        int i = 0;
        for (; i < b.length; i++) {
            long diff = (a[i] & WORD_MASK) - (b[i] & WORD_MASK) - borrow;
            out[i] = (int) diff;
            borrow = (diff < 0L) ? 1L : 0L;
        }
        for (; i < a.length; i++) {
            long diff = (a[i] & WORD_MASK) - borrow;
            out[i] = (int) diff;
            borrow = (diff < 0L) ? 1L : 0L;
        }
        int len = trimLen(out);
        return len == out.length ? out : Arrays.copyOf(out, len);
    }

    private static int[] mulSchoolbook(int[] a, int[] b) {
        int na = a.length, nb = b.length;
        int[] out = new int[na + nb];
        for (int i = 0; i < na; i++) {
            long ai = a[i] & WORD_MASK;
            if (ai == 0L) continue;
            long carry = 0L;
            for (int j = 0; j < nb; j++) {
                long prod = ai * (b[j] & WORD_MASK) + (out[i + j] & WORD_MASK) + carry;
                out[i + j] = (int) prod;
                carry = prod >>> 32;
            }
            out[i + nb] = (int) carry;
        }
        int len = trimLen(out);
        return len == out.length ? out : Arrays.copyOf(out, len);
    }

    private static int[] mulMag(int[] a, int[] b) {
        if (a.length == 0 || b.length == 0) return NO_LIMBS;
        if (a.length < KARATSUBA_CUTOFF || b.length < KARATSUBA_CUTOFF) {
            return mulSchoolbook(a, b);
        }
        int half = (Math.max(a.length, b.length) + 1) >>> 1;
        int[] aLo = sliceLimbs(a, 0, Math.min(half, a.length));
        int[] aHi = sliceLimbs(a, half, a.length);
        int[] bLo = sliceLimbs(b, 0, Math.min(half, b.length));
        int[] bHi = sliceLimbs(b, half, b.length);

        int[] z0 = mulMag(aLo, bLo);
        int[] z2 = mulMag(aHi, bHi);
        int[] sumA = addMag(aLo, aHi);
        int[] sumB = addMag(bLo, bHi);
        int[] z1 = subMag(subMag(mulMag(sumA, sumB), z0), z2);

        int[] res = new int[a.length + b.length];
        addShifted(res, z0, 0);
        addShifted(res, z1, half);
        addShifted(res, z2, half * 2);
        int len = trimLen(res);
        return len == res.length ? res : Arrays.copyOf(res, len);
    }

    private static int[] sliceLimbs(int[] a, int from, int to) {
        if (from >= to) return NO_LIMBS;
        int end = to;
        while (end > from && a[end - 1] == 0) end--;
        return end == from ? NO_LIMBS : Arrays.copyOfRange(a, from, end);
    }

    private static void addShifted(int[] acc, int[] src, int shift) {
        long carry = 0L;
        int i = 0;
        for (; i < src.length; i++) {
            long sum = (acc[shift + i] & WORD_MASK) + (src[i] & WORD_MASK) + carry;
            acc[shift + i] = (int) sum;
            carry = sum >>> 32;
        }
        int idx = shift + i;
        while (carry != 0L && idx < acc.length) {
            long sum = (acc[idx] & WORD_MASK) + carry;
            acc[idx++] = (int) sum;
            carry = sum >>> 32;
        }
    }

    /** Knuth Algorithm D unsigned limb division; returns {quotientLimbs, remainderLimbs}. */
    private static int[][] divRemMag(int[] u, int[] v) {
        int cmp = cmpMag(u, v);
        if (cmp < 0) return new int[][]{NO_LIMBS, u};
        if (cmp == 0) return new int[][]{new int[]{1}, NO_LIMBS};
        if (v.length == 1) {
            long d = v[0] & WORD_MASK;
            int[] q = new int[u.length];
            long rem = 0L;
            for (int i = u.length - 1; i >= 0; i--) {
                long cur = (rem << 32) | (u[i] & WORD_MASK);
                q[i] = (int) Long.divideUnsigned(cur, d);
                rem = Long.remainderUnsigned(cur, d);
            }
            int qLen = trimLen(q);
            int[] rArr = rem == 0L ? NO_LIMBS : new int[]{(int) rem};
            return new int[][]{qLen == q.length ? q : Arrays.copyOf(q, qLen), rArr};
        }

        int n = v.length;
        int m = u.length - n;
        int shift = Integer.numberOfLeadingZeros(v[n - 1]);
        int[] vn = new int[n];
        int[] un = new int[u.length + 1];
        if (shift > 0) {
            int rshift = 32 - shift;
            for (int i = n - 1; i > 0; i--) {
                vn[i] = (v[i] << shift) | (v[i - 1] >>> rshift);
            }
            vn[0] = v[0] << shift;
            un[u.length] = u[u.length - 1] >>> rshift;
            for (int i = u.length - 1; i > 0; i--) {
                un[i] = (u[i] << shift) | (u[i - 1] >>> rshift);
            }
            un[0] = u[0] << shift;
        } else {
            System.arraycopy(v, 0, vn, 0, n);
            System.arraycopy(u, 0, un, 0, u.length);
        }

        int[] q = new int[m + 1];
        long vTop = vn[n - 1] & WORD_MASK;
        long vNext = vn[n - 2] & WORD_MASK;

        for (int j = m; j >= 0; j--) {
            long uHi = un[j + n] & WORD_MASK;
            long uMid = un[j + n - 1] & WORD_MASK;
            long uLo = un[j + n - 2] & WORD_MASK;
            long qhat;
            long rhat;
            if (uHi == vTop) {
                qhat = WORD_MASK;
                rhat = uMid + vTop;
            } else {
                long dividend = (uHi << 32) | uMid;
                qhat = Long.divideUnsigned(dividend, vTop);
                rhat = Long.remainderUnsigned(dividend, vTop);
            }
            while (rhat <= WORD_MASK && Long.compareUnsigned(qhat * vNext, (rhat << 32) | uLo) > 0) {
                qhat--;
                rhat += vTop;
            }

            // Multiply and subtract qhat * vn from un[j..j+n]
            long borrow = 0L;
            for (int i = 0; i < n; i++) {
                long p = qhat * (vn[i] & WORD_MASK);
                long pLo = p & WORD_MASK;
                long pHi = p >>> 32;
                long diff = (un[j + i] & WORD_MASK) - pLo - borrow;
                un[j + i] = (int) diff;
                borrow = pHi - (diff >> 32);
            }
            long topDiff = (un[j + n] & WORD_MASK) - borrow;
            un[j + n] = (int) topDiff;

            if (topDiff < 0L) {
                // Rare add-back step when qhat was 1 too large
                qhat--;
                long carry = 0L;
                for (int i = 0; i < n; i++) {
                    long sum = (un[j + i] & WORD_MASK) + (vn[i] & WORD_MASK) + carry;
                    un[j + i] = (int) sum;
                    carry = sum >>> 32;
                }
                un[j + n] = (int) ((un[j + n] & WORD_MASK) + carry);
            }
            q[j] = (int) qhat;
        }

        // Unnormalize remainder
        int[] rem = new int[n];
        if (shift > 0) {
            int lshift = 32 - shift;
            for (int i = 0; i < n - 1; i++) {
                rem[i] = (un[i] >>> shift) | (un[i + 1] << lshift);
            }
            rem[n - 1] = un[n - 1] >>> shift;
        } else {
            System.arraycopy(un, 0, rem, 0, n);
        }
        int qLen = trimLen(q);
        int rLen = trimLen(rem);
        return new int[][]{
                qLen == q.length ? q : Arrays.copyOf(q, qLen),
                rLen == rem.length ? rem : Arrays.copyOf(rem, rLen)
        };
    }

    // ---- Public Arithmetic ----

    public BigInteger add(BigInteger val) {
        if (val.sign == 0) return this;
        if (sign == 0) return val;
        if (sign == val.sign) return ofLimbs(sign, addMag(limbs, val.limbs));
        int cmp = cmpMag(limbs, val.limbs);
        if (cmp == 0) return ZERO;
        return cmp > 0 ? ofLimbs(sign, subMag(limbs, val.limbs)) : ofLimbs(val.sign, subMag(val.limbs, limbs));
    }

    public BigInteger subtract(BigInteger val) {
        if (val.sign == 0) return this;
        if (sign == 0) return val.negate();
        if (sign != val.sign) return ofLimbs(sign, addMag(limbs, val.limbs));
        int cmp = cmpMag(limbs, val.limbs);
        if (cmp == 0) return ZERO;
        return cmp > 0 ? ofLimbs(sign, subMag(limbs, val.limbs)) : ofLimbs(-sign, subMag(val.limbs, limbs));
    }

    public BigInteger multiply(BigInteger val) {
        if (sign == 0 || val.sign == 0) return ZERO;
        return ofLimbs(sign == val.sign ? 1 : -1, mulMag(limbs, val.limbs));
    }

    public BigInteger parallelMultiply(BigInteger val) {
        return multiply(val);
    }

    public BigInteger divide(BigInteger val) {
        if (val.sign == 0) throw new ArithmeticException("BigInteger divide by zero");
        if (sign == 0) return ZERO;
        int[][] qr = divRemMag(limbs, val.limbs);
        return ofLimbs(sign == val.sign ? 1 : -1, qr[0]);
    }

    public BigInteger[] divideAndRemainder(BigInteger val) {
        if (val.sign == 0) throw new ArithmeticException("BigInteger divide by zero");
        if (sign == 0) return new BigInteger[]{ZERO, ZERO};
        int[][] qr = divRemMag(limbs, val.limbs);
        BigInteger q = ofLimbs(sign == val.sign ? 1 : -1, qr[0]);
        BigInteger r = ofLimbs(sign, qr[1]);
        return new BigInteger[]{q, r};
    }

    public BigInteger remainder(BigInteger val) {
        if (val.sign == 0) throw new ArithmeticException("BigInteger divide by zero");
        if (sign == 0) return ZERO;
        int[][] qr = divRemMag(limbs, val.limbs);
        return ofLimbs(sign, qr[1]);
    }

    public BigInteger pow(int exponent) {
        if (exponent < 0) throw new ArithmeticException("Negative exponent");
        if (exponent == 0) return ONE;
        if (sign == 0) return ZERO;
        if (limbs.length == 1 && limbs[0] == 1) {
            return (sign < 0 && (exponent & 1) != 0) ? SMALL_NEG[1] : ONE;
        }
        int resSign = (sign < 0 && (exponent & 1) != 0) ? -1 : 1;
        int[] base = limbs;
        int[] acc = new int[]{1};
        int exp = exponent;
        while (exp > 0) {
            if ((exp & 1) != 0) acc = mulMag(acc, base);
            exp >>>= 1;
            if (exp > 0) base = mulMag(base, base);
        }
        return ofLimbs(resSign, acc);
    }

    public BigInteger sqrt() {
        if (sign < 0) throw new ArithmeticException("Negative BigInteger");
        if (sign == 0) return ZERO;
        if (limbs.length == 1) {
            long v = limbs[0] & WORD_MASK;
            long r = (long) Math.sqrt((double) v);
            while ((r + 1) * (r + 1) <= v) r++;
            while (r * r > v) r--;
            return valueOf(r);
        }
        int halfBits = (bitLength() + 1) >>> 1;
        BigInteger x = ONE.shiftLeft(halfBits);
        while (true) {
            BigInteger next = x.add(this.divide(x)).shiftRight(1);
            if (next.compareTo(x) >= 0) return x;
            x = next;
        }
    }

    public BigInteger[] sqrtAndRemainder() {
        BigInteger s = sqrt();
        return new BigInteger[]{s, this.subtract(s.multiply(s))};
    }

    public BigInteger gcd(BigInteger val) {
        if (val.sign == 0) return abs();
        if (sign == 0) return val.abs();
        BigInteger a = abs();
        BigInteger b = val.abs();
        while (b.sign != 0) {
            BigInteger r = a.remainder(b);
            a = b;
            b = r;
        }
        return a;
    }

    public BigInteger abs() {
        return sign < 0 ? new BigInteger(1, limbs) : this;
    }

    public BigInteger negate() {
        return sign == 0 ? ZERO : new BigInteger(-sign, limbs);
    }

    public int signum() {
        return sign;
    }

    public BigInteger mod(BigInteger m) {
        if (m.sign <= 0) throw new ArithmeticException("BigInteger: modulus not positive");
        BigInteger r = remainder(m);
        return r.sign < 0 ? r.add(m) : r;
    }

    public BigInteger modPow(BigInteger exponent, BigInteger m) {
        if (m.sign <= 0) throw new ArithmeticException("BigInteger: modulus not positive");
        if (exponent.sign == 0) return m.equals(ONE) ? ZERO : ONE;
        if (m.equals(ONE)) return ZERO;
        boolean invert = exponent.sign < 0;
        BigInteger base = invert ? modInverse(m) : mod(m);
        BigInteger exp = invert ? exponent.negate() : exponent;
        if (base.sign == 0) return ZERO;

        BigInteger res = ONE;
        int bits = exp.bitLength();
        for (int i = bits - 1; i >= 0; i--) {
            res = res.multiply(res).remainder(m);
            if (exp.testBit(i)) res = res.multiply(base).remainder(m);
        }
        return res;
    }

    public BigInteger modInverse(BigInteger m) {
        if (m.sign <= 0) throw new ArithmeticException("BigInteger: modulus not positive");
        if (m.equals(ONE)) return ZERO;
        BigInteger a = mod(m);
        if (a.sign == 0) throw new ArithmeticException("BigInteger not invertible.");
        BigInteger r0 = m, r1 = a;
        BigInteger t0 = ZERO, t1 = ONE;
        while (r1.sign != 0) {
            BigInteger[] qr = r0.divideAndRemainder(r1);
            BigInteger nextR = qr[1];
            BigInteger nextT = t0.subtract(qr[0].multiply(t1));
            r0 = r1;
            r1 = nextR;
            t0 = t1;
            t1 = nextT;
        }
        if (!r0.equals(ONE)) throw new ArithmeticException("BigInteger not invertible.");
        return t0.sign < 0 ? t0.add(m) : t0;
    }

    // ---- Shifts and Two's Complement Bitwise Ops ----

    public BigInteger shiftLeft(int n) {
        if (sign == 0 || n == 0) return this;
        if (n < 0) return n == Integer.MIN_VALUE ? shiftRight(Integer.MAX_VALUE).shiftRight(1) : shiftRight(-n);
        int wordShift = n >>> 5;
        int bitShift = n & 31;
        int[] out = new int[limbs.length + wordShift + (bitShift == 0 ? 0 : 1)];
        if (bitShift == 0) {
            System.arraycopy(limbs, 0, out, wordShift, limbs.length);
        } else {
            int rshift = 32 - bitShift;
            int carry = 0;
            for (int i = 0; i < limbs.length; i++) {
                out[wordShift + i] = (limbs[i] << bitShift) | carry;
                carry = limbs[i] >>> rshift;
            }
            out[wordShift + limbs.length] = carry;
        }
        return ofLimbs(sign, out);
    }

    public BigInteger shiftRight(int n) {
        if (sign == 0 || n == 0) return this;
        if (n < 0) return n == Integer.MIN_VALUE ? shiftLeft(Integer.MAX_VALUE).shiftLeft(1) : shiftLeft(-n);
        int wordShift = n >>> 5;
        int bitShift = n & 31;
        if (wordShift >= limbs.length) return sign < 0 ? SMALL_NEG[1] : ZERO;

        int newLen = limbs.length - wordShift;
        int[] out = new int[newLen];
        boolean lostBits = false;
        if (sign < 0) {
            for (int i = 0; i < wordShift; i++) {
                if (limbs[i] != 0) { lostBits = true; break; }
            }
            if (!lostBits && bitShift > 0 && (limbs[wordShift] << (32 - bitShift)) != 0) lostBits = true;
        }
        if (bitShift == 0) {
            System.arraycopy(limbs, wordShift, out, 0, newLen);
        } else {
            int lshift = 32 - bitShift;
            for (int i = 0; i < newLen - 1; i++) {
                out[i] = (limbs[wordShift + i] >>> bitShift) | (limbs[wordShift + i + 1] << lshift);
            }
            out[newLen - 1] = limbs[limbs.length - 1] >>> bitShift;
        }
        if (sign < 0 && lostBits) {
            out = addMag(out, new int[]{1});
        }
        return ofLimbs(sign, out);
    }

    /** Index of lowest non-zero limb, or -1 for zero. */
    private int firstNonZeroLimb() {
        for (int i = 0; i < limbs.length; i++) {
            if (limbs[i] != 0) return i;
        }
        return -1;
    }

    /** Returns the i-th little-endian 32-bit word of this number in infinite two's complement. */
    private int tcWord(int i, int firstNz) {
        if (sign >= 0) return i < limbs.length ? limbs[i] : 0;
        if (i >= limbs.length) return -1;
        int w = limbs[i];
        if (i < firstNz) return 0;
        return i == firstNz ? -w : ~w;
    }

    private static BigInteger fromTcWords(int[] words, boolean negative) {
        if (!negative) return ofLimbs(1, words);
        // Negate two's complement back to sign-magnitude
        int n = words.length;
        int[] mag = new int[n + 1];
        long carry = 1L;
        for (int i = 0; i < n; i++) {
            long sum = ((~words[i]) & WORD_MASK) + carry;
            mag[i] = (int) sum;
            carry = sum >>> 32;
        }
        mag[n] = (int) carry;
        return ofLimbs(-1, mag);
    }

    public BigInteger and(BigInteger val) {
        int n = Math.max(limbs.length, val.limbs.length);
        int fnzA = firstNonZeroLimb(), fnzB = val.firstNonZeroLimb();
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = tcWord(i, fnzA) & val.tcWord(i, fnzB);
        return fromTcWords(out, sign < 0 && val.sign < 0);
    }

    public BigInteger or(BigInteger val) {
        int n = Math.max(limbs.length, val.limbs.length);
        int fnzA = firstNonZeroLimb(), fnzB = val.firstNonZeroLimb();
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = tcWord(i, fnzA) | val.tcWord(i, fnzB);
        return fromTcWords(out, sign < 0 || val.sign < 0);
    }

    public BigInteger xor(BigInteger val) {
        int n = Math.max(limbs.length, val.limbs.length);
        int fnzA = firstNonZeroLimb(), fnzB = val.firstNonZeroLimb();
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = tcWord(i, fnzA) ^ val.tcWord(i, fnzB);
        return fromTcWords(out, (sign < 0) ^ (val.sign < 0));
    }

    public BigInteger not() {
        return add(ONE).negate();
    }

    public BigInteger andNot(BigInteger val) {
        int n = Math.max(limbs.length, val.limbs.length);
        int fnzA = firstNonZeroLimb(), fnzB = val.firstNonZeroLimb();
        int[] out = new int[n];
        for (int i = 0; i < n; i++) out[i] = tcWord(i, fnzA) & ~val.tcWord(i, fnzB);
        return fromTcWords(out, sign < 0 && val.sign >= 0);
    }

    public boolean testBit(int n) {
        if (n < 0) throw new ArithmeticException("Negative bit address");
        int word = n >>> 5;
        return (tcWord(word, firstNonZeroLimb()) & (1 << (n & 31))) != 0;
    }

    public BigInteger setBit(int n) {
        if (n < 0) throw new ArithmeticException("Negative bit address");
        return or(ONE.shiftLeft(n));
    }

    public BigInteger clearBit(int n) {
        if (n < 0) throw new ArithmeticException("Negative bit address");
        return andNot(ONE.shiftLeft(n));
    }

    public BigInteger flipBit(int n) {
        if (n < 0) throw new ArithmeticException("Negative bit address");
        return xor(ONE.shiftLeft(n));
    }

    public int getLowestSetBit() {
        if (sign == 0) return -1;
        int idx = firstNonZeroLimb();
        return (idx << 5) + Integer.numberOfTrailingZeros(limbs[idx]);
    }

    public int bitLength() {
        if (sign == 0) return 0;
        int topIdx = limbs.length - 1;
        int magBits = (topIdx << 5) + (32 - Integer.numberOfLeadingZeros(limbs[topIdx]));
        if (sign > 0) return magBits;
        // For negative exact powers of two (-2^k), two's-complement bitLength is k (magBits - 1).
        boolean exactPow2 = Integer.bitCount(limbs[topIdx]) == 1;
        if (exactPow2) {
            for (int i = 0; i < topIdx; i++) {
                if (limbs[i] != 0) { exactPow2 = false; break; }
            }
        }
        return exactPow2 ? magBits - 1 : magBits;
    }

    public int bitCount() {
        if (sign == 0) return 0;
        int ones = 0;
        for (int w : limbs) ones += Integer.bitCount(w);
        if (sign > 0) return ones;
        // For negative -x, count of 0-bits in two's complement equals bitCount(x - 1).
        int tz = getLowestSetBit();
        return ones + tz - 1;
    }

    // ---- Primality (Trial division + Miller-Rabin) ----

    private static final int[] SMALL_PRIMES = {
            3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47, 53, 59, 61, 67, 71, 73, 79, 83, 89, 97
    };

    public boolean isProbablePrime(int certainty) {
        if (certainty <= 0) return true;
        BigInteger n = abs();
        if (n.equals(TWO)) return true;
        if (n.compareTo(TWO) < 0 || !n.testBit(0)) return false;
        for (int p : SMALL_PRIMES) {
            BigInteger bp = valueOf(p);
            if (n.equals(bp)) return true;
            if (n.remainder(bp).sign == 0) return false;
        }
        // Write n - 1 = d * 2^s
        BigInteger nMinus1 = n.subtract(ONE);
        int s = nMinus1.getLowestSetBit();
        BigInteger d = nMinus1.shiftRight(s);
        int rounds = Math.max(1, Math.min(50, (certainty + 1) >>> 1));
        Random rng = new Random(n.hashCode() ^ 0x5DEECE66DL);
        int[] detBases = {2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37};
        for (int r = 0; r < rounds; r++) {
            BigInteger a;
            if (r < detBases.length && BigInteger.valueOf(detBases[r]).compareTo(nMinus1) < 0) {
                a = valueOf(detBases[r]);
            } else {
                do {
                    a = new BigInteger(n.bitLength(), rng);
                } while (a.compareTo(TWO) < 0 || a.compareTo(nMinus1) >= 0);
            }
            BigInteger x = a.modPow(d, n);
            if (x.equals(ONE) || x.equals(nMinus1)) continue;
            boolean composite = true;
            for (int j = 1; j < s; j++) {
                x = x.multiply(x).remainder(n);
                if (x.equals(nMinus1)) {
                    composite = false;
                    break;
                }
            }
            if (composite) return false;
        }
        return true;
    }

    public BigInteger nextProbablePrime() {
        if (sign < 0) throw new ArithmeticException("start < 0: " + this);
        if (compareTo(TWO) < 0) return TWO;
        BigInteger cand = testBit(0) ? add(TWO) : add(ONE);
        while (!cand.isProbablePrime(100)) cand = cand.add(TWO);
        return cand;
    }

    private static BigInteger findProbablePrime(int bitLength, int certainty, Random rnd) {
        if (bitLength == 2) return rnd.nextBoolean() ? TWO : valueOf(3);
        while (true) {
            BigInteger c = new BigInteger(bitLength, rnd).setBit(bitLength - 1).setBit(0);
            if (c.isProbablePrime(certainty)) return c;
        }
    }

    // ---- Comparison, Equality, Hashing ----

    @Override
    public int compareTo(BigInteger val) {
        if (sign != val.sign) return sign < val.sign ? -1 : 1;
        if (sign == 0) return 0;
        return sign > 0 ? cmpMag(limbs, val.limbs) : cmpMag(val.limbs, limbs);
    }

    @Override
    public boolean equals(Object x) {
        if (x == this) return true;
        if (!(x instanceof BigInteger o)) return false;
        return sign == o.sign && Arrays.equals(limbs, o.limbs);
    }

    public BigInteger min(BigInteger val) {
        return compareTo(val) < 0 ? this : val;
    }

    public BigInteger max(BigInteger val) {
        return compareTo(val) > 0 ? this : val;
    }

    @Override
    public int hashCode() {
        int h = 0;
        for (int i = limbs.length - 1; i >= 0; i--) {
            h = (int) (31L * h + (limbs[i] & WORD_MASK));
        }
        return h * sign;
    }

    // ---- String & Byte Conversions ----

    public String toString(int radix) {
        if (sign == 0) return "0";
        if (radix < Character.MIN_RADIX || radix > Character.MAX_RADIX) radix = 10;
        int chunkDigits = 1;
        long chunkRadix = radix;
        while (chunkRadix * radix <= 0x7FFFFFFFL) {
            chunkRadix *= radix;
            chunkDigits++;
        }
        int[] cur = limbs.clone();
        int curLen = cur.length;
        int[] chunks = new int[curLen * 2 + 2];
        int nChunks = 0;
        while (curLen > 0) {
            long rem = 0L;
            for (int i = curLen - 1; i >= 0; i--) {
                long v = (rem << 32) | (cur[i] & WORD_MASK);
                cur[i] = (int) Long.divideUnsigned(v, chunkRadix);
                rem = Long.remainderUnsigned(v, chunkRadix);
            }
            while (curLen > 0 && cur[curLen - 1] == 0) curLen--;
            if (nChunks == chunks.length) chunks = Arrays.copyOf(chunks, chunks.length * 2);
            chunks[nChunks++] = (int) rem;
        }
        StringBuilder sb = new StringBuilder(nChunks * chunkDigits + 1);
        if (sign < 0) sb.append('-');
        sb.append(Integer.toString(chunks[nChunks - 1], radix));
        for (int i = nChunks - 2; i >= 0; i--) {
            String part = Integer.toString(chunks[i], radix);
            for (int pad = chunkDigits - part.length(); pad > 0; pad--) sb.append('0');
            sb.append(part);
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return toString(10);
    }

    public byte[] toByteArray() {
        int byteLen = bitLength() / 8 + 1;
        byte[] out = new byte[byteLen];
        int fnz = firstNonZeroLimb();
        int wordIdx = 0;
        int word = 0;
        int bytesLeft = 0;
        for (int i = byteLen - 1; i >= 0; i--) {
            if (bytesLeft == 0) {
                word = tcWord(wordIdx++, fnz);
                bytesLeft = 4;
            }
            out[i] = (byte) word;
            word >>>= 8;
            bytesLeft--;
        }
        return out;
    }

    // ---- Number Conversions ----

    @Override
    public int intValue() {
        return tcWord(0, firstNonZeroLimb());
    }

    @Override
    public long longValue() {
        int fnz = firstNonZeroLimb();
        long lo = tcWord(0, fnz) & WORD_MASK;
        long hi = tcWord(1, fnz) & WORD_MASK;
        return (hi << 32) | lo;
    }

    public long longValueExact() {
        if (bitLength() <= 63) return longValue();
        throw new ArithmeticException("BigInteger out of long range");
    }

    public int intValueExact() {
        if (bitLength() <= 31) return intValue();
        throw new ArithmeticException("BigInteger out of int range");
    }

    public short shortValueExact() {
        if (bitLength() <= 15) return (short) intValue();
        throw new ArithmeticException("BigInteger out of short range");
    }

    public byte byteValueExact() {
        if (bitLength() <= 7) return (byte) intValue();
        throw new ArithmeticException("BigInteger out of byte range");
    }

    @Override
    public float floatValue() {
        if (sign == 0) return 0.0f;
        int bl = bitLength();
        if (bl <= 63) return (float) longValue();
        if (bl > 128) return sign > 0 ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
        // Shift magnitude so top bit is at bit 24 (25 bits: 24 mantissa + 1 half bit) plus sticky bit
        int shift = bl - 25;
        BigInteger absVal = abs();
        int top25 = absVal.shiftRight(shift).intValue();
        boolean sticky = absVal.getLowestSetBit() < shift;
        int mant = top25 >>> 1;
        boolean half = (top25 & 1) != 0;
        if (half && (sticky || (mant & 1) != 0)) mant++;
        int exp = bl - 1;
        if (mant == (1 << 24)) {
            mant >>>= 1;
            exp++;
        }
        if (exp > 127) return sign > 0 ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
        int bits = ((sign < 0 ? 1 : 0) << 31) | ((exp + 127) << 23) | (mant & 0x7FFFFF);
        return Float.intBitsToFloat(bits);
    }

    @Override
    public double doubleValue() {
        if (sign == 0) return 0.0;
        int bl = bitLength();
        if (bl <= 63) return (double) longValue();
        if (bl > 1024) return sign > 0 ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;
        int shift = bl - 54;
        BigInteger absVal = abs();
        long top54 = absVal.shiftRight(shift).longValue();
        boolean sticky = absVal.getLowestSetBit() < shift;
        long mant = top54 >>> 1;
        boolean half = (top54 & 1L) != 0L;
        if (half && (sticky || (mant & 1L) != 0L)) mant++;
        int exp = bl - 1;
        if (mant == (1L << 53)) {
            mant >>>= 1;
            exp++;
        }
        if (exp > 1023) return sign > 0 ? Double.POSITIVE_INFINITY : Double.NEGATIVE_INFINITY;
        long bits = ((sign < 0 ? 1L : 0L) << 63) | ((long) (exp + 1023) << 52) | (mant & 0xFFFFFFFFFFFFFL);
        return Double.longBitsToDouble(bits);
    }
}
