package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.IContainerFactory;

/**
 * A mod's own menu, as Mekanism makes its machines': its type, its slots over a container of stacks, the stack carried, a
 * player's inventory. In a server only (stacks need the game started); the player none, whom none of these asks.
 */
final class MenuProbe {
    private MenuProbe() {}

    /** A menu of the probe's own. */
    static final class Mine extends AbstractContainerMenu {
        Mine(MenuType<?> type, int id) {
            super(type, id);
        }

        Slot add(Slot slot) {
            return addSlot(slot);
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

    private static ItemStack stones(int n) {
        return new ItemStack(Items.STONE, n);
    }

    static void run() {
        SimpleContainer c = new SimpleContainer(3);
        p("simple container", () -> c.getContainerSize() + " " + c.isEmpty() + " " + c.getItem(0) + " " + (c.getItem(0) == ItemStack.EMPTY) + " " + c.getItem(5) + " " + c.getItem(-1) + " " + c + " " + c.getMaxStackSize() + " "
                + c.getMaxStackSize(new ItemStack(Items.DIAMOND_SWORD)) + " " + c.getMaxStackSize(stones(1)) + " " + c.getItems().size() + " " + c.stillValid(null) + " " + c.canPlaceItem(0, stones(1)) + " " + c.canTakeItem(c, 0, stones(1)));
        p("simple container set", () -> {
            ItemStack s = stones(5);
            c.setItem(1, s);
            return (c.getItem(1) == s) + " " + c.isEmpty() + " " + c + " " + c.getItems();
        });
        p("simple container cut", () -> {
            SimpleContainer d = new SimpleContainer(1);
            ItemStack s = stones(200);
            d.setItem(0, s);
            return d.getItem(0) + " " + s;
        });
        p("simple container taken", () -> c.removeItem(1, 2) + " " + c.getItem(1) + " " + c.removeItem(1, 0) + c.removeItem(1, -1) + " " + c.removeItem(0, 1) + " " + c.removeItem(9, 1) + c.removeItem(-1, 1) + " " + c.removeItem(1, 9) + " " + c.getItem(1) + " " + c.isEmpty());
        p("simple container no update", () -> {
            c.setItem(2, stones(7));
            return c.removeItemNoUpdate(2) + " " + c.getItem(2) + " " + c.removeItemNoUpdate(2) + " " + (c.removeItemNoUpdate(2) == ItemStack.EMPTY);
        });
        p("simple container outside", () -> {
            c.setItem(7, stones(1));
            return "set";
        });
        p("simple container taken outside", () -> c.removeItemNoUpdate(3));
        p("simple container of stacks", () -> new SimpleContainer(stones(4), ItemStack.EMPTY) + " " + new SimpleContainer(stones(4), ItemStack.EMPTY).getContainerSize() + " " + new SimpleContainer(0).isEmpty());
        p("simple container negative", () -> new SimpleContainer(-1));
        p("simple container cleared", () -> {
            SimpleContainer d = new SimpleContainer(2);
            d.setItem(0, stones(3));
            d.clearContent();
            return d + " " + d.isEmpty() + " " + d.getItems().size();
        });
        p("feature flags", () -> FeatureFlags.VANILLA_SET.isEmpty() + " " + FeatureFlagSet.of().isEmpty() + " " + FeatureFlags.DEFAULT_FLAGS.equals(FeatureFlags.VANILLA_SET) + " " + FeatureFlagSet.of().equals(FeatureFlags.VANILLA_SET) + " "
                + FeatureFlags.VANILLA_SET.contains(FeatureFlags.VANILLA) + FeatureFlags.VANILLA_SET.contains(FeatureFlags.BUNDLE) + " " + FeatureFlagSet.of(FeatureFlags.VANILLA).equals(FeatureFlags.VANILLA_SET) + " "
                + FeatureFlags.VANILLA_SET.isSubsetOf(FeatureFlagSet.of(FeatureFlags.VANILLA, FeatureFlags.BUNDLE)) + FeatureFlagSet.of(FeatureFlags.BUNDLE).isSubsetOf(FeatureFlags.VANILLA_SET) + " "
                + FeatureFlagSet.of(FeatureFlags.TRADE_REBALANCE).intersects(FeatureFlags.VANILLA_SET) + FeatureFlagSet.of().isSubsetOf(FeatureFlagSet.of()) + FeatureFlagSet.of().intersects(FeatureFlagSet.of()));
        MenuType<Mine> type = new MenuType<>((id, inv) -> new Mine(null, id), FeatureFlags.VANILLA_SET);
        p("menu type", () -> type.requiredFeatures().equals(FeatureFlags.VANILLA_SET) + " " + type.create(7, null).containerId + " " + type.create(4, null, null).containerId);
        p("menu type with data", () -> {
            IContainerFactory<Mine> factory = (id, inv, data) -> new Mine(null, data == null ? 100 + id : id);
            MenuType<Mine> made = IMenuTypeExtension.create(factory);
            return made.create(3, null).containerId + " " + made.create(3, null, null).containerId + " " + made.requiredFeatures().equals(FeatureFlags.DEFAULT_FLAGS) + " " + factory.create(5, null).containerId + " "
                    + new MenuType<>(factory, FeatureFlags.DEFAULT_FLAGS).create(6, null, null).containerId;
        });
        Mine m = new Mine(type, 9);
        p("menu", () -> m.containerId + " " + (m.getType() == type) + " " + m.slots + " " + m.getCarried() + " " + (m.getCarried() == ItemStack.EMPTY) + " " + m.getItems() + " " + m.isValidSlotIndex(0) + m.isValidSlotIndex(-1) + m.isValidSlotIndex(-2)
                + m.isValidSlotIndex(-999) + " " + m.getStateId() + " " + m.incrementStateId() + " " + m.getStateId() + " " + m.clickMenuButton(null, 3));
        p("menu without a type", () -> new Mine(null, 1).getType());
        p("menu without slots", () -> m.getSlot(0));
        SimpleContainer d = new SimpleContainer(3);
        d.setItem(1, stones(3));
        Slot a = new Slot(d, 1, 30, 40), b = new Slot(d, 0, 50, 60);
        p("menu's slots", () -> a.index + " " + (m.add(a) == a) + " " + a.index + " " + m.add(b).index + " " + m.slots.size() + " " + (m.getSlot(1) == b) + " " + m.getItems() + " " + m.isValidSlotIndex(1) + m.isValidSlotIndex(2) + " " + m.findSlot(d, 0) + " "
                + m.findSlot(d, 1) + " " + m.findSlot(d, 2) + " " + m.findSlot(new SimpleContainer(1), 0) + " " + m.canDragTo(a) + " " + m.canTakeItemForPickAll(stones(1), a));
        p("slot of a container", () -> a.x + " " + a.y + " " + a.getSlotIndex() + " " + a.getContainerSlot() + " " + (a.container == d) + " " + a.getItem() + " " + a.hasItem() + b.hasItem() + " " + a.mayPlace(stones(1)) + " " + a.mayPickup(null) + " " + a.isActive() + " "
                + a.isHighlightable() + " " + a.isFake() + " " + a.getMaxStackSize() + " " + a.getMaxStackSize(new ItemStack(Items.DIAMOND_SWORD)) + " " + a.getMaxStackSize(stones(1)) + " " + a.getNoItemIcon() + " " + a.allowModification(null) + " " + a.isSameInventory(b) + " "
                + a.isSameInventory(new Slot(c, 1, 0, 0)));
        p("slot set", () -> {
            ItemStack s = stones(6);
            a.set(s);
            String t = (d.getItem(1) == s) + " " + a.remove(2) + " " + a.getItem() + " " + a.remove(9) + " " + a.hasItem();
            a.setByPlayer(stones(8));
            a.onTake(null, stones(1));
            a.setChanged();
            return t + " " + a.getItem() + " " + d;
        });
        p("slot background", () -> a.setBackground(ResourceLocation.parse("a:b"), ResourceLocation.parse("c:d")).getNoItemIcon() + " " + (a.setBackground(ResourceLocation.parse("a:b"), ResourceLocation.parse("c:d")) == a));
        p("carried", () -> {
            ItemStack s = new ItemStack(Items.DIAMOND, 2);
            m.setCarried(s);
            String t = (m.getCarried() == s) + " " + m.getCarried();
            m.setCarried(ItemStack.EMPTY);
            m.removed(null);
            return t + " " + m.getCarried();
        });
        p("menu slot set by number", () -> {
            m.setItem(1, 44, stones(2));
            return b.getItem() + " " + m.getStateId() + " " + m.getItems();
        });
        Inventory inv = new Inventory(null);
        p("inventory", () -> inv.getContainerSize() + " " + inv.items.size() + " " + inv.armor.size() + " " + inv.offhand.size() + " " + inv.selected + " " + Inventory.getSelectionSize() + " " + inv.isEmpty() + " " + inv.getItem(0) + inv.getItem(40) + inv.getItem(41) + " "
                + inv.getSelected() + " " + inv.getName() + " " + inv.getDisplayName() + " " + inv.hasCustomName() + " " + inv.getFreeSlot() + " " + Inventory.isHotbarSlot(-1) + Inventory.isHotbarSlot(0) + Inventory.isHotbarSlot(8) + Inventory.isHotbarSlot(9) + " " + inv.getMaxStackSize()
                + " " + inv.getTimesChanged());
        p("inventory set", () -> {
            inv.setItem(3, stones(5));
            inv.setItem(36, new ItemStack(Items.COAL));
            inv.setItem(39, new ItemStack(Items.DIAMOND));
            inv.setItem(40, new ItemStack(Items.STICK));
            inv.setItem(41, new ItemStack(Items.STICK));
            inv.selected = 3;
            return inv.getItem(3) + " " + inv.items.get(3) + " " + inv.armor + " " + inv.offhand + " " + inv.getSelected() + " " + inv.getArmor(0) + " " + inv.getArmor(3) + " " + inv.isEmpty() + " " + inv.getFreeSlot();
        });
        p("inventory taken", () -> inv.removeItem(3, 2) + " " + inv.getItem(3) + " " + inv.removeItem(3, 0) + " " + inv.removeItemNoUpdate(40) + " " + inv.getItem(40) + " " + inv.removeItem(39, 1) + " " + inv.removeItem(3, 100) + " " + inv.getItem(3) + " " + inv.removeItem(50, 1) + " "
                + inv.removeItemNoUpdate(50));
        p("inventory emptied", () -> {
            inv.setItem(3, stones(5));
            inv.setChanged();
            inv.clearContent();
            return inv.isEmpty() + " " + inv.getTimesChanged();
        });
        p("menu provider", () -> {
            net.minecraft.world.MenuProvider provider = new net.minecraft.world.MenuProvider() {
                @Override
                public net.minecraft.network.chat.Component getDisplayName() {
                    return net.minecraft.network.chat.Component.literal("title");
                }

                @Override
                public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
                    return new Mine(null, id);
                }
            };
            return provider.shouldTriggerClientSideContainerClosingOnOpen() + " " + provider.createMenu(12, inv, null).containerId + " " + provider.getDisplayName();
        });
    }

    private static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
