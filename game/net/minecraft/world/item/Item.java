package net.minecraft.world.item;

import net.minecraft.world.flag.FeatureElement;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.extensions.IItemExtension;

/** The stand-in for the game's Item: its id, given when it is registered (HorizonRegistries). */
public class Item implements FeatureElement, ItemLike, IItemExtension {
    /** Each block's item: what a BlockItem registered gives (BlockItem.registerBlocks, HorizonRegistries). */
    public static final java.util.Map<net.minecraft.world.level.block.Block, Item> BY_BLOCK = new java.util.HashMap<>();

    /** The names of the modifiers a tool's damage and speed are said by (observed: probe/ShownProbe). */
    public static final net.minecraft.resources.ResourceLocation BASE_ATTACK_DAMAGE_ID = net.minecraft.resources.ResourceLocation.withDefaultNamespace("base_attack_damage");
    public static final net.minecraft.resources.ResourceLocation BASE_ATTACK_SPEED_ID = net.minecraft.resources.ResourceLocation.withDefaultNamespace("base_attack_speed");

    /** Where a player looks, as far as they reach: blocks by their outlines, fluids as asked (after Horizon's boat_item_hit; observed: probe/ShownProbe). */
    protected static net.minecraft.world.phys.BlockHitResult getPlayerPOVHitResult(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.level.ClipContext.Fluid fluidMode) {
        net.minecraft.world.phys.Vec3 eyes = player.getEyePosition();
        net.minecraft.world.phys.Vec3 end = eyes.add(player.calculateViewVector(player.getXRot(), player.getYRot()).scale(player.blockInteractionRange()));
        return level.clip(new net.minecraft.world.level.ClipContext(eyes, end, net.minecraft.world.level.ClipContext.Block.OUTLINE, fluidMode, player));
    }

