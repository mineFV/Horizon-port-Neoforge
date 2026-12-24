package horizonneo.probe;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockElementRotation;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.texture.HorizonFiles;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.SimpleModelState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.BlockGeometryBakingContext;
import net.neoforged.neoforge.client.model.obj.ObjLoader;
import net.neoforged.neoforge.client.model.obj.ObjModel;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** Models: their files read, their faces made, corner by corner to the bit, and drawn: boxes, files with parents, OBJ files, each at random. */
public final class ModelProbe {
    private ModelProbe() {}

    private static final BlockModelRotation[] TURNS = BlockModelRotation.values();

    /** A face as it is kept: each corner's place, colour, texture, light and normal. */
    static String of(BakedQuad quad) {
        StringBuilder b = new StringBuilder();
        int[] v = quad.getVertices();
        for (int i = 0; i < v.length; i++) {
            if (i % 8 == 0) b.append('|');
            boolean number = i % 8 < 3 || i % 8 == 4 || i % 8 == 5;
            b.append(number ? DrawProbe.bits(Float.intBitsToFloat(v[i])) : Integer.toHexString(v[i])).append(' ');
        }
        return b.append(quad.getDirection()).append(quad.getTintIndex()).append(quad.isShade()).append(quad.hasAmbientOcclusion()).append(HorizonFiles.name(quad.getSprite())).toString();
    }

    static String of(BakedModel model) {
        StringBuilder b = new StringBuilder().append(model.useAmbientOcclusion()).append(model.isGui3d()).append(model.usesBlockLight()).append(model.isCustomRenderer()).append(HorizonFiles.name(model.getParticleIcon()));
        for (int i = -1; i < 6; i++) {
            Direction side = i < 0 ? null : Direction.values()[i];
            for (BakedQuad quad : model.getQuads(null, side, null, ModelData.EMPTY, null)) b.append("; ").append(side).append(' ').append(of(quad));
        }
        return b.toString();
    }

