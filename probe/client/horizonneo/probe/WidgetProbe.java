package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.HorizonCanvas;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.PlainTextButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** The game's own buttons, sliders, boxes to tick, pictures and texts of a screen: how each is drawn, over it or not, focused, off, and what a click, a drag, a key or the wheel does to it. */
final class WidgetProbe {
    private WidgetProbe() {}

    private static final String SHORT = "Go", LONG = "A text that is far too long for the button it is on, and slides";
    private static final int[] KEYS = {257, 32, 335, 256, 262, 263, 264, 265, 258, 65};

    private static ResourceLocation id(String path) {
        return ResourceLocation.parse("horizonprobe:" + path);
    }

    private static final WidgetSprites PICTURES = new WidgetSprites(id("on"), id("off"), id("on_over"), id("off_over"));

    /** A slider that says what is asked of it. */
    private static final class Slides extends AbstractSliderButton {
        Slides(int x, int y, int width, int height, double value) {
            super(x, y, width, height, Component.literal("at " + value), value);
        }

        @Override
        protected void updateMessage() {
            HorizonCanvas.say("says " + value);
            setMessage(Component.literal("at " + (int) (value * 100)));
        }

        @Override
        protected void applyValue() {
            HorizonCanvas.say("applies " + value);
        }

        double value() {
            return value;
        }

        @Override
        public void playDownSound(net.minecraft.client.sounds.SoundManager sounds) {
            HorizonCanvas.say("sounds");
        }

        void drags(double x, double y, double byX, double byY) {
            onDrag(x, y, byX, byY);
        }
    }

    /** One of its own, whose press is said. */
    private static final class Presses extends AbstractButton {
        Presses(int x, int y, int width, int height, String text) {
            super(x, y, width, height, Component.literal(text));
        }

        @Override
        public void onPress() {
            HorizonCanvas.say("pressed");
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {}

        @Override
        public void playDownSound(net.minecraft.client.sounds.SoundManager sounds) {
            HorizonCanvas.say("sounds");
        }

        void clear(float alpha) {
            setAlpha(alpha);
        }
    }

    private static Button button(String text, int x, int y, int width, int height) {
        return Button.builder(Component.literal(text), b -> HorizonCanvas.say("pressed " + b.getMessage().getString())).bounds(x, y, width, height).build();
    }

    private static String told(AbstractWidget w) {
        return w.getX() + "," + w.getY() + " " + w.getWidth() + "x" + w.getHeight() + " '" + w.getMessage().getString() + "' " + w.active + w.visible + w.isFocused() + w.isHoveredOrFocused() + w.isActive();
    }

    private static void drawn(AbstractWidget w, int mouseX, int mouseY) {
        w.render(HorizonCanvas.graphics(), mouseX, mouseY, 0.5F);
    }

