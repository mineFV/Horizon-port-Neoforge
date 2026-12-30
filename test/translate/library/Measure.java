package horizonneo;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/**
 * Measures translating a small mod against an open library of 5 000 small classes of which the mod uses three,
 * versus the same library holding only those three classes: time within a tenth (<= 1.10x), and the translated
 * module no larger.
 */
final class Measure {
    private Measure() {}

    public static void main(String[] args) throws Exception {
        Path work = Path.of(args[0]);
        Files.createDirectories(work);

        // Compile one small template class C0000 and stamp out 5 000 valid classes C0000..C4999 in milliseconds.
        Path tplDir = work.resolve("tpl");
        Path tplSrc = tplDir.resolve("org/example/biglib/C0000.java");
        Files.createDirectories(tplSrc.getParent());
        Files.writeString(tplSrc,
                "package org.example.biglib;\n"
                        + "public final class C0000 {\n"
                        + "    private final int x;\n"
                        + "    public C0000(int x) { this.x = x; }\n"
                        + "    public int compute(int y) { return x * 3 + y; }\n"
                        + "}\n",
                StandardCharsets.UTF_8);
        compile(tplDir, List.of(), tplSrc);
        byte[] template = Files.readAllBytes(tplDir.resolve("org/example/biglib/C0000.class"));

        // Make two server folders: one with 3 classes, one with 5 000 classes.
        Path smallServer = work.resolve("server-small");
        Path bigServer = work.resolve("server-big");
        writeServer(smallServer, template, 3);
        writeServer(bigServer, template, 5000);

        // Compile a small mod using C0000, C0001, C0002 (three classes out of 5 000).
        Path modDir = work.resolve("mod");
        Path modSrc = modDir.resolve("com/example/biguser/BigUser.java");
        Files.createDirectories(modSrc.getParent());
        Files.writeString(modSrc,
                "package com.example.biguser;\n"
                        + "import org.example.biglib.C0000;\n"
                        + "import org.example.biglib.C0001;\n"
                        + "import org.example.biglib.C0002;\n"
                        + "public final class BigUser {\n"
                        + "    public static int run(int n) {\n"
                        + "        return new C0000(n).compute(1) + new C0001(n).compute(2) + new C0002(n).compute(3);\n"
                        + "    }\n"
                        + "}\n",
                StandardCharsets.UTF_8);
        Path smallJar = smallServer.resolve("libraries/org/example/biglib/1.0/biglib-1.0.jar");
        compile(modDir, List.of(smallJar), modSrc);
        Path modJar = work.resolve("biguser.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(modJar))) {
            jar.putNextEntry(new JarEntry("META-INF/neoforge.mods.toml"));
            jar.write("modLoader=\"javafml\"\nloaderVersion=\"[4,)\"\nlicense=\"MIT\"\n[[mods]]\nmodId=\"biguser\"\nversion=\"1.0\"\n".getBytes(StandardCharsets.UTF_8));
            jar.closeEntry();
            jar.putNextEntry(new JarEntry("com/example/biguser/BigUser.class"));
            jar.write(Files.readAllBytes(modDir.resolve("com/example/biguser/BigUser.class")));
            jar.closeEntry();
        }

        System.setProperty(OpenLibraries.EXTRA_PROPERTY, "org/example/biglib/=MIT");
        PrintStream sink = new PrintStream(ByteArrayOutputStream.nullOutputStream());

        // Warm up JIT on both before timing.
        Path outSmall = work.resolve("out-small"), outBig = work.resolve("out-big");
        runTranslate(modJar, smallServer, outSmall, sink);
        runTranslate(modJar, bigServer, outBig, sink);

        // Check module size (must be no larger; in fact identical).
        byte[] smallBytes = Files.readAllBytes(outSmall.resolve("translated.rs"));
        byte[] bigBytes = Files.readAllBytes(outBig.resolve("translated.rs"));
        if (bigBytes.length > smallBytes.length) {
            System.err.println("FAIL: 5000-class module is larger (" + bigBytes.length + " > " + smallBytes.length + ")");
            System.exit(1);
        }
        if (!Arrays.equals(smallBytes, bigBytes)) {
            System.err.println("FAIL: 5000-class module differs from 3-class module");
            System.exit(1);
        }

        // Measure interleaved runs and compare medians.
        int runs = 3;
        long[] smallNs = new long[runs], bigNs = new long[runs];
        for (int i = 0; i < runs; i++) {
            long t0 = System.nanoTime();
            runTranslate(modJar, smallServer, outSmall, sink);
            smallNs[i] = System.nanoTime() - t0;

            long t1 = System.nanoTime();
            runTranslate(modJar, bigServer, outBig, sink);
            bigNs[i] = System.nanoTime() - t1;
        }
        Arrays.sort(smallNs);
        Arrays.sort(bigNs);
        long medSmall = smallNs[runs / 2], medBig = bigNs[runs / 2];
        double ratio = (double) medBig / (double) medSmall;
        System.out.printf("measure: 3 classes=%.1fms, 5000 classes=%.1fms (ratio=%.3f), module=%d bytes%n",
                medSmall / 1e6, medBig / 1e6, ratio, bigBytes.length);
        if (ratio > 1.10) {
            System.err.printf("FAIL: 5000-class translation took %.3fx (> 1.10x) of 3-class translation%n", ratio);
            System.exit(1);
        }
    }

