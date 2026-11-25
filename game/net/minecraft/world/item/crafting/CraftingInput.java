package net.minecraft.world.item.crafting;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class CraftingInput implements net.minecraft.world.item.crafting.RecipeInput {
    public CraftingInput(int p0, int p1, java.util.List p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.<init>");
    }
    public boolean equals(java.lang.Object p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.equals");
    }
    public net.minecraft.world.item.ItemStack getItem(int p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.getItem");
    }
    public net.minecraft.world.item.ItemStack getItem(int p0, int p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.getItem");
    }
    public int hashCode() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.hashCode");
    }
    public int height() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.height");
    }
    public boolean isEmpty() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.isEmpty");
    }
    public java.util.List items() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.items");
    }
    public static net.minecraft.world.item.crafting.CraftingInput of(int p0, int p1, java.util.List p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.of");
    }
    public static net.minecraft.world.item.crafting.CraftingInput.Positioned ofPositioned(int p0, int p1, java.util.List p2) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.ofPositioned");
    }
    public int size() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.size");
    }
    public int width() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput.width");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static record Positioned(net.minecraft.world.item.crafting.CraftingInput input, int left, int top) {
        public Positioned {
            if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.world.item.crafting.CraftingInput$Positioned.<init>");
        }
        public static final net.minecraft.world.item.crafting.CraftingInput.Positioned EMPTY = net.minecraft.HorizonRefused.<net.minecraft.world.item.crafting.CraftingInput.Positioned>value("net.minecraft.world.item.crafting.CraftingInput$Positioned.EMPTY");
    }
}
