package net.minecraft.world.item.crafting;

/**
 * The stand-in for the game's CraftingInput: only its empty input is made (Mekanism's RecipeFormula.EMPTY is made of
 * it), its members observed (CraftingProbe). An input of items, which the game sizes to them and whose contents it
 * counts for its recipes (StackedContents), isn't modelled: of and ofPositioned refuse, and so does comparing two inputs
 * that aren't the same object.
 */
public class CraftingInput implements RecipeInput {
    public static final CraftingInput EMPTY = new CraftingInput(0, 0, java.util.List.of());
    private final int width;
    private final int height;
    private final java.util.List<net.minecraft.world.item.ItemStack> items;

    /** The game's is private: the empty input alone is made here. */
    private CraftingInput(int width, int height, java.util.List<net.minecraft.world.item.ItemStack> items) {
        if (width != 0 || height != 0 || !items.isEmpty()) throw new UnsupportedOperationException("a crafting input of items isn't modelled (horizon-port-neoforge)");
        this.width = width;
        this.height = height;
        this.items = items;
    }

    public static CraftingInput of(int width, int height, java.util.List<net.minecraft.world.item.ItemStack> items) {
        throw new UnsupportedOperationException("a crafting input of items isn't modelled (horizon-port-neoforge)");
    }

    public static Positioned ofPositioned(int width, int height, java.util.List<net.minecraft.world.item.ItemStack> items) {
        throw new UnsupportedOperationException("a crafting input of items isn't modelled (horizon-port-neoforge)");
    }

    @Override
    public net.minecraft.world.item.ItemStack getItem(int index) {
        throw new UnsupportedOperationException("a crafting input's items aren't modelled (horizon-port-neoforge)");
    }

    public net.minecraft.world.item.ItemStack getItem(int x, int y) {
        throw new UnsupportedOperationException("a crafting input's items aren't modelled (horizon-port-neoforge)");
    }

    /** Observed for the empty input: 0. */
    @Override
    public int size() {
        return items.size();
    }

    /** Observed for the empty input: true. */
    @Override
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /** Observed for the empty input: the list it was made with. */
    public java.util.List<net.minecraft.world.item.ItemStack> items() {
        return items;
    }

    /** Observed for the empty input: 0. */
    public int ingredientCount() {
        return 0;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** Observed: the same object is equal, null isn't; two inputs aren't compared here. */
    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        if (!(o instanceof CraftingInput)) return false;
        throw new UnsupportedOperationException("comparing two crafting inputs isn't modelled (horizon-port-neoforge)");
    }

    /** Observed for the empty input, the only one made here: 0 (its text, Object's, CraftingInput@0). */
    @Override
    public int hashCode() {
        if (this != EMPTY) throw new UnsupportedOperationException("a crafting input's hash isn't modelled (horizon-port-neoforge)");
        return 0;
    }

    /** The game's record of an input and where it sits in its grid (its left and top columns). */
    public static record Positioned(CraftingInput input, int left, int top) {
        public static final Positioned EMPTY = new Positioned(CraftingInput.EMPTY, 0, 0);
    }
}
