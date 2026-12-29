package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.LockCode;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.DropperBlockEntity;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;

/** The game's blocks that hold stacks, as mods make theirs on them (2026-12-29): what they hold, save, are named and locked by; an item's stacks; a chest's menu; a hopper's way of putting a stack in. */
final class ContainerProbe {
    private ContainerProbe() {}

    static void run() {
        codes();
        boxes();
        games();
        contents();
        simple();
        menus();
        hoppers();
    }

    private static HolderLookup.Provider registries() {
        return GameProbe.registries();
    }

    private static final Item[] ITEMS = {Items.COAL, Items.DIAMOND, Items.DIAMOND_SWORD, Items.ENDER_PEARL, Items.COAL};

    private static ItemStack stack(Random r) {
        return r.nextInt(6) == 0 ? ItemStack.EMPTY : new ItemStack(ITEMS[r.nextInt(5)], 1 + r.nextInt(r.nextInt(5) == 0 ? 99 : 20));
    }

    private static CompoundTag read(String tag) {
        try {
            return TagParser.parseTag(tag);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static void codes() {
        ItemStack named = new ItemStack(Items.COAL);
        named.set(DataComponents.CUSTOM_NAME, Component.literal("key"));
        for (String tag : new String[] {"{}", "{Lock:\"key\"}", "{Lock:\"\"}", "{Lock:4}", "{Lock:\"Coal\"}"}) {
            p("a lock read of " + tag, () -> {
                LockCode code = LockCode.fromTag(read(tag));
                CompoundTag to = new CompoundTag();
                code.addToTag(to);
                return code + " " + to + " " + code.unlocksWith(named) + code.unlocksWith(new ItemStack(Items.COAL)) + code.unlocksWith(ItemStack.EMPTY) + " " + (code == LockCode.NO_LOCK) + " " + LockCode.CODEC.encodeStart(NbtOps.INSTANCE, code);
            });
        }
    }

    /** A mod's box, on the game's. */
    private static class Box extends BaseContainerBlockEntity {
        NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);
        int changes;

        Box() {
            super(BlockEntityType.BARREL, new BlockPos(1, 2, 3), Blocks.BARREL.defaultBlockState());
        }

        @Override
        public int getContainerSize() {
            return items.size();
        }

        @Override
        protected Component getDefaultName() {
            return Component.translatable("box.name");
        }

        @Override
        protected NonNullList<ItemStack> getItems() {
            return items;
        }

        @Override
        protected void setItems(NonNullList<ItemStack> items) {
            this.items = items;
        }

        @Override
        protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
            return null;
        }

        @Override
        public void setChanged() {
            changes++;
        }

        DataComponentMap kept() {
            return collectComponents();
        }
    }

    private static final class Loot extends RandomizableContainerBlockEntity {
        NonNullList<ItemStack> items = NonNullList.withSize(4, ItemStack.EMPTY);

        Loot() {
            super(BlockEntityType.BARREL, new BlockPos(1, 2, 3), Blocks.BARREL.defaultBlockState());
        }

        @Override
        public int getContainerSize() {
            return 4;
        }

        @Override
        protected Component getDefaultName() {
            return Component.literal("loot");
        }

        @Override
        protected NonNullList<ItemStack> getItems() {
            return items;
        }

        @Override
        protected void setItems(NonNullList<ItemStack> items) {
            this.items = items;
        }

