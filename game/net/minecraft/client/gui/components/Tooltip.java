package net.minecraft.client.gui.components;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationSupplier;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** The stand-in for the game's Tooltip: a text cut in lines at most 170 wide, once (observed, ClientProbe; its language isn't followed). */
public class Tooltip implements NarrationSupplier {
    private static final int MAX_WIDTH = 170;

    private final Component message;
    public List<FormattedCharSequence> cachedTooltip;
    private final Component narration;

    public Tooltip(Component message, Component narration) {
        this.message = message;
        this.narration = narration;
    }

    public static Tooltip create(Component message, Component narration) {
        return new Tooltip(message, narration);
    }

    public static Tooltip create(Component message) {
        return new Tooltip(message, message);
    }

    @Override
    public void updateNarration(NarrationElementOutput narrationElementOutput) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.Tooltip.updateNarration");
    }

    public List<FormattedCharSequence> toCharSequence(Minecraft minecraft) {
        if (cachedTooltip == null) cachedTooltip = splitTooltip(minecraft, message);
        return cachedTooltip;
    }

    public static List<FormattedCharSequence> splitTooltip(Minecraft minecraft, Component message) {
        return minecraft.font.split(message, MAX_WIDTH);
    }
}
