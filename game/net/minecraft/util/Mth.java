package net.minecraft.util;

/**
 * The stand-in for the game's Mth: what Mekanism uses of it, observed (`standins`, probe/MthProbe.java) on numbers
 * chosen to pin it down (zeros of both signs, halves, the ints' bounds, NaN, infinities). Its sine and cosine read the
 * game's table (HorizonSine) as Horizon does; its atan2 isn't here: the game reads it from tables built with
 * Math.asin and Math.cos, whose last bit Rust's functions don't promise.
 */
public class Mth {
    public static final float SQRT_OF_TWO = (float) Math.sqrt(2.0);

    public Mth() {}

    /** Observed (StorageProbe): what a number has past its floor. */
    public static float frac(float number) {
        return number - floor(number);
    }

    public static double frac(double number) {
        return number - Math.floor(number);
    }

    /** Observed (StorageProbe): a colour by its hue, its saturation and its brightness, each from 0 to 1, whole. */
    public static int hsvToRgb(float hue, float saturation, float value) {
        int sixth = (int) (hue * 6.0F) % 6;
        float within = hue * 6.0F - (float) sixth, low = value * (1.0F - saturation), down = value * (1.0F - within * saturation), up = value * (1.0F - (1.0F - within) * saturation);
        float[] rgb = switch (sixth) {
            case 0 -> new float[] {value, up, low};
            case 1 -> new float[] {down, value, low};
            case 2 -> new float[] {low, value, up};
            case 3 -> new float[] {low, down, value};
            case 4 -> new float[] {up, low, value};
            case 5 -> new float[] {value, low, down};
            default -> throw new RuntimeException("Something went wrong when converting from HSV to RGB. Input was " + hue + ", " + saturation + ", " + value);
        };
        return clamp((int) (rgb[0] * 255.0F), 0, 255) << 16 | clamp((int) (rgb[1] * 255.0F), 0, 255) << 8 | clamp((int) (rgb[2] * 255.0F), 0, 255);
    }

    /**
     * The game's table at the angle's index: the angle times 10430.378 (65536 / 2π) in floats, cut to an int, its low 16
     * bits. Observed (`standins`): every entry, the angles on either side of every entry's edge, past the ints' range, NaN
     * and the infinities. Not Horizon's (Minecraft 26.3's, in doubles cut to a long), which picks other entries there.
     */
    public static float sin(float value) {
        return HorizonSine.TABLE[(int) (value * 10430.378F) & 65535];
    }

    /** The sine a quarter turn on: the index plus 16384, added in floats too. */
    public static float cos(float value) {
        return HorizonSine.TABLE[(int) (value * 10430.378F + 16384.0F) & 65535];
    }

    /** Observed: the int cast, one less when the cast went up (below MIN it wraps to MAX). */
    /** Observed (`standins`): start, plus the floor of delta times the distance. */
    public static int lerpInt(float delta, int start, int end) {
        return start + floor(delta * (end - start));
    }

    public static int floor(float f) {
        int i = (int) f;
        return f < (float) i ? i - 1 : i;
    }

    public static int floor(double d) {
        int i = (int) d;
        return d < (double) i ? i - 1 : i;
    }

    /** Observed: the int cast, one more when the cast went down (above MAX it wraps to MIN). */
    public static int ceil(float f) {
        int i = (int) f;
        return f > (float) i ? i + 1 : i;
    }

    public static int ceil(double d) {
        int i = (int) d;
        return d > (double) i ? i + 1 : i;
    }

    /** Observed: the maximum with min first, then the minimum with max (when they cross, max wins). */
    public static int clamp(int value, int min, int max) {
        return Math.min(Math.max(value, min), max);
    }

    /** Observed: min when the value is below it, else the smaller of the value and max (NaN stays NaN). */
    public static float clamp(float value, float min, float max) {
        return value < min ? min : Math.min(value, max);
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }

    /** Observed: within 1.0E-5 (a float), as a double or a float. */
    public static boolean equal(float a, float b) {
        return Math.abs(b - a) < 1.0E-5F;
    }

    public static boolean equal(double a, double b) {
        return Math.abs(b - a) < 1.0E-5F;
    }

