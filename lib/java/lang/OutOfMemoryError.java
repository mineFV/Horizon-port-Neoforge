package java.lang;

/** The model of java.lang.OutOfMemoryError. */
public class OutOfMemoryError extends VirtualMachineError {
    public OutOfMemoryError() {}

    public OutOfMemoryError(String s) {
        super(s);
    }
}
