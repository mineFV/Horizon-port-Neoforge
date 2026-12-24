package net.minecraft.world.inventory;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** The stand-in for the game's ContainerLevelAccess: where a menu is, for one that is somewhere (observed: probe/StationProbe). */
public interface ContainerLevelAccess {
    ContainerLevelAccess NULL = new HorizonMenuPlace(null, null);

    static ContainerLevelAccess create(Level level, BlockPos pos) {
        return new HorizonMenuPlace(level, pos);
    }

    <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer);

    default <T> T evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer, T defaultValue) {
        return evaluate(levelPosConsumer).orElse(defaultValue);
    }

    default void execute(BiConsumer<Level, BlockPos> levelPosConsumer) {
        evaluate((level, pos) -> {
            levelPosConsumer.accept(level, pos);
            return Optional.empty();
        });
    }
}
