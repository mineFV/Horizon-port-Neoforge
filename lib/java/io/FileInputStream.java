package java.io;

import java.util.Objects;

/** The model of java.io.FileInputStream: streams bytes from a filesystem file via FileHandle. */
public class FileInputStream extends InputStream {
    private long fd;
    private volatile boolean closed;

    public FileInputStream(String name) throws FileNotFoundException {
        this(name != null ? new File(name) : null);
    }

    public FileInputStream(File file) throws FileNotFoundException {
        String name = (file != null ? file.getPath() : null);
        if (name == null) throw new NullPointerException();
        this.fd = FileHandle.openRead(name);
    }

    private void checkOpen() throws IOException {
        if (closed) throw new IOException("Stream Closed");
    }

    @Override
    public int read() throws IOException {
        byte[] one = new byte[1];
        int got = read(one, 0, 1);
        return got == -1 ? -1 : one[0] & 0xFF;
    }

    @Override
    public int read(byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        checkOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return 0;
        return FileHandle.read(fd, b, off, len);
    }

    @Override
    public long skip(long n) throws IOException {
        checkOpen();
        return FileHandle.skip(fd, n);
    }

    @Override
    public int available() throws IOException {
        checkOpen();
        return FileHandle.available(fd);
    }

    @Override
    public void close() throws IOException {
        if (closed) return;
        synchronized (this) {
            if (closed) return;
            closed = true;
            FileHandle.close(fd);
        }
    }
}
