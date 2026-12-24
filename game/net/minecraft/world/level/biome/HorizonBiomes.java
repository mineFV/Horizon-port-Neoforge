package net.minecraft.world.level.biome;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.levelgen.LegacyRandomSource;

/**
 * Not the game's: the biomes of Horizon's world, for LevelReader.getBiome, and the climate noises a biome's temperature
 * reads (Biome.getTemperature).
 *
 * <p>The biome at a position is Horizon's ("biome x y z": LevelRef::biome_at, the id LevelReader.getBiome selects with
 * the level's biome zoom), and so is its climate ("climate id": LevelRef::biome_properties, from the level's biome
 * table, data packs included). One Biome is made for each id and climate, its holder kept: the game's registry holds
 * one object for a biome. A climate that changed (another world's data packs) makes another.
 *
 * <p>The noises are ported from Horizon's code (MIT): `horizon_core::noise` (SimplexNoise::get2_f64 and its gradient
 * table, GradientTable::new) and `horizon_world::worldgen::biome_temperature` (the noises' seeds and layers, the frozen
 * modifier, the height adjustment). Horizon follows 26.3, whose noises give floats; 1.21.1's SimplexNoise.getValue and
 * PerlinSimplexNoise.getValue give doubles (their signatures), so the noises and the frozen modifier are in doubles here.
 * Observed against the game's (BiomeProbe: its noises and Biome.getTemperature).
 */
public final class HorizonBiomes {
    private HorizonBiomes() {}

    /** The noise of the height adjustment: one layer, seed 1234. */
    private static final Simplex HEIGHT = new Simplex(new LegacyRandomSource(1234L));
    /** The noise biomes are told apart by (BIOME_INFO_NOISE), which the frozen modifier reads: one layer, seed 2345. */
    private static final Simplex INFO = new Simplex(new LegacyRandomSource(2345L));
    /** The frozen modifier's noise: three layers drawn in turn from one generator of seed 3456 (Horizon's order). */
    private static final Simplex[] FROZEN;
    private static final double[] FROZEN_FREQUENCY = {1.0, 0.5, 0.25};
    private static final double[] FROZEN_AMPLITUDE = {1.0 / 7.0, 2.0 / 7.0, 4.0 / 7.0};

    static {
        LegacyRandomSource random = new LegacyRandomSource(3456L);
        FROZEN = new Simplex[] {new Simplex(random), new Simplex(random), new Simplex(random)};
    }

    /** The y above which a biome's temperature is lowered with the height: Horizon's sea level plus 17 (63 + 17). */
    private static final int ADJUSTED_ABOVE = 80;

    private static final java.util.Map<String, Holder<Biome>> HOLDERS = new java.util.HashMap<>();

    /** The biome manager of one of Horizon's world's levels (Level.getBiomeManager), which asks it as the level does. */
    public static BiomeManager of(net.minecraft.world.level.Level level) {
        return new BiomeManager(level);
    }

