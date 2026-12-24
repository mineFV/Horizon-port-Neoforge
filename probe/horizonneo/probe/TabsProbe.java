package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The creative inventory's tabs a mod adds to: their keys, and where what it is given of a tab puts a stack or an item. */
final class TabsProbe {
    private TabsProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    private static Object given(Consumer<CreativeModeTab.Output> what) {
        List<String> all = new ArrayList<>();
        what.accept((stack, visibility) -> all.add(stack.getCount() + " " + stack.getItem() + " " + visibility));
        return all;
    }

    /** NeoForge opens them to mods as it loads the game (its access transformer): not to a compiler. */
    private static Object key(String name) {
        try {
            java.lang.reflect.Field field = CreativeModeTabs.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(null);
        } catch (ReflectiveOperationException e) {
            return e;
        }
    }

    static void run() {
        for (String name : new String[] {"BUILDING_BLOCKS", "COMBAT", "FOOD_AND_DRINKS", "FUNCTIONAL_BLOCKS", "INGREDIENTS", "NATURAL_BLOCKS", "REDSTONE_BLOCKS", "TOOLS_AND_UTILITIES"}) {
            p("tab " + name, () -> key(name));
        }
        p("tab visibilities", () -> List.of(CreativeModeTab.TabVisibility.values()));
        ItemStack three = new ItemStack(Items.STONE, 3), one = new ItemStack(Items.BUCKET);
        p("tab stack", () -> given(o -> o.accept(three)));
        p("tab stack there", () -> given(o -> o.accept(three, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY)));
        p("tab item", () -> given(o -> o.accept(Items.STONE)));
        p("tab item there", () -> given(o -> o.accept(Items.STONE, CreativeModeTab.TabVisibility.PARENT_TAB_ONLY)));
        p("tab stacks", () -> given(o -> o.acceptAll(List.of(three, one))));
        p("tab stacks there", () -> given(o -> o.acceptAll(List.of(one, three), CreativeModeTab.TabVisibility.PARENT_TAB_ONLY)));
        p("tab parameters", () -> {
            CreativeModeTab.ItemDisplayParameters of = new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, true, null);
            return of.hasPermissions() + " " + (of.enabledFeatures() == FeatureFlags.DEFAULT_FLAGS) + " " + of.holders() + " "
                    + of.equals(new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, true, null)) + of.equals(new CreativeModeTab.ItemDisplayParameters(FeatureFlags.DEFAULT_FLAGS, false, null));
        });
    }
}
