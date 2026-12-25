package net.minecraft.client.gui.components.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.navigation.ScreenAxis;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/**
 * Not the game's: where the keyboard takes the focus among a container's elements, found from what the client's own answers over layouts drawn by chance (essais' client explore Focus). Tab goes by
 * their groups, then in their order. An arrow goes to the nearest that is in line and further that way; else, of those wholly past, to the one whose side is the nearest; from none, to the first
 * that way. One that takes no focus is passed over.
 */
final class HorizonFocus {
    private HorizonFocus() {}

    static ComponentPath tab(ContainerEventHandler in, FocusNavigationEvent.TabNavigation event) {
        List<GuiEventListener> order = new ArrayList<>(in.children());
        order.sort(Comparator.comparingInt(GuiEventListener::getTabOrderGroup));
        if (!event.forward()) Collections.reverse(order);
        return first(in, order.subList(order.indexOf(in.getFocused()) + 1, order.size()), event);
    }

    static ComponentPath arrow(ContainerEventHandler in, FocusNavigationEvent.ArrowNavigation event) {
        ScreenDirection way = event.direction();
        ScreenAxis across = way.getAxis().orthogonal();
        GuiEventListener focused = in.getFocused();
        List<GuiEventListener> all = new ArrayList<>(in.children());
        // Nearest first: by the side that faces where one comes from, then as one reads.
        Comparator<GuiEventListener> order = Comparator.<GuiEventListener>comparingInt(one -> near(one.getRectangle(), way)).thenComparingInt(one -> one.getRectangle().getBoundInDirection(across.getNegative()));
        if (focused == null) {
            all.sort(order);
            return first(in, all, event);
        }
        ScreenRectangle from = focused.getRectangle();
        all.remove(focused);
        List<GuiEventListener> inLine = new ArrayList<>(), past = new ArrayList<>();
        for (GuiEventListener one : all) {
            ScreenRectangle there = one.getRectangle();
            int nearer = Integer.compare(near(there, way), near(from, way));
            if (there.overlapsInAxis(from, across) && (nearer > 0 || nearer == 0 && far(there, way) > far(from, way))) inLine.add(one);
            if (near(there, way) > far(from, way)) past.add(one);
        }
        inLine.sort(order);
        ComponentPath path = first(in, inLine, event);
        if (path != null) return path;
        past.sort(Comparator.comparingLong(one -> {
            long ahead = near(one.getRectangle(), way) - far(from, way), aside = one.getRectangle().getCenterInAxis(across) - from.getCenterInAxis(across);
            return ahead * ahead + aside * aside;
        }));
        return first(in, past, event);
    }

    /** How far that way its nearer side is, and its further one. */
    private static int near(ScreenRectangle of, ScreenDirection way) {
        int at = of.getBoundInDirection(way.getOpposite());
        return way.isPositive() ? at : -at;
    }

    private static int far(ScreenRectangle of, ScreenDirection way) {
        int at = of.getBoundInDirection(way);
        return way.isPositive() ? at : -at;
    }

    private static ComponentPath first(ContainerEventHandler in, List<GuiEventListener> of, FocusNavigationEvent event) {
        for (GuiEventListener one : of) {
            ComponentPath path = one.nextFocusPath(event);
            if (path != null) return ComponentPath.path(in, path);
        }
        return null;
    }
}
