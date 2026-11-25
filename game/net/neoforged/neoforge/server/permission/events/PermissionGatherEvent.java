package net.neoforged.neoforge.server.permission.events;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class PermissionGatherEvent extends net.neoforged.bus.api.Event {
    public PermissionGatherEvent() {
        super();
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.server.permission.events.PermissionGatherEvent.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class Nodes extends net.neoforged.neoforge.server.permission.events.PermissionGatherEvent {
        public Nodes() {
            super();
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.server.permission.events.PermissionGatherEvent$Nodes.<init>");
        }
        public void addNodes(java.lang.Iterable p0) {
            throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.server.permission.events.PermissionGatherEvent$Nodes.addNodes");
        }
    }
}
