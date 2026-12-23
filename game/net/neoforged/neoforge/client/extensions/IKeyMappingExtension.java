package net.neoforged.neoforge.client.extensions;

import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

/** The stand-in for NeoForge's IKeyMappingExtension: whether a key does what its mod says now (observed, ClientProbe). */
public interface IKeyMappingExtension {
    InputConstants.Key getKey();

    IKeyConflictContext getKeyConflictContext();

    KeyModifier getKeyModifier();

    default boolean isActiveAndMatches(InputConstants.Key keyCode) {
        return keyCode != InputConstants.UNKNOWN && keyCode.equals(getKey()) && isConflictContextAndModifierActive();
    }

    default boolean isConflictContextAndModifierActive() {
        return getKeyConflictContext().isActive() && getKeyModifier().isActive(getKeyConflictContext());
    }
}
