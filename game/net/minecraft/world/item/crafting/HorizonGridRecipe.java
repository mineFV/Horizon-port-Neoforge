package net.minecraft.world.item.crafting;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.HorizonAccess;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonAsk;
import net.minecraft.world.level.Level;

/**
 * Not the game's: a crafting recipe worked out in Horizon's own code (fireworks, a dyed box, two worn tools...), which it is asked about for each
 * grid ("craftgrid width height", then what each cell holds): its id, what it makes, what it leaves.
 */
final class HorizonGridRecipe extends CustomRecipe {
    private final ResourceLocation id;
    /** The last grid asked about, and what Horizon said of it (null: nothing is made of it). */
    private static CraftingInput asked;
    private static CompoundTag said;

    private HorizonGridRecipe(ResourceLocation id) {
        super(CraftingBookCategory.MISC);
        this.id = id;
    }

    /** What Horizon makes of that grid by any recipe of its own; null for none, or when no world answers. */
    static RecipeHolder<CraftingRecipe> find(CraftingInput input) {
        CompoundTag now = ask(input);
        if (now == null) return null;
        ResourceLocation id = ResourceLocation.parse(now.getString("id"));
        return new RecipeHolder<>(id, new HorizonGridRecipe(id));
    }

    private static synchronized CompoundTag ask(CraftingInput input) {
        if (input.width() < 1 || input.width() > 3 || input.height() < 1 || input.height() > 3) return null;
        if (asked != null && asked.equals(input)) return said;
        StringBuilder question = new StringBuilder("craftgrid ").append(input.width()).append(' ').append(input.height());
        NonNullList<ItemStack> kept = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            kept.set(i, stack.copy());
            question.append('\u0001').append(stack.isEmpty() ? "-" : stack.save(HorizonAccess.INSTANCE).toString());
        }
        said = HorizonAsk.tag(question.toString()) instanceof CompoundTag made && made.contains("id") ? made : null;
        asked = CraftingInput.of(input.width(), input.height(), kept);
        return said;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        CompoundTag now = ask(input);
        return now != null && now.getString("id").equals(id.toString());
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        CompoundTag now = ask(input);
        return now == null ? ItemStack.EMPTY : ItemStack.parseOptional(HorizonAccess.INSTANCE, now.getCompound("result"));
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> left = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        CompoundTag now = ask(input);
        if (now == null) return super.getRemainingItems(input);
        CompoundTag remains = now.getCompound("left");
        for (String cell : remains.getAllKeys()) left.set(Integer.parseInt(cell), ItemStack.parseOptional(HorizonAccess.INSTANCE, remains.getCompound(cell)));
        return left;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        throw new UnsupportedOperationException("the serializer of " + id + ", a recipe of Horizon's own code, isn't modelled (horizon-port-neoforge)");
    }
}
