package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.dimension.DimensionType;

/**
 * A dimension type's time of day and what it says of itself, as Mekanism's solar neutron activator and teleporter ask
 * them, as GameProbe observes the rest (see there). In a server, the game's own dimension types from its registry; in
 * the stand-ins, the same ones made of what Horizon says of them (HorizonDimensions.of, by reflection: a Horizon class
 * isn't the game's), its text written here from the game's own answers.
 */
final class SkyProbe {
    private SkyProbe() {}

    /** The game's dimension types: their ids and, as Horizon would say them, what they are (HorizonDimensions.of). */
    static final String[] TYPES = {
        "minecraft:overworld false true false " + Double.doubleToRawLongBits(1.0) + " false -64 384 384 " + Float.floatToRawIntBits(0.0F),
        "minecraft:the_nether true false true " + Double.doubleToRawLongBits(8.0) + " true 0 256 128 " + Float.floatToRawIntBits(0.1F),
        "minecraft:the_end true false false " + Double.doubleToRawLongBits(1.0) + " false 0 256 256 " + Float.floatToRawIntBits(0.0F),
    };

    static void run() {
        for (String said : TYPES) {
            String id = said.substring(0, said.indexOf(' '));
            DimensionType type;
            try {
                type = GameProbe.REGISTRIES != null ? registered(id) : made(said);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            p("dimension type " + id, () -> type.hasFixedTime() + " " + type.fixedTime() + " " + type.hasSkyLight() + " " + type.hasCeiling() + " " + type.coordinateScale() + " " + type.respawnAnchorWorks()
                    + " " + type.minY() + " " + type.height() + " " + type.logicalHeight() + " " + type.ambientLight() + " " + type.equals(type) + type.equals(null) + type.equals("x"));
            // Every tick of a day, then others over all the longs.
            for (int hour = 0; hour < 24; hour++) {
                int from = hour * 1000;
                p("time of day " + id + " " + from, () -> {
                    StringBuilder s = new StringBuilder();
                    for (int t = from; t < from + 1000; t++) s.append(type.timeOfDay(t)).append(' ');
                    return s;
                });
            }
            p("time of day " + id + " far", () -> {
                StringBuilder s = new StringBuilder();
                for (long t : new long[] {24000, 24001, -1, -6000, -24000, -24001, 24000L * 1000 + 6000, 1L << 53, (1L << 53) + 1, Long.MAX_VALUE, Long.MIN_VALUE}) s.append(type.timeOfDay(t)).append(' ');
                java.util.Random random = new java.util.Random(7);
                for (int i = 0; i < 1200; i++) s.append(type.timeOfDay(random.nextLong() >> i % 60)).append(' ');
                return s;
            });
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static DimensionType registered(String id) throws ReflectiveOperationException {
        ResourceKey registry = ResourceKey.createRegistryKey(ResourceLocation.withDefaultNamespace("dimension_type"));
        Object lookup = GameProbe.REGISTRIES.lookupOrThrow(registry);
        Object holder = Class.forName("net.minecraft.core.HolderGetter").getMethod("getOrThrow", ResourceKey.class).invoke(lookup, ResourceKey.create(registry, ResourceLocation.parse(id)));
        return (DimensionType) ((net.minecraft.core.Holder) holder).value();
    }

    private static DimensionType made(String said) throws ReflectiveOperationException {
        return (DimensionType) Class.forName("net.minecraft.world.level.dimension.HorizonDimensions").getMethod("of", String.class).invoke(null, said);
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