    /** In each of its states: as it is, under the mouse, focused, off, seen through, hidden. */
    private static void states(DrawProbe.Say say, String name, java.util.function.Supplier<AbstractWidget> made) {
        for (int state = 0; state < 32; state++) {
            boolean over = (state & 1) != 0, focused = (state & 2) != 0, off = (state & 4) != 0, clear = (state & 8) != 0, hidden = (state & 16) != 0;
            if (hidden && state > 17) continue;
            say.p("widget " + name + (over ? " over" : "") + (focused ? " focused" : "") + (off ? " off" : "") + (clear ? " clear" : "") + (hidden ? " hidden" : ""), () -> {
                AbstractWidget w = made.get();
                if (focused) w.setFocused(true);
                if (off) w.active = false;
                if (clear) w.setAlpha(0.4F);
                if (hidden) w.visible = false;
                drawn(w, over ? w.getX() + 3 : 0, over ? w.getY() + 3 : 0);
                return told(w);
            });
        }
        say.p("widget " + name + " clicked", () -> {
            StringBuilder b = new StringBuilder();
            for (int button = 0; button < 3; button++) for (boolean off : new boolean[] {false, true}) {
                AbstractWidget w = made.get();
                w.active = !off;
                b.append(w.mouseClicked(w.getX() + 5, w.getY() + 4, button)).append(w.mouseClicked(w.getX() - 1, w.getY() + 4, button)).append(w.mouseReleased(w.getX() + 5, w.getY() + 4, button)).append(' ').append(told(w)).append(';');
            }
            return b;
        });
        say.p("widget " + name + " keys", () -> {
            StringBuilder b = new StringBuilder();
            for (int key : KEYS) for (boolean off : new boolean[] {false, true}) {
                AbstractWidget w = made.get();
                w.setFocused(true);
                w.active = !off;
                b.append(key).append(w.keyPressed(key, 0, 0)).append(w.charTyped('a', 0)).append(' ').append(told(w)).append(';');
            }
            return b;
        });
        say.p("widget " + name + " wheel", () -> {
            AbstractWidget w = made.get();
            return w.mouseScrolled(w.getX() + 5, w.getY() + 5, 0, 1) + told(w) + w.mouseScrolled(w.getX() + 5, w.getY() + 5, 0, -1) + told(w) + w.mouseScrolled(w.getX() + 5, w.getY() + 5, 0, -1) + told(w);
        });
        say.p("widget " + name + " focus", () -> {
            AbstractWidget w = made.get();
            return (w.nextFocusPath(new FocusNavigationEvent.TabNavigation(true)) != null) + " " + w.isMouseOver(w.getX() + 1, w.getY() + 1) + " " + (w.getTooltip() == null) + " " + w.getTabOrderGroup();
        });
    }