    static void ask(DrawProbe.Say say) {
        try {
            HorizonFiles.start();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
        for (int n = 0; n < 200; n++) {
            int seed = n;
            say.p("transformation " + n, () -> transformed(seed));
        }
        for (int n = 0; n < 400; n++) {
            int seed = n;
            say.p("box " + n, () -> box(seed));
        }
        for (int n = 0; n < 200; n++) {
            int seed = n;
            say.p("model file " + n, () -> file(seed));
        }
        for (int n = 0; n < 200; n++) {
            int seed = n;
            say.p("obj " + n, () -> obj(seed));
        }
        for (int n = 0; n < 100; n++) {
            int seed = n;
            say.p("face drawn " + n, () -> drawn(seed));
        }
    }

    private static float number(Random random) {
        return random.nextInt(3) == 0 ? random.nextInt(9) - 4 : random.nextFloat() * 6 - 3;
    }

    private static Transformation any(Random random) {
        return switch (random.nextInt(5)) {
            case 0 -> TURNS[random.nextInt(16)].getRotation();
            case 1 -> Transformation.identity();
            default -> new Transformation(random.nextBoolean() ? null : new Vector3f(number(random), number(random), number(random)),
                    random.nextBoolean() ? null : new Quaternionf().rotationXYZ(number(random), number(random), number(random)),
                    random.nextBoolean() ? null : new Vector3f(1 + random.nextFloat(), 1 + random.nextInt(2), 0.5F),
                    random.nextBoolean() ? null : new Quaternionf().rotationZYX(number(random), number(random), number(random)));
        };
    }

    private static Object transformed(int n) {
        Random random = new Random(3000 + n);
        Transformation a = any(random), b = any(random);
        Vector4f at = new Vector4f(number(random), number(random), number(random), 1);
        Vector3f normal = new Vector3f(0.6F, 0, -0.8F);
        a.transformPosition(at);
        a.transformNormal(normal);
        StringBuilder s = new StringBuilder(DrawProbe.of(a.getMatrix())).append("; ").append(DrawProbe.of(a.getNormalMatrix())).append("; ").append(DrawProbe.of(a.compose(b).getMatrix())).append("; ")
                .append(a.isIdentity()).append(a.equals(b)).append(a.equals(new Transformation(a.getMatrix()))).append("; ").append(DrawProbe.of(a.blockCenterToCorner().getMatrix())).append("; ")
                .append(DrawProbe.of(a.blockCornerToCenter().getMatrix())).append("; ").append(DrawProbe.of(a.applyOrigin(new Vector3f(1, 2, 0.5F)).getMatrix())).append("; ")
                .append(DrawProbe.bits(at.x())).append(DrawProbe.bits(at.y())).append(DrawProbe.bits(at.z())).append("; ").append(DrawProbe.of(normal));
        for (Direction side : Direction.values()) s.append(' ').append(a.rotateTransform(side));
        return s;
    }

    private static float sixteenth(Random random) {
        return random.nextInt(4) == 0 ? random.nextInt(481) / 10.0F - 16 : random.nextInt(17);
    }

    private static final float[] ANGLES = {0, 22.5F, -22.5F, 45, -45};

    private static Object box(int n) {
        Random random = new Random(4000 + n);
        Vector3f from = new Vector3f(sixteenth(random), sixteenth(random), sixteenth(random)), to = new Vector3f(sixteenth(random), sixteenth(random), sixteenth(random));
        BlockElementRotation turned = random.nextBoolean() ? null
                : new BlockElementRotation(new Vector3f(0.5F, random.nextInt(17) / 16.0F, 0.5F), Direction.Axis.values()[random.nextInt(3)], ANGLES[random.nextInt(5)], random.nextBoolean());
        Direction side = Direction.values()[random.nextInt(6)];
        float[] uv = random.nextBoolean() ? null : new float[] {random.nextInt(17), random.nextInt(17), random.nextInt(160) / 10.0F, random.nextInt(17)};
        BlockElementFace face = new BlockElementFace(random.nextBoolean() ? side : null, random.nextInt(4) - 1, "#x", new BlockFaceUV(uv, random.nextInt(4) * 90));
        BlockElement element = new BlockElement(from, to, Map.of(side, face), turned, random.nextBoolean());
        ModelState state = random.nextBoolean() ? TURNS[random.nextInt(16)] : new SimpleModelState(any(random));
        return of(BlockModel.bakeFace(element, face, HorizonFiles.sprite(new Material(ResourceLocation.parse("a:b"), ResourceLocation.parse("m:x"))), side, state));
    }

    private static String vector(Random random, int size, float most) {
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < size; i++) b.append(i == 0 ? "" : ",").append(random.nextInt(3) == 0 ? (int) (random.nextFloat() * most) : Math.round((random.nextFloat() * 2 - 1) * most * 100) / 100.0);
        return b.append("]").toString();
    }

    private static final String[] SHOWN = {"thirdperson_righthand", "thirdperson_lefthand", "firstperson_righthand", "firstperson_lefthand", "gui", "head", "ground", "fixed"};
    private static final String[] TEXTURES = {"a", "b", "c", "particle", "d"};

    /** A model file at random, its parent the file before it. */
    private static String json(Random random, String parent) {
        List<String> out = new ArrayList<>();
        if (parent != null) out.add("\"parent\":\"" + parent + "\"");
        if (parent == null || random.nextBoolean()) {
            List<String> of = new ArrayList<>();
            for (String name : TEXTURES) {
                if (parent == null || random.nextInt(3) == 0) of.add("\"" + name + "\":\"" + (random.nextInt(3) == 0 ? "#" + TEXTURES[random.nextInt(TEXTURES.length)] : "m:block/" + name + random.nextInt(3)) + "\"");
            }
            out.add("\"textures\":{" + String.join(",", of) + "}");
        }
        if (random.nextInt(3) == 0) out.add("\"ambientocclusion\":" + random.nextBoolean());
        if (random.nextInt(3) == 0) out.add("\"gui_light\":\"" + (random.nextBoolean() ? "front" : "side") + "\"");
        if (random.nextInt(3) == 0) out.add("\"render_type\":\"minecraft:" + (random.nextBoolean() ? "cutout" : "translucent") + "\"");
        if (random.nextBoolean()) {
            List<String> of = new ArrayList<>();
            for (String shown : SHOWN) {
                if (random.nextBoolean()) of.add("\"" + shown + "\":{" + (random.nextBoolean() ? "\"rotation\":" + vector(random, 3, 180) + "," : "") + "\"translation\":" + vector(random, 3, 90) + ",\"scale\":" + vector(random, 3, 5) + "}");
            }
            out.add("\"display\":{" + String.join(",", of) + "}");
        }
        if (parent == null || random.nextInt(4) == 0) {
            List<String> of = new ArrayList<>();
            for (int k = random.nextInt(4); k >= 0; k--) of.add(element(random));
            out.add("\"elements\":[" + String.join(",", of) + "]");
        }
        return "{" + String.join(",", out) + "}";
    }

