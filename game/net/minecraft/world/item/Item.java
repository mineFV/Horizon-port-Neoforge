package net.minecraft.world.item;

import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.extensions.IItemExtension;

/** The stand-in for the game's Item: its id, given when it is registered (HorizonRegistries). */
public class Item implements FeatureElement, ItemLike, IItemExtension {
    /** Each block's item: what a BlockItem registered gives (BlockItem.registerBlocks, HorizonRegistries). */
    public static final java.util.Map<net.minecraft.world.level.block.Block, Item> BY_BLOCK = new java.util.HashMap<>();

    /** A block's item, else air (observed): the game's blocks' as given, the mod's once its items are all made. */
    public static Item byBlock(net.minecraft.world.level.block.Block block) {
        return net.neoforged.neoforge.registries.HorizonRegistries.itemOf(block);
    }

    private net.minecraft.resources.ResourceLocation horizonId;

    private net.minecraft.core.component.DataComponentMap components;

    private final boolean canRepair;
    private Item craftingRemainingItem;
    private boolean horizonRemainderUnknown;

    public Item(Properties properties) {
        this.components = properties.buildAndValidateComponents();
        this.canRepair = properties.canRepair;
        this.craftingRemainingItem = properties.craftingRemainingItem;
    }

    /** Observed (`standins --horizon-src`): unless its properties said setNoRepair, whether a stack of it can be damaged. */
    @Override
    public boolean isRepairable(ItemStack stack) {
        return canRepair && stack.isDamageableItem();
    }

    public net.minecraft.core.component.DataComponentMap components() {
        return components;
    }

    private String descriptionId;

    /** Observed: "item." then its id, its path's slashes as dots. */
    public String getDescriptionId() {
        if (descriptionId == null) descriptionId = "item." + horizonId.getNamespace() + "." + horizonId.getPath().replace('/', '.');
        return descriptionId;
    }

    public String getDescriptionId(ItemStack stack) {
        return getDescriptionId();
    }

    public net.minecraft.network.chat.Component getDescription() {
        return net.minecraft.network.chat.Component.translatable(getDescriptionId());
    }

    public net.minecraft.network.chat.Component getName(ItemStack stack) {
        return net.minecraft.network.chat.Component.translatable(getDescriptionId(stack));
    }

    /** Observed: itself. */
    public Item asItem() {
        return this;
    }

    public int getDefaultMaxStackSize() {
        return components.getOrDefault(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 1);
    }

    /** HorizonRegistries': the components of an item of the game's, as given. Not the game's API. */
    public void horizonGiven(net.minecraft.core.component.DataComponentMap given) {
        this.components = given;
    }

    /**
     * ModifyDefaultComponentsEvent's: its default components patched, in a new map over the ones it had, so that a
     * stack made before keeps those; an empty patch leaves its map as it is (observed: EventProbe). Not the game's API.
     */
    public void horizonPatchComponents(net.minecraft.core.component.DataComponentPatch patch) {
        if (patch.isEmpty()) return;
        net.minecraft.core.component.PatchedDataComponentMap patched = new net.minecraft.core.component.PatchedDataComponentMap(components);
        patched.applyPatch(patch);
        this.components = patched;
    }

    /**
     * HorizonRegistries': what an item of the game's leaves in a crafting grid, as given (`dump`'s "remainders"), or that
     * it wasn't given. Not the game's API.
     */
    public void horizonGivenRemainder(Item remainder, boolean known) {
        this.craftingRemainingItem = remainder;
        this.horizonRemainderUnknown = !known;
    }

    /** What it leaves in a crafting grid (Properties.craftRemainder; the game's items' as given), else null. */
    public final Item getCraftingRemainingItem() {
        if (horizonRemainderUnknown)
            throw new IllegalStateException("what " + horizonId + " leaves in a crafting grid wasn't given (HorizonRegistries.known: remainders)");
        return craftingRemainingItem;
    }

    public boolean hasCraftingRemainingItem() {
        return getCraftingRemainingItem() != null;
    }

    /** HorizonRegistries': the description id of an item of the game's when it isn't its own (a block's item's). Not the game's API. */
    public void horizonGivenName(String descriptionId) {
        this.descriptionId = descriptionId;
        this.nameGiven = true;
    }

    private boolean nameGiven;

    /** BlockItem's: the description id given for an item of the game's, else null. Not the game's API. */
    protected String horizonGivenName() {
        return nameGiven ? descriptionId : null;
    }

    private net.minecraft.core.Holder.Reference<Item> holder;

    /** Its holder: one for each item, its key the item registry's and its id (observed). */
    public net.minecraft.core.Holder.Reference<Item> builtInRegistryHolder() {
        if (holder == null) holder = new net.minecraft.core.Holder.Reference<>(horizonKey(), this);
        return holder;
    }

    /** HorizonRegistries' and ItemStack's: its id. Not the game's API. */
    public net.minecraft.resources.ResourceLocation horizonId() {
        return horizonId;
    }

    /** Observed in a server (`standins --horizon-src`): its id. */
    @Override
    public String toString() {
        return String.valueOf(horizonId);
    }

    /** HorizonRegistries': the id this item was registered under. Not the game's API. */
    public void horizonRegistered(net.minecraft.resources.ResourceLocation id) {
        this.horizonId = id;
        // One asked for its holder before it is registered (a mod's, as it is made) has it bound now, as the game binds it.
        if (holder != null) holder.horizonBind(horizonKey());
    }

