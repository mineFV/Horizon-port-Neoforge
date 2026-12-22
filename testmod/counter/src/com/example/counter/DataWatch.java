package com.example.counter;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.fml.util.thread.EffectiveSide;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * What the mod sees of its loading's last steps (its set-up and the work it leaves for after it, the messages it leaves
 * itself), of the server's data each time it is read (its recipes and smelting's, an item tag, in a reload listener of its
 * own, then once the tags are said to be updated; a data map of its own on items, then and once the maps are) and of its
 * levels' ticks: noted in order, saved by the counter's block entity.
 */
@EventBusSubscriber(modid = Counter.MODID)
public final class DataWatch {
    private DataWatch() {}

    /** What it saw, each followed by a space. */
    static final StringBuilder SEEN = new StringBuilder();
    private static final TagKey<Item> COUNTED = ItemTags.create(ResourceLocation.fromNamespaceAndPath(Counter.MODID, "counted"));
    /** What an item is worth, a data map of the mod's (data/counter/data_maps/item/worth.json). */
    private static final DataMapType<Item, Integer> WORTH = DataMapType.builder(ResourceLocation.fromNamespaceAndPath(Counter.MODID, "worth"), Registries.ITEM, Codec.INT).build();
    private static RecipeManager last;
    static boolean levelTicked;

    /** The mod's recipes in a manager, in its order: each its id, its seconds and the items it takes (the game's barrier for an empty tag). */
    private static String counting(RecipeManager recipes) {
        return recipes.getAllRecipesFor(Counting.TYPE.get()).stream().map(r -> r.id() + "=" + r.value().seconds() + items(List.of(r.value().input().getItems())))
                .collect(Collectors.joining(";", "[", "]"));
    }

    private static String items(List<ItemStack> stacks) {
        return stacks.stream().map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()).collect(Collectors.joining(",", "(", ")"));
    }

    /** What a diamond, a copper nugget and the counter are worth now. */
    private static String worth() {
        StringBuilder b = new StringBuilder();
        for (String id : List.of("minecraft:diamond", "minecraft:copper_nugget", "counter:counter")) {
            b.append(',').append(new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id))).getItemHolder().getData(WORTH));
        }
        return b.toString();
    }

    @SubscribeEvent
    static void listeners(AddReloadListenerEvent event) {
        RecipeManager recipes = event.getServerResources().getRecipeManager();
        SEEN.append("listeners:").append(Counter.instance.id()).append(',').append(EffectiveSide.get()).append(',').append(counting(recipes)).append(' ');
        event.addListener(new ResourceManagerReloadListener() {
            @Override
            public void onResourceManagerReload(ResourceManager manager) {
                SEEN.append("reload:").append(EffectiveSide.get()).append(',').append(counting(recipes)).append(' ');
                last = recipes;
            }
        });
    }

    @SubscribeEvent
    static void tags(TagsUpdatedEvent event) {
        SEEN.append("tags:").append(event.getUpdateCause()).append(',').append(event.shouldUpdateStaticData()).append(',')
                .append(items(BuiltInRegistries.ITEM.getOrCreateTag(COUNTED).stream().map(ItemStack::new).toList())).append(worth()).append(' ');
    }

    @SubscribeEvent
    static void maps(DataMapsUpdatedEvent event) {
        event.ifRegistry(Registries.ITEM, items -> SEEN.append("maps:").append(event.getCause()).append(worth()).append(' '));
    }

    @SubscribeEvent
    static void before(LevelTickEvent.Pre event) {
        levelTicked = true;
        SEEN.append("level:").append(event.getLevel().dimension().location()).append(',').append(event.hasTime()).append(' ');
    }

    /** At a level's end: whether its recipes are those the listener was given, one that takes a diamond, and smelting's. */
    @SubscribeEvent
    static void after(LevelTickEvent.Post event) {
        Level level = event.getLevel();
        RecipeManager recipes = level.getRecipeManager();
        ItemStack diamond = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("minecraft:diamond")));
        SEEN.append("recipes:").append(recipes == last).append(',').append(recipes == ServerLifecycleHooks.getCurrentServer().getRecipeManager()).append(',')
                .append(recipes.getRecipeFor(Counting.TYPE.get(), new SingleRecipeInput(diamond), level).map(r -> r.id().getPath()).orElse("none")).append(',');
        for (RecipeHolder<? extends AbstractCookingRecipe> r : recipes.getAllRecipesFor(RecipeType.SMELTING)) {
            SEEN.append(r.id().getPath()).append(items(List.of(r.value().getIngredients().get(0).getItems()))).append(items(List.of(r.value().getResultItem(level.registryAccess()))));
        }
        SEEN.append(' ');
    }

    /** On the mod's bus, once its configs are loaded: the work it leaves runs once the event is over. */
    @EventBusSubscriber(modid = Counter.MODID, bus = EventBusSubscriber.Bus.MOD)
    static final class Loading {
        @SubscribeEvent
        static void setUp(FMLCommonSetupEvent event) {
            event.enqueueWork(() -> { SEEN.append("work:").append(Counter.capabilities).append(' '); });
            SEEN.append("setup:").append(Counter.TICKS_PER_SECOND.getAsInt()).append(',').append(Counter.itemsRegistered).append(' ');
        }

        @SubscribeEvent
        static void types(RegisterDataMapTypesEvent event) {
            event.register(WORTH);
            SEEN.append("types:").append(Counter.capabilities).append(' ');
        }

        @SubscribeEvent
        static void send(InterModEnqueueEvent event) {
            InterModComms.sendTo(Counter.MODID, "hello", () -> "to itself");
            InterModComms.sendTo("another", "hello", () -> "to nobody");
            SEEN.append("sent:").append(Counter.capabilities).append(' ');
        }

        @SubscribeEvent
        static void read(InterModProcessEvent event) {
            event.getIMCStream("hello"::equals).forEach(m -> SEEN.append("message:").append(m.senderModId()).append(',').append(m.messageSupplier().get()).append(' '));
        }
    }
}
