package net.minecraft.client.model.geom;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.stream.Stream;
import net.minecraft.core.Direction;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The stand-in for the game's ModelPart: boxes and the parts under them, moved, turned and scaled together, drawn corner by corner: a box's faces after
 * Horizon's model_layers.rs (MIT), the order of its corners, its poses and what is written of each corner observed (probe/client's DrawProbe).
 */
public final class ModelPart {
    public static final float DEFAULT_SCALE = 1.0F;
    public float x;
    public float y;
    public float z;
    public float xRot;
    public float yRot;
    public float zRot;
    public float xScale = 1.0F;
    public float yScale = 1.0F;
    public float zScale = 1.0F;
    public boolean visible = true;
    public boolean skipDraw;
    /** Private in the game: a mod's access transformer may open them (Mekanism's does). */
    public final List<Cube> cubes;
    public final Map<String, ModelPart> children;
    private PartPose initialPose = PartPose.ZERO;

    public ModelPart(List<Cube> cubes, Map<String, ModelPart> children) {
        this.cubes = cubes;
        this.children = children;
    }

    public PartPose storePose() {
        return PartPose.offsetAndRotation(x, y, z, xRot, yRot, zRot);
    }

    public PartPose getInitialPose() {
        return initialPose;
    }

    public void setInitialPose(PartPose initialPose) {
        this.initialPose = initialPose;
    }

    public void resetPose() {
        loadPose(initialPose);
    }

    public void loadPose(PartPose partPose) {
        x = partPose.x;
        y = partPose.y;
        z = partPose.z;
        xRot = partPose.xRot;
        yRot = partPose.yRot;
        zRot = partPose.zRot;
        xScale = 1.0F;
        yScale = 1.0F;
        zScale = 1.0F;
    }

    public void copyFrom(ModelPart modelPart) {
        xScale = modelPart.xScale;
        yScale = modelPart.yScale;
        zScale = modelPart.zScale;
        xRot = modelPart.xRot;
        yRot = modelPart.yRot;
        zRot = modelPart.zRot;
        x = modelPart.x;
        y = modelPart.y;
        z = modelPart.z;
    }

    public boolean hasChild(String name) {
        return children.containsKey(name);
    }

    public ModelPart getChild(String name) {
        ModelPart part = children.get(name);
        if (part == null) throw new NoSuchElementException("Can't find part " + name);
        return part;
    }

