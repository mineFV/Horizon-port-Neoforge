package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.List;
import java.util.Random;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.TagParser;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.energy.ComponentEnergyStorage;
import net.neoforged.neoforge.energy.EmptyEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.EmptyFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.capability.templates.VoidFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.EmptyItemHandler;
import net.neoforged.neoforge.items.wrapper.ForwardingItemHandler;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;

/** NeoForge's ready-made stores, which most mods' machines keep what they hold in (2026-12-29): a list of stacks as an item handler, a tank, an item's energy, the empty ones. */
final class HandlerProbe {
    private HandlerProbe() {}

    static void run() {
        items();
        tanks();
        contents();
        held();
        energy();
    }

    private static HolderLookup.Provider registries() {
        return GameProbe.registries();
    }

    private static final Item[] ITEMS = {Items.COAL, Items.DIAMOND, Items.DIAMOND_SWORD, Items.ENDER_PEARL, Items.COAL};

    private static ItemStack stack(Random r) {
        if (r.nextInt(6) == 0) return ItemStack.EMPTY;
        ItemStack stack = new ItemStack(ITEMS[r.nextInt(ITEMS.length)], 1 + r.nextInt(r.nextInt(5) == 0 ? 99 : 20));
        if (r.nextInt(9) == 0) stack.set(DataComponents.DAMAGE, 3);
        return stack;
    }

    /** One that writes down what it is told. */
    private static final class Kept extends ItemStackHandler {
        final StringBuilder told = new StringBuilder();
        final int limit;
        final boolean picky;

        Kept(int size, int limit, boolean picky) {
            super(size);
            this.limit = limit;
            this.picky = picky;
        }

        @Override
        public int getSlotLimit(int slot) {
            return limit < 0 ? super.getSlotLimit(slot) : limit;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (picky) told.append(" valid").append(slot);
            return !picky || slot != 0 && super.isItemValid(slot, stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            told.append(" changed").append(slot);
        }

        @Override
        protected void onLoad() {
            told.append(" loaded");
        }

        String all() {
            return stacks + told.toString();
        }
    }

