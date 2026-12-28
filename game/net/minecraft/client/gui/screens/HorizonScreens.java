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
 * program here. But where the mod's client keeps something in its menu that the server's hasn't (`own`), the client has a menu of its own, made as the game's client makes it. One screen is open at a time.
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

    /** Whether the screen is one the mod's client opened by itself, over no menu: Horizon has one of the mod's own for those ("openscreen", "closescreen"). */
    private static boolean free;

    /** The mod changes its screen for another of its own, or none. */
    public static void set(Screen screen) {
        Minecraft minecraft = Minecraft.getInstance();
        if (screen == null) {
            if (free) {
                closing();
                net.minecraft.world.level.HorizonAsk.ask("closescreen");
            } else if (menu != null) close();
            return;
        }
        if (menu == null && !free) {
            // Over nothing: not when something else of Horizon's is open, which it says.
            if (!"true".equals(net.minecraft.world.level.HorizonAsk.ask("openscreen"))) return;
            free = true;
        }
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

    /** Whether the screen is all there is of it, Horizon drawing nothing of its own behind: over no menu, or over one it shows nothing of. */
    public static boolean whole() {
        return free || menu != null && alone(menu);
    }

    /** Whether Horizon shows nothing of a menu, which the mod's own screen is all of: one with no block of the mod's under it (HorizonBridge.menuLayout). */
    public static boolean alone(AbstractContainerMenu menu) {
        return player() instanceof HorizonPlayer player && player.horizonAlone != null && (player.horizonAlone == menu || clients(player.horizonAlone) == menu);
    }

    /** Which of the mod's menus its client has one of its own for. */
    private static final java.util.List<java.util.function.Predicate<AbstractContainerMenu>> OWN = new java.util.ArrayList<>();

    /** The mod's glue: those menus' client keeps in its own menu what the server's hasn't (Mekanism's QIO viewers: what their frequency holds, sorted and searched). */
    public static void own(java.util.function.Predicate<AbstractContainerMenu> which) {
        OWN.add(which);
    }

    /** The server's menu whose client has one of its own now, its player's there (LocalPlayer.containerMenu); null when none has. */
    private static AbstractContainerMenu owned;

    /** The client's own menu of one its server has open; null when it has none: its screen is over that very one. */
    public static AbstractContainerMenu clients(AbstractContainerMenu open) {
        LocalPlayer player = Minecraft.getInstance().player;
        return open == null || owned != open || player == null ? null : player.containerMenu;
    }

    /** The menu a client shows of the one its server opened: that one, or its own, as the game's client makes it: by the menu's type, of what the opener wrote (ServerPlayer.openMenu). */
    private static AbstractContainerMenu shown(HorizonPlayer player, LocalPlayer client, AbstractContainerMenu open) {
        owned = null;
        // On another game's server it is its own already.
        if (net.neoforged.neoforge.network.registration.HorizonPayloads.away) return open;
        for (java.util.function.Predicate<AbstractContainerMenu> which : OWN) {
            if (!which.test(open)) continue;
            net.minecraft.network.RegistryFriendlyByteBuf buffer = new net.minecraft.network.RegistryFriendlyByteBuf(new net.minecraft.network.FriendlyByteBuf(null), net.minecraft.core.HorizonAccess.INSTANCE);
            if (player.horizonWrites != null) player.horizonWrites.accept(buffer);
            client.containerMenu = open.getType().create(open.containerId, client.getInventory(), buffer);
            owned = open;
            return client.containerMenu;
        }
        return open;
    }

    /** What the server's menu holds since, in the slots but the player's, which are the same. */
    private static void follow() {
        AbstractContainerMenu own = clients(menu);
        if (own == null) return;
        for (int i = 0; i < own.slots.size() && i < menu.slots.size(); i++) {
            net.minecraft.world.inventory.Slot slot = own.slots.get(i), theirs = menu.slots.get(i);
            if (theirs.container instanceof net.minecraft.world.entity.player.Inventory) continue;
            net.minecraft.world.item.ItemStack now = theirs.getItem();
            if (!net.minecraft.world.item.ItemStack.matches(slot.getItem(), now)) slot.set(now.copy());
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
            if (free && minecraft.screen != null) {
                if (minecraft.screen.width != width || minecraft.screen.height != height) minecraft.screen.resize(minecraft, width, height);
                return minecraft.screen;
            }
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
        LocalPlayer client = new LocalPlayer(player);
        Minecraft.getInstance().player = client;
        AbstractContainerMenu shown = shown(player, client, open);
        next = constructor.create(shown, shown == open ? player.getInventory() : client.getInventory(), player.horizonProvider.getDisplayName());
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
        follow();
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
        if (screen == null || menu == null && !free) return false;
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
    private static final int OUTSIDE = (1 << 14) - 1;

    /** The player clicks a slot of the menu that Horizon has none of (-999: beside them all), the menu's server's side does it (HorizonBridge.menuClicked, menuClick). */
    public static void click(int slot, int button, net.minecraft.world.inventory.ClickType type) {
        if (slot == -999) slot = OUTSIDE;
        if (slot < 0 || slot >= 1 << 14 || button < 0 || button >= 1 << 8) return;
        int number = CLICK | slot << 12 | type.ordinal() << 8 | button;
        LocalPlayer player = Minecraft.getInstance().player;
        boolean afar = net.neoforged.neoforge.network.registration.HorizonPayloads.away && player != null && alone(player.horizonServers().containerMenu);
        net.minecraft.world.level.HorizonAsk.ask((afar ? "payloadup !press\n" : "menubutton ") + number);
    }

    /** Whether it asked to be closed since it was last asked. */
    public static boolean wantsClosing() {
        boolean was = closed;
        closed = false;
        return was;
    }

    /** The menu the screen that is open is over; null when it is over none. */
    public static AbstractContainerMenu over() {
        return menu;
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
            // One made for the menu just opened, not shown yet, keeps its own (`next`).
            if (next == null) owned = null;
            closed = free = false;
            minecraft.screen = null;
        }
    }
}
