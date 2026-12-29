package net.neoforged.neoforge.common;

import net.minecraft.world.entity.ai.attributes.Attribute;

/** The stand-in for NeoForge's BooleanAttribute: one that is on or off, above zero or not (observed: probe/ShownProbe). */
public class BooleanAttribute extends Attribute {
    public BooleanAttribute(String descriptionId, boolean defaultValue) {
        super(descriptionId, defaultValue ? 1.0 : 0.0);
    }

    /** What a change of it does: it enables it, or takes it away for good (all of it less than none); anything else is no way to change one. */
    @Override
    public net.minecraft.network.chat.MutableComponent toValueComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation op, double value, net.minecraft.world.item.TooltipFlag flag) {
        String key = "invalid";
        if (op == null) key = value > 0 ? "enabled" : "disabled";
        else if (op == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE && value > 0) key = "enable";
        else if (op == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL && value <= -1) key = "disable";
        return net.minecraft.network.chat.Component.translatable("neoforge.value.boolean." + key);
    }

    @Override
    public net.minecraft.network.chat.MutableComponent toComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier modif, net.minecraft.world.item.TooltipFlag flag) {
        double value = modif.amount();
        return net.minecraft.network.chat.Component.translatable("neoforge.modifier.bool", toValueComponent(modif.operation(), value, flag), net.minecraft.network.chat.Component.translatable(getDescriptionId()))
                .withStyle(getStyle(value > 0)).append(getDebugInfo(modif, flag));
    }

    @Override
    public double sanitizeValue(double value) {
        return Double.isNaN(value) || value <= 0.0 ? 0.0 : 1.0;
    }
}
