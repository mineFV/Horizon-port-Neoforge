package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.SlotItemHandler;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;

/** What nearly every mod's machines are made of (Iron Furnaces', 2026-12-29): NeoForge's energy store, a container by its sides, slots over an item handler, the game's own saving of a list of stacks, and the data anyone keeps on a stack. */
final class StorageProbe {
    private StorageProbe() {}

    static void run() {
        energy();
        sided();
        slots();
        helper();
        custom();
        small();
    }

    private static HolderLookup.Provider registries() {
        return GameProbe.registries();
    }

    private static final class Store extends EnergyStorage {
        Store(int capacity, int in, int out, int energy) {
            super(capacity, in, out, energy);
        }

        String all() {
            return energy + "/" + capacity + " " + maxReceive + " " + maxExtract + " " + canReceive() + canExtract();
        }
    }

    private static void energy() {
        Random r = new Random(41);
        int[] odd = {0, 1, -1, 100, Integer.MAX_VALUE, Integer.MIN_VALUE, 37};
        for (int n = 0; n < 60; n++) {
            int[] a = {odd[r.nextInt(7)], odd[r.nextInt(7)], odd[r.nextInt(7)], odd[r.nextInt(7)]};
            p("energy store " + Arrays.toString(a), () -> {
                Store s = new Store(a[0], a[1], a[2], a[3]);
                StringBuilder all = new StringBuilder(s.all());
                for (int k = 0; k < 6; k++) {
                    int x = odd[r.nextInt(7)];
                    boolean simulate = r.nextInt(3) == 0;
                    all.append(" | ").append(k % 2 == 0 ? "in " : "out ").append(x).append(simulate).append(' ').append(k % 2 == 0 ? s.receiveEnergy(x, simulate) : s.extractEnergy(x, simulate)).append(' ').append(s.all());
                }
                return all;
            });
        }
        p("energy store of one number", () -> new EnergyStorage(500).receiveEnergy(900, false) + " " + new EnergyStorage(500, 20).receiveEnergy(900, false) + " " + new EnergyStorage(500, 20, 30).receiveEnergy(900, false));
        p("energy store saved", () -> new EnergyStorage(500, 5, 5, 77).serializeNBT(registries()));
        p("energy store read", () -> {
            EnergyStorage s = new EnergyStorage(50);
            s.deserializeNBT(registries(), IntTag.valueOf(700));
            return s.getEnergyStored() + "/" + s.getMaxEnergyStored();
        });
        p("energy store read of a text", () -> {
            new EnergyStorage(50).deserializeNBT(registries(), StringTag.valueOf("x"));
            return "read";
        });
    }

    /** A container that writes down what is asked of it. */
    private static final class Sides extends SimpleContainer implements WorldlyContainer {
        final StringBuilder asked = new StringBuilder();
        final int[] reached;
        final boolean in, out, fits;

        Sides(int[] reached, boolean in, boolean out, boolean fits, ItemStack... stacks) {
            super(stacks);
            this.reached = reached;
            this.in = in;
            this.out = out;
            this.fits = fits;
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return reached;
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
            asked.append(" face+").append(slot).append(stack).append(side);
            return in;
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
            asked.append(" face-").append(slot).append(stack).append(side);
            return out;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            asked.append(" fits").append(slot).append(stack);
            return fits;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            asked.append(" set").append(slot).append(stack);
            super.setItem(slot, stack);
        }

        @Override
        public void setChanged() {
            asked.append(" changed");
            super.setChanged();
        }
    }