    private static void items() {
        Random r = new Random(77);
        for (int n = 0; n < 160; n++) {
            int size = 1 + r.nextInt(3), limit = r.nextInt(3) == 0 ? r.nextInt(3) * 20 : -1;
            boolean picky = r.nextInt(4) == 0;
            int[] what = new int[6], slot = new int[6], amount = new int[6];
            boolean[] only = new boolean[6];
            ItemStack[] with = new ItemStack[6];
            for (int k = 0; k < 6; k++) {
                what[k] = r.nextInt(4);
                slot[k] = r.nextInt(size);
                amount[k] = r.nextInt(8) == 0 ? r.nextInt(120) - 1 : 1 + r.nextInt(20);
                only[k] = r.nextInt(3) == 0;
                with[k] = stack(r);
            }
            p("a list of stacks as a handler " + n, () -> {
                Kept kept = new Kept(size, limit, picky);
                StringBuilder all = new StringBuilder(kept.getSlots() + " " + kept.getSlotLimit(0));
                for (int k = 0; k < 6; k++) {
                    ItemStack given = with[k].copy();
                    Object back = switch (what[k]) {
                        case 0 -> {
                            kept.setStackInSlot(slot[k], given);
                            yield "set";
                        }
                        case 1, 2 -> kept.insertItem(slot[k], given, only[k]);
                        default -> kept.extractItem(slot[k], amount[k], only[k]);
                    };
                    all.append(" | ").append(what[k]).append(slot[k]).append(only[k] ? "? " : " ").append(back).append(" given ").append(given).append(back == given ? " itself " : " ").append(kept.all());
                    kept.told.setLength(0);
                }
                CompoundTag tag = kept.serializeNBT(registries());
                Kept other = new Kept(1, -1, false);
                other.deserializeNBT(registries(), tag);
                return all + " saved " + tag + " read " + other.all() + " " + new RecipeWrapper(kept).size() + new RecipeWrapper(kept).getItem(0) + new RecipeWrapper(kept).isEmpty();
            });
        }
        // Whether what a slot holds is the stack given, its copy, and which is changed.
        p("a stack set is itself", () -> {
            Kept kept = new Kept(2, -1, false);
            ItemStack coal = new ItemStack(Items.COAL, 5), more = new ItemStack(Items.COAL, 80), sword = new ItemStack(Items.DIAMOND_SWORD, 2);
            kept.setStackInSlot(0, coal);
            boolean set = kept.getStackInSlot(0) == coal;
            kept.insertItem(1, more, false);
            boolean put = kept.getStackInSlot(1) == more;
            kept.setStackInSlot(1, ItemStack.EMPTY);
            ItemStack few = new ItemStack(Items.COAL, 9);
            ItemStack left = kept.insertItem(1, few, false);
            boolean whole = kept.getStackInSlot(1) == few;
            kept.insertItem(1, coal, false);
            boolean grown = kept.getStackInSlot(1) == few;
            ItemStack some = kept.extractItem(1, 3, false);
            boolean same = kept.getStackInSlot(1) == few;
            ItemStack rest = kept.extractItem(1, 64, false);
            return set + " " + put + " " + whole + " " + grown + " " + same + " " + (rest == few) + " " + some + " " + rest + " " + left + " " + few + " " + kept.insertItem(0, sword, true) + " " + (kept.extractItem(0, 64, true) == coal);
        });
        for (int slot : new int[] {-1, 1, 7}) {
            p("a slot that isn't there " + slot, () -> {
                StringBuilder all = new StringBuilder();
                for (int k = 0; k < 6; k++) {
                    ItemStackHandler one = new ItemStackHandler();
                    try {
                        all.append(switch (k) {
                            case 0 -> one.getStackInSlot(slot);
                            case 1 -> one.insertItem(slot, new ItemStack(Items.COAL), false);
                            case 2 -> one.extractItem(slot, 1, false);
                            case 3 -> one.extractItem(slot, 0, false);
                            case 4 -> one.insertItem(slot, ItemStack.EMPTY, false);
                            default -> {
                                one.setStackInSlot(slot, ItemStack.EMPTY);
                                yield "set";
                            }
                        });
                    } catch (RuntimeException e) {
                        all.append(e);
                    }
                    all.append("; ");
                }
                return all;
            });
        }
        for (String tag : new String[] {"{}", "{Size:3}", "{Size:3b,Items:[{Slot:0,id:\"minecraft:coal\",count:3}]}", "{Items:[{Slot:0,id:\"minecraft:coal\",count:3},{Slot:1,id:\"minecraft:coal\",count:4},{Slot:-1,id:\"minecraft:coal\",count:5}]}",
                "{Size:2,Items:[{Slot:1b,id:\"minecraft:diamond\",count:70},{Slot:0,id:\"minecraft:diamond\",count:7,components:{\"minecraft:damage\":2}}]}", "{Size:1,Items:[{Slot:0,id:\"minecraft:air\",count:3}]}", "{Size:0}"}) {
            p("a list of stacks read of " + tag, () -> {
                Kept kept = new Kept(2, -1, false);
                kept.setStackInSlot(1, new ItemStack(Items.DIAMOND, 4));
                kept.told.setLength(0);
                kept.deserializeNBT(registries(), read(tag));
                return kept.all();
            });
        }
        p("a handler made of a list", () -> {
            NonNullList<ItemStack> list = NonNullList.withSize(2, ItemStack.EMPTY);
            ItemStackHandler over = new ItemStackHandler(list);
            over.setStackInSlot(1, new ItemStack(Items.COAL, 3));
            boolean theirs = list.get(1).getCount() == 3;
            over.setSize(4);
            return theirs + " " + over.getSlots() + " " + list.size() + " " + new ItemStackHandler().getSlots() + " " + over.isItemValid(9, ItemStack.EMPTY) + " " + over.getSlotLimit(99);
        });
        p("no handler at all", () -> {
            IItemHandler none = EmptyItemHandler.INSTANCE;
            ItemStack coal = new ItemStack(Items.COAL, 5);
            return none.getSlots() + " " + none.getStackInSlot(3) + " " + (none.insertItem(0, coal, false) == coal) + " " + none.extractItem(0, 5, false) + " " + none.getSlotLimit(0) + " " + none.isItemValid(0, coal);
        });
        p("a handler asked for at each question", () -> {
            int[] asked = {0};
            ItemStackHandler one = new ItemStackHandler(2);
            ForwardingItemHandler to = new ForwardingItemHandler(() -> {
                asked[0]++;
                return one;
            });
            return to.insertItem(1, new ItemStack(Items.COAL, 70), false) + " " + to.getStackInSlot(1) + " " + to.getSlots() + " " + to.extractItem(1, 5, false) + " " + to.getSlotLimit(0) + " " + to.isItemValid(0, ItemStack.EMPTY) + " " + asked[0] + " "
                    + new ForwardingItemHandler(one).getStackInSlot(1);
        });
    }