    static void ask(DrawProbe.Say say) {
        Font font = HorizonCanvas.minecraft().font;
        states(say, "button", () -> button(SHORT, 10, 20, 60, 20));
        states(say, "button long", () -> button(LONG, 10, 20, 60, 20));
        states(say, "button small", () -> button("ab", 3, 4, 11, 9));
        states(say, "own", () -> new Presses(7, 8, 50, 14, "Own"));
        states(say, "picture", () -> new ImageButton(5, 6, 18, 17, PICTURES, b -> HorizonCanvas.say("pressed " + (b instanceof ImageButton))));
        states(say, "picture text", () -> new ImageButton(18, 17, PICTURES, b -> HorizonCanvas.say("pressed"), Component.literal("words")));
        // Pointed at, the game draws a line under each letter, which the other canvas leaves to Horizon with the text's own style: seen here, not compared.
        for (float clear : new float[] {1, 0.5F, 0}) say.p("widget plain " + clear, () -> {
            PlainTextButton b = new PlainTextButton(5, 6, 60, 12, Component.literal("Plain words"), w -> HorizonCanvas.say("pressed"), font);
            b.setAlpha(clear);
            drawn(b, 0, 0);
            return told(b) + b.keyPressed(257, 0, 0) + b.mouseClicked(7, 8, 0);
        });
        states(say, "slider", () -> new Slides(10, 20, 100, 20, 0.25));
        states(say, "slider full", () -> new Slides(10, 20, 57, 15, 1.0));
        states(say, "ticked", () -> Checkbox.builder(Component.literal("Tick it"), font).pos(4, 5).selected(true).onValueChange((c, v) -> HorizonCanvas.say("now " + v + c.selected())).build());
        states(say, "not ticked", () -> Checkbox.builder(Component.literal(LONG), font).pos(4, 5).maxWidth(90).build());
        states(say, "choice", () -> CycleButton.<String>builder(Component::literal).withValues("one", "two", "three").withInitialValue("two").create(10, 20, 120, 20, Component.literal("Choice"), (b, v) -> HorizonCanvas.say("now " + v + b.getValue())));
        states(say, "choice alone", () -> CycleButton.<String>builder(Component::literal).withValues(List.of("one", "two")).displayOnlyValue().create(10, 20, 60, 20, Component.literal("Choice")));
        states(say, "yes or no", () -> CycleButton.onOffBuilder(true).withTooltip(v -> Tooltip.create(Component.literal("is " + v))).create(10, 20, 120, 20, Component.literal("Lit")));
        states(say, "text", () -> new StringWidget(5, 6, 80, 9, Component.literal("Some words"), font));
        states(say, "text long", () -> new StringWidget(5, 6, 40, 12, Component.literal(LONG), font).setColor(0x112233));
        states(say, "sprite", () -> ImageWidget.sprite(20, 30, id("lone")));
        states(say, "texture", () -> ImageWidget.texture(20, 30, id("textures/lone.png"), 64, 32));

        for (long now : new long[] {0, 250, 1000, 1999, 2500, 3333, 7777, 100_000, 123_456_789L}) {
            say.p("widget slides at " + now, () -> {
                HorizonCanvas.time(now);
                try {
                    drawn(button(LONG, 10, 20, 60, 20), 0, 0);
                    drawn(button("Just a bit too wide", 10, 20, 100, 17), 0, 0);
                    drawn(button("Just a bit too wide", 10, 20, 99, 17), 0, 0);
                    return "";
                } finally {
                    HorizonCanvas.time(5000);
                }
            });
        }
        say.p("widget colours", () -> {
            Button b = button(SHORT, 10, 20, 60, 20);
            StringBuilder out = new StringBuilder();
            for (int color : new int[] {0x123456, 0xFF123456, 0, -1}) {
                b.setFGColor(color);
                b.active = !b.active;
                out.append(Integer.toHexString(b.getFGColor())).append(' ');
                drawn(b, 0, 0);
            }
            b.clearFGColor();
            drawn(b, 0, 0);
            return out;
        });
        say.p("widget button made", () -> {
            Button.OnPress press = b -> HorizonCanvas.say("pressed");
            Button plain = Button.builder(Component.literal("x"), press).build(), at = Button.builder(Component.literal("x"), press).pos(3, 4).size(5, 6).build(), wide = Button.builder(Component.literal("x"), press).width(200).build();
            Button told = Button.builder(Component.literal("x"), press).tooltip(Tooltip.create(Component.literal("why"))).createNarration(s -> s.get().append("!")).build();
            Button other = Button.builder(Component.literal("x"), press).build(b -> new Button(b) {
                @Override
                public void onPress() {
                    HorizonCanvas.say("its own");
                    super.onPress();
                }
            });
            other.onPress();
            plain.onClick(1, 2);
            return told(plain) + "|" + told(at) + "|" + told(wide) + "|" + (told.getTooltip() != null) + told(told) + "|" + told(other) + Button.SMALL_WIDTH + " " + Button.DEFAULT_WIDTH + " " + Button.BIG_WIDTH + " " + Button.DEFAULT_HEIGHT + " " + Button.DEFAULT_SPACING;
        });
        say.p("widget sprites", () -> {
            WidgetSprites two = new WidgetSprites(id("a"), id("b")), three = new WidgetSprites(id("a"), id("b"), id("c"));
            StringBuilder b = new StringBuilder(two + " " + three + " " + two.equals(new WidgetSprites(id("a"), id("a"), id("b"), id("b"))) + (two.hashCode() == new WidgetSprites(id("a"), id("a"), id("b"), id("b")).hashCode()));
            for (WidgetSprites s : new WidgetSprites[] {two, three, PICTURES}) for (int i = 0; i < 4; i++) b.append(' ').append(s.get((i & 1) != 0, (i & 2) != 0));
            return b;
        });
        slides(say);
        choices(say, font);
        texts(say, font);
    }