    /**
     * The biome at a position of Horizon's world, as LevelReader.getBiome gives it: the holder of its registry's
     * biome. Refused where Horizon's world has none (a column not loaded).
     */
    public static synchronized Holder<Biome> at(net.minecraft.world.level.BlockGetter level, BlockPos pos) {
        String id = HorizonWorld.biome(level, pos);
        if (id == null) throw new UnsupportedOperationException("the biome at " + pos + " isn't known: Horizon's world has none there, its column isn't loaded (horizon-port-neoforge)");
        String climate = HorizonWorld.climate(id);
        if (climate == null) throw new IllegalStateException("Horizon's world doesn't know the biome " + id + " it gave at " + pos);
        Holder<Biome> kept = HOLDERS.get(id);
        if (kept != null && kept.value().horizonClimate.equals(climate)) return kept;
        String[] parts = climate.split(" ");
        Biome biome = new Biome(Float.intBitsToFloat(Integer.parseInt(parts[0])), Float.intBitsToFloat(Integer.parseInt(parts[1])),
                parts[2].equals("true"), parts[3].equals("true"), climate);
        Holder<Biome> made = new Holder.Reference<>(ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, ResourceLocation.parse(id)), biome);
        HOLDERS.put(id, made);
        return made;
    }

    /** A biome of this climate, for the probe (BiomeProbe), which has no world to ask. Not the game's API. */
    public static Biome make(float temperature, float downfall, boolean hasPrecipitation, boolean frozen) {
        return new Biome(temperature, downfall, hasPrecipitation, frozen, "");
    }

    /**
     * Biome.getTemperature's value for a biome's climate at a position (Horizon's BiomeTemperatureSettings::height_adjusted):
     * its base temperature, or 0.2 where its frozen modifier says (the frozen oceans), lowered with the height above
     * y 80 by the height noise.
     */
    static float temperature(float base, boolean frozen, BlockPos pos) {
        float temperature = frozen ? frozen(pos, base) : base;
        if (pos.getY() > ADJUSTED_ABOVE) {
            // A float times 8 is exact: casting the double before or after the product gives the same float.
            float variation = (float) HEIGHT.get2((double) ((float) pos.getX() / 8.0F), (double) ((float) pos.getZ() / 8.0F)) * 8.0F;
            return temperature - (variation + (float) pos.getY() - (float) ADJUSTED_ABOVE) * 0.05F / 40.0F;
        }
        return temperature;
    }

    /** The frozen modifier's temperature (Biome.TemperatureModifier.FROZEN): as frozen gives it. */
    static float frozenTemperature(BlockPos pos, float temperature) {
        return frozen(pos, temperature);
    }

    /** The frozen modifier (Horizon's TemperatureModifier::modify, Frozen), in doubles as 1.21.1's noises give them. */
    private static float frozen(BlockPos pos, float base) {
        double x = (double) pos.getX();
        double z = (double) pos.getZ();
        double frozen = frozenNoise(x * 0.05, z * 0.05) * 7.0;
        double info = INFO.get2(x * 0.2, z * 0.2);
        if (frozen + info < 0.3 && INFO.get2(x * 0.09, z * 0.09) < 0.8) return 0.2F;
        return base;
    }

    /** The height noise's value, for the probe. Not the game's API. */
    public static double heightNoise(double x, double z) {
        return HEIGHT.get2(x, z);
    }

    /** The biome information noise's value, for the probe. Not the game's API. */
    public static double infoNoise(double x, double z) {
        return INFO.get2(x, z);
    }

    /** The frozen modifier's noise (Horizon's NoiseStack::get2 over its three layers, in doubles), for the probe too. */
    public static double frozenNoise(double x, double z) {
        double value = 0.0;
        for (int k = 0; k < FROZEN.length; k++) {
            value += FROZEN_AMPLITUDE[k] * FROZEN[k].get2(x * FROZEN_FREQUENCY[k], z * FROZEN_FREQUENCY[k]);
        }
        return value;
    }

    /**
     * A simplex noise's 2D value (Horizon's SimplexNoise::get2_f64, "1.21's SimplexNoise.getValue(x, y) returned the
     * double"), read without its offsets (Horizon's `with_skipped_offsets`): they are drawn, and left out.
     */
    private static final class Simplex {
        /** The twelve directions a corner's gradient is chosen among (Horizon's GRADIENTS, the first twelve). */
        private static final int[][] GRADIENTS = {
            {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1},
            {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1},
        };

        private final int[] permutations = new int[256];

        /** Horizon's GradientTable::new with an offset scale of 0: three doubles drawn (zero offsets), then the shuffle. */
        Simplex(LegacyRandomSource random) {
            for (int k = 0; k < 3; k++) random.nextDouble();
            for (int i = 0; i < 256; i++) permutations[i] = i;
            for (int i = 0; i < 256; i++) {
                int other = i + random.nextInt(256 - i);
                int kept = permutations[i];
                permutations[i] = permutations[other];
                permutations[other] = kept;
            }
        }

        private int permute(int index) {
            return permutations[index & 255];
        }

        double get2(double x, double y) {
            // Horizon adds the offsets, zero here: x + 0.0 is x but for -0.0, which no position's input is.
            x = x + 0.0;
            y = y + 0.0;
            double root3 = Math.sqrt(3.0);
            double skew = 0.5 * (root3 - 1.0);
            double unskew = (3.0 - root3) / 6.0;
            double shift = (x + y) * skew;
            int i = floor(x + shift);
            int j = floor(y + shift);
            double back = (double) (i + j) * unskew;
            double dx = x - ((double) i - back);
            double dy = y - ((double) j - back);
            int a = dx > dy ? 1 : 0;
            int b = dx > dy ? 0 : 1;
            i = i & 255;
            j = j & 255;
            double first = corner(permute(i + permute(j)) % 12, dx, dy, 0.0);
            double second = corner(permute(i + a + permute(j + b)) % 12, dx - (double) a + unskew, dy - (double) b + unskew, 0.0);
            double third = corner(permute(i + 1 + permute(j + 1)) % 12, dx - 1.0 + 2.0 * unskew, dy - 1.0 + 2.0 * unskew, 0.0);
            return 70.0 * (first + second + third);
        }

        /** A corner's share (Horizon's SimplexNoise::corner, radius 0.5): none outside it; NaN follows the arithmetic. */
        private static double corner(int gradient, double x, double y, double z) {
            double attenuation = 0.5 - x * x - y * y - z * z;
            if (attenuation < 0.0) return 0.0;
            double squared = attenuation * attenuation;
            int[] g = GRADIENTS[gradient];
            return squared * squared * ((double) g[0] * x + (double) g[1] * y + (double) g[2] * z);
        }

        /**
         * Horizon's floor_i32: the int cast, one less when the cast went up, held at the int's least. The noises' inputs
         * for a position stay far inside an int's range.
         */
        private static int floor(double value) {
            int truncated = (int) value;
            if (value < (double) truncated) return truncated == Integer.MIN_VALUE ? truncated : truncated - 1;
            return truncated;
        }
    }
}
