package java.lang;

import java.math.BigInteger;

/**
 * What Double.parseDouble and Float.parseFloat read, as Double.valueOf documents it: white space taken off as trim does,
 * an optional sign, then NaN, Infinity, decimal digits, or hexadecimal floating-point literals (0x...p...).
 */
final class FloatingText {
    private FloatingText() {}

    static boolean isHexFloat(String s) {
        String in = s.trim();
        int len = in.length();
        int i = (len > 0 && (in.charAt(0) == '-' || in.charAt(0) == '+')) ? 1 : 0;
        return len - i > 1 && in.charAt(i) == '0' && (in.charAt(i + 1) == 'x' || in.charAt(i + 1) == 'X');
    }

    static double parseHexDouble(String s) {
        HexParts hp = parseHexParts(s);
        double mag = roundHexToDouble(hp.mantissa, hp.binExp);
        return hp.negative ? -mag : mag;
    }

    static float parseHexFloat(String s) {
        HexParts hp = parseHexParts(s);
        float mag = roundHexToFloat(hp.mantissa, hp.binExp);
        return hp.negative ? -mag : mag;
    }

    private static final class HexParts {
        final boolean negative;
        final BigInteger mantissa;
        final long binExp;

        HexParts(boolean negative, BigInteger mantissa, long binExp) {
            this.negative = negative;
            this.mantissa = mantissa;
            this.binExp = binExp;
        }
    }

    private static HexParts parseHexParts(String s) {
        String in = s.trim();
        int len = in.length();
        int i = 0;
        boolean neg = false;
        if (i < len && (in.charAt(i) == '-' || in.charAt(i) == '+')) {
            neg = in.charAt(i) == '-';
            i++;
        }
        if (i + 2 > len || in.charAt(i) != '0' || (in.charAt(i + 1) != 'x' && in.charAt(i + 1) != 'X')) {
            throw NumberFormatException.forInputString(s, 10);
        }
        i += 2;
        StringBuilder hexDigits = new StringBuilder();
        boolean sawDot = false;
        int fracHexDigits = 0;
        while (i < len) {
            char c = in.charAt(i);
            if (c == '.') {
                if (sawDot) throw NumberFormatException.forInputString(s, 10);
                sawDot = true;
                i++;
            } else if (isHex(c)) {
                hexDigits.append(c);
                if (sawDot) fracHexDigits++;
                i++;
            } else {
                break;
            }
        }
        if (hexDigits.isEmpty() || i >= len || (in.charAt(i) != 'p' && in.charAt(i) != 'P')) {
            throw NumberFormatException.forInputString(s, 10);
        }
        i++;
        int expStart = i;
        if (i < len && (in.charAt(i) == '-' || in.charAt(i) == '+')) i++;
        int expDigits = i;
        while (i < len && digit(in.charAt(i))) i++;
        if (i == expDigits) throw NumberFormatException.forInputString(s, 10);
        int expEnd = i;
        if (i < len && (in.charAt(i) == 'f' || in.charAt(i) == 'F' || in.charAt(i) == 'd' || in.charAt(i) == 'D')) i++;
        if (i != len) throw NumberFormatException.forInputString(s, 10);

        BigInteger mant = new BigInteger(hexDigits.toString(), 16);
        long exp;
        try {
            exp = Long.parseLong(in.substring(expStart, expEnd));
        } catch (NumberFormatException ex) {
            exp = in.charAt(expStart) == '-' ? -1_000_000L : 1_000_000L;
        }
        long binExp = exp - 4L * fracHexDigits;
        return new HexParts(neg, mant, binExp);
    }

