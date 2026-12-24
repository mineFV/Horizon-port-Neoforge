package net.minecraft.world.inventory;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The stand-in for the game's AnvilMenu: what an anvil makes of one or two things and a name, and what that costs, after Horizon's own
 * (MIT: crates/horizon-client/src/stations.rs, anvil_result; menu.rs, rename and anvil_take; game/stations.rs, anvil_used), observed
 * (probe/StationProbe).
 */
public class AnvilMenu extends ItemCombinerMenu {
    public static final int INPUT_SLOT = 0;
    public static final int ADDITIONAL_SLOT = 1;
    public static final int RESULT_SLOT = 2;
    public static final int MAX_NAME_LENGTH = 50;
    private static final int EXPENSIVE = 40;

    public int repairItemCountCost;
    private String itemName;
    private final DataSlot cost = DataSlot.standalone();

    public AnvilMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, ContainerLevelAccess.NULL);
    }

    public AnvilMenu(int containerId, Inventory playerInventory, ContainerLevelAccess access) {
        super(MenuType.ANVIL, containerId, playerInventory, access);
        addDataSlot(cost);
    }

    @Override
    protected ItemCombinerMenuSlotDefinition createInputSlotDefinitions() {
        return ItemCombinerMenuSlotDefinition.create().withSlot(INPUT_SLOT, 27, 47, stack -> true).withSlot(ADDITIONAL_SLOT, 76, 47, stack -> true).withResultSlot(RESULT_SLOT, 134, 47).build();
    }

    /** The anvil and the worn ones. */
    @Override
    protected boolean isValidBlock(BlockState state) {
        return worn(state) != null;
    }

    /** What an anvil becomes as it wears: "" for one that breaks then; null for another block. */
    private static String worn(BlockState state) {
        return switch (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString()) {
            case "minecraft:anvil" -> "chipped_anvil";
            case "minecraft:chipped_anvil" -> "damaged_anvil";
            case "minecraft:damaged_anvil" -> "";
            default -> null;
        };
    }

    @Override
    protected boolean mayPickup(Player player, boolean hasStack) {
        return (player.hasInfiniteMaterials() || player.horizonLevels() >= cost.get()) && cost.get() > 0;
    }

    @Override
    protected void onTake(Player player, ItemStack stack) {
        if (!player.getAbilities().instabuild) player.giveExperienceLevels(-cost.get());
        inputSlots.setItem(INPUT_SLOT, ItemStack.EMPTY);
        ItemStack addition = inputSlots.getItem(ADDITIONAL_SLOT);
        if (repairItemCountCost > 0 && !addition.isEmpty() && addition.getCount() > repairItemCountCost) {
            addition.shrink(repairItemCountCost);
            inputSlots.setItem(ADDITIONAL_SLOT, addition);
        } else {
            inputSlots.setItem(ADDITIONAL_SLOT, ItemStack.EMPTY);
        }
        cost.set(0);
        access.execute((level, pos) -> used(level, pos, player));
    }

    /** The anvil there, when there is one, wears now and then; it is heard. */
    private static void used(Level level, BlockPos pos, Player player) {
        BlockState state = level.getBlockState(pos);
        String next = worn(state);
        int heard = 1030;
        if (next != null && !player.getAbilities().instabuild && player.getRandom().nextFloat() < 0.12F) {
            if (next.isEmpty()) {
                level.removeBlock(pos, false);
                heard = 1029;
            } else {
                BlockState worn = net.minecraft.core.registries.BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(next)).defaultBlockState()
                        .setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING));
                level.setBlock(pos, worn, 2);
            }
        }
        level.levelEvent(heard, pos, 0);
    }

    @Override
    public void createResult() {
        ItemStack input = inputSlots.getItem(INPUT_SLOT), addition = inputSlots.getItem(ADDITIONAL_SLOT);
        cost.set(1);
        if (input.isEmpty() || !EnchantmentHelper.canStoreEnchantments(input)) {
            fails();
            return;
        }
        ItemStack result = input.copy();
        ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(EnchantmentHelper.getEnchantmentsForCrafting(result));
        long tax = (long) input.getOrDefault(DataComponents.REPAIR_COST, 0) + addition.getOrDefault(DataComponents.REPAIR_COST, 0);
        int price = 0, naming = 0;
        repairItemCountCost = 0;
        if (!addition.isEmpty()) {
            boolean book = addition.has(DataComponents.STORED_ENCHANTMENTS);
            if (result.isDamageableItem() && result.getItem().isValidRepairItem(input, addition)) {
                int repair = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                if (repair <= 0) {
                    fails();
                    return;
                }
                int count = 0;
                while (repair > 0 && count < addition.getCount()) {
                    result.setDamageValue(result.getDamageValue() - repair);
                    price++;
                    repair = Math.min(result.getDamageValue(), result.getMaxDamage() / 4);
                    count++;
                }
                repairItemCountCost = count;
            } else {
                if (!book && (!result.is(addition.getItem()) || !result.isDamageableItem())) {
                    fails();
                    return;
                }
                if (result.isDamageableItem() && !book) {
                    int left = input.getMaxDamage() - input.getDamageValue(), more = addition.getMaxDamage() - addition.getDamageValue() + result.getMaxDamage() * 12 / 100;
                    int damage = Math.max(0, result.getMaxDamage() - (left + more));
                    if (damage < result.getDamageValue()) {
                        result.setDamageValue(damage);
                        price += 2;
                    }
                }
                boolean some = false, none = false;
                for (it.unimi.dsi.fastutil.objects.Object2IntMap.Entry<Holder<Enchantment>> one : EnchantmentHelper.getEnchantmentsForCrafting(addition).entrySet()) {
                    Holder<Enchantment> enchantment = one.getKey();
                    int there = enchantments.getLevel(enchantment), level = there == one.getIntValue() ? one.getIntValue() + 1 : Math.max(one.getIntValue(), there);
                    boolean fits = input.supportsEnchantment(enchantment);
                    if (player.getAbilities().instabuild || input.is(net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:enchanted_book"))) fits = true;
                    for (Holder<Enchantment> other : enchantments.keySet()) {
                        if (other.equals(enchantment) || Enchantment.areCompatible(enchantment, other)) continue;
                        fits = false;
                        price++;
                    }
                    if (!fits) {
                        none = true;
                        continue;
                    }
                    some = true;
                    level = Math.min(level, enchantment.value().getMaxLevel());
                    enchantments.set(enchantment, level);
                    int fee = enchantment.value().getAnvilCost();
                    price += (book ? Math.max(1, fee / 2) : fee) * level;
                    if (input.getCount() > 1) price = EXPENSIVE;
                }
                if (none && !some) {
                    fails();
                    return;
                }
            }
        }
        if (itemName != null && !StringUtil.isBlank(itemName)) {
            if (!itemName.equals(input.getHoverName().getString())) {
                naming = 1;
                price += naming;
                result.set(DataComponents.CUSTOM_NAME, Component.literal(itemName));
            }
        } else if (input.has(DataComponents.CUSTOM_NAME)) {
            naming = 1;
            price += naming;
            result.remove(DataComponents.CUSTOM_NAME);
        }
        cost.set((int) Math.max(0, Math.min(Integer.MAX_VALUE, tax + price)));
        if (price <= 0) result = ItemStack.EMPTY;
        if (naming == price && naming > 0 && cost.get() >= EXPENSIVE) cost.set(EXPENSIVE - 1);
        if (cost.get() >= EXPENSIVE && !player.getAbilities().instabuild) result = ItemStack.EMPTY;
        if (!result.isEmpty()) {
            int before = Math.max(result.getOrDefault(DataComponents.REPAIR_COST, 0), addition.getOrDefault(DataComponents.REPAIR_COST, 0));
            result.set(DataComponents.REPAIR_COST, naming != price || naming == 0 ? calculateIncreasedRepairCost(before) : before);
            EnchantmentHelper.setEnchantments(result, enchantments.toImmutable());
        }
        resultSlots.setItem(0, result);
        broadcastChanges();
    }

    /** It makes nothing of those. */
    private void fails() {
        resultSlots.setItem(0, ItemStack.EMPTY);
        cost.set(0);
    }

    public static int calculateIncreasedRepairCost(int oldRepairCost) {
        return (int) Math.min(oldRepairCost * 2L + 1, Integer.MAX_VALUE);
    }

    /** Whether that changes the name what it makes is given: one of at most 50 characters, those that can't be written left out. */
    public boolean setItemName(String itemName) {
        String name = StringUtil.filterText(itemName);
        if (name.length() > MAX_NAME_LENGTH || name.equals(this.itemName)) return false;
        this.itemName = name;
        if (getSlot(RESULT_SLOT).hasItem()) {
            ItemStack result = getSlot(RESULT_SLOT).getItem();
            if (StringUtil.isBlank(name)) result.remove(DataComponents.CUSTOM_NAME);
            else result.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        }
        createResult();
        return true;
    }

    public int getCost() {
        return cost.get();
    }

    public void setMaximumCost(long value) {
        cost.set((int) Math.max(0, Math.min(Integer.MAX_VALUE, value)));
    }
}
