package net.neoforged.neoforge.server.permission.nodes;

/** The stand-in for NeoForge's PermissionDynamicContextKey. */
public record PermissionDynamicContextKey<T>(Class<T> typeToken, String name, java.util.function.Function<T, String> serializer) {
    public PermissionDynamicContext<T> createContext(T value) {
        return new PermissionDynamicContext<>(this, value);
    }
}
