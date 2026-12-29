package net.minecraft.network.chat;

/** The stand-in for the game's CommonComponents: those of plain text (observed, `standins --horizon-src`). */
public class CommonComponents {
    public static final Component EMPTY = Component.empty();
    public static final Component NEW_LINE = Component.literal("\n");
    public static final Component ELLIPSIS = Component.literal("...");
    public static final Component SPACE = Component.literal(" ");
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final Component OPTION_ON = named("options.on");
    public static final Component OPTION_OFF = named("options.off");
    public static final Component GUI_DONE = named("gui.done");
    public static final Component GUI_CANCEL = named("gui.cancel");
    public static final Component GUI_YES = named("gui.yes");
    public static final Component GUI_NO = named("gui.no");
    public static final Component GUI_OK = named("gui.ok");
    public static final Component GUI_PROCEED = named("gui.proceed");
    public static final Component GUI_CONTINUE = named("gui.continue");
    public static final Component GUI_BACK = named("gui.back");
    public static final Component GUI_TO_TITLE = named("gui.toTitle");
    public static final Component GUI_ACKNOWLEDGE = named("gui.acknowledge");
    public static final Component GUI_OPEN_IN_BROWSER = named("chat.link.open");
    public static final Component GUI_COPY_LINK_TO_CLIPBOARD = named("gui.copy_link_to_clipboard");
    public static final Component GUI_DISCONNECT = named("menu.disconnect");
    public static final Component TRANSFER_CONNECT_FAILED = named("connect.failed.transfer");
    public static final Component CONNECT_FAILED = named("connect.failed");
    public static final Component NARRATION_SEPARATOR = Component.literal(". ");

    public CommonComponents() {}

    public static Component optionStatus(boolean isEnabled) {
        return isEnabled ? OPTION_ON : OPTION_OFF;
    }

    public static MutableComponent optionStatus(Component message, boolean composed) {
        return Component.translatable(composed ? "options.on.composed" : "options.off.composed", message);
    }

    public static MutableComponent optionNameValue(Component caption, Component valueMessage) {
        return Component.translatable("options.generic_value", caption, valueMessage);
    }

    public static MutableComponent space() {
        return Component.literal(" ");
    }

    private static Component named(String key) {
        return Component.translatable(key);
    }
}
