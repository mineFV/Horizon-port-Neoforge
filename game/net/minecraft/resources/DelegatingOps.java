package net.minecraft.resources;

/** The stand-in for the game's DelegatingOps: ops handing what they do to others (codecs don't run yet: game/README.md). */
public abstract class DelegatingOps<T> implements com.mojang.serialization.DynamicOps<T> {
    protected final com.mojang.serialization.DynamicOps<T> delegate;

    protected DelegatingOps(com.mojang.serialization.DynamicOps<T> delegate) {
        this.delegate = delegate;
    }
}
