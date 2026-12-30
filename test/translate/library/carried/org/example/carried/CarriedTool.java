package org.example.carried;

import java.util.ServiceLoader;
import org.example.nested.NestedMath;

/** Library carried by the mod in META-INF/jarjar/, itself carrying nested-2.0.jar and a service. */
public final class CarriedTool {
    private CarriedTool() {}

    public static String run(int n) {
        StringBuilder sb = new StringBuilder();
        sb.append(NestedMath.version()).append('/').append(NestedMath.compute(n));
        for (CarriedService s : ServiceLoader.load(CarriedService.class)) {
            sb.append('|').append(s.label(n));
        }
        return sb.toString();
    }
}
