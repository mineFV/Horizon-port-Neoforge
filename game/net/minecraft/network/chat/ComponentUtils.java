package net.minecraft.network.chat;

/** The stand-in for the game's ComponentUtils: what a mod uses of it, observed (`standins`: StorageProbe). */
public class ComponentUtils {
    public ComponentUtils() {}

    /** That style under its own (observed: probe/client/WidgetProbe). */
    public static MutableComponent mergeStyles(MutableComponent component, Style style) {
        return component.setStyle(component.getStyle().applyTo(style));
    }

    public static MutableComponent wrapInSquareBrackets(Component text) {
        return Component.translatable("chat.square_brackets", text);
    }

    public static <T extends Component> MutableComponent formatList(java.util.Collection<T> collection, Component separator) {
        return formatList(collection, java.util.Optional.of(separator), one -> one);
    }

    public static <T> MutableComponent formatList(java.util.Collection<? extends T> elements, java.util.Optional<? extends Component> separator, java.util.function.Function<T, Component> componentExtractor) {
        return formatList(elements, separator.isPresent() ? separator.get() : DEFAULT_SEPARATOR, componentExtractor);
    }

    public static final String DEFAULT_SEPARATOR_TEXT = ", ";
    public static final Component DEFAULT_SEPARATOR = Component.literal(DEFAULT_SEPARATOR_TEXT).withStyle(net.minecraft.ChatFormatting.GRAY);

    /** One alone is itself. */
    public static <T> MutableComponent formatList(java.util.Collection<? extends T> elements, Component separator, java.util.function.Function<T, Component> componentExtractor) {
        if (elements.isEmpty()) return Component.empty();
        if (elements.size() == 1) return componentExtractor.apply(elements.iterator().next()).copy();
        MutableComponent all = Component.empty();
        boolean first = true;
        for (T one : elements) {
            if (!first) all.append(separator);
            all.append(componentExtractor.apply(one));
            first = false;
        }
        return all;
    }
}
