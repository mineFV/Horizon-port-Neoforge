package net.neoforged.neoforge.client.settings;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;

/** The stand-in for NeoForge's KeyModifier: the keys held with another (observed, ClientProbe); and what a key held with one is called (observed: essais' explore Keys). */
public enum KeyModifier {
    CONTROL, SHIFT, ALT, NONE;

    public static KeyModifier getActiveModifier() {
        List<KeyModifier> active = getActiveModifiers();
        return active.isEmpty() ? NONE : active.get(0);
    }

    /** Those held: shift, control, alt. */
    public static List<KeyModifier> getActiveModifiers() {
        List<KeyModifier> out = new ArrayList<>();
        if (Screen.hasShiftDown()) out.add(SHIFT);
        if (Screen.hasControlDown()) out.add(CONTROL);
        if (Screen.hasAltDown()) out.add(ALT);
        return out;
    }

    public static KeyModifier getKeyModifier(InputConstants.Key key) {
        int value = key.getType() == InputConstants.Type.KEYSYM ? key.getValue() : 0;
        return value == 340 || value == 344 ? SHIFT : value == 341 || value == 345 ? CONTROL : value == 342 || value == 346 ? ALT : NONE;
    }

    /** Whether that key is one of its own. */
    public boolean matches(InputConstants.Key key) {
        return this != NONE && getKeyModifier(key) == this;
    }

    /** A key held with it, as the player reads it. */
    public net.minecraft.network.chat.Component getCombinedName(InputConstants.Key key, java.util.function.Supplier<net.minecraft.network.chat.Component> defaultLogic) {
        return this == NONE ? defaultLogic.get() : net.minecraft.network.chat.Component.translatable("neoforge.controlsgui." + name().toLowerCase(java.util.Locale.ROOT), defaultLogic.get());
    }

    public static boolean isKeyCodeModifier(InputConstants.Key key) {
        return getKeyModifier(key) != NONE;
    }

    /** Whether it is held; none is, but over a screen alone, whatever is held. */
    public boolean isActive(IKeyConflictContext conflictContext) {
        if (this == CONTROL) return Screen.hasControlDown();
        if (this == SHIFT) return Screen.hasShiftDown();
        if (this == ALT) return Screen.hasAltDown();
        return conflictContext == null || conflictContext.conflicts(KeyConflictContext.IN_GAME) || getActiveModifiers().isEmpty();
    }
}
