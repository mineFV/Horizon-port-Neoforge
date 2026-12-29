package net.minecraft.world.item;

import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.MutableDataComponentHolder;
import net.neoforged.neoforge.common.extensions.IItemStackExtension;

/**
 * The stand-in for the game's ItemStack: an item, a count and its components (the item's, and what the stack changed of
 * them), observed in a server (`standins --horizon-src`).
 */
public final class ItemStack implements DataComponentHolder, MutableDataComponentHolder, IItemStackExtension {
    public static final ItemStack EMPTY = new ItemStack((Void) null);
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    /**
     * Observed (StackCodecProbe), as the codecs below: an item that isn't air, a count from 1 to 99 (one that can't be read
     * as such is 1), its changed components when it has some.
     */
    public static final com.mojang.serialization.Codec<ItemStack> CODEC = com.mojang.serialization.Codec.lazyInitialized(() ->
            com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                    ItemStack.ITEM_NON_AIR_CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder),
                    net.minecraft.util.ExtraCodecs.intRange(1, 99).fieldOf("count").orElse(1).forGetter(ItemStack::getCount),
                    net.minecraft.core.component.DataComponentPatch.CODEC.optionalFieldOf("components", net.minecraft.core.component.DataComponentPatch.EMPTY)
                            .forGetter(ItemStack::getComponentsPatch)
            ).apply(i, ItemStack::new)));
    /** As CODEC, its count neither written nor read: always 1. */
    public static final com.mojang.serialization.Codec<ItemStack> SINGLE_ITEM_CODEC = com.mojang.serialization.Codec.lazyInitialized(() ->
            com.mojang.serialization.codecs.RecordCodecBuilder.create(i -> i.group(
                    ItemStack.ITEM_NON_AIR_CODEC.fieldOf("id").forGetter(ItemStack::getItemHolder),
                    net.minecraft.core.component.DataComponentPatch.CODEC.optionalFieldOf("components", net.minecraft.core.component.DataComponentPatch.EMPTY)
                            .forGetter(ItemStack::getComponentsPatch)
            ).apply(i, (item, patch) -> new ItemStack(item, 1, patch))));
    /** As CODEC, a stack that breaks a rule refused both ways (horizonStrict). */
    public static final com.mojang.serialization.Codec<ItemStack> STRICT_CODEC = CODEC.validate(ItemStack::horizonStrict);
    /** As SINGLE_ITEM_CODEC, a stack that breaks a rule refused both ways (horizonStrict). */
    public static final com.mojang.serialization.Codec<ItemStack> STRICT_SINGLE_ITEM_CODEC = SINGLE_ITEM_CODEC.validate(ItemStack::horizonStrict);
    /** As CODEC, an empty stack an empty map (ExtraCodecs.optionalEmptyMap). */
    public static final com.mojang.serialization.Codec<ItemStack> OPTIONAL_CODEC = net.minecraft.util.ExtraCodecs.optionalEmptyMap(CODEC)
            .xmap(read -> read.orElse(ItemStack.EMPTY), stack -> stack.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(stack));
    /** Observed (StackCodecProbe): an item's holder by its id (Registry.holderByNameCodec); air refused both ways. */
    public static final com.mojang.serialization.Codec<net.minecraft.core.Holder<Item>> ITEM_NON_AIR_CODEC = net.minecraft.core.registries.BuiltInRegistries.ITEM.holderByNameCodec()
            .validate(h -> h.value() == Items.AIR ? com.mojang.serialization.DataResult.error(() -> "Item must not be minecraft:air") : com.mojang.serialization.DataResult.success(h));
    /** The item's id alone, a stack of one read. */
    public static final com.mojang.serialization.Codec<ItemStack> SIMPLE_ITEM_CODEC = ITEM_NON_AIR_CODEC.xmap(ItemStack::new, ItemStack::getItemHolder);
    // The network's codecs: objects that don't run (HorizonStreamCodecs).
    public static final net.minecraft.network.codec.StreamCodec<Object, ItemStack> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemStack.STREAM_CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, ItemStack> OPTIONAL_STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemStack.OPTIONAL_STREAM_CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, java.util.List<ItemStack>> LIST_STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemStack.LIST_STREAM_CODEC");
    public static final net.minecraft.network.codec.StreamCodec<Object, java.util.List<ItemStack>> OPTIONAL_LIST_STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ItemStack.OPTIONAL_LIST_STREAM_CODEC");

    private final Item item;
    private int count;
    private final net.minecraft.core.component.PatchedDataComponentMap components;

    private ItemStack(Void nothing) {
        this.item = null;
        this.components = new net.minecraft.core.component.PatchedDataComponentMap(net.minecraft.core.component.DataComponentMap.EMPTY);
    }

    public ItemStack(ItemLike item) {
        this(item, 1);
    }

    /** Observed (probe/BlockItemProbe.java, clones): the stack of what the ItemLike gives as its item (a block's, air when it has none). */
    public ItemStack(ItemLike item, int count) {
        this(item.asItem(), count, new net.minecraft.core.component.PatchedDataComponentMap(item.asItem().components()));
    }

    public ItemStack(net.minecraft.core.Holder<Item> item) {
        this(item.value(), 1);
    }

    public ItemStack(net.minecraft.core.Holder<Item> item, int count) {
        this(item.value(), count);
    }

    public ItemStack(net.minecraft.core.Holder<Item> item, int count, net.minecraft.core.component.DataComponentPatch patch) {
        this(item.value(), count);
        components.applyPatch(patch);
    }

    private ItemStack(Item item, int count, net.minecraft.core.component.PatchedDataComponentMap components) {
        this.item = item;
        this.count = count;
        this.components = components;
    }

    @Override
    public net.minecraft.core.component.DataComponentMap getComponents() {
        return isEmpty() ? net.minecraft.core.component.DataComponentMap.EMPTY : components;
    }

    public net.minecraft.core.component.DataComponentMap getPrototype() {
        return isEmpty() ? net.minecraft.core.component.DataComponentMap.EMPTY : getItem().components();
    }

    /** Observed (`standins --horizon-src`): whether its components are its item's, an empty stack's too. */
    public boolean isComponentsPatchEmpty() {
        return getComponentsPatch().isEmpty();
    }

    public net.minecraft.core.component.DataComponentPatch getComponentsPatch() {
        return isEmpty() ? net.minecraft.core.component.DataComponentPatch.EMPTY : components.asPatch();
    }

    @Override
    public <T> T set(net.minecraft.core.component.DataComponentType<? super T> type, T value) {
        return components.set(type, value);
    }

    @Override
    public <T> T remove(net.minecraft.core.component.DataComponentType<? extends T> type) {
        return components.remove(type);
    }

    public void applyComponents(net.minecraft.core.component.DataComponentPatch patch) {
        components.applyPatch(patch);
    }

    /** Observed: each component of the map set on it, in the map's order, as set does. */
    public void applyComponents(net.minecraft.core.component.DataComponentMap map) {
        components.setAll(map);
    }

    public boolean is(Item item) {
        return getItem() == item;
    }

    /** Observed (`standins --horizon-src`): whether the holder's value is its item (its own holder, a DeferredHolder of it). */
    public boolean is(net.minecraft.core.Holder<Item> holder) {
        return holder.value() == getItem();
    }

    /**
     * Observed (TextProbe, TextCodecProbe): its custom name itself, before any other, then an item name of its own, else its
     * item's name for it. Where its item's components aren't all modelled, one among them can't be ruled out, and asking
     * says so.
     */
    /** Observed (StorageProbe): no more than that many. */
    public void limitSize(int maxSize) {
        if (!isEmpty() && getCount() > maxSize) setCount(maxSize);
    }

    /** Observed (StorageProbe): its name between brackets, in its rarity's colour. TODO: the stack shown where it is pointed at (its hover event). */
    public net.minecraft.network.chat.Component getDisplayName() {
        net.minecraft.network.chat.MutableComponent name = net.minecraft.network.chat.Component.empty().append(getHoverName());
        if (has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) name.withStyle(net.minecraft.ChatFormatting.ITALIC);
        net.minecraft.network.chat.MutableComponent shown = net.minecraft.network.chat.ComponentUtils.wrapInSquareBrackets(name);
        if (!isEmpty()) shown.withStyle(getRarity().color());
        return shown;
    }

    public net.minecraft.network.chat.Component getHoverName() {
        net.minecraft.network.chat.Component custom = get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        if (custom != null) return custom;
        net.minecraft.network.chat.Component own = get(net.minecraft.core.component.DataComponents.ITEM_NAME);
        return own != null ? own : getItem().getName(this);
    }

    public boolean is(net.minecraft.tags.TagKey<Item> tag) {
        return getItemHolder().is(tag);
    }

    public java.util.stream.Stream<net.minecraft.tags.TagKey<Item>> getTags() {
        return getItemHolder().tags();
    }

    public int getMaxStackSize() {
        return getItem().getMaxStackSize(this);
    }

    public boolean isStackable() {
        return getMaxStackSize() > 1 && (!isDamageableItem() || !isDamaged());
    }

    public float getDestroySpeed(net.minecraft.world.level.block.state.BlockState state) {
        return getItem().getDestroySpeed(this, state);
    }

    public boolean isCorrectToolForDrops(net.minecraft.world.level.block.state.BlockState state) {
        return getItem().isCorrectToolForDrops(this, state);
    }

    public boolean isDamageableItem() {
        return has(net.minecraft.core.component.DataComponents.MAX_DAMAGE) && has(net.minecraft.core.component.DataComponents.DAMAGE);
    }

    public boolean isDamaged() {
        return isDamageableItem() && getItem().isDamaged(this);
    }

    public int getDamageValue() {
        return getItem().getDamage(this);
    }

    public void setDamageValue(int damage) {
        getItem().setDamage(this, damage);
    }

    public int getMaxDamage() {
        return getItem().getMaxDamage(this);
    }

    public boolean isEmpty() {
        return this == EMPTY || item == Items.AIR || count <= 0;
    }

    public Item getItem() {
        return isEmpty() ? Items.AIR : item;
    }

    public int getCount() {
        return isEmpty() ? 0 : count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public void grow(int n) {
        setCount(getCount() + n);
    }

    public void shrink(int n) {
        grow(-n);
    }

    public ItemStack split(int n) {
        int taken = Math.min(n, getCount());
        ItemStack part = copyWithCount(taken);
        shrink(taken);
        return part;
    }

    public ItemStack copy() {
        return isEmpty() ? EMPTY : new ItemStack(item, count, components.copy());
    }

    /** A copy of it, itself emptied. */
    public ItemStack copyAndClear() {
        if (isEmpty()) return EMPTY;
        ItemStack copy = copy();
        setCount(0);
        return copy;
    }

    public ItemStack copyWithCount(int n) {
        if (isEmpty()) return EMPTY;
        ItemStack c = copy();
        c.setCount(n);
        return c;
    }

    /** Observed: as many stacks in both, each matching the other's at the same place. */
    public static boolean listMatches(java.util.List<ItemStack> a, java.util.List<ItemStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!matches(a.get(i), b.get(i))) return false;
        return true;
    }

    /** Observed as a relation: the stacks' hashItemAndComponents, each added to 31 times the sum before (from 0). */
    public static int hashStackList(java.util.List<ItemStack> list) {
        int h = 0;
        for (ItemStack s : list) h = h * 31 + hashItemAndComponents(s);
        return h;
    }

    public static boolean matches(ItemStack a, ItemStack b) {
        return a == b || a.getCount() == b.getCount() && isSameItemSameComponents(a, b);
    }

    public static boolean isSameItem(ItemStack a, ItemStack b) {
        return a.getItem() == b.getItem();
    }

    /**
     * Observed: their components compared whole, as their maps compare (PatchedDataComponentMap: prototype and changes),
     * so that a stack made before its item's defaults were patched (ModifyDefaultComponentsEvent) differs from one made
     * after, even when their components read the same (EventProbe).
     */
    public static boolean isSameItemSameComponents(ItemStack a, ItemStack b) {
        if (a.getItem() != b.getItem()) return false;
        return a.isEmpty() && b.isEmpty() || java.util.Objects.equals(a.getComponents(), b.getComponents());
    }

    /**
     * Observed in a server (CustomMapProbe.strategies, by the numbers): 31 times (31 plus its item's hash) plus its
     * components' hash (PatchedDataComponentMap's), 0 for none. An item's hash is its identity's.
     */
    public static int hashItemAndComponents(ItemStack stack) {
        return stack == null ? 0 : 31 * (31 + stack.getItem().hashCode()) + stack.getComponents().hashCode();
    }

    public net.minecraft.core.Holder<Item> getItemHolder() {
        return getItem().builtInRegistryHolder();
    }

    /**
     * Observed in a server (`standins --horizon-src`): {count, id}; an empty stack, or a count outside 1 to 99, can't
     * be written. Its changed components under "components", by their codecs (HorizonComponentCodecs).
     */
    public net.minecraft.nbt.Tag save(net.minecraft.core.HolderLookup.Provider registries) {
        if (isEmpty()) throw new IllegalStateException("Cannot encode empty ItemStack");
        int n = getCount();
        if (n < 1 || n > 99) throw new IllegalStateException("Value must be within range [1;99]: " + n);
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        tag.putString("id", String.valueOf(getItem()));
        tag.putInt("count", n);
        net.minecraft.core.component.DataComponentPatch patch = getComponentsPatch();
        if (!patch.isEmpty()) tag.put("components", net.minecraft.core.component.HorizonComponentCodecs.encode(patch, registries));
        return tag;
    }

    /** Observed: as save, the compound given kept, in a new one (its own entries replaced by the stack's). */
    public net.minecraft.nbt.Tag save(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.Tag prefix) {
        if (isEmpty()) throw new IllegalStateException("Cannot encode empty ItemStack");
        return CODEC.encode(this, registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), prefix).getOrThrow();
    }

    /** Observed: an empty compound for an empty stack. */
    public net.minecraft.nbt.Tag saveOptional(net.minecraft.core.HolderLookup.Provider registries) {
        return isEmpty() ? new net.minecraft.nbt.CompoundTag() : save(registries);
    }

    /** Observed: CODEC's reading, or its partial one when it can't be read whole (components left out), what was wrong logged. */
    public static java.util.Optional<ItemStack> parse(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.Tag tag) {
        return CODEC.parse(registries.createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE), tag)
                .resultOrPartial(why -> LOGGER.error("Tried to load invalid item: '{}'", why));
    }

    public static ItemStack parseOptional(net.minecraft.core.HolderLookup.Provider registries, net.minecraft.nbt.CompoundTag tag) {
        return tag.isEmpty() ? EMPTY : parse(registries, tag).orElse(EMPTY);
    }

    @Override
    public String toString() {
        return getCount() + " " + getItem();
    }

    /** Observed: a stack that can break and stack, then one of more than its most, refused. */
    /** This stack, now with what that other of its item has. Not the game's API: Horizon says anew what a slot's stack is (HorizonPlayer). */
    public void horizonBecomes(ItemStack other) {
        count = other.count;
        components.restorePatch(other.getComponentsPatch());
    }

    private static com.mojang.serialization.DataResult<ItemStack> horizonStrict(ItemStack stack) {
        net.minecraft.core.component.DataComponentMap components = stack.getComponents();
        if (components.has(net.minecraft.core.component.DataComponents.MAX_DAMAGE)
                && components.getOrDefault(net.minecraft.core.component.DataComponents.MAX_STACK_SIZE, 1) > 1)
            return com.mojang.serialization.DataResult.error(() -> "Item cannot be both damageable and stackable");
        if (stack.getCount() > stack.getMaxStackSize())
            return com.mojang.serialization.DataResult.error(() -> "Item stack with stack size of " + stack.getCount() + " was larger than maximum: " + stack.getMaxStackSize());
        return com.mojang.serialization.DataResult.success(stack);
    }

    // ---- what enchants it (observed: probe/EnchantProbe)

    /** Whether an enchanting table takes it: an item that says so, with nothing on it yet. */
    public boolean isEnchantable() {
        if (!getItem().isEnchantable(this)) return false;
        net.minecraft.world.item.enchantment.ItemEnchantments now = get(net.minecraft.core.component.DataComponents.ENCHANTMENTS);
        return now != null && now.isEmpty();
    }

    /** One more, or that one higher. */
    public void enchant(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> enchantment, int level) {
        net.minecraft.world.item.enchantment.EnchantmentHelper.updateEnchantments(this, all -> all.upgrade(enchantment, level));
    }

    /** How rare its data say, an enchanted one's a step up (observed: VirtualsProbe). */
    public Rarity getRarity() {
        Rarity own = getOrDefault(net.minecraft.core.component.DataComponents.RARITY, Rarity.COMMON);
        if (!isEnchanted()) return own;
        return own == Rarity.COMMON || own == Rarity.UNCOMMON ? Rarity.RARE : own == Rarity.RARE ? Rarity.EPIC : own;
    }

    /** Whether it shines. */
    public boolean hasFoil() {
        return getItem().isFoil(this);
    }

    public int getUseDuration(net.minecraft.world.entity.LivingEntity entity) {
        return getItem().getUseDuration(this, entity);
    }

    /** Counted for them, then its item's own doing. */
    public void onCraftedBy(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, int amount) {
        player.awardStat(net.minecraft.stats.Stats.ITEM_CRAFTED.get(getItem()), amount);
        getItem().onCraftedBy(this, level, player);
    }

    public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage() {
        return getItem().getTooltipImage(this);
    }

    /**
     * Its name as its rarity colours it, then what its item adds (observed: VirtualsProbe). What its components add after that (its
     * enchantments, its lore, what it changes of whoever has it, a potion's effects) isn't modelled: one with any of them refuses.
     */
    public java.util.List<net.minecraft.network.chat.Component> getTooltipLines(Item.TooltipContext context, net.minecraft.world.entity.player.Player player, TooltipFlag tooltipFlag) {
        java.util.List<net.minecraft.network.chat.Component> said = net.minecraft.network.chat.HorizonLines.of(this, tooltipFlag);
        if (said != null) return said;
        for (net.minecraft.core.component.DataComponentType<?> type : getComponents().keySet()) {
            String id = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type));
            if (id.startsWith("minecraft:") && !PLAIN.contains(id.substring(10)) || type == net.minecraft.core.component.DataComponents.LORE && !get(net.minecraft.core.component.DataComponents.LORE).equals(net.minecraft.world.item.component.ItemLore.EMPTY)
                    || type == net.minecraft.core.component.DataComponents.ENCHANTMENTS && isEnchanted()
                    || type == net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS && !get(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS).equals(net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY)) {
                throw new UnsupportedOperationException("the tooltip of a stack with " + id + " isn't modelled (horizon-port-neoforge)");
            }
        }
        java.util.List<net.minecraft.network.chat.Component> lines = new java.util.ArrayList<>();
        net.minecraft.network.chat.MutableComponent name = net.minecraft.network.chat.Component.empty().append(getHoverName()).withStyle(getRarity().color());
        if (has(net.minecraft.core.component.DataComponents.CUSTOM_NAME)) name.withStyle(net.minecraft.ChatFormatting.ITALIC);
        lines.add(name);
        getItem().appendHoverText(this, context, lines, tooltipFlag);
        if (tooltipFlag.isAdvanced()) {
            if (isDamaged()) lines.add(net.minecraft.network.chat.Component.translatable("item.durability", getMaxDamage() - getDamageValue(), getMaxDamage()));
            lines.add(net.minecraft.network.chat.Component.literal(getItem().toString()).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
            int components = getComponents().size();
            if (components > 0) lines.add(net.minecraft.network.chat.Component.translatable("item.components", components).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
        }
        return lines;
    }

    /** The components that say nothing in a tooltip, or are looked at apart. */
    private static final java.util.Set<String> PLAIN = java.util.Set.of("max_stack_size", "max_damage", "damage", "repair_cost", "rarity", "fire_resistant", "custom_name", "item_name", "tool", "lore", "enchantments", "attribute_modifiers",
            "custom_data", "food");

    public boolean isEnchanted() {
        return !getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY).isEmpty();
    }

    /** What its data say; what its item adds, getAllEnchantments (NeoForge). */
    public net.minecraft.world.item.enchantment.ItemEnchantments getTagEnchantments() {
        return getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS, net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
    }

    public net.minecraft.world.item.enchantment.ItemEnchantments getEnchantments() {
        return getTagEnchantments();
    }

    /** What it changes of whoever has it in that slot, then what its enchantments do. */
    public void forEachModifier(net.minecraft.world.entity.EquipmentSlot equipmentSLot, java.util.function.BiConsumer<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> action) {
        getAttributeModifiers().forEach(equipmentSLot, action);
        net.minecraft.world.item.enchantment.EnchantmentHelper.forEachModifier(this, equipmentSLot, action);
    }

    public UseAnim getUseAnimation() {
        return getItem().getUseAnimation(this);
    }

    // ---- what is done with it: its item's to say (compared: probe/UsedProbe)

    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        return getItem().useOn(context);
    }

    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand usedHand) {
        return getItem().use(level, player, usedHand);
    }

    public ItemStack finishUsingItem(net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity livingEntity) {
        return getItem().finishUsingItem(this, level, livingEntity);
    }

    public void onUseTick(net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity livingEntity, int remainingUseDuration) {
        getItem().onUseTick(level, livingEntity, this, remainingUseDuration);
    }

    public void releaseUsing(net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity livingEntity, int timeLeft) {
        getItem().releaseUsing(this, level, livingEntity, timeLeft);
    }

    public boolean useOnRelease() {
        return getItem().useOnRelease(this);
    }

    public void inventoryTick(net.minecraft.world.level.Level level, net.minecraft.world.entity.Entity entity, int inventorySlot, boolean isCurrentItem) {
        if (popTime > 0) popTime--;
        getItem().inventoryTick(this, level, entity, inventorySlot, isCurrentItem);
    }

    public void onCraftedBySystem(net.minecraft.world.level.Level level) {
        getItem().onCraftedPostProcess(this, level);
    }

    public boolean hurtEnemy(net.minecraft.world.entity.LivingEntity enemy, net.minecraft.world.entity.player.Player attacker) {
        if (!getItem().hurtEnemy(this, enemy, attacker)) return false;
        attacker.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(getItem()));
        return true;
    }

    public void postHurtEnemy(net.minecraft.world.entity.LivingEntity enemy, net.minecraft.world.entity.player.Player attacker) {
        getItem().postHurtEnemy(this, enemy, attacker);
    }

    public void mineBlock(net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
        Item item = getItem();
        if (item.mineBlock(this, level, state, pos, player)) player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(item));
    }

    public net.minecraft.world.InteractionResult interactLivingEntity(net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand usedHand) {
        return getItem().interactLivingEntity(this, player, entity, usedHand);
    }

    public boolean overrideStackedOnOther(net.minecraft.world.inventory.Slot slot, net.minecraft.world.inventory.ClickAction action, net.minecraft.world.entity.player.Player player) {
        return getItem().overrideStackedOnOther(this, slot, action, player);
    }

    public boolean overrideOtherStackedOnMe(ItemStack stack, net.minecraft.world.inventory.Slot slot, net.minecraft.world.inventory.ClickAction action, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.entity.SlotAccess access) {
        return getItem().overrideOtherStackedOnMe(this, stack, slot, action, player, access);
    }

    public boolean isBarVisible() {
        return getItem().isBarVisible(this);
    }

    public int getBarWidth() {
        return getItem().getBarWidth(this);
    }

    public int getBarColor() {
        return getItem().getBarColor(this);
    }

    public String getDescriptionId() {
        return getItem().getDescriptionId(this);
    }

    public net.minecraft.sounds.SoundEvent getDrinkingSound() {
        return getItem().getDrinkingSound();
    }

    public net.minecraft.sounds.SoundEvent getEatingSound() {
        return getItem().getEatingSound();
    }

    public net.minecraft.sounds.SoundEvent getBreakingSound() {
        return getItem().getBreakingSound();
    }

    public boolean canBeHurtBy(net.minecraft.world.damagesource.DamageSource damageSource) {
        return getItem().canBeHurtBy(this, damageSource);
    }

    public void onDestroyed(net.minecraft.world.entity.item.ItemEntity itemEntity) {
        getItem().onDestroyed(itemEntity);
    }

    public boolean isItemEnabled(net.minecraft.world.flag.FeatureFlagSet enabledFlags) {
        return true;
    }

    // ---- worn, and used up

    /** It wears: less for what makes it last; once worn out one goes, and whoever asked is told. Nothing that one in creative mode has. */
    public void hurtAndBreak(int damage, net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.LivingEntity entity, java.util.function.Consumer<Item> onBreak) {
        if (!isDamageableItem()) return;
        damage = getItem().damageItem(this, damage, entity, onBreak);
        if (entity != null && entity.hasInfiniteMaterials()) return;
        if (damage > 0) {
            damage = net.minecraft.world.item.enchantment.EnchantmentHelper.processDurabilityChange(level, this, damage);
            if (damage <= 0) return;
        }
        int worn = getDamageValue() + damage;
        setDamageValue(worn);
        if (worn < getMaxDamage()) return;
        Item item = getItem();
        shrink(1);
        onBreak.accept(item);
    }

    public void hurtAndBreak(int damage, net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer player, java.util.function.Consumer<Item> onBreak) {
        hurtAndBreak(damage, level, (net.minecraft.world.entity.LivingEntity) player, onBreak);
    }

    public void hurtAndBreak(int amount, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        if (entity.level() instanceof net.minecraft.server.level.ServerLevel level) hurtAndBreak(amount, level, entity, item -> entity.onEquippedItemBroken(item, slot));
    }

    public ItemStack hurtAndConvertOnBreak(int amount, net.minecraft.world.level.ItemLike item, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        hurtAndBreak(amount, entity, slot);
        if (!isEmpty()) return this;
        ItemStack left = transmuteCopyIgnoreEmpty(item, 1);
        if (left.isDamageableItem()) left.setDamageValue(0);
        return left;
    }

    /** One that is another item, with the same data. */
    public ItemStack transmuteCopy(net.minecraft.world.level.ItemLike item) {
        return transmuteCopy(item, getCount());
    }

    public ItemStack transmuteCopy(net.minecraft.world.level.ItemLike item, int count) {
        return isEmpty() ? EMPTY : transmuteCopyIgnoreEmpty(item, count);
    }

    private ItemStack transmuteCopyIgnoreEmpty(net.minecraft.world.level.ItemLike item, int count) {
        return new ItemStack(item.asItem().builtInRegistryHolder(), count, getComponentsPatch());
    }

    /** So many used up, but by one who has as many as they want. */
    public void consume(int amount, net.minecraft.world.entity.LivingEntity entity) {
        if (entity == null || !entity.hasInfiniteMaterials()) shrink(amount);
    }

    public ItemStack consumeAndReturn(int amount, net.minecraft.world.entity.LivingEntity entity) {
        ItemStack used = copyWithCount(amount);
        consume(amount, entity);
        return used;
    }

    /** One of its data changed from what it is, or from what it would be; what it was. */
    public <T, U> T update(net.minecraft.core.component.DataComponentType<T> component, T defaultValue, U updateValue, java.util.function.BiFunction<T, U, T> updater) {
        return set(component, updater.apply(getOrDefault(component, defaultValue), updateValue));
    }

    public <T> T update(net.minecraft.core.component.DataComponentType<T> component, T defaultValue, java.util.function.UnaryOperator<T> updater) {
        return set(component, updater.apply(getOrDefault(component, defaultValue)));
    }

    public boolean is(java.util.function.Predicate<net.minecraft.core.Holder<Item>> item) {
        return item.test(getItemHolder());
    }

    public boolean is(net.minecraft.core.HolderSet<Item> items) {
        return items.contains(getItemHolder());
    }

    private int popTime;
    private net.minecraft.world.entity.Entity entityRepresentation;

    public int getPopTime() {
        return popTime;
    }

    public void setPopTime(int popTime) {
        this.popTime = popTime;
    }

    public void setEntityRepresentation(net.minecraft.world.entity.Entity entity) {
        if (!isEmpty()) entityRepresentation = entity;
    }

    public net.minecraft.world.entity.Entity getEntityRepresentation() {
        return isEmpty() ? null : entityRepresentation;
    }
}
