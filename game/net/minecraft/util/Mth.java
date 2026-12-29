package net.minecraft.util;

/**
 * The stand-in for the game's Mth: what Mekanism uses of it, observed (`standins`, probe/MthProbe.java) on numbers
 * chosen to pin it down (zeros of both signs, halves, the ints' bounds, NaN, infinities). Its sine and cosine read the
 * game's table (HorizonSine) as Horizon does; its atan2 isn't here: the game reads it from tables built with
 * Math.asin and Math.cos, whose last bit Rust's functions don't promise.
 */
public class Mth {
    public static final float SQRT_OF_TWO = (float) Math.sqrt(2.0);

    public static final float PI = (float) Math.PI;
    public static final float HALF_PI = (float) (Math.PI / 2);
    public static final float TWO_PI = (float) (Math.PI * 2);
    public static final float DEG_TO_RAD = (float) (Math.PI / 180.0);
    public static final float RAD_TO_DEG = 180.0F / (float) Math.PI;
    public static final float EPSILON = 1.0E-5F;
    public static final org.joml.Vector3f Y_AXIS = new org.joml.Vector3f(0.0F, 1.0F, 0.0F);
    public static final org.joml.Vector3f X_AXIS = new org.joml.Vector3f(1.0F, 0.0F, 0.0F);
    public static final org.joml.Vector3f Z_AXIS = new org.joml.Vector3f(0.0F, 0.0F, 1.0F);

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

    // ---- the rest of it, by their names (those whose name doesn't say all observed: essais' explore Maths; compared: probe/MthProbe)

    public static long lfloor(double value) {
        return (long) Math.floor(value);
    }

    public static float abs(float value) {
        return Math.abs(value);
    }

    public static int abs(int value) {
        return Math.abs(value);
    }

    public static long clamp(long value, long min, long max) {
        return Math.min(Math.max(value, min), max);
    }

    public static double clampedLerp(double start, double end, double delta) {
        return delta < 0.0 ? start : delta > 1.0 ? end : lerp(delta, start, end);
    }

    public static float clampedLerp(float start, float end, float delta) {
        return delta < 0.0F ? start : delta > 1.0F ? end : lerp(delta, start, end);
    }

    public static double absMax(double x, double y) {
        return Math.max(Math.abs(x), Math.abs(y));
    }

    public static int floorDiv(int dividend, int divisor) {
        return Math.floorDiv(dividend, divisor);
    }

    public static int positiveModulo(int x, int y) {
        return Math.floorMod(x, y);
    }

    public static float positiveModulo(float numerator, float denominator) {
        return (numerator % denominator + denominator) % denominator;
    }

    public static double positiveModulo(double numerator, double denominator) {
        return (numerator % denominator + denominator) % denominator;
    }

    public static boolean isMultipleOf(int number, int multiple) {
        return number % multiple == 0;
    }

    public static int wrapDegrees(int angle) {
        int turned = angle % 360;
        return turned >= 180 ? turned - 360 : turned < -180 ? turned + 360 : turned;
    }

    public static double wrapDegrees(double value) {
        double turned = value % 360.0;
        return turned >= 180.0 ? turned - 360.0 : turned < -180.0 ? turned + 360.0 : turned;
    }

    public static float degreesDifference(float start, float end) {
        return wrapDegrees(end - start);
    }

    public static float degreesDifferenceAbs(float start, float end) {
        return Math.abs(degreesDifference(start, end));
    }

    public static float rotateIfNecessary(float rotationToAdjust, float actualRotation, float maxDifference) {
        return actualRotation - clamp(degreesDifference(rotationToAdjust, actualRotation), -maxDifference, maxDifference);
    }

    public static float approach(float value, float limit, float stepSize) {
        float step = Math.abs(stepSize);
        return value < limit ? clamp(value + step, value, limit) : clamp(value - step, limit, value);
    }

    public static float approachDegrees(float angle, float limit, float stepSize) {
        return approach(angle, angle + degreesDifference(angle, limit), stepSize);
    }

    public static int getInt(String value, int defaultValue) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    public static int smallestEncompassingPowerOfTwo(int value) {
        int i = value - 1;
        i |= i >> 1;
        i |= i >> 2;
        i |= i >> 4;
        i |= i >> 8;
        i |= i >> 16;
        return i + 1;
    }

    public static boolean isPowerOfTwo(int value) {
        return value != 0 && (value & value - 1) == 0;
    }

