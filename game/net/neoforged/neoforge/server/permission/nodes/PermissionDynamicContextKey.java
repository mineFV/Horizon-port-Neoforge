package net.neoforged.neoforge.server.permission.nodes;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record PermissionDynamicContextKey(java.lang.Class typeToken, java.lang.String name, java.util.function.Function serializer) {
    public PermissionDynamicContextKey {
        if (true) throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContextKey.<init>");
    }
}
