package net.minecraft.world.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** The stand-in for the game's DyedItemColor: the colour a stack is dyed (observed: ValueKindsProbe); how dyes mix, as Horizon has it (horizon-client's crafting.rs, `apply_dyes`). */
public record DyedItemColor(int rgb, boolean showInTooltip) implements TooltipProvider {
    private static final Codec<DyedItemColor> FULL = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("rgb").forGetter(DyedItemColor::rgb), Codec.BOOL.optionalFieldOf("show_in_tooltip", true).forGetter(DyedItemColor::showInTooltip))
            .apply(i, DyedItemColor::new));
    public static final Codec<DyedItemColor> CODEC = Codec.withAlternative(FULL, Codec.INT, rgb -> new DyedItemColor(rgb, true));
    public static final StreamCodec<Object, DyedItemColor> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.INT, DyedItemColor::rgb, ByteBufCodecs.BOOL, DyedItemColor::showInTooltip, DyedItemColor::new);
    public static final int LEATHER_COLOR = -6265536;

    public static int getOrDefault(ItemStack stack, int defaultValue) {
        DyedItemColor color = stack.get(DataComponents.DYED_COLOR);
        return color == null ? defaultValue : 0xFF000000 | color.rgb;
    }

    public static ItemStack applyDyes(ItemStack stack, List<DyeItem> dyes) {
        if (!stack.is(net.minecraft.tags.ItemTags.DYEABLE)) return ItemStack.EMPTY;
        ItemStack dyed = stack.copyWithCount(1);
        DyedItemColor there = dyed.get(DataComponents.DYED_COLOR);
        int[] sum = new int[5];
        if (there != null) add(sum, there.rgb);
        for (DyeItem dye : dyes) add(sum, dye.getDyeColor().getTextureDiffuseColor());
        int red = sum[0] / sum[4], green = sum[1] / sum[4], blue = sum[2] / sum[4];
        float average = (float) sum[3] / (float) sum[4], most = (float) Math.max(red, Math.max(green, blue));
        int color = (int) ((float) red * average / most) << 16 | (int) ((float) green * average / most) << 8 | (int) ((float) blue * average / most);
        dyed.set(DataComponents.DYED_COLOR, new DyedItemColor(color, there == null || there.showInTooltip));
        return dyed;
    }

    private static void add(int[] sum, int rgb) {
        int red = rgb >> 16 & 255, green = rgb >> 8 & 255, blue = rgb & 255;
        sum[0] += red;
        sum[1] += green;
        sum[2] += blue;
        sum[3] += Math.max(red, Math.max(green, blue));
        sum[4]++;
    }

    @Override
    public void addToTooltip(Item.TooltipContext context, Consumer<Component> tooltipAdder, TooltipFlag tooltipFlag) {
        if (!showInTooltip) return;
        if (tooltipFlag.isAdvanced()) tooltipAdder.accept(Component.translatable("item.color", String.format(java.util.Locale.ROOT, "#%06X", rgb)).withStyle(ChatFormatting.GRAY));
        else tooltipAdder.accept(Component.translatable("item.dyed").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
    }

    public DyedItemColor withTooltip(boolean showInTooltip) {
        return new DyedItemColor(rgb, showInTooltip);
    }
}
