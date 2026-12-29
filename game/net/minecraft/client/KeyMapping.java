package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

/**
 * The stand-in for the game's KeyMapping: what a key does, by its name, the key it is given, the player's own choice in Horizon's controls once
 * they made one (HorizonClient.keysNow), when it does it (observed, ClientProbe). It is down once the game's world is told of it, which a screen
 * isn't: a mod asks the keyboard itself then (InputConstants.isKeyDown).
 */
public class KeyMapping implements Comparable<KeyMapping>, net.neoforged.neoforge.client.extensions.IKeyMappingExtension {
    private final String name;
    private final String category;
    private final IKeyConflictContext keyConflictContext;
    private KeyModifier keyModifier;
    private InputConstants.Key key;
    public boolean isDown;

    public KeyMapping(String name, InputConstants.Type type, int keyCode, String category) {
        this(name, KeyConflictContext.UNIVERSAL, KeyModifier.NONE, type.getOrCreate(keyCode), category);
    }

    public KeyMapping(String name, int keyCode, String category) {
        this(name, InputConstants.Type.KEYSYM, keyCode, category);
    }

    public KeyMapping(String description, IKeyConflictContext keyConflictContext, InputConstants.Type inputType, int keyCode, String category) {
        this(description, keyConflictContext, inputType.getOrCreate(keyCode), category);
    }

    public KeyMapping(String description, IKeyConflictContext keyConflictContext, InputConstants.Key keyCode, String category) {
        this(description, keyConflictContext, KeyModifier.NONE, keyCode, category);
    }

    public KeyMapping(String description, IKeyConflictContext keyConflictContext, KeyModifier keyModifier, InputConstants.Type inputType, int keyCode, String category) {
        this(description, keyConflictContext, keyModifier, inputType.getOrCreate(keyCode), category);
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

    public static final String CATEGORY_MOVEMENT = "key.categories.movement", CATEGORY_MISC = "key.categories.misc", CATEGORY_MULTIPLAYER = "key.categories.multiplayer",
            CATEGORY_GAMEPLAY = "key.categories.gameplay", CATEGORY_INVENTORY = "key.categories.inventory", CATEGORY_INTERFACE = "key.categories.ui", CATEGORY_CREATIVE = "key.categories.creative";

    /** How many times it was struck that no one has asked of yet. */
    private int clickCount;

    /** Not the game's: it was struck, no screen over the world. */
    void horizonStruck() {
        clickCount++;
    }

    public boolean consumeClick() {
        if (clickCount == 0) return false;
        clickCount--;
        return true;
    }

    /** By its key, or by where it is on the keyboard for one that has no name. */
    public boolean matches(int keysym, int scancode) {
        InputConstants.Key key = getKey();
        return keysym == InputConstants.UNKNOWN.getValue() ? key.getType() == InputConstants.Type.SCANCODE && key.getValue() == scancode : key.getType() == InputConstants.Type.KEYSYM && key.getValue() == keysym;
    }

    public boolean same(KeyMapping binding) {
        return getKey().equals(binding.getKey());
    }

    public String saveString() {
        return getKey().getName();
    }

    public net.minecraft.network.chat.Component getTranslatedKeyMessage() {
        return keyModifier.getCombinedName(key, key::getDisplayName);
    }

    /** Not the game's: the player's choice. */
    void horizonBound(KeyModifier modifier, InputConstants.Key to) {
        keyModifier = modifier;
        key = to;
    }

    @Override
    public int compareTo(KeyMapping other) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.KeyMapping.compareTo");
    }
}
