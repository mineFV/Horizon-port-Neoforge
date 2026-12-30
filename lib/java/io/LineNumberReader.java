package java.io;

import java.util.Objects;

/**
 * The model of java.io.LineNumberReader: BufferedReader subclass tracking the current line number,
 * incrementing on LF, CR, CRLF, and non-empty trailing lines at EOF.
 */
public class LineNumberReader extends BufferedReader {
    private static final int NONE = 0;
    private static final int CHAR = 1;
    private static final int EOL = 2;
    private static final int EOF = 3;

    private int lineNumber;
    private int markedLineNumber;
    private boolean skipLf;
    private boolean markedSkipLf;
    private int prevState = NONE;

    public LineNumberReader(Reader in) {
        super(in);
    }

    public LineNumberReader(Reader in, int sz) {
        super(in, sz);
    }

    public void setLineNumber(int lineNumber) {
        this.lineNumber = lineNumber;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    @Override
    public int read() throws IOException {
        synchronized (lock) {
            int c = super.read();
            if (skipLf) {
                if (c == '\n') c = super.read();
                skipLf = false;
            }
            if (c == '\r') {
                skipLf = true;
                lineNumber++;
                prevState = EOL;
                return '\n';
            }
            if (c == '\n') {
                lineNumber++;
                prevState = EOL;
                return '\n';
            }
            if (c == -1) {
                if (prevState == CHAR) lineNumber++;
                prevState = EOF;
                return -1;
            }
            prevState = CHAR;
            return c;
        }
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        synchronized (lock) {
            int got = super.read(cbuf, off, len);
            if (got == -1) {
                if (prevState == CHAR) lineNumber++;
                prevState = EOF;
                return -1;
            }
            for (int i = off; i < off + got; i++) {
                char c = cbuf[i];
                if (skipLf) {
                    skipLf = false;
                    if (c == '\n') continue;
                }
                if (c == '\r') {
                    skipLf = true;
                    lineNumber++;
                    prevState = EOL;
                } else if (c == '\n') {
                    lineNumber++;
                    prevState = EOL;
                } else {
                    prevState = CHAR;
                }
            }
            return got;
        }
    }

    @Override
    public String readLine() throws IOException {
        synchronized (lock) {
            boolean[] term = {false};
            String line = super.readNextLine(skipLf, term);
            skipLf = false;
            if (line != null) {
                lineNumber++;
                prevState = term[0] ? EOL : EOF;
            } else {
                if (prevState == CHAR) lineNumber++;
                prevState = EOF;
            }
            return line;
        }
    }

    @Override
    public long skip(long n) throws IOException {
        if (n < 0L) throw new IllegalArgumentException("skip() value is negative");
        int chunk = (int) Math.min(n, 8192L);
        char[] scratch = new char[chunk];
        synchronized (lock) {
            long left = n;
            while (left > 0L) {
                int got = read(scratch, 0, (int) Math.min(left, chunk));
                if (got == -1) break;
                left -= got;
            }
            return n - left;
        }
    }

    @Override
    public void mark(int readAheadLimit) throws IOException {
        synchronized (lock) {
            if (skipLf) readAheadLimit++;
            super.mark(readAheadLimit);
            markedLineNumber = lineNumber;
            markedSkipLf = skipLf;
        }
    }

    @Override
    public void reset() throws IOException {
        synchronized (lock) {
            super.reset();
            lineNumber = markedLineNumber;
            skipLf = markedSkipLf;
        }
    }
}
