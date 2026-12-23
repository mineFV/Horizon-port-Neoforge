package net.neoforged.neoforge.server.permission.exceptions;

import net.neoforged.neoforge.server.permission.nodes.PermissionNode;

/** The stand-in for NeoForge's UnregisteredPermissionException (observed: probe/PermissionProbe). */
public class UnregisteredPermissionException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final transient PermissionNode<?> node;

    public UnregisteredPermissionException(PermissionNode<?> node) {
        super("Tried to query PermissionNode '" + node.getNodeName() + "' although it has not been Registered");
        this.node = node;
    }

    public PermissionNode<?> getNode() {
        return node;
    }
}
