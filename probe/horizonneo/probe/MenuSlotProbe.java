package horizonneo.probe;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;

/**
 * A menu's slot and the container a mod makes one with, as GameProbe observes the rest (see there): a SimpleContainer's
 * size and its text, empty; a Slot's container, index in it and place on the screen, kept as made, and its index in a menu before a menu
 * adds it (Mekanism makes its menu slots with an empty SimpleContainer, index 0).
 */
final class MenuSlotProbe {
    private MenuSlotProbe() {}

    static void run() {
        p("simple container sizes", () -> new SimpleContainer(0).getContainerSize() + " " + new SimpleContainer(1).getContainerSize() + " " + new SimpleContainer(54).getContainerSize());
        p("simple container texts", () -> new SimpleContainer(0) + " " + new SimpleContainer(3) + " " + new SimpleContainer(54));
        p("slot", () -> {
            SimpleContainer c = new SimpleContainer(3);
            Slot s = new Slot(c, 2, 17, 35);
            return (s.container == c) + " " + s.getContainerSlot() + " " + s.getSlotIndex() + " " + s.x + " " + s.y + " " + s.index;
        });
        p("slot outside", () -> {
            Slot s = new Slot(new SimpleContainer(0), -7, -300, 70000);
            return s.getContainerSlot() + " " + s.getSlotIndex() + " " + s.x + " " + s.y + " " + s.index;
        });
        p("slot without container", () -> {
            Slot s = new Slot(null, 0, 143, 35);
            return (s.container == null) + " " + s.getContainerSlot() + " " + s.x + " " + s.y;
        });
    }

    private static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
