package horizonneo.probe;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

/**
 * Texts as data: a text written and read as JSON (Component.Serializer, a block entity's custom name), through the game's
 * codecs with JSON and NBT, and a stack's names. In a server only.
 */
final class TextCodecProbe {
    private TextCodecProbe() {}

    static Map<String, Component> texts() {
        Map<String, Component> texts = new LinkedHashMap<>();
        texts.put("plain", Component.literal("a \"b\" é <&='>\\"));
        texts.put("line", Component.literal("a\tb\u2028\u0001"));
        texts.put("nothing", Component.literal(""));
        texts.put("empty", Component.empty());
        texts.put("red", Component.literal("a").withStyle(ChatFormatting.RED));
        texts.put("rgb", Component.literal("a").withColor(0x12AB34));
        texts.put("bold", Component.literal("a").withStyle(ChatFormatting.BOLD));
        texts.put("all", Component.literal("a").withStyle(ChatFormatting.OBFUSCATED, ChatFormatting.STRIKETHROUGH, ChatFormatting.UNDERLINE, ChatFormatting.ITALIC, ChatFormatting.BOLD, ChatFormatting.GOLD));
        texts.put("not italic", Component.literal("a").withStyle(s -> s.withItalic(false)));
        texts.put("inserted", Component.literal("a").withStyle(s -> s.withInsertion("i \"").withFont(ResourceLocation.parse("minecraft:uniform"))));
        texts.put("clicked", Component.literal("a").withStyle(s -> s.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, "https://a.b/?c=d&e")).withColor(ChatFormatting.BLUE)));
        texts.put("clicked file", Component.literal("a").withStyle(s -> s.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, "/a"))));
        texts.put("two", Component.literal("a").append("b"));
        texts.put("two styled", Component.literal("a").withStyle(ChatFormatting.RED).append(Component.literal("b").withStyle(ChatFormatting.BOLD)).append("c"));
        texts.put("nested", Component.empty().append(Component.literal("a").append(Component.translatable("k").append("d"))));
        texts.put("translated", Component.translatable("block.minecraft.stone"));
        texts.put("translated red", Component.translatable("k").withStyle(ChatFormatting.RED));
        texts.put("translated with", Component.translatable("k", Component.literal("x"), "y", 5, 7L, 1.5F, 2.25, true, Component.translatable("z").withStyle(ChatFormatting.BOLD), (byte) 3));
        texts.put("translated with styled", Component.translatable("k", Component.literal("x").withStyle(ChatFormatting.RED)).append("s"));
        texts.put("translated else", Component.translatableWithFallback("k", "f"));
        texts.put("translated else with", Component.translatableWithFallback("k", "f %s", "x"));
        return texts;
    }

    /** What is read, as JSON. */
    static final String[] JSON = {"\"a\"", "\"\"", "5", "true", "null", "{}", "[]", "[\"a\"]", "[\"a\",\"b\"]", "[\"a\",{\"text\":\"b\",\"bold\":true},[\"c\",\"d\"]]", "[\"a\",5]", "{\"text\":\"a\"}",
        "{\"text\":\"\"}", "{\"text\":5}", "{\"text\":true}", "{\"text\":null}", "{\"text\":\"a\",\"bold\":true}", "{\"text\":\"a\",\"bold\":false}", "{\"text\":\"a\",\"bold\":\"true\"}", "{\"text\":\"a\",\"bold\":1}",
        "{\"text\":\"a\",\"color\":\"red\"}", "{\"text\":\"a\",\"color\":\"#12ab34\"}", "{\"text\":\"a\",\"color\":\"#12AB34\"}", "{\"text\":\"a\",\"color\":\"#1\"}", "{\"text\":\"a\",\"color\":\"nope\"}", "{\"text\":\"a\",\"color\":\"#zz\"}",
        "{\"text\":\"a\",\"color\":5}", "{\"text\":\"a\",\"extra\":[\"b\",{\"text\":\"c\",\"italic\":true}]}", "{\"text\":\"a\",\"extra\":[]}", "{\"text\":\"a\",\"extra\":\"b\"}", "{\"text\":\"a\",\"extra\":[5]}",
        "{\"translate\":\"k\"}", "{\"translate\":5}", "{\"translate\":\"k\",\"with\":[\"a\",{\"text\":\"b\"},{\"text\":\"c\",\"bold\":true},5,1.5,true,\"\",{\"translate\":\"d\"}]}", "{\"translate\":\"k\",\"with\":[5.0,-3,300,70000,5000000000,0.1,1e3,-0.0]}", "{\"translate\":\"k\",\"with\":[]}",
        "{\"translate\":\"k\",\"with\":\"a\"}", "{\"translate\":\"k\",\"with\":[null]}", "{\"translate\":\"k\",\"fallback\":\"f\"}", "{\"translate\":\"k\",\"fallback\":5}", "{\"type\":\"text\",\"text\":\"a\"}",
        "{\"type\":\"translatable\",\"translate\":\"k\"}", "{\"type\":\"nope\",\"text\":\"a\"}", "{\"type\":\"translatable\",\"text\":\"a\"}", "{\"text\":\"a\",\"translate\":\"k\"}", "{\"text\":\"a\",\"unknown\":1}",
        "{\"unknown\":\"a\"}", "{\"text\":\"a\",\"underlined\":true,\"strikethrough\":true,\"obfuscated\":true}", "{\"text\":\"a\",\"color\":\"#1000000\"}",
        "{\"text\":\"a\",\"color\":\"#-1\"}", "{\"text\":\"a\",\"color\":\"#\"}", "{\"text\":\"a\",\"color\":\"reset\"}", "{\"text\":\"a\",\"color\":\"bold\"}", "{\"text\":\"a\",\"insertion\":\"b\",\"font\":\"alt\"}",
        "{\"text\":\"a\",\"font\":\"A b\"}", "{\"text\":\"a\",\"clickEvent\":{\"action\":\"run_command\",\"value\":\"/say\"}}", "{\"text\":\"a\",\"clickEvent\":{\"action\":\"open_file\",\"value\":\"/say\"}}",
        "{\"text\":\"a\",\"clickEvent\":{\"action\":\"nope\",\"value\":\"/say\"}}", "{\"text\":\"a\",\"clickEvent\":{\"action\":\"run_command\"}}", "{\"text\":\"a\",\"clickEvent\":\"b\"}", "{\"type\":5,\"text\":\"a\"}",
        "{\"text\":\"a\",\"extra\":[{\"text\":\"b\",\"color\":\"nope\"},\"c\"]}", "[{\"text\":\"a\",\"color\":\"nope\"},\"c\"]"};

    static void run() {
        texts().forEach((name, text) -> {
            p("text json " + name, () -> Component.Serializer.toJson(text, GameProbe.registries()));
            p("text json back " + name, () -> {
                MutableComponent back = Component.Serializer.fromJson(Component.Serializer.toJson(text, GameProbe.registries()), GameProbe.registries());
                return back + " " + back.equals(text);
            });
            p("text through json " + name, () -> written(ComponentSerialization.CODEC, JsonOps.INSTANCE, text));
            p("text through nbt " + name, () -> written(ComponentSerialization.CODEC, NbtOps.INSTANCE, text));
            p("text flat " + name, () -> written(ComponentSerialization.FLAT_CODEC, NbtOps.INSTANCE, text) + " " + written(ComponentSerialization.FLAT_CODEC, JsonOps.INSTANCE, text));
            p("text back from nbt " + name, () -> {
                Tag tag = ComponentSerialization.CODEC.encodeStart(NbtOps.INSTANCE, text).getOrThrow();
                return read(ComponentSerialization.CODEC, NbtOps.INSTANCE, tag);
            });
        });
        for (int i = 0; i < JSON.length; i++) {
            String json = JSON[i];
            p("text from json " + i, () -> json + " " + String.valueOf(Component.Serializer.fromJson(json, GameProbe.registries())));
            p("text flat from " + i, () -> read(ComponentSerialization.FLAT_CODEC, NbtOps.INSTANCE, StringTag.valueOf(json)));
            JsonElement parsed;
            try {
                parsed = JsonParser.parseString(json);
            } catch (RuntimeException e) {
                continue;
            }
            p("text read " + i, () -> read(ComponentSerialization.CODEC, JsonOps.INSTANCE, parsed));
            p("text read then nbt " + i, () -> {
                DataResult<Component> r = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, parsed);
                return r.result().isEmpty() ? "nothing" : written(ComponentSerialization.CODEC, NbtOps.INSTANCE, r.result().get()) + " " + written(ComponentSerialization.CODEC, JsonOps.INSTANCE, r.result().get());
            });
        }
        tags();
        stacks();
        p("text ops", () -> {
            RegistryOps<Tag> nbt = GameProbe.registries().createSerializationContext(NbtOps.INSTANCE);
            RegistryOps<JsonElement> json = nbt.withParent(JsonOps.INSTANCE);
            return (nbt.withParent(NbtOps.INSTANCE) == nbt) + " " + json.equals(GameProbe.registries().createSerializationContext(JsonOps.INSTANCE)) + " " + (json.withParent(NbtOps.INSTANCE) == nbt) + " " + json.withParent(NbtOps.INSTANCE).equals(nbt)
                    + " " + written(ComponentSerialization.CODEC, json, texts().get("translated with"));
        });
        for (int most : new int[] {3, 4, 5}) {
            p("text flat of at most " + most, () -> read(ComponentSerialization.flatCodec(most), NbtOps.INSTANCE, StringTag.valueOf("\"ab\"")) + " " + written(ComponentSerialization.flatCodec(most), NbtOps.INSTANCE, Component.literal("abcdef")));
        }
        for (String word : new String[] {"", "a", "abc", "abcd"}) {
            p("text word " + word, () -> {
                Codec<String> some = Codec.string(1, 3);
                return some.parse(NbtOps.INSTANCE, StringTag.valueOf(word)) + " " + some.encodeStart(NbtOps.INSTANCE, word) + " " + Codec.sizeLimitedString(3).parse(JsonOps.INSTANCE, new com.google.gson.JsonPrimitive(word)) + " " + some;
            });
        }
        lore();
    }

    /** A lore's lines and how they are shown; the game's other components a stack may have, saved and read back. */
    private static void lore() {
        p("text lore", () -> {
            ItemLore lore = new ItemLore(java.util.List.of(texts().get("plain"), texts().get("red"), texts().get("not italic"), texts().get("two styled")));
            ItemStack stack = new ItemStack(Items.DIAMOND);
            stack.set(DataComponents.LORE, lore);
            CompoundTag saved = (CompoundTag) stack.save(GameProbe.registries());
            ItemStack back = ItemStack.parseOptional(GameProbe.registries(), saved);
            return lore.styledLines() + " " + saved + " " + back.get(DataComponents.LORE).equals(lore) + " " + ItemStack.isSameItemSameComponents(stack, back) + " " + lore;
        });
        p("text lore too long", () -> new ItemLore(java.util.Collections.nCopies(257, Component.literal("a"))));
        p("text lore longest", () -> new ItemLore(java.util.Collections.nCopies(256, Component.literal("a"))).styledLines().size());
        p("text lore wrong", () -> ItemStack.parseOptional(GameProbe.registries(), stack("minecraft:lore", list("\"a\"", "{\"text\":5}"))).save(GameProbe.registries()));
        CompoundTag bomb = compound("shape", "burst", "colors", new net.minecraft.nbt.IntArrayTag(new int[] {1, 2}));
        Object[][] kept = {{"minecraft:item_name", "\"b\""}, {"minecraft:rarity", "epic"}, {"minecraft:rarity", "nope"}, {"minecraft:fire_resistant", compound()}, {"minecraft:custom_data", compound("a", 1, "b", list("c", "d"), "e", compound("f", 2.5))},
            {"minecraft:enchantments", compound("levels", compound("minecraft:mending", 1))}, {"minecraft:enchantments", compound("levels", compound())}, {"minecraft:stored_enchantments", compound("levels", compound("minecraft:mending", 2))},
            {"minecraft:firework_explosion", bomb}, {"minecraft:map_id", 5}, {"minecraft:custom_model_data", 7}, {"minecraft:dyed_color", compound("rgb", 255)},
            {"minecraft:attribute_modifiers", compound("modifiers", list(compound("type", "minecraft:generic.armor", "id", "a:b", "amount", 1.0, "operation", "add_value")))}};
        for (int i = 0; i < kept.length; i++) {
            Object[] k = kept[i];
            p("stack with " + i + " " + k[0], () -> {
                ItemStack one = ItemStack.parseOptional(GameProbe.registries(), stack((String) k[0], tag(k[1]))), two = ItemStack.parseOptional(GameProbe.registries(), stack((String) k[0], tag(k[1])));
                ItemStack plain = new ItemStack(Items.DIAMOND);
                return one.save(GameProbe.registries()) + " " + ItemStack.isSameItemSameComponents(one, two) + ItemStack.isSameItemSameComponents(one, plain) + " " + one.getComponentsPatch().size() + " "
                        + (ItemStack.hashItemAndComponents(one) == ItemStack.hashItemAndComponents(two)) + " " + one.getHoverName() + " " + one.copy().save(GameProbe.registries()).equals(one.save(GameProbe.registries()));
            });
        }
        p("stack with enchantments", () -> {
            ItemStack one = ItemStack.parseOptional(GameProbe.registries(), stack("minecraft:enchantments", compound("levels", compound("minecraft:mending", 1))));
            return one.get(DataComponents.ENCHANTMENTS).isEmpty() + " " + one.get(DataComponents.ENCHANTMENTS).equals(net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
        });
    }

    private static CompoundTag stack(String component, Tag value) {
        return compound("id", "minecraft:diamond", "count", 1, "components", compound(component, value));
    }

    private static CompoundTag compound(Object... pairs) {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < pairs.length; i += 2) tag.put((String) pairs[i], tag(pairs[i + 1]));
        return tag;
    }

    private static Tag tag(Object o) {
        if (o instanceof Tag t) return t;
        if (o instanceof Integer i) return net.minecraft.nbt.IntTag.valueOf(i);
        if (o instanceof Byte b) return net.minecraft.nbt.ByteTag.valueOf(b);
        if (o instanceof Double d) return net.minecraft.nbt.DoubleTag.valueOf(d);
        return StringTag.valueOf((String) o);
    }

    private static ListTag list(Object... values) {
        ListTag list = new ListTag();
        for (Object o : values) list.add(tag(o));
        return list;
    }

    private static void tags() {
        Tag[] tags = {tag("a"), tag(5), list("a", "b"), list(), list(compound("text", "a"), compound("text", "b", "bold", (byte) 1)), compound("text", "a", "bold", (byte) 1), compound("text", "a", "bold", 0),
            compound("text", "a", "bold", "true"), compound("text", "a", "color", "gold", "extra", list("b")), compound("translate", "k", "with", list("a", "b")), compound("translate", "k", "with", list(1, 2)),
            compound("translate", "k", "with", list(1.5)), compound("translate", "k", "with", list(compound("", "a"), compound("text", "b"))), compound(), compound("text", 5)};
        for (int i = 0; i < tags.length; i++) {
            Tag tag = tags[i];
            p("text from tag " + i, () -> tag + " " + read(ComponentSerialization.CODEC, NbtOps.INSTANCE, tag));
        }
    }

    /** A stack's custom name and its item's: saved, read back, shown. */
    private static void stacks() {
        for (String name : new String[] {"plain", "red", "two styled", "translated"}) {
            p("stack named " + name, () -> {
                ItemStack stack = new ItemStack(Items.DIAMOND, 2);
                stack.set(DataComponents.CUSTOM_NAME, texts().get(name));
                Tag saved = stack.save(GameProbe.registries());
                ItemStack back = ItemStack.parseOptional(GameProbe.registries(), (CompoundTag) saved);
                return saved + " " + back + " " + back.getHoverName() + " " + ItemStack.isSameItemSameComponents(stack, back) + " " + back.getComponentsPatch() + " " + (back.hashCode() == back.hashCode());
            });
        }
        p("stack named wrong", () -> ItemStack.parseOptional(GameProbe.registries(), compound("id", "minecraft:diamond", "count", 1, "components", compound("minecraft:custom_name", "{\"text\":5}"))));
        p("stack named wrong too", () -> ItemStack.parseOptional(GameProbe.registries(), compound("id", "minecraft:diamond", "count", 1, "components", compound("minecraft:custom_name", compound("text", "a")))));
    }

    private static <T> String written(Codec<Component> codec, DynamicOps<T> ops, Component text) {
        DataResult<T> r = codec.encodeStart(ops, text);
        return r.result().isPresent() ? r.result().get().toString() : "error " + r.error().get().message();
    }

    private static <T> String read(Codec<Component> codec, DynamicOps<T> ops, T from) {
        DataResult<Component> r = codec.parse(ops, from);
        return r.result().isPresent() ? r.result().get().toString() : "error " + r.error().get().message() + (r.resultOrPartial().isPresent() ? " partial " + r.resultOrPartial().get() : "");
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
