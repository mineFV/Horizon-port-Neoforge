package net.minecraft.core.cauldron;

import java.util.Map;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.HorizonRegistries;

/** Not the game's: what its cauldrons do by themselves, by name (CauldronInteraction). */
public final class HorizonCauldrons {
    private static CauldronInteraction.InteractionMap of(String block) {
        return switch (block) {
            case "minecraft:cauldron" -> CauldronInteraction.EMPTY;
            case "minecraft:water_cauldron" -> CauldronInteraction.WATER;
            case "minecraft:lava_cauldron" -> CauldronInteraction.LAVA;
            case "minecraft:powder_snow_cauldron" -> CauldronInteraction.POWDER_SNOW;
            default -> null;
        };
    }

    /** The mod's items one of the game's cauldrons has an interaction for, by their ids, commas between. */
    public static String items() {
        java.util.Set<String> ids = new java.util.TreeSet<>();
        for (String block : new String[] {"cauldron", "water_cauldron", "lava_cauldron", "powder_snow_cauldron"}) {
            for (Item item : of("minecraft:" + block).map().keySet()) {
                net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
                if (!id.getNamespace().equals("minecraft")) ids.add(id.toString());
            }
        }
        return String.join(",", ids);
    }

    /** What the mod does with a stack used on a cauldron of the game's; null when it isn't one, or has nothing for it. */
    public static ItemInteractionResult use(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand, net.minecraft.world.item.ItemStack stack) {
        CauldronInteraction.InteractionMap map = of(String.valueOf(state.getBlock().horizonId()));
        CauldronInteraction does = map == null ? null : map.map().get(stack.getItem());
        return does == null ? null : does.interact(state, level, pos, player, hand, stack);
    }

    /** What an item without an interaction of its own gets, the same in every map. */
    static final CauldronInteraction NONE = (state, level, pos, player, hand, stack) -> ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    private static final String[] COLORS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};

    private HorizonCauldrons() {}

    /** One of the game's: Horizon runs it, never the mod's Java. */
    static CauldronInteraction own(String name) {
        return (state, level, pos, player, hand, stack) -> {
            throw new UnsupportedOperationException("the game's own cauldron interactions are Horizon's: " + name + " isn't modelled (horizon-port-neoforge)");
        };
    }

    /** A kind of cauldron's, with the items the game has in it. */
    static CauldronInteraction.InteractionMap map(String name) {
        CauldronInteraction.InteractionMap made = CauldronInteraction.newInteractionMap(name);
        Map<Item, CauldronInteraction> map = made.map();
        CauldronInteraction.addDefaultInteractions(map);
        if (name.equals("empty")) {
            put(map, "potion", own("a potion"));
            return made;
        }
        put(map, "bucket", own("a bucket"));
        if (!name.equals("water")) return made;
        put(map, "glass_bottle", own("a glass bottle"));
        put(map, "potion", own("a potion"));
        for (String armor : new String[] {"leather_boots", "leather_leggings", "leather_chestplate", "leather_helmet", "leather_horse_armor", "wolf_armor"}) put(map, armor, CauldronInteraction.DYED_ITEM);
        for (String color : COLORS) {
            put(map, color + "_banner", CauldronInteraction.BANNER);
            put(map, color + "_shulker_box", CauldronInteraction.SHULKER_BOX);
        }
        return made;
    }

    private static void put(Map<Item, CauldronInteraction> map, String item, CauldronInteraction does) {
        map.put(HorizonRegistries.item("minecraft:" + item), does);
    }
}
