package net.minecraft.core.component;

import java.util.Map;
import java.util.Set;

/**
 * Not the game's: the components of an item of the game's, as they were given (HorizonRegistries.known). The modelled
 * types' values are answered; when the game's item has types that aren't modelled (complete false), what lists them
 * (keySet) can't be answered and says so. Not given at all, nothing can be answered.
 */
public final class HorizonGivenComponents implements DataComponentMap {
    private final String item;
    private final Map<DataComponentType<?>, Object> values;
    private final boolean complete;

    public HorizonGivenComponents(String item, Map<DataComponentType<?>, Object> values, boolean complete) {
        this.item = item;
        this.values = values;
        this.complete = complete;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        if (values == null) throw new IllegalStateException("the game's components of " + item + " weren't given (HorizonRegistries.known)");
        if (type == DataComponents.ATTRIBUTE_MODIFIERS && !values.containsKey(type) && attributes() != null) return (T) attributes;
        if (!complete && !values.containsKey(type) && !told(type) && !HorizonComponentCodecs.never(type) && !lacks(type)) throw new IllegalStateException("the game's components of " + item + " aren't all modelled: " + type + " can't be answered");
        return (T) values.get(type);
    }

    /** The game's types a list can only say an item has one of (its "other"): observed, of the 30 its 1333 items have, those whose value isn't always one a list tells. */
    private static final Set<String> UNTOLD = Set.of("attribute_modifiers", "banner_patterns", "bees", "bucket_entity_data", "bundle_contents", "charged_projectiles", "container", "debug_stick_state",
            "enchantment_glint_override", "fireworks", "food", "jukebox_playable", "map_color", "map_decorations", "ominous_bottle_amplifier", "pot_decorations", "potion_contents", "recipes",
            "suspicious_stew_effects", "tool", "writable_book_content");

    /** Whether an item that has one of that type says so in its list (HorizonRegistries.given), so that one that isn't in it the item hasn't: the others of the game's, and a mod's own. */
    private static boolean told(DataComponentType<?> type) {
        String id = String.valueOf(type);
        return !id.startsWith("minecraft:") || !UNTOLD.contains(id.substring(10));
    }

    private net.minecraft.world.item.component.ItemAttributeModifiers attributes;

    /** What Horizon's own item of that name changes of who has it (a sword's damage), once asked; null for one with none by itself, or where it isn't there to ask. */
    private synchronized net.minecraft.world.item.component.ItemAttributeModifiers attributes() {
        if (attributes == null) {
            String said = net.minecraft.world.level.HorizonWorld.item(item, "attributes");
            if (said != null && !said.equals("-")) attributes = new net.minecraft.world.item.component.ItemAttributeModifiers(net.minecraft.world.item.component.ItemAttributeModifiers.horizonRead(said, new StringBuilder()), true);
        }
        return attributes;
    }

    /** What Horizon said its own item hasn't, once asked. */
    private final Set<String> lacking = new java.util.HashSet<>();

    /** Whether Horizon's own item of that name has none by itself; false where it isn't there to ask. */
    private synchronized boolean lacks(DataComponentType<?> type) {
        String id = String.valueOf(type);
        if (lacking.contains(id)) return true;
        if (!"false".equals(net.minecraft.world.level.HorizonWorld.item(item, "has:" + id))) return false;
        lacking.add(id);
        return true;
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        if (values == null || !complete) throw new IllegalStateException("the game's components of " + item + " aren't all modelled");
        return new HorizonKeys(values.keySet());
    }

    @Override
    public String toString() {
        if (values == null || !complete) throw new IllegalStateException("the game's components of " + item + " aren't all modelled");
        return HorizonKeys.text(this);
    }

    /**
     * As the game's (its DataComponentMap.Builder's SimpleMap, observed in a server: CustomMapProbe.strategies), each
     * type's identity hash xor its value's, summed. Its types not all modelled, the map's own identity hash stands for
     * the sum, as before: its stacks' hashes keep their laws among themselves, not with another item's. Not given at all,
     * nothing can be answered.
     */
    @Override
    public int hashCode() {
        if (values == null) throw new IllegalStateException("the game's components of " + item + " weren't given (HorizonRegistries.known)");
        if (!complete) return System.identityHashCode(this);
        int h = 0;
        for (Map.Entry<DataComponentType<?>, Object> e : values.entrySet()) h += System.identityHashCode(e.getKey()) ^ java.util.Objects.hashCode(e.getValue());
        return h;
    }

    /** As Object's: one map for each item, so equal only to itself (the game's compares their components). */
    @Override
    public boolean equals(Object o) {
        return this == o;
    }
}
