package net.minecraft.world.item.component;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

/**
 * The stand-in for the game's ItemLore, a record of lines, and the same in the lore's style (dark purple and italic,
 * where a line doesn't say otherwise): observed (TextCodecProbe). EMPTY, which every item's components have.
 */
public record ItemLore(List<Component> lines, List<Component> styledLines) implements TooltipProvider {
    public static final ItemLore EMPTY = new ItemLore(List.of(), List.of());

    public ItemLore(List<Component> lines) {
        this(lines, styled(lines));
    }

    public ItemLore {
        if (lines.size() > 256) throw new IllegalArgumentException("Got " + lines.size() + " lines, but maximum is 256");
    }

    private static List<Component> styled(List<Component> lines) {
        Style lore = Style.EMPTY.withColor(ChatFormatting.DARK_PURPLE).withItalic(true);
        java.util.List<Component> out = new java.util.ArrayList<>();
        for (Component line : lines) out.add(line.copy().setStyle(line.getStyle().applyTo(lore)));
        return java.util.Collections.unmodifiableList(out);
    }
}