    private static void slides(DrawProbe.Say say) {
        for (double value : new double[] {0, 0.001, 0.5, 0.999, 1, 1.5, -0.5}) {
            say.p("widget slider at " + value, () -> {
                Slides s = new Slides(10, 20, 101, 20, value);
                drawn(s, 0, 0);
                StringBuilder b = new StringBuilder();
                for (double x : new double[] {10, 13.9, 14, 20, 60, 107, 108, 111}) b.append(s.mouseClicked(x, 25, 0)).append(s.value()).append(' ');
                s.drags(50, 22, 3, 1);
                b.append(s.value());
                drawn(s, 50, 22);
                s.onRelease(50, 22);
                return b;
            });
        }
        say.p("widget slider by keys", () -> {
            StringBuilder b = new StringBuilder();
            for (int width : new int[] {100, 9, 200}) {
                Slides s = new Slides(10, 20, width, 20, 0.5);
                s.setFocused(true);
                // Enter first lets the arrows move it, and then again no more.
                for (int key : new int[] {263, 262, 257, 263, 263, 262, 264, 257, 262, 32, 262, 335, 262}) b.append(key).append(s.keyPressed(key, 0, 0)).append(s.value()).append(' ');
                drawn(s, 0, 0);
                s.setFocused(false);
                drawn(s, 0, 0);
            }
            return b;
        });
        for (net.minecraft.client.InputType last : net.minecraft.client.InputType.values()) {
            say.p("widget slider focused by " + last, () -> {
                HorizonCanvas.minecraft().setLastInputType(last);
                try {
                    Slides s = new Slides(10, 20, 100, 20, 0.5);
                    s.setFocused(true);
                    drawn(s, 0, 0);
                    boolean moves = s.keyPressed(262, 0, 0);
                    return moves + " " + s.value();
                } finally {
                    HorizonCanvas.minecraft().setLastInputType(net.minecraft.client.InputType.NONE);
                }
            });
        }
    }

    private static void choices(DrawProbe.Say say, Font font) {
        say.p("widget choice goes round", () -> {
            CycleButton<Integer> b = CycleButton.<Integer>builder(i -> Component.literal("n" + i)).withValues(1, 2, 3).create(0, 0, 100, 20, Component.literal("Of"), (c, v) -> HorizonCanvas.say("now " + v));
            StringBuilder out = new StringBuilder(told(b));
            for (int i = 0; i < 4; i++) {
                b.onPress();
                out.append(b.getValue()).append(told(b));
            }
            HorizonCanvas.down(340);
            try {
                for (int i = 0; i < 4; i++) {
                    b.onPress();
                    out.append(b.getValue());
                }
            } finally {
                HorizonCanvas.down();
            }
            for (double by : new double[] {1, 2, -1, -3, 0, 0.5}) out.append(b.mouseScrolled(5, 5, 0, by)).append(b.getValue());
            b.setValue(9);
            out.append(b.getValue()).append(told(b));
            b.onPress();
            return out.append(b.getValue());
        });
        say.p("widget choice of two lists", () -> {
            boolean[] other = {false};
            CycleButton<String> b = CycleButton.<String>builder(Component::literal).withValues(() -> other[0], List.of("a", "b"), List.of("x", "y", "z")).create(0, 0, 100, 20, Component.literal("Of"));
            StringBuilder out = new StringBuilder(told(b));
            for (int i = 0; i < 6; i++) {
                other[0] = i > 2;
                b.onPress();
                out.append(b.getValue());
            }
            return out;
        });
        say.p("widget choice with alt", () -> {
            CycleButton<String> b = CycleButton.<String>builder(Component::literal).withValues(List.of("a", "b"), List.of("x", "y", "z")).create(0, 0, 100, 20, Component.literal("Of"));
            StringBuilder out = new StringBuilder(told(b) + CycleButton.DEFAULT_ALT_LIST_SELECTOR.getAsBoolean());
            for (int[] keys : new int[][] {{}, {342}, {346}, {342, 340}}) {
                HorizonCanvas.down(keys);
                try {
                    b.onPress();
                    out.append(CycleButton.DEFAULT_ALT_LIST_SELECTOR.getAsBoolean()).append(b.getValue());
                } finally {
                    HorizonCanvas.down();
                }
            }
            return out;
        });
        say.p("widget choice made", () -> {
            StringBuilder out = new StringBuilder();
            CycleButton<Boolean> on = CycleButton.onOffBuilder().create(Component.literal("Is it"), (b, v) -> HorizonCanvas.say("now " + v)), named = CycleButton.booleanBuilder(Component.literal("aye"), Component.literal("nay")).withInitialValue(false).create(1, 2, 50, 20, Component.literal("Is it"));
            CycleButton<Boolean> off = CycleButton.onOffBuilder(false).withCustomNarration(b -> Component.literal("said")).create(1, 2, 150, 20, Component.literal("Is it"));
            for (CycleButton<Boolean> b : List.of(on, named, off)) {
                out.append(told(b)).append(b.createDefaultNarrationMessage()).append(b.getValue());
                b.onPress();
                out.append(told(b)).append(b.getValue()).append('|');
            }
            return out;
        });
        say.p("widget choice of none", () -> CycleButton.<String>builder(Component::literal).withValues(List.of()).create(0, 0, 10, 10, Component.literal("x")));
        say.p("widget choice of none given", () -> CycleButton.<String>builder(Component::literal).create(0, 0, 10, 10, Component.literal("x")));
        say.p("widget choice not of them", () -> told(CycleButton.<String>builder(Component::literal).withValues("a", "b").withInitialValue("c").create(0, 0, 10, 10, Component.literal("x"))));
        say.p("widget tick made", () -> {
            StringBuilder out = new StringBuilder(Checkbox.getBoxSize(font) + " ");
            for (String text : new String[] {"", "a", "Tick it", LONG}) for (int most : new int[] {0, 30, 60, 400}) {
                Checkbox.Builder b = Checkbox.builder(Component.literal(text), font).pos(1, 2);
                if (most > 0) b.maxWidth(most);
                Checkbox c = b.tooltip(Tooltip.create(Component.literal("why"))).build();
                out.append(told(c)).append(c.selected()).append(c.getTooltip() != null);
                c.onPress();
                out.append(c.selected()).append('|');
            }
            return out;
        });
    }

