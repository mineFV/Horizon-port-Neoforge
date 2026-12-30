package com.example.libmod;

import org.example.openlib.OpenContract;

/** Mod class implementing an open library interface, inheriting default/private methods and overriding tag(). */
public final class ModContract implements OpenContract {
    private final int offset;

    public ModContract(int offset) {
        this.offset = offset;
    }

    @Override
    public int base(int x) {
        return x + offset;
    }

    @Override
    public String tag() {
        return "mod(" + offset + ")";
    }
}
