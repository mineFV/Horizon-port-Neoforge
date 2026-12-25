package horizonneo;

import java.util.List;
import java.util.Map;

/** An OBJ's faces as a plain model's elements (Obj): the pictures' corners where the game puts an element's, the colour its materials say. */
final class ObjTest {
    private static int failed;

    public static void main(String[] args) {
        String library = "newmtl pane\nforge_TintIndex 1\nmap_Kd #glass\nnewmtl plain\nmap_Kd m:block/x\nnewmtl bare\nKd 1 1 1\n";
        String obj = """
                o northWALL
                v 0.75 0.25 0.25
                v 0.75 0.0 0.25
                v 0.25 0.0 0.25
                v 0.25 0.25 0.25
                v 0.6 0.3 0.3
                vt 0.0 0.75
                vt 0.0 0.25
                vt 1.0 0.25
                vt 1.0 0.75
                usemtl pane
                f 1/1/1 2/2/1 3/3/1 4/4/1
                f 1/2/1 2/3/1 3/4/1 4/1/1
                o other
                usemtl plain
                f 4/4/1 3/3/1 2/2/1 1/1/1
                f 1/1/1 2/2/1 3/3/1 5/4/1
                f 1/1/1 2/2/1 3/3/1
                usemtl bare
                f 1/1/1 2/2/1 3/3/1 4/4/1
                """;
        Obj.Elements all = Obj.elements(obj, library, true);
        same("its objects", List.of("northWALL", "other"), List.copyOf(all.of().keySet()));
        same("a pane, its picture's top left at its own", "{from=[4, 0, 4], to=[12, 4, 4], faces={north={uv=[0, 4, 16, 12], texture=#glass, tintindex=1}}}", all.of().get("northWALL").get(0).toString());
        same("the same turned", "{from=[4, 0, 4], to=[12, 4, 4], faces={north={uv=[0, 4, 16, 12], texture=#glass, rotation=90, tintindex=1}}}", all.of().get("northWALL").get(1).toString());
        same("seen from behind, of a material with no colour", List.of("{from=[4, 0, 4], to=[12, 4, 4], faces={south={uv=[16, 4, 0, 12], texture=m:block/x}}}"),
                all.of().get("other").stream().map(Object::toString).toList());
        same("slanted, of three corners, with no picture: left out", 3, all.left());
        same("nothing of nothing", Map.of(), Obj.elements("", "", false).of());
        System.exit(failed > 0 ? 1 : 0);
    }

    private static void same(String what, Object wanted, Object found) {
        boolean ok = wanted.equals(found);
        System.out.println((ok ? "  ok: " : "  FAIL: ") + what + (ok ? "" : ": wanted " + wanted + ", found " + found));
        if (!ok) failed++;
    }
}
