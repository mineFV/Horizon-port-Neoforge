package net.neoforged.neoforge.server.permission.nodes;

/** The stand-in for NeoForge's PermissionType: what a node's answer is (observed: probe/PermissionProbe). */
public final class PermissionType<T> {
    private final Class<T> typeToken;
    private final String typeName;

    PermissionType(Class<T> typeToken, String typeName) {
        this.typeToken = typeToken;
        this.typeName = typeName;
    }

    public Class<T> typeToken() {
        return typeToken;
    }

    public String typeName() {
        return typeName;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof PermissionType<?> other && typeToken.equals(other.typeToken) && typeName.equals(other.typeName);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(typeToken, typeName);
    }

    @Override
    public String toString() {
        return "PermissionType[typeToken=" + typeToken + ", typeName=" + typeName + "]";
    }
}