    public static int ceillog2(int value) {
        int whole = isPowerOfTwo(value) ? value : smallestEncompassingPowerOfTwo(value);
        return whole == 0 ? 0 : 31 - Integer.numberOfLeadingZeros(whole);
    }

    public static int log2(int value) {
        return ceillog2(value) - (isPowerOfTwo(value) ? 0 : 1);
    }

    public static int color(float r, float g, float b) {
        return ((floor(r * 255.0F) << 8) + floor(g * 255.0F) << 8) + floor(b * 255.0F);
    }

    public static long getSeed(net.minecraft.core.Vec3i pos) {
        return getSeed(pos.getX(), pos.getY(), pos.getZ());
    }

    public static long getSeed(int x, int y, int z) {
        long mixed = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
        return mixed * mixed * 42317861L + mixed * 11L >> 16;
    }

    public static double inverseLerp(double delta, double start, double end) {
        return (delta - start) / (end - start);
    }

    public static float inverseLerp(float delta, float start, float end) {
        return (delta - start) / (end - start);
    }

    public static float invSqrt(float number) {
        return org.joml.Math.invsqrt(number);
    }

    public static double fastInvSqrt(double number) {
        double half = 0.5 * number, r = Double.longBitsToDouble(6910469410427058090L - (Double.doubleToRawLongBits(number) >> 1));
        return r * (1.5 - half * r * r);
    }

