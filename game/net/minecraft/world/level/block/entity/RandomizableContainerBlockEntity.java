package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

/** The stand-in for the game's RandomizableContainerBlockEntity: a container a loot table fills the first time it is looked in (observed: ContainerProbe; the filling itself: RandomizableContainer). */
public abstract class RandomizableContainerBlockEntity extends BaseContainerBlockEntity implements RandomizableContainer {
    protected ResourceKey<LootTable> lootTable;
    protected long lootTableSeed;

    protected RandomizableContainerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public ResourceKey<LootTable> getLootTable() {
        return lootTable;
    }

    @Override
    public void setLootTable(ResourceKey<LootTable> lootTable) {
        this.lootTable = lootTable;
    }

    @Override
    public long getLootTableSeed() {
        return lootTableSeed;
    }

    @Override
    public void setLootTableSeed(long seed) {
        lootTableSeed = seed;
    }

    @Override
    public boolean isEmpty() {
        unpackLootTable(null);
        return super.isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        unpackLootTable(null);
        return super.getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        unpackLootTable(null);
        return super.removeItem(slot, amount);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        unpackLootTable(null);
        return super.removeItemNoUpdate(slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        unpackLootTable(null);
        super.setItem(slot, stack);
    }

    /** Not by one who only looks on, while its loot isn't there yet. */
    @Override
    public boolean canOpen(Player player) {
        return super.canOpen(player) && (lootTable == null || !player.isSpectator());
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        if (!canOpen(player)) return null;
        unpackLootTable(inventory.player);
        return createMenu(containerId, inventory);
    }

    /** TODO: an item's own loot table (its container_loot component) isn't modelled. */
    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        super.removeComponentsFromTag(tag);
        tag.remove(LOOT_TABLE_TAG);
        tag.remove(LOOT_TABLE_SEED_TAG);
    }
}
