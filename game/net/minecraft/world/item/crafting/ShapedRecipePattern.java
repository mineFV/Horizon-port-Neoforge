package net.minecraft.world.item.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.NonNullList;
import net.minecraft.network.codec.HorizonStreamCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * The stand-in for the game's ShapedRecipePattern: a grid of ingredients, read from rows of symbols and their key (its blank rows and
 * columns around cut off), matched as it is or mirrored left to right. Observed (probe/CraftingProbe.java; essais' explore Shaped), after
 * Horizon's own crafting (MIT).
 */
public final class ShapedRecipePattern {
    /** The largest grid there is: a crafting table's, or what a mod's asks for (NeoForge's setCraftingSize). */
    private static int maxWidth = 3;
    private static int maxHeight = 3;

    public static int getMaxWidth() {
        return maxWidth;
    }

    public static int getMaxHeight() {
        return maxHeight;
    }

    public static void setCraftingSize(int width, int height) {
        if (maxWidth < width) maxWidth = width;
        if (maxHeight < height) maxHeight = height;
    }

    public static final MapCodec<ShapedRecipePattern> MAP_CODEC = Data.MAP_CODEC.flatXmap(ShapedRecipePattern::unpack,
            pattern -> pattern.data.map(DataResult::success).orElseGet(() -> DataResult.error(() -> "Cannot encode unpacked recipe")));
    public static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ShapedRecipePattern> STREAM_CODEC = new HorizonStreamCodecs.Opaque<>("ShapedRecipePattern.STREAM_CODEC");

    private final int width;
    private final int height;
    private final NonNullList<Ingredient> ingredients;
    private final Optional<Data> data;
    private final int ingredientCount;

    public ShapedRecipePattern(int width, int height, NonNullList<Ingredient> ingredients, Optional<Data> data) {
        this.width = width;
        this.height = height;
        this.ingredients = ingredients;
        this.data = data;
        int n = 0;
        for (Ingredient i : ingredients) if (!i.isEmpty()) n++;
        this.ingredientCount = n;
    }

    public static ShapedRecipePattern of(Map<Character, Ingredient> key, String... pattern) {
        return of(key, List.of(pattern));
    }

    public static ShapedRecipePattern of(Map<Character, Ingredient> key, List<String> pattern) {
        return unpack(new Data(key, pattern)).getOrThrow();
    }

    private static DataResult<ShapedRecipePattern> unpack(Data data) {
        String[] rows = shrink(data.pattern);
        int width = rows[0].length(), height = rows.length;
        NonNullList<Ingredient> ingredients = NonNullList.withSize(width * height, Ingredient.EMPTY);
        List<Character> unused = new java.util.ArrayList<>(data.key.keySet());
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                char symbol = rows[y].charAt(x);
                Ingredient ingredient = symbol == ' ' ? Ingredient.EMPTY : data.key.get(symbol);
                if (ingredient == null) return DataResult.error(() -> "Pattern references symbol '" + symbol + "' but it's not defined in the key");
                unused.remove((Object) symbol);
                ingredients.set(x + width * y, ingredient);
            }
        }
        if (!unused.isEmpty()) return DataResult.error(() -> "Key defines symbols that aren't used in pattern: {" + String.join(", ", unused.stream().map(String::valueOf).toList()) + "}");
        return DataResult.success(new ShapedRecipePattern(width, height, ingredients, Optional.of(data)));
    }

    /** The smallest rectangle of the rows that holds every symbol; no row at all of a pattern all blank (which unpack then trips on, as the game does). */
    private static String[] shrink(List<String> pattern) {
        List<Integer> rows = new java.util.ArrayList<>(), columns = new java.util.ArrayList<>();
        for (int y = 0; y < pattern.size(); y++) {
            for (int x = 0; x < pattern.get(y).length(); x++) {
                if (pattern.get(y).charAt(x) == ' ') continue;
                rows.add(y);
                columns.add(x);
            }
        }
        if (rows.isEmpty()) return new String[0];
        int left = java.util.Collections.min(columns), right = java.util.Collections.max(columns), top = rows.get(0), bottom = rows.get(rows.size() - 1);
        String[] out = new String[bottom - top + 1];
        for (int y = top; y <= bottom; y++) out[y - top] = pattern.get(y).substring(left, right + 1);
        return out;
    }

    /** Whether a grid cut to what it holds is this one, or this one's mirror. */
    public boolean matches(CraftingInput input) {
        if (input.ingredientCount() != ingredientCount || input.width() != width || input.height() != height) return false;
        return matches(input, false) || matches(input, true);
    }

    private boolean matches(CraftingInput input, boolean mirrored) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (!ingredients.get((mirrored ? width - 1 - x : x) + y * width).test(input.getItem(x, y))) return false;
            }
        }
        return true;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public NonNullList<Ingredient> ingredients() {
        return ingredients;
    }

    /** The stand-in for the game's ShapedRecipePattern.Data: a pattern as its file has it. */
    public static record Data(Map<Character, Ingredient> key, List<String> pattern) {
        private static final Codec<List<String>> PATTERN_CODEC = Codec.STRING.listOf().comapFlatMap(rows -> {
            if (rows.size() > maxHeight) return DataResult.error(() -> "Invalid pattern: too many rows, " + maxHeight + " is maximum");
            if (rows.isEmpty()) return DataResult.error(() -> "Invalid pattern: empty pattern not allowed");
            for (String row : rows) {
                if (row.length() > maxWidth) return DataResult.error(() -> "Invalid pattern: too many columns, " + maxWidth + " is maximum");
                if (row.length() != rows.get(0).length()) return DataResult.error(() -> "Invalid pattern: each row must be the same width");
            }
            return DataResult.success(rows);
        }, java.util.function.Function.identity());
        private static final Codec<Character> SYMBOL_CODEC = Codec.STRING.comapFlatMap(symbol -> {
            if (symbol.length() != 1) return DataResult.error(() -> "Invalid key entry: '" + symbol + "' is an invalid symbol (must be 1 character only).");
            if (symbol.equals(" ")) return DataResult.error(() -> "Invalid key entry: ' ' is a reserved symbol.");
            return DataResult.success(symbol.charAt(0));
        }, String::valueOf);
        public static final MapCodec<Data> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(net.minecraft.util.ExtraCodecs.strictUnboundedMap(SYMBOL_CODEC, Ingredient.CODEC_NONEMPTY).fieldOf("key").forGetter(Data::key),
                PATTERN_CODEC.fieldOf("pattern").forGetter(Data::pattern)).apply(i, Data::new));
    }
}
