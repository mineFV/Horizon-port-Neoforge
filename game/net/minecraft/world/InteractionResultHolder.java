package net.minecraft.world;

/**
 * The stand-in for the game's InteractionResultHolder: an interaction's result and the object it gives back (observed:
 * InteractionProbe asks what each factory holds, and whether the object is the one given). Object's methods are
 * Object's, as the game's class doesn't declare them.
 */
public class InteractionResultHolder<T> {
    private final InteractionResult result;
    private final T object;

    public InteractionResultHolder(InteractionResult result, T object) {
        this.result = result;
        this.object = object;
    }

    public InteractionResult getResult() {
        return result;
    }

    public T getObject() {
        return object;
    }

    public static <T> InteractionResultHolder<T> success(T object) {
        return new InteractionResultHolder<>(InteractionResult.SUCCESS, object);
    }

    public static <T> InteractionResultHolder<T> consume(T object) {
        return new InteractionResultHolder<>(InteractionResult.CONSUME, object);
    }

    public static <T> InteractionResultHolder<T> pass(T object) {
        return new InteractionResultHolder<>(InteractionResult.PASS, object);
    }

    public static <T> InteractionResultHolder<T> fail(T object) {
        return new InteractionResultHolder<>(InteractionResult.FAIL, object);
    }

    public static <T> InteractionResultHolder<T> sidedSuccess(T object, boolean isClientSide) {
        net.minecraft.world.level.block.entity.HorizonBridge.sided();
        return isClientSide ? success(object) : consume(object);
    }
}
