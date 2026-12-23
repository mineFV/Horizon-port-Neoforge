package net.neoforged.neoforge.server.permission.nodes;

import net.minecraft.network.chat.Component;

/** The stand-in for NeoForge's PermissionNode: something one may or may not do, by its name, and who may by default (observed: probe/PermissionProbe). */
public final class PermissionNode<T> {
    /** Who may, when nothing else says; no player: one who isn't in the game. */
    @FunctionalInterface
    public interface PermissionResolver<T> {
        T resolve(net.minecraft.server.level.ServerPlayer player, java.util.UUID playerUUID, net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext<?>... context);
    }

    private final String nodeName;
    private final PermissionType<T> type;
    private final PermissionDynamicContextKey<?>[] dynamics;
    private final PermissionResolver<T> defaultResolver;
    private Component readableName;
    private Component description;

    public PermissionNode(net.minecraft.resources.ResourceLocation nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey<?>... dynamics) {
        this(nodeName.getNamespace() + "." + nodeName.getPath(), type, defaultResolver, dynamics);
    }

    public PermissionNode(String modID, String nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey<?>... dynamics) {
        this(modID + "." + nodeName, type, defaultResolver, dynamics);
    }

    private PermissionNode(String nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey<?>... dynamics) {
        this.nodeName = nodeName;
        this.type = type;
        this.dynamics = dynamics;
        this.defaultResolver = defaultResolver;
    }

    public PermissionNode<T> setInformation(Component readableName, Component description) {
        this.readableName = readableName;
        this.description = description;
        return this;
    }

    public String getNodeName() {
        return nodeName;
    }

    public PermissionType<T> getType() {
        return type;
    }

    public PermissionDynamicContextKey<?>[] getDynamics() {
        return dynamics;
    }

    public PermissionResolver<T> getDefaultResolver() {
        return defaultResolver;
    }

    public Component getReadableName() {
        return readableName;
    }

    public Component getDescription() {
        return description;
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof PermissionNode<?> other && nodeName.equals(other.nodeName) && type.equals(other.type);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(nodeName, type);
    }
}
