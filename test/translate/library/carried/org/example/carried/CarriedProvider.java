package org.example.carried;

import org.example.nested.NestedMath;

/** Provider listed by the carried jar's META-INF/services/org.example.carried.CarriedService. */
public final class CarriedProvider implements CarriedService {
    public CarriedProvider() {}

    @Override
    public String label(int n) {
        return "svc@" + NestedMath.version() + ":" + NestedMath.compute(n);
    }
}
