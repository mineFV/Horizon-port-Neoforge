package net.minecraft.core.component;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * The stand-in for the game's DataComponents: the types every item's components have (COMMON_ITEM_COMPONENTS), an
 * item's durability, a stack's names and a tool's, with their ids. Their codecs here are objects of no behaviour, which
 * only say they are persistent: a stack's components are written and read by HorizonComponentCodecs, which has them. The
 * other types of the game aren't here.
 */
public class DataComponents {
    public static final DataComponentType<Integer> MAX_STACK_SIZE = register("max_stack_size");
    public static final DataComponentType<Integer> MAX_DAMAGE = register("max_damage");
    public static final DataComponentType<Integer> DAMAGE = register("damage");
    public static final DataComponentType<ItemLore> LORE = register("lore");
    public static final DataComponentType<ItemEnchantments> ENCHANTMENTS = register("enchantments");
    public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS = register("stored_enchantments");
    public static final DataComponentType<net.minecraft.world.item.alchemy.PotionContents> POTION_CONTENTS = register("potion_contents");
    public static final DataComponentType<Integer> REPAIR_COST = register("repair_cost");
    public static final DataComponentType<ItemAttributeModifiers> ATTRIBUTE_MODIFIERS = register("attribute_modifiers");
    public static final DataComponentType<Rarity> RARITY = register("rarity");
    public static final DataComponentType<net.minecraft.util.Unit> FIRE_RESISTANT = register("fire_resistant");
    /** A stack's custom name (Mekanism's block entities take it when placed), and a name in place of its item's. */
    public static final DataComponentType<net.minecraft.network.chat.Component> CUSTOM_NAME = register("custom_name");
    public static final DataComponentType<net.minecraft.network.chat.Component> ITEM_NAME = register("item_name");
    public static final DataComponentType<net.minecraft.world.item.component.Tool> TOOL = register("tool");
    /** What anyone keeps on a stack, on what it makes and on the block entity it puts down. */
    public static final DataComponentType<net.minecraft.world.item.component.CustomData> CUSTOM_DATA = register("custom_data");
    public static final DataComponentType<net.minecraft.world.item.component.CustomData> ENTITY_DATA = register("entity_data");
    public static final DataComponentType<net.minecraft.world.item.component.CustomData> BUCKET_ENTITY_DATA = register("bucket_entity_data");
    public static final DataComponentType<net.minecraft.world.item.component.CustomData> BLOCK_ENTITY_DATA = register("block_entity_data");
    public static final DataComponentType<net.minecraft.world.food.FoodProperties> FOOD = register("food");
    /** What a container that kept its items has in it, and what opens it. */
    public static final DataComponentType<net.minecraft.world.item.component.ItemContainerContents> CONTAINER = register("container");
    public static final DataComponentType<net.minecraft.world.LockCode> LOCK = register("lock");

    /** Observed in a server: their types and values, in this order. */
    public static final DataComponentMap COMMON_ITEM_COMPONENTS = DataComponentMap.builder()
            .set(MAX_STACK_SIZE, 64)
            .set(LORE, ItemLore.EMPTY)
            .set(ENCHANTMENTS, ItemEnchantments.EMPTY)
            .set(REPAIR_COST, 0)
            .set(ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY)
            .set(RARITY, Rarity.COMMON)
            .build();

    private static <T> DataComponentType<T> register(String name) {
        DataComponentType<T> type = DataComponentType.<T>builder().persistent(new HorizonCodec<T>()).build();
        DataComponentType.horizonRegistered(type, ResourceLocation.withDefaultNamespace(name));
        return type;
    }
}