    private static String element(Random random) {
        StringBuilder b = new StringBuilder("{\"from\":[").append(random.nextInt(9)).append(",").append(random.nextInt(9) - 1.5F).append(",").append(random.nextInt(9)).append("],\"to\":[").append(8 + random.nextInt(9))
                .append(",").append(8 + random.nextInt(9)).append(",").append(8 + random.nextInt(9)).append("]");
        if (random.nextInt(3) == 0) {
            b.append(",\"rotation\":{\"origin\":[8,").append(random.nextInt(17)).append(",8],\"axis\":\"").append("xyz".charAt(random.nextInt(3))).append("\",\"angle\":").append(ANGLES[random.nextInt(5)])
                    .append(random.nextBoolean() ? ",\"rescale\":true}" : "}");
        }
        if (random.nextInt(3) == 0) b.append(",\"shade\":").append(random.nextBoolean());
        if (random.nextInt(4) == 0) b.append(",\"neoforge_data\":{\"block_light\":").append(random.nextInt(16)).append(",\"sky_light\":").append(random.nextInt(16)).append("}");
        List<String> faces = new ArrayList<>();
        for (Direction side : Direction.values()) {
            if (random.nextInt(3) == 0 && !faces.isEmpty()) continue;
            StringBuilder f = new StringBuilder("\"").append(side.getSerializedName()).append("\":{\"texture\":\"#").append(TEXTURES[random.nextInt(TEXTURES.length)]).append("\"");
            if (random.nextBoolean()) f.append(",\"cullface\":\"").append(random.nextInt(9) == 0 ? "nowhere" : side.getSerializedName()).append("\"");
            if (random.nextBoolean()) f.append(",\"uv\":[").append(random.nextInt(17)).append(",").append(random.nextInt(17)).append(",").append(random.nextInt(17)).append(",").append(random.nextInt(17)).append("]");
            if (random.nextInt(3) == 0) f.append(",\"rotation\":").append(random.nextInt(4) * 90);
            if (random.nextInt(3) == 0) f.append(",\"tintindex\":").append(random.nextInt(3));
            if (random.nextInt(5) == 0) f.append(",\"neoforge_data\":{\"color\":").append(random.nextBoolean() ? "-15720400" : "\"80FFFEFD\"").append(",\"ambient_occlusion\":").append(random.nextBoolean()).append("}");
            faces.add(f.append("}").toString());
        }
        return b.append(",\"faces\":{").append(String.join(",", faces)).append("}}").toString();
    }

