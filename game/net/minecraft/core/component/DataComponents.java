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
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final DataComponentType<net.minecraft.world.item.component.Unbreakable> UNBREAKABLE = namedTyped("unbreakable");
    public static final DataComponentType<?> CAN_PLACE_ON = named("can_place_on");
    public static final DataComponentType<?> CAN_BREAK = named("can_break");
    public static final DataComponentType<net.minecraft.world.item.component.CustomModelData> CUSTOM_MODEL_DATA = namedTyped("custom_model_data");
    public static final DataComponentType<net.minecraft.util.Unit> HIDE_ADDITIONAL_TOOLTIP = named("hide_additional_tooltip");
    public static final DataComponentType<net.minecraft.util.Unit> HIDE_TOOLTIP = named("hide_tooltip");
    public static final DataComponentType<net.minecraft.util.Unit> CREATIVE_SLOT_LOCK = namedTransient("creative_slot_lock");
    public static final DataComponentType<java.lang.Boolean> ENCHANTMENT_GLINT_OVERRIDE = namedTyped("enchantment_glint_override");
    public static final DataComponentType<net.minecraft.util.Unit> INTANGIBLE_PROJECTILE = namedTyped("intangible_projectile");
    public static final DataComponentType<net.minecraft.world.item.component.DyedItemColor> DYED_COLOR = namedTyped("dyed_color");
    public static final DataComponentType<net.minecraft.world.item.component.MapItemColor> MAP_COLOR = namedTyped("map_color");
    public static final DataComponentType<net.minecraft.world.level.saveddata.maps.MapId> MAP_ID = namedTyped("map_id");
    public static final DataComponentType<?> MAP_DECORATIONS = named("map_decorations");
    public static final DataComponentType<?> MAP_POST_PROCESSING = namedTransient("map_post_processing");
    public static final DataComponentType<net.minecraft.world.item.component.ChargedProjectiles> CHARGED_PROJECTILES = namedTyped("charged_projectiles");
    public static final DataComponentType<?> BUNDLE_CONTENTS = named("bundle_contents");
    public static final DataComponentType<net.minecraft.world.item.component.SuspiciousStewEffects> SUSPICIOUS_STEW_EFFECTS = named("suspicious_stew_effects");
    public static final DataComponentType<?> WRITABLE_BOOK_CONTENT = named("writable_book_content");
    public static final DataComponentType<?> WRITTEN_BOOK_CONTENT = named("written_book_content");
    public static final DataComponentType<?> TRIM = named("trim");
    public static final DataComponentType<?> DEBUG_STICK_STATE = named("debug_stick_state");
    public static final DataComponentType<?> INSTRUMENT = named("instrument");
    public static final DataComponentType<java.lang.Integer> OMINOUS_BOTTLE_AMPLIFIER = namedTyped("ominous_bottle_amplifier");
    public static final DataComponentType<?> JUKEBOX_PLAYABLE = named("jukebox_playable");
    public static final DataComponentType<java.util.List<net.minecraft.resources.ResourceLocation>> RECIPES = named("recipes");
    public static final DataComponentType<?> LODESTONE_TRACKER = named("lodestone_tracker");
    public static final DataComponentType<?> FIREWORK_EXPLOSION = named("firework_explosion");
    public static final DataComponentType<?> FIREWORKS = named("fireworks");
    public static final DataComponentType<?> PROFILE = named("profile");
    public static final DataComponentType<net.minecraft.resources.ResourceLocation> NOTE_BLOCK_SOUND = namedTyped("note_block_sound");
    public static final DataComponentType<?> BANNER_PATTERNS = named("banner_patterns");
    public static final DataComponentType<net.minecraft.world.item.DyeColor> BASE_COLOR = namedTyped("base_color");
    public static final DataComponentType<net.minecraft.world.level.block.entity.PotDecorations> POT_DECORATIONS = named("pot_decorations");
    public static final DataComponentType<?> BLOCK_STATE = named("block_state");
    public static final DataComponentType<?> BEES = named("bees");
    public static final DataComponentType<?> CONTAINER_LOOT = named("container_loot");

    private static <T> DataComponentType<T> register(String name) {
        DataComponentType<T> type = DataComponentType.<T>builder().persistent(new HorizonCodec<T>()).build();
        DataComponentType.horizonRegistered(type, ResourceLocation.withDefaultNamespace(name));
        return type;
    }

    /** One whose values have a codec here (HorizonComponentCodecs, game). */
    private static <T> DataComponentType<T> namedTyped(String name) {
        return register(name);
    }

    /** One that is never saved (observed: ConstantProbe). */
    private static <T> DataComponentType<T> namedTransient(String name) {
        DataComponentType<T> type = DataComponentType.<T>builder().networkSynchronized(new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("DataComponents." + name)).build();
        DataComponentType.horizonRegistered(type, ResourceLocation.withDefaultNamespace(name));
        return type;
    }

    /** One whose values this model doesn't read: a stack keeps their data as they are (HorizonCarried); whether it has one is told, what it is isn't: code that takes it for the game's own class fails there. */
    @SuppressWarnings("unchecked")
    private static <T> DataComponentType<T> named(String name) {
        return (DataComponentType<T>) HorizonComponentCodecs.carried(ResourceLocation.withDefaultNamespace(name));
    }
}
