package net.minecraft.client.gui.components;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's WidgetSprites: a button's pictures, on or off, pointed at or not (observed: probe/client/WidgetProbe). */
public record WidgetSprites(ResourceLocation enabled, ResourceLocation disabled, ResourceLocation enabledFocused, ResourceLocation disabledFocused) {
    /** The same whether it is on or off. */
    public WidgetSprites(ResourceLocation sprite, ResourceLocation focused) {
        this(sprite, sprite, focused, focused);
    }

    /** One that is off is the same pointed at. */
    public WidgetSprites(ResourceLocation enabled, ResourceLocation disabled, ResourceLocation focused) {
        this(enabled, disabled, focused, disabled);
    }

    public ResourceLocation get(boolean enabled, boolean focused) {
        if (enabled) return focused ? enabledFocused : this.enabled;
        return focused ? disabledFocused : disabled;
    }
}
