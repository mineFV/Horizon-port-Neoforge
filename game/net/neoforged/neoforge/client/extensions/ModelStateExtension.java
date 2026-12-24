package net.neoforged.neoforge.client.extensions;

/** The stand-in for NeoForge's ModelStateExtension: whether a model may be turned by any angle, so that its corners stay in the order they came. */
public interface ModelStateExtension {
    default boolean mayApplyArbitraryRotation() {
        return true;
    }
}
