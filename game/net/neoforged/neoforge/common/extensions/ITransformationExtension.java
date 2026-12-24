package net.neoforged.neoforge.common.extensions;

import com.mojang.math.Transformation;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** The stand-in for NeoForge's ITransformationExtension: what a transformation does to places, normals and sides. */
public interface ITransformationExtension {
    private Transformation self() {
        return (Transformation) this;
    }

    default boolean isIdentity() {
        return self().equals(Transformation.identity());
    }

    default void transformPosition(Vector4f position) {
        self().getMatrix().transform(position);
    }

    default void transformNormal(Vector3f normal) {
        self().getNormalMatrix().transform(normal).normalize();
    }

    default Direction rotateTransform(Direction facing) {
        return net.minecraft.client.renderer.block.model.HorizonModels.turned(self().getMatrix(), facing);
    }

    default Transformation blockCenterToCorner() {
        return applyOrigin(new Vector3f(0.5F, 0.5F, 0.5F));
    }

    default Transformation blockCornerToCenter() {
        return applyOrigin(new Vector3f(-0.5F, -0.5F, -0.5F));
    }

    /** The same turn about that point. */
    default Transformation applyOrigin(Vector3f origin) {
        if (isIdentity()) return Transformation.identity();
        return new Transformation(new Matrix4f().translate(origin.x(), origin.y(), origin.z()).mul(self().getMatrix()).translate(-origin.x(), -origin.y(), -origin.z()));
    }
}