    private static Object file(int n) {
        Random random = new Random(5000 + n);
        Map<ResourceLocation, BlockModel> read = new HashMap<>();
        int files = 1 + random.nextInt(3);
        BlockModel last = null;
        for (int k = 0; k < files; k++) {
            last = BlockModel.fromString(json(random, k == 0 ? null : "m:f" + (k - 1)));
            last.name = "m:f" + k;
            read.put(ResourceLocation.parse(last.name), last);
        }
        last.resolveParents(read::get);
        StringBuilder b = new StringBuilder().append(last.isResolved()).append(last.hasAmbientOcclusion()).append(last.getGuiLight()).append(last.getParentLocation()).append(last.getElements().size())
                .append(last.hasTexture("a")).append(last.hasTexture("nothing")).append(last.getMaterial("#b")).append(last.getMaterial("particle")).append(last.getRootModel().name).append(last.getDependencies());
        BlockGeometryBakingContext context = last.customData;
        b.append(context.getModelName()).append(context.getRenderTypeHint()).append(context.isGui3d()).append(context.useBlockLight()).append(context.isComponentVisible("x", false)).append(context.getRootTransform().isIdentity());
        for (ItemDisplayContext shown : ItemDisplayContext.values()) {
            ItemTransform at = last.getTransforms().getTransform(shown);
            PoseStack pose = new PoseStack();
            at.apply(random.nextBoolean(), pose);
            b.append("; ").append(shown.getSerializedName()).append(shown.getId()).append(shown.firstPerson()).append(' ').append(DrawProbe.of(pose.last().pose())).append(DrawProbe.of(pose.last().normal())).append(last.getTransforms().hasTransform(shown));
        }
        BakedModel baked = last.bake(null, HorizonFiles::sprite, TURNS[random.nextInt(16)]);
        b.append("; ").append(of(baked));
        if (context.getRenderTypeHint() != null) {
            b.append("; ");
            for (RenderType type : baked.getRenderTypes(null, null, ModelData.EMPTY)) b.append(HorizonFiles.type(type)).append(' ');
            for (RenderType type : baked.getRenderTypes(net.minecraft.world.item.ItemStack.EMPTY, random.nextBoolean())) b.append(HorizonFiles.type(type)).append(' ');
        }
        return b;
    }

    /** An OBJ file at random: objects, groups, faces of three or four corners, with normals or without. */
    private static String objText(Random random, String library) {
        StringBuilder b = new StringBuilder(random.nextBoolean() ? "# made up\n" : "").append("mtllib ").append(library).append("\n");
        int places = 0, textures = 0, normals = 0;
        for (int k0 = random.nextInt(5); k0 >= 0; k0--) {
            int part = random.nextInt(3);
            for (int k = 0; k < 8; k++) {
                boolean on = random.nextBoolean();
                b.append("v ").append(on ? random.nextInt(2) : random.nextFloat()).append(' ').append(on ? random.nextInt(2) : random.nextFloat()).append(' ').append(on ? random.nextInt(2) : random.nextFloat()).append('\n');
                b.append("vt ").append(random.nextInt(17) / 16.0).append(' ').append(random.nextFloat()).append('\n');
            }
            for (String normal : new String[] {"0 1 0", "0 -1 0", "1 0 0", "-1.0 0 0", "0 0 1", "0 0 -1", "0.6 0.8 0"}) b.append("vn ").append(normal).append('\n');
            places += 8;
            textures += 8;
            normals += 7;
            String name = "Part" + part;
            switch (random.nextInt(4)) {
                case 0 -> b.append("o ").append(name).append('\n');
                case 1 -> b.append("g ").append(name).append('\n');
                case 2 -> b.append("o ").append(name).append("\ng ").append(name).append("_in\n");
                default -> b.append("o ").append(name).append("\ng one\n");
            }
            for (int face = random.nextInt(5); face >= 0; face--) {
                if (face % 2 == 0 || random.nextBoolean()) b.append("usemtl ").append(new String[] {"plain", "two words", "glow"}[random.nextInt(3)]).append('\n');
                if (random.nextInt(4) == 0) b.append("s ").append(random.nextBoolean() ? "off" : "1").append('\n');
                b.append("f");
                int corners = random.nextInt(3) == 0 ? 3 : 4, normal = random.nextInt(3) == 0 ? 0 : 1 + random.nextInt(7);
                for (int c = 0; c < corners; c++) {
                    b.append(' ').append(random.nextInt(5) == 0 ? -1 - random.nextInt(8) : places - 7 + random.nextInt(8)).append('/').append(textures - 7 + random.nextInt(8));
                    if (normal > 0) b.append('/').append(normals - 7 + normal);
                }
                b.append('\n');
            }
        }
        return b.toString();
    }

