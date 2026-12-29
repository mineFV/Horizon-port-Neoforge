package net.minecraft.world.entity.ai.attributes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's AttributeSupplier: the attributes the entities of a type of the mod's are made with, and their bases
 * (observed: probe/OwnEntityProbe). What one of them has once made is Horizon's (AttributeInstance).
 */
public class AttributeSupplier {
    private final Map<Holder<Attribute>, Double> bases;

    private AttributeSupplier(Map<Holder<Attribute>, Double> bases) {
        this.bases = bases;
    }

    private static String name(Holder<Attribute> attribute) {
        return attribute.getRegisteredName();
    }

    /** Its base within its bounds: none has a modifier. */
    public double getValue(Holder<Attribute> attribute) {
        return attribute.value().sanitizeValue(getBaseValue(attribute));
    }

    public double getBaseValue(Holder<Attribute> attribute) {
        Double base = bases.get(attribute);
        if (base == null) throw new IllegalArgumentException("Can't find attribute " + name(attribute));
        return base;
    }

    public double getModifierValue(Holder<Attribute> attribute, ResourceLocation id) {
        getBaseValue(attribute);
        throw new IllegalArgumentException("Can't find modifier " + id + " on attribute " + name(attribute));
    }

    /** Null for one it hasn't; those it has are Horizon's once an entity is made. */
    public AttributeInstance createInstance(Consumer<AttributeInstance> onDirty, Holder<Attribute> attribute) {
        if (!hasAttribute(attribute)) return null;
        throw new UnsupportedOperationException("an attribute of no entity isn't modelled (horizon-port-neoforge)");
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean hasAttribute(Holder<Attribute> attribute) {
        return bases.containsKey(attribute);
    }

    public boolean hasModifier(Holder<Attribute> attribute, ResourceLocation id) {
        return false;
    }

    /** Not the game's: each and its base, for the one just made in Horizon's world (LivingEntity). */
    public Map<Holder<Attribute>, Double> horizonBases() {
        return bases;
    }

    /** The stand-in for AttributeSupplier.Builder. */
    public static class Builder {
        private final Map<Holder<Attribute>, Double> bases = new LinkedHashMap<>();
        private boolean built;
        private final List<Builder> others = new ArrayList<>();

        public Builder() {}

        public Builder(AttributeSupplier attributeMap) {
            bases.putAll(attributeMap.bases);
        }

        /** Its own as they are when this one is built. */
        public void combine(Builder other) {
            others.add(other);
        }

        public boolean hasAttribute(Holder<Attribute> attribute) {
            return bases.containsKey(attribute);
        }

        public Builder add(Holder<Attribute> attribute) {
            bases.put(attribute, attribute.value().getDefaultValue());
            return this;
        }

        /** Observed: once it built one, a value can't be set, though it is. */
        public Builder add(Holder<Attribute> attribute, double value) {
            bases.put(attribute, value);
            if (built && value != attribute.value().getDefaultValue()) {
                throw new UnsupportedOperationException("Tried to change value for default attribute instance: " + attribute.getRegisteredName());
            }
            return this;
        }

        public AttributeSupplier build() {
            built = true;
            for (Builder other : others) bases.putAll(other.bases);
            return new AttributeSupplier(new LinkedHashMap<>(bases));
        }
    }
}