        @Override
        protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
            return null;
        }
    }

    private static void boxes() {
        Random r = new Random(91);
        for (int n = 0; n < 60; n++) {
            int[] what = new int[8], slot = new int[8], amount = new int[8];
            ItemStack[] with = new ItemStack[8];
            for (int k = 0; k < 8; k++) {
                what[k] = r.nextInt(8);
                slot[k] = r.nextInt(4);
                amount[k] = r.nextInt(9) - 1;
                with[k] = stack(r);
            }
            p("a mod's box " + n, () -> {
                Box box = new Box();
                StringBuilder all = new StringBuilder();
                for (int k = 0; k < 8; k++) {
                    ItemStack given = with[k].copy();
                    Object back = switch (what[k]) {
                        case 0, 1, 2, 3 -> {
                            box.setItem(slot[k], given);
                            yield box.getItem(slot[k]) == given;
                        }
                        case 4 -> box.removeItem(slot[k], amount[k]);
                        case 5 -> box.removeItemNoUpdate(slot[k]);
                        case 6 -> box.countItem(Items.COAL) + " " + box.hasAnyOf(Set.of(Items.DIAMOND)) + box.hasAnyMatching(ItemStack::isEmpty) + box.isEmpty();
                        default -> {
                            if (amount[k] == 3) box.clearContent();
                            yield "-";
                        }
                    };
                    all.append(what[k]).append(slot[k]).append(' ').append(back).append(' ').append(given).append(' ').append(box.items).append(box.changes).append(" | ");
                }
                return all + " " + box.saveWithoutMetadata(registries());
            });
        }
        for (String tag : new String[] {"{}", "{CustomName:'\"Mine\"'}", "{CustomName:'{\"text\":\"Red\",\"color\":\"red\"}',Lock:\"k\"}", "{CustomName:'{bad'}", "{CustomName:5}"}) {
            p("a mod's box read of " + tag, () -> {
                Box box = new Box();
                box.loadWithComponents(read(tag), registries());
                CompoundTag full = read("{CustomName:\"a\",Lock:\"b\",Items:[],Other:1,LootTable:\"x:y\"}");
                box.removeComponentsFromTag(full);
                return box.getName() + " " + box.getDisplayName() + " " + box.getCustomName() + box.hasCustomName() + " " + box.saveWithoutMetadata(registries()) + " " + full;
            });
        }
        for (int n = 0; n < 4; n++) {
            int with = n;
            p("a mod's box given a stack's components " + n, () -> {
                ItemStack from = new ItemStack(Items.COAL);
                if ((with & 1) != 0) from.set(DataComponents.CUSTOM_NAME, Component.literal("Given"));
                if ((with & 2) != 0) from.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIAMOND, 3), ItemStack.EMPTY, new ItemStack(Items.COAL, 9))));
                if (with == 3) from.set(DataComponents.LOCK, new LockCode("k"));
                Box box = new Box();
                box.setItem(3, new ItemStack(Items.DIAMOND_SWORD));
                box.applyComponentsFromItemStack(from);
                DataComponentMap kept = box.kept();
                ItemContainerContents in = kept.get(DataComponents.CONTAINER);
                return box.items + " " + box.getName() + " " + kept.get(DataComponents.CUSTOM_NAME) + " " + kept.get(DataComponents.LOCK) + " " + in.getSlots() + " " + in.stream().map(String::valueOf).toList() + " " + kept.size();
            });
        }
        for (String tag : new String[] {"{}", "{LootTable:\"minecraft:chests/simple_dungeon\"}", "{LootTable:\"minecraft:chests/simple_dungeon\",LootTableSeed:77L}", "{LootTableSeed:7L}", "{LootTable:3}"}) {
            p("a box of loot read of " + tag, () -> {
                Loot loot = new Loot();
                boolean had = loot.tryLoadLootTable(read(tag));
                CompoundTag to = new CompoundTag(), full = read("{CustomName:\"a\",Lock:\"b\",Items:[],Other:1,LootTable:\"x:y\",LootTableSeed:4L}");
                boolean saved = loot.trySaveLootTable(to);
                loot.removeComponentsFromTag(full);
                // Without a level there is nothing to fill it from.
                return had + " " + loot.getLootTable() + " " + loot.getLootTableSeed() + " " + saved + " " + to + " " + full + " " + loot.isEmpty() + loot.getItem(0);
            });
        }
    }

    private static String text(BaseContainerBlockEntity e) {
        return e.getClass().getSimpleName() + " " + e.getContainerSize() + " " + e.getName() + " " + e.getMaxStackSize() + " " + e.saveWithoutMetadata(registries());
    }

    private static void games() {
        BlockPos at = new BlockPos(4, 5, 6);
        List<java.util.function.Supplier<BaseContainerBlockEntity>> all = List.of(() -> new ChestBlockEntity(at, Blocks.CHEST.defaultBlockState()), () -> new BarrelBlockEntity(at, Blocks.BARREL.defaultBlockState()),
                () -> new DispenserBlockEntity(at, Blocks.DISPENSER.defaultBlockState()), () -> new DropperBlockEntity(at, Blocks.DROPPER.defaultBlockState()), () -> new HopperBlockEntity(at, Blocks.HOPPER.defaultBlockState()),
                () -> new FurnaceBlockEntity(at, Blocks.FURNACE.defaultBlockState()), () -> new SmokerBlockEntity(at, Blocks.SMOKER.defaultBlockState()));
        for (int n = 0; n < all.size(); n++) {
            java.util.function.Supplier<BaseContainerBlockEntity> make = all.get(n);
            p("one of the game's new " + n, () -> text(make.get()));
            p("one of the game's filled " + n, () -> {
                BaseContainerBlockEntity e = make.get();
                // What a furnace is to cook, it looks up in its level: there is none here.
                e.setItem(e.getContainerSize() == 3 ? 1 : 0, new ItemStack(Items.DIAMOND_SWORD, 5));
                e.setItem(2, new ItemStack(Items.COAL, 70));
                String was = text(e);
                BaseContainerBlockEntity other = make.get();
                CompoundTag tag = e.saveWithoutMetadata(registries());
                tag.putInt("BurnTime", 40);
                tag.putInt("CookTime", 12);
                tag.putInt("CookTimeTotal", 100);
                tag.putInt("TransferCooldown", 6);
                other.loadWithComponents(tag, registries());
                return was + " then " + text(other) + " " + other.removeItem(2, 7) + other.getItem(2) + other.canPlaceItem(1, new ItemStack(Items.COAL)) + other.canPlaceItem(2, new ItemStack(Items.COAL)) + other.canPlaceItem(1, new ItemStack(Items.DIAMOND))
                        + other.canPlaceItem(1, new ItemStack(Items.BUCKET));
            });
        }
        p("a furnace's sides", () -> {
            FurnaceBlockEntity f = new FurnaceBlockEntity(at, Blocks.FURNACE.defaultBlockState());
            StringBuilder b = new StringBuilder();
            for (Direction d : Direction.values()) {
                b.append(d).append(java.util.Arrays.toString(f.getSlotsForFace(d)));
                for (int i = 0; i < 3; i++) b.append(f.canPlaceItemThroughFace(i, new ItemStack(Items.COAL), d)).append(f.canTakeItemThroughFace(i, new ItemStack(Items.COAL), d)).append(f.canTakeItemThroughFace(i, new ItemStack(Items.BUCKET), d));
            }
            return b;
        });
        for (int seed = 0; seed < 12; seed++) {
            int s = seed;
            p("a dispenser's draw " + s, () -> {
                DispenserBlockEntity d = new DispenserBlockEntity(at, Blocks.DISPENSER.defaultBlockState());
                RandomSource random = RandomSource.create(s);
                Random r = new Random(s);
                int none = d.getRandomSlot(random);
                for (int i = 0; i < 9; i++) if (r.nextInt(3) > 0) d.setItem(i, stack(r));
                String was = "" + d.getRandomSlot(random) + d.getRandomSlot(random) + d.getRandomSlot(random);
                ItemStack more = new ItemStack(Items.COAL, 60), left = d.insertItem(more);
                return none + " " + was + " " + left + " " + (left == more) + " " + d.saveWithoutMetadata(registries());
            });
        }
        p("a chest's lid", () -> {
            ChestBlockEntity c = new ChestBlockEntity(at, Blocks.CHEST.defaultBlockState());
            boolean one = c.triggerEvent(1, 2), two = c.triggerEvent(2, 1);
            StringBuilder b = new StringBuilder().append(one).append(two).append(c.getOpenNess(1));
            for (int i = 0; i < 3; i++) {
                ChestBlockEntity.lidAnimateTick(null, at, Blocks.CHEST.defaultBlockState(), c);
                b.append(' ').append(c.getOpenNess(0.5F));
            }
            ChestBlockEntity other = new ChestBlockEntity(at, Blocks.CHEST.defaultBlockState());
            c.setItem(4, new ItemStack(Items.COAL));
            ChestBlockEntity.swapContents(c, other);
            return b + " " + c.isEmpty() + other.getItem(4);
        });
        for (var type : List.of(BlockEntityType.CHEST, BlockEntityType.FURNACE, BlockEntityType.SHULKER_BOX, BlockEntityType.CAMPFIRE)) {
            p("a kind of the game's " + net.minecraft.core.registries.BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type), () -> type.isValid(Blocks.CHEST.defaultBlockState()) + "" + type.isValid(Blocks.FURNACE.defaultBlockState()) + type.isValid(Blocks.SOUL_CAMPFIRE.defaultBlockState()) + type.getValidBlocks().size());
        }
    }

    private static void contents() {
        Random r = new Random(92);
        for (int n = 0; n < 24; n++) {
            List<ItemStack> list = new ArrayList<>();
            for (int i = r.nextInt(6); i > 0; i--) list.add(stack(r));
            p("an item's stacks " + list, () -> {
                ItemContainerContents c = ItemContainerContents.fromItems(list), same = ItemContainerContents.fromItems(new ArrayList<>(list));
                NonNullList<ItemStack> into = NonNullList.withSize(3, new ItemStack(Items.DIAMOND, 1));
                c.copyInto(into);
                StringBuilder b = new StringBuilder();
                for (ItemStack s : c.nonEmptyItems()) b.append(s).append(',');
                for (ItemStack s : c.nonEmptyItemsCopy()) b.append(s).append(';');
                Tag saved = ItemContainerContents.CODEC.encodeStart(NbtOps.INSTANCE, c).getOrThrow();
                return c.getSlots() + " " + into + " " + c.copyOne() + " " + c.stream().map(String::valueOf).toList() + c.nonEmptyStream().map(String::valueOf).toList() + b + c.equals(same) + (c.hashCode() == same.hashCode()) + (c == ItemContainerContents.EMPTY) + c.equals(ItemContainerContents.EMPTY)
                        + " " + saved + ItemContainerContents.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(c);
            });
        }
        for (String tag : new String[] {"[]", "[{slot:3,item:{id:\"minecraft:coal\",count:2}}]", "[{slot:300,item:{id:\"minecraft:coal\"}}]", "[{slot:0,item:{id:\"minecraft:air\"}}]", "[{slot:1,item:{id:\"minecraft:coal\"}},{slot:1,item:{id:\"minecraft:diamond\"}}]"}) {
            p("an item's stacks read of " + tag, () -> {
                var read = ItemContainerContents.CODEC.parse(NbtOps.INSTANCE, read("{a:" + tag + "}").get("a"));
                return read.isError() + " " + read.result().map(c -> c.stream().map(String::valueOf).toList() + "" + c.getSlots());
            });
        }
        for (int slot : new int[] {-1, 0, 1, 5}) {
            p("an item's stack " + slot, () -> ItemContainerContents.fromItems(List.of(new ItemStack(Items.COAL, 4))).getStackInSlot(slot));
        }
    }

    private static void simple() {
        Random r = new Random(93);
        for (int n = 0; n < 40; n++) {
            int[] what = new int[7];
            ItemStack[] with = new ItemStack[7];
            for (int k = 0; k < 7; k++) {
                what[k] = r.nextInt(8);
                with[k] = stack(r);
            }
            p("a simple container " + n, () -> {
                SimpleContainer c = new SimpleContainer(3);
                int[] told = {0};
                c.addListener(x -> told[0]++);
                StringBuilder b = new StringBuilder();
                for (int k = 0; k < 7; k++) {
                    ItemStack given = with[k].copy();
                    Object back = switch (what[k]) {
                        case 0, 1, 2, 3 -> c.canAddItem(given) + " " + c.addItem(given);
                        case 4 -> c.removeItemType(Items.COAL, 9);
                        case 5 -> c.createTag(registries());
                        case 6 -> k == 6 ? c.removeAllItems() : "-";
                        default -> {
                            ListTag tag = c.createTag(registries());
                            c.fromTag(tag, registries());
                            yield tag.size();
                        }
                    };
                    b.append(what[k]).append(' ').append(back).append(" given ").append(given).append(' ').append(c).append(told[0]).append(" | ");
                }
                return b;
            });
        }
    }

    private static void menus() {
        for (int rows = 1; rows <= 6; rows++) {
            int n = rows;
            p("a chest's menu of " + rows, () -> {
                Inventory inventory = new Inventory(null);
                SimpleContainer c = new SimpleContainer(n * 9);
                ChestMenu menu = new ChestMenu(null, 7, inventory, c, n);
                StringBuilder b = new StringBuilder(menu.getRowCount() + " " + menu.slots.size() + (menu.getContainer() == c));
                for (int i = 0; i < menu.slots.size(); i += 4) {
                    Slot s = menu.slots.get(i);
                    b.append(' ').append(s.index).append('@').append(s.x).append(',').append(s.y).append('=').append(s.getContainerSlot());
                }
                c.setItem(3, new ItemStack(Items.COAL, 64));
                inventory.setItem(8, new ItemStack(Items.COAL, 10));
                inventory.setItem(20, new ItemStack(Items.DIAMOND, 10));
                b.append(' ').append(menu.quickMoveStack(null, 3)).append(inventory.getItem(8)).append(inventory.getItem(7)).append(c);
                b.append(' ').append(menu.quickMoveStack(null, n * 9 + 11)).append(inventory.getItem(20)).append(c).append(menu.quickMoveStack(null, 0)).append(menu.quickMoveStack(null, 1)).append(menu.stillValid(null));
                return b;
            });
        }
        p("a chest's menu too small", () -> new ChestMenu(null, 7, new Inventory(null), new SimpleContainer(8), 1));
    }

    private static final class Sided extends SimpleContainer implements WorldlyContainer {
        Sided(ItemStack... stacks) {
            super(stacks);
        }

        @Override
        public int[] getSlotsForFace(Direction side) {
            return side == Direction.UP ? new int[] {1, 0} : new int[] {2};
        }

        @Override
        public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
            return slot != 1;
        }

        @Override
        public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
            return true;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return !stack.is(Items.DIAMOND);
        }
    }

    private static void hoppers() {
        Random r = new Random(94);
        for (int n = 0; n < 60; n++) {
            ItemStack[] in = {stack(r), stack(r), stack(r)};
            ItemStack given = stack(r);
            Direction side = r.nextInt(4) == 0 ? null : Direction.values()[r.nextInt(6)];
            boolean sided = r.nextBoolean();
            p("a stack put in by a side " + n, () -> {
                Container c = sided ? new Sided(in[0].copy(), in[1].copy(), in[2].copy()) : new SimpleContainer(in[0].copy(), in[1].copy(), in[2].copy());
                ItemStack one = given.copy(), left = HopperBlockEntity.addItem(null, c, one, side);
                return side + " " + one + " " + left + " " + c;
            });
        }
        p("a hopper itself", () -> {
            HopperBlockEntity h = new HopperBlockEntity(new BlockPos(3, 4, 5), Blocks.HOPPER.defaultBlockState());
            boolean custom = h.isOnCustomCooldown();
            h.setCooldown(9);
            return custom + "" + h.isOnCustomCooldown() + h.getLevelX() + h.getLevelY() + h.getLevelZ() + h.isGridAligned() + h.getSuckAabb() + HopperBlockEntity.MOVE_ITEM_SPEED + HopperBlockEntity.HOPPER_CONTAINER_SIZE;
        });
    }
}
