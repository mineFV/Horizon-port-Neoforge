package java.io;

import java.util.Objects;

/** The model of java.io.FileOutputStream: streams bytes to a filesystem file via FileHandle. */
public class FileOutputStream extends OutputStream {
    private long fd;
    private volatile boolean closed;

    public FileOutputStream(String name) throws FileNotFoundException {
        this(name != null ? new File(name) : null, false);
    }

    public FileOutputStream(String name, boolean append) throws FileNotFoundException {
        this(name != null ? new File(name) : null, append);
    }

    public FileOutputStream(File file) throws FileNotFoundException {
        this(file, false);
    }

    public FileOutputStream(File file, boolean append) throws FileNotFoundException {
        String name = (file != null ? file.getPath() : null);
        if (name == null) throw new NullPointerException();
        this.fd = FileHandle.openWrite(name, append);
    }

    private void checkOpen() throws IOException {
        if (closed) throw new IOException("Stream Closed");
    }

    @Override
    public void write(int b) throws IOException {
        write(new byte[]{(byte) b}, 0, 1);
    }

    @Override
    public void write(byte[] b) throws IOException {
        write(b, 0, b.length);
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        checkOpen();
        Objects.checkFromIndexSize(off, len, b.length);
        if (len == 0) return;
        FileHandle.write(fd, b, off, len);
    }

    @Override
    public void flush() throws IOException {
        checkOpen();
        FileHandle.flush(fd);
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
