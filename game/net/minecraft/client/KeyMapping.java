package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

/**
 * The stand-in for the game's KeyMapping: what a key does, by its name, the key it is given (its mod's own: the player's choice in
 * the controls isn't read), when it does it (observed, ClientProbe). It is down once the game's world is told of it, which a screen
 * isn't: a mod asks the keyboard itself then (InputConstants.isKeyDown). Its key's name isn't modelled.
 */
public class KeyMapping implements Comparable<KeyMapping>, net.neoforged.neoforge.client.extensions.IKeyMappingExtension {
    private final String name;
    private final String category;
    private final IKeyConflictContext keyConflictContext;
    private final KeyModifier keyModifier;
    private final InputConstants.Key key;
    public boolean isDown;

    public KeyMapping(String name, InputConstants.Type type, int keyCode, String category) {
        this(name, KeyConflictContext.UNIVERSAL, KeyModifier.NONE, type.getOrCreate(keyCode), category);
    }

    public KeyMapping(String description, IKeyConflictContext keyConflictContext, KeyModifier keyModifier, InputConstants.Key keyCode, String category) {
        this.name = description;
        this.keyConflictContext = keyConflictContext;
        this.keyModifier = keyModifier;
        this.key = keyCode;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    @Override
    public InputConstants.Key getKey() {
        return key;
    }

    @Override
    public IKeyConflictContext getKeyConflictContext() {
        return keyConflictContext;
    }

    @Override
    public KeyModifier getKeyModifier() {
        return keyModifier;
    }

    public boolean isUnbound() {
        return key.equals(InputConstants.UNKNOWN);
    }

    public boolean matchesMouse(int button) {
        return key.getType() == InputConstants.Type.MOUSE && key.getValue() == button;
    }

    public boolean isDown() {
        return isDown && isConflictContextAndModifierActive();
    }

    public void setDown(boolean value) {
        isDown = value;
    }

    public net.minecraft.network.chat.Component getTranslatedKeyMessage() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.KeyMapping.getTranslatedKeyMessage");
    }

    @Override
    public int compareTo(KeyMapping other) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.KeyMapping.compareTo");
    }
}
