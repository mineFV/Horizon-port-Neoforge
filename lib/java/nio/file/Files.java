package java.nio.file;

/**
 * The model of java.nio.file.Files: whether a path is a directory, making one with its parents, and a text file's lines. Where
 * the system refuses (a file in the way, no permission...), the JDK's exceptions aren't made but for a file that isn't there:
 * refused, saying so. Not modelled: the rest (writing, listing, attributes).
 */
public final class Files {
    private Files() {}

    public static boolean isDirectory(Path path, LinkOption... options) {
        return jIsDirectory(path.toAbsolutePath().toString(), options.length > 0);
    }

    public static Path createDirectories(Path dir, java.nio.file.attribute.FileAttribute<?>... attrs) throws java.io.IOException {
        if (attrs.length > 0) throw new UnsupportedOperationException("Files.createDirectories with attributes isn't modelled (horizon-port-neoforge)");
        String problem = jCreateDirectories(dir.toAbsolutePath().toString());
        if (problem != null) {
            throw new UnsupportedOperationException("making the directory " + dir + " failed, which isn't modelled (horizon-port-neoforge): " + problem);
        }
        return dir;
    }

    /** Read whole at once: the JDK reads it as the stream goes. */
    public static java.util.stream.Stream<String> lines(Path path, java.nio.charset.Charset cs) throws java.io.IOException {
        if (cs != java.nio.charset.StandardCharsets.UTF_8) throw new UnsupportedOperationException("reading a file in " + cs + " isn't modelled (horizon-port-neoforge)");
        String read = jRead(path.toAbsolutePath().toString());
        if (read == null) throw new NoSuchFileException(path.toString());
        if (read.charAt(0) != '=') throw new UnsupportedOperationException("reading " + path + " failed, which isn't modelled (horizon-port-neoforge): " + read.substring(1));
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        int start = 1;
        for (int i = 1; i < read.length(); i++) {
            char c = read.charAt(i);
            if (c != '\n' && c != '\r') continue;
            lines.add(read.substring(start, i));
            if (c == '\r' && i + 1 < read.length() && read.charAt(i + 1) == '\n') i++;
            start = i + 1;
        }
        if (start < read.length()) lines.add(read.substring(start));
        return lines.stream();
    }

    public static java.util.stream.Stream<String> lines(Path path) throws java.io.IOException {
        return lines(path, java.nio.charset.StandardCharsets.UTF_8);
    }

    /** "=" and a file's text (UTF-8), null when it isn't there, "!" and why it couldn't be read. */
    private static native String jRead(String path);

    private static native boolean jIsDirectory(String path, boolean noFollow);

    /** null once the directory is there, or why it couldn't be made. */
    private static native String jCreateDirectories(String path);
}
