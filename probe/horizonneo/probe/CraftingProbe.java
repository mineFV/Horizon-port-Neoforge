package horizonneo.probe;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/**
 * What a recipe is matched against, as GameProbe observes the rest (see there): the game's crafting input (a grid cut to
 * what it holds), its positioned record, one stack's input, RecipeInput's own default; and, in a server, its recipe
 * manager on inputs that hold nothing.
 */
final class CraftingProbe {
    private CraftingProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static void run() {
        p("crafting input empty", () -> {
            CraftingInput e = CraftingInput.EMPTY;
            return e.width() + " " + e.height() + " " + e.size() + " " + e.isEmpty() + " " + e.items() + " " + e.items().getClass().getName() + " " + e.ingredientCount()
                    + " " + e.equals(CraftingInput.EMPTY) + " " + e.equals(null) + " " + e.equals("") + " " + (e.items() == e.items()) + " " + e.hashCode()
                    + " " + e.toString().equals("net.minecraft.world.item.crafting.CraftingInput@" + Integer.toHexString(e.hashCode()));
        });
        p("crafting input positioned empty", () -> {
            CraftingInput.Positioned e = CraftingInput.Positioned.EMPTY;
            CraftingInput.Positioned same = new CraftingInput.Positioned(CraftingInput.EMPTY, 0, 0), moved = new CraftingInput.Positioned(CraftingInput.EMPTY, 1, 2);
            return (e.input() == CraftingInput.EMPTY) + " " + e.left() + " " + e.top() + " " + e.equals(same) + " " + e.equals(moved) + " " + e.equals(null)
                    + " " + moved.toString().replace(String.valueOf(CraftingInput.EMPTY), "EMPTY") + " " + e.toString().replace(String.valueOf(CraftingInput.EMPTY), "EMPTY")
                    + " " + e.hashCode() + " " + same.hashCode() + " " + moved.hashCode();
        });
    }

    static ItemStack stack(net.minecraft.world.level.ItemLike item, int n) {
        return new ItemStack(item, n);
    }

    /** An input's own answers; whether its list is the one it was made of, whether it is the empty one. */
    static String read(CraftingInput c, List<ItemStack> of) {
        return c.width() + "x" + c.height() + " " + c.size() + (c.isEmpty() ? " empty " : " holds ") + c.ingredientCount() + " " + c.items() + " " + (c.items() == of) + (c == CraftingInput.EMPTY);
    }

