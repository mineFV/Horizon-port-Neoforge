package horizonneo;

import java.util.List;

/** What a mod's jar says about itself, as NeoForge reads it (NeoForgeFrontend). warnings: what was odd in it, in sentences without their full stop. */
record ModInfo(String id, String name, String version, String description, List<String> mixinConfigs, List<String> warnings) {
    ModInfo {
        mixinConfigs = List.copyOf(mixinConfigs);
        warnings = List.copyOf(warnings);
    }
}
