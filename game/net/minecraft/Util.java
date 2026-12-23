package net.minecraft;

/** The stand-in for the game's Util: description ids, registered names and make (observed, `standins --horizon-src`). */
public class Util {
    public static String makeDescriptionId(String type, net.minecraft.resources.ResourceLocation id) {
        if (id == null) return type + ".unregistered_sadface";
        return type + "." + id.getNamespace() + "." + id.getPath().replace('/', '.');
    }

    /** That function, asked once for each input (observed: SetupProbe). */
    public static <T, R> java.util.function.Function<T, R> memoize(java.util.function.Function<T, R> function) {
        return new HorizonMemo<>(function);
    }

    /** The value's id in the registry, or "[unregistered]". */
    public static <T> String getRegisteredName(net.minecraft.core.Registry<T> registry, T value) {
        net.minecraft.resources.ResourceLocation id = registry.getKey(value);
        return id == null ? "[unregistered]" : id.toString();
    }

    public static <T> T make(java.util.function.Supplier<T> maker) {
        return maker.get();
    }

    public static <T> T make(T object, java.util.function.Consumer<? super T> change) {
        change.accept(object);
        return object;
    }

    /** A stream's ints when they are that many; more give the first ones as a partial value (observed: ExtraCodecProbe). */
    public static com.mojang.serialization.DataResult<int[]> fixedSize(java.util.stream.IntStream stream, int size) {
        int[] all = stream.toArray();
        if (all.length == size) return com.mojang.serialization.DataResult.success(all);
        java.util.function.Supplier<String> error = () -> "Input is not a list of " + size + " ints";
        return all.length > size ? com.mojang.serialization.DataResult.error(error, java.util.Arrays.copyOf(all, size)) : com.mojang.serialization.DataResult.error(error);
    }

    public static net.minecraft.util.TimeSource.NanoTimeSource timeSource = System::nanoTime;

    /** The time since some moment, in milliseconds: the JVM's own clock, as a server has it. */
    public static long getMillis() {
        return getNanos() / 1000000L;
    }

    public static long getNanos() {
        return timeSource.getAsLong();
    }
}
