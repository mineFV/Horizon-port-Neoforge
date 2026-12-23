package net.minecraft.client;

/** The stand-in for the game's KeyboardHandler: the clipboard, Horizon's client's ("clipboard"). */
public class KeyboardHandler {
    public KeyboardHandler(Minecraft minecraft) {}

    public String getClipboard() {
        String text = net.minecraft.world.level.HorizonAsk.ask("clipboard");
        return text == null ? "" : text;
    }

    public void setClipboard(String string) {
        net.minecraft.world.level.HorizonAsk.ask("setclipboard " + string);
    }
}
