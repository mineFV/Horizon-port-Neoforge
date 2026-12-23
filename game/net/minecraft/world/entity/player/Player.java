package net.minecraft.world.entity.player;

import java.util.OptionalInt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's Player: who they are, the menu they have open and what their game mode lets them do, as Horizon tells
 * it (HorizonPlayer; a client's own, LocalPlayer). What they hold, do and feel otherwise isn't modelled, and refuses.
 */
public abstract class Player extends net.minecraft.world.entity.LivingEntity implements net.neoforged.neoforge.common.extensions.IPlayerExtension {
    private final Inventory inventory = new Inventory(this);
    private final Abilities abilities = new Abilities();
    /** The menu they have open: null when it is the player's own, which isn't modelled. */
    public AbstractContainerMenu containerMenu;

    protected Player() {}

    /** Who they are (HorizonPlayer's). */
    public com.mojang.authlib.GameProfile getGameProfile() {
        throw new UnsupportedOperationException("a player's profile isn't modelled (horizon-port-neoforge)");
    }

    /** Not modelled: a player's name (its profile's). */
    @Override
    public Component getName() {
        throw new UnsupportedOperationException("a player's name isn't modelled (horizon-port-neoforge)");
    }

    public boolean isLocalPlayer() {
        return false;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public Abilities getAbilities() {
        return abilities;
    }

    public OptionalInt openMenu(MenuProvider menu) {
        return OptionalInt.empty();
    }

    public void closeContainer() {
        this.containerMenu = null;
    }

    public void displayClientMessage(Component chatComponent, boolean actionBar) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.displayClientMessage");
    }

    @Override
    public ItemStack getItemBySlot(net.minecraft.world.entity.EquipmentSlot slot) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.getItemBySlot");
    }

    public void setItemSlot(net.minecraft.world.entity.EquipmentSlot slot, ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.setItemSlot");
    }

    public boolean addItem(ItemStack stack) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.entity.player.Player.addItem");
    }

    @Override
    public abstract boolean isSpectator();

    public abstract boolean isCreative();

    /** A statistic of theirs goes up, by one when no number is given (observed: essais' explore StatAwards); how is their own (HorizonPlayer). */
    public void awardStat(net.minecraft.resources.ResourceLocation stat) {
        awardStat(net.minecraft.stats.Stats.CUSTOM.get(stat));
    }

    public void awardStat(net.minecraft.resources.ResourceLocation stat, int increment) {
        awardStat(net.minecraft.stats.Stats.CUSTOM.get(stat), increment);
    }

    public void awardStat(net.minecraft.stats.Stat<?> stat) {
        awardStat(stat, 1);
    }

    public void awardStat(net.minecraft.stats.Stat<?> stat, int increment) {}
}
