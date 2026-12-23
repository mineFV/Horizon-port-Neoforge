package net.neoforged.neoforge.server.permission;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContext;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;

/** The stand-in for NeoForge's PermissionAPI, with its own handler: who may what is what each node says by default (observed: probe/PermissionProbe). */
public final class PermissionAPI {
    private static final Set<PermissionNode<?>> NODES = new LinkedHashSet<>();

    private PermissionAPI() {}

    /** Not NeoForge's: those the mod gave PermissionGatherEvent.Nodes. */
    public static void horizonRegister(Collection<PermissionNode<?>> nodes) {
        NODES.addAll(nodes);
    }

    public static Collection<PermissionNode<?>> getRegisteredNodes() {
        return Collections.unmodifiableSet(NODES);
    }

    public static <T> T getPermission(ServerPlayer player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        known(node);
        return node.getDefaultResolver().resolve(player, player.getUUID(), context);
    }

    public static <T> T getOfflinePermission(java.util.UUID player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        known(node);
        return node.getDefaultResolver().resolve(null, player, context);
    }

    private static void known(PermissionNode<?> node) {
        if (!NODES.contains(node)) throw new net.neoforged.neoforge.server.permission.exceptions.UnregisteredPermissionException(node);
    }
}
