package net.neoforged.neoforge.energy;

import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.common.MutableDataComponentHolder;

/** The stand-in for NeoForge's ComponentEnergyStorage: an item's energy, a number in a component of its (observed: HandlerProbe). */
public class ComponentEnergyStorage implements IEnergyStorage {
    protected final MutableDataComponentHolder parent;
    protected final DataComponentType<Integer> energyComponent;
    protected final int capacity;
    protected final int maxReceive;
    protected final int maxExtract;

    public ComponentEnergyStorage(MutableDataComponentHolder parent, DataComponentType<Integer> energyComponent, int capacity, int maxReceive, int maxExtract) {
        this.parent = parent;
        this.energyComponent = energyComponent;
        this.capacity = capacity;
        this.maxReceive = maxReceive;
        this.maxExtract = maxExtract;
    }

    public ComponentEnergyStorage(MutableDataComponentHolder parent, DataComponentType<Integer> energyComponent, int capacity, int maxTransfer) {
        this(parent, energyComponent, capacity, maxTransfer, maxTransfer);
    }

    public ComponentEnergyStorage(MutableDataComponentHolder parent, DataComponentType<Integer> energyComponent, int capacity) {
        this(parent, energyComponent, capacity, capacity);
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        if (!canReceive() || toReceive <= 0) return 0;
        int has = getEnergyStored(), in = Math.max(0, Math.min(capacity - has, Math.min(maxReceive, toReceive)));
        if (!simulate && in > 0) setEnergy(has + in);
        return in;
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        if (!canExtract() || toExtract <= 0) return 0;
        int has = getEnergyStored(), out = Math.min(has, Math.min(maxExtract, toExtract));
        if (!simulate && out > 0) setEnergy(has - out);
        return out;
    }

    @Override
    public int getEnergyStored() {
        return Math.min(capacity, Math.max(0, parent.getOrDefault(energyComponent, 0)));
    }

    @Override
    public int getMaxEnergyStored() {
        return capacity;
    }

    @Override
    public boolean canExtract() {
        return maxExtract > 0;
    }

    @Override
    public boolean canReceive() {
        return maxReceive > 0;
    }

    protected void setEnergy(int energy) {
        parent.set(energyComponent, Math.min(capacity, Math.max(0, energy)));
    }
}
