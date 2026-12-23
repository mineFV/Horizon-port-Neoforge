package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * What a player's click does to a slot of a mod's menu, in a server (it takes a player): each button, taking, putting down,
 * swapping, moving away and copying, on slots of every kind, what the slot is told on the way. The player: NeoForge's fake one in
 * the game, Horizon's in the stand-ins.
 */
final class ClickProbe {
    private ClickProbe() {}

    private static final List<String> TOLD = new ArrayList<>();

    private static Player player() throws ReflectiveOperationException {
        UUID id = new UUID(5, 6);
        try {
            return (Player) Class.forName("net.minecraft.server.level.HorizonPlayer").getMethod("of", UUID.class, String.class).invoke(null, id, "Clicker");
        } catch (ClassNotFoundException inTheGame) {
            Object server = Class.forName("net.neoforged.neoforge.server.ServerLifecycleHooks").getMethod("getCurrentServer").invoke(null);
            Object level = server.getClass().getMethod("overworld").invoke(server);
            return (Player) Class.forName("net.neoforged.neoforge.common.util.FakePlayer").getConstructors()[0].newInstance(level, new com.mojang.authlib.GameProfile(id, "Clicker"));
        }
    }

    private static ItemStack stack(String of) {
        if (of.equals("-")) return ItemStack.EMPTY;
        String[] w = of.split(" ");
        ItemStack s = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(w[1])), Integer.parseInt(w[0]));
        if (w.length > 2) s.set(DataComponents.CUSTOM_NAME, Component.literal(w[2]));
        return s;
    }

    private static String shown(ItemStack s) {
        return s.isEmpty() ? "-" : s.getCount() + " " + s.getItem() + (s.has(DataComponents.CUSTOM_NAME) ? " named" : "");
    }

    /** A slot of a kind: plain, of at most 5, taking no more than what is there, letting nothing go, or none of these stacks in. */
    private static Slot slot(SimpleContainer box, String kind) {
        return new Slot(box, 0, 1, 2) {
            @Override
            public int getMaxStackSize() {
                return kind.equals("five") ? 5 : super.getMaxStackSize();
            }

            @Override
            public boolean mayPlace(ItemStack s) {
                TOLD.add("place?" + shown(s));
                return !kind.equals("output");
            }

            @Override
            public boolean mayPickup(Player player) {
                TOLD.add("take?");
                return !kind.equals("locked");
            }

            @Override
            public void onTake(Player player, ItemStack s) {
                TOLD.add("taken " + shown(s));
                super.onTake(player, s);
            }

            @Override
            public void setByPlayer(ItemStack s, ItemStack before) {
                TOLD.add("set " + shown(s) + " before " + shown(before));
                super.setByPlayer(s, before);
            }

            @Override
            public void setChanged() {
                TOLD.add("changed");
                super.setChanged();
            }
        };
    }

    private static final class Mine extends AbstractContainerMenu {
        int moves;

        Mine(Slot slot) {
            super(null, 3);
            addSlot(slot);
        }

        /** Moves away three at a time, as long as it has some, at most four times. */
        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            TOLD.add("move " + index);
            Slot of = getSlot(index);
            if (!of.hasItem() || moves++ >= 4) return ItemStack.EMPTY;
            ItemStack before = of.getItem().copy();
            of.remove(3);
            return before;
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    static void run() {
        Player player;
        try {
            player = player();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        String[] stacks = {"-", "1 stone", "7 stone", "64 stone", "3 stone odd", "5 coal", "1 diamond_sword", "9 bucket", "16 bucket"};
        for (String kind : new String[] {"plain", "five", "output", "locked"}) {
            for (String held : stacks) {
                for (String carried : stacks) {
                    if (held.startsWith("16") && !carried.contains("bucket")) continue;
                    StringBuilder b = new StringBuilder();
                    for (int button = 0; button < 2; button++) b.append(clicked(kind, held, carried, button, ClickType.PICKUP, player)).append(" || ");
                    p("click " + kind + " holding " + held + ", carrying " + carried, () -> b);
                }
                p("click moving " + kind + " holding " + held, () -> clicked(kind, held, "-", 0, ClickType.QUICK_MOVE, player));
                p("click copying " + kind + " holding " + held, () -> clicked(kind, held, "-", 2, ClickType.CLONE, player));
            }
        }
        p("barrel properties", () -> (net.minecraft.world.level.block.BarrelBlock.FACING == net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING) + " "
                + (net.minecraft.world.level.block.BarrelBlock.OPEN == net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN));
        p("slot parts", () -> {
            StringBuilder b = new StringBuilder();
            for (String kind : new String[] {"plain", "output", "locked"}) {
                SimpleContainer box = new SimpleContainer(1);
                box.setItem(0, stack("9 stone"));
                Slot s = slot(box, kind);
                TOLD.clear();
                b.append(s.tryRemove(4, 2, player).map(ClickProbe::shown).orElse("none")).append(shown(s.safeTake(3, 99, player))).append(shown(s.safeInsert(stack("60 stone")))).append(shown(s.safeInsert(stack("2 coal")))).append(shown(s.safeInsert(ItemStack.EMPTY)))
                        .append(s.allowModification(player)).append(shown(s.getItem())).append(TOLD).append(' ');
            }
            return b;
        });
    }

    private static String clicked(String kind, String held, String carried, int button, ClickType type, Player player) {
        SimpleContainer box = new SimpleContainer(1);
        box.setItem(0, stack(held));
        Mine menu = new Mine(slot(box, kind));
        menu.setCarried(stack(carried));
        TOLD.clear();
        String threw = "";
        try {
            menu.clicked(0, button, type, player);
        } catch (RuntimeException e) {
            threw = "threw " + e.getClass().getName() + " ";
        }
        return threw + shown(box.getItem(0)) + ", carrying " + shown(menu.getCarried()) + " " + TOLD;
    }

    private static void p(String key, Supplier<Object> f) {
        GameProbe.p(key, f);
    }
}
