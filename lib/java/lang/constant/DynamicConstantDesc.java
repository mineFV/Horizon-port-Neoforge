package java.lang.constant;

/** The model of java.lang.constant.DynamicConstantDesc (minimal carrier for describeConstable). */
public abstract class DynamicConstantDesc<T> implements ConstantDesc {
    private final String name;

    protected DynamicConstantDesc(String name) {
        this.name = name;
    }

    public String constantName() { return name; }

    public static <T> DynamicConstantDesc<T> jBox(T value) {
        return new DynamicConstantDesc<>(String.valueOf(value)) {};
    }
}
