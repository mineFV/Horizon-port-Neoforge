package net.minecraft.util;

/** Not the game's: the table Mth.atan2 reads: the angles whose sines are 0 to 1 by 256ths, and their cosines. */
final class HorizonAngles {
    static final double[] SINES = new double[257];
    static final double[] COSINES = new double[257];

    static {
        for (int i = 0; i < 257; i++) {
            SINES[i] = StrictMath.asin(i / 256.0);
            COSINES[i] = StrictMath.cos(SINES[i]);
        }
        // The game's table is made with HotSpot's own cosine, which differs from StrictMath's by a step for these (observed on Java 21 and 25; with
        // them, six million angles are the game's).
        int[] unlike = {61, 70, 125, 127, 141, 170, 175, 181, 182, 186};
        long[] cosines = {0x3fef140a0a086af1L, 0x3feec7cd0f2b5adfL, 0x3febed0bdee7064dL, 0x3febc8dbfdbfda88L, 0x3feab5732734fa47L, 0x3fe7ecf874b086dfL, 0x3fe75b090e40447aL, 0x3fe6a13cc8a9b946L, 0x3fe681110a985d4dL,
            0x3fe5fcb9f031317bL};
        for (int i = 0; i < unlike.length; i++) COSINES[unlike[i]] = Double.longBitsToDouble(cosines[i]);
    }

    private HorizonAngles() {}
}