    private static void texts(DrawProbe.Say say, Font font) {
        for (int width : new int[] {20, 33, 80, 81}) {
            say.p("widget texts " + width, () -> {
                List<StringWidget> all = new ArrayList<>(List.of(new StringWidget(3, 4, width, 9, Component.literal("Words"), font), new StringWidget(3, 4, width, 20, Component.literal("Words"), font).alignLeft(),
                        new StringWidget(3, 4, width, 20, Component.literal("Words"), font).alignRight(), new StringWidget(3, 4, width, 21, Component.literal("Words"), font).alignCenter().setColor(0x8000FF00)));
                StringBuilder out = new StringBuilder();
                for (StringWidget w : all) {
                    drawn(w, 0, 0);
                    out.append(told(w)).append('|');
                }
                return out;
            });
        }
        say.p("widget text cut", () -> {
            net.minecraft.network.chat.MutableComponent parts = Component.literal("One ").append(Component.literal("bold ").withStyle(net.minecraft.ChatFormatting.BOLD)).append(Component.literal("and red").withStyle(net.minecraft.ChatFormatting.RED));
            StringBuilder out = new StringBuilder();
            for (int most : new int[] {-3, 0, 4, 5, 6, 18, 22, 23, 24, 29, 30, 55, 60, 61, 90, 300}) out.append(most).append(':').append(font.substrByWidth(parts, most).getString()).append(font.width(font.substrByWidth(parts, most))).append('|');
            return out;
        });
        say.p("widget styles merged", () -> {
            StringBuilder out = new StringBuilder();
            net.minecraft.network.chat.Style red = net.minecraft.network.chat.Style.EMPTY.withColor(net.minecraft.ChatFormatting.RED), bold = net.minecraft.network.chat.Style.EMPTY.withBold(true);
            for (net.minecraft.network.chat.Style own : List.of(net.minecraft.network.chat.Style.EMPTY, red, bold, red.withBold(false)))
                for (net.minecraft.network.chat.Style under : List.of(net.minecraft.network.chat.Style.EMPTY, red, bold, bold.withColor(net.minecraft.ChatFormatting.BLUE))) out.append(net.minecraft.network.chat.ComponentUtils.mergeStyles(Component.literal("x").setStyle(own), under)).append(' ');
            return out;
        });
        say.p("widget texts made", () -> told(new StringWidget(Component.literal("Words"), font)) + told(new StringWidget(30, 9, Component.literal("Words"), font)) + told(ImageWidget.sprite(3, 4, id("x"))) + ImageWidget.sprite(3, 4, id("x")).isActive());
    }

    static final Set<String> NONE = Set.of();
}
