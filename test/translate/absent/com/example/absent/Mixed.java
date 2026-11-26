package com.example.absent;

/**
 * A class of the mod extending another mod's class and implementing its interface, neither there: the JVM loads
 * the interfaces first, so naming it throws as naming the interface does.
 */
public class Mixed extends com.othermod.Gadget implements com.othermod.Face {
    @Override
    public long amount() {
        return 1;
    }
}