    private static ItemStack stack(Random r) {
        Item[] items = {Items.DIAMOND, Items.COAL, Items.ENDER_PEARL, Items.DIAMOND_SWORD, Items.AIR};
        Item item = items[r.nextInt(items.length)];
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item, 1 + r.nextInt(item == Items.DIAMOND_SWORD ? 1 : item == Items.ENDER_PEARL ? 16 : 64));
    }

    private static void sided() {
        Random r = new Random(43);
        for (int n = 0; n < 120; n++) {
            long seed = r.nextLong();
            p("a container's side " + n, () -> {
                Random own = new Random(seed);
                int[][] reached = {{0, 1, 2}, {2, 0}, {}, {1}};
                Sides c = new Sides(reached[own.nextInt(4)], own.nextInt(4) > 0, own.nextInt(4) > 0, own.nextInt(5) > 0, stack(own), stack(own), stack(own));
                Direction side = own.nextInt(5) == 0 ? null : Direction.values()[own.nextInt(6)];
                SidedInvWrapper w = new SidedInvWrapper(c, side);
                StringBuilder all = new StringBuilder("" + w.getSlots());
                for (int k = 0; k < 5; k++) {
                    int slot = own.nextInt(4);
                    boolean simulate = own.nextBoolean();
                    ItemStack given = stack(own);
                    c.asked.setLength(0);
                    Object said = switch (own.nextInt(6)) {
                        case 0, 1 -> w.insertItem(slot, given, simulate);
                        case 2, 3 -> w.extractItem(slot, own.nextInt(70), simulate);
                        case 4 -> w.getStackInSlot(slot) + " " + w.getSlotLimit(slot) + w.isItemValid(slot, given);
                        default -> {
                            w.setStackInSlot(slot, given);
                            yield "put";
                        }
                    };
                    all.append(" | ").append(slot).append(simulate).append(given).append(" -> ").append(said).append(c.asked).append(" = ").append(c.getItem(0)).append(c.getItem(1)).append(c.getItem(2));
                }
                return all;
            });
        }
        Sides one = new Sides(new int[] {1}, true, true, true, ItemStack.EMPTY, ItemStack.EMPTY), two = new Sides(new int[] {1}, true, true, true, ItemStack.EMPTY, ItemStack.EMPTY);
        p("sides equal", () -> new SidedInvWrapper(one, Direction.UP).equals(new SidedInvWrapper(one, Direction.UP)) + " " + new SidedInvWrapper(one, Direction.UP).equals(new SidedInvWrapper(one, Direction.DOWN)) + " "
                + new SidedInvWrapper(one, null).equals(new SidedInvWrapper(one, null)) + " " + new SidedInvWrapper(one, null).equals(new SidedInvWrapper(two, null)) + " " + new SidedInvWrapper(one, null).equals(null)
                + " " + (new SidedInvWrapper(one, null).hashCode() == 31 * one.hashCode()));
        p("a side's slot", () -> SidedInvWrapper.getSlot(one, 0, null) + " " + SidedInvWrapper.getSlot(one, 1, null));
    }

    /** An item handler that writes down what is asked of it. */
    private static class Handler implements IItemHandler {
        final StringBuilder asked = new StringBuilder();
        final ItemStack[] held;
        final int limit;

        Handler(int limit, ItemStack... held) {
            this.limit = limit;
            this.held = held;
        }

        @Override
        public int getSlots() {
            return held.length;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            asked.append(" get").append(slot);
            return held[slot];
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            asked.append(" insert").append(slot).append(stack).append(simulate);
            if (!held[slot].isEmpty() && !ItemStack.isSameItemSameComponents(held[slot], stack)) return stack;
            int room = Math.max(0, Math.min(limit, stack.getMaxStackSize()) - held[slot].getCount());
            return stack.copyWithCount(Math.max(0, stack.getCount() - room));
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            asked.append(" extract").append(slot).append(amount).append(simulate);
            return held[slot].copyWithCount(Math.min(amount, held[slot].getCount()));
        }

        @Override
        public int getSlotLimit(int slot) {
            asked.append(" limit").append(slot);
            return limit;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            asked.append(" valid").append(slot).append(stack);
            return stack.is(Items.COAL);
        }
    }

    private static final class Changing extends Handler implements IItemHandlerModifiable {
        Changing(int limit, ItemStack... held) {
            super(limit, held);
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            asked.append(" set").append(slot).append(stack);
            held[slot] = stack;
        }
    }

    private static void slots() {
        Random r = new Random(47);
        for (int n = 0; n < 90; n++) {
            long seed = r.nextLong();
            p("a slot over a handler " + n, () -> {
                Random own = new Random(seed);
                Handler h = own.nextInt(3) > 0 ? new Changing(1 + own.nextInt(70), stack(own), stack(own)) : new Handler(1 + own.nextInt(70), stack(own), stack(own));
                SlotItemHandler s = new SlotItemHandler(h, own.nextInt(2), 8, 9);
                ItemStack given = stack(own);
                StringBuilder all = new StringBuilder(s.x + " " + s.y + " " + ((net.minecraft.world.inventory.Slot) s).index + " " + s.getSlotIndex() + " " + s.container.getContainerSize() + " " + (s.getItemHandler() == h));
                all.append(" place ").append(s.mayPlace(given)).append(h.asked);
                h.asked.setLength(0);
                all.append(" most ").append(s.getMaxStackSize()).append(' ').append(s.getMaxStackSize(given)).append(h.asked);
                h.asked.setLength(0);
                all.append(" pick ").append(s.mayPickup(null)).append(' ').append(s.remove(own.nextInt(20))).append(' ').append(s.getItem()).append(h.asked);
                h.asked.setLength(0);
                if (h instanceof Changing) {
                    s.set(given);
                    s.initialize(given);
                    all.append(" set").append(h.asked);
                }
                s.onQuickCraft(given, given.copy());
                return all;
            });
        }
        p("a slot of a handler that can't change, set", () -> {
            // Its message names the class loaders' modules, which aren't the same here.
            try {
                new SlotItemHandler(new Handler(5, ItemStack.EMPTY), 0, 0, 0).set(ItemStack.EMPTY);
                return "set";
            } catch (ClassCastException e) {
                return "a ClassCastException";
            }
        });
    }

    private static void helper() {
        Random r = new Random(53);
        for (int n = 0; n < 40; n++) {
            long seed = r.nextLong();
            p("a list of stacks saved " + n, () -> {
                Random own = new Random(seed);
                NonNullList<ItemStack> all = NonNullList.withSize(own.nextInt(5), ItemStack.EMPTY);
                for (int i = 0; i < all.size(); i++) all.set(i, stack(own));
                CompoundTag tag = own.nextBoolean() ? ContainerHelper.saveAllItems(new CompoundTag(), all, registries()) : ContainerHelper.saveAllItems(new CompoundTag(), all, own.nextBoolean(), registries());
                NonNullList<ItemStack> back = NonNullList.withSize(own.nextInt(6), new ItemStack(Items.STICK));
                ContainerHelper.loadAllItems(tag, back, registries());
                int from = own.nextInt(6) - 1, amount = own.nextInt(30) - 2;
                ItemStack took = ContainerHelper.removeItem(all, from, amount), took2 = ContainerHelper.takeItem(all, own.nextInt(6) - 1);
                return tag + " " + back + " " + from + " " + amount + " " + took + " " + took2 + " " + all;
            });
            p("matching items gone " + n, () -> {
                Random own = new Random(seed);
                SimpleContainer c = new SimpleContainer(stack(own), stack(own), stack(own), stack(own));
                int most = own.nextInt(100) - 20;
                boolean simulate = own.nextInt(3) == 0;
                int gone = ContainerHelper.clearOrCountMatchingItems(c, s -> s.is(Items.DIAMOND) || s.is(Items.COAL), most, simulate);
                return most + " " + simulate + " " + gone + " " + c.getItem(0) + c.getItem(1) + c.getItem(2) + c.getItem(3);
            });
        }
    }

    private static CompoundTag tag(String text) {
        try {
            return TagParser.parseTag(text);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void custom() {
        String[] texts = {"{}", "{a:1}", "{a:1,b:{c:\"x\"}}", "{l:[{a:1},{b:2}]}", "{l:[]}", "{l:[{a:1}]}", "{id:\"minecraft:pig\",a:1}", "{a:1b}", "{b:{}}"};
        for (String a : texts) {
            p("custom data " + a, () -> {
                CustomData d = CustomData.of(tag(a));
                return d + " " + d.size() + d.isEmpty() + d.contains("a") + " " + d.copyTag() + (d.copyTag() != d.copyTag()) + d.equals(CustomData.of(tag(a))) + d.equals(CustomData.EMPTY) + (d.hashCode() == tag(a).hashCode())
                        + " " + d.update(t -> t.putInt("z", 5)) + d;
            });
            p("custom data written " + a, () -> CustomData.CODEC.encodeStart(NbtOps.INSTANCE, CustomData.of(tag(a))) + " " + CustomData.CODEC_WITH_ID.encodeStart(NbtOps.INSTANCE, CustomData.of(tag(a))));
            p("custom data read of a text " + a, () -> CustomData.CODEC.parse(NbtOps.INSTANCE, StringTag.valueOf(a)) + " " + CustomData.CODEC.parse(NbtOps.INSTANCE, tag(a)));
            for (String b : texts) p("within " + a + " " + b, () -> NbtUtils.compareNbt(tag(a), tag(b), true) + " " + NbtUtils.compareNbt(tag(a), tag(b), false) + " " + CustomData.of(tag(b)).matchedBy(tag(a)));
        }
        p("custom data read of what isn't", () -> CustomData.CODEC.parse(NbtOps.INSTANCE, StringTag.valueOf("{a")).isError() + " " + CustomData.CODEC.parse(NbtOps.INSTANCE, IntTag.valueOf(4)));
        p("within nothing", () -> NbtUtils.compareNbt(null, null, true) + " " + NbtUtils.compareNbt(null, tag("{a:1}"), true) + " " + NbtUtils.compareNbt(tag("{a:1}"), null, true) + " " + NbtUtils.compareNbt(IntTag.valueOf(1), StringTag.valueOf("1"), true));
        p("a stack's custom data", () -> {
            ItemStack s = new ItemStack(Items.STICK);
            StringBuilder all = new StringBuilder();
            CustomData.set(DataComponents.CUSTOM_DATA, s, tag("{a:1}"));
            all.append(s.getComponentsPatch()).append(' ').append(s.save(registries()));
            CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putString("b", "x"));
            all.append(' ').append(s.get(DataComponents.CUSTOM_DATA)).append(' ').append(CustomData.itemMatcher(DataComponents.CUSTOM_DATA, tag("{b:\"x\"}")).test(s));
            all.append(' ').append(ItemStack.parse(registries(), s.save(registries())));
            CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.remove("a"); t.remove("b"); });
            all.append(' ').append(s.getComponentsPatch().isEmpty());
            CustomData.set(DataComponents.CUSTOM_DATA, s, new CompoundTag());
            return all.append(' ').append(s.has(DataComponents.CUSTOM_DATA));
        });
    }

    private static void small() {
        Random r = new Random(59);
        for (int n = 0; n < 200; n++) {
            float h = r.nextFloat(), s = r.nextFloat(), v = r.nextFloat(), f = (r.nextFloat() - 0.5F) * (float) Math.pow(10, r.nextInt(9));
            double d = (r.nextDouble() - 0.5) * Math.pow(10, r.nextInt(12));
            p("colour " + h + " " + s + " " + v, () -> Mth.hsvToRgb(h, s, v));
            p("past its floor " + f + " " + d, () -> Mth.frac(f) + " " + Mth.frac(d));
        }
        for (float[] o : new float[][] {{0, 0, 0}, {1, 1, 1}, {0, 1, 1}, {1 / 6F, 1, 1}, {0.5F, 1, 1}, {0.99999994F, 1, 1}, {2.3F, 0.5F, 2}, {-0.1F, 1, 1}, {0.3F, -1, 1}}) p("colour at the edge " + Arrays.toString(o), () -> Mth.hsvToRgb(o[0], o[1], o[2]));
        p("no registry", () -> RegistryAccess.EMPTY.registry(Registries.ITEM) + " " + RegistryAccess.EMPTY.lookup(Registries.ITEM));
        p("no registry, asked for one", () -> RegistryAccess.EMPTY.registryOrThrow(Registries.ITEM));
        for (ItemStack s : List.of(new ItemStack(Items.COAL, 5), new ItemStack(Items.GOLDEN_APPLE), ItemStack.EMPTY)) {
            p("a stack's name shown " + s, () -> s.getDisplayName().getContents() + " " + s.getDisplayName().getStyle().getColor());
            p("a stack burnt " + s, () -> EventHooks.getItemBurnTime(s, 77, RecipeType.SMELTING) + " " + EventHooks.getItemBurnTime(s, 0, null));
            for (int most : new int[] {0, 3, 99}) p("no more than " + most + " of " + s, () -> {
                ItemStack c = s.copy();
                c.limitSize(most);
                return c + " " + c.isEmpty();
            });
        }
        p("a named stack's name shown", () -> {
            ItemStack s = new ItemStack(Items.COAL);
            s.set(DataComponents.CUSTOM_NAME, Component.literal("Mine"));
            return s.getDisplayName().getContents() + " " + s.getDisplayName().getStyle().getColor();
        });
        p("lists made", () -> Lists.newArrayList("a", "b") + " " + Lists.newArrayList(List.of(1, 2)) + " " + Lists.newArrayList(List.of(1, 2).iterator()) + Lists.newArrayList() + Lists.newLinkedList() + Lists.newArrayListWithCapacity(4)
                + Maps.newHashMap() + Maps.newLinkedHashMap(Map.of("k", "v")) + Maps.newTreeMap() + Maps.newHashMap(Map.of(1, 2)));
        p("a menu's numbers", () -> {
            ContainerData data = new SimpleContainerData(3);
            data.set(1, 70000);
            DataSlot slot = DataSlot.forContainer(data, 1), shared = DataSlot.shared(new int[] {4, 5}, 1);
            String first = slot.get() + " " + slot.checkAndClearUpdateFlag() + slot.checkAndClearUpdateFlag() + " " + shared.get();
            slot.set(-3);
            shared.set(9);
            return first + " " + data.get(1) + " " + slot.checkAndClearUpdateFlag() + shared.get() + data.getCount();
        });
    }
}
