package net.neoforged.neoforge.client.model.obj;

import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.IModelBuilder;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.SimpleUnbakedGeometry;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * The stand-in for NeoForge's ObjModel: an OBJ file: its objects and their groups, each shown or not by its name, their faces of three or
 * four corners. After Horizon's obj.rs (MIT); what a face becomes asked of NeoForge's own (ModelProbe), on made-up files and a mod's.
 */
public class ObjModel extends SimpleUnbakedGeometry<ObjModel> {
    private static final Vector4f COLOR_WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);

    /** Its objects by name, in the order the names came: more than one may have a name. */
    private final Map<String, List<HorizonObj.Part>> parts = new LinkedHashMap<>();
    private final Set<String> rootComponentNames = Collections.unmodifiableSet(parts.keySet());
    private Set<String> allComponentNames;
    private final List<Vector3f> positions = new ArrayList<>();
    private final List<float[]> texCoords = new ArrayList<>();
    private final List<Vector3f> normals = new ArrayList<>();
    private final List<Vector4f> colors = new ArrayList<>();

    public final boolean automaticCulling;
    public final boolean shadeQuads;
    public final boolean flipV;
    public final boolean emissiveAmbient;
    public final String mtlOverride;
    public final ResourceLocation modelLocation;

    private ObjModel(ModelSettings settings) {
        this.modelLocation = settings.modelLocation;
        this.automaticCulling = settings.automaticCulling;
        this.shadeQuads = settings.shadeQuads;
        this.flipV = settings.flipV;
        this.emissiveAmbient = settings.emissiveAmbient;
        this.mtlOverride = settings.mtlOverride;
    }

    /** A file's lines in words, those that say something. */
    static List<String[]> lines(String text) {
        List<String[]> out = new ArrayList<>();
        StringBuilder held = new StringBuilder();
        for (String line : text.split("\n", -1)) {
            if (line.endsWith("\r")) line = line.substring(0, line.length() - 1);
            int comment = line.indexOf('#');
            // A material's texture may be "#name": a comment starts a line.
            if (comment >= 0 && line.substring(0, comment).trim().isEmpty()) continue;
            if (line.endsWith("\\")) {
                held.append(line, 0, line.length() - 1);
                continue;
            }
            String whole = held.append(line).toString().trim();
            held.setLength(0);
            if (!whole.isEmpty()) out.add(words(whole));
        }
        return out;
    }

    private static String[] words(String line) {
        List<String> out = new ArrayList<>();
        StringBuilder word = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c != ' ' && c != '\t') {
                word.append(c);
            } else if (word.length() > 0) {
                out.add(word.toString());
                word.setLength(0);
            }
        }
        if (word.length() > 0) out.add(word.toString());
        return out.toArray(new String[0]);
    }

    /** What follows a line's first word. */
    static String rest(String[] line) {
        return String.join(" ", java.util.Arrays.asList(line).subList(1, line.length));
    }

    /** Not NeoForge's `parse`, which reads from an ObjTokenizer: from the file's text. */
    static ObjModel horizonRead(String text, ModelSettings settings) {
        ObjModel model = new ObjModel(settings);
        try {
            model.read(text);
        } catch (RuntimeException e) {
            throw new RuntimeException("Could not read OBJ model", e);
        }
        return model;
    }

    private ResourceLocation beside(String name) {
        if (name.contains(":")) return ResourceLocation.parse(name);
        String path = modelLocation.getPath();
        int last = path.lastIndexOf('/');
        return ResourceLocation.fromNamespaceAndPath(modelLocation.getNamespace(), last < 0 ? name : path.substring(0, last + 1) + name);
    }

    private void read(String text) {
        ObjMaterialLibrary library = mtlOverride == null ? ObjMaterialLibrary.EMPTY : ObjLoader.INSTANCE.library(beside(mtlOverride));
        ObjMaterialLibrary.Material material = null;
        String smoothing = null;
        HorizonObj.Part object = null, group = null;
        HorizonObj.Mesh mesh = null;
        boolean analyzed = false;
        for (String[] line : lines(text)) {
            switch (line[0]) {
                case "mtllib" -> {
                    if (mtlOverride == null) library = ObjLoader.INSTANCE.library(beside(line[1]));
                }
                case "usemtl" -> {
                    ObjMaterialLibrary.Material next = library.getMaterial(rest(line));
                    // Faces before the first material have none, and aren't drawn.
                    if (material != next) {
                        material = next;
                        mesh = null;
                    }
                }
                case "v" -> {
                    positions.add(place(line));
                    if (line.length > 6) colors.add(new Vector4f(number(line, 4), number(line, 5), number(line, 6), line.length > 7 ? number(line, 7) : 1.0F));
                }
                case "vt" -> texCoords.add(new float[] {number(line, 1), line.length > 2 ? number(line, 2) : 0.0F});
                case "vn" -> normals.add(new Vector3f(number(line, 1), number(line, 2), number(line, 3)));
                case "f" -> {
                    if (mesh == null) {
                        mesh = new HorizonObj.Mesh(this, material, smoothing);
                        HorizonObj.Part to = object != null ? object : group;
                        if (to == null) {
                            object = new HorizonObj.Part(this, "");
                            put(parts, "", object);
                            to = object;
                        }
                        to.meshes.add(mesh);
                    }
                    int[][] corners = new int[line.length - 1][];
                    for (int i = 0; i < corners.length; i++) corners[i] = corner(line[i + 1]);
                    mesh.faces.add(corners);
                }
                case "s" -> {
                    String next = "off".equals(line[1]) ? null : line[1];
                    if (!java.util.Objects.equals(smoothing, next)) {
                        smoothing = next;
                        if (mesh != null && mesh.smoothing == null && mesh.faces.isEmpty()) mesh.smoothing = smoothing;
                        else mesh = null;
                    }
                }
                case "g" -> {
                    String name = line.length > 1 ? line[1] : "";
                    if (group != null && analyzed) {
                        object = new HorizonObj.Part(this, group.name + "/" + name);
                        put(group.parts, name, object);
                    } else {
                        group = new HorizonObj.Part(this, name);
                        put(parts, name, group);
                        object = null;
                    }
                    mesh = null;
                }
                case "o" -> {
                    String name = line.length > 1 ? line[1] : "";
                    if (analyzed || group == null) {
                        analyzed = true;
                        group = new HorizonObj.Part(this, name);
                        put(parts, name, group);
                        object = null;
                    } else {
                        object = new HorizonObj.Part(this, group.name + "/" + name);
                        put(group.parts, name, object);
                    }
                    mesh = null;
                }
                default -> {}
            }
        }
    }

    private static void put(Map<String, List<HorizonObj.Part>> to, String name, HorizonObj.Part part) {
        to.computeIfAbsent(name, n -> new ArrayList<>()).add(part);
    }

    private static float number(String[] line, int i) {
        return Float.parseFloat(line[i]);
    }

    private static Vector3f place(String[] line) {
        Vector3f v = new Vector3f(number(line, 1), line.length > 2 ? number(line, 2) : 0.0F, line.length > 3 ? number(line, 3) : 0.0F);
        if (line.length == 5) {
            float w = number(line, 4);
            v.set(v.x / w, v.y / w, v.z / w);
        }
        return v;
    }

    /** A corner's place, texture, normal and colour: their numbers from 0, -1 for one it hasn't. */
    private int[] corner(String text) {
        List<String> of = new ArrayList<>();
        int from = 0;
        for (int at = text.indexOf('/'); at >= 0; at = text.indexOf('/', from)) {
            of.add(text.substring(from, at));
            from = at + 1;
        }
        of.add(text.substring(from));
        int[] sizes = {positions.size(), texCoords.size(), normals.size(), colors.size()};
        int[] out = new int[Math.min(4, of.size())];
        for (int i = 0; i < out.length; i++) {
            String word = of.get(i);
            int n = word.isEmpty() ? 0 : Integer.parseInt(word);
            out[i] = n < 0 ? sizes[i] + n : n - 1;
        }
        return out;
    }

    @Override
    protected void addQuads(IGeometryBakingContext owner, IModelBuilder<?> modelBuilder, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelTransform) {
        for (List<HorizonObj.Part> named : parts.values()) {
            for (HorizonObj.Part part : named) if (owner.isComponentVisible(part.name, true)) part.addQuads(owner, modelBuilder, spriteGetter, modelTransform);
        }
    }

    public Set<String> getRootComponentNames() {
        return rootComponentNames;
    }

    @Override
    public Set<String> getConfigurableComponentNames() {
        if (allComponentNames == null) {
            Set<String> names = new HashSet<>();
            for (List<HorizonObj.Part> named : parts.values()) for (HorizonObj.Part part : named) part.names(names);
            allComponentNames = Collections.unmodifiableSet(names);
        }
        return allComponentNames;
    }

    HorizonObj.Drawn quad(int[][] corners, int tint, Vector4f diffuse, Vector4f ambient, TextureAtlasSprite texture, Transformation turn) {
        boolean flat = false;
        for (int[] c : corners) flat |= c.length < 3;
        Vector3f normal = new Vector3f();
        if (flat) {
            Vector3f a = positions.get(corners[0][0]), b = positions.get(corners[1][0]), c = positions.get(corners[2][0]);
            Vector3f ab = new Vector3f(b.x - a.x, b.y - a.y, b.z - a.z), ac = new Vector3f(c.x - a.x, c.y - a.y, c.z - a.z);
            ac.cross(ab);
            // Turned over: counter-clockwise faces the eye.
            normal = ab.cross(new Vector3f(c.x - a.x, c.y - a.y, c.z - a.z)).normalize();
        }
        QuadBakingVertexConsumer baker = new QuadBakingVertexConsumer();
        baker.setSprite(texture);
        baker.setTintIndex(tint);
        int light = 0;
        if (emissiveAmbient) {
            int own = (int) ((ambient.x() + ambient.y() + ambient.z()) * 15.0F / 3.0F);
            light = own << 4 | own << 20;
            baker.setShade(own == 0 && shadeQuads);
        } else {
            baker.setShade(shadeQuads);
        }
        boolean still = turn.isIdentity();
        Vector4f[] at = new Vector4f[4];
        Vector3f[] to = new Vector3f[4];
        for (int i = 0; i < 4; i++) {
            int[] c = corners[Math.min(i, corners.length - 1)];
            Vector3f p = positions.get(c[0]);
            Vector4f place = new Vector4f(p.x, p.y, p.z, 1.0F);
            float[] uv = c.length >= 2 && !texCoords.isEmpty() ? texCoords.get(c[1]) : new float[] {i == 0 || i == 1 ? 0.0F : 1.0F, i == 0 || i == 3 ? 0.0F : 1.0F};
            Vector3f n0 = !flat && !normals.isEmpty() ? normals.get(c[2]) : normal;
            Vector3f n = new Vector3f(n0);
            Vector4f color = c.length >= 4 && !colors.isEmpty() ? colors.get(c[3]) : COLOR_WHITE;
            if (!still) {
                turn.transformPosition(place);
                turn.transformNormal(n);
            }
            baker.addVertex(place.x(), place.y(), place.z());
            baker.setColor((int) (color.x() * diffuse.x() * 255.0F), (int) (color.y() * diffuse.y() * 255.0F), (int) (color.z() * diffuse.z() * 255.0F), (int) (color.w() * diffuse.w() * 255.0F));
            baker.setUv(texture.getU(uv[0]), texture.getV(flipV ? 1.0F - uv[1] : uv[1]));
            baker.setUv2(light & 0xFFFF, light >> 16 & 0xFFFF);
            baker.setNormal(n.x(), n.y(), n.z());
            if (i == 0) baker.setDirection(Direction.getNearest(n.x(), n.y(), n.z()));
            at[i] = place;
            to[i] = n;
        }
        return new HorizonObj.Drawn(baker.bakeQuad(), automaticCulling ? side(at, to) : null);
    }

    /** The side of the block all four corners are on, their normals out of it. */
    private static Direction side(Vector4f[] at, Vector3f[] to) {
        for (Direction d : Direction.values()) {
            int step = d.getStepX() + d.getStepY() + d.getStepZ();
            float plane = step > 0 ? 1.0F : 0.0F;
            boolean on = true;
            for (int i = 0; i < 4 && on; i++) {
                float v = d.getStepX() != 0 ? at[i].x() : d.getStepY() != 0 ? at[i].y() : at[i].z();
                on = net.minecraft.util.Mth.equal(v, plane) && to[i].x() * d.getStepX() + to[i].y() * d.getStepY() + to[i].z() * d.getStepZ() > 0.0F;
            }
            if (on) return d;
        }
        return null;
    }

    /** The stand-in for ObjModel.ModelSettings. */
    public record ModelSettings(ResourceLocation modelLocation, boolean automaticCulling, boolean shadeQuads, boolean flipV, boolean emissiveAmbient, String mtlOverride) {}
}
