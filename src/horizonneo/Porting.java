package horizonneo;

import horizonneo.Analysis.MixinClass;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** What a bundle says of itself in its PORTING.md (what is in it, what is left out, how the package is made of it), and `port` on the terminal. */
final class Porting {
    private Porting() {}

    static final String FILE = "PORTING.md";

    /** PORTING.md. unsent: the events the mod listens to that nothing here sends (Report). */
    static String text(ModJar jar, NeoForgeFrontend frontend, Analysis analysis, Port.Outcome o, List<String> unsent) {
        ModInfo info = frontend.info();
        Content.Result content = o.content();
        boolean code = o.machines() != null && o.machines().bridgeProblem() == null;
        StringBuilder b = new StringBuilder();
        b.append("# ").append(info.name()).append(' ').append(info.version()).append(" for Horizon\n\n");
        b.append("Written by horizon-port-neoforge from `").append(jar.name()).append("`, a NeoForge mod. Nothing was decompiled, and nothing of the mod was compiled or run. ")
                .append(licence(frontend.toml())).append(".\n\n");

        b.append("| Here | |\n|---|---|\n");
        if (code) b.append("| `").append(Machines.SDK_FOLDER).append("/` | The mod's Java translated to Rust (`").append(Machines.JAVA).append("`), Horizon's side of the bridge to it (`bridge.rs`), and what the package declares of the mod |\n");
        if (content.packed()) b.append("| `").append(content.folder()).append("/`, `").append(content.file()).append("` | Its data and assets, as a content mod of Horizon's |\n");
        else if (content.folder() != null) b.append("| `").append(content.folder()).append("/` | Its data and assets, not packed |\n");
        if (!content.leftOut().isEmpty()) b.append("| `").append(Content.LEFT_OUT).append("/` | The files of its data that a content mod can't hold |\n");
        if (o.java() != null && !o.java().libraries().isEmpty()) b.append("| `licenses/` | Licence and notice files of the open libraries translated with the mod |\n");
        b.append("| `report/` | `report.md`: what the mod does, and what became of each part").append(o.java() == null ? "" : "; `translation.md`: each of its methods; `machines.md`: each of its blocks with a block entity").append(" |\n");

        b.append("\n## What is left out\n\n");
        List<String> left = left(analysis, o, unsent);
        if (left.isEmpty()) b.append("Nothing that is known here.");
        for (String l : left) b.append("- ").append(l).append('\n');
        if (code && content.packed()) {
            b.append(left.isEmpty() ? "" : "\n").append(left.isEmpty() ? " " : "").append("`pack` says what else the package leaves out, in its README.md.\n");
        } else if (left.isEmpty()) {
            b.append('\n');
        }

        b.append("\n## The package\n\n");
        if (code && content.packed()) {
            b.append("Made for one build of Horizon, whose SDK the launcher keeps in its folder (`native/sdk/<commit>/`):\n\n```bash\njava -jar horizon-port-neoforge.jar pack <this folder> --sdk <the SDK's folder>\n")
                    .append("horizon-launcher native-build <this folder>/").append(Machines.SDK_FOLDER).append("/<mod id> --instance <name> --trust-native-code\n```\n\n")
                    .append("The second line builds it into the game. Native code isn't sandboxed: read it first.\n");
        } else {
            b.append("`pack` can't make it yet: it takes the mod's code (`").append(Machines.SDK_FOLDER).append("/`) and its content, packed (`").append(Content.FOLDER).append("/`).\n");
        }

        b.append("\n## Its content\n\n");
        for (String line : Content.words(content)) b.append(line).append('\n');
        if (o.machines() != null) {
            b.append("\n## Its machines\n\n");
            for (String line : Machines.words(o.machines())) b.append(line).append('\n');
        }
        return b.toString();
    }

