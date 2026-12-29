package horizonneo.probe;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.client.InputType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.HorizonCanvas;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.tooltip.BelowOrAboveWidgetTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.MenuTooltipPositioner;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector2ic;

/**
 * What the game's client classes answer that a mod's own screens stand on, asked of the game's (as a library: no window, no game
 * started) and of the stand-ins alike, what they draw written down by a canvas of each side (HorizonCanvas). `standins --client`
 * compares the answers, line by line.
 */
public final class ClientProbe {
    private ClientProbe() {}

    private static void p(String key, Callable<Object> call) {
        HorizonCanvas.said();
        String value;
        try {
            value = String.valueOf(call.call());
        } catch (Throwable e) {
            if (key.equals(System.getProperty("horizonprobe.trace"))) e.printStackTrace();
            value = "threw " + e.getClass().getName();
        }
        System.out.println((key + ": " + value + HorizonCanvas.said()).replace("\n", "\\n"));
    }

    private static void say(String line) {
        HorizonCanvas.say(line);
    }

    /** An element that says what it is told. */
    private static class Element extends AbstractWidget {
        final String name;

        Element(String name, int x, int y, int width, int height) {
            super(x, y, width, height, Component.literal(name));
            this.name = name;
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            say(name + " drawn " + mouseX + "," + mouseY + " " + partialTick + " " + isHovered() + isHovered);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {}

        @Override
        public void onClick(double x, double y) {
            say(name + " clicked " + x + "," + y);
            super.onClick(x, y);
        }

        @Override
        public void onRelease(double x, double y) {
            say(name + " released " + x + "," + y);
            super.onRelease(x, y);
        }

        @Override
        protected void onDrag(double x, double y, double dragX, double dragY) {
            say(name + " dragged " + x + "," + y + " by " + dragX + "," + dragY);
            super.onDrag(x, y, dragX, dragY);
        }

        @Override
        public void playDownSound(net.minecraft.client.sounds.SoundManager sounds) {
            say(name + " sounds");
        }

        @Override
        protected boolean isValidClickButton(int button) {
            say(name + " takes " + button + "?");
            return super.isValidClickButton(button);
        }

        @Override
        public void setFocused(boolean focused) {
            say(name + " focused " + focused);
            super.setFocused(focused);
        }

        int packed() {
            return packedFGColor;
        }

        float alpha() {
            return alpha;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static final class Holder extends AbstractContainerEventHandler {
        final List<GuiEventListener> kids = new ArrayList<>();

        Holder(GuiEventListener... kids) {
            this.kids.addAll(List.of(kids));
        }

        @Override
        public List<? extends GuiEventListener> children() {
            return kids;
        }

        @Override
        public String toString() {
            return "holder";
        }
    }

    private static String path(ComponentPath path) {
        if (path == null) return "none";
        return path instanceof ComponentPath.Path p ? "path(" + p.component() + ", " + path(p.childPath()) + ")" : "leaf(" + path.component() + ")";
    }

    private static String rect(ScreenRectangle r) {
        return r == null ? "none" : r.left() + "," + r.top() + " " + r.width() + "x" + r.height();
    }

    private static String matrix(PoseStack s) {
        Matrix4f m = s.last().pose();
        return m.m00() + " " + m.m01() + " " + m.m02() + " " + m.m03() + " " + m.m10() + " " + m.m11() + " " + m.m12() + " " + m.m13() + " " + m.m20() + " " + m.m21() + " " + m.m22() + " " + m.m23() + " " + m.m30() + " " + m.m31()
                + " " + m.m32() + " " + m.m33();
    }

    public static void main(String[] args) throws Exception {
        HorizonCanvas.start();
        rectangles();
        poses();
        drawing();
        elements();
        holders();
        tooltips();
        screens();
        fields();
        others();
    }

    private static void rectangles() {
        int[][] some = {{3, 4, 10, 20}, {12, 23, 5, 5}, {13, 24, 5, 5}, {0, 0, 3, 4}, {5, 6, 100, 2}, {50, 6, 1, 2}, {0, 0, 0, 0}, {-5, -6, 10, 10}, {3, 4, 0, 20}};
        for (int[] a : some) {
            ScreenRectangle r = new ScreenRectangle(a[0], a[1], a[2], a[3]);
            p("rectangle " + rect(r), () -> r + " " + r.right() + " " + r.bottom() + " " + r.position() + " " + r.getCenterInAxis(ScreenAxis.HORIZONTAL) + " " + r.getCenterInAxis(ScreenAxis.VERTICAL) + " " + r.getLength(ScreenAxis.HORIZONTAL) + " "
                    + r.getLength(ScreenAxis.VERTICAL) + " " + r.containsPoint(3, 4) + r.containsPoint(13, 4) + r.containsPoint(12, 23) + r.containsPoint(12, 24) + " " + r.equals(new ScreenRectangle(new ScreenPosition(a[0], a[1]), a[2], a[3])));
            for (ScreenDirection d : ScreenDirection.values()) p("rectangle " + rect(r) + " " + d, () -> rect(r.step(d)) + " " + r.getBoundInDirection(d) + " " + rect(r.getBorder(d)));
            for (int[] b : some) {
                ScreenRectangle o = new ScreenRectangle(b[0], b[1], b[2], b[3]);
                p("rectangle " + rect(r) + " and " + rect(o), () -> r.overlaps(o) + " " + r.overlapsInAxis(o, ScreenAxis.HORIZONTAL) + r.overlapsInAxis(o, ScreenAxis.VERTICAL) + " " + rect(r.intersection(o)));
            }
        }
        p("rectangle of an axis", () -> rect(ScreenRectangle.of(ScreenAxis.HORIZONTAL, 1, 2, 3, 4)) + " " + rect(ScreenRectangle.of(ScreenAxis.VERTICAL, 1, 2, 3, 4)) + " " + rect(ScreenRectangle.empty()) + " " + ScreenPosition.of(ScreenAxis.HORIZONTAL, 1, 2)
                + ScreenPosition.of(ScreenAxis.VERTICAL, 1, 2) + " " + new ScreenPosition(5, 6).getCoordinate(ScreenAxis.HORIZONTAL) + new ScreenPosition(5, 6).getCoordinate(ScreenAxis.VERTICAL));
        for (ScreenDirection d : ScreenDirection.values()) {
            p("direction " + d, () -> d.getAxis() + " " + d.getOpposite() + " " + d.isPositive() + " " + d.isAfter(3, 2) + d.isBefore(3, 2) + d.isAfter(2, 2) + d.isBefore(2, 2) + " " + new FocusNavigationEvent.ArrowNavigation(d) + " "
                    + new FocusNavigationEvent.ArrowNavigation(d).getVerticalDirectionForInitialFocus());
        }
        for (ScreenAxis a : ScreenAxis.values()) p("axis " + a, () -> a.orthogonal() + " " + a.getPositive() + " " + a.getNegative() + " " + a.getDirection(true) + " " + a.getDirection(false));
        p("tab", () -> new FocusNavigationEvent.TabNavigation(true) + " " + new FocusNavigationEvent.TabNavigation(true).getVerticalDirectionForInitialFocus() + " " + new FocusNavigationEvent.TabNavigation(false).getVerticalDirectionForInitialFocus() + " "
                + new FocusNavigationEvent.InitialFocus().getVerticalDirectionForInitialFocus());
        p("rect2i", () -> {
            Rect2i r = new Rect2i(1, 2, 3, 4);
            Rect2i i = r.intersect(new Rect2i(2, 3, 10, 10));
            String met = i.getX() + "," + i.getY() + " " + i.getWidth() + "x" + i.getHeight() + " " + (i == r);
            Rect2i none = r.intersect(new Rect2i(20, 30, 1, 1));
            met += " " + none.getX() + "," + none.getY() + " " + none.getWidth() + "x" + none.getHeight() + " " + (none == r);
            r.setX(7);
            r.setHeight(9);
            return met + " " + new Rect2i(1, 2, 3, 4).contains(1, 2)
                    + new Rect2i(1, 2, 3, 4).contains(4, 6) + new Rect2i(1, 2, 3, 4).contains(5, 6) + new Rect2i(1, 2, 3, 4).contains(4, 7) + new Rect2i(1, 2, 3, 4).contains(0, 2) + " " + r.getX() + " " + r.getHeight();
        });
        p("keys that press", () -> {
            StringBuilder s = new StringBuilder();
            for (int i = -1; i < 400; i++) if (CommonInputs.selected(i)) s.append(i).append(' ');
            return s;
        });
    }

    private static void poses() {
        PoseStack s = new PoseStack();
        p("pose", () -> matrix(s) + " " + s.clear());
        p("pose moved", () -> {
            s.translate(3.0F, 4.0F, 5.0F);
            return matrix(s);
        });
        p("pose scaled", () -> {
            s.pushPose();
            s.scale(2.0F, 3.0F, 4.0F);
            s.translate(1.0F, 1.0F, 1.0F);
            return matrix(s) + " " + s.clear();
        });
        p("pose scaled again", () -> {
            s.pushPose();
            s.scale(0.7F, 0.3F, -1.0F);
            s.translate(0.1, 0.2, 0.3);
            s.translate(10.3F, -5.7F, 1.0E-3F);
            return matrix(s) + " " + s.clear();
        });
        p("pose back", () -> {
            s.popPose();
            s.popPose();
            return matrix(s) + " " + s.clear();
        });
        p("pose by doubles", () -> {
            s.translate(0.1, 0.2, 0.3);
            return matrix(s);
        });
        p("pose emptied", () -> {
            PoseStack t = new PoseStack();
            t.popPose();
            say("popped " + t.clear());
            return t.last();
        });
    }

    private static final ResourceLocation TEXTURE = ResourceLocation.parse("a:gui/x.png");

    private static void drawing() {
        GuiGraphics g = HorizonCanvas.graphics();
        Font font = HorizonCanvas.minecraft().font;
        draws("fill", g, () -> g.fill(3, 4, 10, 12, 0x80102030));
        draws("fill inverted", g, () -> g.fill(10, 12, 3, 4, 0x80102030));
        draws("fill deeper", g, () -> g.fill(3, 4, 10, 12, 7, 0xFF102030));
        draws("fill over", g, () -> g.fill(RenderType.guiOverlay(), 3, 4, 10, 12, 0xFF102030));
        for (int[] l : new int[][] {{3, 8, 5}, {8, 3, 5}, {3, 3, 5}}) {
            draws("line across " + l[0] + " " + l[1], g, () -> g.hLine(l[0], l[1], l[2], -1));
            draws("line down " + l[0] + " " + l[1], g, () -> g.vLine(l[2], l[0], l[1], -1));
        }
        draws("outline", g, () -> g.renderOutline(3, 5, 9, 8, -1));
        draws("gradient", g, () -> g.fillGradient(3, 4, 10, 12, 0xFF000001, 0x80000002));
        draws("gradient deeper", g, () -> g.fillGradient(3, 4, 10, 12, 9, 0xFF000001, 0x80000002));
        draws("texture by six", g, () -> g.blit(TEXTURE, 3, 4, 5, 6, 7, 8));
        draws("texture part", g, () -> g.blit(TEXTURE, 3, 4, 5.0F, 6.0F, 7, 8, 32, 64));
        draws("texture part of thirds", g, () -> g.blit(TEXTURE, 3, 4, 5.5F, 6.25F, 7, 8, 33, 77));
        draws("texture part stretched", g, () -> g.blit(TEXTURE, 3, 4, 20, 30, 5.0F, 6.0F, 7, 8, 32, 64));
        draws("texture part deeper", g, () -> g.blit(TEXTURE, 3, 4, 9, 5.0F, 6.0F, 7, 8, 32, 64));
        draws("sprite", g, () -> g.blitSprite(TEXTURE, 3, 4, 7, 8));
        draws("sprite deeper", g, () -> g.blitSprite(TEXTURE, 3, 4, 9, 7, 8));
        draws("moved and scaled", g, () -> {
            g.pose().pushPose();
            g.pose().translate(1.5F, 2.0F, 30.0F);
            g.pose().scale(0.5F, 0.5F, 1.0F);
            g.fill(3, 4, 10, 12, -1);
            g.blit(TEXTURE, 3, 4, 5.0F, 6.0F, 7, 8, 32, 64);
            g.drawString(font, "ab", 3, 4, -1, false);
            g.pose().popPose();
        });
        for (int color : new int[] {0x404040, 0x00FFFFFF, 0x03FFFFFF, 0x04FFFFFF, 0x80FFFFFF, -1}) {
            draws("text " + Integer.toHexString(color), g, () -> say("then at " + g.drawString(font, "a", 10, 20, color, false)));
        }
        draws("text with a shadow", g, () -> say("then at " + g.drawString(font, "ab", 10, 20, 0x808080)));
        draws("text of a component", g, () -> say("then at " + g.drawString(font, Component.literal("a").append(Component.literal("b i")), 10, 20, -1, false)));
        draws("text between pixels", g, () -> say("then at " + g.drawString(font, Component.literal("ab").getVisualOrderText(), 10.5F, 20.25F, -1, false) + " " + g.drawString(font, Component.literal("ab").getVisualOrderText(), 10.5F, 20.25F, -1, true)));
        draws("text in the middle", g, () -> g.drawCenteredString(font, "abc", 100, 20, -1));
        draws("text of a component in the middle", g, () -> g.drawCenteredString(font, Component.literal("ab"), 100, 20, -1));
        draws("no text", g, () -> say(g.drawString(font, "", 10, 20, -1, false) + " " + g.drawString(font, "", 10, 20, -1, true) + " " + g.drawString(font, (String) null, 10, 20, -1, true)));
        draws("text over several lines", g, () -> g.drawWordWrap(font, Component.literal("aaa bbb ccc ddd"), 5, 6, 45, -1));
        p("a text's order", () -> {
            var text = Component.literal("ab");
            var first = text.getVisualOrderText();
            String s = (first == text.getVisualOrderText()) + " " + font.width(first);
            text.append("c");
            return s + " " + font.width(text) + " " + font.width(text.getVisualOrderText()) + " " + (first == text.getVisualOrderText()) + " " + font.width(text.copy().getVisualOrderText());
        });
        p("font", () -> font.lineHeight + " " + font.isBidirectional() + " " + font.width("abc") + " " + font.width("a i") + " " + font.width("") + " " + font.width(Component.literal("abc").append("i")) + " " + font.width(Component.literal("abc").getVisualOrderText()));
        for (String s : new String[] {"aaa bbb ccc ddd", "a", "", "aaaaaaaaaaaaaaaaaaaa", "a\n\nb", "aaa bbbbbbbbbbbbbbb c"}) {
            p("lines of '" + s + "'", () -> {
                List<FormattedCharSequence> lines = font.split(Component.literal(s), 45);
                StringBuilder w = new StringBuilder();
                for (FormattedCharSequence l : lines) w.append(' ').append(font.width(l));
                return lines.size() + w.toString() + " " + font.wordWrapHeight(Component.literal(s), 45) + " " + font.wordWrapHeight(s, 45);
            });
        }
        for (int w : new int[] {-3, 0, 5, 6, 18, 20, 100}) p("first letters in " + w, () -> font.plainSubstrByWidth("abcdef", w) + "|" + font.plainSubstrByWidth("abcdef", w, false) + "|" + font.plainSubstrByWidth("abcdef", w, true));
    }

    private static void draws(String key, GuiGraphics g, Runnable draw) {
        p("draws " + key, () -> {
            draw.run();
            g.flush();
            return "";
        });
    }

    private static void elements() {
        GuiGraphics g = HorizonCanvas.graphics();
        p("element", () -> {
            Element w = new Element("w", 3, 4, 20, 10);
            return w.getX() + " " + w.getY() + " " + w.getWidth() + " " + w.getHeight() + " " + w.getRight() + " " + w.getBottom() + " " + w.active + w.visible + w.isActive() + w.isFocused() + w.isHovered() + w.isHoveredOrFocused() + " " + w.getFGColor()
                    + " " + w.packed() + " " + w.getTabOrderGroup() + " " + rect(w.getRectangle()) + " " + w.narrationPriority() + " " + w.getTooltip() + " " + w.alpha();
        });
        p("element's colours", () -> {
            Element w = new Element("w", 3, 4, 20, 10);
            w.active = false;
            String s = "" + w.getFGColor();
            w.setFGColor(77);
            s += " " + w.getFGColor() + " " + w.packed();
            w.clearFGColor();
            return s + " " + w.getFGColor() + " " + w.packed();
        });
        for (int off = 0; off < 3; off++) {
            boolean active = off != 1, visible = off != 2;
            p("element under the mouse, active " + active + " visible " + visible, () -> {
                Element w = new Element("w", 3, 4, 20, 10);
                w.active = active;
                w.visible = visible;
                w.render(g, 5, 6, 0.5F);
                String s = "" + w.isMouseOver(3, 4) + w.isMouseOver(2.99, 4) + w.isMouseOver(22.99, 13.99) + w.isMouseOver(23, 4) + w.isMouseOver(3, 14) + " " + w.isActive() + w.isHovered() + w.isHoveredOrFocused();
                s += " " + w.mouseClicked(5, 6, 0) + w.mouseClicked(5, 6, 1) + w.mouseClicked(1, 1, 0) + " " + w.mouseReleased(1, 2, 0) + w.mouseReleased(1, 2, 1) + " " + w.mouseDragged(1, 2, 0, 3, 4) + w.mouseDragged(1, 2, 1, 3, 4) + " "
                        + w.mouseScrolled(5, 6, 1, 1) + w.keyPressed(32, 0, 0) + w.keyReleased(32, 0, 0) + w.charTyped('c', 0) + " " + w.narrationPriority() + " " + path(w.nextFocusPath(new FocusNavigationEvent.TabNavigation(true)));
                w.render(g, 23, 6, 0.5F);
                w.setFocused(true);
                return s + " " + w.isHovered() + w.isHoveredOrFocused() + " " + w.narrationPriority() + " " + path(w.nextFocusPath(new FocusNavigationEvent.TabNavigation(true))) + " " + path(w.getCurrentFocusPath());
            });
        }
        p("element moved", () -> {
            Element w = new Element("w", 3, 4, 20, 10);
            w.setX(30);
            w.setY(40);
            w.setWidth(5);
            w.setHeight(6);
            String s = rect(w.getRectangle());
            w.setPosition(1, 2);
            w.setSize(7, 8);
            s += " " + rect(w.getRectangle());
            w.setRectangle(1, 2, 3, 4);
            w.setTabOrderGroup(4);
            w.visitWidgets(x -> say("visited " + x));
            return s + " " + rect(w.getRectangle()) + " " + w.getTabOrderGroup();
        });
        p("listener", () -> {
            GuiEventListener l = new GuiEventListener() {
                @Override
                public void setFocused(boolean focused) {}

                @Override
                public boolean isFocused() {
                    return false;
                }
            };
            l.mouseMoved(1, 2);
            return "" + l.mouseClicked(0, 0, 0) + l.mouseReleased(0, 0, 0) + l.mouseDragged(0, 0, 0, 0, 0) + l.mouseScrolled(0, 0, 0, 0) + l.keyPressed(0, 0, 0) + l.keyReleased(0, 0, 0) + l.charTyped('a', 0) + l.isMouseOver(0, 0) + " " + l.nextFocusPath(null)
                    + " " + l.getCurrentFocusPath() + " " + rect(l.getRectangle()) + " " + l.getTabOrderGroup();
        });
    }

    private static void holders() {
        p("holder", () -> {
            Holder h = new Holder(new Element("x", 0, 0, 10, 10), new Element("y", 5, 5, 10, 10));
            return h.getFocused() + " " + h.isDragging() + h.isFocused() + " " + h.getChildAt(6, 6) + h.getChildAt(12, 12) + h.getChildAt(50, 50) + " " + path(h.getCurrentFocusPath());
        });
        p("holder pressed", () -> {
            Holder h = new Holder(new Element("x", 0, 0, 10, 10), new Element("y", 5, 5, 10, 10));
            StringBuilder s = new StringBuilder();
            for (int[] at : new int[][] {{6, 6, 0}, {12, 12, 1}, {12, 12, 0}, {50, 50, 0}}) {
                s.append(h.mouseClicked(at[0], at[1], at[2])).append(' ').append(h.getFocused()).append(h.isDragging()).append(' ');
                say("--");
            }
            return s;
        });
        p("holder let go", () -> {
            Holder h = new Holder(new Element("x", 0, 0, 10, 10), new Element("y", 5, 5, 10, 10));
            h.mouseClicked(6, 6, 0);
            say("--");
            String s = h.mouseDragged(7, 7, 0, 1, 1) + "" + h.mouseDragged(7, 7, 1, 1, 1);
            // Over the other one: the one pressed is told.
            s += " " + h.mouseReleased(12, 12, 1) + h.mouseReleased(12, 12, 0) + " " + h.isDragging() + h.getFocused();
            say("--");
            return s + " " + h.mouseDragged(7, 7, 0, 1, 1) + h.mouseReleased(12, 12, 0) + h.mouseReleased(12, 12, 1) + h.mouseReleased(50, 50, 0) + " " + h.mouseScrolled(6, 6, 1, 2) + h.keyPressed(1, 2, 3) + h.keyReleased(1, 2, 3) + h.charTyped('c', 1);
        });
        p("holder focused", () -> {
            Element x = new Element("x", 0, 0, 10, 10), y = new Element("y", 5, 5, 10, 10);
            Holder h = new Holder(x, y);
            h.setFocused(x);
            h.setFocused(x);
            h.setFocused(y);
            String s = h.isFocused() + path(h.getCurrentFocusPath());
            h.setFocused(null);
            h.setFocused(true);
            h.setFocused(false);
            return s + h.isFocused();
        });
        p("path applied", () -> {
            Element x = new Element("x", 0, 0, 10, 10);
            Holder h = new Holder(x);
            ComponentPath c = ComponentPath.path(h, ComponentPath.leaf(x));
            c.applyFocus(true);
            String s = path(c) + " " + h.getFocused();
            c.applyFocus(false);
            return s + " " + h.getFocused() + " " + path(ComponentPath.path(h, (ComponentPath) null)) + " " + path(ComponentPath.path(x, h));
        });
    }

    private static String place(ClientTooltipPositioner p, int screen, int x, int y, int width, int height) {
        Vector2ic at = p.positionTooltip(427, screen, x, y, width, height);
        return at.x() + "," + at.y();
    }

    private static void tooltips() {
        Minecraft m = HorizonCanvas.minecraft();
        for (int width : new int[] {50, 300, 400}) {
            p("tooltip by the mouse, " + width + " wide", () -> {
                StringBuilder s = new StringBuilder();
                for (int x = 0; x < 427; x += 7) s.append(place(DefaultTooltipPositioner.INSTANCE, 240, x, 100, width, 30)).append(' ');
                for (int y = 0; y < 240; y += 5) s.append(place(DefaultTooltipPositioner.INSTANCE, 240, 100, y, width, 30)).append(' ');
                return s;
            });
            p("tooltip of an element, " + width + " wide", () -> {
                StringBuilder s = new StringBuilder();
                for (int x = 0; x < 427; x += 3) s.append(place(new MenuTooltipPositioner(new ScreenRectangle(100, 100, 50, 20)), 1000, x, 110, width, 8)).append(' ');
                return s;
            });
            p("tooltip under an element, " + width + " wide", () -> {
                StringBuilder s = new StringBuilder();
                for (int x = 0; x < 427; x += 5) s.append(place(new BelowOrAboveWidgetTooltipPositioner(new ScreenRectangle(x, 100, 50, 20)), 1000, 1, 1, width, 8)).append(' ');
                return s;
            });
        }
        for (int tall : new int[] {1, 2, 3, 4, 5, 6, 8, 10, 12, 14, 16, 18, 20, 22, 26, 30, 40, 60}) {
            p("tooltip of an element " + tall + " high", () -> {
                StringBuilder s = new StringBuilder();
                ClientTooltipPositioner over = new MenuTooltipPositioner(new ScreenRectangle(100, 100, 50, tall));
                for (int d = -6; d < tall + 6; d++) s.append(place(over, 1000, 110, 100 + d, 50, 8)).append(' ').append(place(over, 100 + tall + 10, 110, 100 + d, 50, 8)).append(' ');
                for (int h : new int[] {0, 5, 8, 15, 28, 60}) {
                    for (int screen = 100 + tall; screen < 260; screen += 1) s.append(place(over, screen, 110, 100, 50, h).startsWith("122,1") ? '1' : '0');
                    s.append(' ');
                }
                return s;
            });
        }
        p("tooltip under an element, the room", () -> {
            StringBuilder s = new StringBuilder();
            for (int screen = 125; screen < 145; screen++) for (int h : new int[] {8, 9, 30}) s.append(place(new BelowOrAboveWidgetTooltipPositioner(new ScreenRectangle(100, 100, 50, 20)), screen, 110, 100, 50, h)).append(' ');
            return s;
        });
        p("tooltip's lines", () -> {
            StringBuilder s = new StringBuilder();
            for (int n : new int[] {0, 5, 28, 29, 40, 90}) s.append(Tooltip.splitTooltip(m, Component.literal("a".repeat(n))).size()).append(' ');
            Tooltip t = Tooltip.create(Component.literal("a"));
            return s.append(t.toCharSequence(m) == t.toCharSequence(m));
        });
        for (int lines = 0; lines < 5; lines++) {
            int n = lines;
            p("tooltip's box, " + n + " lines", () -> {
                List<FormattedCharSequence> of = new ArrayList<>();
                for (int i = 0; i < n; i++) of.add(Component.literal("a".repeat(3 + i * 2)).getVisualOrderText());
                int[] got = new int[6];
                HorizonCanvas.graphics().renderTooltip(m.font, of, (screenWidth, screenHeight, x, y, width, height) -> {
                    int[] given = {screenWidth, screenHeight, x, y, width, height};
                    System.arraycopy(given, 0, got, 0, 6);
                    return new org.joml.Vector2i(50, 60);
                }, 7, 8);
                HorizonCanvas.said();
                return java.util.Arrays.toString(got);
            });
        }
        ScreenRectangle at = new ScreenRectangle(100, 100, 50, 20);
        p("tooltip shown", () -> {
            Shown s = new Shown();
            s.init(m, 427, 240);
            HorizonCanvas.screen(s);
            HorizonCanvas.time(6000);
            WidgetTooltipHolder h = new WidgetTooltipHolder();
            h.refreshTooltipForNextRenderPass(true, false, at);
            Tooltip t = Tooltip.create(Component.literal("abc"));
            h.set(t);
            h.refreshTooltipForNextRenderPass(false, false, at);
            say("over");
            h.refreshTooltipForNextRenderPass(true, false, at);
            h.refreshTooltipForNextRenderPass(true, false, at);
            HorizonCanvas.time(6001);
            say("later");
            h.refreshTooltipForNextRenderPass(true, false, at);
            say("off");
            h.refreshTooltipForNextRenderPass(false, false, at);
            say("focused");
            h.refreshTooltipForNextRenderPass(false, true, at);
            HorizonCanvas.time(6002);
            h.refreshTooltipForNextRenderPass(false, true, at);
            say("over again");
            h.refreshTooltipForNextRenderPass(true, true, at);
            HorizonCanvas.time(6003);
            h.refreshTooltipForNextRenderPass(true, true, at);
            HorizonCanvas.screen(null);
            return h.get() == t;
        });
        p("tooltip kept for the end", () -> {
            Shown s = new Shown();
            s.init(m, 427, 240);
            s.setTooltipForNextRenderPass(Component.literal("one"));
            s.setTooltipForNextRenderPass(List.of(Component.literal("a").getVisualOrderText(), Component.literal("b").getVisualOrderText()), DefaultTooltipPositioner.INSTANCE, false);
            s.end(3, 4);
            s.end(3, 4);
            s.setTooltipForNextRenderPass(List.of(Component.literal("a").getVisualOrderText(), Component.literal("b").getVisualOrderText()), DefaultTooltipPositioner.INSTANCE, true);
            s.end(3, 4);
            return "";
        });
    }

    /** A screen that says what tooltips it is given. */
    private static final class Shown extends Screen {
        Shown() {
            super(Component.literal("shown"));
        }

        @Override
        public void setTooltipForNextRenderPass(List<FormattedCharSequence> lines, ClientTooltipPositioner positioner, boolean over) {
            say("tooltip of " + lines.size() + " " + positioner.getClass().getSimpleName() + " " + over);
            super.setTooltipForNextRenderPass(lines, positioner, over);
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {}

        void end(int x, int y) {
            GuiGraphics g = HorizonCanvas.graphics();
            HorizonCanvas.said();
            renderWithTooltip(g, x, y, 0.5F);
            g.flush();
            say("drawn " + (HorizonCanvas.said().isEmpty() ? "nothing" : "a tooltip"));
        }
    }

    private static class Plain extends Screen {
        Plain() {
            super(Component.literal("title"));
        }

        @Override
        protected void init() {
            say("init " + width + "x" + height);
            addRenderableWidget(new Element("a", 1, 2, 10, 10));
            addRenderableWidget(new Element("b", 20, 2, 10, 10));
            addWidget(new Element("c", 40, 2, 10, 10));
            addRenderableOnly(new Element("d", 60, 2, 10, 10));
        }

        @Override
        protected void repositionElements() {
            say("repositionElements");
            super.repositionElements();
        }

        @Override
        protected void rebuildWidgets() {
            say("rebuildWidgets");
            super.rebuildWidgets();
        }

        @Override
        protected void clearWidgets() {
            say("clearWidgets");
            super.clearWidgets();
        }

        @Override
        public void clearFocus() {
            say("clearFocus");
            super.clearFocus();
        }

        @Override
        protected void setInitialFocus() {
            say("setInitialFocus");
            super.setInitialFocus();
        }

        @Override
        public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            say("background " + mouseX + "," + mouseY + " " + partialTick);
        }

        void remove(GuiEventListener l) {
            removeWidget(l);
        }

        void focus(GuiEventListener l) {
            setInitialFocus(l);
        }

        Font font() {
            return font;
        }

        @Override
        public String toString() {
            return "screen";
        }
    }

    private static final class Menu extends AbstractContainerMenu {
        Menu() {
            super(null, 5);
        }

        void add(Slot slot) {
            addSlot(slot);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    private static final class Machine extends AbstractContainerScreen<Menu> {
        Machine(Menu menu, int width, int height) {
            super(menu, new Inventory(null), Component.literal("machine"));
            say(fields());
            this.imageWidth = width;
            this.imageHeight = height;
        }

        @Override
        protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
            say("background " + partialTick + " " + mouseX + "," + mouseY + " under " + matrix(g.pose()));
        }

        @Override
        protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
            say("labels " + mouseX + "," + mouseY + " under " + matrix(g.pose()));
            super.renderLabels(g, mouseX, mouseY);
        }

        @Override
        protected void renderSlot(GuiGraphics g, Slot slot) {
            say("slot " + slot.index + " under " + matrix(g.pose()));
        }

        @Override
        protected boolean hasClickedOutside(double x, double y, int left, int top, int button) {
            return super.hasClickedOutside(x, y, left, top, button);
        }

        @Override
        protected void containerTick() {
            say("ticks");
            super.containerTick();
        }

        boolean over(int x, int y, int width, int height, double mouseX, double mouseY) {
            return isHovering(x, y, width, height, mouseX, mouseY);
        }

        String fields() {
            return imageWidth + "x" + imageHeight + " title " + titleLabelX + "," + titleLabelY + " inventory " + inventoryLabelX + "," + inventoryLabelY + " at " + leftPos + "," + topPos + " over " + (hoveredSlot == null ? "none" : "" + hoveredSlot.index) + " "
                    + isQuickCrafting + quickCraftSlots;
        }
    }

    private static void screens() {
        Minecraft m = HorizonCanvas.minecraft();
        p("screen", () -> {
            Plain s = new Plain();
            return s.children() + " " + s.renderables + " " + s.width + "x" + s.height + " " + s.font() + " " + s.isPauseScreen() + s.shouldCloseOnEsc() + " " + rect(s.getRectangle()) + " " + s.isMouseOver(-5, 9999) + " " + s.getMinecraft() + " " + s.getFocused();
        });
        p("screen opened", () -> {
            Plain s = new Plain();
            s.init(m, 300, 200);
            say("--");
            String t = s.children() + " " + s.renderables + " " + s.getFocused() + " " + (s.font() == m.font) + " " + rect(s.getRectangle());
            s.init(m, 310, 210);
            say("--");
            s.resize(m, 320, 220);
            return t + " " + s.width + "x" + s.height + " " + s.children();
        });
        p("screen drawn", () -> {
            Plain s = new Plain();
            s.init(m, 300, 200);
            HorizonCanvas.said();
            s.render(HorizonCanvas.graphics(), 5, 6, 0.25F);
            say("--");
            s.renderWithTooltip(HorizonCanvas.graphics(), 5, 6, 0.25F);
            return "";
        });
        p("screen's focus", () -> {
            Plain s = new Plain();
            s.init(m, 300, 200);
            HorizonCanvas.said();
            s.focus(s.children().get(1));
            String t = s.getFocused() + "";
            say("--");
            s.remove(s.children().get(1));
            t += " " + s.children() + s.renderables + s.getFocused();
            s.clearFocus();
            return t + s.getFocused();
        });
        p("screen pressed", () -> {
            Plain s = new Plain();
            s.init(m, 300, 200);
            HorizonCanvas.said();
            return s.mouseClicked(5, 5, 0) + "" + s.getFocused() + s.isDragging() + " " + s.mouseReleased(5, 5, 0) + s.isDragging() + " " + s.mouseClicked(100, 100, 0) + s.getFocused() + " " + s.keyPressed(65, 0, 0) + s.charTyped('a', 0);
        });
        for (int[] held : new int[][] {{}, {340}, {341}, {342}, {340, 341}, {345}, {344}, {346}}) {
            p("keys held " + java.util.Arrays.toString(held), () -> {
                HorizonCanvas.down(held);
                String s = "" + Screen.hasShiftDown() + Screen.hasControlDown() + Screen.hasAltDown() + " ";
                for (int k : new int[] {65, 67, 86, 88, 66}) s += Screen.isSelectAll(k) + "" + Screen.isCopy(k) + Screen.isPaste(k) + Screen.isCut(k) + " ";
                HorizonCanvas.down();
                return s;
            });
        }
        Menu menu = new Menu();
        SimpleContainer box = new SimpleContainer(3);
        menu.add(new Slot(box, 0, 20, 30));
        menu.add(new Slot(box, 1, 40, 30));
        menu.add(new Slot(box, 2, 60, 30) {
            @Override
            public boolean isActive() {
                return false;
            }
        });
        for (int[] size : new int[][] {{176, 166}, {200, 167}, {500, 300}}) {
            p("container " + size[0] + "x" + size[1], () -> {
                Machine s = new Machine(menu, size[0], size[1]);
                s.init(m, 427, 240);
                s.tick();
                String over = "";
                for (double x : new double[] {-1.1, -1, 0, 15.9, 16, 17}) over += s.over(20, 30, 16, 16, s.getGuiLeft() + 20 + x, s.getGuiTop() + 31) + " ";
                for (double[] at : new double[][] {{-1, 5}, {0, 0}, {size[0] - 0.5, 5}, {size[0], 5}, {5, size[1]}}) over += s.hasClickedOutside(s.getGuiLeft() + at[0], s.getGuiTop() + at[1], s.getGuiLeft(), s.getGuiTop(), 0) + " ";
                return s.fields() + " " + s.getGuiLeft() + " " + s.getGuiTop() + " " + s.getXSize() + " " + s.getYSize() + " " + (s.getMenu() == menu) + " " + s.isPauseScreen() + s.shouldCloseOnEsc() + " " + over;
            });
        }
        for (int x : new int[] {0, 20, 40, 60}) {
            p("container drawn, the mouse at " + x, () -> {
                Machine s = new Machine(menu, 176, 166);
                s.init(m, 427, 240);
                HorizonCanvas.said();
                GuiGraphics g = HorizonCanvas.graphics();
                s.render(g, 125 + x + 3, 37 + 33, 0.25F);
                g.flush();
                // The darkened world behind and the slot's highlight are Horizon's own.
                String all = HorizonCanvas.said();
                for (String line : all.split("\n   ")) if (!line.isEmpty() && !line.startsWith("fill ")) say(line);
                return s.fields() + " " + (s.getSlotUnderMouse() == null ? "none" : "" + s.getSlotUnderMouse().index);
            });
        }
    }

    private static String field(EditBox b) {
        return "[" + b.getValue() + "] " + b.getCursorPosition() + " '" + b.getHighlighted() + "' " + b.isFocused() + b.canConsumeInput();
    }

    private static EditBox box() {
        EditBox b = new EditBox(HorizonCanvas.minecraft().font, 10, 20, 60, 12, Component.literal("a field"));
        b.setResponder(s -> say("said " + s));
        return b;
    }

    private static void fields() {
        p("field", () -> {
            EditBox b = box();
            return field(b) + " " + b.isBordered() + b.isVisible() + b.isActive() + b.getTextShadow() + " " + b.getInnerWidth() + " " + rect(b.getRectangle()) + " " + b.getScreenX(0) + " " + b.getScreenX(3);
        });
        p("field's text", () -> {
            EditBox b = box();
            b.setValue("hello");
            String s = field(b);
            b.setValue("a".repeat(40));
            s += "\n" + field(b);
            b.moveCursorTo(2, false);
            b.setMaxLength(5);
            s += "\n" + field(b);
            b.setValue("1234567");
            s += "\n" + field(b);
            b.setFilter(x -> !x.contains("z"));
            b.setValue("zz");
            return s + "\n" + field(b);
        });
        p("field written in", () -> {
            EditBox b = box();
            b.insertText("abc");
            String s = field(b);
            b.setCursorPosition(1);
            b.setHighlightPos(1);
            b.insertText("X\u00a7Y\n\u0001");
            s += "\n" + field(b);
            b.setMaxLength(6);
            b.insertText("12345");
            s += "\n" + field(b);
            b.moveCursorToStart(false);
            b.moveCursorToEnd(true);
            s += "\n" + field(b);
            b.insertText("q");
            b.setFilter(x -> x.length() < 3);
            b.insertText("r");
            b.insertText("s");
            return s + "\n" + field(b);
        });
        p("field erased", () -> {
            EditBox b = box();
            b.setValue("one two three");
            b.deleteChars(-1);
            String s = field(b);
            b.deleteWords(-1);
            s += "\n" + field(b);
            b.moveCursorToStart(false);
            b.deleteChars(1);
            s += "\n" + field(b);
            b.deleteWords(1);
            s += "\n" + field(b);
            b.setHighlightPos(2);
            b.deleteChars(-1);
            s += "\n" + field(b);
            b.setValue("");
            b.deleteChars(-1);
            b.deleteWords(1);
            return s + "\n" + field(b);
        });
        p("field's cursor", () -> {
            EditBox b = box();
            b.setValue("one two  three");
            StringBuilder s = new StringBuilder();
            for (int n : new int[] {-100, -1, 0, 3, 100}) {
                b.moveCursorTo(n, false);
                s.append(field(b)).append('\n');
            }
            b.moveCursor(-3, true);
            s.append(field(b)).append('\n');
            b.moveCursor(1, false);
            s.append(field(b)).append('\n');
            b.setCursorPosition(2);
            s.append(field(b)).append('\n');
            b.setHighlightPos(99);
            s.append(field(b)).append('\n');
            b.setHighlightPos(-4);
            s.append(field(b)).append('\n');
            for (int from = 0; from < 15; from++) {
                b.moveCursorTo(from, false);
                for (int w : new int[] {-3, -2, -1, 0, 1, 2, 3}) s.append(b.getWordPosition(w)).append(' ');
            }
            HorizonCanvas.said();
            return s;
        });
        for (int[] held : new int[][] {{}, {340}, {341}}) {
            p("field's keys, held " + java.util.Arrays.toString(held), () -> {
                HorizonCanvas.down(held);
                EditBox b = box();
                b.setValue("one two three");
                StringBuilder s = new StringBuilder().append(b.keyPressed(259, 0, 0)).append(b.charTyped('c', 0));
                b.setFocused(true);
                for (int k : new int[] {259, 263, 263, 261, 268, 262, 269, 265, 264, 258, 257, 66}) s.append('\n').append(k).append(' ').append(b.keyPressed(k, 0, 0)).append(' ').append(field(b));
                if (held.length > 0 && held[0] == 341) s.append('\n').append(b.keyPressed(65, 0, 0)).append(field(b));
                s.append('\n').append(b.charTyped('Z', 0)).append(b.charTyped('\u00a7', 0)).append(b.charTyped('\u0007', 0)).append(field(b));
                b.setEditable(false);
                s.append('\n').append(b.keyPressed(259, 0, 0)).append(b.charTyped('c', 0)).append(b.keyPressed(263, 0, 0)).append(field(b));
                HorizonCanvas.down();
                return s;
            });
        }
        p("field's focus", () -> {
            EditBox b = box();
            b.setCanLoseFocus(false);
            b.setFocused(true);
            b.setFocused(false);
            String s = field(b);
            b.setCanLoseFocus(true);
            b.setFocused(false);
            return s + field(b);
        });
        for (boolean bordered : new boolean[] {true, false}) {
            p("field pressed, bordered " + bordered, () -> {
                EditBox b = box();
                b.setBordered(bordered);
                b.setValue("abcdefghijklmnop");
                StringBuilder s = new StringBuilder();
                for (int start : new int[] {0, 16}) {
                    for (int x = 5; x < 75; x += 3) {
                        b.moveCursorTo(start, false);
                        b.onClick(x, 25);
                        s.append(b.getCursorPosition()).append(' ');
                    }
                }
                HorizonCanvas.said();
                return s.append(b.mouseClicked(12, 25, 0)).append(b.mouseClicked(5, 25, 0)).append(b.mouseClicked(12, 25, 1));
            });
        }
        GuiGraphics g = HorizonCanvas.graphics();
        for (String how : new String[] {"plain", "focused", "long", "long focused", "long at its start", "borderless", "uneditable", "suggestion", "hint", "invisible", "empty focused", "middle", "full"}) {
            for (long t : new long[] {0, 299, 300, 600}) {
                p("field drawn " + how + " " + t, () -> {
                    HorizonCanvas.time(5000);
                    EditBox b = box();
                    if (!how.startsWith("empty") && !how.equals("hint")) b.setValue(how.startsWith("long") ? "abcdefghijklmnopqrstuvwxyz" : "abc");
                    if (how.contains("focused") || how.equals("borderless") || how.equals("uneditable") || how.equals("suggestion") || how.equals("middle") || how.equals("full") || how.equals("long at its start")) b.setFocused(true);
                    switch (how) {
                        case "borderless" -> b.setBordered(false);
                        case "uneditable" -> b.setEditable(false);
                        case "suggestion" -> b.setSuggestion("def");
                        case "hint" -> b.setHint(Component.literal("hint"));
                        case "invisible" -> b.setVisible(false);
                        case "middle" -> b.moveCursorTo(1, false);
                        case "full" -> b.setMaxLength(3);
                        case "long at its start" -> b.moveCursorTo(0, false);
                        default -> { }
                    }
                    HorizonCanvas.said();
                    HorizonCanvas.time(5000 + t);
                    b.render(g, 0, 0, 0.0F);
                    g.flush();
                    return "";
                });
            }
        }
    }

    private static void others() {
        net.minecraft.client.KeyMapping pick = new net.minecraft.client.KeyMapping("key.pickItem", InputConstants.Type.MOUSE, 2, "key.categories.gameplay");
        p("a key", () -> pick.getName() + " " + pick.getCategory() + " " + pick.getKey().getType() + pick.getKey().getValue() + " " + pick.getKeyConflictContext() + " " + pick.getKeyModifier() + " " + pick.isUnbound() + " " + pick.matchesMouse(2) + pick.matchesMouse(1) + " "
                + pick.isDown() + " " + InputConstants.UNKNOWN.getValue() + InputConstants.UNKNOWN.getType());
        for (boolean open : new boolean[] {false, true}) {
            for (int[] held : new int[][] {{}, {340}, {341}, {342}, {340, 341}}) {
                p("keys active, held " + java.util.Arrays.toString(held) + ", a screen " + open, () -> {
                    HorizonCanvas.down(held);
                    HorizonCanvas.screen(open ? new Plain() : null);
                    var gui = new net.minecraft.client.KeyMapping("g", net.neoforged.neoforge.client.settings.KeyConflictContext.GUI, net.neoforged.neoforge.client.settings.KeyModifier.SHIFT, InputConstants.Type.KEYSYM.getOrCreate(65), "c");
                    var game = new net.minecraft.client.KeyMapping("w", net.neoforged.neoforge.client.settings.KeyConflictContext.IN_GAME, net.neoforged.neoforge.client.settings.KeyModifier.NONE, InputConstants.Type.KEYSYM.getOrCreate(66), "c");
                    var none = new net.minecraft.client.KeyMapping("n", net.neoforged.neoforge.client.settings.KeyConflictContext.UNIVERSAL, net.neoforged.neoforge.client.settings.KeyModifier.NONE, InputConstants.UNKNOWN, "c");
                    StringBuilder s = new StringBuilder();
                    for (var k : new net.minecraft.client.KeyMapping[] {pick, gui, game, none}) {
                        s.append(k.getName()).append(k.isConflictContextAndModifierActive()).append(k.isUnbound());
                        for (var key : new InputConstants.Key[] {InputConstants.Type.MOUSE.getOrCreate(2), InputConstants.Type.MOUSE.getOrCreate(0), InputConstants.Type.KEYSYM.getOrCreate(2), InputConstants.Type.KEYSYM.getOrCreate(65), InputConstants.Type.KEYSYM.getOrCreate(66),
                                InputConstants.UNKNOWN}) s.append(k.isActiveAndMatches(key) ? '1' : '0');
                        k.setDown(true);
                        s.append(k.isDown()).append(' ');
                        k.setDown(false);
                    }
                    for (var c : net.neoforged.neoforge.client.settings.KeyConflictContext.values()) {
                        s.append(c).append(c.isActive());
                        for (var d : net.neoforged.neoforge.client.settings.KeyConflictContext.values()) s.append(c.conflicts(d) ? '1' : '0');
                    }
                    for (var m : net.neoforged.neoforge.client.settings.KeyModifier.values()) {
                        s.append(' ').append(m);
                        for (var c : net.neoforged.neoforge.client.settings.KeyConflictContext.values()) s.append(m.isActive(c) ? '1' : '0');
                        s.append(m.isActive(null) ? '1' : '0');
                    }
                    s.append(net.neoforged.neoforge.client.settings.KeyModifier.getActiveModifier()).append(net.neoforged.neoforge.client.settings.KeyModifier.getActiveModifiers());
                    HorizonCanvas.down();
                    HorizonCanvas.screen(null);
                    return s;
                });
            }
        }
        p("keys that modify", () -> {
            StringBuilder s = new StringBuilder();
            for (int k : new int[] {65, 340, 341, 342, 343, 344, 345, 346, 347}) s.append(net.neoforged.neoforge.client.settings.KeyModifier.isKeyCodeModifier(InputConstants.Type.KEYSYM.getOrCreate(k))).append(net.neoforged.neoforge.client.settings.KeyModifier.getKeyModifier(InputConstants.Type.KEYSYM.getOrCreate(k)));
            return s;
        });
        p("a model's name", () -> {
            ResourceLocation id = ResourceLocation.parse("a:b/c");
            StringBuilder s = new StringBuilder();
            for (var m : new net.minecraft.client.resources.model.ModelResourceLocation[] {net.minecraft.client.resources.model.ModelResourceLocation.inventory(id), net.minecraft.client.resources.model.ModelResourceLocation.standalone(id),
                    new net.minecraft.client.resources.model.ModelResourceLocation(id, "Facing=North")}) {
                s.append(m).append(' ').append(m.id()).append(' ').append(m.variant()).append(' ').append(m.getVariant()).append(' ').append(m.equals(new net.minecraft.client.resources.model.ModelResourceLocation(m.id(), m.variant()))).append(m.hashCode()).append("; ");
            }
            return s;
        });
        p("light packed", () -> {
            StringBuilder s = new StringBuilder().append(net.minecraft.client.renderer.LightTexture.FULL_BRIGHT).append(' ').append(net.minecraft.client.renderer.LightTexture.FULL_SKY).append(' ').append(net.minecraft.client.renderer.LightTexture.FULL_BLOCK);
            for (int[] l : new int[][] {{0, 0}, {15, 15}, {1, 2}, {-1, 3}, {16, 300}, {7, -9}}) s.append(' ').append(net.minecraft.client.renderer.LightTexture.pack(l[0], l[1]));
            for (int l : new int[] {0, 15728880, 240, 16, -1, 12345678}) s.append("; ").append(net.minecraft.client.renderer.LightTexture.block(l)).append(' ').append(net.minecraft.client.renderer.LightTexture.sky(l));
            return s;
        });
        p("the player's input", () -> {
            StringBuilder s = new StringBuilder();
            for (InputType t : InputType.values()) s.append(t).append(t.isMouse()).append(t.isKeyboard()).append(' ');
            return s;
        });
        p("lengths cut", () -> {
            StringBuilder s = new StringBuilder();
            for (int n : new int[] {-5, 0, 1, 2, 3, 5, 7, 8, 10, 11, 13, 17, 100, 101, 107}) {
                for (int d : new int[] {1, 2, 3, 4, 5, 7, 8, 9}) {
                    com.mojang.math.Divisor v = new com.mojang.math.Divisor(n, d);
                    while (v.hasNext()) s.append(v.nextInt()).append(' ');
                    s.append("; ");
                }
            }
            return s.append(new com.mojang.math.Divisor(5, 0).hasNext());
        });
        p("lengths cut past the end", () -> {
            com.mojang.math.Divisor v = new com.mojang.math.Divisor(5, 1);
            v.nextInt();
            return v.nextInt();
        });
        p("letters a player types", () -> {
            StringBuilder s = new StringBuilder();
            for (int c = 0; c < 200; c++) s.append(net.minecraft.util.StringUtil.isAllowedChatCharacter((char) c) ? '1' : '0');
            for (String n : new String[] {"", "a", "Abc_1", "a b", "a".repeat(16), "a".repeat(17), "\u00e9", "a-b", "!", "\u007f", "a\u0001"}) s.append(' ').append(net.minecraft.util.StringUtil.isValidPlayerName(n));
            return s.append(' ').append(net.minecraft.util.StringUtil.filterText("a\u00a7b\nc\u0001d")).append(net.minecraft.util.StringUtil.filterText("a\nb", true)).append(net.minecraft.util.StringUtil.isNullOrEmpty(null));
        });
        p("a sound of the interface's", () -> {
            StringBuilder s = new StringBuilder();
            for (var sound : List.of(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.5F),
                    net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.ITEM_PICKUP, 1.0F, 0.5F))) {
                s.append(sound.getLocation()).append(' ').append(sound.getSource()).append(' ').append(sound.isLooping()).append(sound.isRelative()).append(' ').append(sound.getDelay()).append(' ').append(sound.getAttenuation()).append(' ').append(sound.getX()).append("; ");
            }
            return s;
        });
        p("no sprite", () -> net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation());
        p("which way packets go", () -> {
            StringBuilder s = new StringBuilder();
            for (var f : net.minecraft.network.protocol.PacketFlow.values()) s.append(f).append(' ').append(f.id()).append(' ').append(f.getOpposite()).append(' ').append(f.isClientbound()).append(f.isServerbound()).append(' ').append(f.getReceptionSide()).append("; ");
            return s;
        });
        p("a mouse's key", () -> InputConstants.Type.MOUSE.getOrCreate(1).getValue() + " " + InputConstants.Type.MOUSE.getOrCreate(1).getType() + " " + (InputConstants.Type.MOUSE.getOrCreate(1) == InputConstants.Type.MOUSE.getOrCreate(1)));
        // What a mod's renderers draw with, out of any screen.
        DrawProbe.ask(ClientProbe::p);
        ModelProbe.ask(ClientProbe::p);
        BeingDrawnProbe.ask(ClientProbe::p);
        ArrowDrawnProbe.ask(ClientProbe::p);
        WaysProbe.ask(ClientProbe::p);
        HumanoidProbe.ask(ClientProbe::p);
        FlatProbe.ask(ClientProbe::p);
        WidgetProbe.ask(ClientProbe::p);
    }
}
