package java.lang.reflect;

/** The model of java.lang.reflect.InvocationTargetException: what a method called by reflection threw, its cause. */
public class InvocationTargetException extends ReflectiveOperationException {
    private static final long serialVersionUID = 4085088731926701167L;

    public InvocationTargetException(Throwable target) {
        super((String) null, target);
    }

    public InvocationTargetException(Throwable target, String s) {
        super(s, target);
    }

    public Throwable getTargetException() {
        return getCause();
    }
}
