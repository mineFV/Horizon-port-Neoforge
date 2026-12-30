package java.io;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;

/**
 * The model of java.io.File: Unix-style pathname normalization, path decomposition, and basic
 * filesystem queries/operations backed by FileHandle.
 */
public class File implements Serializable, Comparable<File> {
    public static final char separatorChar = '/';
    public static final String separator = "/";
    public static final char pathSeparatorChar = ':';
    public static final String pathSeparator = ":";

    private final String path;

    public File(String pathname) {
        Objects.requireNonNull(pathname);
        this.path = normalize(pathname);
    }

    public File(String parent, String child) {
        Objects.requireNonNull(child);
        if (parent == null) {
            this.path = normalize(child);
        } else if (parent.isEmpty()) {
            this.path = normalize("/".concat(child));
        } else {
            this.path = normalize(parent.concat("/").concat(child));
        }
    }

    public File(File parent, String child) {
        this(parent == null ? null : parent.path, child);
    }

    private static String normalize(String raw) {
        int n = raw.length();
        if (n == 0) return "";
        StringBuilder b = new StringBuilder(n);
        boolean prevSlash = false;
        for (int i = 0; i < n; i++) {
            char c = raw.charAt(i);
            if (c == '/') {
                if (!prevSlash) b.append('/');
                prevSlash = true;
            } else {
                b.append(c);
                prevSlash = false;
            }
        }
        int len = b.length();
        if (len > 1 && b.charAt(len - 1) == '/') b.setLength(len - 1);
        return b.toString();
    }

    public String getPath() {
        return path;
    }

    public String getName() {
        int idx = path.lastIndexOf('/');
        return idx < 0 ? path : path.substring(idx + 1);
    }

    public String getParent() {
        int idx = path.lastIndexOf('/');
        if (idx < 0) return null;
        if (idx == 0) return path.length() == 1 ? null : "/";
        return path.substring(0, idx);
    }

    public File getParentFile() {
        String p = getParent();
        return p == null ? null : new File(p);
    }

    public boolean isAbsolute() {
        return !path.isEmpty() && path.charAt(0) == '/';
    }

    public String getAbsolutePath() {
        return toPath().toAbsolutePath().toString();
    }

    public File getAbsoluteFile() {
        return new File(getAbsolutePath());
    }

    public boolean exists() {
        return (FileHandle.stat(path) & 1) != 0;
    }

    public boolean isFile() {
        return (FileHandle.stat(path) & 2) != 0;
    }

    public boolean isDirectory() {
        return (FileHandle.stat(path) & 4) != 0;
    }

    public long length() {
        return FileHandle.length(path);
    }

    public boolean mkdir() {
        return FileHandle.mkdir(path);
    }

    public boolean mkdirs() {
        if (exists()) return false;
        return FileHandle.mkdirs(path);
    }

    public boolean delete() {
        return FileHandle.delete(path);
    }

    public Path toPath() {
        return Paths.get(path);
    }

    @Override
    public int compareTo(File pathname) {
        return path.compareTo(pathname.path);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof File other && path.equals(other.path);
    }

    @Override
    public int hashCode() {
        return path.hashCode() ^ 1234321;
    }

    @Override
    public String toString() {
        return path;
    }
}
