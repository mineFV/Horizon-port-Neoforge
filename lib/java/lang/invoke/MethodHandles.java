package java.lang.invoke;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** The model of java.lang.invoke.MethodHandles: those made of a field or a method found by its name (java.lang.reflect's), and exactInvoker. */
public class MethodHandles {
    private MethodHandles() {}

    public static Lookup lookup() {
        return new Lookup();
    }

    public static MethodHandle exactInvoker(MethodType type) {
        return new Handles.Invoker(type);
    }

    /** The model of MethodHandles.Lookup: whose it is isn't kept, the mod's code seeing its own. */
    public static final class Lookup {
        private Lookup() {}

        public MethodHandle unreflectGetter(Field f) throws IllegalAccessException {
            return new Handles.OfField(f, false);
        }

        public MethodHandle unreflectSetter(Field f) throws IllegalAccessException {
            return new Handles.OfField(f, true);
        }

        public MethodHandle unreflect(Method m) throws IllegalAccessException {
            return new Handles.OfMethod(m, m.getDeclaringClass());
        }

        public MethodHandle findVirtual(Class<?> refc, String name, MethodType type) throws NoSuchMethodException, IllegalAccessException {
            return new Handles.OfMethod(Method.jFound(refc, name, type.returnType(), type.parameterArray()), refc);
        }
    }
}
