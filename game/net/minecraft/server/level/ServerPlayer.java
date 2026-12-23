package net.minecraft.server.level;

import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;

/**
 * The stand-in for the game's ServerPlayer: opening a menu, as a server does (observed: the menu made with the next number, 1 to
 * 100, the player's inventory and the player; the one open before closed). Horizon opens its own for it (HorizonBridge.used).
 */
public abstract class ServerPlayer extends net.minecraft.world.entity.player.Player {
    private int containerCounter;
    /** Not the game's: what opened the menu they have, its title. */
    public MenuProvider horizonProvider;

    protected ServerPlayer() {}

    @Override
    public OptionalInt openMenu(MenuProvider menu) {
        return openMenu(menu, (Consumer<RegistryFriendlyByteBuf>) null);
    }

    /** The bytes its opener writes for its client aren't: its client's screen is over this very menu (HorizonScreens). */
    @Override
    public OptionalInt openMenu(MenuProvider menu, Consumer<RegistryFriendlyByteBuf> extraDataWriter) {
        if (menu == null) return OptionalInt.empty();
        if (horizonMenu() != null) closeContainer();
        this.containerCounter = containerCounter % 100 + 1;
        AbstractContainerMenu made = menu.createMenu(containerCounter, getInventory(), this);
        if (made == null) return OptionalInt.empty();
        this.containerMenu = made;
        this.horizonProvider = menu;
        return OptionalInt.of(containerCounter);
    }

    @Override
    public void closeContainer() {
        AbstractContainerMenu open = horizonMenu();
        this.containerMenu = inventoryMenu;
        this.horizonProvider = null;
        if (open == null) return;
        // The stack on the cursor is Horizon's, which gives it back.
        open.setCarried(net.minecraft.world.item.ItemStack.EMPTY);
        open.removed(this);
    }

    @Override
    public void displayClientMessage(net.minecraft.network.chat.Component chatComponent, boolean actionBar) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerPlayer.displayClientMessage");
    }

    @Override
    public void sendSystemMessage(net.minecraft.network.chat.Component component) {
        displayClientMessage(component, false);
    }

    /** Horizon's player's own (HorizonPlayer). */
    @Override
    public net.minecraft.world.entity.item.ItemEntity drop(net.minecraft.world.item.ItemStack droppedItem, boolean dropAround, boolean traceItem) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerPlayer.drop");
    }

    @Override
    public boolean isSpectator() {
        return getAbilities().mayfly && !getAbilities().instabuild;
    }

    @Override
    public boolean isCreative() {
        return getAbilities().instabuild;
    }

    public ServerLevel serverLevel() {
        return (ServerLevel) level();
    }

    @Override
    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.server.level.ServerPlayer.awardStat");
    }
}