    private net.minecraft.resources.ResourceKey<Item> horizonKey() {
        return horizonId == null ? null : net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM, horizonId);
    }

    /**
     * The stand-in for Item.Properties: the item's components, from those every item has (observed, `standins
     * --horizon-src`); its other settings aren't modelled.
     */
    public static class Properties implements net.neoforged.neoforge.common.extensions.IItemPropertiesExtensions {
        private final net.minecraft.core.component.DataComponentMap.Builder components =
                net.minecraft.core.component.DataComponentMap.builder().addAll(net.minecraft.core.component.DataComponents.COMMON_ITEM_COMPONENTS);

        boolean canRepair = true;
        Item craftingRemainingItem;

        public Properties() {}

        public Properties setNoRepair() {
            canRepair = false;
            return this;
        }

        public Properties fireResistant() {
            return component(net.minecraft.core.component.DataComponents.FIRE_RESISTANT, net.minecraft.util.Unit.INSTANCE);
        }

        public Properties craftRemainder(Item item) {
            craftingRemainingItem = item;
            return this;
        }

        public Properties stacksTo(int n) {
            return component(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, n);
        }

        public Properties rarity(net.minecraft.world.item.Rarity rarity) {
            return component(net.minecraft.core.component.DataComponents.RARITY, rarity);
        }

        public Properties durability(int n) {
            component(net.minecraft.core.component.DataComponents.MAX_DAMAGE, n);
            component(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 1);
            component(net.minecraft.core.component.DataComponents.DAMAGE, 0);
            return this;
        }

        public <T> Properties component(net.minecraft.core.component.DataComponentType<T> type, T value) {
            components.set(type, value);
            return this;
        }

        net.minecraft.core.component.DataComponentMap buildAndValidateComponents() {
            net.minecraft.core.component.DataComponentMap m = components.build();
            if (m.has(net.minecraft.core.component.DataComponents.DAMAGE) && m.getOrDefault(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 1) > 1) {
                throw new IllegalStateException("Item cannot have both durability and be stackable");
            }
            return m;
        }
    }

    /** Observed: a new stack of one of it, with its own components. */
    public ItemStack getDefaultInstance() {
        return new ItemStack(this);
    }

    /** Observed (probe/InventoryProbe.java): an item does nothing on a block. */
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /** Observed (probe/InventoryProbe.java): nor in the air. One that is eaten isn't asked here: that is Horizon's. */
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        return net.minecraft.world.InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }

    /** Observed: nor on an entity. */
    public net.minecraft.world.InteractionResult interactLivingEntity(ItemStack stack, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.LivingEntity interactionTarget, net.minecraft.world.InteractionHand usedHand) {
        return net.minecraft.world.InteractionResult.PASS;
    }

    /**
     * Whether the item draws a bar under it, and its width and colour: the game's own (a damaged tool's) is Horizon's,
     * which draws it, so asking it refuses; an item of a mod's that draws one says so itself (HorizonBridge.itemBar).
     */
    public boolean isBarVisible(ItemStack stack) {
        throw new UnsupportedOperationException("an item's own bar is Horizon's: isBarVisible (horizon-port-neoforge)");
    }

    public int getBarWidth(ItemStack stack) {
        throw new UnsupportedOperationException("an item's own bar is Horizon's: getBarWidth (horizon-port-neoforge)");
    }

    public int getBarColor(ItemStack stack) {
        throw new UnsupportedOperationException("an item's own bar is Horizon's: getBarColor (horizon-port-neoforge)");
    }

    /**
     * The item's own lines in its tooltip: the game's are Horizon's, so asking them refuses; an item of a mod's adds
     * its own (HorizonBridge.itemTooltip).
     */
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, TooltipFlag flag) {
        throw new UnsupportedOperationException("an item's own tooltip is Horizon's: appendHoverText (horizon-port-neoforge)");
    }

    /** The stand-in for Item.TooltipContext: where a tooltip is shown. EMPTY's answers aren't modelled (HorizonTooltipContext). */
    public interface TooltipContext {
        TooltipContext EMPTY = new HorizonTooltipContext(null, null);

        static TooltipContext of(net.minecraft.world.level.Level level) {
            return level == null ? EMPTY : new HorizonTooltipContext(level, level.registryAccess());
        }

        static TooltipContext of(net.minecraft.core.HolderLookup.Provider registries) {
            return new HorizonTooltipContext(null, registries);
        }

        default net.minecraft.world.level.Level level() {
            return null;
        }

        net.minecraft.core.HolderLookup.Provider registries();

        float tickRate();
    }

    // ---- what it does by itself (observed: probe/EnchantProbe, probe/PlacingProbe)

    /** Whether an enchanting table takes a stack of it: one alone that wears; one book. */
    public boolean isEnchantable(ItemStack stack) {
        if (String.valueOf(horizonId()).equals("minecraft:book")) return stack.getCount() == 1;
        return stack.getMaxStackSize() == 1 && stack.has(net.minecraft.core.component.DataComponents.MAX_DAMAGE);
    }

    /** How well it takes them. */
    public int getEnchantmentValue() {
        return 0;
    }

    /** Each tick one carries it: nothing. */
    public void inventoryTick(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity entity, int slotId, boolean isSelected) {}

    /** Used to its end: eaten, when it is food; else as it was. */
    public ItemStack finishUsingItem(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity livingEntity) {
        if (stack.getFoodProperties(livingEntity) == null) return stack;
        throw new UnsupportedOperationException("eating " + stack + " isn't modelled (horizon-port-neoforge)");
    }

    /** Let go before its end: nothing. */
    public void releaseUsing(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity livingEntity, int timeCharged) {}
}
