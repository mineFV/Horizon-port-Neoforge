package net.minecraft.network.chat;

/** The stand-in for the game's ComponentContents: what a text holds, and its plain text (HorizonText). */
public interface ComponentContents {
    default <T> java.util.Optional<T> visit(FormattedText.ContentConsumer<T> contentConsumer) {
        return java.util.Optional.empty();
    }

    default <T> java.util.Optional<T> visit(FormattedText.StyledContentConsumer<T> styledContentConsumer, Style style) {
        return java.util.Optional.empty();
    }
}
