package net.minecraft.client.gui.narration;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;

/** The stand-in for the game's NarrationThunk: what an element would have read aloud: its texts, one after the other; nothing reads them here. */
public class NarrationThunk<T> {
    public static final NarrationThunk<?> EMPTY = new NarrationThunk<>(List.of());

    private final List<String> texts;

    private NarrationThunk(List<String> texts) {
        this.texts = texts;
    }

    public static NarrationThunk<?> from(String text) {
        return new NarrationThunk<>(List.of(text));
    }

    public static NarrationThunk<?> from(Component component) {
        return new NarrationThunk<>(List.of(component.getString()));
    }

    public static NarrationThunk<?> from(List<Component> components) {
        return new NarrationThunk<>(components.stream().map(Component::getString).toList());
    }

    public void getText(Consumer<String> consumer) {
        texts.forEach(consumer);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof NarrationThunk<?> thunk && texts.equals(thunk.texts);
    }

    @Override
    public int hashCode() {
        return texts.hashCode();
    }
}
