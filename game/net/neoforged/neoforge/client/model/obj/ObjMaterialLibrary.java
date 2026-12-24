package net.neoforged.neoforge.client.model.obj;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import org.joml.Vector4f;

/** The stand-in for NeoForge's ObjMaterialLibrary: an MTL file: each material's colour, texture and tint. */
public class ObjMaterialLibrary {
    public static final ObjMaterialLibrary EMPTY = new ObjMaterialLibrary();

    final Map<String, Material> materials = new HashMap<>();

    private ObjMaterialLibrary() {}

    /** Not NeoForge's, which reads from an ObjTokenizer: from the file's text. */
    static ObjMaterialLibrary horizonRead(String text) {
        ObjMaterialLibrary out = new ObjMaterialLibrary();
        Material now = null;
        for (String[] line : ObjModel.lines(text)) {
            switch (line[0]) {
                case "newmtl" -> {
                    now = new Material(ObjModel.rest(line));
                    out.materials.put(now.name, now);
                }
                case "Ka" -> now.ambientColor = color(line);
                case "map_Ka" -> now.ambientColorMap = line[line.length - 1];
                case "Kd" -> now.diffuseColor = color(line);
                case "forge_TintIndex", "neoforge_TintIndex" -> now.diffuseTintIndex = Integer.parseInt(line[1]);
                case "map_Kd" -> now.diffuseColorMap = line[line.length - 1];
                case "Ks" -> now.specularColor = color(line);
                case "Ns" -> now.specularHighlight = Float.parseFloat(line[1]);
                case "map_Ks" -> now.specularColorMap = line[line.length - 1];
                case "d" -> now.dissolve = Float.parseFloat(line[1]);
                case "Tr" -> now.transparency = Float.parseFloat(line[1]);
                default -> {}
            }
        }
        return out;
    }

    private static Vector4f color(String[] line) {
        return new Vector4f(Float.parseFloat(line[1]), Float.parseFloat(line[2]), Float.parseFloat(line[3]), line.length > 4 ? Float.parseFloat(line[4]) : 1.0F);
    }

    public Material getMaterial(String mat) {
        Material found = materials.get(mat);
        if (found == null) throw new NoSuchElementException("The material was not found in the library: " + mat);
        return found;
    }

    /** The stand-in for ObjMaterialLibrary.Material. */
    public static class Material {
        public final String name;
        public Vector4f ambientColor = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
        public String ambientColorMap;
        public Vector4f diffuseColor = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
        public String diffuseColorMap;
        public Vector4f specularColor = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
        public float specularHighlight = 0.0F;
        public String specularColorMap;
        public float dissolve = 1.0F;
        public float transparency = 0.0F;
        public int diffuseTintIndex = -1;

        public Material(String name) {
            this.name = name;
        }
    }
}