    private static Object obj(int n) {
        Random random = new Random(6000 + n);
        HorizonFiles.put("m:models/obj/made" + n + ".mtl", "newmtl plain\nKd 1.0 1.0 1.0\nmap_Kd #a\n\nnewmtl two words\nKd " + random.nextFloat() + " 0.25 " + random.nextFloat() + "\nmap_Kd m:block/two\n" + (n % 3 == 0 ? "forge_TintIndex 2\n" : "")
                + "newmtl glow\nKa " + random.nextFloat() + " " + random.nextFloat() + " 1\nmap_Kd #b\n");
        HorizonFiles.put("m:models/obj/made" + n + ".obj", objText(random, random.nextBoolean() ? "made" + n + ".mtl" : "m:models/obj/made" + n + ".mtl"));
        ObjModel model = ObjLoader.INSTANCE.loadModel(new ObjModel.ModelSettings(ResourceLocation.parse("m:models/obj/made" + n + ".obj"), random.nextInt(4) != 0, random.nextInt(4) != 0, random.nextBoolean(), random.nextBoolean(), null));
        StringBuilder b = new StringBuilder().append(model.getRootComponentNames()).append(new TreeSet<>(model.getConfigurableComponentNames())).append(model.flipV).append(model.modelLocation);
        BlockModel owner = BlockModel.fromString("{\"textures\":{\"a\":\"m:block/a\",\"b\":\"#a\",\"particle\":\"m:block/p\"},\"visibility\":{\"Part1\":" + random.nextBoolean() + ",\"Part0/one\":" + random.nextBoolean() + "}}");
        if (random.nextInt(3) == 0) owner.customData.setRootTransform(any(random));
        ModelState state = random.nextBoolean() ? TURNS[random.nextInt(16)] : new SimpleModelState(any(random));
        return b.append("; ").append(of(model.bake(owner.customData, null, HorizonFiles::sprite, state, ItemOverrides.EMPTY)));
    }

    /** A face drawn whole, under a pose, coloured and lit; made of four corners drawn to be one. */
    private static Object drawn(int n) {
        Random random = new Random(7000 + n);
        QuadBakingVertexConsumer to = new QuadBakingVertexConsumer();
        to.setSprite(HorizonFiles.sprite(new Material(ResourceLocation.parse("a:b"), ResourceLocation.parse("m:made"))));
        to.setDirection(Direction.values()[random.nextInt(6)]);
        to.setTintIndex(random.nextInt(3) - 1);
        to.setShade(random.nextBoolean());
        to.setHasAmbientOcclusion(random.nextBoolean());
        boolean normals = random.nextInt(3) != 0;
        for (int i = 0; i < 4; i++) {
            to.addVertex(number(random), number(random), number(random)).setColor(random.nextInt(256), random.nextInt(256), random.nextInt(256), random.nextInt(256)).setUv(random.nextFloat(), random.nextFloat())
                    .setUv1(3, 4).setUv2(random.nextInt(16) * 16, random.nextInt(16) * 16);
            if (normals) to.setNormal(random.nextFloat(), -random.nextFloat(), 0.5F);
        }
        BakedQuad quad = to.bakeQuad();
        PoseStack pose = new PoseStack();
        for (int k = random.nextInt(4); k > 0; k--) DrawProbe.change(pose, random);
        DrawProbe.Drawn drawn = new DrawProbe.Drawn();
        float r = random.nextFloat(), g = random.nextFloat(), b = random.nextFloat(), a = random.nextBoolean() ? 1 : random.nextFloat();
        int light = random.nextInt(16) << 4 | random.nextInt(16) << 20;
        switch (random.nextInt(3)) {
            case 0 -> drawn.putBulkData(pose.last(), quad, r, g, b, a, light, 0xA0000);
            case 1 -> drawn.putBulkData(pose.last(), quad, r, g, b, a, light, 0x30005, true);
            default -> drawn.putBulkData(pose.last(), quad, r, g, b, a, light, 0x30005, false);
        }
        return of(quad) + "; " + drawn.said;
    }
}
