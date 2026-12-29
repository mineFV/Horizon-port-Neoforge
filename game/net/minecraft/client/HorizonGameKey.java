package net.minecraft.client;

import com.mojang.blaze3d.platform.InputConstants;

/** Not the game's: one of the game's own keys: the one the player has it on, and whether it is held, as Horizon says ("binding", "held"). */
final class HorizonGameKey extends KeyMapping {
    HorizonGameKey(String name, InputConstants.Type type, int key, String category) {
        super(name, type, key, category);
    }

    /** What isn't on a key Horizon can name keeps the game's own. */
    @Override
    public InputConstants.Key getKey() {
        String said = net.minecraft.world.level.HorizonAsk.ask("binding " + getName());
        if (said == null || said.equals("-")) return super.getKey();
        int number = Integer.parseInt(said);
        return number < 0 ? InputConstants.UNKNOWN : number >= 1000 ? InputConstants.Type.MOUSE.getOrCreate(number - 1000) : InputConstants.Type.KEYSYM.getOrCreate(number);
    }

    @Override
    public boolean matchesMouse(int button) {
        InputConstants.Key key = getKey();
        return key.getType() == InputConstants.Type.MOUSE && key.getValue() == button;
    }

    @Override
    public boolean isUnbound() {
        return getKey().equals(InputConstants.UNKNOWN);
    }

    @Override
    public boolean isDown() {
        String said = net.minecraft.world.level.HorizonAsk.ask("held " + getName());
        return said == null ? super.isDown() : said.equals("true");
    }

    @Override
    public net.minecraft.network.chat.Component getTranslatedKeyMessage() {
        return getKey().getDisplayName();
    }
}
