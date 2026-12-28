package net.minecraft.world.item.component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

/**
 * The stand-in for the game's ItemAttributeModifiers: what a stack changes of whoever has it in some slot, each attribute's modifier with the slots it
 * counts in, in order (observed: AttributeProbe). A stack's own are kept as it had them (HorizonCarried.Unread, whose elements refuse); those a mod's
 * listeners are given are read (HorizonBridge.attributes). Not modelled: its codecs, its format.
 */
public record ItemAttributeModifiers(List<Entry> modifiers, boolean showInTooltip) {
    public static final ItemAttributeModifiers EMPTY = new ItemAttributeModifiers(List.of(), true);

    /** Not known of those kept as a stack had them (HorizonCarried.Unread, whose elements refuse too). */
    @Override
    public boolean showInTooltip() {
        if (!modifiers.isEmpty()) modifiers.get(0);
        return showInTooltip;
    }

    public ItemAttributeModifiers withTooltip(boolean showInTooltip) {
        return new ItemAttributeModifiers(modifiers, showInTooltip);
    }

    /** Not the game's: those Horizon says, a line each: the attribute, the modifier's id, its amount's bits, its operation's number, the slots; one of an attribute that isn't modelled goes to `others` as it came. */
    public static List<Entry> horizonRead(String lines, StringBuilder others) {
        List<Entry> all = new ArrayList<>();
        for (String line : lines.split("\n")) {
            if (line.isEmpty()) continue;
            String[] w = line.split(" ");
            Holder<Attribute> attribute = net.minecraft.world.entity.ai.attributes.HorizonAttributes.named(w[0]);
            EquipmentSlotGroup slots = null;
            for (EquipmentSlotGroup group : EquipmentSlotGroup.values()) if (group.getSerializedName().equals(w[4])) slots = group;
            if (attribute == null || slots == null) {
                others.append(line).append('\n');
                continue;
            }
            all.add(new Entry(attribute, new AttributeModifier(ResourceLocation.parse(w[1]), Double.longBitsToDouble(Long.parseLong(w[2])), AttributeModifier.Operation.BY_ID.apply(Integer.parseInt(w[3]))), slots));
        }
        return all;
    }

    public static Builder builder() {
        return new Builder();
    }

    /** With that one, at the end; one of the same attribute and id gone. */
    public ItemAttributeModifiers withModifierAdded(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        List<Entry> all = new ArrayList<>();
        for (Entry e : modifiers) if (!e.matches(attribute, modifier.id())) all.add(e);
        all.add(new Entry(attribute, modifier, slot));
        return new ItemAttributeModifiers(List.copyOf(all), showInTooltip);
    }

    /** Those of exactly that group. */
    public void forEach(EquipmentSlotGroup slotGroup, BiConsumer<Holder<Attribute>, AttributeModifier> action) {
        for (Entry e : modifiers) if (e.slot.equals(slotGroup)) action.accept(e.attribute, e.modifier);
    }

    /** Those that count in that slot. */
    public void forEach(EquipmentSlot equipmentSlot, BiConsumer<Holder<Attribute>, AttributeModifier> action) {
        for (Entry e : modifiers) if (e.slot.test(equipmentSlot)) action.accept(e.attribute, e.modifier);
    }

    /** One of them. */
    public record Entry(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        public boolean matches(Holder<Attribute> attribute, ResourceLocation id) {
            return attribute.equals(this.attribute) && modifier.is(id);
        }
    }

    /** The stand-in for ItemAttributeModifiers.Builder: them one by one. */
    public static class Builder {
        private final List<Entry> entries = new ArrayList<>();

        Builder() {}

        public Builder add(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
            entries.add(new Entry(attribute, modifier, slot));
            return this;
        }

        public ItemAttributeModifiers build() {
            return new ItemAttributeModifiers(List.copyOf(entries), true);
        }
    }
}
