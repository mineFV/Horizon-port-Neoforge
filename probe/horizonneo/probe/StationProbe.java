package horizonneo.probe;

import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/**
 * The menus a mod's own are made of, in a server (they take a player): what a menu's clicks do over several slots and the player's inventory, what it
 * throws; its numbers and listeners; a crafting table's menu and its recipes, on the probe's own; an anvil's, what it makes and what that costs.
 */
final class StationProbe {
    private StationProbe() {}

    /** Those of the probe's crafting recipes the stand-ins are given (RecipeProbe.given): the game reads its own files. */
    static final String[] CRAFTS = {"craft/bucket", "craft/less", "craft/one", "craft/shaped", "craft/twice"};

    private static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    private static String shown(ItemStack s) {
        return s.isEmpty() ? "-" : s.getCount() + " " + s.getItem() + (s.has(DataComponents.CUSTOM_NAME) ? " '" + s.getHoverName().getString() + "'" : "") + (s.isDamaged() ? " worn " + s.getDamageValue() : "");
    }

    private static String all(Container c) {
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) b.append(i).append(": ").append(shown(c.getItem(i))).append("; ");
        return b.append(']').toString();
    }

    private static ItemStack stack(String of) {
        if (of.equals("-")) return ItemStack.EMPTY;
        String[] w = of.split(" ", 3);
        ItemStack s = new ItemStack(RecipeProbe.item(w[1]), Integer.parseInt(w[0]));
        if (w.length < 3) return s;
        for (String more : w[2].split(",")) {
            if (more.startsWith("worn")) s.setDamageValue(Integer.parseInt(more.substring(4)));
            else if (more.startsWith("cost")) s.set(DataComponents.REPAIR_COST, Integer.parseInt(more.substring(4)));
            else s.set(DataComponents.CUSTOM_NAME, Component.literal(more));
        }
        return s;
    }

    /** What the player threw since it was last asked: the items lying about in the game, what the stand-ins asked of Horizon there. */
    private static String thrown(Player player) {
        try {
            StringBuilder heard = (StringBuilder) Class.forName("net.minecraft.world.level.HorizonAsk").getField("THROWN").get(null);
            String all = heard.toString();
            heard.setLength(0);
            return all;
        } catch (ClassNotFoundException inTheGame) {
            StringBuilder b = new StringBuilder();
            for (net.minecraft.world.entity.item.ItemEntity e : player.level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(-30, -90, -30, 30, 330, 30))) {
                b.append(shown(e.getItem())).append(e.getOwner() != null ? " by them" : "").append("; ");
                e.discard();
            }
            return b.toString();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** A menu of the probe's own, over a box of its own and the player's hotbar. */
    private static final class Mine extends AbstractContainerMenu {
        final SimpleContainer box;
        final List<String> told = new ArrayList<>();

        Mine(int size, int most, Inventory bar) {
            super(null, 3);
            box = new SimpleContainer(size) {
                @Override
                public int getMaxStackSize() {
                    return most;
                }
            };
            for (int i = 0; i < size; i++) addSlot(new Slot(box, i, i * 18, 0) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return getContainerSlot() != 3;
                }

                @Override
                protected void onSwapCraft(int n) {
                    told.add("swapped " + n);
                }

                @Override
                protected void onQuickCraft(ItemStack stack, int amount) {
                    told.add("crafted " + shown(stack) + " " + amount);
                }

                @Override
                public void onTake(Player player, ItemStack stack) {
                    told.add("taken " + shown(stack));
                    super.onTake(player, stack);
                }
            });
            if (bar != null) for (int i = 0; i < 9; i++) addSlot(new Slot(bar, i, i * 18, 20));
        }

        DataSlot number(DataSlot slot) {
            return addDataSlot(slot);
        }

        boolean move(ItemStack stack, int from, int to, boolean back) {
            return moveItemStackTo(stack, from, to, back);
        }

        void clear(Player player, Container c) {
            clearContainer(player, c);
        }

        @Override
        public ItemStack quickMoveStack(Player player, int index) {
            return ItemStack.EMPTY;
        }

        @Override
        public void slotsChanged(Container c) {
            told.add("changed " + all(c));
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }
    }

    static void run() {
        Player player;
        try {
            player = ClickProbe.player();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        thrown(player);
        parts();
        clicks(player);
        moves();
        crafting(player);
        anvil(player);
    }

    private static void parts() {
        p("menu numbers", () -> {
            DataSlot n = DataSlot.standalone();
            StringBuilder b = new StringBuilder().append(n.get()).append(n.checkAndClearUpdateFlag());
            n.set(4);
            b.append(' ').append(n.get()).append(n.checkAndClearUpdateFlag()).append(n.checkAndClearUpdateFlag());
            n.set(4);
            b.append(n.checkAndClearUpdateFlag());
            n.set(0);
            return b.append(n.checkAndClearUpdateFlag());
        });
        p("menu listeners", () -> {
            Mine m = new Mine(4, 64, null);
            StringBuilder b = new StringBuilder();
            ContainerListener l = new ContainerListener() {
                @Override
                public void slotChanged(AbstractContainerMenu menu, int slot, ItemStack stack) {
                    b.append("slot ").append(slot).append(' ').append(shown(stack)).append(menu == m).append("; ");
                }

                @Override
                public void dataChanged(AbstractContainerMenu menu, int slot, int value) {
                    b.append("number ").append(slot).append(' ').append(value).append("; ");
                }
            };
            DataSlot n = m.number(DataSlot.standalone());
            n.set(7);
            m.box.setItem(1, stack("5 stone"));
            m.addSlotListener(l);
            b.append("| ");
            m.addSlotListener(l);
            m.broadcastChanges();
            b.append("| ");
            m.box.setItem(1, stack("6 stone"));
            n.set(8);
            m.broadcastChanges();
            b.append("| ");
            m.removeSlotListener(l);
            m.box.setItem(1, ItemStack.EMPTY);
            m.broadcastChanges();
            m.addSlotListener(l);
            return b;
        });
        p("menu places", () -> {
            ContainerLevelAccess here = ContainerLevelAccess.create(null, new BlockPos(1, 2, 3)), none = ContainerLevelAccess.NULL;
            List<Object> ran = new ArrayList<>();
            none.execute((level, pos) -> ran.add(pos));
            return none.evaluate((level, pos) -> 1) + " " + none.evaluate((level, pos) -> 1, 2) + ran;
        });
        p("result container", () -> {
            ResultContainer c = new ResultContainer();
            StringBuilder b = new StringBuilder().append(c.getContainerSize()).append(c.isEmpty()).append(shown(c.getItem(5)));
            c.setItem(3, stack("9 stone"));
            b.append(' ').append(shown(c.getItem(0))).append(c.isEmpty()).append(shown(c.removeItem(2, 3))).append(shown(c.getItem(0)));
            c.setItem(0, stack("2 stone"));
            b.append(' ').append(shown(c.removeItemNoUpdate(8))).append(shown(c.getItem(0))).append(c.stillValid(null)).append(c.getRecipeUsed());
            c.setItem(0, stack("2 stone"));
            c.clearContent();
            return b.append(c.isEmpty()).append(c.getMaxStackSize());
        });
        p("crafting container", () -> {
            Mine m = new Mine(0, 64, null);
            TransientCraftingContainer c = new TransientCraftingContainer(m, 3, 2);
            StringBuilder b = new StringBuilder().append(c.getContainerSize()).append(' ').append(c.getWidth()).append(c.getHeight()).append(c.isEmpty()).append(shown(c.getItem(9)));
            c.setItem(4, stack("5 stone"));
            c.setItem(2, stack("80 dirt"));
            b.append(' ').append(shown(c.removeItem(4, 2))).append(shown(c.removeItem(4, 0))).append(shown(c.removeItem(0, 1))).append(shown(c.removeItemNoUpdate(2))).append(shown(c.removeItemNoUpdate(1)));
            c.setChanged();
            CraftingInput.Positioned in = c.asPositionedCraftInput();
            b.append(' ').append(in.left()).append(in.top()).append(in.input().width()).append(in.input().height()).append(c.asCraftInput().items()).append(c.getItems()).append(m.told);
            c.clearContent();
            return b.append(c.isEmpty()).append(m.told.size()).append(c.stillValid(null));
        });
        p("combiner definition", () -> {
            ItemCombinerMenuSlotDefinition d = ItemCombinerMenuSlotDefinition.create().withSlot(0, 5, 6, s -> s.isEmpty()).withSlot(1, 7, 8, s -> true).withResultSlot(2, 9, 10).build();
            StringBuilder b = new StringBuilder().append(d.getNumOfInputSlots()).append(d.getResultSlotIndex()).append(d.getInputSlotIndexes()).append(d.getSlots().size());
            for (int i = 0; i < 5; i++) b.append(d.hasSlot(i));
            b.append(d.getSlot(1).x()).append(d.getSlot(1).mayPlace().test(ItemStack.EMPTY)).append(d.getResultSlot().slotIndex()).append(' ').append(d.getResultSlot().x()).append(d.getResultSlot().mayPlace().test(ItemStack.EMPTY));
            return b;
        });
        p("combiner definition of nothing", () -> ItemCombinerMenuSlotDefinition.create().build().getNumOfInputSlots());
        p("combiner definition that makes nothing", () -> ItemCombinerMenuSlotDefinition.create().withSlot(0, 5, 6, s -> true).build().getNumOfInputSlots());
        p("combiner definition that takes nothing", () -> ItemCombinerMenuSlotDefinition.create().withResultSlot(0, 5, 6).build().getNumOfInputSlots());
        p("combiner definition out of order", () -> ItemCombinerMenuSlotDefinition.create().withSlot(3, 5, 6, s -> true).withSlot(1, 5, 6, s -> true).withResultSlot(9, 5, 6).build().getInputSlotIndexes());
        p("slot crafted", () -> {
            Mine m = new Mine(1, 64, null);
            StringBuilder b = new StringBuilder();
            for (String[] of : new String[][] {{"3 stone", "9 stone"}, {"9 stone", "3 stone"}, {"-", "4 stone"}, {"4 stone", "4 stone"}}) {
                m.told.clear();
                m.getSlot(0).onQuickCraft(stack(of[0]), stack(of[1]));
                b.append(m.told);
            }
            return b;
        });
        p("quick craft's button", () -> {
            StringBuilder b = new StringBuilder();
            for (int i = -2; i < 20; i++) b.append(AbstractContainerMenu.getQuickcraftType(i)).append(AbstractContainerMenu.getQuickcraftHeader(i)).append(' ');
            for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) b.append(AbstractContainerMenu.getQuickcraftMask(i, j)).append(' ');
            return b;
        });
        p("quick craft's counts", () -> {
            Mine m = new Mine(5, 64, null);
            StringBuilder b = new StringBuilder();
            for (int type = 0; type < 4; type++) for (int slots : new int[] {1, 3, 4}) for (String of : new String[] {"1 stone", "7 stone", "64 stone", "16 bucket"}) {
                Set<Slot> over = new LinkedHashSet<>(m.slots.subList(0, slots));
                b.append(AbstractContainerMenu.getQuickCraftPlaceCount(over, type, stack(of))).append(' ');
            }
            return b;
        });
        p("quick replace", () -> {
            Mine m = new Mine(1, 64, null);
            StringBuilder b = new StringBuilder();
            for (String there : new String[] {"-", "1 stone", "40 stone", "64 stone", "1 stone odd", "16 bucket", "1 diamond_sword"}) for (String with : new String[] {"-", "1 stone", "30 stone", "64 stone", "2 bucket", "1 diamond_sword"}) {
                m.box.setItem(0, stack(there));
                b.append(AbstractContainerMenu.canItemQuickReplace(m.getSlot(0), stack(with), true) ? 'y' : 'n').append(AbstractContainerMenu.canItemQuickReplace(m.getSlot(0), stack(with), false) ? 'y' : 'n').append(' ');
            }
            return b.append(AbstractContainerMenu.canItemQuickReplace(null, ItemStack.EMPTY, true));
        });
        p("blank texts", () -> {
            StringBuilder b = new StringBuilder();
            for (String s : new String[] {null, "", " ", "\t\n", "\u00a0", "\u2007 ", "\u3000", "a", " a ", "\u200b", "\u0000", "\u001f", "\u0085"}) b.append(net.minecraft.util.StringUtil.isBlank(s) ? 'y' : 'n');
            return b;
        });
    }

    private static void clicks(Player player) {
        Inventory inventory = player.getInventory();
        String[] stacks = {"-", "1 stone", "40 stone", "64 stone", "9 bucket", "1 diamond_sword", "1 diamond_sword worn5"};
        for (int button : new int[] {0, 8, 40}) for (int most : new int[] {64, 5}) for (int at : new int[] {0, 3}) for (String held : stacks) for (String there : stacks) {
            if (button != 0 && (most == 5 || at == 3)) continue;
            p("menu key " + button + " of " + held + " over " + there + " in " + at + " of at most " + most, () -> {
                inventory.clearContent();
                Mine m = new Mine(4, most, inventory);
                m.box.getItems().set(at, stack(there));
                inventory.setItem(button, stack(held));
                m.clicked(at, button, ClickType.SWAP, player);
                return all(m.box) + all(inventory) + m.told + thrown(player);
            });
        }
        p("menu key with no room", () -> {
            inventory.clearContent();
            for (int i = 0; i < 36; i++) inventory.setItem(i, stack("64 dirt"));
            inventory.setItem(0, stack("40 stone"));
            Mine m = new Mine(4, 5, inventory);
            m.box.getItems().set(0, stack("2 bucket"));
            m.clicked(0, 0, ClickType.SWAP, player);
            String all = all(m.box) + shown(inventory.getItem(0)) + m.told + thrown(player);
            inventory.clearContent();
            return all;
        });
        for (String there : stacks) for (int button = 0; button < 3; button++) for (String carried : new String[] {"-", "2 dirt"}) {
            int of = button;
            p("menu throws " + there + " button " + button + " carrying " + carried, () -> {
                Mine m = new Mine(4, 64, null);
                m.box.getItems().set(0, stack(there));
                m.setCarried(stack(carried));
                m.clicked(0, of, ClickType.THROW, player);
                return all(m.box) + shown(m.getCarried()) + m.told + thrown(player);
            });
        }
        for (ClickType type : new ClickType[] {ClickType.PICKUP, ClickType.QUICK_MOVE}) for (int button = 0; button < 3; button++) for (String carried : new String[] {"-", "1 dirt", "5 dirt"}) {
            int of = button;
            p("menu clicked outside " + type + " button " + button + " carrying " + carried, () -> {
                Mine m = new Mine(4, 64, null);
                m.setCarried(stack(carried));
                m.clicked(-999, of, type, player);
                m.clicked(-1, of, type, player);
                return shown(m.getCarried()) + m.told + thrown(player);
            });
        }
        String[][] boxes = {{"-", "-", "-", "-", "-"}, {"-", "60 stone", "2 dirt", "-", "1 stone"}, {"64 stone", "1 stone odd", "-", "5 stone", "10 stone"}};
        for (int box = 0; box < boxes.length; box++) for (int type = 0; type < 4; type++) for (int most : new int[] {64, 9}) for (String carried : new String[] {"-", "1 stone", "3 stone", "10 stone", "64 stone", "1 diamond_sword"}) {
            String[] holds = boxes[box];
            int of = type;
            p("menu spreads " + carried + " kind " + type + " over box " + box + " of at most " + most, () -> {
                Mine m = new Mine(5, most, null);
                for (int i = 0; i < 5; i++) m.box.getItems().set(i, stack(holds[i]));
                m.setCarried(stack(carried));
                m.clicked(-999, of << 2, ClickType.QUICK_CRAFT, player);
                for (int i = 0; i < 5; i++) m.clicked(i, of << 2 | 1, ClickType.QUICK_CRAFT, player);
                m.clicked(-999, of << 2 | 2, ClickType.QUICK_CRAFT, player);
                return all(m.box) + shown(m.getCarried()) + m.told;
            });
        }
        p("menu spreads over one", () -> {
            Mine m = new Mine(5, 64, null);
            StringBuilder b = new StringBuilder();
            for (int type = 0; type < 2; type++) {
                m.setCarried(stack("9 stone"));
                m.clicked(-999, type << 2, ClickType.QUICK_CRAFT, player);
                m.clicked(1 + type, type << 2 | 1, ClickType.QUICK_CRAFT, player);
                m.clicked(-999, type << 2 | 2, ClickType.QUICK_CRAFT, player);
                b.append(all(m.box)).append(shown(m.getCarried())).append(' ');
            }
            return b;
        });
        p("menu spreads out of order", () -> {
            Mine m = new Mine(5, 64, null);
            m.setCarried(stack("9 stone"));
            m.clicked(1, 1, ClickType.QUICK_CRAFT, player);
            m.clicked(-999, 2, ClickType.QUICK_CRAFT, player);
            m.clicked(-999, 0, ClickType.QUICK_CRAFT, player);
            m.clicked(0, 1, ClickType.QUICK_CRAFT, player);
            m.clicked(0, 0, ClickType.PICKUP, player);
            String before = all(m.box) + shown(m.getCarried());
            m.clicked(0, 0, ClickType.PICKUP, player);
            return before + " " + all(m.box) + shown(m.getCarried());
        });
        for (int button = 0; button < 3; button++) for (int at : new int[] {0, 2, 3}) for (String carried : new String[] {"-", "1 stone", "60 stone", "64 stone", "2 bucket"}) {
            int of = button;
            p("menu gathers " + carried + " button " + button + " at " + at, () -> {
                Mine m = new Mine(8, 64, null);
                String[] holds = {"-", "64 stone", "3 stone", "5 stone", "1 stone odd", "40 stone", "15 bucket", "2 stone"};
                for (int i = 0; i < 8; i++) m.box.getItems().set(i, stack(holds[i]));
                m.setCarried(stack(carried));
                m.clicked(at, of, ClickType.PICKUP_ALL, player);
                return all(m.box) + shown(m.getCarried()) + m.told;
            });
        }
        p("menu closed carrying", () -> {
            inventory.clearContent();
            Mine m = new Mine(2, 64, null);
            m.box.setItem(0, stack("3 stone"));
            m.box.setItem(1, stack("4 dirt"));
            m.setCarried(stack("5 stone"));
            m.removed(player);
            m.clear(player, m.box);
            String all = shown(m.getCarried()) + all(m.box) + all(inventory) + thrown(player);
            inventory.clearContent();
            return all;
        });
    }

    private static void moves() {
        String[][] boxes = {{"-", "-", "-", "-", "-"}, {"60 stone", "-", "2 dirt", "-", "1 stone"}, {"64 stone", "1 stone odd", "7 dirt", "5 stone", "63 stone"}, {"1 diamond_sword", "15 bucket", "-", "-", "16 bucket"}};
        for (int box = 0; box < boxes.length; box++) for (int most : new int[] {64, 9}) for (String of : new String[] {"1 stone", "10 stone", "64 stone", "9 bucket", "1 diamond_sword"}) for (boolean back : new boolean[] {false, true}) {
            String[] holds = boxes[box];
            p("menu moves " + of + (back ? " back" : "") + " to box " + box + " of at most " + most, () -> {
                StringBuilder b = new StringBuilder();
                for (int[] range : new int[][] {{0, 5}, {1, 3}, {3, 4}, {2, 2}}) {
                    Mine m = new Mine(5, most, null);
                    for (int i = 0; i < 5; i++) m.box.getItems().set(i, stack(holds[i]));
                    ItemStack moved = stack(of);
                    b.append(m.move(moved, range[0], range[1], back)).append(' ').append(shown(moved)).append(all(m.box)).append("  ");
                }
                return b;
            });
        }
    }

    private static String made(Optional<RecipeHolder<CraftingRecipe>> found, CraftingInput in, RecipeManager m) {
        return found.map(r -> r.id() + " " + r.value().getClass().getSimpleName() + " " + shown(r.value().assemble(in, GameProbe.REGISTRIES))).orElse("none") + " leaves " + m.getRemainingItemsFor(RecipeType.CRAFTING, in, GameProbe.LEVEL);
    }

    /** The stand-ins' server, with the probe's recipes. */
    private static void served(RecipeManager m) {
        try {
            Class<?> server = Class.forName("net.minecraft.server.HorizonServer");
            server.getMethod("start").invoke(null);
            server.getMethod("recipes", RecipeManager.class).invoke(null, m);
            Class.forName("net.minecraft.world.level.HorizonAsk").getField("empty").setBoolean(null, true);
        } catch (ClassNotFoundException inTheGame) {
            // Its own.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void crafting(Player player) {
        RecipeManager m = RecipeProbe.manager();
        served(m);
        net.minecraft.world.level.Level level = GameProbe.level();
        String[][] grids = {{"1 barrier", "1 oak_log", "1 dirt"}, {"1 dirt", "1 barrier", "1 oak_wood"}, {"1 barrier", "1 barrier", "1 oak_wood"}, {"1 barrier", "1 oak_log", "1 oak_log"}, {"1 barrier", "1 oak_log"},
            {"1 barrier odd", "3 oak_log odd", "1 dirt"}, {"1 barrier", "1 oak_log", "1 dirt", "1 dirt"}, {"1 lava_bucket", "1 barrier"}, {"2 lava_bucket", "3 barrier"}, {"1 water_bucket", "1 barrier"}, {"1 brick"}, {"1 brick odd"},
            {"1 brick", "1 brick"}, {"1 barrier", "1 barrier", "1 barrier", "1 barrier"}};
        for (String[] grid : grids) {
            p("crafted of " + String.join(", ", grid), () -> {
                List<ItemStack> cells = new ArrayList<>();
                for (int i = 0; i < 9; i++) cells.add(i % 2 == 0 && i / 2 < grid.length ? stack(grid[i / 2]) : ItemStack.EMPTY);
                CraftingInput in = CraftingInput.of(3, 3, cells);
                return made(m.getRecipeFor(RecipeType.CRAFTING, in, GameProbe.LEVEL), in, m);
            });
        }
        p("crafting recipes known", () -> {
            StringBuilder b = new StringBuilder();
            RecipeHolder<CraftingRecipe> last = null;
            for (RecipeHolder<CraftingRecipe> r : m.getAllRecipesFor(RecipeType.CRAFTING)) {
                if (!r.id().getNamespace().equals("horizonprobe")) continue;
                CraftingRecipe c = r.value();
                b.append(r.id().getPath()).append(' ').append(c.getGroup()).append(c.category()).append(shown(c.getResultItem(null))).append(c.canCraftInDimensions(1, 2)).append(c.canCraftInDimensions(2, 2)).append(c.getIngredients().size())
                        .append(c.isSpecial()).append(c.isIncomplete()).append(net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER.getKey(c.getSerializer())).append("; ");
                if (r.id().getPath().equals("craft/twice")) last = r;
            }
            CraftingInput in = CraftingInput.of(1, 1, List.of(stack("1 brick")));
            return b + " " + m.getRecipeFor(RecipeType.CRAFTING, in, GameProbe.LEVEL, last).get().id() + " " + m.getRecipeFor(RecipeType.CRAFTING, in, GameProbe.LEVEL, (RecipeHolder<CraftingRecipe>) null).get().id();
        });
        Codec<ShapelessRecipe> codec = RecipeSerializer.SHAPELESS_RECIPE.codec().codec();
        String dirt = "{\"item\":\"minecraft:dirt\"}", ten = String.join(",", java.util.Collections.nCopies(10, dirt));
        for (String file : new String[] {"{\"ingredients\":[" + dirt + "],\"result\":{\"id\":\"minecraft:coal\"}}", "{\"ingredients\":[" + dirt + ",[" + dirt + ",{\"tag\":\"horizonprobe:woods\"}]],\"result\":{\"id\":\"minecraft:coal\",\"count\":3},\"group\":\"g\",\"category\":\"redstone\"}",
            "{\"ingredients\":[],\"result\":{\"id\":\"minecraft:coal\"}}", "{\"ingredients\":[" + ten + "],\"result\":{\"id\":\"minecraft:coal\"}}", "{\"ingredients\":[[]],\"result\":{\"id\":\"minecraft:coal\"}}", "{\"result\":{\"id\":\"minecraft:coal\"}}",
            "{\"ingredients\":[" + dirt + "]}", "{\"ingredients\":[" + dirt + "],\"result\":{\"id\":\"minecraft:coal\"},\"category\":\"nope\"}", "{\"ingredients\":[" + dirt + "],\"result\":{\"id\":\"minecraft:coal\",\"count\":65}}"}) {
            p("shapeless file " + file.replace(ten, "ten"), () -> {
                com.mojang.serialization.DataResult<ShapelessRecipe> read = codec.parse(RegistryCodecProbe.json(), JsonParser.parseString(file));
                if (read.result().isEmpty()) return IngredientProbe.shown(read.map(r -> "read"));
                ShapelessRecipe r = read.result().get();
                return r.getGroup() + r.category() + shown(r.getResultItem(null)) + r.getIngredients().size() + " back " + IngredientProbe.shown(codec.encodeStart(RegistryCodecProbe.json(), r));
            });
        }
        Inventory inventory = player.getInventory();
        inventory.clearContent();
        CraftingMenu menu = new CraftingMenu(6, inventory, new ContainerLevelAccess() {
            @Override
            public <T> Optional<T> evaluate(java.util.function.BiFunction<net.minecraft.world.level.Level, BlockPos, T> f) {
                return Optional.of(f.apply(level, new BlockPos(0, 100, 0)));
            }
        });
        p("crafting menu", () -> {
            StringBuilder b = new StringBuilder().append(menu.slots.size()).append(' ').append(menu.getResultSlotIndex()).append(menu.getGridWidth()).append(menu.getGridHeight()).append(menu.getSize()).append(menu.shouldMoveToInventory(0)).append(menu.shouldMoveToInventory(1));
            for (Slot s : menu.slots) b.append(' ').append(s.x).append(',').append(s.y).append(s.container == inventory ? "p" : "o").append(s.getContainerSlot()).append(s.isFake() ? "f" : "").append(s.mayPlace(stack("1 dirt")) ? "" : "n");
            return b;
        });
        Supplier<String> state = () -> shown(menu.getSlot(0).getItem()) + " grid " + all(menu.getSlot(1).container) + " theirs " + all(inventory) + " carried " + shown(menu.getCarried()) + " thrown " + thrown(player);
        // One after the other, on the same menu.
        Object[][] steps = {{"put", 1, "5 lava_bucket"}, {"put", 5, "3 barrier"}, {"click", 0, 0, ClickType.PICKUP}, {"click", 0, 0, ClickType.PICKUP}, {"click", -999, 0, ClickType.PICKUP}, {"click", 0, 0, ClickType.QUICK_MOVE},
            {"put", 1, "3 brick"}, {"click", 0, 2, ClickType.SWAP}, {"click", 0, 0, ClickType.THROW}, {"click", 0, 1, ClickType.THROW}, {"put", 2, "2 brick"}, {"click", 0, 1, ClickType.PICKUP}, {"put", 40, "7 dirt"},
            {"click", 40, 0, ClickType.QUICK_MOVE}, {"click", 1, 0, ClickType.QUICK_MOVE}, {"put", 1, "64 dirt"}, {"put", 20, "3 oak_log"}, {"click", 20, 0, ClickType.QUICK_MOVE}, {"carry", 0, "1 netherite_ingot"}, {"put", 3, "5 netherite_ingot"}, {"click", 9, 0, ClickType.PICKUP_ALL},
            {"put", 1, "9 brick"}, {"put", 2, "-"}, {"put", 3, "-"}, {"carry", 0, "-"}, {"click", 0, 0, ClickType.QUICK_MOVE}, {"close"}};
        int n = 0;
        for (Object[] step : steps) {
            p("crafting menu step " + n++ + " " + java.util.Arrays.toString(step), () -> {
                switch ((String) step[0]) {
                    case "put" -> menu.getSlot((Integer) step[1]).set(stack((String) step[2]));
                    case "carry" -> menu.setCarried(stack((String) step[2]));
                    case "click" -> menu.clicked((Integer) step[1], (Integer) step[2], (ClickType) step[3], player);
                    default -> menu.removed(player);
                }
                return state.get();
            });
        }
        inventory.clearContent();
    }

    private static void anvil(Player player) {
        Inventory inventory = player.getInventory();
        String[] firsts = {"-", "1 dirt", "5 dirt", "1 diamond_sword", "1 diamond_sword worn1000", "1 diamond_sword worn1560,cost3", "1 diamond_sword worn10,Bob", "1 diamond_sword cost45", "1 diamond_sword cost-3", "1 bucket cost2147483647"};
        String[] seconds = {"-", "1 dirt", "1 diamond", "3 diamond", "64 diamond cost2", "1 diamond_sword", "1 diamond_sword worn1500,cost7", "1 diamond_axe", "1 enchanted_book"};
        String[] names = {null, "", "Bob", "  ", "Diamond Sword"};
        for (boolean creative : new boolean[] {false, true}) for (String first : firsts) for (String second : seconds) {
            if (creative && second.contains("dirt")) continue;
            p("anvil of " + first + " and " + second + (creative ? " in creative" : ""), () -> {
                StringBuilder b = new StringBuilder();
                for (String name : names) {
                    player.getAbilities().instabuild = creative;
                    player.experienceLevel = 60;
                    levels(60);
                    inventory.clearContent();
                    AnvilMenu a = new AnvilMenu(5, inventory);
                    if (name != null) b.append(a.setItemName(name));
                    a.getSlot(0).set(stack(first));
                    a.getSlot(1).set(stack(second));
                    ItemStack made = a.getSlot(2).getItem();
                    b.append(a.getCost()).append(' ').append(a.repairItemCountCost).append(' ').append(shown(made)).append(made.isEmpty() ? "" : " then " + made.getOrDefault(DataComponents.REPAIR_COST, 0)).append(a.getSlot(2).mayPickup(player));
                    if (!made.isEmpty()) {
                        a.clicked(2, 0, ClickType.PICKUP, player);
                        b.append(" taken ").append(shown(a.getCarried())).append(all(a.getSlot(0).container)).append(a.getCost()).append(' ').append(levels(-1) < 0 ? player.experienceLevel : levels(-1));
                    }
                    b.append(" | ");
                }
                player.getAbilities().instabuild = false;
                return b;
            });
        }
        p("anvil of a thing that takes no book", () -> {
            StringBuilder b = new StringBuilder();
            ItemStack book = new ItemStack(RecipeProbe.item("enchanted_book"));
            book.enchant(GameProbe.registries().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS), 3);
            for (boolean creative : new boolean[] {false, true}) for (String name : new String[] {null, "Bob"}) {
                player.getAbilities().instabuild = creative;
                inventory.clearContent();
                AnvilMenu a = new AnvilMenu(5, inventory);
                if (name != null) a.setItemName(name);
                a.getSlot(0).set(new ItemStack(ComponentProbe.BOOKLESS.get()));
                a.getSlot(1).set(book.copy());
                b.append(a.getCost()).append(' ').append(a.repairItemCountCost).append(' ').append(shown(a.getSlot(2).getItem())).append(" | ");
            }
            player.getAbilities().instabuild = false;
            return b;
        });
        p("anvil menu", () -> {
            inventory.clearContent();
            AnvilMenu a = new AnvilMenu(5, inventory);
            StringBuilder b = new StringBuilder().append(a.slots.size()).append(' ').append(a.getResultSlot()).append(a.getSlotToQuickMoveTo(ItemStack.EMPTY)).append(a.stillValid(player));
            for (Slot s : a.slots) b.append(' ').append(s.x).append(',').append(s.y).append(s.container == inventory ? "p" : "o").append(s.getContainerSlot()).append(s.isFake() ? "f" : "").append(s.mayPlace(stack("1 dirt")) ? "" : "n");
            return b.append(' ').append(a.setItemName("x".repeat(50))).append(a.setItemName("y".repeat(51))).append(a.setItemName("a\u00a7b\nc")).append(a.setItemName("abc")).append(AnvilMenu.calculateIncreasedRepairCost(0)).append(' ')
                    .append(AnvilMenu.calculateIncreasedRepairCost(3)).append(' ').append(AnvilMenu.calculateIncreasedRepairCost(2000000000));
        });
        p("anvil too dear", () -> {
            player.experienceLevel = 1;
            levels(1);
            AnvilMenu a = new AnvilMenu(5, inventory);
            a.getSlot(0).set(stack("1 diamond_sword worn1200"));
            a.getSlot(1).set(stack("4 diamond"));
            a.clicked(2, 0, ClickType.PICKUP, player);
            String all = shown(a.getCarried()) + a.getCost() + a.getSlot(2).mayPickup(player);
            player.experienceLevel = 0;
            levels(0);
            return all;
        });
        p("anvil moves", () -> {
            StringBuilder b = new StringBuilder();
            inventory.clearContent();
            player.experienceLevel = 60;
            levels(60);
            AnvilMenu a = new AnvilMenu(5, inventory, ContainerLevelAccess.create(GameProbe.level(), new BlockPos(0, 100, 0)));
            a.getSlot(0).set(stack("1 diamond_sword worn1200"));
            a.getSlot(20).set(stack("4 diamond"));
            for (int at : new int[] {20, 2, 1, 0, 38, 37}) {
                a.clicked(at, 0, ClickType.QUICK_MOVE, player);
                b.append(all(a.getSlot(0).container)).append(shown(a.getSlot(2).getItem())).append(all(inventory)).append("| ");
            }
            a.getSlot(0).set(stack("3 dirt"));
            a.removed(player);
            b.append(all(a.getSlot(0).container)).append(all(inventory));
            inventory.clearContent();
            player.experienceLevel = 0;
            levels(0);
            return b;
        });
    }

    /** The experience the stand-ins' Horizon says the player has: set when it isn't negative; -1 in the game, whose player keeps their own. */
    private static int levels(int set) {
        try {
            java.lang.reflect.Field levels = Class.forName("net.minecraft.world.level.HorizonAsk").getField("levels");
            if (set >= 0) levels.setInt(null, set);
            return levels.getInt(null);
        } catch (ClassNotFoundException inTheGame) {
            return -1;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }
}