    private static double roundHexToDouble(BigInteger mant, long binExp) {
        if (mant.signum() == 0) return 0.0;
        int bitLen = mant.bitLength();
        long topExp = binExp + bitLen - 1;
        if (topExp > 1023) return Double.POSITIVE_INFINITY;
        if (topExp < -1075) return 0.0;
        // Target LSB exponent: max(-1074, topExp - 52)
        long targetLsb = Math.max(-1074L, topExp - 52L);
        long shift = targetLsb - binExp;
        long sig;
        if (shift <= 0) {
            sig = mant.shiftLeft((int) (-shift)).longValue();
        } else {
            int sh = (int) shift;
            BigInteger q = mant.shiftRight(sh);
            boolean half = mant.testBit(sh - 1);
            boolean sticky = mant.getLowestSetBit() < sh - 1;
            sig = q.longValue();
            if (half && (sticky || (sig & 1L) != 0L)) sig++;
        }
        if (targetLsb == -1074L && sig < (1L << 52)) {
            return Double.longBitsToDouble(sig);
        }
        long exp = targetLsb + 52L;
        if (sig >= (1L << 53)) {
            sig >>>= 1;
            exp++;
        }
        if (exp > 1023) return Double.POSITIVE_INFINITY;
        long biased = exp + 1023L;
        return Double.longBitsToDouble((biased << 52) | (sig & 0x000F_FFFF_FFFF_FFFFL));
    }

    private static float roundHexToFloat(BigInteger mant, long binExp) {
        if (mant.signum() == 0) return 0.0f;
        int bitLen = mant.bitLength();
        long topExp = binExp + bitLen - 1;
        if (topExp > 127) return Float.POSITIVE_INFINITY;
        if (topExp < -150) return 0.0f;
        long targetLsb = Math.max(-149L, topExp - 23L);
        long shift = targetLsb - binExp;
        int sig;
        if (shift <= 0) {
            sig = mant.shiftLeft((int) (-shift)).intValue();
        } else {
            int sh = (int) shift;
            BigInteger q = mant.shiftRight(sh);
            boolean half = mant.testBit(sh - 1);
            boolean sticky = mant.getLowestSetBit() < sh - 1;
            sig = q.intValue();
            if (half && (sticky || (sig & 1) != 0)) sig++;
        }
        if (targetLsb == -149L && sig < (1 << 23)) {
            return Float.intBitsToFloat(sig);
        }
        long exp = targetLsb + 23L;
        if (sig >= (1 << 24)) {
            sig >>>= 1;
            exp++;
        }
        if (exp > 127) return Float.POSITIVE_INFINITY;
        int biased = (int) (exp + 127L);
        return Float.intBitsToFloat((biased << 23) | (sig & 0x007F_FFFF));
    }

    /** The text as Rust reads it: its sign, digits, point and exponent, or NaN, inf, -inf. */
    static String read(String s) {
        String in = s.trim();
        int len = in.length();
        if (len == 0) throw new NumberFormatException("empty String");
        char first = in.charAt(0);
        int i = first == '-' || first == '+' ? 1 : 0;
        if (len - i == 3 && in.startsWith("NaN", i)) return "NaN";
        if (len - i == 8 && in.startsWith("Infinity", i)) return first == '-' ? "-inf" : "inf";
        int digits = 0;
        boolean point = false;
        for (; i < len; i++) {
            char c = in.charAt(i);
            if (c == '.') {
                if (point) throw new NumberFormatException("multiple points");
                point = true;
            } else if (digit(c)) {
                digits++;
            } else {
                break;
            }
        }
        if (digits == 0) throw NumberFormatException.forInputString(s, 10);
        if (i < len && (in.charAt(i) == 'e' || in.charAt(i) == 'E')) {
            i++;
            if (i < len && (in.charAt(i) == '-' || in.charAt(i) == '+')) i++;
            if (i == len || !digit(in.charAt(i))) throw NumberFormatException.forInputString(s, 10);
            while (i < len && digit(in.charAt(i))) i++;
        }
        int end = i;
        if (i < len && (in.charAt(i) == 'f' || in.charAt(i) == 'F' || in.charAt(i) == 'd' || in.charAt(i) == 'D')) i++;
        if (i != len) throw NumberFormatException.forInputString(s, 10);
        return in.substring(0, end);
    }

    private static boolean digit(char c) {
        return c >= '0' && c <= '9';
    }

    private static boolean isHex(char c) {
        return (c >= '0' && c <= '9') || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }
}
