package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.MapItemColor;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.saveddata.maps.MapId;

/** What a stack may carry besides (2026-12-29): that it doesn't wear, its colour, its model's number, what a crossbow is loaded with, a map's number; how each is saved and read, and a stack with it. In a server only. */
final class ValueKindsProbe {
    private ValueKindsProbe() {}

    static void run() {
        value("unbreakable", DataComponents.UNBREAKABLE, Unbreakable.CODEC, new Unbreakable(true), new Unbreakable(false));
        value("custom_model_data", DataComponents.CUSTOM_MODEL_DATA, CustomModelData.CODEC, CustomModelData.DEFAULT, new CustomModelData(7), new CustomModelData(-3));
        value("dyed_color", DataComponents.DYED_COLOR, DyedItemColor.CODEC, new DyedItemColor(0x123456, true), new DyedItemColor(-1, false));
        value("map_color", DataComponents.MAP_COLOR, MapItemColor.CODEC, MapItemColor.DEFAULT, new MapItemColor(5));
        value("map_id", DataComponents.MAP_ID, MapId.CODEC, new MapId(0), new MapId(41));
        value("glint", DataComponents.ENCHANTMENT_GLINT_OVERRIDE, Codec.BOOL, true, false);
        value("bottle", DataComponents.OMINOUS_BOTTLE_AMPLIFIER, net.minecraft.util.ExtraCodecs.intRange(0, 4), 0, 4, 5);
        value("base_color", DataComponents.BASE_COLOR, DyeColor.CODEC, DyeColor.LIME);
        value("intangible", DataComponents.INTANGIBLE_PROJECTILE, Codec.unit(net.minecraft.util.Unit.INSTANCE), net.minecraft.util.Unit.INSTANCE);
        value("note", DataComponents.NOTE_BLOCK_SOUND, net.minecraft.resources.ResourceLocation.CODEC, net.minecraft.resources.ResourceLocation.parse("a:b"));
        p("a map's file", () -> new MapId(12).key() + " " + new Unbreakable(true).withTooltip(false) + " " + new DyedItemColor(9, true).withTooltip(false) + " " + new DyedItemColor(9, true).equals(new DyedItemColor(9, true)) + new CustomModelData(4).hashCode());
        ItemStack arrow = new ItemStack(Items.ARROW, 3), firework = new ItemStack(Items.FIREWORK_ROCKET);
        p("loaded with", () -> {
            ChargedProjectiles one = ChargedProjectiles.of(arrow), two = ChargedProjectiles.of(List.of(arrow, firework));
            arrow.setCount(9);
            String said = one.getItems() + " " + two.getItems() + " " + one.contains(Items.ARROW) + two.contains(Items.FIREWORK_ROCKET) + one.contains(Items.STONE) + one.isEmpty() + ChargedProjectiles.EMPTY.isEmpty() + " " + one.equals(two)
                    + one.equals(ChargedProjectiles.of(new ItemStack(Items.ARROW, 3))) + one.equals(null);
            one.getItems().get(0).setCount(40);
            arrow.setCount(3);
            return said + " " + one.getItems() + " " + ChargedProjectiles.EMPTY.getItems();
        });
        p("loaded with, saved", () -> ChargedProjectiles.CODEC.encodeStart(ops(), ChargedProjectiles.of(List.of(arrow, firework))) + " " + ChargedProjectiles.CODEC.encodeStart(ops(), ChargedProjectiles.EMPTY));
        p("a crossbow loaded, saved and read", () -> {
            ItemStack bow = new ItemStack(Items.CROSSBOW);
            bow.set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.of(arrow));
            Tag saved = bow.save(registries());
            ItemStack read = ItemStack.parse(registries(), saved).orElseThrow();
            return saved + " " + read.get(DataComponents.CHARGED_PROJECTILES).getItems() + " " + ItemStack.matches(bow, read);
        });
        for (boolean shown : new boolean[] {true, false}) {
            for (TooltipFlag flag : new TooltipFlag[] {TooltipFlag.NORMAL, TooltipFlag.ADVANCED}) {
                p("their lines " + shown + flag, () -> {
                    List<Component> lines = new ArrayList<>();
                    new Unbreakable(shown).addToTooltip(Item.TooltipContext.EMPTY, lines::add, flag);
                    new DyedItemColor(0xAB12, shown).addToTooltip(Item.TooltipContext.EMPTY, lines::add, flag);
                    new DyedItemColor(-2, shown).addToTooltip(Item.TooltipContext.EMPTY, lines::add, flag);
                    return lines;
                });
            }
        }
        Item[] dyes = {Items.WHITE_DYE, Items.RED_DYE, Items.BLACK_DYE, Items.LIME_DYE, Items.BLUE_DYE, Items.PINK_DYE, Items.YELLOW_DYE, Items.CYAN_DYE};
        Random random = new Random(20);
        for (int n = 0; n < 60; n++) {
            List<DyeItem> of = new ArrayList<>();
            for (int i = random.nextInt(5); i >= 0; i--) of.add((DyeItem) dyes[random.nextInt(dyes.length)]);
            Integer before = random.nextInt(3) == 0 ? null : random.nextInt();
            boolean shown = random.nextBoolean();
            p("dyed " + n, () -> {
                ItemStack boots = new ItemStack(Items.LEATHER_BOOTS, 2);
                if (before != null) boots.set(DataComponents.DYED_COLOR, new DyedItemColor(before, shown));
                ItemStack dyed = DyedItemColor.applyDyes(boots, of);
                return dyed + " " + dyed.get(DataComponents.DYED_COLOR) + " " + DyedItemColor.getOrDefault(dyed, 5) + " " + DyedItemColor.getOrDefault(boots, 5) + " " + boots;
            });
        }
        p("dyes' own colours", () -> {
            StringBuilder all = new StringBuilder();
            for (Item dye : dyes) all.append(DyeColor.getColor(new ItemStack(dye))).append(' ');
            for (DyeColor c : DyeColor.values()) all.append(c.getTag()).append(c.getDyedTag());
            return all.append(DyeColor.getColor(new ItemStack(Items.STONE))).append(DyeItem.byColor(DyeColor.RED));
        });
        p("a stack with what no one names", () -> {
            CompoundTag tag = new CompoundTag(), components = new CompoundTag();
            tag.putString("id", "minecraft:stone");
            tag.putInt("count", 1);
            components.put("minecraft:custom_data", new CompoundTag());
            components.getCompound("minecraft:custom_data").putInt("a", 1);
            components.putInt("minecraft:custom_model_data", 3);
            tag.put("components", components);
            ItemStack read = ItemStack.parse(registries(), tag).orElseThrow();
            return read.has(DataComponents.CUSTOM_DATA) + " " + read.get(DataComponents.CUSTOM_DATA) + " " + read.get(DataComponents.CUSTOM_MODEL_DATA) + " " + read.has(DataComponents.UNBREAKABLE) + read.has(DataComponents.BEES);
        });
    }

    private static net.minecraft.core.HolderLookup.Provider registries() {
        return GameProbe.registries();
    }

    private static com.mojang.serialization.DynamicOps<Tag> ops() {
        return registries().createSerializationContext(NbtOps.INSTANCE);
    }

    @SafeVarargs
    private static <T> void value(String name, DataComponentType<T> type, Codec<T> codec, T... values) {
        for (T v : values) {
            p("value " + name + " " + v, () -> codec.encodeStart(ops(), v) + " " + v.equals(v) + " " + (v instanceof Enum<?> ? 0 : v.hashCode()));
            p("a stack with " + name + " " + v, () -> {
                ItemStack stack = new ItemStack(Items.STICK);
                stack.set(type, v);
                Tag saved = stack.save(registries());
                ItemStack read = ItemStack.parse(registries(), saved).orElseThrow();
                return saved + " " + read.get(type) + " " + ItemStack.matches(stack, read) + " " + stack.getComponentsPatch();
            });
        }
        CompoundTag empty = new CompoundTag(), full = new CompoundTag();
        full.putInt("rgb", 77);
        full.putBoolean("show_in_tooltip", false);
        for (Tag t : new Tag[] {empty, full, IntTag.valueOf(2), StringTag.valueOf("lime"), StringTag.valueOf("a b")}) p("read as " + name + " " + t, () -> codec.parse(ops(), t));
    }
}
