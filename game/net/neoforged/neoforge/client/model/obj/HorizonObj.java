package net.neoforged.neoforge.client.model.obj;

import com.mojang.math.Transformation;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.IModelBuilder;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;

/** Not NeoForge's: what an ObjModel is made of here. */
final class HorizonObj {
    private HorizonObj() {}

    /** A face as it is drawn; and the side of its block it lies on whole, facing out, null for none. */
    record Drawn(BakedQuad quad, Direction culled) {}

    /** An object of the file's, or one of its groups. */
    static final class Part {
        final ObjModel model;
        final String name;
        final List<Mesh> meshes = new ArrayList<>();
        final Map<String, List<Part>> parts = new LinkedHashMap<>();

        Part(ObjModel model, String name) {
            this.model = model;
            this.name = name;
        }

        void addQuads(IGeometryBakingContext owner, IModelBuilder<?> to, Function<Material, TextureAtlasSprite> spriteGetter, ModelState state) {
            for (Mesh mesh : meshes) mesh.addQuads(owner, to, spriteGetter, state);
            for (List<Part> named : parts.values()) {
                for (Part part : named) if (owner.isComponentVisible(part.name, true)) part.addQuads(owner, to, spriteGetter, state);
            }
        }

        void names(Set<String> to) {
            to.add(name);
            for (List<Part> named : parts.values()) for (Part part : named) part.names(to);
        }
    }

    /** Faces of one material, one after another. */
    static final class Mesh {
        final ObjModel model;
        ObjMaterialLibrary.Material material;
        String smoothing;
        final List<int[][]> faces = new ArrayList<>();

        Mesh(ObjModel model, ObjMaterialLibrary.Material material, String smoothing) {
            this.model = model;
            this.material = material;
            this.smoothing = smoothing;
        }

        void addQuads(IGeometryBakingContext owner, IModelBuilder<?> to, Function<Material, TextureAtlasSprite> spriteGetter, ModelState state) {
            if (material == null) return;
            TextureAtlasSprite texture = spriteGetter.apply(UnbakedGeometryHelper.resolveDirtyMaterial(material.diffuseColorMap, owner));
            Transformation root = owner.getRootTransform();
            Transformation turn = root.isIdentity() ? state.getRotation().blockCenterToCorner() : state.getRotation().compose(root).blockCenterToCorner();
            for (int[][] face : faces) {
                Drawn drawn = model.quad(face, material.diffuseTintIndex, material.diffuseColor, material.ambientColor, texture, turn);
                if (drawn.culled() == null) to.addUnculledFace(drawn.quad());
                else to.addCulledFace(drawn.culled(), drawn.quad());
            }
        }
    }
}
