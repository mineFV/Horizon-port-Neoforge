package com.example.absent;

import com.othermod.Face;

/**
 * A class of the mod implementing another mod's interface that isn't there when it runs (as Mekanism's GPIntegration
 * implements GrandPower's ILongEnergyStorage): the class can't be loaded, so each instruction naming it throws.
 */
public class Adapter implements Face {
    static int count = 1;

    @Override
    public long amount() {
        return 7;
    }

    static int value() {
        return 2;
    }
}