    public static float fastInvCubeRoot(float number) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.util.Mth.fastInvCubeRoot");
    }

    public static int hsvToArgb(float hue, float saturation, float value, int alpha) {
        return hsvToRgb(hue, saturation, value) & 0xFFFFFF | alpha << 24;
    }

    public static int murmurHash3Mixer(int input) {
        int h = input;
        h ^= h >>> 16;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        h *= 0xC2B2AE35;
        return h ^ h >>> 16;
    }

    public static int binarySearch(int min, int max, java.util.function.IntPredicate isTargetBeforeOrAt) {
        int wide = max - min;
        while (wide > 0) {
            int half = wide / 2, at = min + half;
            if (isTargetBeforeOrAt.test(at)) {
                wide = half;
            } else {
                min = at + 1;
                wide -= half + 1;
            }
        }
        return min;
    }

    public static double lerp2(double delta1, double delta2, double start1, double end1, double start2, double end2) {
        return lerp(delta2, lerp(delta1, start1, end1), lerp(delta1, start2, end2));
    }

    public static double lerp3(double delta1, double delta2, double delta3, double start1, double end1, double start2, double end2, double start3, double end3, double start4, double end4) {
        return lerp(delta3, lerp2(delta1, delta2, start1, end1, start2, end2), lerp2(delta1, delta2, start3, end3, start4, end4));
    }

    public static float catmullrom(float delta, float controlPoint1, float controlPoint2, float controlPoint3, float controlPoint4) {
        return 0.5F * (2.0F * controlPoint2 + (controlPoint3 - controlPoint1) * delta + (2.0F * controlPoint1 - 5.0F * controlPoint2 + 4.0F * controlPoint3 - controlPoint4) * delta * delta + (3.0F * controlPoint2 - controlPoint1 - 3.0F * controlPoint3 + controlPoint4) * delta * delta * delta);
    }

    public static double smoothstep(double input) {
        return input * input * input * (input * (input * 6.0 - 15.0) + 10.0);
    }

    public static double smoothstepDerivative(double input) {
        return 30.0 * input * input * (input - 1.0) * (input - 1.0);
    }

    public static int sign(double x) {
        return x == 0.0 ? 0 : x > 0.0 ? 1 : -1;
    }

    public static double rotLerp(double delta, double start, double end) {
        return start + delta * wrapDegrees(end - start);
    }

    public static float triangleWave(float input, float period) {
        return (Math.abs(input % period - period * 0.5F) - period * 0.25F) / (period * 0.25F);
    }

    public static float square(float value) {
        return value * value;
    }

    public static double square(double value) {
        return value * value;
    }

    public static int square(int value) {
        return value * value;
    }

    public static long square(long value) {
        return value * value;
    }

    public static double clampedMap(double input, double inputMin, double inputMax, double outputMin, double outputMax) {
        return clampedLerp(outputMin, outputMax, inverseLerp(input, inputMin, inputMax));
    }

    public static float clampedMap(float input, float inputMin, float inputMax, float outputMin, float outputMax) {
        return clampedLerp(outputMin, outputMax, inverseLerp(input, inputMin, inputMax));
    }

    public static double map(double input, double inputMin, double inputMax, double outputMin, double outputMax) {
        return lerp(inverseLerp(input, inputMin, inputMax), outputMin, outputMax);
    }

    public static float map(float input, float inputMin, float inputMax, float outputMin, float outputMax) {
        return lerp(inverseLerp(input, inputMin, inputMax), outputMin, outputMax);
    }

    public static double wobble(double input) {
        return input + (2.0 * RandomSource.create(floor(input * 3000.0)).nextDouble() - 1.0) * 1.0E-7 / 2.0;
    }

    public static int roundToward(int value, int factor) {
        return positiveCeilDiv(value, factor) * factor;
    }

    public static float normal(RandomSource random, float mean, float deviation) {
        return mean + (float) random.nextGaussian() * deviation;
    }

    public static double lengthSquared(double xDistance, double yDistance) {
        return xDistance * xDistance + yDistance * yDistance;
    }

    public static double lengthSquared(double xDistance, double yDistance, double zDistance) {
        return xDistance * xDistance + yDistance * yDistance + zDistance * zDistance;
    }

    public static float lengthSquared(float xDistance, float yDistance, float zDistance) {
        return xDistance * xDistance + yDistance * yDistance + zDistance * zDistance;
    }

    public static int quantize(double value, int factor) {
        return floor(value / factor) * factor;
    }

    public static java.util.stream.IntStream outFromOrigin(int input, int lowerBound, int upperBound) {
        return outFromOrigin(input, lowerBound, upperBound, 1);
    }

    public static org.joml.Quaternionf rotationAroundAxis(org.joml.Vector3f axis, org.joml.Quaternionf cameraOrientation, org.joml.Quaternionf output) {
        float along = axis.x * cameraOrientation.x + axis.y * cameraOrientation.y + axis.z * cameraOrientation.z;
        return output.set(axis.x * along, axis.y * along, axis.z * along, cameraOrientation.w).normalize();
    }


    /** From there out, a step each way in turn, as long as one of the two stays within. */
    public static java.util.stream.IntStream outFromOrigin(int input, int lowerBound, int upperBound, int steps) {
        if (lowerBound > upperBound) throw new IllegalArgumentException("upperbound " + upperBound + " expected to be > lowerBound " + lowerBound);
        if (steps < 1) throw new IllegalArgumentException("steps expected to be >= 1, was " + steps);
        int middle = clamp(input, lowerBound, upperBound), at = middle;
        java.util.stream.IntStream.Builder all = java.util.stream.IntStream.builder();
        while (true) {
            int far = Math.abs(middle - at);
            if (middle - far < lowerBound && middle + far > upperBound) return all.build();
            all.add(at);
            boolean below = at <= middle, up = middle + far + steps <= upperBound;
            int next = middle + far + steps;
            if (!below || !up) {
                int down = middle - far - (below ? steps : 0);
                if (down >= lowerBound) next = down;
            }
            at = next;
        }
    }

    /** Whether a ray from there, that way, meets the box: how far it comes into it and goes out of it, along each axis. */
    public static boolean rayIntersectsAABB(net.minecraft.world.phys.Vec3 start, net.minecraft.world.phys.Vec3 end, net.minecraft.world.phys.AABB boundingBox) {
        double in = 0.0, out = Double.POSITIVE_INFINITY;
        double[] from = {start.x, start.y, start.z}, way = {end.x, end.y, end.z}, low = {boundingBox.minX, boundingBox.minY, boundingBox.minZ}, high = {boundingBox.maxX, boundingBox.maxY, boundingBox.maxZ};
        for (int i = 0; i < 3; i++) {
            if (way[i] == 0.0) {
                if (from[i] < low[i] || from[i] > high[i]) return false;
                continue;
            }
            double one = (low[i] - from[i]) / way[i], two = (high[i] - from[i]) / way[i];
            in = Math.max(in, Math.min(one, two));
            out = Math.min(out, Math.max(one, two));
        }
        return in <= out;
    }

    private static final RandomSource HORIZON_RANDOM = RandomSource.create();

    public static java.util.UUID createInsecureUUID() {
        return createInsecureUUID(HORIZON_RANDOM);
    }
}
