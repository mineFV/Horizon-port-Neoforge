package net.neoforged.neoforge.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.HorizonWorld;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Not NeoForge's: the energy of a block that isn't the mod's, as one side of it gives it: another mod's, whatever made it (another package of this tool's, a mod written for Horizon), through
 * Horizon's own handler of it there (ENERGY), asked each time.
 */
final class HorizonBlockEnergy implements IEnergyStorage {
    private final Level level;
    private final BlockPos pos;
    private final String at;

    private HorizonBlockEnergy(Level level, BlockPos pos, String at) {
        this.level = level;
        this.pos = pos;
        this.at = at;
    }

    /** That one through that side (null: none in particular); null where there is none. */
    static HorizonBlockEnergy of(Level level, BlockPos pos, Direction side) {
        HorizonBlockEnergy energy = new HorizonBlockEnergy(level, pos.immutable(), " " + pos.getX() + " " + pos.getY() + " " + pos.getZ() + " " + (side == null ? "-" : side.ordinal()));
        return energy.number("there", "") < 0 ? null : energy;
    }

    private int number(String what, String about) {
        String answer = HorizonWorld.ask(level, "power " + what + at + about);
        return answer == null || answer.equals("-") ? -1 : Integer.parseInt(answer);
    }

    private int moved(String what, int amount, boolean simulate) {
        return amount <= 0 ? 0 : Math.max(0, number(what, " " + amount + " " + !simulate));
    }

    @Override
    public int receiveEnergy(int toReceive, boolean simulate) {
        return moved("put", toReceive, simulate);
    }

    @Override
    public int extractEnergy(int toExtract, boolean simulate) {
        return moved("take", toExtract, simulate);
    }

    @Override
    public int getEnergyStored() {
        return Math.max(0, number("held", ""));
    }

    @Override
    public int getMaxEnergyStored() {
        return Math.max(0, number("most", ""));
    }

    /** Horizon's handlers don't say it: whether some would come out now, or might, there being none. */
    @Override
    public boolean canExtract() {
        return number("gives", "") > 0;
    }

    /** As that: whether some would go in now, or might, it being full. */
    @Override
    public boolean canReceive() {
        return number("takes", "") > 0;
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof HorizonBlockEnergy o && at.equals(o.at) && level.dimension().equals(o.level.dimension());
    }

    @Override
    public int hashCode() {
        return pos.hashCode();
    }
}
