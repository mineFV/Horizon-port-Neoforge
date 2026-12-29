package horizonneo.probe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Items and fluids, which need the game started: asked in a server only (InServer, GameProbe's "server" argument).
 * Hashes start from objects' identities, which change from run to run: only whether two are equal is asked.
 */
final class ItemProbe {
    private ItemProbe() {}

    /**
     * The stand-ins are given the game's ids as the bridge gives them from `dump`'s facts (HorizonRegistries.known,
     * which isn't the game's: absent in a server, where the registries have them): here, those the questions name
     * that the game has ("minecraft:nope" isn't one).
     */
    /** The game's components of the items the questions name, as horizon-ids.txt has them (InServer.ids). */
    static final String COMPONENTS = "minecraft:air=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.air;minecraft:stone=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.stone;minecraft:diamond=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:coal=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:stick=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:lava_bucket=max_stack_size:1,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:bucket=max_stack_size:16,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:water_bucket=max_stack_size:1,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:milk_bucket=max_stack_size:1,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:powder_snow_bucket=max_stack_size:1,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.powder_snow;minecraft:cod_bucket=max_stack_size:1,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,other;minecraft:diamond_sword=rarity:common,damage:0,repair_cost:0,enchantments:empty,lore:empty,max_damage:1561,max_stack_size:1,other;minecraft:dirt=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.dirt;minecraft:cobblestone=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.cobblestone;minecraft:oak_log=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.oak_log;minecraft:oak_wood=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.oak_wood;minecraft:stripped_oak_log=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.stripped_oak_log;minecraft:stripped_oak_wood=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.stripped_oak_wood;minecraft:oak_planks=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.oak_planks;minecraft:barrier=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:epic,name:block.minecraft.barrier"
            // What burns and what is worn (EntityProbe).
            + ";minecraft:netherite_ingot=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,fire_resistant;minecraft:iron_helmet=enchantments:empty,attribute_modifiers:empty,rarity:common,repair_cost:0,lore:empty,max_stack_size:1,max_damage:165,damage:0"
            // What is enchanted, drunk and placed (EnchantProbe, EffectProbe, PlacingProbe).
            + ";minecraft:diamond_axe=enchantments:empty,max_damage:1561,repair_cost:0,lore:empty,damage:0,rarity:common,max_stack_size:1,other;minecraft:diamond_pickaxe=enchantments:empty,max_damage:1561,repair_cost:0,lore:empty,damage:0,rarity:common,max_stack_size:1,other;minecraft:bow=enchantments:empty,max_damage:384,repair_cost:0,lore:empty,damage:0,rarity:common,attribute_modifiers:empty,max_stack_size:1;minecraft:book=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:enchanted_book=enchantments:empty,stored_enchantments:empty,repair_cost:0,lore:empty,rarity:uncommon,attribute_modifiers:empty,max_stack_size:1;minecraft:potion=max_stack_size:1,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,potion_contents:empty;minecraft:ender_pearl=max_stack_size:16,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:angler_pottery_sherd=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:arms_up_pottery_sherd=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:brick=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:glowstone=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.glowstone;minecraft:short_grass=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.short_grass;minecraft:snow=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,name:block.minecraft.snow;minecraft:chest=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,other,name:block.minecraft.chest;minecraft:light=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:epic,name:block.minecraft.light"
            // What is dyed, and loaded (ValueKindsProbe).
            + ";minecraft:leather_boots=attribute_modifiers:empty,repair_cost:0,lore:empty,max_stack_size:1,enchantments:empty,max_damage:65,damage:0,rarity:common;minecraft:iron_boots=attribute_modifiers:empty,repair_cost:0,lore:empty,max_stack_size:1,enchantments:empty,max_damage:195,damage:0,rarity:common;minecraft:crossbow=attribute_modifiers:empty,repair_cost:0,lore:empty,max_stack_size:1,enchantments:empty,max_damage:465,damage:0,rarity:common,other"
            // What is shot (ArrowProbe).
            + ";minecraft:arrow=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:spectral_arrow=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:tipped_arrow=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,other"
            // The foods' (GameBlocksProbe).
            + ";minecraft:bowl=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common;minecraft:apple=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,other;minecraft:mushroom_stew=max_stack_size:1,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,other;minecraft:golden_apple=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:rare,other;minecraft:dried_kelp=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,other;minecraft:rotten_flesh=max_stack_size:64,lore:empty,enchantments:empty,repair_cost:0,attribute_modifiers:empty,rarity:common,other";

    private static void given() {
        try {
            java.lang.reflect.Method known = Class.forName("net.neoforged.neoforge.registries.HorizonRegistries").getMethod("known", String.class, String.class);
            known.invoke(null, "item", "minecraft:air,minecraft:stone,minecraft:diamond,minecraft:diamond_sword,minecraft:coal,minecraft:stick,minecraft:lava_bucket,minecraft:bucket,"
                    + "minecraft:totem_of_undying,minecraft:furnace,minecraft:fire_charge,minecraft:crafting_table,minecraft:cobblestone"
                    // The ingredients' (IngredientProbe).
                    + ",minecraft:dirt,minecraft:oak_log,minecraft:oak_wood,minecraft:stripped_oak_log,minecraft:stripped_oak_wood,minecraft:oak_planks,minecraft:barrier"
                    // What the game's own recipes give (RecipeProbe).
                    + ",minecraft:smooth_stone,minecraft:charcoal"
                    // The buckets' (BucketProbe).
                    + ",minecraft:water_bucket,minecraft:milk_bucket,minecraft:powder_snow_bucket,minecraft:cod_bucket"
                    // The foods (GameBlocksProbe).
                    + ",minecraft:apple,minecraft:mushroom_stew,minecraft:golden_apple,minecraft:dried_kelp,minecraft:rotten_flesh,minecraft:bowl"
                    // What each can do (InventoryProbe).
                    + ",minecraft:diamond_axe,minecraft:iron_pickaxe,minecraft:golden_shovel,minecraft:wooden_hoe,minecraft:stone_sword,minecraft:shears,minecraft:shield,minecraft:fishing_rod,minecraft:trident,minecraft:mace"
                    + ",minecraft:brush,minecraft:bow,minecraft:flint_and_steel,minecraft:spyglass"
                    // What burns and what is worn (EntityProbe).
                    + ",minecraft:netherite_ingot,minecraft:iron_helmet"
                    // What is enchanted, drunk and placed (EnchantProbe, EffectProbe, PlacingProbe).
                    + ",minecraft:diamond_pickaxe,minecraft:book,minecraft:enchanted_book,minecraft:potion,minecraft:ender_pearl,minecraft:angler_pottery_sherd,minecraft:arms_up_pottery_sherd,minecraft:brick,minecraft:glowstone"
                    + ",minecraft:short_grass,minecraft:snow,minecraft:chest,minecraft:light"
                    // What is dyed, and loaded (ValueKindsProbe).
                    + ",minecraft:leather_boots,minecraft:iron_boots,minecraft:crossbow,minecraft:arrow,minecraft:firework_rocket,minecraft:white_dye,minecraft:red_dye,minecraft:black_dye,minecraft:lime_dye,minecraft:blue_dye,minecraft:pink_dye"
                    + ",minecraft:yellow_dye,minecraft:cyan_dye"
                    // What is shot (ArrowProbe).
                    + ",minecraft:spectral_arrow,minecraft:tipped_arrow");
            known.invoke(null, "block", "minecraft:air,minecraft:stone,minecraft:comparator,minecraft:repeater,minecraft:cave_air,minecraft:void_air,minecraft:furnace,minecraft:crafting_table,minecraft:cobblestone"
                    // Those met in a world (GameBlocksProbe).
                    + ",minecraft:water,minecraft:lava,minecraft:bubble_column,minecraft:kelp,minecraft:kelp_plant,minecraft:seagrass,minecraft:tall_seagrass,minecraft:powder_snow,minecraft:oak_stairs,minecraft:barrier"
                    + ",minecraft:short_grass,minecraft:chest,minecraft:snow,minecraft:glowstone,minecraft:bedrock,minecraft:oak_log,minecraft:light,minecraft:repeater,minecraft:tall_grass,minecraft:fire");
            known.invoke(null, "waterlogged", "minecraft:oak_stairs,minecraft:barrier,minecraft:chest,minecraft:light");
            known.invoke(null, "fluid", "minecraft:empty,minecraft:flowing_water,minecraft:water,minecraft:flowing_lava,minecraft:lava");
            known.invoke(null, "component", "minecraft:tool,minecraft:max_stack_size,minecraft:max_damage,minecraft:damage,minecraft:repair_cost,minecraft:lore,minecraft:enchantments,minecraft:attribute_modifiers,minecraft:rarity"
                    + ",minecraft:custom_name,minecraft:item_name,minecraft:fire_resistant,minecraft:custom_data,minecraft:stored_enchantments,minecraft:firework_explosion,minecraft:map_id,minecraft:custom_model_data,minecraft:dyed_color,minecraft:potion_contents");
            known.invoke(null, "components", COMPONENTS);
            // Who lists the whole of the game's registries, as the bridge says.
            Class<?> registry = Class.forName("net.minecraft.core.HorizonRegistry");
            registry.getMethod("horizonLists", Class.forName("net.minecraft.core.HorizonWhole")).invoke(null, Class.forName("net.minecraft.core.HorizonGameWhole").getConstructor().newInstance());
            // The game's block items among those asked, whole there (`dump`'s item_blocks and block_items).
            known.invoke(null, "item_blocks", "minecraft:stone=minecraft:stone;minecraft:furnace=minecraft:furnace;minecraft:crafting_table=minecraft:crafting_table;"
                    + "minecraft:cobblestone=minecraft:cobblestone;minecraft:dirt=minecraft:dirt;minecraft:oak_log=minecraft:oak_log;minecraft:oak_wood=minecraft:oak_wood;minecraft:stripped_oak_log=minecraft:stripped_oak_log;minecraft:stripped_oak_wood=minecraft:stripped_oak_wood;minecraft:oak_planks=minecraft:oak_planks;minecraft:barrier=minecraft:barrier;minecraft:glowstone=minecraft:glowstone;minecraft:short_grass=minecraft:short_grass;minecraft:snow=minecraft:snow;minecraft:chest=minecraft:chest;minecraft:light=minecraft:light");
            known.invoke(null, "block_items", "minecraft:stone=minecraft:stone;minecraft:furnace=minecraft:furnace;minecraft:crafting_table=minecraft:crafting_table;"
                    + "minecraft:cobblestone=minecraft:cobblestone;minecraft:dirt=minecraft:dirt;minecraft:oak_log=minecraft:oak_log;minecraft:oak_wood=minecraft:oak_wood;minecraft:stripped_oak_log=minecraft:stripped_oak_log;minecraft:stripped_oak_wood=minecraft:stripped_oak_wood;minecraft:oak_planks=minecraft:oak_planks;minecraft:barrier=minecraft:barrier;minecraft:glowstone=minecraft:glowstone;minecraft:short_grass=minecraft:short_grass;minecraft:snow=minecraft:snow;minecraft:chest=minecraft:chest;minecraft:light=minecraft:light");
        } catch (ClassNotFoundException e) {
            // The game's own classes: nothing to give.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void run() {
        given();
        p("items", () -> Items.AIR + " " + Items.DIAMOND + " " + Items.STONE + " " + Items.DIAMOND_SWORD + " " + (Items.DIAMOND == Items.DIAMOND));
        // The game's items a mod names (Mekanism's): their ids, the registry's objects; their classes aren't the game's (a plain
        // item, or a block's), not asked.
        net.minecraft.world.item.Item[] more = {Items.TOTEM_OF_UNDYING, Items.BUCKET, Items.FURNACE, Items.FIRE_CHARGE, Items.CRAFTING_TABLE, Items.COBBLESTONE};
        for (net.minecraft.world.item.Item item : more) {
            p("item more " + item, () -> net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item) + " "
                    + (net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item)) == item) + " " + (item instanceof net.minecraft.world.item.BlockItem));
        }
        p("item empty", () -> ItemStack.EMPTY + " " + ItemStack.EMPTY.isEmpty() + " " + ItemStack.EMPTY.getItem() + " " + ItemStack.EMPTY.getCount() + " " + (ItemStack.EMPTY.copy() == ItemStack.EMPTY));
        int[] counts = {-2, 0, 1, 5, 64, 65, 1000};
        for (int n : counts) {
            p("item stack " + n, () -> {
                ItemStack s = new ItemStack(Items.DIAMOND, n);
                return s + " " + s.isEmpty() + " " + s.getItem() + " " + s.getCount() + " " + new ItemStack(Items.AIR, n).isEmpty() + " " + new ItemStack(Items.AIR, n).getCount();
            });
            p("item change " + n, () -> {
                ItemStack s = new ItemStack(Items.STONE, 10);
                ItemStack part = s.split(n);
                StringBuilder b = new StringBuilder().append(part).append(' ').append(s).append(' ').append(part.isEmpty());
                s.grow(n);
                b.append(' ').append(s);
                s.shrink(n * 2);
                b.append(' ').append(s).append(' ').append(s.isEmpty()).append(' ').append(s.getItem());
                s.setCount(n);
                b.append(' ').append(s).append(' ').append(s.isEmpty());
                ItemStack c = s.copy();
                b.append(' ').append(c == s).append(' ').append(c).append(' ').append(s.copyWithCount(n + 1)).append(' ').append(ItemStack.EMPTY.copyWithCount(3));
                return b;
            });
        }
        ItemStack[] stacks = {ItemStack.EMPTY, new ItemStack(Items.DIAMOND), new ItemStack(Items.DIAMOND, 2), new ItemStack(Items.STONE), new ItemStack(Items.AIR, 4), new ItemStack(Items.DIAMOND, 0)};
        for (int i = 0; i < stacks.length; i++) {
            for (int j = 0; j < stacks.length; j++) {
                ItemStack a = stacks[i], b = stacks[j];
                p("item compare " + i + " " + j, () -> ItemStack.matches(a, b) + " " + ItemStack.isSameItem(a, b) + " " + ItemStack.isSameItemSameComponents(a, b)
                        + " " + (ItemStack.hashItemAndComponents(a) == ItemStack.hashItemAndComponents(b)));
            }
        }
        net.minecraft.core.HolderLookup.Provider r = GameProbe.registries();
        p("item holder", () -> {
            net.minecraft.core.Holder<net.minecraft.world.item.Item> h = new ItemStack(Items.DIAMOND, 2).getItemHolder();
            return h + " " + (h.value() == Items.DIAMOND) + " " + (h == Items.DIAMOND.builtInRegistryHolder()) + " " + ItemStack.EMPTY.getItemHolder()
                    + " " + Items.DIAMOND.builtInRegistryHolder().key() + " " + Items.DIAMOND.builtInRegistryHolder().is(net.minecraft.resources.ResourceLocation.parse("minecraft:diamond"))
                    + " " + (Items.DIAMOND.builtInRegistryHolder().hashCode() == Items.DIAMOND.builtInRegistryHolder().key().hashCode())
                    + " " + (h.hashCode() == System.identityHashCode(h)) + " " + h.equals(h) + " " + h.equals(Items.STONE.builtInRegistryHolder());
        });
        for (int n : counts) {
            p("item save " + n, () -> new ItemStack(Items.DIAMOND, n).saveOptional(r) + " " + new ItemStack(Items.STONE, n).save(r));
        }
        p("item save empty", () -> ItemStack.EMPTY.saveOptional(r) + " " + ItemStack.EMPTY.save(r));
        Object[][] tags = {{"id", "minecraft:diamond", "count", 3}, {"id", "minecraft:diamond"}, {"id", "minecraft:nope", "count", 2}, {}, {"count", 5},
            {"id", "minecraft:air", "count", 4}, {"id", "minecraft:diamond", "count", 200}, {"id", "minecraft:diamond", "count", 0}, {"id", "minecraft:diamond", "count", -3},
            {"id", "minecraft:diamond", "count", (byte) 3}, {"id", "minecraft:diamond", "count", "3"}, {"id", "Diamond", "count", 1}};
        for (Object[] t : tags) {
            p("item parse " + java.util.Arrays.toString(t), () -> {
                net.minecraft.nbt.CompoundTag c = tag(t);
                return ItemStack.parseOptional(r, c) + " " + ItemStack.parse(r, c).map(Object::toString).orElse("none");
            });
        }
        p("fluids", () -> Fluids.EMPTY + " " + Fluids.WATER + " " + Fluids.LAVA + " " + (Fluids.WATER == Fluids.WATER));
        p("fluid empty", () -> FluidStack.EMPTY + " " + FluidStack.EMPTY.isEmpty() + " " + FluidStack.EMPTY.getFluid() + " " + FluidStack.EMPTY.getAmount() + " " + (FluidStack.EMPTY.copy() == FluidStack.EMPTY));
        for (int n : counts) {
            p("fluid stack " + n, () -> {
                FluidStack s = new FluidStack(Fluids.WATER, n);
                StringBuilder b = new StringBuilder().append(s).append(' ').append(s.isEmpty()).append(' ').append(s.getFluid()).append(' ').append(s.getAmount());
                b.append(' ').append(new FluidStack(Fluids.EMPTY, n).isEmpty()).append(' ').append(new FluidStack(Fluids.EMPTY, n).getAmount());
                FluidStack c = s.copy();
                c.grow(n);
                b.append(' ').append(c).append(' ').append(s.copyWithAmount(n + 1)).append(' ').append(c == s);
                c.shrink(n * 3);
                b.append(' ').append(c).append(' ').append(c.isEmpty()).append(' ').append(c.getFluid());
                c.setAmount(n);
                return b.append(' ').append(c).append(' ').append(c.isEmpty());
            });
        }
        p("fluid holder", () -> new FluidStack(Fluids.WATER, 5).getFluidHolder() + " " + (new FluidStack(Fluids.WATER, 5).getFluidHolder().value() == Fluids.WATER)
                + " " + FluidStack.EMPTY.getFluidHolder());
        for (int n : counts) {
            p("fluid save " + n, () -> new FluidStack(Fluids.WATER, n).saveOptional(r) + " " + new FluidStack(Fluids.LAVA, n).save(r));
        }
        p("fluid save empty", () -> FluidStack.EMPTY.saveOptional(r) + " " + FluidStack.EMPTY.save(r));
        Object[][] fluidTags = {{"id", "minecraft:water", "amount", 1000}, {"id", "minecraft:water"}, {"id", "minecraft:nope", "amount", 2}, {}, {"amount", 5},
            {"id", "minecraft:empty", "amount", 4}, {"id", "minecraft:lava", "amount", 0}, {"id", "minecraft:lava", "amount", -3}, {"id", "minecraft:water", "amount", (byte) 3}};
        for (Object[] t : fluidTags) {
            p("fluid parse " + java.util.Arrays.toString(t), () -> {
                net.minecraft.nbt.CompoundTag c = tag(t);
                return FluidStack.parseOptional(r, c) + " " + FluidStack.parse(r, c).map(Object::toString).orElse("none");
            });
        }
        FluidStack[] fluids = {FluidStack.EMPTY, new FluidStack(Fluids.WATER, 1000), new FluidStack(Fluids.WATER, 500), new FluidStack(Fluids.LAVA, 1000), new FluidStack(Fluids.EMPTY, 10)};
        for (int i = 0; i < fluids.length; i++) {
            for (int j = 0; j < fluids.length; j++) {
                FluidStack a = fluids[i], b = fluids[j];
                p("fluid compare " + i + " " + j, () -> FluidStack.matches(a, b) + " " + FluidStack.isSameFluid(a, b) + " " + FluidStack.isSameFluidSameComponents(a, b)
                        + " " + (FluidStack.hashFluidAndComponents(a) == FluidStack.hashFluidAndComponents(b)));
            }
        }
    }

    /** A compound of key, value pairs: texts as strings, bytes as bytes, others as ints. */
    static net.minecraft.nbt.CompoundTag tag(Object[] pairs) {
        net.minecraft.nbt.CompoundTag c = new net.minecraft.nbt.CompoundTag();
        for (int i = 0; i + 1 < pairs.length; i += 2) {
            String k = (String) pairs[i];
            Object v = pairs[i + 1];
            if (v instanceof String text) c.putString(k, text);
            else if (v instanceof Byte b) c.putByte(k, b);
            else c.putInt(k, (Integer) v);
        }
        return c;
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
