package net.neoforged.neoforge.client.settings;

/** The stand-in for NeoForge's IKeyConflictContext: when a key does what its mod says. */
public interface IKeyConflictContext {
    boolean isActive();

    boolean conflicts(IKeyConflictContext other);
}
