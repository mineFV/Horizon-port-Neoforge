package horizonneo;

import java.util.ArrayList;
import java.util.List;

/** A mod's jar as NeoForge reads it, by its META-INF/neoforge.mods.toml, and what it says of itself. */
final class NeoForgeFrontend {
    private final ModsToml toml;

    private NeoForgeFrontend(ModsToml toml) {
        this.toml = toml;
    }

    static NeoForgeFrontend read(ModJar jar) throws ModsToml.Invalid {
        if (jar.modsToml() == null) throw new ModsToml.Invalid(jar.name() + " has no " + ModsToml.PATH);
        return new NeoForgeFrontend(ModsToml.read(jar.modsToml(), jar.jarVersion()));
    }

    /** The metadata file itself, with everything NeoForge-specific in it. */
    ModsToml toml() {
        return toml;
    }

    /** The jar's mod is its first [[mods]] entry; a jar that lists more says so in the warnings. */
    ModInfo info() {
        ModsToml.Mod mod = toml.mods().get(0);
        List<String> warnings = new ArrayList<>(toml.warnings());
        if (toml.mods().size() > 1) {
            warnings.add(ModsToml.PATH + " lists " + toml.mods().size() + " mods: only the first, `" + mod.modId() + "`, is converted");
        }
        if (toml.declaredLicense() == null && !toml.license().isBlank()) {
            warnings.add(ModsToml.PATH + ": `license` is a build placeholder nobody filled in (`" + toml.license().strip() + "`), so no licence is declared");
        }
        return new ModInfo(mod.modId(), mod.displayName(), mod.version(), mod.description(), toml.mixins().stream().map(ModsToml.MixinConfig::config).toList(), warnings);
    }
}
