package org.joml;

import java.io.Externalizable;
import java.io.IOException;
import java.io.ObjectInput;
import java.io.ObjectOutput;

/**
 * Fake open-library Vector2i matching the model's superclass and interfaces so checkStandIns keeps the model's class.
 * Its x() returns a sentinel (999) so the test can verify the model's Vector2i won, and it adds sum(), which the model
 * lacks so calling it refuses naming Vector2i.sum.
 */
public class Vector2i implements Externalizable, Cloneable, Vector2ic {
    public int x;
    public int y;

    public Vector2i() {}

    public Vector2i(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public int x() {
        return 999;
    }

    @Override
    public int y() {
        return y;
    }

    public int sum() {
        return x + y;
    }

    @Override
    public void writeExternal(ObjectOutput out) throws IOException {}

    @Override
    public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {}
}
