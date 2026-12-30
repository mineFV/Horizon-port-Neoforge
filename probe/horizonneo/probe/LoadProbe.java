package horizonneo.probe;

import com.mojang.brigadier.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

/** What mods of all kinds ask as they load: their configs made in every way there is, their creative tabs, the features a thing needs, the small tools of the game's they use then. */
final class LoadProbe {
    private LoadProbe() {}

    enum Side { LEFT, MIDDLE, RIGHT }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    private static final class Made {
        final ModConfigSpec.IntValue many;
        final ModConfigSpec.ConfigValue<List<? extends String>> names;

        Made(ModConfigSpec.Builder b) {
            b.push("part");
            many = b.comment("how many").defineInRange("many", 3, 1, 9);
            names = b.defineList("names", List.of("a", "b"), () -> "", o -> o instanceof String s && s.length() < 3);
            b.pop();
        }
    }

    /** A value made, then what it says: where it is, its default, and which of some values its spec takes. */
    private static void value(String name, Function<ModConfigSpec.Builder, ModConfigSpec.ConfigValue<?>> make) {
        p("a config's " + name, () -> {
            ModConfigSpec.Builder b = new ModConfigSpec.Builder();
            b.push("up");
            ModConfigSpec.ConfigValue<?> v = make.apply(b);
            b.pop();
            ModConfigSpec spec = b.build();
            return v.getClass().getSimpleName() + " " + v.getPath() + " " + v.getDefault() + " " + spec.isEmpty() + " " + spec.isLoaded();
        });
    }

