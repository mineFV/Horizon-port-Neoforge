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

    /** The system the game runs on, by its name as Java gives it (observed: LoadProbe). */
    public enum OS {
        LINUX("linux"), SOLARIS("solaris"), WINDOWS("windows"), OSX("mac"), UNKNOWN("unknown");

        private final String telemetryName;

        OS(String telemetryName) {
            this.telemetryName = telemetryName;
        }

        public String telemetryName() {
            return telemetryName;
        }

        /** Opened by nothing here. */
        public void openUri(java.net.URI uri) {
            throw HorizonRefused.of("net.minecraft.Util$OS.openUri");
        }

        public void openUri(String uri) {
            throw HorizonRefused.of("net.minecraft.Util$OS.openUri");
        }

        public void openPath(java.nio.file.Path path) {
            throw HorizonRefused.of("net.minecraft.Util$OS.openPath");
        }

        public void openFile(java.io.File file) {
            throw HorizonRefused.of("net.minecraft.Util$OS.openFile");
        }
    }

    public static OS getPlatform() {
        String name = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT);
        if (name.contains("win")) return OS.WINDOWS;
        if (name.contains("mac")) return OS.OSX;
        if (name.contains("solaris") || name.contains("sunos")) return OS.SOLARIS;
        return name.contains("linux") || name.contains("unix") ? OS.LINUX : OS.UNKNOWN;
    }

    public static long getEpochMillis() {
        return System.currentTimeMillis();
    }

    /** What a function of two gives, kept by both. */
    public static <T, U, R> java.util.function.BiFunction<T, U, R> memoize(java.util.function.BiFunction<T, U, R> function) {
        return new HorizonMemoBoth<>(function);
    }

    public static <K, V> java.util.stream.Collector<java.util.Map.Entry<? extends K, ? extends V>, ?, java.util.Map<K, V>> toMap() {
        return java.util.stream.Collectors.toMap(java.util.Map.Entry::getKey, java.util.Map.Entry::getValue);
    }

    /** Observed: neither can be changed. */
    public static <K, V> java.util.Map<K, V> copyAndPut(java.util.Map<K, V> map, K key, V value) {
        java.util.Map<K, V> all = new java.util.LinkedHashMap<>(map);
        all.put(key, value);
        return com.google.common.collect.ImmutableMap.copyOf(all);
    }

    public static <T> java.util.List<T> copyAndAdd(java.util.List<T> list, T value) {
        return com.google.common.collect.ImmutableList.<T>builder().addAll(list).add(value).build();
    }

    /** What is wrong, in the log: no debugger waits here. */
    public static void logAndPauseIfInIde(String error) {
        com.mojang.logging.LogUtils.getLogger().error(error);
    }

    /** Where one is so many characters further, or back, no pair of units cut (observed: LoadProbe). */
    public static int offsetByCodepoints(String text, int cursor, int offset) {
        int at = cursor;
        for (int i = 0; i < offset && at < text.length(); i++) if (Character.isHighSurrogate(text.charAt(at++)) && at < text.length() && Character.isLowSurrogate(text.charAt(at))) at++;
        for (int i = offset; i < 0 && at > 0; i++) if (Character.isLowSurrogate(text.charAt(--at)) && at > 0 && Character.isHighSurrogate(text.charAt(at - 1))) at--;
        return at;
    }

    public static net.minecraft.util.TimeSource.NanoTimeSource timeSource = System::nanoTime;

    /** The time since some moment, in milliseconds: the JVM's own clock, as a server has it. */
    public static long getMillis() {
        return getNanos() / 1000000L;
    }

    public static long getNanos() {
        return timeSource.getAsLong();
    }

    // ---- at random (observed: probe/PlacingProbe) ----

    public static <T> T getRandom(T[] selections, net.minecraft.util.RandomSource random) {
        return selections[random.nextInt(selections.length)];
    }

    public static int getRandom(int[] selections, net.minecraft.util.RandomSource random) {
        return selections[random.nextInt(selections.length)];
    }

    public static <T> T getRandom(java.util.List<T> selections, net.minecraft.util.RandomSource random) {
        return selections.get(random.nextInt(selections.size()));
    }

    public static <T> java.util.Optional<T> getRandomSafe(java.util.List<T> selections, net.minecraft.util.RandomSource random) {
        return selections.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(getRandom(selections, random));
    }

    /** From the last back, each put for one before it or itself. */
    public static <T> void shuffle(java.util.List<T> list, net.minecraft.util.RandomSource random) {
        for (int left = list.size(); left > 1; left--) list.set(left - 1, list.set(random.nextInt(left), list.get(left - 1)));
    }

    /** A value of a property by its name; a value it hasn't says so. */
    @SuppressWarnings("unchecked")
    public static <T extends Comparable<T>> String getPropertyName(net.minecraft.world.level.block.state.properties.Property<T> property, Object value) {
        return property.getName((T) value);
    }
}
