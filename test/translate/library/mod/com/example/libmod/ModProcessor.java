package com.example.libmod;

import org.example.openlib.AbstractProcessor;

/** Mod class extending a generic abstract class from the open library (generates javac bridge methods). */
public final class ModProcessor extends AbstractProcessor<Integer, String> {
    private final String unit;

    public ModProcessor(String prefix, String unit) {
        super(prefix);
        this.unit = unit;
    }

    @Override
    public String transform(Integer input) {
        return input == null ? "none" : (input * 2) + unit;
    }
}
