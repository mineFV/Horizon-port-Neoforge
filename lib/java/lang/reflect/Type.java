package java.lang.reflect;

/** The model of java.lang.reflect.Type: a class, here; the types with parameters aren't modelled. */
public interface Type {
    default String getTypeName() {
        return toString();
    }
}