    private static void runTranslate(Path modJar, Path server, Path outDir, PrintStream sink) {
        int code = Main.run(new String[] {"translate", modJar.toString(), "--server", server.toString(), "--out", outDir.toString()}, sink, System.err);
        if (code != 0) throw new IllegalStateException("translate failed with exit " + code);
    }

    private static void writeServer(Path server, byte[] template, int count) throws IOException {
        Path nfDir = server.resolve("libraries/net/neoforged/neoforge/21.1.1");
        Path libDir = server.resolve("libraries/org/example/biglib/1.0");
        Files.createDirectories(nfDir);
        Files.createDirectories(libDir);
        Path nfJar = nfDir.resolve("neoforge-21.1.1-server.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(nfJar))) {
            jar.putNextEntry(new JarEntry("META-INF/MANIFEST.MF"));
            jar.write("Manifest-Version: 1.0\n".getBytes(StandardCharsets.UTF_8));
            jar.closeEntry();
        }
        Path libJar = libDir.resolve("biglib-1.0.jar");
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(libJar))) {
            for (int i = 0; i < count; i++) {
                String name = String.format("C%04d", i);
                jar.putNextEntry(new JarEntry("org/example/biglib/" + name + ".class"));
                jar.write(stamp(template, name));
                jar.closeEntry();
            }
        }
        Files.writeString(nfDir.resolve("unix_args.txt"),
                "-p libraries/org/example/biglib/1.0/biglib-1.0.jar\n",
                StandardCharsets.UTF_8);
    }

    /** Replaces every ASCII occurrence of {@code C0000} with {@code target} (same length, so constant pool stays valid). */
    private static byte[] stamp(byte[] template, String target) {
        byte[] out = template.clone();
        byte[] rep = target.getBytes(StandardCharsets.US_ASCII);
        for (int i = 0; i <= out.length - 5; i++) {
            if (out[i] == 'C' && out[i + 1] == '0' && out[i + 2] == '0' && out[i + 3] == '0' && out[i + 4] == '0') {
                System.arraycopy(rep, 0, out, i, 5);
            }
        }
        return out;
    }

    private static void compile(Path outDir, List<Path> cp, Path src) throws IOException {
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        List<String> args = new java.util.ArrayList<>(List.of("--release", "21", "-d", outDir.toString()));
        if (!cp.isEmpty()) {
            args.add("-cp");
            args.add(String.join(java.io.File.pathSeparator, cp.stream().map(Path::toString).toList()));
        }
        args.add(src.toString());
        if (javac.run(null, err, err, args.toArray(String[]::new)) != 0) {
            throw new IOException("javac failed: " + err.toString(StandardCharsets.UTF_8));
        }
    }
}