    public void setPos(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void setRotation(float xRot, float yRot, float zRot) {
        this.xRot = xRot;
        this.yRot = yRot;
        this.zRot = zRot;
    }

    public void render(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay) {
        render(poseStack, buffer, packedLight, packedOverlay, -1);
    }

    public void render(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
        if (!visible || cubes.isEmpty() && children.isEmpty()) return;
        poseStack.pushPose();
        translateAndRotate(poseStack);
        if (!skipDraw) for (Cube cube : cubes) cube.compile(poseStack.last(), buffer, packedLight, packedOverlay, color);
        for (ModelPart part : children.values()) part.render(poseStack, buffer, packedLight, packedOverlay, color);
        poseStack.popPose();
    }

    public void visit(PoseStack poseStack, Visitor visitor) {
        visit(poseStack, visitor, "");
    }

    private void visit(PoseStack poseStack, Visitor visitor, String path) {
        if (cubes.isEmpty() && children.isEmpty()) return;
        poseStack.pushPose();
        translateAndRotate(poseStack);
        PoseStack.Pose pose = poseStack.last();
        for (int i = 0; i < cubes.size(); i++) visitor.visit(pose, path, i, cubes.get(i));
        for (Map.Entry<String, ModelPart> child : children.entrySet()) child.getValue().visit(poseStack, visitor, path + "/" + child.getKey());
        poseStack.popPose();
    }

    public void translateAndRotate(PoseStack poseStack) {
        poseStack.translate(x / 16.0F, y / 16.0F, z / 16.0F);
        if (xRot != 0.0F || yRot != 0.0F || zRot != 0.0F) poseStack.mulPose(new Quaternionf().rotationZYX(zRot, yRot, xRot));
        if (xScale != 1.0F || yScale != 1.0F || zScale != 1.0F) poseStack.scale(xScale, yScale, zScale);
    }

    public boolean isEmpty() {
        return cubes.isEmpty();
    }

    public void offsetPos(Vector3f offset) {
        x += offset.x();
        y += offset.y();
        z += offset.z();
    }

    public void offsetRotation(Vector3f offset) {
        xRot += offset.x();
        yRot += offset.y();
        zRot += offset.z();
    }

    public void offsetScale(Vector3f offset) {
        xScale += offset.x();
        yScale += offset.y();
        zScale += offset.z();
    }

    public Stream<ModelPart> getAllParts() {
        return Stream.concat(Stream.of(this), children.values().stream().flatMap(ModelPart::getAllParts));
    }

    /** The stand-in for ModelPart.Cube: a box, its faces' corners on the texture. */
    public static class Cube {
        /** Private in the game: Mekanism's access transformer opens it. */
        public final Polygon[] polygons;
        public final float minX;
        public final float minY;
        public final float minZ;
        public final float maxX;
        public final float maxY;
        public final float maxZ;

        public Cube(int texCoordU, int texCoordV, float originX, float originY, float originZ, float dimensionX, float dimensionY, float dimensionZ, float growX, float growY, float growZ,
                boolean mirror, float texWidthScaled, float texHeightScaled, Set<Direction> visibleFaces) {
            minX = originX;
            minY = originY;
            minZ = originZ;
            maxX = originX + dimensionX;
            maxY = originY + dimensionY;
            maxZ = originZ + dimensionZ;
            float x0 = originX - growX, y0 = originY - growY, z0 = originZ - growZ, x1 = maxX + growX, y1 = maxY + growY, z1 = maxZ + growZ;
            if (mirror) {
                float x = x1;
                x1 = x0;
                x0 = x;
            }
            Vertex a = new Vertex(x0, y0, z0, 0.0F, 0.0F), b = new Vertex(x1, y0, z0, 0.0F, 8.0F), c = new Vertex(x1, y1, z0, 8.0F, 8.0F), d = new Vertex(x0, y1, z0, 8.0F, 0.0F),
                    e = new Vertex(x0, y0, z1, 0.0F, 0.0F), f = new Vertex(x1, y0, z1, 0.0F, 8.0F), g = new Vertex(x1, y1, z1, 8.0F, 8.0F), h = new Vertex(x0, y1, z1, 8.0F, 0.0F);
            float u0 = texCoordU, u1 = texCoordU + dimensionZ, u2 = u1 + dimensionX, u3 = u2 + dimensionX, u4 = u2 + dimensionZ, u5 = u4 + dimensionX;
            float v0 = texCoordV, v1 = texCoordV + dimensionZ, v2 = v1 + dimensionY;
            polygons = new Polygon[visibleFaces.size()];
            int i = 0;
            if (visibleFaces.contains(Direction.DOWN)) polygons[i++] = new Polygon(new Vertex[] {f, e, a, b}, u1, v0, u2, v1, texWidthScaled, texHeightScaled, mirror, Direction.DOWN);
            if (visibleFaces.contains(Direction.UP)) polygons[i++] = new Polygon(new Vertex[] {c, d, h, g}, u2, v1, u3, v0, texWidthScaled, texHeightScaled, mirror, Direction.UP);
            if (visibleFaces.contains(Direction.WEST)) polygons[i++] = new Polygon(new Vertex[] {a, e, h, d}, u0, v1, u1, v2, texWidthScaled, texHeightScaled, mirror, Direction.WEST);
            if (visibleFaces.contains(Direction.NORTH)) polygons[i++] = new Polygon(new Vertex[] {b, a, d, c}, u1, v1, u2, v2, texWidthScaled, texHeightScaled, mirror, Direction.NORTH);
            if (visibleFaces.contains(Direction.EAST)) polygons[i++] = new Polygon(new Vertex[] {f, b, c, g}, u2, v1, u4, v2, texWidthScaled, texHeightScaled, mirror, Direction.EAST);
            if (visibleFaces.contains(Direction.SOUTH)) polygons[i] = new Polygon(new Vertex[] {e, f, g, h}, u4, v1, u5, v2, texWidthScaled, texHeightScaled, mirror, Direction.SOUTH);
        }

        /** Not the game's: faces as they are, of a part of Horizon's (EntityModelSet). */
        Cube(Polygon[] polygons) {
            this.polygons = polygons;
            float[] low = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE}, high = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
            for (Polygon polygon : polygons) {
                for (Vertex vertex : polygon.vertices) {
                    float[] at = {vertex.pos.x(), vertex.pos.y(), vertex.pos.z()};
                    for (int i = 0; i < 3; i++) {
                        low[i] = Math.min(low[i], at[i]);
                        high[i] = Math.max(high[i], at[i]);
                    }
                }
            }
            minX = low[0];
            minY = low[1];
            minZ = low[2];
            maxX = high[0];
            maxY = high[1];
            maxZ = high[2];
        }

        public void compile(PoseStack.Pose pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
            Vector3f at = new Vector3f();
            for (Polygon polygon : polygons) {
                Vector3f normal = pose.transformNormal(polygon.normal, at);
                float nx = normal.x(), ny = normal.y(), nz = normal.z();
                for (Vertex vertex : polygon.vertices) {
                    Vector3f there = pose.pose().transformPosition(vertex.pos.x() / 16.0F, vertex.pos.y() / 16.0F, vertex.pos.z() / 16.0F, at);
                    buffer.addVertex(there.x(), there.y(), there.z(), color, vertex.u, vertex.v, packedOverlay, packedLight, nx, ny, nz);
                }
            }
        }
    }