    /** What stacks need the game started. */
    static void started() {
        ItemStack e = ItemStack.EMPTY, a = stack(Items.COAL, 1), b = stack(Items.DIAMOND, 3), z = stack(Items.COAL, 0);
        // Every grid of up to three by three in which each cell holds something or nothing.
        for (int w = 1; w <= 3; w++) {
            for (int h = 1; h <= 3; h++) {
                int width = w, height = h;
                p("crafting grids " + w + "x" + h, () -> {
                    StringBuilder s = new StringBuilder();
                    for (int bits = 0; bits < 1 << width * height; bits++) {
                        List<ItemStack> items = new ArrayList<>();
                        for (int i = 0; i < width * height; i++) items.add((bits >> i & 1) != 0 ? stack(Items.COAL, i + 1) : e);
                        CraftingInput.Positioned p = CraftingInput.ofPositioned(width, height, items);
                        s.append(p.left()).append(',').append(p.top()).append(' ').append(p.input().width()).append('x').append(p.input().height()).append(' ').append(p.input().ingredientCount())
                                .append(p == CraftingInput.Positioned.EMPTY).append(p.input().items() == items).append(CraftingInput.of(width, height, items).equals(p.input())).append(':');
                        for (ItemStack i : p.input().items()) s.append(i.getCount());
                        s.append(' ').append(p.input().hashCode() == 31 * (31 * ItemStack.hashStackList(p.input().items()) + p.input().width()) + p.input().height()).append("; ");
                    }
                    return s;
                });
            }
        }
        Object[][] grids = {{"short", 3, 3, List.of(a)}, {"empties too short", 3, 3, List.of(e, e)}, {"long", 1, 1, List.of(a, b, a)}, {"none", 0, 0, List.of()}, {"no width", 0, 3, List.of()},
            {"none of one", 0, 0, List.of(a)}, {"no height", 3, 0, List.of(a)}, {"no count", 3, 1, List.of(z, z, z)}, {"no count but one", 3, 1, List.of(z, b, z)}, {"wide", 5, 2, List.of(e, e, a, e, e, e, b, e, e, e)},
            {"null later", 1, 1, Arrays.asList(a, null)}, {"null item", 1, 1, Arrays.asList((ItemStack) null)}, {"no list", 1, 1, null}, {"no list, no width", 0, 1, null}};
        for (Object[] g : grids) {
            @SuppressWarnings("unchecked") List<ItemStack> items = (List<ItemStack>) g[3];
            p("crafting input " + g[0], () -> {
                CraftingInput.Positioned p = CraftingInput.ofPositioned((Integer) g[1], (Integer) g[2], items);
                return read(p.input(), items) + " at " + p.left() + "," + p.top() + " " + read(CraftingInput.of((Integer) g[1], (Integer) g[2], items), items);
            });
        }
        CraftingInput c = CraftingInput.of(2, 2, List.of(a, b, e, a)), same = CraftingInput.of(2, 2, new ArrayList<>(List.of(stack(Items.COAL, 1), stack(Items.DIAMOND, 3), e, stack(Items.COAL, 1)))),
                fewer = CraftingInput.of(2, 2, List.of(a, stack(Items.DIAMOND, 2), e, a)), row = CraftingInput.of(4, 1, List.of(a, b, e, a)), column = CraftingInput.of(1, 4, List.of(a, b, e, a));
        p("crafting input getItem", () -> {
            StringBuilder s = new StringBuilder();
            for (int i = -1; i < 5; i++) {
                int at = i;
                s.append(LightProbe.t(() -> c.getItem(at))).append(' ');
            }
            for (int[] at : new int[][] {{0, 0}, {1, 0}, {0, 1}, {1, 1}, {2, 0}, {-1, 1}, {0, 2}, {3, 0}}) s.append(LightProbe.t(() -> c.getItem(at[0], at[1]))).append(' ');
            return s.append(c.getItem(0) == a);
        });
        p("crafting input equals", () -> c.equals(same) + " " + c.equals(fewer) + " " + c.equals(row) + " " + row.equals(column) + " " + c.equals(c) + " " + c.equals(null) + " " + c.equals("x")
                + " " + (c.hashCode() == same.hashCode()) + " " + (c.hashCode() == fewer.hashCode()) + " " + (c.hashCode() - row.hashCode()) + " " + (c.hashCode() - column.hashCode())
                + " " + CraftingInput.of(1, 1, List.of(a, b)).equals(CraftingInput.of(1, 1, List.of(a, b))) + " " + CraftingInput.of(1, 1, List.of(a, b)).equals(CraftingInput.of(1, 1, List.of(a)))
                + " " + CraftingInput.of(1, 1, List.of(a, e)).equals(CraftingInput.of(1, 1, List.of(a))));
        p("crafting input changed after", () -> {
            ItemStack mine = stack(Items.COAL, 5);
            List<ItemStack> list = new ArrayList<>(List.of(e, mine));
            CraftingInput in = CraftingInput.of(1, 2, list), whole = CraftingInput.of(1, 1, List.of(mine));
            mine.setCount(0);
            list.set(0, b);
            return read(in, list) + " " + read(whole, null) + " " + in.equals(CraftingInput.EMPTY);
        });
        SingleRecipeInput one = new SingleRecipeInput(b);
        p("single input", () -> one + " " + one.size() + " " + one.isEmpty() + " " + (one.getItem(0) == b) + " " + LightProbe.t(() -> one.getItem(1)) + " " + LightProbe.t(() -> one.getItem(-1))
                + " " + new SingleRecipeInput(e).isEmpty() + " " + new SingleRecipeInput(z).isEmpty() + " " + one.equals(new SingleRecipeInput(b)) + " " + one.equals(new SingleRecipeInput(stack(Items.DIAMOND, 3)))
                + " " + LightProbe.t(() -> new SingleRecipeInput(null).isEmpty()) + " " + new SingleRecipeInput(null));
        for (int at = -1; at < 4; at++) {
            int holds = at;
            p("recipe input isEmpty " + at, () -> {
                List<String> asked = new ArrayList<>();
                RecipeInput mine = new RecipeInput() {
                    @Override
                    public ItemStack getItem(int i) {
                        asked.add("item " + i);
                        return i == holds ? a : e;
                    }

                    @Override
                    public int size() {
                        asked.add("size");
                        return 3;
                    }
                };
                return mine.isEmpty() + " " + asked;
            });
        }
        // The manager of the level's server, and what it gives inputs that hold nothing.
        p("recipe manager", () -> {
            net.minecraft.server.level.ServerLevel level = GameProbe.level();
            RecipeManager m = level.getRecipeManager();
            return (m == level.getRecipeManager()) + " " + (m == level.getServer().getRecipeManager()) + " " + (level.getServer() == level.getServer()) + " "
                    + (level.getServer() == net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer()) + " " + m.getRecipeFor(RecipeType.CRAFTING, CraftingInput.EMPTY, level)
                    + m.getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(3, 3, List.of(e, e, e, e, e, e, e, e, e)), level) + m.getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(e), level)
                    + m.getRecipeFor(RecipeType.CRAFTING, CraftingInput.EMPTY, null) + m.getRecipeFor(null, CraftingInput.EMPTY, level) + " "
                    + LightProbe.t(() -> m.getRecipeFor(RecipeType.CRAFTING, null, level));
        });
        // Its registries: one object, the levels' too, each asked by its key.
        p("server registries", () -> {
            net.minecraft.server.level.ServerLevel level = GameProbe.level();
            net.minecraft.core.RegistryAccess access = level.registryAccess();
            return (access == level.registryAccess()) + " " + (access == level.getServer().registryAccess()) + " " + (((net.minecraft.world.level.LevelReader) level).registryAccess() == access) + " "
                    + (access.registryOrThrow(net.minecraft.core.registries.Registries.ITEM) == net.minecraft.core.registries.BuiltInRegistries.ITEM);
        });
    }
}
