package horizonneo.probe;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;

/**
 * A biome's temperature, as Mekanism asks it (HeatAPI.getAmbientTemp: getBiome(pos).value().getTemperature(pos)), as
 * GameProbe observes the rest (see there). In a server, biomes of the game's registry, their climates printed, and the
 * three noises a temperature reads (Biome's TEMPERATURE_NOISE, FROZEN_TEMPERATURE_NOISE and BIOME_INFO_NOISE, read by
 * reflection: they aren't the game's API); in the stand-ins, biomes of the same climates (HorizonBiomes.make) and
 * HorizonBiomes' noises, also by reflection (a Horizon class isn't the game's). getTemperature is private in the game
 * and public in the stand-ins (Mekanism's access transformer makes it so): asked by reflection in both.
 */
final class BiomeProbe {
    private BiomeProbe() {}

    /** Biomes and the climates the stand-ins are given for them: precipitation, temperature, frozen, downfall. */
    static final Object[][] BIOMES = {
        {"frozen_ocean", true, 0.0F, true, 0.5F},
        {"deep_frozen_ocean", true, 0.5F, true, 0.5F},
        {"plains", true, 0.8F, false, 0.4F},
        {"snowy_slopes", true, -0.3F, false, 0.9F},
        {"desert", false, 2.0F, false, 0.0F},
        {"jagged_peaks", true, -0.7F, false, 0.9F},
    };

    static final int[] HEIGHTS = {-64, 0, 62, 63, 64, 79, 80, 81, 82, 90, 100, 128, 200, 255, 256, 319, 320, 1000, 2047};
    static final int[] FAR = {0, 1, -1, 7, -9, 1000003, -1000003, 29999999, -29999999, 30000000, -30000000, 33554431, -33554432};

