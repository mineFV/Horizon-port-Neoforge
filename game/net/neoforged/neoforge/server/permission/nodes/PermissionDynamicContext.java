package net.neoforged.neoforge.server.permission.nodes;

/** The stand-in for NeoForge's PermissionDynamicContext: something more a permission is asked for. */
public final class PermissionDynamicContext<T> {
    private final PermissionDynamicContextKey<T> dynamic;
    private final T value;

    PermissionDynamicContext(PermissionDynamicContextKey<T> dynamic, T value) {
        this.dynamic = dynamic;
        this.value = value;
    }

    public PermissionDynamicContextKey<T> getDynamic() {
        return dynamic;
    }

    public T getValue() {
        return value;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof PermissionDynamicContext<?> other && dynamic.equals(other.dynamic) && java.util.Objects.equals(value, other.value);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(dynamic, value);
    }

    @Override
    public String toString() {
        return dynamic.name() + "=" + value;
    }
}
