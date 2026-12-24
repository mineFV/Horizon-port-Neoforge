import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import java.util.zip.Deflater;
import java.util.zip.GZIPOutputStream;

/** Writes gzip files of the JDK's, each with what it holds beside it (`N.gz`, `N.plain`), for leveldat_check.rs: LevelDatCheck FOLDER. */
public final class LevelDatCheck {
    /** Compressed as asked: stored, fast (fixed or its own codes, by what is shorter), or as small as it goes. */
    private static final class Level extends GZIPOutputStream {
        Level(OutputStream out, int level) throws java.io.IOException {
            super(out);
            def.setLevel(level);
        }
    }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args[0]);
        Random random = new Random(20261223);
        for (int n = 0; n < 60; n++) {
            ByteArrayOutputStream plain = new ByteArrayOutputStream();
            DataOutputStream data = new DataOutputStream(plain);
            int size = new int[] {0, 1, 40, 700, 9000, 70000}[n % 6], alphabet = new int[] {2, 20, 256}[n % 3];
            for (int i = 0; i < size; i++) data.write(random.nextInt(4) == 0 ? 'e' : random.nextInt(alphabet));
            // As a saved compound has it: a byte (kind 1), its name, its value; a few files without one.
            if (n % 5 != 4) {
                data.write(1);
                data.writeUTF("hardcore");
                data.write(n % 2);
            }
            for (int i = 0; i < size / 2; i++) data.write(i % 7);
            byte[] bytes = plain.toByteArray();
            Files.write(folder.resolve(n + ".plain"), bytes);
            try (OutputStream out = new Level(Files.newOutputStream(folder.resolve(n + ".gz")), new int[] {Deflater.NO_COMPRESSION, 1, 6, 9}[n % 4])) {
                out.write(bytes);
            }
        }
    }
}
