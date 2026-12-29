package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.LockCode;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The stand-in for the game's BaseContainerBlockEntity: a block that holds stacks, has a name and may be locked, which mods' own chests and furnaces are made on (observed: ContainerProbe). Of the game's own blocks
 * (horizonThere) Horizon keeps what they hold: read of its world, each change written there.
 */
public abstract class BaseContainerBlockEntity extends BlockEntity implements Container, MenuProvider, Nameable {
    private LockCode lockKey = LockCode.NO_LOCK;
    private Component name;
    /** Not the game's: whether it is that of a block of the game's in Horizon's world. */
    boolean horizonThere;

    protected BaseContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    String horizonSavedAs() {
        return horizonThere ? HorizonGameBlockEntity.idOf(level, worldPosition) : super.horizonSavedAs();
    }

    /** Not the game's: the stacks of one that is there, as Horizon has them now. */
    final NonNullList<ItemStack> horizonItems(NonNullList<ItemStack> own) {
        return horizonThere ? HorizonGameBlockEntity.items(level, worldPosition, getContainerSize()) : own;
    }

    private void changed(NonNullList<ItemStack> items) {
        if (horizonThere) HorizonGameBlockEntity.hold(level, worldPosition, items);
        else setChanged();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        lockKey = LockCode.fromTag(tag);
        if (tag.contains("CustomName", Tag.TAG_STRING)) name = parseCustomNameSafe(tag.getString("CustomName"), registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (horizonThere) {
            HorizonGameBlockEntity.saved(level, worldPosition, tag);
            return;
        }
        lockKey.addToTag(tag);
        if (name != null) tag.putString("CustomName", Component.Serializer.toJson(name, registries));
    }

    @Override
    public Component getName() {
        return name != null ? name : getDefaultName();
    }

    @Override
    public Component getDisplayName() {
        return getName();
    }

    @Override
    public Component getCustomName() {
        return name;
    }

    protected abstract Component getDefaultName();

    public boolean canOpen(Player player) {
        return canUnlock(player, lockKey, getDisplayName());
    }

    /** One who hasn't what opens it is told so, and hears it. */
    public static boolean canUnlock(Player player, LockCode code, Component displayName) {
        if (player.isSpectator() || code.unlocksWith(player.getMainHandItem())) return true;
        player.displayClientMessage(Component.translatable("container.isLocked", displayName), true);
        player.playNotifySound(net.minecraft.sounds.SoundEvents.CHEST_LOCKED, net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 1.0F);
        return false;
    }

    protected abstract NonNullList<ItemStack> getItems();

    protected abstract void setItems(NonNullList<ItemStack> items);

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : getItems()) if (!stack.isEmpty()) return false;
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return getItems().get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        NonNullList<ItemStack> items = getItems();
        ItemStack out = ContainerHelper.removeItem(items, slot, amount);
        if (!out.isEmpty()) changed(items);
        return out;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        NonNullList<ItemStack> items = getItems();
        ItemStack out = ContainerHelper.takeItem(items, slot);
        if (horizonThere && !out.isEmpty()) changed(items);
        return out;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        NonNullList<ItemStack> items = getItems();
        items.set(slot, stack);
        stack.limitSize(getMaxStackSize(stack));
        changed(items);
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        NonNullList<ItemStack> items = getItems();
        items.clear();
        if (horizonThere) changed(items);
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return canOpen(player) ? createMenu(containerId, inventory) : null;
    }

    protected abstract AbstractContainerMenu createMenu(int containerId, Inventory inventory);

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        name = input.get(DataComponents.CUSTOM_NAME);
        lockKey = input.getOrDefault(DataComponents.LOCK, LockCode.NO_LOCK);
        input.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(getItems());
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.CUSTOM_NAME, name);
        if (!lockKey.equals(LockCode.NO_LOCK)) components.set(DataComponents.LOCK, lockKey);
        components.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(getItems()));
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("CustomName");
        tag.remove("Lock");
        tag.remove("Items");
    }
}