    /** The stand-in for ModelPart.Polygon: a face, its corners in the order they are drawn. */
    public static class Polygon {
        public final Vertex[] vertices;
        public final Vector3f normal;

        Polygon(Vertex[] vertices, Vector3f normal) {
            this.vertices = vertices;
            this.normal = normal;
        }

        public Polygon(Vertex[] vertices, float u1, float v1, float u2, float v2, float textureWidth, float textureHeight, boolean mirror, Direction direction) {
            this.vertices = vertices;
            vertices[0] = vertices[0].remap(u2 / textureWidth, v1 / textureHeight);
            vertices[1] = vertices[1].remap(u1 / textureWidth, v1 / textureHeight);
            vertices[2] = vertices[2].remap(u1 / textureWidth, v2 / textureHeight);
            vertices[3] = vertices[3].remap(u2 / textureWidth, v2 / textureHeight);
            if (mirror) {
                for (int i = 0; i < vertices.length / 2; i++) {
                    Vertex vertex = vertices[i];
                    vertices[i] = vertices[vertices.length - 1 - i];
                    vertices[vertices.length - 1 - i] = vertex;
                }
            }
            normal = new Vector3f(direction.getStepX(), direction.getStepY(), direction.getStepZ());
            if (mirror) normal.mul(-1.0F, 1.0F, 1.0F);
        }
    }

    /** Not the game's: a part as Horizon says one, a line for its pose, one for each of its faces, and the parts under it (EntityModelSet). */
    static ModelPart horizonRead(java.util.Iterator<String> lines, String[] first) {
        PartPose pose = PartPose.offsetAndRotation(Float.parseFloat(first[2]), Float.parseFloat(first[3]), Float.parseFloat(first[4]), Float.parseFloat(first[5]), Float.parseFloat(first[6]),
                Float.parseFloat(first[7]));
        Polygon[] faces = new Polygon[Integer.parseInt(first[8])];
        for (int i = 0; i < faces.length; i++) {
            String[] w = lines.next().split(" ");
            Vertex[] corners = new Vertex[4];
            for (int k = 0; k < 4; k++) {
                int at = 3 + k * 5;
                corners[k] = new Vertex(Float.parseFloat(w[at]), Float.parseFloat(w[at + 1]), Float.parseFloat(w[at + 2]), Float.parseFloat(w[at + 3]), Float.parseFloat(w[at + 4]));
            }
            faces[i] = new Polygon(corners, new Vector3f(Float.parseFloat(w[0]), Float.parseFloat(w[1]), Float.parseFloat(w[2])));
        }
        Map<String, ModelPart> under = new java.util.LinkedHashMap<>();
        for (int n = Integer.parseInt(first[9]); n > 0; n--) {
            String[] w = lines.next().split(" ");
            under.put(w[1], horizonRead(lines, w));
        }
        ModelPart part = new ModelPart(faces.length == 0 ? List.of() : List.of(new Cube(faces)), under);
        part.setInitialPose(pose);
        part.loadPose(pose);
        return part;
    }

    /** The stand-in for ModelPart.Vertex: a corner, in texels, and its place on the texture. */
    public static class Vertex {
        public final Vector3f pos;
        public final float u;
        public final float v;

        public Vertex(float x, float y, float z, float u, float v) {
            this(new Vector3f(x, y, z), u, v);
        }

        public Vertex(Vector3f pos, float u, float v) {
            this.pos = pos;
            this.u = u;
            this.v = v;
        }

        public Vertex remap(float u, float v) {
            return new Vertex(pos, u, v);
        }
    }

    /** The stand-in for ModelPart.Visitor. */
    @FunctionalInterface
    public interface Visitor {
        void visit(PoseStack.Pose pose, String path, int index, Cube cube);
    }
}
