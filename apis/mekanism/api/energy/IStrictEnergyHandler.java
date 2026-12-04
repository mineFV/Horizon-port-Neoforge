package mekanism.api.energy;

/** Mekanism's API (mekanism.api, MIT): the members HorizonMekanism calls. Signatures only (apis/README.md). */
public interface IStrictEnergyHandler {
    int getEnergyContainerCount();

    long getEnergy(int container);

    long getMaxEnergy(int container);
}
