package net.minecraft.client.gui.screens;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.HorizonDrawing;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.server.level.HorizonPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Not the game's: a mod's own screen, open over a machine of the mod's, whose menu its server opened (HorizonBridge.used). Horizon's
 * client asks for each frame what it draws, and gives it the mouse and the keys, which it takes or hands back (`pass`). The screen is
 * the one the mod registered for the menu's type, made over the very menu the server made: the mod's client and its server are one
 * program here. One screen is open at a time.
 */
public final class HorizonScreens {
    private HorizonScreens() {}

    /** The screens of the menu types, once the mod's client side was asked (HorizonBridge.screens). */
    private static final Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> SCREENS = new HashMap<>();
    private static boolean asked;

    /** The menu whose screen is open, its player's. */
    private static AbstractContainerMenu menu;
    private static int modifiers;
    private static boolean passed;
    private static boolean closed;

    /** The mod's own registrations, asked once by the caller, which knows its listeners. */
    public static Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>> registered(java.util.function.Consumer<Map<MenuType<?>, MenuScreens.ScreenConstructor<?, ?>>> ask) {
        if (!asked) {
            asked = true;
            ask.accept(SCREENS);
        }
        return SCREENS;
    }

    /** The player whose screen is open; null when none is. */
    public static net.minecraft.world.entity.player.Player player() {
        LocalPlayer player = Minecraft.getInstance().player;
        return menu == null || player == null ? null : player.horizonServers();
    }

    /** What the screen hands back to Horizon: a press on a slot, a key it has no use for. */
    public static void pass() {
        passed = true;
    }

    /** It asks to be closed. */
    public static void close() {
        closed = true;
    }

