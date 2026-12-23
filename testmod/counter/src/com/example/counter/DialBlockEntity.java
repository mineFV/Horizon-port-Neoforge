package com.example.counter;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** The number on the dial, its name, what its menu was told (its openings and its closings), and what its cell holds. */
public class DialBlockEntity extends BlockEntity implements MenuProvider {
    int number = 3;
    int ticks;
    String name = "";
    String told = "";
    final SimpleContainer cell = new SimpleContainer(1);

    public DialBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DIAL.get(), pos, state);
    }

    /** Turned by its player's client (DialMenu.Turn), at most from 0 to 10. */
    void turn(int by, String name, Player who) {
        number = Math.clamp(number + by, 0, 10);
        this.name = name;
        told += "turned by " + who.getGameProfile().getName() + ";";
        setChanged();
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.counter.dial");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        told += "opened " + id + ";";
        return new DialMenu(id, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("number", number);
        tag.putString("name", name);
        tag.putString("told", told);
        if (!cell.isEmpty()) tag.put("cell", cell.getItem(0).save(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("number")) number = tag.getInt("number");
        name = tag.getString("name");
        told = tag.getString("told");
        cell.setItem(0, ItemStack.parseOptional(registries, tag.getCompound("cell")));
    }
}
