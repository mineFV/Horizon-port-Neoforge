package horizonneo.probe;

import java.util.Set;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * NeoForge's item abilities, as GameProbe observes the rest (see there): each one's name and text, one for each name,
 * and each kind of tool's default ones (their contents by name: a set by identity is in its identity hashes' order).
 */
final class AbilityProbe {
    private AbilityProbe() {}

    static void run() {
        ItemAbility[] all = {ItemAbilities.AXE_DIG, ItemAbilities.PICKAXE_DIG, ItemAbilities.SHOVEL_DIG, ItemAbilities.HOE_DIG, ItemAbilities.SWORD_DIG,
            ItemAbilities.SHEARS_DIG, ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF, ItemAbilities.SHOVEL_FLATTEN,
            ItemAbilities.SHOVEL_DOUSE, ItemAbilities.SWORD_SWEEP, ItemAbilities.SHEARS_HARVEST, ItemAbilities.SHEARS_REMOVE_ARMOR, ItemAbilities.SHEARS_CARVE,
            ItemAbilities.SHEARS_DISARM, ItemAbilities.SHEARS_TRIM, ItemAbilities.HOE_TILL, ItemAbilities.SHIELD_BLOCK, ItemAbilities.FISHING_ROD_CAST,
            ItemAbilities.TRIDENT_THROW, ItemAbilities.BRUSH_BRUSH, ItemAbilities.FIRESTARTER_LIGHT, ItemAbilities.SPYGLASS_SCOPE};
        for (int i = 0; i < all.length; i++) {
            ItemAbility a = all[i];
            p("item ability " + i, () -> a.name() + " " + a + " " + (ItemAbility.get(a.name()) == a) + " " + a.getClass().getName() + " "
                    + (a.hashCode() == System.identityHashCode(a)) + " " + a.equals(ItemAbility.get(a.name())));
        }
        p("item ability new", () -> {
            ItemAbility made = ItemAbility.get("horizonprobe_ability");
            return made + " " + made.name() + " " + (ItemAbility.get("horizonprobe_ability") == made) + " " + made.equals(ItemAbilities.AXE_DIG)
                    + " " + (ItemAbility.get("axe_dig") == ItemAbilities.AXE_DIG) + " " + ItemAbility.get("");
        });
        p("item ability null", () -> ItemAbility.get(null));
        String[] names = {"axe", "hoe", "shovel", "pickaxe", "sword", "shears", "shield", "fishing rod", "trident", "brush", "flint", "firecharge", "spyglass"};
        @SuppressWarnings("unchecked")
        Set<ItemAbility>[] sets = new Set[] {ItemAbilities.DEFAULT_AXE_ACTIONS, ItemAbilities.DEFAULT_HOE_ACTIONS, ItemAbilities.DEFAULT_SHOVEL_ACTIONS,
            ItemAbilities.DEFAULT_PICKAXE_ACTIONS, ItemAbilities.DEFAULT_SWORD_ACTIONS, ItemAbilities.DEFAULT_SHEARS_ACTIONS, ItemAbilities.DEFAULT_SHIELD_ACTIONS,
            ItemAbilities.DEFAULT_FISHING_ROD_ACTIONS, ItemAbilities.DEFAULT_TRIDENT_ACTIONS, ItemAbilities.DEFAULT_BRUSH_ACTIONS, ItemAbilities.DEFAULT_FLINT_ACTIONS,
            ItemAbilities.DEFAULT_FIRECHARGE_ACTIONS, ItemAbilities.DEFAULT_SPYGLASS_ACTIONS};
        for (int i = 0; i < sets.length; i++) {
            Set<ItemAbility> s = sets[i];
            p("item abilities " + names[i], () -> {
                java.util.List<String> in = new java.util.ArrayList<>();
                for (ItemAbility a : s) in.add(a.name());
                java.util.Collections.sort(in);
                String added;
                try {
                    // Adding one already there changes nothing, but an unmodifiable set refuses it all the same.
                    added = String.valueOf(s.add(s.iterator().next()));
                } catch (UnsupportedOperationException e) {
                    added = "unmodifiable";
                }
                return in + " " + s.size() + " " + s.getClass().getName() + " " + added + " " + s.contains(ItemAbilities.AXE_DIG)
                        + " " + s.contains(ItemAbility.get("horizonprobe_ability")) + " " + s.contains("axe_dig");
            });
        }
        p("item abilities same", () -> (ItemAbilities.DEFAULT_FLINT_ACTIONS == ItemAbilities.DEFAULT_FIRECHARGE_ACTIONS) + " "
                + ItemAbilities.DEFAULT_FLINT_ACTIONS.equals(ItemAbilities.DEFAULT_FIRECHARGE_ACTIONS) + " "
                + (ItemAbilities.DEFAULT_FLINT_ACTIONS.hashCode() == ItemAbilities.DEFAULT_FIRECHARGE_ACTIONS.hashCode()) + " "
                + ItemAbilities.DEFAULT_AXE_ACTIONS.equals(Set.of(ItemAbilities.AXE_DIG, ItemAbilities.AXE_STRIP, ItemAbilities.AXE_SCRAPE, ItemAbilities.AXE_WAX_OFF)));
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
