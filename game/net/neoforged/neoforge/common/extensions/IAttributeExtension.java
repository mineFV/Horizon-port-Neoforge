package net.neoforged.neoforge.common.extensions;

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.TooltipFlag;

/** The stand-in for NeoForge's IAttributeExtension: how a change of an attribute is told (observed: probe/SmallProbe). */
public interface IAttributeExtension {
    DecimalFormat FORMAT = net.minecraft.world.entity.ai.attributes.HorizonAttributeText.format();

    default MutableComponent toValueComponent(AttributeModifier.Operation op, double value, TooltipFlag flag) {
        if (isNullOrAddition(op)) return Component.translatable("neoforge.value.flat", FORMAT.format(value));
        return Component.translatable("neoforge.value.percent", FORMAT.format(value * 100));
    }

    default MutableComponent toComponent(AttributeModifier modif, TooltipFlag flag) {
        Attribute attribute = (Attribute) this;
        double value = modif.amount();
        return Component.translatable(value > 0 ? "neoforge.modifier.plus" : "neoforge.modifier.take", toValueComponent(modif.operation(), value, flag), Component.translatable(attribute.getDescriptionId()))
                .withStyle(attribute.getStyle(value > 0)).append(getDebugInfo(modif, flag));
    }

    /** For one who has F3+H on: the number itself. */
    default Component getDebugInfo(AttributeModifier modif, TooltipFlag flag) {
        if (!flag.isAdvanced()) return CommonComponents.EMPTY;
        double shown = modif.operation() == AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL ? modif.amount() + 1.0 : modif.amount();
        String text = FORMAT.format(shown), plus = modif.amount() > 0 ? "+" : "";
        String debug = switch (modif.operation()) {
            case ADD_VALUE -> "[" + plus + text + "]";
            case ADD_MULTIPLIED_BASE -> "[" + plus + text + "x]";
            case ADD_MULTIPLIED_TOTAL -> "[x" + text + "]";
        };
        return Component.literal(" ").append(Component.literal(debug).withStyle(ChatFormatting.GRAY));
    }

    default net.minecraft.resources.ResourceLocation getBaseId() {
        if (this == net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE.value()) return net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID;
        if (this == net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED.value()) return net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID;
        if (this == net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE.value()) return net.minecraft.resources.ResourceLocation.withDefaultNamespace("base_entity_reach");
        return null;
    }

    static boolean isNullOrAddition(AttributeModifier.Operation op) {
        return op == null || op == AttributeModifier.Operation.ADD_VALUE;
    }
}
