package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.TreeSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Each of the game's own items and blocks: all that it is (its classes and interfaces, the game's), what a mod's `instanceof` tells (2026-12-29). In a server only. */
final class OwnKindProbe {
    private OwnKindProbe() {}

    static void run() {
        all(Items.class, Item.class);
        all(Blocks.class, Block.class);
        p("what the game's own say of themselves", () -> {
            StringBuilder all = new StringBuilder();
            for (Field f : fields(Items.class)) {
                Object o = value(f);
                if (o instanceof net.minecraft.world.item.TieredItem t) all.append(f.getName()).append(' ').append(t.getTier()).append(t.getEnchantmentValue()).append(' ');
                if (o instanceof net.minecraft.world.item.ArmorItem a) all.append(f.getName()).append(' ').append(a.getType()).append(a.getMaterial().unwrapKey()).append(a.getEquipmentSlot()).append(' ');
                if (o instanceof net.minecraft.world.item.DyeItem d) all.append(f.getName()).append(' ').append(d.getDyeColor()).append(' ');
            }
            for (Field f : fields(Blocks.class)) {
                Object o = value(f);
                if (o instanceof net.minecraft.world.level.block.BedBlock b) all.append(f.getName()).append(' ').append(b.getColor()).append(' ');
                if (o instanceof net.minecraft.world.level.block.StainedGlassPaneBlock b) all.append(f.getName()).append(' ').append(b.getColor()).append(' ');
                if (o instanceof net.minecraft.world.level.block.DoorBlock b) all.append(f.getName()).append(' ').append(b.type().name()).append(' ');
                if (o instanceof net.minecraft.world.level.block.SignBlock b) all.append(f.getName()).append(' ').append(b.type().name()).append(' ');
                if (o instanceof net.minecraft.world.level.block.LiquidBlock b) all.append(f.getName()).append(' ').append(net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(b.fluid)).append(' ');
                if (o instanceof net.minecraft.world.level.block.FlowerPotBlock b) all.append(f.getName()).append(' ').append(b.getPotted()).append(' ');
                if (o instanceof net.minecraft.world.level.block.WeatheringCopperFullBlock b) all.append(f.getName()).append(' ').append(b.getAge()).append(' ');
            }
            return all;
        });
    }

    private static Field[] fields(Class<?> of) {
        Field[] all = of.getFields();
        java.util.Arrays.sort(all, java.util.Comparator.comparing(Field::getName));
        return all;
    }

    private static Object value(Field f) {
        try {
            return Modifier.isStatic(f.getModifiers()) ? f.get(null) : null;
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void all(Class<?> of, Class<?> type) {
        for (Field f : fields(of)) {
            if (!type.isAssignableFrom(f.getType())) continue;
            p("all that " + of.getSimpleName() + "." + f.getName() + " is", () -> {
                TreeSet<String> names = new TreeSet<>();
                add(value(f).getClass(), names);
                return names;
            });
        }
    }

    /** One without a name of its own is what it is made on. */
    private static void add(Class<?> c, TreeSet<String> names) {
        if (c == null || c == Object.class) return;
        String name = c.getSimpleName();
        // Not this tool's own classes, nor which items are a block's, which `dump` says and the probe isn't given.
        if (!name.isEmpty() && !name.equals("BlockItem") && !c.getName().contains("Horizon") && c.getName().startsWith("net.")) names.add(name);
        add(c.getSuperclass(), names);
        for (Class<?> i : c.getInterfaces()) add(i, names);
    }
}