    /** A block's item, else air (observed): the game's blocks' as given, the mod's once its items are all made. */
    /** Observed: its number in the registry's order. */
    public static int getId(Item item) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getId(item);
    }

    public static Item byBlock(net.minecraft.world.level.block.Block block) {
        return net.neoforged.neoforge.registries.HorizonRegistries.itemOf(block);
    }

    private net.minecraft.resources.ResourceLocation horizonId;
    /** Whether it is one of the game's own (HorizonItemKinds), said before its id is. */
    private final boolean horizonMade = net.neoforged.neoforge.registries.HorizonRegistries.horizonMaking();

    private net.minecraft.core.component.DataComponentMap components;

    private final boolean canRepair;
    private Item craftingRemainingItem;
    private final net.minecraft.world.flag.FeatureFlagSet requiredFeatures;
    private boolean horizonRemainderUnknown;

    public Item(Properties properties) {
        this.components = properties.buildAndValidateComponents();
        this.canRepair = properties.canRepair;
        this.craftingRemainingItem = properties.craftingRemainingItem;
        this.requiredFeatures = properties.requiredFeatures;
    }

    /** Those its properties say; none of the game's needs any but every world's (observed: LoadProbe). */
    @Override
    public net.minecraft.world.flag.FeatureFlagSet requiredFeatures() {
        return requiredFeatures;
    }

    /** Whether an anvil mends it with that: none of a mod's own by default; one of the game's as Horizon has it ("repairs"). */
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        if (repairCandidate.isEmpty()) return false;
        String own = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(this).toString();
        if (!own.startsWith("minecraft:")) return false;
        String said = net.minecraft.world.level.HorizonAsk.ask("repairs " + own + " " + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(repairCandidate.getItem()));
        if (said == null) throw new UnsupportedOperationException("no world says what mends " + own + " (horizon-port-neoforge)");
        return said.equals("true");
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

    /** How fast it breaks a state: as its tool component says, 1 without one (observed: ToolProbe). */
    public float getDestroySpeed(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.item.component.Tool tool = stack.get(net.minecraft.core.component.DataComponents.TOOL);
        return tool == null ? 1.0F : tool.getMiningSpeed(state);
    }

    /** Whether one that needs a tool gives its drops to it (observed: ToolProbe). */
    public boolean isCorrectToolForDrops(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.item.component.Tool tool = stack.get(net.minecraft.core.component.DataComponents.TOOL);
        return tool != null && tool.isCorrectForDrops(state);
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
    /** The game's own that shine by themselves, and how long each of its own is used, in ticks (observed, all 1333 of them: probe/VirtualsProbe). */
    private static final java.util.Set<String> SHINES = java.util.Set.of("enchanted_golden_apple", "experience_bottle", "written_book", "nether_star", "enchanted_book", "end_crystal", "debug_stick");
    private static final java.util.Map<String, Integer> USED = java.util.Map.ofEntries(java.util.Map.entry("spyglass", 1200), java.util.Map.entry("goat_horn", 140), java.util.Map.entry("dried_kelp", 16),
            java.util.Map.entry("brush", 200), java.util.Map.entry("crossbow", 28), java.util.Map.entry("honey_bottle", 40), java.util.Map.entry("bow", 72000), java.util.Map.entry("shield", 72000),
            java.util.Map.entry("trident", 72000));
    private static final java.util.Set<String> EATEN = java.util.Set.of("apple", "mushroom_stew", "bread", "porkchop", "cooked_porkchop", "golden_apple", "enchanted_golden_apple", "milk_bucket", "cod", "salmon",
            "tropical_fish", "pufferfish", "cooked_cod", "cooked_salmon", "cookie", "melon_slice", "beef", "cooked_beef", "chicken", "cooked_chicken", "rotten_flesh", "potion", "spider_eye", "carrot", "potato",
            "baked_potato", "poisonous_potato", "golden_carrot", "pumpkin_pie", "rabbit", "cooked_rabbit", "rabbit_stew", "mutton", "cooked_mutton", "chorus_fruit", "beetroot", "beetroot_soup", "splash_potion",
            "lingering_potion", "suspicious_stew", "sweet_berries", "glow_berries", "ominous_bottle");

    protected final boolean horizonGames() {
        return horizonMade || horizonId != null && horizonId.getNamespace().equals("minecraft");
    }

    /** Whether it shines: enchanted, or one that always does. */
    public boolean isFoil(ItemStack stack) {
        return horizonGames() && SHINES.contains(horizonId.getPath()) || stack.isEnchanted();
    }

    /** How long it is used, in ticks: a mod's own says so itself, but one to eat, whose component isn't modelled. */
    public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        if (!horizonGames()) return 0;
        return EATEN.contains(horizonId.getPath()) ? 32 : USED.getOrDefault(horizonId.getPath(), 0);
    }

    public void onCraftedBy(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player) {
        onCraftedPostProcess(stack, level);
    }

    public void onCraftedPostProcess(ItemStack stack, net.minecraft.world.level.Level level) {}

    /** The picture in its tooltip: none here; a bundle's is Horizon's to draw, over its own slots: a list of the mod's own shows its lines alone. */
    public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack stack) {
        return java.util.Optional.empty();
    }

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
        net.minecraft.world.flag.FeatureFlagSet requiredFeatures = net.minecraft.world.flag.FeatureFlags.VANILLA_SET;

        public Properties() {}

        public Properties setNoRepair() {
            canRepair = false;
            return this;
        }

        public Properties fireResistant() {
            return component(net.minecraft.core.component.DataComponents.FIRE_RESISTANT, net.minecraft.util.Unit.INSTANCE);
        }

        public Properties food(net.minecraft.world.food.FoodProperties food) {
            return component(net.minecraft.core.component.DataComponents.FOOD, food);
        }

        public Properties attributes(net.minecraft.world.item.component.ItemAttributeModifiers attributes) {
            return component(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, attributes);
        }

        public Properties requiredFeatures(net.minecraft.world.flag.FeatureFlag... requiredFeatures) {
            this.requiredFeatures = net.minecraft.world.flag.FeatureFlags.REGISTRY.subset(requiredFeatures);
            return this;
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

    /** Whether the item draws a bar under it, and its width and colour: how worn it is (observed: probe/UsedProbe), unless its class says; Horizon draws that one itself (HorizonBridge.itemBar). */
    public boolean isBarVisible(ItemStack stack) {
        return stack.isDamaged();
    }

    public int getBarWidth(ItemStack stack) {
        return net.minecraft.util.Mth.clamp(Math.round(MAX_BAR_WIDTH - (float) stack.getDamageValue() * MAX_BAR_WIDTH / stack.getMaxDamage()), 0, MAX_BAR_WIDTH);
    }

    public int getBarColor(ItemStack stack) {
        int most = stack.getMaxDamage();
        return net.minecraft.util.Mth.hsvToRgb(Math.max(0.0F, ((float) most - stack.getDamageValue()) / most) / 3.0F, 1.0F, 1.0F);
    }

    /** Its own lines in its tooltip: a plain one adds none (observed: VirtualsProbe); one of the game's that does is Horizon's, so asking it refuses. */
    public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> tooltip, TooltipFlag flag) {
        HorizonOwnItems.tooltip(horizonId);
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

    /** What it changes of whoever has it, by itself: nothing (an armour piece's, a tool's are in their components: its stacks'). */
    public net.minecraft.world.item.component.ItemAttributeModifiers getDefaultAttributeModifiers() {
        return net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY;
    }

    /** Each tick it goes on being used: nothing. */
    public void onUseTick(net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {}

    /** How it is held as it is used: not at all; what is eaten isn't modelled. */
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.NONE;
    }

    /** One was hit with it: whether that counts as using it; then what it does once it is hurt. */
    public boolean hurtEnemy(ItemStack stack, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity attacker) {
        return false;
    }

    public void postHurtEnemy(ItemStack stack, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity attacker) {}

    /** A block was broken with it: a tool wears, as its component says; Horizon's own do so by themselves. */
    public boolean mineBlock(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos,
            net.minecraft.world.entity.LivingEntity miningEntity) {
        return stack.has(net.minecraft.core.component.DataComponents.TOOL);
    }

    // ---- more of what it is and does by itself (observed: probe/UsedProbe)

    public static final int DEFAULT_MAX_STACK_SIZE = 64;
    public static final int ABSOLUTE_MAX_STACK_SIZE = 99;
    public static final int MAX_BAR_WIDTH = 13;

    /** Held till one lets go of it, as a crossbow is: not one that says nothing. */
    public boolean useOnRelease(ItemStack stack) {
        return false;
    }

    /** Whether one in creative mode may break a block with it: not with a sword, by its class. */
    public boolean canAttackBlock(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
        return true;
    }

    public boolean overrideStackedOnOther(ItemStack stack, net.minecraft.world.inventory.Slot slot, net.minecraft.world.inventory.ClickAction action, net.minecraft.world.entity.player.Player player) {
        return false;
    }

    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack other, net.minecraft.world.inventory.Slot slot, net.minecraft.world.inventory.ClickAction action,
            net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.SlotAccess access) {
        return false;
    }

    public float getAttackDamageBonus(net.minecraft.world.entity.Entity target, float damage, net.minecraft.world.damagesource.DamageSource damageSource) {
        return 0.0F;
    }

    public boolean isComplex() {
        return false;
    }

    public net.minecraft.sounds.SoundEvent getDrinkingSound() {
        return net.minecraft.sounds.SoundEvents.GENERIC_DRINK;
    }

    public net.minecraft.sounds.SoundEvent getEatingSound() {
        return net.minecraft.sounds.SoundEvents.GENERIC_EAT;
    }

    public net.minecraft.sounds.SoundEvent getBreakingSound() {
        return net.minecraft.sounds.SoundEvents.ITEM_BREAK;
    }

    /** Whether it goes into a bundle or a shulker box. */
    public boolean canFitInsideContainerItems() {
        return true;
    }

    public void onDestroyed(net.minecraft.world.entity.item.ItemEntity itemEntity) {}

    public void verifyComponentsAfterLoad(ItemStack stack) {}

    /** Given its data before any stack of it is made: NeoForge's event, which the package's content was made with. */
    @Deprecated
    public void initializeClient(java.util.function.Consumer<net.neoforged.neoforge.client.extensions.common.IClientItemExtensions> consumer) {}
}