    static void run() {
        boolean real = GameProbe.REGISTRIES != null;
        p("biome registry", () -> net.minecraft.core.registries.Registries.BIOME);
        for (Object[] b : BIOMES) {
            String id = (String) b[0];
            Object biome;
            try {
                biome = real ? registered(id) : made((Float) b[2], (Float) b[4], (Boolean) b[1], (Boolean) b[3]);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            p("biome climate " + id, () -> real ? climate(biome) : "ClimateSettings[hasPrecipitation=" + b[1] + ", temperature=" + b[2]
                    + ", temperatureModifier=" + ((Boolean) b[3] ? "FROZEN" : "NONE") + ", downfall=" + b[4] + "]");
            // Near the sea, where the frozen modifier decides (rows of x every 8 blocks, z every 64).
            for (int z = -1024; z <= 1024; z += 64) {
                int row = z;
                p("biome temperature " + id + " z " + row, () -> {
                    StringBuilder s = new StringBuilder();
                    for (int x = -1024; x <= 1024; x += 8) s.append(temperature(biome, new BlockPos(x, 63, row))).append(' ');
                    return s;
                });
            }
            // With the height, at a few places.
            for (int[] at : new int[][] {{0, 0}, {5, -7}, {-123, 456}, {800, -800}, {-31, 33}}) {
                p("biome temperature " + id + " heights " + at[0] + " " + at[1], () -> {
                    StringBuilder s = new StringBuilder();
                    for (int y : HEIGHTS) s.append(temperature(biome, new BlockPos(at[0], y, at[1]))).append(' ');
                    return s;
                });
            }
            // Its precipitation where it is asked (Mekanism's solar neutron activator), and its climate as NeoForge gives it.
            p("biome precipitation " + id, () -> {
                Biome bio = (Biome) biome;
                StringBuilder s = new StringBuilder().append(bio.hasPrecipitation()).append(' ').append(bio.getBaseTemperature()).append(' ')
                        .append(bio.getModifiedClimateSettings()).append(' ').append(bio.getModifiedClimateSettings().downfall()).append(' ')
                        .append(bio.getModifiedClimateSettings() == bio.getModifiedClimateSettings()).append(' ');
                for (int[] at : new int[][] {{0, 0}, {5, -7}, {-123, 456}, {800, -800}, {-31, 33}, {-512, 64}, {256, -960}}) {
                    for (int y : HEIGHTS) {
                        BlockPos pos = new BlockPos(at[0], y, at[1]);
                        s.append(bio.getPrecipitationAt(pos)).append(bio.coldEnoughToSnow(pos) ? 'c' : '-').append(bio.warmEnoughToRain(pos) ? 'w' : '-').append(' ');
                    }
                }
                return s;
            });
            p("biome precipitation " + id + " sea", () -> {
                Biome bio = (Biome) biome;
                StringBuilder s = new StringBuilder();
                for (int z = -1024; z <= 1024; z += 128) for (int x = -1024; x <= 1024; x += 16) s.append(bio.getPrecipitationAt(new BlockPos(x, 63, z)).ordinal());
                return s;
            });
            // Far from the origin, within the positions a block can have.
            p("biome temperature " + id + " far", () -> {
                StringBuilder s = new StringBuilder();
                for (int x : FAR) for (int z : FAR) s.append(temperature(biome, new BlockPos(x, 63, z))).append(',').append(temperature(biome, new BlockPos(x, 120, z))).append(' ');
                return s;
            });
        }
        p("biome precipitations", () -> java.util.Arrays.toString(Biome.Precipitation.values()) + " " + java.util.Arrays.toString(Biome.TemperatureModifier.values())
                + " " + Biome.Precipitation.SNOW.getSerializedName() + " " + Biome.TemperatureModifier.FROZEN.getSerializedName());
        p("biome temperature modifiers", () -> {
            StringBuilder s = new StringBuilder();
            for (float t : new float[] {0.5F, 0.0F, -0.5F, 0.2F, 2.0F}) {
                for (int z = -1024; z <= 1024; z += 256) for (int x = -1024; x <= 1024; x += 32) {
                    BlockPos pos = new BlockPos(x, 63, z);
                    s.append(Biome.TemperatureModifier.NONE.modifyTemperature(pos, t)).append(',').append(Biome.TemperatureModifier.FROZEN.modifyTemperature(pos, t)).append(' ');
                }
                s.append("| ");
            }
            return s + Biome.TemperatureModifier.FROZEN.getName();
        });
        // The biome at a position through the level's biome manager, as the level gives it itself (Mekanism's solar
        // neutron activator asks the first, its heat the second): in a server, around the origin; the stand-ins give
        // Horizon's one answer to both.
        p("biome manager", () -> {
            net.minecraft.server.level.ServerLevel level = GameProbe.LEVEL;
            if (level == null) return "same";
            int differ = 0, asked = 0;
            for (int dx = -24; dx <= 24; dx += 3) for (int dz = -24; dz <= 24; dz += 3) for (int y = -64; y <= 320; y += 7) {
                BlockPos pos = new BlockPos(dx, y, dz);
                asked++;
                if (level.getBiome(pos) != level.getBiomeManager().getBiome(pos)) differ++;
            }
            return differ == 0 ? "same" : differ + " of " + asked + " differ";
        });
        // The noises themselves, on the inputs a position gives them and on others.
        String[][] noises = {{"TEMPERATURE_NOISE", "heightNoise"}, {"FROZEN_TEMPERATURE_NOISE", "frozenNoise"}, {"BIOME_INFO_NOISE", "infoNoise"}};
        for (String[] n : noises) {
            Method noise;
            Object on;
            try {
                if (real) {
                    // Biome's static noise fields, private or package-private in the game: read to observe the values.
                    Field f = Biome.class.getDeclaredField(n[0]);
                    f.setAccessible(true);
                    on = f.get(null);
                    noise = on.getClass().getMethod("getValue", double.class, double.class, boolean.class);
                } else {
                    on = null;
                    noise = Class.forName("net.minecraft.world.level.biome.HorizonBiomes").getMethod(n[1], double.class, double.class);
                }
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            java.util.Random random = new java.util.Random(n[0].hashCode());
            for (int line = 0; line < 40; line++) {
                int l = line;
                p("biome noise " + n[1] + " " + line, () -> {
                    StringBuilder s = new StringBuilder();
                    for (int k = 0; k < 50; k++) {
                        int x = l * 50 + k - 1000;
                        double[] in = switch (l % 5) {
                            case 0 -> new double[] {x * 0.05, (x * 7 + 3) * 0.05};
                            case 1 -> new double[] {x * 0.2, (x * 13 - 5) * 0.2};
                            case 2 -> new double[] {x * 0.09, (x * 3 + 1) * 0.09};
                            case 3 -> new double[] {(double) ((float) (x * 37) / 8.0F), (double) ((float) (x * -11) / 8.0F)};
                            default -> new double[] {(random.nextDouble() - 0.5) * 2e5, (random.nextDouble() - 0.5) * 2e5};
                        };
                        s.append(value(noise, on, real, in[0], in[1])).append(' ');
                    }
                    return s;
                });
            }
        }
    }

    /**
     * The game's biome of this id, from the server's registries (HolderGetter.getOrThrow by reflection: the stand-ins
     * don't model a registry's lookup).
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object registered(String id) throws ReflectiveOperationException {
        Object lookup = GameProbe.REGISTRIES.lookupOrThrow((ResourceKey) net.minecraft.core.registries.Registries.BIOME);
        ResourceKey key = ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, ResourceLocation.withDefaultNamespace(id));
        Object holder = Class.forName("net.minecraft.core.HolderGetter").getMethod("getOrThrow", ResourceKey.class).invoke(lookup, key);
        return ((net.minecraft.core.Holder) holder).value();
    }

    /** A stand-in biome of this climate (HorizonBiomes.make). */
    static Object made(float temperature, float downfall, boolean precipitation, boolean frozen) throws ReflectiveOperationException {
        return Class.forName("net.minecraft.world.level.biome.HorizonBiomes").getMethod("make", float.class, float.class, boolean.class, boolean.class)
                .invoke(null, temperature, downfall, precipitation, frozen);
    }

    /** The game's biome's climate, its ClimateSettings as text (getModifiedClimateSettings, not the stand-ins' API). */
    static Object climate(Object biome) {
        try {
            return Biome.class.getMethod("getModifiedClimateSettings").invoke(biome);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static float temperature(Object biome, BlockPos pos) {
        try {
            Method m = Biome.class.getDeclaredMethod("getTemperature", BlockPos.class);
            m.setAccessible(true);
            return (float) m.invoke(biome, pos);
        } catch (InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static double value(Method noise, Object on, boolean real, double x, double z) {
        try {
            return (double) (real ? noise.invoke(on, x, z, false) : noise.invoke(null, x, z));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
