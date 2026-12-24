package net.neoforged.neoforge.common;

import net.minecraft.world.entity.ai.attributes.Attribute;

/** The stand-in for NeoForge's BooleanAttribute: one that is on or off, above zero or not (observed: probe/ShownProbe). */
public class BooleanAttribute extends Attribute {
    public BooleanAttribute(String descriptionId, boolean defaultValue) {
        super(descriptionId, defaultValue ? 1.0 : 0.0);
    }

    @Override
    public double sanitizeValue(double value) {
        return Double.isNaN(value) || value <= 0.0 ? 0.0 : 1.0;
    }
}
