package net.minecraft.world.level;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class ClipContext {
    public ClipContext(net.minecraft.world.phys.Vec3 p0, net.minecraft.world.phys.Vec3 p1, net.minecraft.world.level.ClipContext.Block p2, net.minecraft.world.level.ClipContext.Fluid p3, net.minecraft.world.entity.Entity p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.ClipContext.<init>");
    }
    public ClipContext(net.minecraft.world.phys.Vec3 p0, net.minecraft.world.phys.Vec3 p1, net.minecraft.world.level.ClipContext.Block p2, net.minecraft.world.level.ClipContext.Fluid p3, net.minecraft.world.phys.shapes.CollisionContext p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.ClipContext.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static enum Block implements net.minecraft.world.level.ClipContext.ShapeGetter {
        COLLIDER, OUTLINE, VISUAL, FALLDAMAGE_RESETTING;

    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static enum Fluid {
        NONE, SOURCE_ONLY, ANY, WATER;

    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface ShapeGetter {
    }
}
