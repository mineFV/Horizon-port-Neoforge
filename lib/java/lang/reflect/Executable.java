package java.lang.reflect;

/** The model of java.lang.reflect.Executable, as a type. */
public abstract class Executable extends AccessibleObject implements Member {
    @SuppressWarnings("deprecation")
    Executable() {}

    public abstract Class<?>[] getParameterTypes();

    public int getParameterCount() {
        return getParameterTypes().length;
    }
}
