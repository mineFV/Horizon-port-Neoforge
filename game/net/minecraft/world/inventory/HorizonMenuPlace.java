package net.minecraft.world.inventory;

import java.util.Optional;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Not the game's: a menu's place (ContainerLevelAccess.create), or none (NULL, without a level). */
record HorizonMenuPlace(Level level, BlockPos pos) implements ContainerLevelAccess {
    @Override
    public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> levelPosConsumer) {
        return level == null ? Optional.empty() : Optional.of(levelPosConsumer.apply(level, pos));
    }
}
