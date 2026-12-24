package net.neoforged.neoforge.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** The stand-in for NeoForge's ItemAttributeModifierEvent: what a stack changes of whoever has it, as those who listen leave it (observed: AttributeProbe). */
public class ItemAttributeModifierEvent extends net.neoforged.bus.api.Event {
    private final ItemStack stack;
    private final ItemAttributeModifiers defaultModifiers;
    private List<ItemAttributeModifiers.Entry> entries;
    /** The one known of each attribute and id: the last, when a stack has two, and only that one is found by them (observed). */
    private java.util.Map<java.util.Map.Entry<Holder<Attribute>, ResourceLocation>, ItemAttributeModifiers.Entry> known;

    public ItemAttributeModifierEvent(ItemStack stack, ItemAttributeModifiers defaultModifiers) {
        this.stack = stack;
        this.defaultModifiers = defaultModifiers;
    }

    public ItemStack getItemStack() {
        return stack;
    }

    public ItemAttributeModifiers getDefaultModifiers() {
        return defaultModifiers;
    }

    /** Those there now; not to be changed so. */
    public List<ItemAttributeModifiers.Entry> getModifiers() {
        return entries == null ? defaultModifiers.modifiers() : Collections.unmodifiableList(entries);
    }

    private List<ItemAttributeModifiers.Entry> own() {
        if (entries == null) {
            entries = new ArrayList<>(defaultModifiers.modifiers());
            known = new java.util.HashMap<>();
            for (ItemAttributeModifiers.Entry e : entries) known.put(java.util.Map.entry(e.attribute(), e.modifier().id()), e);
        }
        return entries;
    }

    /** At the end, unless one of the same attribute and id is known: whether it was. */
    public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        ItemAttributeModifiers.Entry made = new ItemAttributeModifiers.Entry(attribute, modifier, slot);
        List<ItemAttributeModifiers.Entry> all = own();
        if (known.putIfAbsent(java.util.Map.entry(attribute, modifier.id()), made) != null) return false;
        all.add(made);
        return true;
    }

    public boolean removeModifier(Holder<Attribute> attribute, ResourceLocation id) {
        List<ItemAttributeModifiers.Entry> all = own();
        ItemAttributeModifiers.Entry gone = known.remove(java.util.Map.entry(attribute, id));
        return gone != null && all.removeIf(e -> e == gone);
    }

    /** In the place of the one known of the same attribute and id, or at the end. */
    public void replaceModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        ItemAttributeModifiers.Entry made = new ItemAttributeModifiers.Entry(attribute, modifier, slot);
        List<ItemAttributeModifiers.Entry> all = own();
        ItemAttributeModifiers.Entry before = known.put(java.util.Map.entry(attribute, modifier.id()), made);
        for (int i = 0; before != null && i < all.size(); i++) {
            if (all.get(i) == before) {
                all.set(i, made);
                return;
            }
        }
        all.add(made);
    }

    public boolean removeIf(Predicate<ItemAttributeModifiers.Entry> filter) {
        List<ItemAttributeModifiers.Entry> all = own();
        known.values().removeIf(filter);
        return all.removeIf(filter);
    }

    public boolean removeAllModifiersFor(Holder<Attribute> attribute) {
        return removeIf(e -> e.attribute().equals(attribute));
    }

    public void clearModifiers() {
        own().clear();
        known.clear();
    }

    /** What is left. */
    public ItemAttributeModifiers build() {
        return entries == null ? defaultModifiers : new ItemAttributeModifiers(List.copyOf(entries), defaultModifiers.showInTooltip());
    }
}
