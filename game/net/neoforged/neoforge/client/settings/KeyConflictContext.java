package net.neoforged.neoforge.client.settings;

/** The stand-in for NeoForge's KeyConflictContext: everywhere, over a screen, or without one (observed, ClientProbe). */
public enum KeyConflictContext implements IKeyConflictContext {
    UNIVERSAL, GUI, IN_GAME;

    @Override
    public boolean isActive() {
        return this == UNIVERSAL || (net.minecraft.client.HorizonClient.over || net.minecraft.client.Minecraft.getInstance().screen != null) == (this == GUI);
    }

    @Override
    public boolean conflicts(IKeyConflictContext other) {
        return this == UNIVERSAL || this == other;
    }
}
