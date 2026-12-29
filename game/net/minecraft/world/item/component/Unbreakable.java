package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;

/** The stand-in for the game's Unbreakable: what keeps an item from wearing, and whether its tooltip says it (observed: ValueKindsProbe). */
public record Unbreakable(boolean showInTooltip) implements TooltipProvider {
    public static final Codec<Unbreakable> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(Unbreakable::showInTooltip)).apply(i, Unbreakable::new));
    public static final StreamCodec<Object, Unbreakable> STREAM_CODEC = ByteBufCodecs.BOOL.map(Unbreakable::new, Unbreakable::showInTooltip);

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        if (showInTooltip) tooltipAdder.accept(Component.translatable("item.unbreakable").withStyle(ChatFormatting.BLUE));
    }

    public Unbreakable withTooltip(boolean showInTooltip) {
        return new Unbreakable(showInTooltip);
    }
}