    /** A UUID made at random, as RFC 4122 has them (version 4), of a generator's numbers (observed: probe/EntityProbe). */
    public static java.util.UUID createInsecureUUID(RandomSource random) {
        long most = random.nextLong() & ~0xF000L | 0x4000L, least = random.nextLong() & 0x3FFFFFFFFFFFFFFFL | Long.MIN_VALUE;
        return new java.util.UUID(most, least);
    }

    public static float sqrt(float f) {
        return (float) Math.sqrt(f);
    }

    public static double invSqrt(double d) {
        return 1.0 / Math.sqrt(d);
    }

    public static double length(double x, double y) {
        return Math.sqrt(x * x + y * y);
    }

    public static double length(double x, double y, double z) {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

    public static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    /** Observed: the remainder by 360, brought into [-180, 180). */
    public static float wrapDegrees(float degrees) {
        float f = degrees % 360.0F;
        if (f >= 180.0F) f -= 360.0F;
        if (f < -180.0F) f += 360.0F;
        return f;
    }

    /** Observed: a lerp along the shorter way round, by wrapDegrees of the difference. */
    public static float rotLerp(float t, float a, float b) {
        return a + t * wrapDegrees(b - a);
    }

    /** Observed: a / b rounded up, as the negated floor division of -a by b. */
    public static int positiveCeilDiv(int a, int b) {
        return -Math.floorDiv(-a, b);
    }

    /**
     * Fitted to the game's answers (1694 of them, the ints' bounds included): from a, the floor of t times one step
     * less than b - a (in floats), plus one when t is above zero.
     */
    public static int lerpDiscrete(float t, int a, int b) {
        int span = b - a;
        return a + floor(t * (float) (span - 1)) + (t > 0.0F ? 1 : 0);
    }

    // ---- random numbers between two (observed: essais' explore Slots) ----

    /** Both in it; the first when the second isn't past it. */
    public static int nextInt(RandomSource random, int minimum, int maximum) {
        return minimum >= maximum ? minimum : random.nextInt(maximum - minimum + 1) + minimum;
    }

    public static float nextFloat(RandomSource random, float minimum, float maximum) {
        return minimum >= maximum ? minimum : random.nextFloat() * (maximum - minimum) + minimum;
    }

    public static double nextDouble(RandomSource random, double minimum, double maximum) {
        return minimum >= maximum ? minimum : random.nextDouble() * (maximum - minimum) + minimum;
    }

    /** Both in it; the first past the second is refused by the generator. */
    public static int randomBetweenInclusive(RandomSource random, int minInclusive, int maxInclusive) {
        return random.nextInt(maxInclusive - minInclusive + 1) + minInclusive;
    }

    public static float randomBetween(RandomSource random, float minInclusive, float maxExclusive) {
        return random.nextFloat() * (maxExclusive - minInclusive) + minInclusive;
    }

    /** The angle to a point, by a table (Horizon's horizon-core/src/geometry/trig.rs, `atan2`, MIT; observed: probe/PlacingProbe). */
    public static double atan2(double y, double x) {
        double far = x * x + y * y;
        if (Double.isNaN(far)) return Double.NaN;
        boolean below = y < 0.0, left = x < 0.0;
        if (below) y = -y;
        if (left) x = -x;
        boolean steep = y > x;
        if (steep) {
            double t = x;
            x = y;
            y = t;
        }
        double half = 0.5 * far, r = Double.longBitsToDouble(6910469410427058090L - (Double.doubleToRawLongBits(far) >> 1));
        r *= 1.5 - half * r * r;
        x *= r;
        y *= r;
        double bias = Double.longBitsToDouble(4805340802404319232L), near = bias + y;
        int index = (int) Double.doubleToRawLongBits(near);
        double sine = HorizonAngles.SINES[index], cosine = HorizonAngles.COSINES[index], rest = y * cosine - x * (near - bias);
        double angle = sine + (6.0 + rest * rest) * rest * 0.16666666666666666;
        if (steep) angle = Math.PI / 2 - angle;
        if (left) angle = Math.PI - angle;
        return below ? -angle : angle;
    }
}
