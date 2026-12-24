package java.nio.file;

/** The model of java.nio.file.FileSystemException. */
public class FileSystemException extends java.io.IOException {
    private final String file, other;

    public FileSystemException(String file) {
        super((String) null);
        this.file = file;
        this.other = null;
    }

    public FileSystemException(String file, String other, String reason) {
        super(reason);
        this.file = file;
        this.other = other;
    }

    public String getFile() {
        return file;
    }

    public String getOtherFile() {
        return other;
    }

    public String getReason() {
        return super.getMessage();
    }

    @Override
    public String getMessage() {
        if (file == null && other == null) return getReason();
        String said = file == null ? "" : file;
        if (other != null) said = said + " -> " + other;
        return getReason() == null ? said : said + ": " + getReason();
    }
}
