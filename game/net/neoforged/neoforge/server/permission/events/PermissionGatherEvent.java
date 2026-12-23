package net.neoforged.neoforge.server.permission.events;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;

/** The stand-in for NeoForge's PermissionGatherEvent: a server asks for the permissions there are, as it starts (HorizonBridge). */
public abstract class PermissionGatherEvent extends net.neoforged.bus.api.Event {
    /** The mods' nodes; one there twice is refused (observed: probe/PermissionProbe). */
    public static class Nodes extends PermissionGatherEvent {
        private final Set<PermissionNode<?>> nodes = new LinkedHashSet<>();

        public Nodes() {}

        public Collection<PermissionNode<?>> getNodes() {
            return Collections.unmodifiableCollection(nodes);
        }

        public void addNodes(PermissionNode<?>... nodes) {
            for (PermissionNode<?> node : nodes) add(node);
        }

        public void addNodes(Iterable<PermissionNode<?>> nodes) {
            for (PermissionNode<?> node : nodes) add(node);
        }

        private void add(PermissionNode<?> node) {
            if (!nodes.add(node)) throw new IllegalArgumentException("Tried to register duplicate PermissionNode '" + node.getNodeName() + "'");
        }
    }
}
