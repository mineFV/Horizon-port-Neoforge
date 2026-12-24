package net.minecraft.client.resources.model;

import com.mojang.math.Transformation;
import org.joml.Quaternionf;

/** The stand-in for the game's BlockModelRotation: a model turned by quarters, about x then about y, as a blockstate says it. */
public enum BlockModelRotation implements ModelState {
    X0_Y0(0, 0), X0_Y90(0, 90), X0_Y180(0, 180), X0_Y270(0, 270),
    X90_Y0(90, 0), X90_Y90(90, 90), X90_Y180(90, 180), X90_Y270(90, 270),
    X180_Y0(180, 0), X180_Y90(180, 90), X180_Y180(180, 180), X180_Y270(180, 270),
    X270_Y0(270, 0), X270_Y90(270, 90), X270_Y180(270, 180), X270_Y270(270, 270);

    private final Transformation transformation;

    BlockModelRotation(int x, int y) {
        Quaternionf turn = new Quaternionf().rotateYXZ((float) (-y) * (float) (Math.PI / 180.0), (float) (-x) * (float) (Math.PI / 180.0), 0.0F);
        this.transformation = new Transformation(null, turn, null, null);
    }

    @Override
    public Transformation getRotation() {
        return transformation;
    }

    @Override
    public boolean mayApplyArbitraryRotation() {
        return false;
    }

    public static BlockModelRotation by(int x, int y) {
        return values()[Math.floorMod(x, 360) / 90 * 4 + Math.floorMod(y, 360) / 90];
    }
}
