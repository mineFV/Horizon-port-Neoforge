package org.example.openlib;

/** String switches, long and double arithmetic, and varargs. */
public final class Calc {
    private Calc() {}

    public static int wordScore(String word) {
        return switch (word) {
            case "alpha" -> 10;
            case "beta", "gamma" -> 25;
            case "delta" -> 42;
            case "omega" -> 99;
            case "" -> 0;
            default -> word.length() * 3;
        };
    }

    public static long mixLongs(long a, long b, int shift) {
        long x = (a * 6364136223846793005L) + b;
        long y = (x >>> shift) ^ (x << (64 - (shift & 63)));
        long div = b == 0 ? 0L : a / b;
        long rem = b == 0 ? 0L : a % b;
        return y ^ (div + rem);
    }

    public static double mixDoubles(double a, double b) {
        double sum = a + b;
        double prod = a * b;
        double q = b == 0.0 ? Double.NaN : a / b;
        double r = b == 0.0 ? Double.NaN : a % b;
        return Math.max(sum, prod) - Math.min(q, r);
    }

    public static String joinWeighted(String sep, double... values) {
        StringBuilder sb = new StringBuilder();
        double acc = 0.0;
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(sep);
            acc += values[i] * (i + 1);
            sb.append(values[i]);
        }
        return sb.append("=>").append(acc).toString();
    }
}
