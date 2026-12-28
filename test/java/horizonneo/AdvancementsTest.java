package horizonneo;

import java.util.Map;
import java.util.Set;

/** A mod's advancements as Horizon takes them (Advancements). */
public final class AdvancementsTest {
    private AdvancementsTest() {}

    private static int failed;

    public static void main(String[] args) throws Exception {
        String own = "{\"criteria\":{\"a\":{\"trigger\":\"mod:did\"},\"b\":{\"trigger\":\"minecraft:inventory_changed\",\"conditions\":{\"items\":[{\"items\":\"mod:thing\"}]}}},\"requirements\":[[\"a\"],[\"b\"]]}";
        Object kept = Json.parse(own);
        check("one of the mod's and of the game's is kept as it is", Advancements.written(kept) == kept);
        check("a trigger the mod fires itself is asked for twice, either doing", Json.write(Advancements.written(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"using_item\",\"conditions\":{\"item\":{\"items\":\"mod:thing\"}}},\"b\":{\"trigger\":\"mod:did\"}},\"requirements\":[[\"a\"],[\"b\"]]}"))),
                Json.write(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"using_item\",\"conditions\":{\"item\":{\"items\":\"mod:thing\"}}},\"a (horizon_port)\":{\"trigger\":\"horizon_port:using_item\",\"conditions\":{\"item\":{\"items\":\"mod:thing\"}}},\"b\":{\"trigger\":\"mod:did\"}},\"requirements\":[[\"a\",\"a (horizon_port)\"],[\"b\"]]}")));
        check("requirements left out ask for each", Json.write(Advancements.written(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"minecraft:summoned_entity\"},\"b\":{\"trigger\":\"mod:did\"}}}"))),
                Json.write(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"minecraft:summoned_entity\"},\"a (horizon_port)\":{\"trigger\":\"horizon_port:summoned_entity\"},\"b\":{\"trigger\":\"mod:did\"}},\"requirements\":[[\"a\",\"a (horizon_port)\"],[\"b\"]]}")));
        check("a tab's background is its texture's id", Json.write(Advancements.written(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"mod:did\"}},\"display\":{\"title\":\"t\",\"background\":\"mod:textures/block/steel.png\"}}"))),
                Json.write(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"mod:did\"}},\"display\":{\"title\":\"t\",\"background\":\"mod:block/steel\"}}")));
        check("a block entered is one of its blocks", Json.write(Advancements.written(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"minecraft:enter_block\",\"conditions\":{\"block\":\"mod:goo\"}}}}"))),
                Json.write(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"minecraft:enter_block\",\"conditions\":{\"blocks\":\"mod:goo\"}}}}")));
        check("what an entity must be is one condition", Json.write(Advancements.written(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"minecraft:summoned_entity\",\"conditions\":{\"entity\":[{\"condition\":\"minecraft:entity_properties\",\"entity\":\"this\",\"predicate\":{\"type\":\"mod:pet\"}}]}}},\"requirements\":[[\"a\"]]}"))),
                Json.write(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"minecraft:summoned_entity\",\"conditions\":{\"entity\":{\"type\":\"minecraft:entity_properties\",\"entity\":\"this\",\"predicate\":{\"minecraft:entity_type\":\"mod:pet\"}}}},\"a (horizon_port)\":{\"trigger\":\"horizon_port:summoned_entity\",\"conditions\":{\"entity\":[{\"condition\":\"minecraft:entity_properties\",\"entity\":\"this\",\"predicate\":{\"type\":\"mod:pet\"}}]}}},\"requirements\":[[\"a\",\"a (horizon_port)\"]]}")));
        check("one the game couldn't read isn't", Advancements.refused(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"minecraft:placed_block\",\"conditions\":{\"location\":[]}}}}"), Set.of("mod")) != null);
        check("one of the mod's is taken", Advancements.refused(kept, Set.of("mod")) == null);
        // What a player holds, as a predicate of the mod's own says: its Java tests it.
        String held = "{\"criteria\":{\"full\":{\"trigger\":\"minecraft:inventory_changed\",\"conditions\":{\"items\":[{\"predicates\":{\"mod:full\":{}}}]}}}}";
        check("a predicate of the mod's own is taken", Advancements.refused(Json.parse(held), Set.of("mod")) == null);
        check("its Java is asked", Json.write(Advancements.written(Json.parse(held))), Json.write(Json.parse(held.replace("minecraft:inventory", "horizon_port:inventory"))));
        check("another's isn't", Advancements.refused(Json.parse(held), Set.of("other")) != null);
        check("one beside an item isn't", Advancements.refused(Json.parse(held.replace("{\"predicates\"", "{\"items\":\"mod:thing\",\"predicates\"")), Set.of("mod")) != null);
        check("another mod's trigger isn't", String.valueOf(Advancements.refused(kept, Set.of("other"))), "advancements of mod:did, another mod's trigger");
        check("one under conditions isn't", Advancements.refused(Json.parse("{\"criteria\":{\"a\":{\"trigger\":\"mod:did\"}},\"neoforge:conditions\":[]}"), Set.of("mod")) != null);
        String game = "{\"criteria\":{\"a\":{\"trigger\":\"minecraft:tick\"}}}", under = "{\"parent\":\"%s\",\"criteria\":{\"a\":{\"trigger\":\"tick\"}}}";
        check("the package gives those with a trigger of the mod's, and those under them", String.valueOf(Advancements.given(Map.of("data/mod/advancement/root.json", own, "data/mod/advancement/on/one.json", under.formatted("mod:root"),
                "data/mod/advancement/two.json", under.formatted("mod:on/one"), "data/mod/advancement/other.json", game, "data/mod/advancement/three.json", under.formatted("mod:other"), "data/mod/advancement/four.json", under.formatted("story/root")))),
                "[data/mod/advancement/on/one.json, data/mod/advancement/root.json, data/mod/advancement/two.json]");
        check("by the name the hook takes", Advancements.key("data/mod/advancement/on/one.json"), "advancement/mod:on/one");
        if (failed > 0) throw new AssertionError(failed + " of the advancements' checks failed");
        System.out.println("AdvancementsTest: ok");
    }

    private static void check(String what, String got, String wanted) {
        check(what + ": " + got, got.equals(wanted));
    }

    private static void check(String what, boolean holds) {
        if (holds) return;
        failed++;
        System.out.println("FAILED " + what);
    }
}
