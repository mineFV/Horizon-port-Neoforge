package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

/**
 * The stand-in for the game's AbstractFurnaceBlockEntity: three stacks (what cooks, what burns, what is made), which side reaches which, how long each fuel burns, what it saves (observed: ContainerProbe). Of the
 * game's own furnaces Horizon does the work; TODO: one of a mod's made on this class doesn't cook (serverTick refuses).
 */
public abstract class AbstractFurnaceBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder, StackedContentsCompatible {
    protected static final int SLOT_INPUT = 0;
    protected static final int SLOT_FUEL = 1;
    protected static final int SLOT_RESULT = 2;
    public static final int DATA_LIT_TIME = 0;
    public static final int DATA_LIT_DURATION = 1;
    public static final int DATA_COOKING_PROGRESS = 2;
    public static final int DATA_COOKING_TOTAL_TIME = 3;
    public static final int NUM_DATA_VALUES = 4;
    public static final int BURN_TIME_STANDARD = 200;
    public static final int BURN_COOL_SPEED = 2;

    private final RecipeType<? extends AbstractCookingRecipe> recipeType;
    protected NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    int litTime;
    int litDuration;
    int cookingProgress;
    int cookingTotalTime;
    protected final ContainerData dataAccess = new HorizonFurnaceData(this);
    private final java.util.Map<net.minecraft.resources.ResourceLocation, Integer> recipesUsed = new java.util.HashMap<>();

    protected AbstractFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, RecipeType<? extends AbstractCookingRecipe> recipeType) {
        super(type, pos, state);
        this.recipeType = recipeType;
    }

    /** Not the game's: what of it is saved, read anew of one that is there. */
    void horizonLook() {
        if (!horizonThere) return;
        CompoundTag saved = new CompoundTag();
        HorizonGameBlockEntity.saved(level, worldPosition, saved);
        numbers(saved);
    }

    private void numbers(CompoundTag tag) {
        litTime = tag.getInt("BurnTime");
        cookingProgress = tag.getInt("CookTime");
        cookingTotalTime = tag.getInt("CookTimeTotal");
        litDuration = getBurnDuration(items.get(1));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, items, registries);
        numbers(tag);
        CompoundTag used = tag.getCompound("RecipesUsed");
        for (String id : used.getAllKeys()) recipesUsed.put(net.minecraft.resources.ResourceLocation.parse(id), used.getInt(id));
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (horizonThere) return;
        tag.putInt("BurnTime", litTime);
        tag.putInt("CookTime", cookingProgress);
        tag.putInt("CookTimeTotal", cookingTotalTime);
        ContainerHelper.saveAllItems(tag, items, registries);
        CompoundTag used = new CompoundTag();
        recipesUsed.forEach((id, times) -> used.putInt(id.toString(), times));
        tag.put("RecipesUsed", used);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AbstractFurnaceBlockEntity blockEntity) {
        throw new UnsupportedOperationException("a furnace of a mod's made on the game's isn't modelled: AbstractFurnaceBlockEntity.serverTick (horizon-port-neoforge)");
    }

    protected int getBurnDuration(ItemStack fuel) {
        return fuel.isEmpty() ? 0 : fuel.getBurnTime(recipeType);
    }

    public static boolean isFuel(ItemStack stack) {
        return stack.getBurnTime(null) > 0;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        return side == Direction.DOWN ? new int[] {2, 1} : side == Direction.UP ? new int[] {0} : new int[] {1};
    }

    @Override
    public boolean canPlaceItemThroughFace(int index, ItemStack stack, Direction direction) {
        return canPlaceItem(index, stack);
    }

    /** From below, of what burns, what is left of it alone: a bucket. */
    @Override
    public boolean canTakeItemThroughFace(int index, ItemStack stack, Direction direction) {
        return direction != Direction.DOWN || index != 1 || stack.is(Items.WATER_BUCKET) || stack.is(Items.BUCKET);
    }

    @Override
    public int getContainerSize() {
        return 3;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return horizonItems(items);
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    /** Another kind of thing to cook begins anew. */
    @Override
    public void setItem(int index, ItemStack stack) {
        if (horizonThere) {
            super.setItem(index, stack);
            return;
        }
        ItemStack there = items.get(index);
        boolean same = !stack.isEmpty() && ItemStack.isSameItemSameComponents(there, stack);
        items.set(index, stack);
        stack.limitSize(getMaxStackSize(stack));
        if (index != 0 || same) return;
        cookingTotalTime = horizonCookTime();
        cookingProgress = 0;
        setChanged();
    }

    /** Not the game's: how long what is there takes to cook, 200 for what doesn't. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private int horizonCookTime() {
        java.util.Optional<RecipeHolder> found = (java.util.Optional) level.getRecipeManager().getRecipeFor((RecipeType) recipeType, new net.minecraft.world.item.crafting.SingleRecipeInput(items.get(0)), level);
        return found.isPresent() ? ((AbstractCookingRecipe) found.get().value()).getCookingTime() : BURN_TIME_STANDARD;
    }

    @Override
    public boolean canPlaceItem(int index, ItemStack stack) {
        if (index == 2) return false;
        if (index != 1) return true;
        ItemStack there = getItems().get(1);
        return stack.getBurnTime(recipeType) > 0 || stack.is(Items.BUCKET) && !there.is(Items.BUCKET);
    }

    @Override
    public void setRecipeUsed(RecipeHolder<?> recipe) {
        if (recipe != null) recipesUsed.merge(recipe.id(), 1, Integer::sum);
    }

    @Override
    public RecipeHolder<?> getRecipeUsed() {
        return null;
    }

    @Override
    public void awardUsedRecipes(net.minecraft.world.entity.player.Player player, List<ItemStack> items) {}

    @Override
    public void fillStackedContents(StackedContents helper) {
        for (ItemStack stack : getItems()) helper.accountStack(stack);
    }
}