    private static CompoundTag read(String tag) {
        try {
            return TagParser.parseTag(tag);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static final Fluid[] FLUIDS = {Fluids.WATER, Fluids.LAVA, Fluids.WATER};

    private static FluidStack fluid(Random r) {
        if (r.nextInt(7) == 0) return FluidStack.EMPTY;
        FluidStack stack = new FluidStack(FLUIDS[r.nextInt(3)], 1 + r.nextInt(r.nextInt(3) == 0 ? 3000 : 600));
        if (r.nextInt(8) == 0) stack.set(DataComponents.DAMAGE, 1);
        return stack;
    }

    private static final class Tank extends FluidTank {
        final StringBuilder told = new StringBuilder();

        Tank(int capacity, boolean picky) {
            super(capacity, picky ? stack -> stack.getFluid() == Fluids.WATER : stack -> true);
        }

        @Override
        protected void onContentsChanged() {
            told.append(" changed");
        }
    }

    private static String of(FluidStack stack) {
        return stack + "*" + stack.getAmount() + (stack.isEmpty() ? "-" : stack.getComponentsPatch());
    }

    private static void tanks() {
        Random r = new Random(78);
        for (int n = 0; n < 120; n++) {
            int capacity = new int[] {1000, 0, 500, 2500}[r.nextInt(4)];
            boolean picky = r.nextInt(4) == 0;
            int[] what = new int[7], amount = new int[7];
            FluidAction[] action = new FluidAction[7];
            FluidStack[] with = new FluidStack[7];
            for (int k = 0; k < 7; k++) {
                what[k] = r.nextInt(9);
                amount[k] = r.nextInt(9) == 0 ? -5 + r.nextInt(6) : r.nextInt(900);
                action[k] = r.nextInt(3) == 0 ? FluidAction.SIMULATE : FluidAction.EXECUTE;
                with[k] = fluid(r);
            }
            p("a tank " + n, () -> {
                Tank tank = new Tank(capacity, picky);
                StringBuilder all = new StringBuilder(tank.getTanks() + " " + tank.getTankCapacity(3) + " " + tank.getSpace() + tank.isEmpty());
                for (int k = 0; k < 7; k++) {
                    FluidStack given = with[k].copy();
                    Object back = switch (what[k]) {
                        case 0 -> {
                            tank.setFluid(given);
                            yield "set" + (tank.getFluid() == given);
                        }
                        case 1 -> of(tank.drain(given, action[k]));
                        case 2, 3 -> of(tank.drain(amount[k], action[k]));
                        case 4 -> tank.setCapacity(capacity + 300).getCapacity();
                        default -> tank.fill(given, action[k]);
                    };
                    all.append(" | ").append(what[k]).append(action[k] == FluidAction.EXECUTE ? " " : "? ").append(back).append(" given ").append(of(given)).append(" has ").append(of(tank.getFluid())).append(' ').append(tank.getFluidAmount()).append(' ')
                            .append(tank.getSpace()).append(tank.isEmpty()).append(tank.isFluidValid(0, given)).append(tank.told);
                    tank.told.setLength(0);
                }
                CompoundTag tag = new CompoundTag(), saved = tank.writeToNBT(registries(), tag);
                return all + " saved " + saved + (saved == tag) + " read " + of(new Tank(10, false).readFromNBT(registries(), saved).getFluid());
            });
        }
        p("a tank read of nothing", () -> {
            Tank tank = new Tank(10, false);
            tank.setFluid(new FluidStack(Fluids.WATER, 5));
            return of(tank.readFromNBT(registries(), new CompoundTag()).getFluid()) + tank.told + " " + (tank.setValidator(null).isFluidValid(new FluidStack(Fluids.LAVA, 1))) + " " + tank.setValidator(s -> false).isFluidValid(new FluidStack(Fluids.LAVA, 1));
        });
        p("fluids of nothing", () -> {
            StringBuilder all = new StringBuilder();
            for (IFluidHandler h : new IFluidHandler[] {EmptyFluidHandler.INSTANCE, VoidFluidHandler.INSTANCE}) {
                FluidStack lava = new FluidStack(Fluids.LAVA, 70);
                all.append(h.getTanks()).append(' ').append(of(h.getFluidInTank(0))).append(' ').append(h.getTankCapacity(0)).append(h.isFluidValid(0, lava)).append(h.fill(lava, FluidAction.EXECUTE)).append(' ')
                        .append(of(h.drain(lava, FluidAction.EXECUTE))).append(of(h.drain(5, FluidAction.EXECUTE))).append(of(lava)).append("; ");
            }
            return all;
        });
        for (int amount : new int[] {-3, 0, 1, 40, 100, 500}) {
            p("a fluid stack taken apart " + amount, () -> {
                FluidStack one = new FluidStack(Fluids.WATER, 100), two = one.copy(), three = one.copy(), none = FluidStack.EMPTY.copy();
                FluidStack split = one.split(amount), all = two.copyAndClear();
                three.limitSize(amount);
                none.limitSize(amount);
                return of(split) + " " + of(one) + " " + of(all) + " " + of(two) + " " + of(three) + " " + of(none) + " " + of(FluidStack.EMPTY.split(amount)) + " " + of(FluidStack.EMPTY.copyAndClear()) + " " + one.getDescriptionId() + " "
                        + new FluidStack(Fluids.LAVA, 3).is(h -> h.value() == Fluids.LAVA);
            });
        }
    }

    private static void contents() {
        FluidStack water = new FluidStack(Fluids.WATER, 250), marked = water.copy();
        marked.set(DataComponents.DAMAGE, 4);
        for (FluidStack s : List.of(water, marked, FluidStack.EMPTY, new FluidStack(Fluids.LAVA, 1), water.copyWithAmount(251))) {
            p("a fluid as a component " + of(s), () -> {
                SimpleFluidContent c = SimpleFluidContent.copyOf(s), w = SimpleFluidContent.copyOf(water);
                var saved = SimpleFluidContent.CODEC.encodeStart(NbtOps.INSTANCE, c).getOrThrow();
                return c.isEmpty() + " " + c.getAmount() + " " + (c.getFluid() == s.getFluid()) + c.is(Fluids.WATER) + c.matches(s) + c.matches(water) + c.isSameFluid(water) + c.isSameFluidSameComponents(water) + c.isSameFluidSameComponents(w) + " " + c.equals(w) + w.equals(c)
                        + c.equals(SimpleFluidContent.copyOf(s.copy())) + (c.hashCode() == SimpleFluidContent.copyOf(s.copy()).hashCode()) + (c == SimpleFluidContent.EMPTY) + (c.copy() == c.copy()) + " " + of(c.copy()) + " " + saved + " "
                        + of(SimpleFluidContent.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().copy()) + " " + c.getComponents().size();
            });
        }
    }

    private static final net.minecraft.core.component.DataComponentType<SimpleFluidContent> HELD = net.minecraft.core.component.DataComponentType.<SimpleFluidContent>builder().persistent(SimpleFluidContent.CODEC).build();

    /** An item's fluid: filled and emptied by any amount, or whole; what is left of the item once it is empty. */
    private static void held() {
        Random r = new Random(80);
        for (int n = 0; n < 150; n++) {
            int kind = r.nextInt(6), count = r.nextInt(6) == 0 ? 2 : 1, capacity = r.nextInt(4) == 0 ? 250 : 1000;
            boolean fills = r.nextInt(7) != 0, drains = r.nextInt(7) != 0;
            int[] what = new int[6], amount = new int[6];
            FluidAction[] action = new FluidAction[6];
            FluidStack[] with = new FluidStack[6];
            for (int k = 0; k < 6; k++) {
                what[k] = r.nextInt(5);
                amount[k] = r.nextInt(5) == 0 ? -1 + r.nextInt(3) : r.nextInt(3) == 0 ? capacity : r.nextInt(1200);
                action[k] = r.nextInt(4) == 0 ? FluidAction.SIMULATE : FluidAction.EXECUTE;
                with[k] = fluid(r);
                if (r.nextInt(3) == 0 && !with[k].isEmpty()) with[k].setAmount(capacity);
            }
            p("an item's fluid " + n, () -> {
                ItemStack stack = new ItemStack(Items.COAL, count), empty = new ItemStack(Items.DIAMOND, 3);
                net.neoforged.neoforge.fluids.capability.IFluidHandlerItem h = switch (kind) {
                    case 0 -> new net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack(() -> HELD, stack, capacity) {
                        @Override
                        public boolean canFillFluidType(FluidStack fluid) {
                            return fills;
                        }

                        @Override
                        public boolean canDrainFluidType(FluidStack fluid) {
                            return drains;
                        }
                    };
                    case 1 -> new net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack.Consumable(() -> HELD, stack, capacity);
                    case 2 -> new net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack.SwapEmpty(() -> HELD, stack, empty, capacity);
                    case 3 -> new net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStackSimple(() -> HELD, stack, capacity) {
                        @Override
                        public boolean canFillFluidType(FluidStack fluid) {
                            return fills;
                        }

                        @Override
                        public boolean canDrainFluidType(FluidStack fluid) {
                            return drains;
                        }
                    };
                    case 4 -> new net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStackSimple.Consumable(() -> HELD, stack, capacity);
                    default -> new net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStackSimple.SwapEmpty(() -> HELD, stack, empty, capacity);
                };
                StringBuilder all = new StringBuilder(kind + " " + h.getTanks() + " " + h.getTankCapacity(0) + h.isFluidValid(0, with[0]));
                for (int k = 0; k < 6; k++) {
                    FluidStack given = with[k].copy();
                    Object back = switch (what[k]) {
                        case 0, 1 -> h.fill(given, action[k]);
                        case 2 -> of(h.drain(given, action[k]));
                        default -> of(h.drain(amount[k], action[k]));
                    };
                    SimpleFluidContent has = stack.get(HELD);
                    all.append(" | ").append(what[k]).append(action[k] == FluidAction.EXECUTE ? " " : "? ").append(back).append(" given ").append(of(given)).append(what[k] > 2 ? " " + amount[k] : "").append(" has ").append(of(h.getFluidInTank(0))).append(' ')
                            .append(h.getContainer()).append(h.getContainer() == stack).append(' ').append(has == null ? "-" : of(has.copy()));
                }
                return all;
            });
        }
    }

    private static void energy() {
        Random r = new Random(79);
        int[] odd = {0, 1, -1, 100, Integer.MAX_VALUE, 37, 1000};
        for (int n = 0; n < 40; n++) {
            int[] a = {odd[r.nextInt(7)], odd[r.nextInt(7)], odd[r.nextInt(7)], odd[r.nextInt(7)]}, x = new int[6];
            boolean[] only = new boolean[6];
            for (int k = 0; k < 6; k++) {
                x[k] = odd[r.nextInt(7)];
                only[k] = r.nextInt(3) == 0;
            }
            // A number the item has by itself in the game stands for the mod's own component.
            p("an item's energy " + java.util.Arrays.toString(a), () -> {
                ItemStack stack = new ItemStack(Items.DIAMOND_SWORD);
                if (a[3] != 0) stack.set(DataComponents.REPAIR_COST, a[3]);
                ComponentEnergyStorage s = new ComponentEnergyStorage(stack, DataComponents.REPAIR_COST, a[0], a[1], a[2]);
                StringBuilder all = new StringBuilder(s.getEnergyStored() + "/" + s.getMaxEnergyStored() + s.canReceive() + s.canExtract());
                for (int k = 0; k < 6; k++) all.append(" | ").append(x[k]).append(only[k]).append(' ').append(k % 2 == 0 ? s.receiveEnergy(x[k], only[k]) : s.extractEnergy(x[k], only[k])).append(' ').append(s.getEnergyStored()).append(' ').append(stack.get(DataComponents.REPAIR_COST));
                return all;
            });
        }
        p("an item's energy, one number", () -> {
            ItemStack stack = new ItemStack(Items.DIAMOND_SWORD);
            return new ComponentEnergyStorage(stack, DataComponents.REPAIR_COST, 500).receiveEnergy(900, false) + " " + new ComponentEnergyStorage(stack, DataComponents.REPAIR_COST, 900, 20).receiveEnergy(900, false) + " " + stack.get(DataComponents.REPAIR_COST);
        });
        p("no energy at all", () -> {
            EmptyEnergyStorage none = EmptyEnergyStorage.INSTANCE;
            return none.receiveEnergy(5, false) + " " + none.extractEnergy(5, false) + " " + none.getEnergyStored() + "/" + none.getMaxEnergyStored() + none.canReceive() + none.canExtract();
        });
    }
}
