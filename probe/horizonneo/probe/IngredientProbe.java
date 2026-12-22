package horizonneo.probe;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.crafting.CompoundIngredient;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.common.crafting.DifferenceIngredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IntersectionIngredient;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.CompoundFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.DifferenceFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.IntersectionFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SingleFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.TagFluidIngredient;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Ingredients, items' and fluids', the game's and NeoForge's kinds, alone and with a count or an amount: how each is
 * made, what it takes and lists, its equality, and what their codecs read and write (a recipe's file, as JSON; and NBT).
 * As GameProbe observes the rest; in a server only (the probe's own tag, "horizonprobe:woods", TagProbe's).
 */
final class IngredientProbe {
    private IngredientProbe() {}

    static final TagKey<Item> WOODS = RegistryCodecProbe.tag("horizonprobe:woods"), NONE = RegistryCodecProbe.tag("horizonprobe:none");
    static final TagKey<Fluid> WATERS = FluidTags.WATER, NO_FLUID = TagKey.create(Registries.FLUID, ResourceLocation.parse("nope:x"));

    static Item item(String id) {
        return RegistryCodecProbe.item(id);
    }

    static String shown(DataResult<?> r) {
        return ExtraCodecProbe.shown(r);
    }

    static String text(Object o) {
        return ExtraCodecProbe.masked(o);
    }

    static ItemStack stack(Item item, int count, Integer max) {
        ItemStack s = new ItemStack(item, count);
        if (max != null) s.set(DataComponents.MAX_STACK_SIZE, max);
        return s;
    }

    static ItemStack named(Item item, Component name) {
        ItemStack s = new ItemStack(item);
        s.set(DataComponents.CUSTOM_NAME, name);
        return s;
    }

    static void run() {
        DynamicOps<JsonElement> json = GameProbe.registries().createSerializationContext(JsonOps.INSTANCE);
        DynamicOps<Tag> nbt = GameProbe.registries().createSerializationContext(NbtOps.INSTANCE);
        items(json);
        fluids(json);
        read(json, nbt);
        readFluids(json, nbt);
        p("ingredient types", () -> {
            StringBuilder b = new StringBuilder();
            for (String t : List.of("compound", "difference", "intersection", "components")) b.append(text(NeoForgeRegistries.INGREDIENT_TYPES.get(ResourceLocation.parse("neoforge:" + t)).codec())).append(" | ");
            for (String t : List.of("single", "tag", "compound", "difference", "intersection", "components")) b.append(text(NeoForgeRegistries.FLUID_INGREDIENT_TYPES.get(ResourceLocation.parse("neoforge:" + t)).codec())).append(" | ");
            return b;
        });
        p("ingredient codec texts", () -> text(Ingredient.MAP_CODEC_NONEMPTY) + " | " + text(Ingredient.CODEC) + " | " + text(Ingredient.CODEC_NONEMPTY) + " | " + text(Ingredient.LIST_CODEC) + " | " + text(Ingredient.LIST_CODEC_NONEMPTY)
                + " | " + text(Ingredient.Value.MAP_CODEC) + " | " + text(SizedIngredient.FLAT_CODEC) + " | " + text(SizedIngredient.NESTED_CODEC));
        p("fluid ingredient codec texts", () -> text(FluidIngredient.MAP_CODEC_NONEMPTY) + " | " + text(FluidIngredient.CODEC) + " | " + text(FluidIngredient.CODEC_NON_EMPTY) + " | " + text(FluidIngredient.LIST_CODEC)
                + " | " + text(FluidIngredient.LIST_CODEC_NON_EMPTY) + " | " + text(SizedFluidIngredient.FLAT_CODEC) + " | " + text(SizedFluidIngredient.NESTED_CODEC));
    }

    static String answers(Ingredient i) {
        if (i == null) return "null";
        StringBuilder s = new StringBuilder();
        s.append(i.isEmpty() ? "empty " : "").append(i.hasNoItems() ? "no items " : "").append(i.isSimple() ? "simple " : "").append(i.isCustom() ? "custom " : "").append(i == Ingredient.EMPTY ? "EMPTY " : "");
        s.append("values ");
        try {
            s.append(Arrays.toString(i.getValues()));
        } catch (IllegalStateException e) {
            s.append(e.getMessage());
        }
        s.append(' ').append(text(i.getCustomIngredient())).append(" items ").append(stacks(Stream.of(i.getItems()))).append(i.getItems() == i.getItems() ? "" : " new").append(" takes ");
        for (ItemStack t : tried()) s.append(i.test(t) ? 1 : 0);
        return s.toString();
    }

    static String stacks(Stream<ItemStack> stacks) {
        return stacks.map(t -> t + "" + t.getComponentsPatch()).toList().toString();
    }

    static List<ItemStack> tried() {
        return Arrays.asList(null, ItemStack.EMPTY, new ItemStack(Items.STONE), new ItemStack(Items.STONE, 5), stack(Items.STONE, 5, 7), stack(Items.STONE, 1, 8), named(Items.STONE, Component.literal("x")),
                new ItemStack(item("minecraft:dirt")), new ItemStack(item("minecraft:oak_log")), new ItemStack(item("minecraft:oak_wood")), new ItemStack(item("minecraft:oak_planks")), new ItemStack(item("minecraft:barrier")),
                named(item("minecraft:barrier"), Component.literal("Empty Tag: mine")), new ItemStack(Items.STONE, 0));
    }

    static void items(DynamicOps<JsonElement> json) {
        Item dirt = item("minecraft:dirt"), log = item("minecraft:oak_log"), barrier = item("minecraft:barrier");
        ItemStack five = new ItemStack(Items.STONE, 5), seven = stack(Items.STONE, 1, 7), custom = named(Items.STONE, Component.literal("x"));
        Map<String, Supplier<Ingredient>> all = new LinkedHashMap<>();
        all.put("of()", Ingredient::of);
        all.put("of(no items)", () -> Ingredient.of(new ItemLike[0]));
        all.put("of(stone)", () -> Ingredient.of(Items.STONE));
        all.put("of(stone, dirt)", () -> Ingredient.of(Items.STONE, dirt));
        all.put("of(stone, stone)", () -> Ingredient.of(Items.STONE, Items.STONE));
        all.put("of(air)", () -> Ingredient.of(Items.AIR));
        all.put("of(air, stone)", () -> Ingredient.of(Items.AIR, Items.STONE));
        all.put("of(no stacks)", () -> Ingredient.of(new ItemStack[0]));
        all.put("of(five)", () -> Ingredient.of(five));
        all.put("of(five, dirt, seven)", () -> Ingredient.of(five, new ItemStack(dirt), seven));
        all.put("of(five, five)", () -> Ingredient.of(five, five));
        all.put("of(EMPTY)", () -> Ingredient.of(ItemStack.EMPTY));
        all.put("of(EMPTY, five)", () -> Ingredient.of(ItemStack.EMPTY, five));
        all.put("of(stream)", () -> Ingredient.of(Stream.of(five, ItemStack.EMPTY, seven)));
        all.put("of(tag)", () -> Ingredient.of(WOODS));
        all.put("of(no tag)", () -> Ingredient.of(NONE));
        all.put("values none", () -> Ingredient.fromValues(Stream.empty()));
        all.put("values", () -> Ingredient.fromValues(Stream.of(new Ingredient.TagValue(WOODS), new Ingredient.ItemValue(five))));
        all.put("values twice", () -> Ingredient.fromValues(Stream.of(new Ingredient.TagValue(WOODS), new Ingredient.ItemValue(new ItemStack(log)))));
        all.put("values empty item", () -> Ingredient.fromValues(Stream.of(new Ingredient.ItemValue(ItemStack.EMPTY))));
        all.put("barrier", () -> Ingredient.of(barrier));
        all.put("barrier named", () -> Ingredient.of(named(barrier, Component.literal("Empty Tag: mine"))));
        all.put("barrier otherwise named", () -> Ingredient.of(named(barrier, Component.literal("Empty"))));
        all.put("barrier translated", () -> Ingredient.of(named(barrier, Component.translatable("Empty Tag: mine"))));
        all.put("barriers", () -> Ingredient.of(named(barrier, Component.literal("Empty Tag: mine")), new ItemStack(barrier)));
        all.put("custom null", () -> new Ingredient((ICustomIngredient) null));
        all.put("compound none", () -> CompoundIngredient.of());
        all.put("compound one", () -> CompoundIngredient.of(Ingredient.of(five)));
        all.put("compound two", () -> CompoundIngredient.of(Ingredient.of(five), Ingredient.of(WOODS)));
        all.put("compound empties", () -> CompoundIngredient.of(Ingredient.EMPTY, Ingredient.EMPTY));
        all.put("compound alike", () -> CompoundIngredient.of(Ingredient.of(five), Ingredient.of(seven), Ingredient.of(Items.STONE)));
        all.put("compound of components", () -> CompoundIngredient.of(Ingredient.of(five), DataComponentIngredient.of(true, seven)));
        all.put("compound no tag", () -> CompoundIngredient.of(Ingredient.of(NONE), Ingredient.of(NONE)));
        all.put("compound new none", () -> new CompoundIngredient(List.of()).toVanilla());
        all.put("compound new one", () -> new CompoundIngredient(List.of(Ingredient.of(five))).toVanilla());
        all.put("difference", () -> DifferenceIngredient.of(Ingredient.of(WOODS), Ingredient.of(log)));
        all.put("difference of stacks", () -> DifferenceIngredient.of(Ingredient.of(five, new ItemStack(dirt)), Ingredient.of(dirt)));
        all.put("difference of components", () -> DifferenceIngredient.of(Ingredient.of(five, seven), DataComponentIngredient.of(true, seven)));
        all.put("difference of nothing", () -> DifferenceIngredient.of(Ingredient.EMPTY, Ingredient.EMPTY));
        all.put("intersection none", () -> IntersectionIngredient.of());
        all.put("intersection one", () -> IntersectionIngredient.of(Ingredient.of(five)));
        all.put("intersection", () -> IntersectionIngredient.of(Ingredient.of(WOODS), Ingredient.of(log)));
        all.put("intersection alike", () -> IntersectionIngredient.of(Ingredient.of(five), Ingredient.of(seven)));
        all.put("intersection of components", () -> IntersectionIngredient.of(Ingredient.of(five), DataComponentIngredient.of(false, DataComponents.MAX_STACK_SIZE, 7, Items.STONE)));
        all.put("intersection of nothing", () -> IntersectionIngredient.of(Ingredient.of(five), Ingredient.of(dirt)));
        all.put("components", () -> DataComponentIngredient.of(false, seven));
        all.put("components five", () -> DataComponentIngredient.of(false, five));
        all.put("components strict", () -> DataComponentIngredient.of(true, custom));
        all.put("components strict type", () -> DataComponentIngredient.of(true, DataComponents.MAX_STACK_SIZE, 7, Items.STONE, dirt));
        all.put("components type", () -> DataComponentIngredient.of(false, () -> DataComponents.MAX_STACK_SIZE, 7, Items.STONE, dirt));
        all.put("components map", () -> DataComponentIngredient.of(false, DataComponentMap.builder().set(DataComponents.MAX_STACK_SIZE, 7).build(), Items.STONE));
        all.put("components none listed", () -> DataComponentIngredient.of(false, DataComponentMap.EMPTY, Items.STONE));
        all.put("components none strict", () -> DataComponentIngredient.of(true, DataComponentMap.EMPTY, Items.STONE));
        all.put("components EMPTY", () -> DataComponentIngredient.of(true, ItemStack.EMPTY));
        all.put("components twice", () -> DataComponentIngredient.of(true, DataComponents.MAX_STACK_SIZE, 7, Items.STONE, Items.STONE));
        all.put("components tag", () -> DataComponentIngredient.of(false, DataComponentPredicate.EMPTY, BuiltInRegistries.ITEM.getOrCreateTag(WOODS)));
        all.put("components holders", () -> DataComponentIngredient.of(false, DataComponentPredicate.EMPTY, HolderSet.direct(Items.STONE.builtInRegistryHolder(), dirt.builtInRegistryHolder())));
        // Written, but for those with several components: their order is that of the types' identities.
        List<String> several = List.of("components", "components five", "components strict", "compound of components", "difference of components");
        Map<String, Ingredient> made = new LinkedHashMap<>();
        all.forEach((name, make) -> {
            String k = "ingredient " + name;
            p(k, () -> answers(make.get()));
            Ingredient i;
            try {
                i = make.get();
            } catch (RuntimeException e) {
                return;
            }
            made.put(name, i);
            if (!several.contains(name)) {
                p(k + " written", () -> shown(Ingredient.CODEC.encodeStart(json, i)));
                p(k + " written not empty", () -> shown(Ingredient.CODEC_NONEMPTY.encodeStart(json, i)));
                p(k + " written as a map", () -> shown(Ingredient.MAP_CODEC_NONEMPTY.codec().encodeStart(json, i)));
                p(k + " written sized", () -> shown(SizedIngredient.FLAT_CODEC.encodeStart(json, new SizedIngredient(i, 3))) + " " + shown(SizedIngredient.NESTED_CODEC.encodeStart(json, new SizedIngredient(i, 1))));
            }
            p(k + " again", () -> i.equals(make.get()) + " " + (i.hashCode() == make.get().hashCode()) + " same " + (i == make.get()) + " " + text(i) + " hash "
                    + (i.isCustom() ? i.hashCode() == i.getCustomIngredient().hashCode() : i.hashCode() == Arrays.hashCode(i.getValues())));
            p(k + " equals", () -> {
                StringBuilder b = new StringBuilder();
                for (Ingredient o : made.values()) b.append(i.equals(o) ? 1 : 0);
                return b;
            });
            p(k + " custom", () -> i.getCustomIngredient() == null ? "none" : stacks(i.getCustomIngredient().getItems()) + " " + (i.getCustomIngredient() == i.getCustomIngredient()) + " " + i.getCustomIngredient().toVanilla().equals(i)
                    + " " + (i.getCustomIngredient().toVanilla() == i) + " " + new Ingredient(i.getCustomIngredient()).equals(i) + " " + i.getCustomIngredient().isSimple() + " " + NeoForgeRegistries.INGREDIENT_TYPES.getKey(i.getCustomIngredient().getType()));
        });
        p("ingredient given stacks", () -> (Ingredient.of(five).getItems()[0] == five) + " " + (((Ingredient.ItemValue) Ingredient.of(five).getValues()[0]).item() == five) + " " + Ingredient.of(five).getValues()[0].getItems().getClass().getSimpleName()
                + " " + Ingredient.of(WOODS).getValues()[0].getItems().getClass().getSimpleName() + " " + (Ingredient.of(five).getItems() == Ingredient.of(five).getItems()));
        Ingredient.ItemValue value = new Ingredient.ItemValue(five);
        p("ingredient item value", () -> value + " " + value.equals(new Ingredient.ItemValue(new ItemStack(Items.STONE, 5))) + " " + value.equals(new Ingredient.ItemValue(new ItemStack(Items.STONE))) + " "
                + new Ingredient.ItemValue(seven).equals(new Ingredient.ItemValue(new ItemStack(Items.STONE))) + " " + value.equals(new Ingredient.TagValue(WOODS)) + " " + value.equals(null)
                + " " + (value.hashCode() == new Ingredient.ItemValue(five.copy()).hashCode()) + " " + (value.hashCode() - Items.STONE.hashCode() * 31));
        p("ingredient tag value", () -> new Ingredient.TagValue(WOODS) + " " + new Ingredient.TagValue(WOODS).equals(new Ingredient.TagValue(RegistryCodecProbe.tag("horizonprobe:woods"))) + " " + new Ingredient.TagValue(WOODS).equals(new Ingredient.TagValue(NONE))
                + " " + (new Ingredient.TagValue(WOODS).hashCode() == WOODS.hashCode()) + " " + stacks(new Ingredient.TagValue(NONE).getItems().stream()) + " " + new Ingredient.TagValue(WOODS).equals(value));
        p("ingredient values changed", () -> {
            Ingredient i = Ingredient.of(five);
            i.getValues()[0] = new Ingredient.ItemValue(new ItemStack(dirt));
            return answers(i) + " " + (i.getValues() == i.getValues());
        });
        p("ingredient children given", () -> {
            List<Ingredient> list = new ArrayList<>(List.of(Ingredient.of(five)));
            CompoundIngredient c = new CompoundIngredient(list);
            list.add(Ingredient.of(dirt));
            return c.children().size() + " " + (c.children() == list) + " " + ((CompoundIngredient) CompoundIngredient.of(Ingredient.of(five), Ingredient.of(dirt)).getCustomIngredient()).children().getClass().getSimpleName();
        });
        for (int c : new int[] {1, 5, 6, 0, -1}) {
            p("ingredient sized " + c, () -> {
                SizedIngredient s = new SizedIngredient(Ingredient.of(five), c);
                return text(s) + " " + s.count() + " " + stacks(Stream.of(s.getItems())) + " " + s.test(five) + s.test(new ItemStack(Items.STONE)) + s.test(ItemStack.EMPTY) + s.test(new ItemStack(dirt, 64));
            });
        }
        p("ingredient sized null", () -> text(new SizedIngredient(null, 1)));
        p("ingredient sized equal", () -> new SizedIngredient(Ingredient.of(five), 2).equals(new SizedIngredient(Ingredient.of(five), 2)) + " " + new SizedIngredient(Ingredient.of(five), 2).equals(new SizedIngredient(Ingredient.of(five), 3))
                + " " + new SizedIngredient(Ingredient.of(five), 2).equals(null) + " " + (new SizedIngredient(Ingredient.of(five), 2).hashCode() == Objects.hash(Ingredient.of(five), 2))
                + " " + SizedIngredient.of(Items.STONE, 4).equals(new SizedIngredient(Ingredient.of(Items.STONE), 4)) + " " + SizedIngredient.of(WOODS, 4).equals(new SizedIngredient(Ingredient.of(WOODS), 4)));
        p("ingredient sized empty", () -> stacks(Stream.of(new SizedIngredient(Ingredient.EMPTY, 1).getItems())) + " " + new SizedIngredient(Ingredient.EMPTY, 1).test(ItemStack.EMPTY));
        p("ingredient sized no tag", () -> stacks(Stream.of(SizedIngredient.of(NONE, 4).getItems())));
        p("ingredient sized same", () -> {
            SizedIngredient s = SizedIngredient.of(WOODS, 4);
            return (s.getItems() == s.getItems()) + " " + (s.getItems()[0] == s.ingredient().getItems()[0]) + " " + (s.ingredient().getItems()[0].getCount());
        });
    }

    static String answers(FluidIngredient i) {
        if (i == null) return "null";
        StringBuilder s = new StringBuilder(i.getClass().getSimpleName()).append(' ');
        s.append(i.isEmpty() ? "empty " : "").append(i.hasNoFluids() ? "no fluids " : "").append(i.isSimple() ? "simple " : "").append(i == FluidIngredient.empty() ? "EMPTY " : "").append(text(i));
        s.append(" stacks ").append(fluidStacks(i.getStacks())).append(i.getStacks() == i.getStacks() ? "" : " new").append(" takes ");
        for (FluidStack t : triedFluids()) s.append(i.test(t) ? 1 : 0);
        return s.toString();
    }

    static String fluidStacks(FluidStack[] stacks) {
        return Stream.of(stacks).map(t -> t + "" + t.getComponentsPatch()).toList().toString();
    }

    static String made(Stream<FluidStack> stacks) {
        return fluidStacks(stacks.toArray(FluidStack[]::new));
    }

    static FluidStack marked(int amount, int max) {
        FluidStack s = new FluidStack(Fluids.WATER, amount);
        s.set(DataComponents.MAX_STACK_SIZE, max);
        return s;
    }

    static List<FluidStack> triedFluids() {
        return List.of(FluidStack.EMPTY, new FluidStack(Fluids.WATER, 1), new FluidStack(Fluids.WATER, 6000), marked(9, 7), marked(9, 8), new FluidStack(Fluids.FLOWING_WATER, 5), new FluidStack(Fluids.LAVA, 5), new FluidStack(Fluids.WATER, 0));
    }

    static void fluids(DynamicOps<JsonElement> json) {
        FluidStack water = new FluidStack(Fluids.WATER, 5), hot = new FluidStack(Fluids.LAVA, 7), marked = marked(9, 7);
        Map<String, Supplier<FluidIngredient>> all = new LinkedHashMap<>();
        all.put("empty()", FluidIngredient::empty);
        all.put("of()", FluidIngredient::of);
        all.put("of(no fluids)", () -> FluidIngredient.of(new Fluid[0]));
        all.put("of(water)", () -> FluidIngredient.of(Fluids.WATER));
        all.put("of(water, lava)", () -> FluidIngredient.of(Fluids.WATER, Fluids.LAVA));
        all.put("of(water, water)", () -> FluidIngredient.of(Fluids.WATER, Fluids.WATER));
        all.put("of(empty)", () -> FluidIngredient.of(Fluids.EMPTY));
        all.put("of(empty, water)", () -> FluidIngredient.of(Fluids.EMPTY, Fluids.WATER));
        all.put("of(no stacks)", () -> FluidIngredient.of(new FluidStack[0]));
        all.put("of(stack)", () -> FluidIngredient.of(water));
        all.put("of(stacks)", () -> FluidIngredient.of(water, hot, marked));
        all.put("of(EMPTY)", () -> FluidIngredient.of(FluidStack.EMPTY));
        all.put("single(stack)", () -> FluidIngredient.single(marked));
        all.put("single(EMPTY)", () -> FluidIngredient.single(FluidStack.EMPTY));
        all.put("single(holder)", () -> FluidIngredient.single(BuiltInRegistries.FLUID.wrapAsHolder(Fluids.LAVA)));
        all.put("tag", () -> FluidIngredient.tag(WATERS));
        all.put("no tag", () -> FluidIngredient.tag(NO_FLUID));
        all.put("compound none", () -> CompoundFluidIngredient.of());
        all.put("compound one", () -> CompoundFluidIngredient.of(FluidIngredient.of(Fluids.WATER)));
        all.put("compound two", () -> CompoundFluidIngredient.of(FluidIngredient.of(Fluids.WATER), FluidIngredient.tag(WATERS)));
        all.put("compound of no stream", () -> CompoundFluidIngredient.of(Stream.empty()));
        all.put("compound stream", () -> CompoundFluidIngredient.of(Stream.of(FluidIngredient.of(Fluids.WATER), FluidIngredient.of(Fluids.LAVA))));
        all.put("compound empties", () -> CompoundFluidIngredient.of(List.of(FluidIngredient.empty(), FluidIngredient.empty())));
        all.put("compound new none", () -> new CompoundFluidIngredient(List.of()));
        all.put("compound new one", () -> new CompoundFluidIngredient(List.of(FluidIngredient.of(Fluids.WATER))));
        all.put("compound of components", () -> CompoundFluidIngredient.of(FluidIngredient.of(Fluids.LAVA), DataComponentFluidIngredient.of(true, marked)));
        all.put("difference", () -> DifferenceFluidIngredient.of(FluidIngredient.tag(WATERS), FluidIngredient.of(Fluids.WATER)));
        all.put("difference of components", () -> DifferenceFluidIngredient.of(FluidIngredient.tag(WATERS), DataComponentFluidIngredient.of(false, marked)));
        all.put("difference of twice", () -> DifferenceFluidIngredient.of(new CompoundFluidIngredient(List.of(FluidIngredient.of(Fluids.WATER), FluidIngredient.of(Fluids.WATER))), FluidIngredient.of(Fluids.LAVA)));
        all.put("intersection none", () -> IntersectionFluidIngredient.of());
        all.put("intersection new none", () -> new IntersectionFluidIngredient(List.of()));
        all.put("intersection one", () -> IntersectionFluidIngredient.of(FluidIngredient.of(Fluids.WATER)));
        all.put("intersection two", () -> IntersectionFluidIngredient.of(FluidIngredient.tag(WATERS), FluidIngredient.of(Fluids.WATER)));
        all.put("intersection of components", () -> IntersectionFluidIngredient.of(FluidIngredient.tag(WATERS), DataComponentFluidIngredient.of(false, marked)));
        all.put("compound of twice", () -> CompoundFluidIngredient.of(DataComponentFluidIngredient.of(false, DataComponents.MAX_STACK_SIZE, 7, Fluids.WATER, Fluids.WATER), FluidIngredient.of(Fluids.WATER)));
        all.put("components", () -> DataComponentFluidIngredient.of(false, marked));
        all.put("components strict", () -> DataComponentFluidIngredient.of(true, marked));
        all.put("components EMPTY", () -> DataComponentFluidIngredient.of(true, FluidStack.EMPTY));
        all.put("components plain", () -> DataComponentFluidIngredient.of(false, water));
        all.put("components plain strict", () -> DataComponentFluidIngredient.of(true, water));
        all.put("components twice", () -> DataComponentFluidIngredient.of(false, DataComponents.MAX_STACK_SIZE, 7, Fluids.WATER, Fluids.WATER));
        all.put("components tag", () -> DataComponentFluidIngredient.of(false, DataComponentPredicate.EMPTY, BuiltInRegistries.FLUID.getOrCreateTag(WATERS)));
        Map<String, FluidIngredient> made = new LinkedHashMap<>();
        all.forEach((name, make) -> {
            String k = "fluid ingredient " + name;
            p(k, () -> answers(make.get()));
            FluidIngredient i;
            try {
                i = make.get();
            } catch (RuntimeException e) {
                return;
            }
            made.put(name, i);
            p(k + " written", () -> shown(FluidIngredient.CODEC.encodeStart(json, i)));
            p(k + " written not empty", () -> shown(FluidIngredient.CODEC_NON_EMPTY.encodeStart(json, i)));
            p(k + " written as a map", () -> shown(FluidIngredient.MAP_CODEC_NONEMPTY.codec().encodeStart(json, i)));
            p(k + " written sized", () -> shown(SizedFluidIngredient.FLAT_CODEC.encodeStart(json, new SizedFluidIngredient(i, 3))) + " " + shown(SizedFluidIngredient.NESTED_CODEC.encodeStart(json, new SizedFluidIngredient(i, 1000))));
            p(k + " again", () -> i.equals(make.get()) + " " + (i.hashCode() == make.get().hashCode()) + " same " + (i == make.get()) + " " + NeoForgeRegistries.FLUID_INGREDIENT_TYPES.getKey(i.getType()));
            p(k + " generated", () -> i instanceof CompoundFluidIngredient c ? made(c.generateStacks()) : i instanceof DifferenceFluidIngredient d ? made(d.generateStacks())
                    : i instanceof IntersectionFluidIngredient n ? made(n.generateStacks()) : i instanceof DataComponentFluidIngredient d ? made(d.generateStacks()) : "not said");
            p(k + " equals", () -> {
                StringBuilder b = new StringBuilder();
                for (FluidIngredient o : made.values()) b.append(i.equals(o) ? 1 : 0);
                return b;
            });
        });
        FluidIngredient single = FluidIngredient.of(Fluids.WATER), tag = FluidIngredient.tag(WATERS);
        p("fluid ingredient hashes", () -> {
            List<FluidIngredient> children = List.of(single, tag);
            CompoundFluidIngredient compound = new CompoundFluidIngredient(children);
            IntersectionFluidIngredient intersection = new IntersectionFluidIngredient(children);
            DifferenceFluidIngredient difference = new DifferenceFluidIngredient(single, tag);
            return (single.hashCode() == Fluids.WATER.hashCode()) + " " + (single.hashCode() == Fluids.WATER.builtInRegistryHolder().hashCode()) + " " + (tag.hashCode() == WATERS.hashCode()) + " " + (FluidIngredient.empty().hashCode() == 0)
                    + " " + (compound.hashCode() == children.hashCode()) + (compound.hashCode() == Objects.hash(children)) + " " + (intersection.hashCode() == children.hashCode()) + (intersection.hashCode() == Objects.hash(children))
                    + " " + (difference.hashCode() == Objects.hash(single, tag));
        });
        p("fluid ingredient children", () -> ((CompoundFluidIngredient) CompoundFluidIngredient.of(single, tag)).children().getClass().getSimpleName() + " " + ((IntersectionFluidIngredient) IntersectionFluidIngredient.of(single, tag)).children().getClass().getSimpleName()
                + " " + ((SingleFluidIngredient) single).fluid() + " " + ((TagFluidIngredient) tag).tag());
        for (int c : new int[] {1, 5, 6, 0, -1}) {
            p("fluid ingredient sized " + c, () -> {
                SizedFluidIngredient s = new SizedFluidIngredient(single, c);
                return text(s) + " " + s.amount() + " " + fluidStacks(s.getFluids()) + " " + s.test(water) + s.test(FluidStack.EMPTY) + s.test(hot) + " " + (s.getFluids() == s.getFluids());
            });
        }
        p("fluid ingredient sized of", () -> text(SizedFluidIngredient.of(Fluids.WATER, 5)) + " " + text(SizedFluidIngredient.of(water)) + " " + text(SizedFluidIngredient.of(marked)) + " " + text(SizedFluidIngredient.of(WATERS, 6)) + " "
                + SizedFluidIngredient.of(water).equals(SizedFluidIngredient.of(Fluids.WATER, 5)) + " " + SizedFluidIngredient.of(Fluids.WATER, 5).equals(SizedFluidIngredient.of(Fluids.WATER, 6)) + " " + SizedFluidIngredient.of(Fluids.WATER, 5).equals(null)
                + " " + (SizedFluidIngredient.of(Fluids.WATER, 5).hashCode() == Objects.hash(FluidIngredient.of(Fluids.WATER), 5)));
        p("fluid ingredient sized EMPTY", () -> text(SizedFluidIngredient.of(FluidStack.EMPTY)));
        p("fluid ingredient sized null", () -> text(new SizedFluidIngredient(null, 5)));
    }

    /** Each text read; what was read (a partial value too) written back as JSON and NBT, and that NBT read again. */
    static <A> void codec(String name, Codec<A> codec, DynamicOps<JsonElement> json, DynamicOps<Tag> nbt, List<String> texts, Function<A, String> answers) {
        for (String t : texts) {
            String k = name + " " + t;
            JsonElement j = JsonParser.parseString(t);
            p(k, () -> shown(codec.parse(json, j).map(answers)));
            Optional<A> read;
            try {
                read = codec.parse(json, j).resultOrPartial(s -> {});
            } catch (RuntimeException e) {
                continue;
            }
            if (read.isEmpty()) continue;
            p(k + " back", () -> shown(codec.encodeStart(json, read.get())) + " " + shown(codec.encodeStart(nbt, read.get())));
            p(k + " nbt", () -> shown(codec.parse(nbt, codec.encodeStart(nbt, read.get()).getOrThrow()).map(a -> a.equals(read.get()) + " " + (a.hashCode() == read.get().hashCode()) + " " + text(a))));
        }
    }

    static final List<String> ITEMS = List.of("{\"item\":\"minecraft:stone\"}", "{\"item\":\"minecraft:air\"}", "{\"item\":\"nope:x\"}", "{\"item\":3}", "{\"tag\":\"horizonprobe:woods\"}", "{\"tag\":\"horizonprobe:none\"}", "{\"tag\":\"Bad Id\"}", "{\"tag\":\"#horizonprobe:woods\"}",
            "{\"tag\":4}", "{\"item\":\"minecraft:stone\",\"tag\":\"horizonprobe:woods\"}", "{\"item\":\"nope:x\",\"tag\":\"horizonprobe:woods\"}", "{\"item\":\"minecraft:stone\",\"tag\":\"Bad Id\"}", "{}", "{\"other\":1}", "[]", "[{\"item\":\"minecraft:stone\"}]",
            "[{\"item\":\"minecraft:stone\"},{\"tag\":\"horizonprobe:woods\"}]", "[{\"item\":\"nope:x\"},{\"item\":\"minecraft:stone\"}]", "[{\"item\":\"minecraft:stone\"},{\"item\":\"minecraft:stone\"}]", "[[{\"item\":\"minecraft:stone\"}]]",
            "[{\"item\":\"minecraft:stone\"},{\"type\":\"neoforge:compound\",\"children\":[{\"item\":\"minecraft:dirt\"}]}]", "\"minecraft:stone\"", "3", "null",
            "{\"type\":\"neoforge:compound\",\"children\":[{\"item\":\"minecraft:stone\"},{\"tag\":\"horizonprobe:woods\"}]}", "{\"type\":\"neoforge:compound\",\"children\":[{\"item\":\"minecraft:stone\"}]}", "{\"type\":\"neoforge:compound\",\"ingredients\":[{\"item\":\"minecraft:stone\"}]}",
            "{\"type\":\"neoforge:compound\"}", "{\"type\":\"neoforge:compound\",\"children\":[]}", "{\"type\":\"neoforge:compound\",\"children\":3}", "{\"type\":\"neoforge:compound\",\"children\":[{\"item\":\"nope:x\"},{\"item\":\"minecraft:stone\"}]}",
            "{\"type\":\"neoforge:compound\",\"children\":[[]]}", "{\"type\":\"neoforge:compound\",\"children\":[[{\"item\":\"minecraft:stone\"},{\"item\":\"minecraft:dirt\"}]]}",
            "{\"type\":\"neoforge:difference\",\"base\":{\"tag\":\"horizonprobe:woods\"},\"subtracted\":{\"item\":\"minecraft:oak_log\"}}", "{\"type\":\"neoforge:difference\",\"base\":{\"tag\":\"horizonprobe:woods\"}}", "{\"type\":\"neoforge:difference\",\"base\":[],\"subtracted\":[]}",
            "{\"type\":\"neoforge:difference\"}", "{\"type\":\"neoforge:difference\",\"base\":[{\"item\":\"nope:x\"}],\"subtracted\":{\"item\":\"nope:x\"}}",
            "{\"type\":\"neoforge:intersection\",\"children\":[{\"tag\":\"horizonprobe:woods\"},{\"item\":\"minecraft:oak_log\"}]}", "{\"type\":\"neoforge:intersection\",\"children\":[]}", "{\"type\":\"neoforge:intersection\",\"children\":[{\"item\":\"minecraft:oak_log\"}]}",
            "{\"type\":\"neoforge:intersection\"}", "{\"type\":\"neoforge:intersection\",\"children\":[{\"item\":\"minecraft:stone\"},{\"item\":\"minecraft:dirt\"}]}",
            "{\"type\":\"neoforge:components\",\"items\":\"minecraft:stone\",\"components\":{\"minecraft:max_stack_size\":7}}", "{\"type\":\"neoforge:components\",\"items\":[\"minecraft:stone\",\"minecraft:dirt\"],\"components\":{\"minecraft:max_stack_size\":7},\"strict\":true}",
            "{\"type\":\"neoforge:components\",\"items\":\"#horizonprobe:woods\",\"components\":{\"minecraft:max_stack_size\":7}}", "{\"type\":\"neoforge:components\",\"items\":\"minecraft:stone\"}", "{\"type\":\"neoforge:components\",\"components\":{}}",
            "{\"type\":\"neoforge:components\",\"items\":\"minecraft:stone\",\"components\":{}}", "{\"type\":\"neoforge:components\",\"items\":\"nope:x\",\"components\":{}}", "{\"type\":\"neoforge:components\",\"items\":\"#horizonprobe:none\",\"components\":{}}",
            "{\"type\":\"neoforge:components\",\"items\":\"minecraft:stone\",\"components\":{\"nope:x\":1},\"strict\":3}", "{\"type\":\"nope:x\"}", "{\"type\":\"nope:x\",\"item\":\"minecraft:stone\"}", "{\"type\":3,\"item\":\"minecraft:stone\"}",
            "{\"type\":\"neoforge:compound\",\"item\":\"minecraft:stone\"}", "{\"type\":\"compound\",\"children\":[{\"item\":\"minecraft:stone\"}]}");

    static void read(DynamicOps<JsonElement> json, DynamicOps<Tag> nbt) {
        codec("ingredient read", Ingredient.CODEC, json, nbt, ITEMS, IngredientProbe::answers);
        codec("ingredient read not empty", Ingredient.CODEC_NONEMPTY, json, nbt, ITEMS, IngredientProbe::answers);
        codec("ingredient read as a map", Ingredient.MAP_CODEC_NONEMPTY.codec(), json, nbt, ITEMS, IngredientProbe::answers);
        List<String> lists = List.of("[]", "[" + ITEMS.get(0) + "]", "[" + ITEMS.get(0) + "," + ITEMS.get(4) + "]", ITEMS.get(0), "[" + ITEMS.get(2) + "," + ITEMS.get(0) + "]", "[" + ITEMS.get(24) + ",{}]", "[[],[" + ITEMS.get(0) + "]]", "[[]]");
        Function<List<Ingredient>, String> many = l -> l.getClass().getSimpleName() + " " + l.stream().map(IngredientProbe::answers).toList();
        codec("ingredient read list", Ingredient.LIST_CODEC, json, nbt, lists, many);
        codec("ingredient read list not empty", Ingredient.LIST_CODEC_NONEMPTY, json, nbt, lists, many);
        // A count beside the ingredient's own keys, and one outside it.
        List<String> flat = new ArrayList<>(), nested = new ArrayList<>();
        for (int i : new int[] {0, 1, 2, 4, 5, 9, 12, 24, 25, 27, 33, 36, 38, 43, 51, 54}) {
            String t = ITEMS.get(i);
            for (String c : List.of("", "\"count\":3", "\"count\":0")) flat.add(t.equals("{}") ? "{" + c + "}" : c.isEmpty() ? t : t.substring(0, t.length() - 1) + "," + c + "}");
            nested.add("{\"ingredient\":" + t + ",\"count\":3}");
        }
        for (String c : List.of("1", "64", "65", "99", "100", "1000", "2147483647", "2147483648", "-1", "\"x\"", "3.7", "null", "true")) flat.add("{\"item\":\"minecraft:stone\",\"count\":" + c + "}");
        flat.addAll(List.of("[]", "3", "[" + ITEMS.get(0) + "]", "{\"ingredient\":" + ITEMS.get(0) + ",\"count\":3}"));
        nested.addAll(List.of("{\"ingredient\":[],\"count\":3}", "{\"ingredient\":" + ITEMS.get(16) + ",\"count\":3}", "{\"ingredient\":" + ITEMS.get(0) + "}", "{\"count\":3}", "{}", ITEMS.get(0), "{\"ingredient\":" + ITEMS.get(0) + ",\"count\":0}", "{\"ingredient\":" + ITEMS.get(2) + ",\"count\":0}"));
        Function<SizedIngredient, String> sized = s -> s.count() + " " + answers(s.ingredient()) + " sized " + stacks(Stream.of(s.getItems()));
        codec("ingredient read sized", SizedIngredient.FLAT_CODEC, json, nbt, flat, sized);
        codec("ingredient read sized nested", SizedIngredient.NESTED_CODEC, json, nbt, nested, sized);
    }

    static final List<String> FLUIDS = List.of("{\"fluid\":\"minecraft:water\"}", "{\"fluid\":\"minecraft:empty\"}", "{\"fluid\":\"nope:x\"}", "{\"fluid\":3}", "{\"tag\":\"minecraft:water\"}", "{\"tag\":\"nope:x\"}", "{\"tag\":\"Bad Id\"}", "{\"tag\":\"#minecraft:water\"}",
            "{\"fluid\":\"minecraft:water\",\"tag\":\"minecraft:lava\"}", "{\"fluid\":\"nope:x\",\"tag\":\"minecraft:lava\"}", "{}", "{\"other\":1}", "[]", "[{\"fluid\":\"minecraft:water\"}]", "[{\"fluid\":\"minecraft:water\"},{\"tag\":\"minecraft:lava\"}]",
            "[{\"fluid\":\"nope:x\"},{\"fluid\":\"minecraft:water\"}]", "[{\"fluid\":\"minecraft:water\"},{\"fluid\":\"minecraft:water\"}]", "[[{\"fluid\":\"minecraft:water\"}]]", "\"minecraft:water\"", "3", "null",
            "{\"type\":\"neoforge:compound\",\"children\":[{\"fluid\":\"minecraft:water\"},{\"tag\":\"minecraft:lava\"}]}", "{\"type\":\"neoforge:compound\",\"children\":[{\"fluid\":\"minecraft:water\"}]}", "{\"type\":\"neoforge:compound\"}", "{\"type\":\"neoforge:compound\",\"children\":[]}",
            "{\"type\":\"neoforge:compound\",\"ingredients\":[{\"fluid\":\"minecraft:water\"}]}", "{\"type\":\"neoforge:difference\",\"base\":{\"tag\":\"minecraft:water\"},\"subtracted\":{\"fluid\":\"minecraft:water\"}}", "{\"type\":\"neoforge:difference\",\"base\":[],\"subtracted\":[]}",
            "{\"type\":\"neoforge:intersection\",\"children\":[{\"tag\":\"minecraft:water\"},{\"fluid\":\"minecraft:water\"}]}", "{\"type\":\"neoforge:intersection\",\"children\":[]}", "{\"type\":\"neoforge:components\",\"fluids\":\"minecraft:water\",\"components\":{\"minecraft:max_stack_size\":7}}",
            "{\"type\":\"neoforge:components\",\"fluids\":[\"minecraft:water\",\"minecraft:lava\"],\"components\":{\"minecraft:max_stack_size\":7},\"strict\":true}", "{\"type\":\"neoforge:components\",\"fluids\":\"#minecraft:water\",\"components\":{}}", "{\"type\":\"neoforge:single\",\"fluid\":\"minecraft:water\"}",
            "{\"type\":\"neoforge:tag\",\"tag\":\"minecraft:water\"}", "{\"type\":\"neoforge:empty\"}", "{\"type\":\"nope:x\"}");

    static void readFluids(DynamicOps<JsonElement> json, DynamicOps<Tag> nbt) {
        codec("fluid ingredient read", FluidIngredient.CODEC, json, nbt, FLUIDS, IngredientProbe::answers);
        codec("fluid ingredient read not empty", FluidIngredient.CODEC_NON_EMPTY, json, nbt, FLUIDS, IngredientProbe::answers);
        codec("fluid ingredient read as a map", FluidIngredient.MAP_CODEC_NONEMPTY.codec(), json, nbt, FLUIDS, IngredientProbe::answers);
        List<String> flat = new ArrayList<>(), nested = new ArrayList<>();
        for (String t : FLUIDS) {
            nested.add("{\"ingredient\":" + t + ",\"amount\":3}");
            if (!t.startsWith("{")) continue;
            flat.add(t);
            flat.add(t.equals("{}") ? "{\"amount\":3}" : t.substring(0, t.length() - 1) + ",\"amount\":3}");
        }
        for (String c : List.of("0", "-1", "2147483647", "\"x\"", "3.7", "null", "true")) flat.add("{\"fluid\":\"minecraft:water\",\"amount\":" + c + "}");
        flat.addAll(List.of("[]", "3"));
        nested.addAll(List.of("{\"ingredient\":" + FLUIDS.get(0) + "}", "{\"amount\":3}", "{\"ingredient\":" + FLUIDS.get(0) + ",\"amount\":0}"));
        Function<SizedFluidIngredient, String> sized = s -> s.amount() + " " + answers(s.ingredient()) + " sized " + fluidStacks(s.getFluids());
        codec("fluid ingredient read sized", SizedFluidIngredient.FLAT_CODEC, json, nbt, flat, sized);
        codec("fluid ingredient read sized nested", SizedFluidIngredient.NESTED_CODEC, json, nbt, nested, sized);
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
