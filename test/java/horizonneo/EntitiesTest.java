package horizonneo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The mod's own entity types (Entities): from the machines file to the bundle, then what the package declares and lists of them. */
final class EntitiesTest {
    public static void main(String[] args) throws Exception {
        Checks c = new Checks("entities");
        Path folder = Files.createTempDirectory("entities");
        try {
            Path file = folder.resolve(Entities.FILE);
            Entities.write(folder, Json.object(Json.parse("{\"blocks\": {}}")));
            c.yes("nothing of a machines file that has none", !Files.exists(file) && Entities.read(file, Set.of("m")).isEmpty());
            Entities.write(folder, Json.object(Json.parse("""
                    {"entity_types": {
                      "m:helper": {"living": true, "width": 0.6, "height": 0.65, "eyes": 0.5525, "saved": true, "summoned": false, "fire_immune": true, "tracking_range": 5, "update_interval": 3,
                        "attributes": {"minecraft:generic.max_health": 1.0, "minecraft:generic.attack_damage": 2.0, "neoforge:swim_speed": 1.0}, "sounds": {"hurt": "m:ouch", "unread": "why"}},
                      "m:deep/spark": {"living": false, "width": 0.5, "height": 0.5, "eyes": 0.13, "saved": false, "summoned": true, "fire_immune": false, "tracking_range": 4, "update_interval": 20},
                      "other:one": {"living": false}}}""")));
            List<Entities.Kind> kinds = Entities.read(file, Set.of("m"));
            c.same("those of the package's namespaces, by their ids", List.of("m:deep/spark", "m:helper"), kinds.stream().map(Entities.Kind::id).toList());
            Entities.Kind spark = kinds.get(0), helper = kinds.get(1);
            c.same("what one is", List.of(true, 0.6, 0.65, 0.5525, true, false, true, 5, 3),
                    List.of(helper.living(), helper.width(), helper.height(), helper.eyes(), helper.saved(), helper.summoned(), helper.fireproof(), helper.range(), helper.interval()));
            c.same("its sounds, those that were read", Map.of("hurt", "m:ouch"), helper.sounds());
            c.same("where the content declares it", "data/m/horizon/entity_type/deep/spark.json", Entities.file(spark));
            Map<String, Object> declared = Json.object(Json.parse(Entities.text(helper)));
            c.same("a mob whose behaviour is all goals", Entities.TEMPLATE, declared.get("template"));
            c.same("with its attributes that mob has, by Horizon's names", Map.of("minecraft:max_health", 1.0), declared.get("attributes"));
            c.same("an attribute the mob hasn't", List.of("null", "max_health"), List.of(String.valueOf(Entities.attribute("neoforge:swim_speed")), Entities.attribute("minecraft:generic.max_health")));
            c.same("none: no attributes said", Map.of("template", Entities.TEMPLATE), Json.parse(Entities.text(spark)));
            String table = Entities.table(kinds);
            c.yes("each in types.rs", table.contains("    (\"m:deep/spark\", false, [0.5, 0.5, 0.13], false, true, false, 4, 20),\n    (\"m:helper\", true, [0.6, 0.65, 0.5525], true, false, true, 5, 3),\n];"));
            c.yes("the sounds of those that live alone", table.contains("ENTITY_SOUNDS: &[(&str, [&str; 3])] = &[\n    (\"m:helper\", [\"\", \"m:ouch\", \"\"]),\n];"));
            String lib = SdkRust.lib("m", "M", "1"), entities = EntitiesRust.text("m");
            c.yes("declared, ticked, sized and let go by the package", lib.contains("registrar.declare_general_entity(path") && lib.contains("fn entity_tick_pre(") && lib.contains("fn entity_size(")
                    && lib.contains("bridge::entity_left(event.entity)"));
            c.yes("what its Java saves of one kept with it, under the mod's name", entities.contains("pub static OWN_SAVED") && entities.contains("namespace: \"m\"") && lib.contains("entities::OWN_SAVED.set("));
            for (String asked : List.of("addown", "moveown", "ownsaved", "nogoals", "navmalus", "navfloat", "navto", "navdone", "navstop", "lookat", "jump", "floats", "climbing", "sees")) {
                c.yes("what it asks of its body is answered: " + asked, entities.contains("(\"" + asked + "\", ["));
            }
            c.yes("the world's level.dat read by a module of its own", lib.contains("mod leveldat;") && SdkRust.levelDat().contains("pub fn hardcore("));
        } finally {
            Port.delete(folder);
        }
        System.exit(c.done());
    }
}
