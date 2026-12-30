package horizonneo;

import java.util.List;

/**
 * What a mod's jar says about itself, as NeoForge reads it (NeoForgeFrontend): its first mod's. mods: each one in it, that one too, in the order NeoForge loads them. warnings: what was odd in it, in
 * sentences without their full stop.
 */
record ModInfo(String id, String name, String version, String description, List<Loaded> mods, List<String> mixinConfigs, List<String> warnings) {
    /** One of the jar's mods. */
    record Loaded(String id, String name, String version) {}

    ModInfo {
        mods = List.copyOf(mods);
        mixinConfigs = List.copyOf(mixinConfigs);
        warnings = List.copyOf(warnings);
    }
}
