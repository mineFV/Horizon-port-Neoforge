package net.minecraft.world.entity.ai.attributes;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;

/** The stand-in for the game's AttributeMap: an entity's attributes whole, which are Horizon's: each is asked by itself (LivingEntity.getAttribute). */
public class AttributeMap {
    private final LivingEntity of;

    /** Not the game's constructor: one of Horizon's entities'. */
    public AttributeMap(LivingEntity of) {
        this.of = of;
    }

    public AttributeInstance getInstance(Holder<Attribute> attribute) {
        return of.getAttribute(attribute);
    }

    public boolean hasAttribute(Holder<Attribute> attribute) {
        return of.getAttribute(attribute) != null;
    }

    public double getValue(Holder<Attribute> attribute) {
        return of.getAttributeValue(attribute);
    }
}