    /** `port`'s lines on what it made, for the terminal. */
    static List<String> summary(NeoForgeFrontend frontend, Port.Options o, Port.Outcome made) {
        List<String> out = new ArrayList<>();
        JarRust.Result java = made.java();
        if (java == null) {
            out.add("Java: not translated (" + (o.facts() == null ? "no --facts" : "no " + Dump.machinesFile(o.facts()).getFileName() + " beside the facts: dump writes it") + ")");
        } else {
            out.add("Java: " + java.translated().size() + " of " + java.methods() + " methods translated to Rust" + (refusing(java) == 0 ? "" : "; " + refusing(java) + " instructions of theirs refuse when run")
                    + " (report/translation.md)");
            Machines.Made m = made.machines();
            out.add("Machines: " + m.blocks() + (m.blocks() == 1 ? " block" : " blocks") + " with a block entity; " + (m.bridgeProblem() != null ? "no code for the package: " + m.bridgeProblem()
                    : m.ticked().size() + (m.ticked().size() == 1 ? " type" : " types") + " ticked by the mod's own Java") + " (report/machines.md)");
        }
        Content.Result content = made.content();
        out.add("Content: " + switch (content.state()) {
            case "packed" -> content.file() + " (" + content.files() + (content.files() == 1 ? " file" : " files") + "), " + content.why();
            case "todo" -> content.why() + " (" + content.folder() + "/)";
            case "none" -> "no content mod, " + content.why();
            default -> "no content mod: " + content.why();
        });
        out.add(licence(frontend.toml()));
        return out;
    }

    /** The mod's licence, as it declares it: what one who shares the port has to respect. */
    private static String licence(ModsToml toml) {
        return toml.declaredLicense() == null ? "The mod declares no licence: ask its authors before you share what comes of it"
                : "The mod's licence (" + toml.declaredLicense().replaceAll("\\s+", " ") + ") is yours to respect if you share what comes of it";
    }

    private static int refusing(JarRust.Result java) {
        return java.at().values().stream().mapToInt(Map::size).sum();
    }

    /** What of the mod isn't in the bundle, or does nothing there. */
    private static List<String> left(Analysis analysis, Port.Outcome o, List<String> unsent) {
        List<String> left = new ArrayList<>();
        JarRust.Result java = o.java();
        if (java == null) {
            left.add("**The mod's code**: translating it takes what `dump` reads of the mod in NeoForge (`port --facts`, its machines file beside it).");
        } else {
            if (o.machines().bridgeProblem() != null) left.add("**The mod's code**, translated but not written: " + o.machines().bridgeProblem() + ".");
            int missing = java.methods() - java.translated().size();
            if (missing > 0) left.add(missing + " of its " + java.methods() + " methods " + (missing == 1 ? "isn't" : "aren't") + " translated (`report/translation.md` says why).");
            if (refusing(java) > 0) {
                left.add(refusing(java) + (refusing(java) == 1 ? " instruction of its methods refuses if it runs" : " instructions of its methods refuse if they run")
                        + ": the translation can't do what " + (refusing(java) == 1 ? "it does" : "they do") + " (`report/translation.md` says which).");
            }
        }
        if (!unsent.isEmpty()) {
            left.add("Nothing here sends " + (unsent.size() == 1 ? "an event" : unsent.size() + " events") + " the mod listens to yet: " + String.join(", ", unsent.stream().map(e -> "`" + e + "`").toList()) + ".");
        }
        List<String> mixins = analysis.mixins().stream().filter(m -> m.config() != null).map(MixinClass::className).map(ClassData::simple).toList();
        if (!mixins.isEmpty()) {
            left.add((mixins.size() == 1 ? "Its Mixin" : "Its " + mixins.size() + " Mixins") + " into the game's own code, which Horizon doesn't have: " + String.join(", ", mixins.stream().map(m -> "`" + m + "`").toList()) + ".");
        }
        Content.Result content = o.content();
        if (content.state().equals("todo")) left.add("The content isn't packed: `" + content.folder() + "/` has declarations to check first.");
        else if (!content.packed() && !content.state().equals("none")) left.add("The content: " + content.why() + ".");
        return left;
    }
}
