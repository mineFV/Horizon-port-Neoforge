package horizonneo;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;

/** Unit tests for {@link OpenLibraries}: package allow/deny rules, version selection, stand-in replacement, licences, and determinism. */
final class OpenLibrariesTest {
    private OpenLibrariesTest() {}

    public static void main(String[] args) throws Exception {
        Checks c = new Checks("open libraries");

        // Package list and licences.
        c.same("fastutil licence", "Apache-2.0", OpenLibraries.packageLicence("it/unimi/dsi/fastutil/ints/IntArrayList"));
        c.same("joml licence", "MIT", OpenLibraries.packageLicence("org/joml/Matrix4f"));
        c.same("guava licence", "Apache-2.0", OpenLibraries.packageLicence("com/google/common/collect/ImmutableList"));
        c.same("gson licence", "Apache-2.0", OpenLibraries.packageLicence("com/google/gson/Gson"));
        c.same("thirdparty licence", "Apache-2.0", OpenLibraries.packageLicence("com/google/thirdparty/publicsuffix/PublicSuffixType"));
        c.same("commons licence", "Apache-2.0", OpenLibraries.packageLicence("org/apache/commons/lang3/StringUtils"));
        c.same("logging licence", "Apache-2.0", OpenLibraries.packageLicence("org/apache/logging/log4j/Logger"));
        c.same("brigadier licence", "MIT", OpenLibraries.packageLicence("com/mojang/brigadier/CommandDispatcher"));
        c.same("datafixers licence", "MIT", OpenLibraries.packageLicence("com/mojang/datafixers/util/Pair"));
        c.same("serialization licence", "MIT", OpenLibraries.packageLicence("com/mojang/serialization/Codec"));
        c.same("netty licence", "Apache-2.0", OpenLibraries.packageLicence("io/netty/buffer/ByteBuf"));
        c.same("asm licence", "BSD-3-Clause", OpenLibraries.packageLicence("org/objectweb/asm/ClassReader"));
        c.same("slf4j licence", "MIT", OpenLibraries.packageLicence("org/slf4j/Logger"));
        c.same("unlisted package isn't open", null, OpenLibraries.packageLicence("org/example/unknown/Foo"));

        // Forbidden packages: game, NeoForge, FML, never open even with the test system property.
        for (String bad : List.of("net/minecraft/world/Item", "com/mojang/blaze3d/systems/RenderSystem",
                "com/mojang/math/Axis", "com/mojang/authlib/GameProfile",
                "net/neoforged/neoforge/common/NeoForge", "cpw/mods/modlauncher/Launcher")) {
            c.yes("forbidden: " + bad, OpenLibraries.forbidden(bad));
            c.same("never open: " + bad, null, OpenLibraries.packageLicence(bad));
        }

        // System property for tests adds packages but cannot override forbidden ones.
        String prev = System.getProperty(OpenLibraries.EXTRA_PROPERTY);
        try {
            System.setProperty(OpenLibraries.EXTRA_PROPERTY, "org/example/extra/=BSD-2-Clause,net/minecraft/=MIT");
            c.same("extra package open", "BSD-2-Clause", OpenLibraries.packageLicence("org/example/extra/Thing"));
            c.same("forbidden stays forbidden with property", null, OpenLibraries.packageLicence("net/minecraft/server/MinecraftServer"));
        } finally {
            if (prev == null) System.clearProperty(OpenLibraries.EXTRA_PROPERTY);
            else System.setProperty(OpenLibraries.EXTRA_PROPERTY, prev);
        }

        // Licence file entry matcher.
        c.yes("LICENSE", OpenLibraries.licenceEntry("LICENSE"));
        c.yes("LICENSE.txt", OpenLibraries.licenceEntry("LICENSE.txt"));
        c.yes("license-apache.md", OpenLibraries.licenceEntry("license-apache.md"));
        c.yes("NOTICE", OpenLibraries.licenceEntry("NOTICE"));
        c.yes("META-INF/LICENSE.txt", OpenLibraries.licenceEntry("META-INF/LICENSE.txt"));
        c.yes("meta-inf/notice.md", OpenLibraries.licenceEntry("meta-inf/notice.md"));
        c.yes("not class", !OpenLibraries.licenceEntry("org/example/LICENSE.class"));
        c.yes("not nested subdir", !OpenLibraries.licenceEntry("META-INF/sub/LICENSE.txt"));
        c.yes("not traversal", !OpenLibraries.licenceEntry("../LICENSE"));

        // Version comparison for jarjar.
        c.yes("1.2.10 > 1.2.9", OpenLibraries.compareVersion("1.2.10", "1.2.9") > 0);
        c.yes("1.2.0 > 1.2.0-beta.1", OpenLibraries.compareVersion("1.2.0", "1.2.0-beta.1") > 0);
        c.yes("1.2 == 1.2.0", OpenLibraries.compareVersion("1.2", "1.2.0") == 0);
        c.yes("2.0 > 1.9.9", OpenLibraries.compareVersion("2.0", "1.9.9") > 0);
        c.yes("1.0-rc.2 > 1.0-beta.9", OpenLibraries.compareVersion("1.0-rc.2", "1.0-beta.9") > 0);

        Path work = Files.createTempDirectory("horizonneo-openlib-test-");
        try {
            // Nested carried jars + version conflict + forbidden class inside carried jar + services in carried jar.
            byte[] v1Class = compileOne(work.resolve("v1"), "org/example/nest/Ver.java",
                    "package org.example.nest; public class Ver { public static String v() { return \"1.0\"; } }");
            byte[] v2Class = compileOne(work.resolve("v2"), "org/example/nest/Ver.java",
                    "package org.example.nest; public class Ver { public static String v() { return \"2.0\"; } }");
            byte[] forbiddenClass = compileOne(work.resolve("forb"), "net/minecraft/Sneaky.java",
                    "package net.minecraft; public class Sneaky { public static int x() { return 1; } }");
            byte[] midClass = compileOne(work.resolve("mid"), "org/example/mid/Mid.java",
                    "package org.example.mid; public class Mid { public static int m() { return 7; } }");

            byte[] nestedV1 = jarBytes(Map.of("org/example/nest/Ver.class", v1Class, "LICENSE", "MIT-v1".getBytes(StandardCharsets.UTF_8)));
            byte[] nestedV2 = jarBytes(Map.of("org/example/nest/Ver.class", v2Class, "META-INF/LICENSE.txt", "MIT-v2".getBytes(StandardCharsets.UTF_8)));
            String midMeta = "{\"jars\":[{\"identifier\":{\"group\":\"org.example\",\"artifact\":\"nest\"},\"version\":{\"artifactVersion\":\"2.0\"},\"path\":\"META-INF/jarjar/nest-2.0.jar\"}]}";
            byte[] midJar = jarBytes(Map.of(
                    "org/example/mid/Mid.class", midClass,
                    "net/minecraft/Sneaky.class", forbiddenClass,
                    "META-INF/services/org.example.mid.Svc", "org.example.mid.Impl\n".getBytes(StandardCharsets.UTF_8),
                    "META-INF/jarjar/metadata.json", midMeta.getBytes(StandardCharsets.UTF_8),
                    "META-INF/jarjar/nest-2.0.jar", nestedV2));

            String modMeta = "{\"jars\":["
                    + "{\"identifier\":{\"group\":\"org.example\",\"artifact\":\"mid\"},\"version\":{\"artifactVersion\":\"1.0\"},\"path\":\"META-INF/jarjar/mid-1.0.jar\"},"
                    + "{\"identifier\":{\"group\":\"org.example\",\"artifact\":\"nest\"},\"version\":{\"artifactVersion\":\"1.0\"},\"path\":\"META-INF/jarjar/nest-1.0.jar\"}"
                    + "]}";
            Path modJarPath = work.resolve("mod.jar");
            Files.write(modJarPath, jarBytes(Map.of(
                    "META-INF/neoforge.mods.toml", "modLoader=\"javafml\"\nloaderVersion=\"[4,)\"\nlicense=\"MIT\"\n[[mods]]\nmodId=\"t\"\nversion=\"1.0\"\n".getBytes(StandardCharsets.UTF_8),
                    "META-INF/jarjar/metadata.json", modMeta.getBytes(StandardCharsets.UTF_8),
                    "META-INF/jarjar/mid-1.0.jar", midJar,
                    "META-INF/jarjar/nest-1.0.jar", nestedV1)));

            ModJar modJar = ModJar.open(modJarPath);
            try (OpenLibraries.Index index = OpenLibraries.Index.open(modJar, List.of())) {
                c.yes("mid class is open", index.hasOpen("org/example/mid/Mid"));
                c.yes("nested class is open", index.hasOpen("org/example/nest/Ver"));
                c.same("highest version jar won", "nest-2.0.jar", index.jarOf("org/example/nest/Ver"));
                c.yes("forbidden class in carried jar is never open", !index.hasOpen("net/minecraft/Sneaky"));
                c.same("carried jar service read", List.of("org/example/mid/Impl"), index.services().get("org/example/mid/Svc"));
                // Verify v2 bytecode actually loaded (constant pool string "2.0").
                ClassData ver = index.openClass("org/example/nest/Ver");
                c.yes("nested v2 parsed", ver != null);
                boolean has20 = ver.methods.stream().flatMap(m -> m.code().stream()).anyMatch(op -> "2.0".equals(op.value()));
                c.yes("nested v2 body used", has20);
            }

            // Stand-in left out by Library.checkStandIns is replaced by the open library's own class.
            byte[] realReplaced = compileOne(work.resolve("real"), "org/joml/ReplacedThing.java",
                    "package org.joml; public class ReplacedThing implements java.io.Serializable { public int val() { return 42; } }");
            byte[] badStandIn = compileOne(work.resolve("bad"), "org/joml/ReplacedThing.java",
                    "package org.joml; public class ReplacedThing { public int val() { return 1; } }");
            byte[] callerClass = compileOne(work.resolve("caller"), "com/example/Caller.java",
                    "package com.example; public class Caller { public static int run() { return new org.joml.ReplacedThing().val(); } }",
                    work.resolve("real"));
            Path jomlJar = work.resolve("fake-joml.jar");
            Files.write(jomlJar, jarBytes(Map.of("org/joml/ReplacedThing.class", realReplaced, "LICENSE", "MIT".getBytes(StandardCharsets.UTF_8))));
            try (OpenLibraries.Index index = OpenLibraries.Index.open(null, List.of(jomlJar))) {
                Map<String, ClassData> model = new TreeMap<>(Library.classes());
                model.put("org/joml/ReplacedThing", ClassData.parse(badStandIn));
                Map<String, String> leftOut = Library.checkStandIns(model, index.outside());
                c.yes("mismatched stand-in left out", leftOut.containsKey("org/joml/ReplacedThing"));
                model.keySet().removeAll(leftOut.keySet());
                Map<String, ClassData> jarClasses = Map.of("com/example/Caller", ClassData.parse(callerClass));
                JarRust.Result r = JarRust.translate(jarClasses, model, index.outside(), index, Map.of(), Set.of(), List.of(), false, false, List.of());
                c.same("caller translated using open library replacement", 2, r.translated().size());
                c.same("one library reported", 1, r.libraries().size());
                c.same("jar name in report", "fake-joml.jar", r.libraries().get(0).jar());
                c.same("licence in report", "MIT", r.libraries().get(0).licence());
                c.yes("report has section", JarRust.report(r).contains("## Libraries translated with it"));
                // Copy licences check.
                Path licDir = work.resolve("licenses");
                index.copyLicences(r.libraries(), licDir);
                c.yes("licence copied", Files.isRegularFile(licDir.resolve("fake-joml.jar/LICENSE")));
            }

            // Mod using NO open libraries produces byte-for-byte identical output with or without open libraries on classpath.
            byte[] plainClass = compileOne(work.resolve("plain"), "com/example/Plain.java",
                    "package com.example; public class Plain { public static int add(int a, int b) { return a + b; } }");
            Map<String, ClassData> plainJar = Map.of("com/example/Plain", ClassData.parse(plainClass));
            JarRust.Result without = JarRust.translate(plainJar, Library.classes(), Map.of(), OpenLibraries.Index.EMPTY, Map.of(), Set.of(), List.of(), false, false, List.of());
            try (OpenLibraries.Index index = OpenLibraries.Index.open(null, List.of(jomlJar))) {
                JarRust.Result with = JarRust.translate(plainJar, Library.classes(), index.outside(), index, Map.of(), Set.of(), List.of(), false, false, List.of());
                c.same("byte-for-byte identical when no open library is reached", without.rust(), with.rust());
                c.same("no libraries reported when none reached", 0, with.libraries().size());
            }

            // SdkPack.writeLibraries / libraries / readme.
            Path sdkDir = work.resolve("sdk");
            Files.createDirectories(sdkDir);
            SdkPack.writeLibraries(sdkDir, List.of(new OpenLibraries.Translated("openlib.jar", "MIT", 3, 10, 0, Map.of())));
            List<OpenLibraries.Summary> readLibs = SdkPack.libraries(sdkDir.resolve(SdkPack.LIBRARIES));
            c.same("libraries.json round trip", List.of(new OpenLibraries.Summary("openlib.jar", "MIT")), readLibs);
            String readme = SdkPack.readme("m", new SdkPack.Filtered(Map.of(), Map.of(), List.of(), Map.of(), Map.of(), List.of(), Map.of()),
                    List.of(), List.of(), new SdkPack.Kept(List.of(), Map.of(), Map.of()),
                    new ServerTags.Carried(Map.of(), 0, List.of(), List.of(), Map.of(), null), readLibs);
            c.yes("readme names library and licence", readme.contains("`openlib.jar` (MIT)"));
        } finally {
            Port.delete(work);
        }
        System.exit(c.done());
    }

