package com.mojang.math;

import it.unimi.dsi.fastutil.ints.IntIterator;
import java.util.NoSuchElementException;

/** The stand-in for the game's Divisor: a length cut in as many parts as asked, as even as whole numbers go, what is left over given as it adds up to one more (observed, ClientProbe). */
public class Divisor implements IntIterator {
    private final int denominator;
    private final int quotient;
    private final int mod;
    private int returnedParts;
    private int remainder;

    public Divisor(int numerator, int denominator) {
        this.denominator = denominator;
        this.quotient = denominator > 0 ? numerator / denominator : 0;
        this.mod = denominator > 0 ? numerator % denominator : 0;
    }

    @Override
    public boolean hasNext() {
        return returnedParts < denominator;
    }

    @Override
    public int nextInt() {
        if (!hasNext()) throw new NoSuchElementException();
        int part = quotient;
        this.remainder += mod;
        if (remainder >= denominator) {
            this.remainder -= denominator;
            part++;
        }
        this.returnedParts++;
        return part;
    }
}
