package horizonneo.probe;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * NeoForge's registration events on a mod's bus, as Mekanism uses them: RegisterEvent, listened to at LOWEST (one for
 * each registry: the probe's items there by then, what a listener registers itself, its supplier asked only at its own
 * registry's event), then ModifyDefaultComponentsEvent (an item's default components patched: the item's map, a stack
 * made before and one made after, a stack's saved form). In a server, NeoForge fires them for the probe as a mod
 * (InServer); against the stand-ins, here, as the bridge fires them (HorizonRegistries). In a server only.
 */
final class EventProbe {
    private EventProbe() {}

    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "horizonprobe");
    static final DeferredHolder<Item, Item> PATCHED = ITEMS.register("event_patched", () -> new Item(new Item.Properties().stacksTo(16)));
    static final DeferredHolder<Item, Item> TWICE = ITEMS.register("event_twice", () -> new Item(new Item.Properties()));
    static final DeferredHolder<Item, Item> EMPTY_PATCH = ITEMS.register("event_empty_patch", () -> new Item(new Item.Properties()));

    static final StringBuilder SEEN = new StringBuilder();
    static int suppliersAsked;
    /** A stack of PATCHED made at the items' RegisterEvent, before its components are patched. */
    static ItemStack before;

    static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath("horizonprobe", path);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void registered(RegisterEvent e) {
        if (e.getRegistryKey().equals(Registries.ITEM)) {
            SEEN.append(" item:").append(e.getRegistry() == BuiltInRegistries.ITEM).append(',')
                    .append(e.getRegistry((ResourceKey) Registries.ITEM) == BuiltInRegistries.ITEM).append(',')
                    .append(e.getRegistry((ResourceKey) Registries.BLOCK) == null).append(',').append(PATCHED.get().getDefaultMaxStackSize());
            before = new ItemStack(PATCHED.get());
        }
        if (e.getRegistryKey().equals(BuiltInProbe.WORDS_KEY)) SEEN.append(" words:").append(e.getRegistry() == BuiltInProbe.WORDS);
        e.register(BuiltInProbe.WORDS_KEY, rl("direct"), () -> {
            suppliersAsked++;
            return "direct-value";
        });
        e.register(BuiltInProbe.WORDS_KEY, helper -> {
            helper.register(rl("helped"), "helped-value");
            helper.register(ResourceKey.create(BuiltInProbe.WORDS_KEY, rl("keyed")), "keyed-value");
        });
    }

    static void modify(ModifyDefaultComponentsEvent e) {
        Item item = PATCHED.get();
        DataComponentMap old = item.components();
        e.modify(item, b -> b.set(DataComponents.RARITY, Rarity.EPIC).set(DataComponents.MAX_STACK_SIZE, 7).remove(DataComponents.LORE));
        SEEN.append(" patched:").append(item.components() == old).append(',').append(item.components().get(DataComponents.RARITY))
                .append(',').append(old.get(DataComponents.RARITY)).append(',').append(item.getDefaultMaxStackSize());
        Item twice = TWICE.get();
        e.modify(twice, b -> b.set(DataComponents.MAX_STACK_SIZE, 3));
        e.modify(twice, b -> b.set(DataComponents.RARITY, Rarity.RARE).set(DataComponents.MAX_STACK_SIZE, 2));
        Item empty = EMPTY_PATCH.get();
        DataComponentMap emptyOld = empty.components();
        e.modify(empty, b -> {});
        SEEN.append(" empty:").append(empty.components() == emptyOld);
    }

    /**
     * Against the stand-ins: their events fired as the bridge fires them, the probe's registries given NewRegistryEvent
     * as InServer gives them. First of the server's questions (GameProbe), as NeoForge fires them before the server starts.
     */
    static void fire() {
        try {
            Class<?> registries = Class.forName("net.neoforged.neoforge.registries.HorizonRegistries");
            net.neoforged.neoforge.registries.NewRegistryEvent created = (net.neoforged.neoforge.registries.NewRegistryEvent) registries.getMethod("newRegistryEvent").invoke(null);
            created.register(BuiltInProbe.WORDS);
            created.register(IntrusiveProbe.THINGS);
            for (Object event : (java.util.List<?>) registries.getMethod("registerEvents").invoke(null)) registered((RegisterEvent) event);
            modify(new ModifyDefaultComponentsEvent());
        } catch (ClassNotFoundException e) {
            // The game's own classes: NeoForge fired them.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void run() {
        p("event seen", SEEN::toString);
        p("event suppliers asked", () -> suppliersAsked);
        p("event registered", () -> BuiltInProbe.WORDS.get(rl("direct")) + " " + BuiltInProbe.WORDS.get(rl("helped")) + " "
                + BuiltInProbe.WORDS.get(rl("keyed")) + " " + BuiltInProbe.WORDS.containsKey(rl("direct")));
        p("event registered key", () -> BuiltInProbe.WORDS.getKey(BuiltInProbe.WORDS.get(rl("direct"))));
        p("event registered holder", () -> BuiltInProbe.WORDS.getHolder(rl("helped")).map(h -> h.key().location() + " " + h.value()).orElse("none"));
        Item item = PATCHED.get();
        p("event components", () -> item.components().size() + " " + item.components().has(DataComponents.LORE) + " "
                + item.components().get(DataComponents.RARITY) + " " + item.components().get(DataComponents.MAX_STACK_SIZE));
        p("event components text", () -> item.components().toString());
        p("event twice", () -> TWICE.get().components().get(DataComponents.RARITY) + " " + TWICE.get().components().get(DataComponents.MAX_STACK_SIZE)
                + " " + TWICE.get().components().size());
        p("event empty patch", () -> EMPTY_PATCH.get().components().size() + " " + EMPTY_PATCH.get().components());
        p("event stack after", () -> {
            ItemStack s = new ItemStack(item);
            return s.getMaxStackSize() + " " + s.get(DataComponents.RARITY) + " " + s.getComponentsPatch() + " " + s.has(DataComponents.LORE) + " " + s.getComponents().size();
        });
        p("event stack before", () -> before == null ? "none"
                : before.getMaxStackSize() + " " + before.get(DataComponents.RARITY) + " " + before.getComponentsPatch() + " " + before.has(DataComponents.LORE));
        p("event stack saved", () -> new ItemStack(item, 3).save(GameProbe.registries()));
        p("event stack set back", () -> {
            ItemStack s = new ItemStack(item);
            s.set(DataComponents.MAX_STACK_SIZE, 16);
            ItemStack t = new ItemStack(item);
            t.set(DataComponents.MAX_STACK_SIZE, 7);
            return s.getComponentsPatch() + " " + s.save(GameProbe.registries()) + " " + t.getComponentsPatch() + " " + ItemStack.isSameItemSameComponents(t, new ItemStack(item));
        });
        p("event stack before same", () -> before == null ? "none" : String.valueOf(ItemStack.isSameItemSameComponents(before, new ItemStack(item))));
        p("event stack before made alike", () -> {
            if (before == null) return "none";
            ItemStack alike = before.copy();
            alike.set(DataComponents.RARITY, Rarity.EPIC);
            alike.set(DataComponents.MAX_STACK_SIZE, 7);
            alike.remove(DataComponents.LORE);
            ItemStack fresh = new ItemStack(item);
            return ItemStack.isSameItemSameComponents(alike, fresh) + " " + alike.getComponents().equals(fresh.getComponents()) + " "
                    + alike.getComponentsPatch().size() + " " + ItemStack.matches(alike, fresh);
        });
        p("event stack parsed", () -> {
            net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
            tag.putString("id", "horizonprobe:event_patched");
            tag.putInt("count", 2);
            ItemStack s = ItemStack.parseOptional(GameProbe.registries(), tag);
            return s.get(DataComponents.RARITY) + " " + s.getMaxStackSize() + " " + s.getComponentsPatch();
        });
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