    private static byte[] compileOne(Path dir, String relJava, String source, Path... extraCp) throws IOException {
        Path src = dir.resolve(relJava);
        Files.createDirectories(src.getParent());
        Files.writeString(src, source, StandardCharsets.UTF_8);
        JavaCompiler javac = ToolProvider.getSystemJavaCompiler();
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        List<String> args = new java.util.ArrayList<>(List.of("--release", "21", "-d", dir.toString()));
        if (extraCp.length > 0) {
            args.add("-cp");
            args.add(String.join(java.io.File.pathSeparator, java.util.Arrays.stream(extraCp).map(Path::toString).toList()));
        }
        args.add(src.toString());
        int exit = javac.run(null, err, err, args.toArray(String[]::new));
        if (exit != 0) throw new IOException("javac failed: " + err.toString(StandardCharsets.UTF_8));
        return Files.readAllBytes(dir.resolve(relJava.replace(".java", ".class")));
    }

    private static byte[] jarBytes(Map<String, byte[]> entries) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (JarOutputStream jar = new JarOutputStream(out)) {
            for (Map.Entry<String, byte[]> e : new TreeMap<>(entries).entrySet()) {
                jar.putNextEntry(new JarEntry(e.getKey()));
                jar.write(e.getValue());
                jar.closeEntry();
            }
        }
        return out.toByteArray();
    }
}
