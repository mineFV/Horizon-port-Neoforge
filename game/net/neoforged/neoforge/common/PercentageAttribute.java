package net.neoforged.neoforge.common;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;

/** The stand-in for NeoForge's PercentageAttribute: a ranged attribute shown as a percentage. */
public class PercentageAttribute extends net.minecraft.world.entity.ai.attributes.RangedAttribute {
    protected final double scaleFactor;

    public PercentageAttribute(String descriptionId, double defaultValue, double min, double max, double scaleFactor) {
        super(descriptionId, defaultValue, min, max);
        this.scaleFactor = scaleFactor;
    }

    public PercentageAttribute(String descriptionId, double defaultValue, double min, double max) {
        this(descriptionId, defaultValue, min, max, 100.0);
    }

    @Override
    public MutableComponent toValueComponent(AttributeModifier.Operation op, double value, TooltipFlag flag) {
        double scale = net.neoforged.neoforge.common.extensions.IAttributeExtension.isNullOrAddition(op) ? scaleFactor : 100.0;
        return Component.translatable("neoforge.value.percent", FORMAT.format(value * scale));
    }
}
