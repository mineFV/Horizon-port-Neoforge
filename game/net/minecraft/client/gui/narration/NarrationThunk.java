package net.minecraft.client.gui.narration;

/** The stand-in for the game's NarrationThunk: its type; nothing narrates here. */
public class NarrationThunk<T> {
    private NarrationThunk() {}

    public static NarrationThunk<?> from(String text) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.narration.NarrationThunk.from");
    }

    public static NarrationThunk<?> from(net.minecraft.network.chat.Component component) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.narration.NarrationThunk.from");
    }

    public static NarrationThunk<?> from(java.util.List<net.minecraft.network.chat.Component> components) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.narration.NarrationThunk.from");
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }
}
