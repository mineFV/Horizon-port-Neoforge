package net.minecraft.world.item.crafting;

import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's CraftingInput: a crafting grid cut to the cells that hold something, its members observed
 * (probe/CraftingProbe.java). Its contents as the recipes count them (stackedContents) aren't modelled.
 */
public class CraftingInput implements RecipeInput {
    public static final CraftingInput EMPTY = new CraftingInput(0, 0, List.of());
    private final int width;
    private final int height;
    private final List<ItemStack> items;
    /** How many cells held something when it was made: a stack emptied since still counts (observed). */
    private final int ingredientCount;

    private CraftingInput(int width, int height, List<ItemStack> items) {
        this.width = width;
        this.height = height;
        this.items = items;
        int n = 0;
        for (ItemStack s : items) if (!s.isEmpty()) n++;
        ingredientCount = n;
    }

    public static CraftingInput of(int width, int height, List<ItemStack> items) {
        return ofPositioned(width, height, items).input();
    }

    /**
     * Observed: a grid's items, row by row, cut to the smallest rectangle holding every stack that isn't empty, and
     * where it was; the list itself when that is the whole grid (longer than the grid, it stays so), else a new one;
     * EMPTY's when no cell holds anything (none is read of a grid with no width or no height), but for a grid of one
     * empty cell, which stays as it is. A negative width or height is refused.
     */
    public static Positioned ofPositioned(int width, int height, List<ItemStack> items) {
        if (width < 0 || height < 0) throw new UnsupportedOperationException("a crafting input of a negative size isn't modelled (horizon-port-neoforge): " + width + " by " + height);
        int left = width, right = -1, top = height, bottom = -1;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (items.get(x + y * width).isEmpty()) continue;
                left = Math.min(left, x);
                right = Math.max(right, x);
                top = Math.min(top, y);
                bottom = y;
            }
        }
        if (right < 0) return width == 1 && height == 1 ? new Positioned(new CraftingInput(1, 1, items), 0, 0) : Positioned.EMPTY;
        int w = right - left + 1, h = bottom - top + 1;
        if (w == width && h == height) return new Positioned(new CraftingInput(width, height, items), left, top);
        List<ItemStack> cut = new java.util.ArrayList<>(w * h);
        for (int y = top; y <= bottom; y++) for (int x = left; x <= right; x++) cut.add(items.get(x + y * width));
        return new Positioned(new CraftingInput(w, h, cut), left, top);
    }

    @Override
    public ItemStack getItem(int index) {
        return items.get(index);
    }

    /** Observed: the stack at a column and a row, whatever they are as long as the list has it (a column past the width is the next row's). */
    public ItemStack getItem(int column, int row) {
        return items.get(column + row * width);
    }

    /** Observed: its list's, which may be longer than its grid (ofPositioned). */
    @Override
    public int size() {
        return items.size();
    }

    /** Observed: whether no cell held anything when it was made. */
    @Override
    public boolean isEmpty() {
        return ingredientCount == 0;
    }

    /** Observed: the list it was made with, or the cut one. */
    public List<ItemStack> items() {
        return items;
    }

    public int ingredientCount() {
        return ingredientCount;
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** Observed: the same size, as many stacks counted, each matching the other's at its place. */
    @Override
    public boolean equals(Object o) {
        if (o == this) return true;
        return o instanceof CraftingInput c && width == c.width && height == c.height && ingredientCount == c.ingredientCount && ItemStack.listMatches(items, c.items);
    }

    /** Observed: its list's hash (ItemStack.hashStackList), then its width, then its height, each added to 31 times the sum before. */
    @Override
    public int hashCode() {
        return 31 * (31 * ItemStack.hashStackList(items) + width) + height;
    }

    /** The game's record of an input and where it sits in its grid (its left column and top row). */
    public static record Positioned(CraftingInput input, int left, int top) {
        public static final Positioned EMPTY = new Positioned(CraftingInput.EMPTY, 0, 0);
    }
}
