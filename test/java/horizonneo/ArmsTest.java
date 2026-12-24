package horizonneo;

import java.util.List;
import java.util.Map;

/** The transmitters' shape by their arms (Arms). */
public final class ArmsTest {
    private ArmsTest() {}

    private static int failed;

    public static void main(String[] args) throws Exception {
        check("sixty-four values, each once", Arms.values().stream().distinct().count() == 64 && Arms.values().get(0).equals("none") && Arms.values().get(63).equals("dunswe"));
        String cable = "{\"template\":\"minecraft:andesite\",\"state_properties\":{\"wet\":{\"type\":\"boolean\"}},\"default_state\":{\"wet\":\"false\"},\"shapes\":{\"default\":[[0.25,0.375,0.25,0.75,0.625,0.75]]}}";
        Map<String, Object> armed = Arms.armed(Json.object(Json.parse(cable)));
        Map<String, Object> shapes = Json.object(armed.get("shapes")), values = Json.object(shapes.get("values"));
        check("its shape goes by the arms", "horizon_arms".equals(shapes.get("property")) && values.size() == 64);
        check("none: the middle alone", String.valueOf(values.get("none")), "[[0.25, 0.375, 0.25, 0.75, 0.625, 0.75]]");
        check("one down and one east", String.valueOf(values.get("de")), "[[0.25, 0.375, 0.25, 0.75, 0.625, 0.75], [0.25, 0.0, 0.25, 0.75, 0.375, 0.75], [0.75, 0.375, 0.25, 1.0, 0.625, 0.75]]");
        check("one up and one north", String.valueOf(values.get("un")), "[[0.25, 0.375, 0.25, 0.75, 0.625, 0.75], [0.25, 0.625, 0.25, 0.75, 1.0, 0.75], [0.25, 0.375, 0.0, 0.75, 0.625, 0.25]]");
        check("its own property stays", Json.object(armed.get("state_properties")).keySet().equals(java.util.Set.of("wet", "horizon_arms")) && "none".equals(Json.object(armed.get("default_state")).get("horizon_arms")));
        check("one that reaches a face has none", Arms.armed(Json.object(Json.parse(cable.replace("0.25,0.375,0.25,", "0.0,0.375,0.25,")))) == null);
        check("nor one of two boxes", Arms.armed(Json.object(Json.parse(cable.replace("]]", "],[0.4,0.4,0.4,0.5,0.5,0.5]]")))) == null);
        check("one with no file is said", Arms.files(List.of("mod:gone"), Map.of(), Map.of(), new java.util.ArrayList<>()).isEmpty());
        if (failed > 0) throw new AssertionError(failed + " of the arms' checks failed");
        System.out.println("ArmsTest: ok");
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
