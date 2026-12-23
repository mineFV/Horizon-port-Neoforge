package net.neoforged.neoforge.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Not NeoForge's: what each item of the game's can do (observed on every one of 1.21.1's, over NeoForge's 24 abilities: essais' explore
 * Abilities), by its id. The copper tools Minecraft has had since are tools of the same kinds.
 */
public final class HorizonAbilities {
    private HorizonAbilities() {}

    private static final List<String> MADE_OF = List.of("wooden", "stone", "golden", "iron", "diamond", "netherite", "copper");
    private static Map<String, List<String>> can;

    private static Map<String, List<String>> all() {
        Map<String, List<String>> out = new HashMap<>();
        for (String of : MADE_OF) {
            out.put(of + "_axe", List.of("axe_dig", "axe_strip", "axe_scrape", "axe_wax_off"));
            out.put(of + "_hoe", List.of("hoe_dig", "till"));
            out.put(of + "_pickaxe", List.of("pickaxe_dig"));
            out.put(of + "_shovel", List.of("shovel_dig", "shovel_flatten", "shovel_douse"));
            out.put(of + "_sword", List.of("sword_dig", "sword_sweep"));
        }
        out.put("brush", List.of("brush_brush"));
        out.put("flint_and_steel", List.of("firestarter_light"));
        out.put("fire_charge", List.of("firestarter_light"));
        out.put("fishing_rod", List.of("fishing_rod_cast"));
        out.put("shears", List.of("shears_dig", "shears_harvest", "shears_remove_armor", "shears_carve", "shears_disarm", "shears_trim"));
        out.put("shield", List.of("shield_block"));
        out.put("spyglass", List.of("spyglass_scope"));
        out.put("trident", List.of("trident_throw"));
        return out;
    }

    /** Whether that item can: one of the game's as observed, any other's not unless its own code says so. */
    public static synchronized boolean can(net.minecraft.world.item.Item item, ItemAbility ability) {
        net.minecraft.resources.ResourceLocation id = item.horizonId();
        if (id == null || !id.getNamespace().equals("minecraft")) return false;
        if (can == null) can = all();
        return can.getOrDefault(id.getPath(), List.of()).contains(ability.name());
    }
}
