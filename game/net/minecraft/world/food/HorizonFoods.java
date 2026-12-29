package net.minecraft.world.food;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.HorizonWorld;
import net.neoforged.neoforge.registries.HorizonRegistries;

/**
 * Not the game's: what items are as food, asked of Horizon's world ("food id"), one object for each item as the game's. Of
 * 1.21.1's 41 foods, Minecraft 26.3 says the same of all but the honey bottle (it leaves its bottle, and can
 * always be drunk) and the ominous bottle (no food any more): what the player's own game says.
 */
public final class HorizonFoods {
    private HorizonFoods() {}

    private static final Map<String, Optional<FoodProperties>> FOODS = new HashMap<>();

    /** The components a stack may carry that say what it is as food, in 1.21.1's form or in 26.3's: not read. */
    private static final List<String> CHANGED = List.of("minecraft:food", "minecraft:consumable", "minecraft:use_remainder");

    /** Null for a stack that is none. */
    public static synchronized FoodProperties of(ItemStack stack) {
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : stack.getComponentsPatch().entrySet()) {
            if (CHANGED.contains(String.valueOf(DataComponentType.horizonId(e.getKey())))) throw new UnsupportedOperationException("what " + stack + " is as food, by its own components, isn't modelled (horizon-port-neoforge)");
        }
        ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (stack.isEmpty()) return null;
        Optional<FoodProperties> known = FOODS.get(id.toString());
        if (known == null) {
            String said = HorizonWorld.food(id.toString());
            if (said == null) throw new UnsupportedOperationException("what " + id + " is as food isn't known: no world answers (horizon-port-neoforge)");
            known = Optional.ofNullable(read(said));
            FOODS.put(id.toString(), known);
        }
        return known.orElse(null);
    }

    /** "nutrition saturation always seconds left effects": the saturation's and the seconds' bits, what is left "count*id" ("-" for nothing). */
    private static FoodProperties read(String said) {
        if (said.equals("-")) return null;
        String[] w = said.split(" ");
        int star = w[4].indexOf('*');
        Optional<ItemStack> left = star < 0 ? Optional.empty() : Optional.of(new ItemStack(HorizonRegistries.item(w[4].substring(star + 1)), Integer.parseInt(w[4].substring(0, star))));
        return new FoodProperties(Integer.parseInt(w[0]), Float.intBitsToFloat(Integer.parseInt(w[1])), w[2].equals("true"), Float.intBitsToFloat(Integer.parseInt(w[3])), left, new Effects(Integer.parseInt(w[5])));
    }

    /** How many effects eating it has: which, and how likely, isn't modelled. */
    private static final class Effects extends java.util.AbstractList<FoodProperties.PossibleEffect> {
        private final int size;

        Effects(int size) {
            this.size = size;
        }

        @Override
        public int size() {
            return size;
        }

        @Override
        public FoodProperties.PossibleEffect get(int i) {
            if (i < 0 || i >= size) throw new IndexOutOfBoundsException("Index " + i + " out of bounds for length " + size);
            throw new UnsupportedOperationException("a food's effects aren't modelled (horizon-port-neoforge)");
        }
    }
}
