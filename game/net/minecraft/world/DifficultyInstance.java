package net.minecraft.world;

import net.minecraft.util.Mth;

/** The stand-in for the game's DifficultyInstance: how hard it is at one place, after Horizon's spawning.rs (LocalDifficulty, MIT; observed: probe/WiringProbe). */
public class DifficultyInstance {
    private final Difficulty base;
    private final float effective;

    public DifficultyInstance(Difficulty base, long levelTime, long chunkInhabitedTime, float moonPhaseFactor) {
        this(base, calculate(base, levelTime, chunkInhabitedTime, moonPhaseFactor));
    }

    private DifficultyInstance(Difficulty base, float effective) {
        this.base = base;
        this.effective = effective;
    }

    /** Not the game's: as Horizon's world says it ("localdifficulty": its base's number and it, its bits). */
    public static DifficultyInstance horizonOf(String said) {
        String[] w = said.split(" ");
        return new DifficultyInstance(Difficulty.byId(Integer.parseInt(w[0])), Float.intBitsToFloat(Integer.parseInt(w[1])));
    }

    private static float calculate(Difficulty base, long time, long inhabited, float moon) {
        if (base == Difficulty.PEACEFUL) return 0.0F;
        boolean hard = base == Difficulty.HARD;
        float global = Mth.clamp((time - 72000.0F) / 1440000.0F, 0.0F, 1.0F) * 0.25F;
        float local = Mth.clamp(inhabited / 3600000.0F, 0.0F, 1.0F) * (hard ? 1.0F : 0.75F);
        local += Mth.clamp(moon * 0.25F, 0.0F, global);
        if (base == Difficulty.EASY) local *= 0.5F;
        return base.getId() * (0.75F + global + local);
    }

    public Difficulty getDifficulty() {
        return base;
    }

    public float getEffectiveDifficulty() {
        return effective;
    }

    public boolean isHard() {
        return effective >= Difficulty.HARD.ordinal();
    }

    public boolean isHarderThan(float difficulty) {
        return effective > difficulty;
    }

    public float getSpecialMultiplier() {
        if (effective < 2.0F) return 0.0F;
        return effective > 4.0F ? 1.0F : (effective - 2.0F) / 2.0F;
    }
}
