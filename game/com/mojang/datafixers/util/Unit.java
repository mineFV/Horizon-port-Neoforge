package com.mojang.datafixers.util;

/** The stand-in for DataFixerUpper's Unit (MIT): the one value of no information. Its text observed. */
public enum Unit {
    INSTANCE;

    @Override
    public String toString() {
        return "Unit";
    }
}
