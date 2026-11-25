package net.neoforged.neoforge.capabilities;

/** The stand-in for NeoForge's ICapabilityInvalidationListener: told the capabilities at a position may have changed. */
public interface ICapabilityInvalidationListener {
    /** False once it no longer listens: it is then let go. */
    boolean onInvalidate();
}