    /** The mod changes its screen for another of its own, or none. */
    public static void set(Screen screen) {
        if (screen == null) {
            close();
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null) minecraft.screen.removed();
        minecraft.screen = screen;
        screen.added();
        screen.init(minecraft, minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
    }

    /** GLFW's bits: shift 1, control 2, alt 4. */
    public static int modifiers() {
        return modifiers;
    }

    /** A key by GLFW's number: the shift, control and alt keys by the modifiers now, another as Horizon's client says it ("keydown"). */
    public static boolean isKeyDown(int key) {
        if (key == 340 || key == 344) return (modifiers & 1) != 0;
        if (key == 341 || key == 345) return (modifiers & 2) != 0;
        if (key == 342 || key == 346) return (modifiers & 4) != 0;
        return "true".equals(net.minecraft.world.level.HorizonAsk.ask("keydown " + key));
    }

    /** Whether the mod has a screen for a menu, by its type; one that has no type has none. */
    public static boolean has(AbstractContainerMenu menu) {
        try {
            return SCREENS.containsKey(menu.getType());
        } catch (UnsupportedOperationException e) {
            return false;
        }
    }

    /** Where the slots are drawn in the frame, and where the screen's corner is: Horizon draws the slots, from its own. */
    public static void slots(int left, int top) {
        HorizonDrawing.slots(left, top);
    }

    /** The screen of the menu that player has open, made when it isn't open yet; null when the mod has none for it. */
    private static Screen screen(HorizonPlayer player, int width, int height) {
        Minecraft minecraft = Minecraft.getInstance();
        AbstractContainerMenu open = player.horizonMenu();
        if (open == null) {
            closing();
            return null;
        }
        if (open == menu && minecraft.screen != null) {
            if (minecraft.screen.width != width || minecraft.screen.height != height) minecraft.screen.resize(minecraft, width, height);
            return minecraft.screen;
        }
        closing();
        Screen made = make(player);
        next = null;
        if (made == null) return null;
        Font.again();
        menu = open;
        minecraft.screen = made;
        made.added();
        made.init(minecraft, width, height);
        return made;
    }

    /** The screen made for the menu a player just opened, not shown yet. */
    private static Screen next;
    private static AbstractContainerMenu nextMenu;

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static Screen make(HorizonPlayer player) {
        AbstractContainerMenu open = player.horizonMenu();
        if (next != null && nextMenu == open) return next;
        MenuScreens.ScreenConstructor constructor = SCREENS.get(open.getType());
        if (constructor == null) return null;
        Minecraft.getInstance().player = new LocalPlayer(player);
        next = constructor.create(open, player.getInventory(), player.horizonProvider.getDisplayName());
        nextMenu = open;
        return next;
    }

    /**
     * How large the screen of the menu that player just opened is, its width then its height in 16 bits each: the screen is made then
     * (Mekanism's say it in their constructors), shown at its first frame; 0 when the mod has none, or it can't be made yet.
     */
    public static int size(HorizonPlayer player) {
        if (player.horizonMenu() == null || !has(player.containerMenu)) return 0;
        closing();
        return make(player) instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen ? screen.getXSize() << 16 | screen.getYSize() : 0;
    }

    /** A frame of the screen over the menu that player has open: `ticks` ticks of the client's went by since the last; false when the mod has no screen there. */
    public static boolean frame(HorizonPlayer player, int width, int height, int mouseX, int mouseY, float partialTick, int ticks, int held) {
        Minecraft minecraft = Minecraft.getInstance();
        minecraft.horizonFrame(width, height, partialTick);
        modifiers = held;
        Screen screen = screen(player, width, height);
        if (screen == null) return false;
        for (int i = 0; i < ticks; i++) {
            minecraft.gui.horizonTick();
            screen.tick();
        }
        GuiGraphics graphics = new GuiGraphics(minecraft, new MultiBufferSource.BufferSource());
        minecraft.screen.renderWithTooltip(graphics, mouseX, mouseY, partialTick);
        graphics.flush();
        return true;
    }

    /** What happened: 0 a button pressed, 1 let go, 2 dragged, 3 the wheel, 4 a key pressed, 5 a character typed. Whether the screen took it. */
    public static boolean input(int kind, double mouseX, double mouseY, int which, int scan, double x, double y, int held) {
        Screen screen = Minecraft.getInstance().screen;
        if (screen == null || menu == null) return false;
        modifiers = held;
        passed = false;
        boolean taken = switch (kind) {
            case 0 -> screen.mouseClicked(mouseX, mouseY, which);
            case 1 -> screen.mouseReleased(mouseX, mouseY, which);
            case 2 -> screen.mouseDragged(mouseX, mouseY, which, x, y);
            case 3 -> screen.mouseScrolled(mouseX, mouseY, x, y);
            case 4 -> screen.keyPressed(which, scan, held);
            case 5 -> screen.charTyped((char) which, held);
            default -> false;
        };
        return taken && !passed;
    }

    /** What a menu button's number (Horizon's own way to its server's menu: "menubutton") is, when it is a click on a slot: a bit no menu's own button has, the slot, the click's type, the mouse's button. */
    public static final int CLICK = 1 << 30;

    /** The player clicks a slot of the menu that Horizon has none of: the menu's server's side does it (HorizonBridge.menuClicked). */
    public static void click(int slot, int button, net.minecraft.world.inventory.ClickType type) {
        if (slot < 0 || slot >= 1 << 14 || button < 0 || button >= 1 << 8) return;
        net.minecraft.world.level.HorizonAsk.ask("menubutton " + (CLICK | slot << 12 | type.ordinal() << 8 | button));
    }

    /** Whether it asked to be closed since it was last asked. */
    public static boolean wantsClosing() {
        boolean was = closed;
        closed = false;
        return was;
    }

    /** Horizon closed it: the screen is told. */
    public static void closing() {
        Minecraft minecraft = Minecraft.getInstance();
        Screen screen = minecraft.screen;
        try {
            // Its player and its menu are still there, as in the game: it may send its server a message.
            if (screen != null) screen.removed();
        } finally {
            menu = null;
            closed = false;
            minecraft.screen = null;
        }
    }
}
