package net.minecraft.network.chat;

import java.util.Objects;
import net.minecraft.ChatFormatting;

/**
 * The stand-in for the game's Style: a colour and the formats (bold, italic, underlined, strikethrough, obfuscated),
 * each set or not, a click event, a hover event (the type alone), an insertion and a font. Texts observed (`standins --horizon-src`).
 */
public class Style {
    public static final Style EMPTY = new Style(null, null, null, null, null, null, null, null, null, null);

    final TextColor color;
    final Boolean bold;
    final Boolean italic;
    final Boolean underlined;
    final Boolean strikethrough;
    final Boolean obfuscated;
    final ClickEvent clickEvent;
    final HoverEvent hoverEvent;
    final String insertion;
    final net.minecraft.resources.ResourceLocation font;

    private Style(TextColor color, Boolean bold, Boolean italic, Boolean underlined, Boolean strikethrough, Boolean obfuscated, ClickEvent clickEvent, HoverEvent hoverEvent,
            String insertion, net.minecraft.resources.ResourceLocation font) {
        this.color = color;
        this.bold = bold;
        this.italic = italic;
        this.underlined = underlined;
        this.strikethrough = strikethrough;
        this.obfuscated = obfuscated;
        this.clickEvent = clickEvent;
        this.hoverEvent = hoverEvent;
        this.insertion = insertion;
        this.font = font;
    }

    /** Not the game's: a style of all these, EMPTY when none is set. */
    static Style of(TextColor color, Boolean bold, Boolean italic, Boolean underlined, Boolean strikethrough, Boolean obfuscated, ClickEvent clickEvent,
            HoverEvent hoverEvent, String insertion, net.minecraft.resources.ResourceLocation font) {
        if (color == null && bold == null && italic == null && underlined == null && strikethrough == null && obfuscated == null && clickEvent == null
                && hoverEvent == null && insertion == null && font == null) return EMPTY;
        return new Style(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public ClickEvent getClickEvent() {
        return clickEvent;
    }

    public HoverEvent getHoverEvent() {
        return hoverEvent;
    }

    public Style withClickEvent(ClickEvent clickEvent) {
        return Objects.equals(this.clickEvent, clickEvent) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withHoverEvent(HoverEvent hoverEvent) {
        return Objects.equals(this.hoverEvent, hoverEvent) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public String getInsertion() {
        return insertion;
    }

    public Style withInsertion(String insertion) {
        return Objects.equals(this.insertion, insertion) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    /** Observed: the game's default font when none is set. */
    public net.minecraft.resources.ResourceLocation getFont() {
        return font != null ? font : net.minecraft.resources.ResourceLocation.withDefaultNamespace("default");
    }

    public Style withFont(net.minecraft.resources.ResourceLocation font) {
        return Objects.equals(this.font, font) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public TextColor getColor() {
        return color;
    }

    public boolean isBold() {
        return bold == Boolean.TRUE;
    }

    public boolean isItalic() {
        return italic == Boolean.TRUE;
    }

    public boolean isStrikethrough() {
        return strikethrough == Boolean.TRUE;
    }

    public boolean isUnderlined() {
        return underlined == Boolean.TRUE;
    }

    public boolean isObfuscated() {
        return obfuscated == Boolean.TRUE;
    }

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public Style withColor(TextColor color) {
        return Objects.equals(this.color, color) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withColor(ChatFormatting formatting) {
        return withColor(formatting != null ? TextColor.fromLegacyFormat(formatting) : null);
    }

    public Style withColor(int rgb) {
        return withColor(TextColor.fromRgb(rgb));
    }

    public Style withBold(Boolean bold) {
        return Objects.equals(this.bold, bold) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withItalic(Boolean italic) {
        return Objects.equals(this.italic, italic) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withUnderlined(Boolean underlined) {
        return Objects.equals(this.underlined, underlined) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withStrikethrough(Boolean strikethrough) {
        return Objects.equals(this.strikethrough, strikethrough) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    public Style withObfuscated(Boolean obfuscated) {
        return Objects.equals(this.obfuscated, obfuscated) ? this : of(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion, font);
    }

    /** A format sets its flag; a colour, the colour; RESET, nothing at all. */
    public Style applyFormat(ChatFormatting f) {
        TextColor c = color;
        Boolean b = bold, i = italic, s = strikethrough, u = underlined, o = obfuscated;
        switch (f) {
            case OBFUSCATED -> o = true;
            case BOLD -> b = true;
            case STRIKETHROUGH -> s = true;
            case UNDERLINE -> u = true;
            case ITALIC -> i = true;
            case RESET -> {
                return EMPTY;
            }
            default -> c = TextColor.fromLegacyFormat(f);
        }
        return of(c, b, i, u, s, o, clickEvent, hoverEvent, insertion, font);
    }

    /** As the old signs in a text do (§a, §l): a colour takes the formats away. */
    public Style applyLegacyFormat(ChatFormatting f) {
        if (!f.isColor()) return applyFormat(f);
        return of(TextColor.fromLegacyFormat(f), false, false, false, false, false, clickEvent, hoverEvent, insertion, font);
    }

    public Style applyFormats(ChatFormatting... formats) {
        Style s = this;
        for (ChatFormatting f : formats) s = s.applyFormat(f);
        return s;
    }

    /** This style over another: what this one doesn't set, the other's. */
    public Style applyTo(Style other) {
        if (this == EMPTY) return other;
        if (other == EMPTY) return this;
        return of(color != null ? color : other.color, bold != null ? bold : other.bold, italic != null ? italic : other.italic,
                underlined != null ? underlined : other.underlined, strikethrough != null ? strikethrough : other.strikethrough,
                obfuscated != null ? obfuscated : other.obfuscated, clickEvent != null ? clickEvent : other.clickEvent, hoverEvent != null ? hoverEvent : other.hoverEvent,
                insertion != null ? insertion : other.insertion, font != null ? font : other.font);
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder("{");
        boolean[] first = {true};
        field(b, first, "color", color);
        field(b, first, "bold", bold);
        field(b, first, "italic", italic);
        field(b, first, "underlined", underlined);
        field(b, first, "strikethrough", strikethrough);
        field(b, first, "obfuscated", obfuscated);
        field(b, first, "clickEvent", clickEvent);
        field(b, first, "hoverEvent", hoverEvent);
        field(b, first, "insertion", insertion);
        field(b, first, "font", font);
        return b.append('}').toString();
    }

    /** Observed: a colour as color=its text, a format as its name when set, !its name when unset. */
    private static void field(StringBuilder b, boolean[] first, String name, Object value) {
        if (value == null) return;
        if (!first[0]) b.append(',');
        first[0] = false;
        if (value instanceof Boolean set) b.append(set ? "" : "!").append(name);
        else b.append(name).append('=').append(value);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Style s && Objects.equals(color, s.color) && Objects.equals(bold, s.bold) && Objects.equals(italic, s.italic)
                && Objects.equals(underlined, s.underlined) && Objects.equals(strikethrough, s.strikethrough) && Objects.equals(obfuscated, s.obfuscated)
                && Objects.equals(clickEvent, s.clickEvent) && Objects.equals(hoverEvent, s.hoverEvent)
                && Objects.equals(insertion, s.insertion) && Objects.equals(font, s.font);
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, bold, italic, underlined, strikethrough, obfuscated, clickEvent, hoverEvent, insertion);
    }
}
