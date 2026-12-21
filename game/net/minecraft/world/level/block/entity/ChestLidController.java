package net.minecraft.world.level.block.entity;

import net.minecraft.util.Mth;

/**
 * The stand-in for the game's ChestLidController, after Horizon's ChestLid (horizon-client-render's block_entity_anim.rs,
 * MIT) and observed (OpenersProbe, "chest lid"): each tick the lid opens or closes by a tenth toward whether it should be
 * open, as far as open or shut; its openness between two ticks is the line from the one before to the last.
 */
public class ChestLidController {
    private boolean shouldBeOpen;
    private float openness;
    private float oOpenness;

    public ChestLidController() {}

    public void tickLid() {
        oOpenness = openness;
        if (!shouldBeOpen && openness > 0.0F) {
            openness = Math.max(openness - 0.1F, 0.0F);
        } else if (shouldBeOpen && openness < 1.0F) {
            openness = Math.min(openness + 0.1F, 1.0F);
        }
    }

    public float getOpenness(float partialTicks) {
        return Mth.lerp(partialTicks, oOpenness, openness);
    }

    public void shouldBeOpen(boolean shouldBeOpen) {
        this.shouldBeOpen = shouldBeOpen;
    }
}
