package net.minecraft.world;

/** The stand-in for the game's InteractionResult: what an interaction came to, and what follows from it (observed). */
public enum InteractionResult {
    SUCCESS,
    SUCCESS_NO_ITEM_USED,
    CONSUME,
    CONSUME_PARTIAL,
    PASS,
    FAIL;

    public boolean consumesAction() {
        return this == SUCCESS || this == CONSUME || this == CONSUME_PARTIAL || this == SUCCESS_NO_ITEM_USED;
    }

    public boolean shouldSwing() {
        return this == SUCCESS || this == SUCCESS_NO_ITEM_USED;
    }

    public boolean indicateItemUse() {
        return this == SUCCESS || this == CONSUME;
    }

    public static InteractionResult sidedSuccess(boolean isClientSide) {
        net.minecraft.world.level.block.entity.HorizonBridge.sided();
        return isClientSide ? SUCCESS : CONSUME;
    }
}