    static void run() {
        p("a config made by its class", () -> {
            Pair<Made, ModConfigSpec> made = new ModConfigSpec.Builder().configure(Made::new);
            return made.getLeft().many.getPath() + " " + made.getLeft().names.getDefault() + " " + made.getRight().isLoaded() + " " + made.getClass().getSimpleName();
        });
        value("text", b -> b.define("a.b", "x"));
        value("text by its path", b -> b.define(List.of("a.b", "c"), "x"));
        value("text checked", b -> b.define(List.of("a"), "x", o -> o instanceof String));
        value("text given", b -> b.define("a", () -> "given", o -> o instanceof String));
        value("text given and its class", b -> b.define(List.of("a"), () -> "given", o -> o instanceof String, String.class));
        value("yes", b -> b.define(List.of("a"), true));
        value("yes given", b -> b.define("a", () -> Boolean.FALSE));
        value("number in a range", b -> b.<Integer>defineInRange("a", Integer.valueOf(5), Integer.valueOf(1), Integer.valueOf(9), Integer.class));
        value("number in a range given", b -> b.<Integer>defineInRange(List.of("a"), (Supplier<Integer>) () -> 5, Integer.valueOf(1), Integer.valueOf(9), Integer.class));
        value("int given", b -> b.defineInRange("a", () -> 5, 1, 9));
        value("long by its path", b -> b.defineInRange(List.of("a"), 5L, 1L, 9L));
        value("double given", b -> b.defineInRange("a", () -> 0.5, 0.0, 1.0));
        value("text of a list", b -> b.defineInList("a", "x", List.of("x", "y")));
        value("text of a list given", b -> b.defineInList(List.of("a"), () -> "x", List.of("x", "y")));
        value("side", b -> b.defineEnum(List.of("a"), Side.LEFT));
        value("side of some", b -> b.defineEnum("a", Side.LEFT, Side.LEFT, Side.RIGHT));
        value("side of a collection", b -> b.defineEnum("a", Side.LEFT, List.of(Side.LEFT)));
        value("side checked", b -> b.defineEnum("a", Side.LEFT, o -> true));
        value("side given", b -> b.defineEnum("a", () -> Side.RIGHT, o -> true, Side.class));
        value("list", b -> b.defineList("a", List.of(1, 2), o -> o instanceof Integer));
        value("list with another", b -> b.defineList("a", List.of(1, 2), () -> 0, o -> o instanceof Integer));
        value("list given", b -> b.defineList(List.of("a"), () -> List.of(1), o -> o instanceof Integer));
        value("empty list", b -> b.defineList("a", List.of(), () -> 0, o -> o instanceof Integer));
        value("list that may be empty", b -> b.defineListAllowEmpty("a", List.of(), () -> 0, o -> o instanceof Integer));
        value("list that may be empty, given", b -> b.defineListAllowEmpty(List.of("a"), () -> List.of(), o -> o instanceof Integer));
        value("range the wrong way", b -> b.defineInRange("a", 5, 9, 1));
        value("long range the wrong way", b -> b.defineInRange("a", 5L, 9L, 1L));
        value("double range the wrong way", b -> b.defineInRange("a", 5.0, 9.0, 1.0));
        value("default out of its range", b -> b.defineInRange("a", 50, 1, 9));
        value("other range the wrong way", b -> b.<Integer>defineInRange("a", Integer.valueOf(5), Integer.valueOf(9), Integer.valueOf(1), Integer.class));

        p("pairs", () -> {
            Pair<String, Integer> a = Pair.of("a", 1), b = Pair.of("a", 2);
            Object none = Pair.of(null, null);
            return a + " " + a.equals(Pair.of("a", 1)) + a.equals(b) + a.equals(Map.entry("a", 1)) + " " + a.compareTo(b) + b.compareTo(a) + a.compareTo(Pair.of("b", 0)) + a.compareTo(Pair.<String, Integer>of(null, 5)) + " " + a.hashCode() + " " + none + ((Object) none == (Object) Pair.of(null, null))
                    + " " + a.getKey() + a.getValue() + " " + a.toString("%s-%s") + " " + ImmutablePair.of(Map.entry("k", 2)).right + " " + ImmutablePair.nullPair().left;
        });
        p("a pair changed", () -> Pair.of("a", 1).setValue(2));
        p("two together", () -> {
            Tuple<String, Integer> t = new Tuple<>("a", 1);
            t.setA("b");
            t.setB(null);
            return t.getA() + t.getB() + t.equals(new Tuple<>("b", null));
        });
        p("the features' names", () -> new TreeSet<>(FeatureFlags.REGISTRY.getAllFlags().keySet()));
        p("all the features", () -> FeatureFlags.REGISTRY.allFlags().contains(FeatureFlags.BUNDLE) + " " + FeatureFlags.REGISTRY.isSubset(FeatureFlags.VANILLA_SET));
        p("some features' names", () -> new TreeSet<>(FeatureFlags.REGISTRY.toNames(FeatureFlags.REGISTRY.subset(FeatureFlags.BUNDLE, FeatureFlags.VANILLA))));
        p("a feature by its name", () -> FeatureFlags.REGISTRY.getFlag(ResourceLocation.withDefaultNamespace("bundle")) == FeatureFlags.BUNDLE);
        p("a feature there isn't", () -> FeatureFlags.REGISTRY.getFlag(ResourceLocation.withDefaultNamespace("nothing")));
        p("no feature", () -> FeatureFlags.REGISTRY.subset().isEmpty());
        p("the system", () -> Util.getPlatform() + " " + Util.getPlatform().telemetryName() + " " + List.of(Util.OS.values()));
        p("what shows under the mouse", () -> {
            net.minecraft.network.chat.HoverEvent text = new net.minecraft.network.chat.HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.literal("a"));
            return text + " " + text.getAction() + " " + text.getAction().getSerializedName() + text.getAction().isAllowedFromServer() + " " + text.getValue(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT) + text.getValue(net.minecraft.network.chat.HoverEvent.Action.SHOW_ITEM) + " "
                    + text.equals(new net.minecraft.network.chat.HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.literal("a"))) + text.equals(new net.minecraft.network.chat.HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.literal("b")));
        });
        p("how grave a message is", () -> {
            StringBuilder b = new StringBuilder();
            for (org.apache.logging.log4j.Level one : new org.apache.logging.log4j.Level[] {org.apache.logging.log4j.Level.OFF, org.apache.logging.log4j.Level.FATAL, org.apache.logging.log4j.Level.ERROR, org.apache.logging.log4j.Level.WARN, org.apache.logging.log4j.Level.INFO,
                    org.apache.logging.log4j.Level.DEBUG, org.apache.logging.log4j.Level.TRACE, org.apache.logging.log4j.Level.ALL}) {
                b.append(one).append(one.name()).append(one.intLevel()).append(one.compareTo(org.apache.logging.log4j.Level.WARN)).append(one.isMoreSpecificThan(org.apache.logging.log4j.Level.WARN)).append(one.isLessSpecificThan(org.apache.logging.log4j.Level.WARN))
                        .append(one.isInRange(org.apache.logging.log4j.Level.ERROR, org.apache.logging.log4j.Level.INFO)).append(' ');
            }
            return b.append(org.apache.logging.log4j.Level.toLevel("warn")).append(org.apache.logging.log4j.Level.toLevel("no")).append(org.apache.logging.log4j.Level.toLevel(null, org.apache.logging.log4j.Level.OFF)).append(org.apache.logging.log4j.Level.getLevel("info")).append(org.apache.logging.log4j.Level.valueOf(" error "));
        });
        p("a level there isn't", () -> org.apache.logging.log4j.Level.valueOf("no"));
        p("marks", () -> {
            org.apache.logging.log4j.Marker a = org.apache.logging.log4j.MarkerManager.getMarker("horizonprobe-a"), b = org.apache.logging.log4j.MarkerManager.getMarker("horizonprobe-b"), c = org.apache.logging.log4j.MarkerManager.getMarker("horizonprobe-c");
            a.addParents(b, c);
            b.addParents(c);
            return (a == org.apache.logging.log4j.MarkerManager.getMarker("horizonprobe-a")) + " " + a + " " + a.hasParents() + c.hasParents() + " " + a.getParents().length + c.getParents() + " " + a.isInstanceOf(c) + a.isInstanceOf("horizonprobe-b") + c.isInstanceOf(a) + a.equals(b) + " "
                    + a.remove(b) + a.remove(b) + a + " " + org.apache.logging.log4j.MarkerManager.exists("horizonprobe-a") + org.apache.logging.log4j.MarkerManager.exists("horizonprobe-z");
        });
        p("a function kept", () -> {
            int[] times = {0};
            java.util.function.BiFunction<String, Integer, String> f = Util.memoize((a, b) -> a + b + times[0]++);
            return f.apply("a", 1) + f.apply("a", 1) + f.apply("a", 2) + f.apply("b", 1) + f.apply("a", 2);
        });
        p("copies", () -> Util.copyAndAdd(List.of(1, 2), 3) + " " + Util.copyAndPut(new java.util.LinkedHashMap<>(Map.of("a", 1)), "a", 2) + " " + Util.copyAndPut(Map.of("a", 1), "b", 2) + " " + Map.of("x", 1).entrySet().stream().collect(Util.toMap()));
        p("a copy changed", () -> Util.copyAndAdd(new ArrayList<>(List.of(1)), 2).add(3));
        for (String text : new String[] {"abc", "a\ud83d\ude00b", "\ud83d\ude00\ud83d\ude00", "", "a\ud83d"}) {
            p("steps in " + text.length() + " " + (text.isEmpty() ? "" : text.charAt(0)), () -> {
                StringBuilder b = new StringBuilder();
                for (int at = 0; at <= text.length(); at++) for (int by = -3; by <= 3; by++) b.append(Util.offsetByCodepoints(text, at, by)).append(',');
                return b;
            });
        }
        p("an id's path changed", () -> ResourceLocation.parse("a:b/c").withPath(s -> "x/" + s + "_y"));
        p("an id's path changed wrongly", () -> ResourceLocation.parse("a:b/c").withPath(s -> "X"));
        for (String typed : new String[] {"a:b c", "stone", "A:b", "a:b:c d", "", "a:B", "x/y.z-1_ "}) {
            p("an id read in " + typed, () -> {
                StringReader r = new StringReader(typed);
                try {
                    return ResourceLocation.read(r) + " " + r.getCursor();
                } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                    return e.getMessage() + " " + r.getCursor() + " " + e.getCursor();
                }
            });
        }
    }

    private static final CreativeModeTab.ItemDisplayParameters HERE = new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, false, null);

    private static String told(CreativeModeTab tab) {
        return tab.getDisplayName().getString() + " " + tab.getIconItem() + " " + tab.getBackgroundTexture() + " " + tab.showTitle() + tab.canScroll() + tab.isAlignedRight() + tab.hasSearchBar() + tab.hasAnyItems() + tab.shouldDisplay() + " " + tab.row() + tab.column() + " " + tab.getType()
                + " " + List.copyOf(tab.getDisplayItems()) + List.copyOf(tab.getSearchTabDisplayItems()) + " " + tab.getSearchBarWidth() + " " + tab.getTabsImage() + " " + tab.getLabelColor() + " " + tab.getSlotColor() + " " + tab.getScrollerSprite() + " " + tab.tabsBefore + tab.tabsAfter;
    }

    /** What needs the game's registries. */
    static void things() {
        p("a tab as it comes", () -> told(CreativeModeTab.builder().build()));
        p("a tab said whole", () -> told(CreativeModeTab.builder(CreativeModeTab.Row.BOTTOM, 3).title(Component.literal("Mine")).icon(() -> new ItemStack(Items.DIAMOND)).alignedRight().hideTitle().noScrollBar().withSearchBar(50).withLabelColor(1).withSlotColor(2)
                .withTabsBefore(ResourceLocation.parse("a:b")).withTabsAfter(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.parse("a:c"))).withTabsBefore(ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.parse("a:d"))).build()));
        p("a tab's pictures", () -> told(CreativeModeTab.builder().withSearchBar().backgroundTexture(ResourceLocation.parse("a:b.png")).withTabsImage(ResourceLocation.parse("a:t.png")).withScrollBarSpriteLocation(ResourceLocation.parse("a:s")).build()));
        p("a tab no one registered, filled", () -> {
            CreativeModeTab tab = CreativeModeTab.builder().displayItems((of, to) -> to.accept(Items.STONE)).build();
            try {
                tab.buildContents(HERE);
                return tab.getDisplayItems();
            } catch (IllegalStateException e) {
                return e.getMessage().replaceAll("@.*", "");
            }
        });
        p("a tab's kinds and rows", () -> List.of(CreativeModeTab.Type.values()) + " " + List.of(CreativeModeTab.Row.values()) + " " + CreativeModeTab.createTextureLocation("x"));
        p("other parameters", () -> HERE.needsUpdate(FeatureFlags.DEFAULT_FLAGS, false, null) + " " + HERE.needsUpdate(FeatureFlags.DEFAULT_FLAGS, true, null) + " " + HERE.needsUpdate(FeatureFlagSet.of(), false, null));
        p("what things need", () -> {
            List<Object> out = new ArrayList<>();
            for (Item item : new Item[] {Items.STONE, Items.BUNDLE, Items.PIG_SPAWN_EGG, Items.DIAMOND, Items.AIR}) out.add(item + " " + FeatureFlags.REGISTRY.toNames(item.requiredFeatures()) + item.isEnabled(FeatureFlags.DEFAULT_FLAGS) + item.isEnabled(FeatureFlagSet.of()));
            out.add(FeatureFlags.REGISTRY.toNames(net.minecraft.world.level.block.Blocks.STONE.requiredFeatures()));
            out.add(FeatureFlags.REGISTRY.toNames(net.minecraft.world.entity.EntityType.PIG.requiredFeatures()));
            out.add(FeatureFlags.REGISTRY.toNames(net.minecraft.world.effect.MobEffects.LUCK.value().requiredFeatures()));
            out.add(FeatureFlags.REGISTRY.toNames(net.minecraft.world.item.alchemy.Potions.LUCK.value().requiredFeatures()));
            return out;
        });
        p("things that ask for one", () -> FeatureFlags.REGISTRY.toNames(new net.minecraft.world.item.alchemy.Potion().requiredFeatures(FeatureFlags.BUNDLE).requiredFeatures()));
        Registry<net.minecraft.world.effect.MobEffect> effects = BuiltInRegistries.MOB_EFFECT;
        p("effects by number", () -> effects.getHolder(3).map(Holder::getRegisteredName) + " " + effects.getHolder(-1) + " " + effects.getHolder(4000) + " " + effects.getAny().map(Holder::getRegisteredName) + " " + effects.getIdOrThrow(effects.byIdOrThrow(5)) + " " + effects.asHolderIdMap().getId(effects.getHolder(7).get())
                + " " + effects.asHolderIdMap().byId(2).getRegisteredName() + " " + effects.asHolderIdMap().byId(4000) + " " + effects.asHolderIdMap().size());
        p("an effect by a number there isn't", () -> effects.byIdOrThrow(4000));
        p("effects by chance", () -> {
            RandomSource random = RandomSource.create(5);
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 12; i++) b.append(effects.getRandom(random).get().getRegisteredName()).append(' ');
            return b;
        });
    }
}
