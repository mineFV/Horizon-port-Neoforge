package net.minecraft.world.level.biome;

/**
 * The stand-in for the game's Biome: a biome of Horizon's world, made by HorizonBiomes from its climate as Horizon gives
 * it (its base temperature, downfall, precipitation and temperature modifier). getTemperature is public as Mekanism's
 * access transformer makes it (private in the game). Its precipitation where it is asked, and its climate as NeoForge
 * gives it, observed (BiomeProbe).
 */
public final class Biome {
    public static final com.mojang.serialization.Codec<Biome> DIRECT_CODEC = com.mojang.serialization.HorizonCodecs.game("Biome.DIRECT_CODEC");
    private final float baseTemperature;
    private final float downfall;
    private final boolean hasPrecipitation;
    private final boolean frozen;
    /** Its climate as NeoForge gives it (getModifiedClimateSettings): Horizon's own, which no biome modifier changes. */
    private final ClimateSettings climate;
    /** Horizon's answer it was made from ("climate id"), to tell a changed climate. Not the game's. */
    final String horizonClimate;

    Biome(float baseTemperature, float downfall, boolean hasPrecipitation, boolean frozen, String horizonClimate) {
        this.baseTemperature = baseTemperature;
        this.downfall = downfall;
        this.hasPrecipitation = hasPrecipitation;
        this.frozen = frozen;
        this.horizonClimate = horizonClimate;
        this.climate = new ClimateSettings(hasPrecipitation, baseTemperature, frozen ? TemperatureModifier.FROZEN : TemperatureModifier.NONE, downfall);
    }

    /**
     * Its temperature at a position: its base temperature, frozen where its modifier says, lowered with the height
     * (HorizonBiomes.temperature, after Horizon's; observed). The game keeps a thread's last 1024 answers by position,
     * which gives the same values for a block's position (BlockPos.asLong tells them apart).
     */
    public float getTemperature(net.minecraft.core.BlockPos pos) {
        return HorizonBiomes.temperature(baseTemperature, frozen, pos);
    }

    public boolean hasPrecipitation() {
        return hasPrecipitation;
    }

    /** Observed: none where it has no precipitation, else snow where it is cold enough to snow, else rain. */
    public Precipitation getPrecipitationAt(net.minecraft.core.BlockPos pos) {
        if (!hasPrecipitation()) return Precipitation.NONE;
        return coldEnoughToSnow(pos) ? Precipitation.SNOW : Precipitation.RAIN;
    }

    /** Observed: where it isn't warm enough to rain. */
    public boolean coldEnoughToSnow(net.minecraft.core.BlockPos pos) {
        return !warmEnoughToRain(pos);
    }

    /** Observed: where its temperature is 0.15 or more. */
    public boolean warmEnoughToRain(net.minecraft.core.BlockPos pos) {
        return getTemperature(pos) >= 0.15F;
    }

    public float getBaseTemperature() {
        return baseTemperature;
    }

    /** Observed: the same object each time. */
    public ClimateSettings getModifiedClimateSettings() {
        return climate;
    }

    /** The game's kinds of precipitation, by their serialized names. */
    public enum Precipitation implements net.minecraft.util.StringRepresentable {
        NONE("none"),
        RAIN("rain"),
        SNOW("snow");

        public static final com.mojang.serialization.Codec<Precipitation> CODEC = com.mojang.serialization.HorizonCodecs.game("Biome.Precipitation.CODEC");
        private final String name;

        Precipitation(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** The game's temperature modifiers: none, and the frozen oceans' (HorizonBiomes, after Horizon's; observed). */
    public enum TemperatureModifier implements net.minecraft.util.StringRepresentable {
        NONE("none") {
            @Override
            public float modifyTemperature(net.minecraft.core.BlockPos pos, float temperature) {
                return temperature;
            }
        },
        FROZEN("frozen") {
            @Override
            public float modifyTemperature(net.minecraft.core.BlockPos pos, float temperature) {
                return HorizonBiomes.frozenTemperature(pos, temperature);
            }
        };

        public static final com.mojang.serialization.Codec<TemperatureModifier> CODEC = com.mojang.serialization.HorizonCodecs.game("Biome.TemperatureModifier.CODEC");
        private final String name;

        TemperatureModifier(String name) {
            this.name = name;
        }

        public abstract float modifyTemperature(net.minecraft.core.BlockPos pos, float temperature);

        public String getName() {
            return name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    /** The game's record of a biome's climate. */
    public record ClimateSettings(boolean hasPrecipitation, float temperature, TemperatureModifier temperatureModifier, float downfall) {
    }
}
