package java.io;

/**
 * Package-private bridge to the runtime's streaming file handle table (Library.java).
 * Op codes: 1=openRead, 2=openWrite, 3=openAppend, 4=read, 5=write, 6=flush, 7=close,
 *           8=skip, 9=available, 10=stat, 11=length, 12=mkdir, 13=mkdirs, 14=delete.
 */
final class FileHandle {
    static final int OPEN_READ = 1;
    static final int OPEN_WRITE = 2;
    static final int OPEN_APPEND = 3;
    static final int READ = 4;
    static final int WRITE = 5;
    static final int FLUSH = 6;
    static final int CLOSE = 7;
    static final int SKIP = 8;
    static final int AVAILABLE = 9;
    static final int STAT = 10;
    static final int LENGTH = 11;
    static final int MKDIR = 12;
    static final int MKDIRS = 13;
    static final int DELETE = 14;

    private FileHandle() {}

    static long openRead(String path) throws FileNotFoundException {
        long fd = jCall(OPEN_READ, 0L, path, null, 0, 0);
        if (fd == -2L) throw new FileNotFoundException(path.concat(" (No such file or directory)"));
        if (fd < 0L) throw new FileNotFoundException(path);
        return fd;
    }

    static long openWrite(String path, boolean append) throws FileNotFoundException {
        long fd = jCall(append ? OPEN_APPEND : OPEN_WRITE, 0L, path, null, 0, 0);
        if (fd == -2L) throw new FileNotFoundException(path.concat(" (No such file or directory)"));
        if (fd < 0L) throw new FileNotFoundException(path);
        return fd;
    }

    static int read(long fd, byte[] buf, int off, int len) throws IOException {
        long r = jCall(READ, fd, null, buf, off, len);
        if (r == -1L) return -1;
        if (r < 0L) throw new IOException("Read error");
        return (int) r;
    }

    static void write(long fd, byte[] buf, int off, int len) throws IOException {
        long r = jCall(WRITE, fd, null, buf, off, len);
        if (r < 0L) throw new IOException("Write error");
    }

    static void flush(long fd) throws IOException {
        long r = jCall(FLUSH, fd, null, null, 0, 0);
        if (r < 0L) throw new IOException("Flush error");
    }

    static void close(long fd) {
        jCall(CLOSE, fd, null, null, 0, 0);
    }

    static long skip(long fd, long n) throws IOException {
        long r = jCall(SKIP, fd, null, null, (int) (n >>> 32), (int) n);
        if (r < 0L) throw new IOException("Skip error");
        return r;
    }

    static int available(long fd) throws IOException {
        long r = jCall(AVAILABLE, fd, null, null, 0, 0);
        if (r < 0L) throw new IOException("Stream closed");
        return (int) r;
    }

    static int stat(String path) {
        return (int) jCall(STAT, 0L, path, null, 0, 0);
    }

    static long length(String path) {
        return jCall(LENGTH, 0L, path, null, 0, 0);
    }

    static boolean mkdir(String path) {
        return jCall(MKDIR, 0L, path, null, 0, 0) != 0L;
    }

    static boolean mkdirs(String path) {
        return jCall(MKDIRS, 0L, path, null, 0, 0) != 0L;
    }

    static boolean delete(String path) {
        return jCall(DELETE, 0L, path, null, 0, 0) != 0L;
    }

    private static native long jCall(int op, long fd, String path, byte[] buf, int off, int len);
}
