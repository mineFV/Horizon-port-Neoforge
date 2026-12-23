package java.io;

/** The model of java.io.File: what separates a path's names, as on the systems whose paths the model has (UnixPath). Nothing else. */
public class File {
    public static final char separatorChar = '/';
    public static final String separator = "/";
    public static final char pathSeparatorChar = ':';
    public static final String pathSeparator = ":";

    private File() {}
}
