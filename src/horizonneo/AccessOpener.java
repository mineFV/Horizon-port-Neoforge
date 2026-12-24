package horizonneo;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The game's classes with the members NeoForge's access transformer opens (META-INF/accesstransformer.cfg of its universal jar), for
 * running them as a library (StandIns): the game itself opens them as it loads them, and some of its own code counts on it
 * (Gson reads the block models' private constructors' results through them). Only access flags change.
 */
final class AccessOpener {
    private AccessOpener() {}

    private static final int PUBLIC = 1, PRIVATE = 2, PROTECTED = 4, FINAL = 16;

    /** What a line of the file asks for: an access, and whether what it names is no longer final. */
    private record Rule(int access, boolean notFinal) {
        int open(int flags) {
            int now = strength(flags), want = strength(access);
            int out = want > now ? flags & ~(PUBLIC | PRIVATE | PROTECTED) | access : flags;
            return notFinal ? out & ~FINAL : out;
        }

        private static int strength(int flags) {
            return (flags & PUBLIC) != 0 ? 3 : (flags & PROTECTED) != 0 ? 2 : (flags & PRIVATE) != 0 ? 0 : 1;
        }
    }

    /** The classes of those jars the file names (the first jar that has one), opened, written under dir: how many. 0 when no jar has such a file. */
    static int open(List<Path> jars, Path dir) throws IOException {
        Map<String, Map<String, Rule>> rules = new HashMap<>();
        for (Path jar : jars) {
            try (ZipFile zip = new ZipFile(jar.toFile())) {
                ZipEntry e = zip.getEntry("META-INF/accesstransformer.cfg");
                if (e != null) read(new String(zip.getInputStream(e).readAllBytes(), StandardCharsets.UTF_8), rules);
            }
        }
        int opened = 0;
        for (Path jar : jars) {
            try (ZipFile zip = new ZipFile(jar.toFile())) {
                for (String name : rules.keySet()) {
                    Path to = dir.resolve(name + ".class");
                    ZipEntry e = zip.getEntry(name + ".class");
                    if (e == null || Files.exists(to)) continue;
                    byte[] bytes = zip.getInputStream(e).readAllBytes();
                    patch(bytes, name, rules);
                    Files.createDirectories(to.getParent());
                    Files.write(to, bytes);
                    opened++;
                }
            }
        }
        return opened;
    }

    /** `public[-f] class.name [field | method(descriptor) | * | *()] # comment`. */
    private static void read(String text, Map<String, Map<String, Rule>> rules) {
        for (String line : text.split("\n")) {
            int comment = line.indexOf('#');
            String[] words = (comment < 0 ? line : line.substring(0, comment)).strip().split("\\s+");
            if (words.length < 2) continue;
            String how = words[0].replaceAll("[-+]f$", "");
            int access = how.equals("public") ? PUBLIC : how.equals("protected") ? PROTECTED : how.equals("private") ? PRIVATE : 0;
            rules.computeIfAbsent(words[1].replace('.', '/'), k -> new HashMap<>()).put(words.length > 2 ? words[2] : "", new Rule(access, words[0].endsWith("-f")));
        }
    }

    /** The class file's flags changed where they are: its own, its fields', its methods', and those its InnerClasses attribute repeats. */
    private static void patch(byte[] b, String name, Map<String, Map<String, Rule>> rules) throws IOException {
        Map<String, Rule> own = rules.get(name);
        int count = u2(b, 8), at = 10;
        String[] texts = new String[count];
        int[] classes = new int[count];
        for (int i = 1; i < count; i++) {
            int tag = b[at] & 255;
            switch (tag) {
                case 1 -> {
                    texts[i] = new DataInputStream(new ByteArrayInputStream(b, at + 1, u2(b, at + 1) + 2)).readUTF();
                    at += 3 + u2(b, at + 1);
                }
                case 7 -> {
                    classes[i] = u2(b, at + 1);
                    at += 3;
                }
                case 8, 16, 19, 20 -> at += 3;
                case 15 -> at += 4;
                case 5, 6 -> {
                    at += 9;
                    i++;
                }
                default -> at += 5;
            }
        }
        // A nested class's own flags are never private or protected: its InnerClasses entry says so.
        if (own.containsKey("")) put(b, at, own.get("").open(u2(b, at)) & ~(PRIVATE | PROTECTED));
        at += 6;
        at += 2 + 2 * u2(b, at);
        for (boolean methods : new boolean[] {false, true}) {
            int members = u2(b, at);
            at += 2;
            for (int i = 0; i < members; i++) {
                String member = texts[u2(b, at + 2)] + (methods ? texts[u2(b, at + 4)] : "");
                Rule rule = own.getOrDefault(member, own.get(methods ? "*()" : "*"));
                if (rule != null) put(b, at, rule.open(u2(b, at)));
                at += 6;
                at = attributes(b, at, null, null, null);
            }
        }
        attributes(b, at, texts, classes, rules);
    }

    /** Past the attributes at that place; the InnerClasses one's flags changed when the rules are given. */
    private static int attributes(byte[] b, int at, String[] texts, int[] classes, Map<String, Map<String, Rule>> rules) {
        int count = u2(b, at);
        at += 2;
        for (int i = 0; i < count; i++) {
            int size = u2(b, at + 2) << 16 | u2(b, at + 4), body = at + 6;
            if (rules != null && "InnerClasses".equals(texts[u2(b, at)])) {
                for (int k = 0; k < u2(b, body); k++) {
                    int entry = body + 2 + 8 * k;
                    Rule rule = rules.getOrDefault(texts[classes[u2(b, entry)]], Map.of()).get("");
                    if (rule != null) put(b, entry + 6, rule.open(u2(b, entry + 6)));
                }
            }
            at = body + size;
        }
        return at;
    }

    private static int u2(byte[] b, int at) {
        return (b[at] & 255) << 8 | b[at + 1] & 255;
    }

    private static void put(byte[] b, int at, int value) {
        b[at] = (byte) (value >> 8);
        b[at + 1] = (byte) value;
    }
}
