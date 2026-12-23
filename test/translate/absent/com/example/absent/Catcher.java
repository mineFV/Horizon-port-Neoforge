package com.example.absent;

import com.othermod.Trouble;

/**
 * Catches another mod's exception that isn't there: the JVM's verifier loads what a class catches, so this one can't be linked, and making one,
 * calling it or reading a field of it throws, each time, whatever the method; testing for it, an array of it or its class object doesn't.
 */
class Catcher {
    static final int FIXED = 9;
    static int count = value();
    int size = 1;

    static int value() {
        return 4;
    }

    int caught() {
        try {
            return value();
        } catch (Trouble e) {
            return -1;
        }
    }
}

/** Its superclass can't be linked: nor can it. */
class Caught extends Catcher {
    static int own() {
        return 5;
    }
}
