package net.minecraft.world;

/**
 * The stand-in for the game's ItemInteractionResult: what using an item on a block came to, and the InteractionResult
 * it stands for (observed: InteractionProbe asks each constant's result and consumesAction, and sidedSuccess both ways).
 */
public enum ItemInteractionResult {
    SUCCESS,
    CONSUME,
    CONSUME_PARTIAL,
    PASS_TO_DEFAULT_BLOCK_INTERACTION,
    SKIP_DEFAULT_BLOCK_INTERACTION,
    FAIL;

    public boolean consumesAction() {
        return result().consumesAction();
    }

    public static ItemInteractionResult sidedSuccess(boolean isClientSide) {
        net.minecraft.world.level.block.entity.HorizonBridge.sided();
        return isClientSide ? SUCCESS : CONSUME;
    }

    /** Both ways of passing are a PASS. */
    public InteractionResult result() {
        if (this == SUCCESS) return InteractionResult.SUCCESS;
        if (this == CONSUME) return InteractionResult.CONSUME;
        if (this == CONSUME_PARTIAL) return InteractionResult.CONSUME_PARTIAL;
        if (this == FAIL) return InteractionResult.FAIL;
        return InteractionResult.PASS;
    }
}
