package net.minecraft.server.level;

/** The stand-in for the game's ChunkResult: a chunk, or why there is none (observed: essais' explore Potions). */
public interface ChunkResult<T> {
    static <T> ChunkResult<T> of(T value) {
        return new Success<>(value);
    }

    static <T> ChunkResult<T> error(String error) {
        return new Fail<>(() -> error);
    }

    boolean isSuccess();

    T orElse(T other);

    String getError();

    /** The stand-in for ChunkResult.Success. */
    record Success<T>(T value) implements ChunkResult<T> {
        @Override
        public boolean isSuccess() {
            return true;
        }

        @Override
        public T orElse(T other) {
            return value;
        }

        @Override
        public String getError() {
            return null;
        }
    }

    /** The stand-in for ChunkResult.Fail. */
    record Fail<T>(java.util.function.Supplier<String> error) implements ChunkResult<T> {
        @Override
        public boolean isSuccess() {
            return false;
        }

        @Override
        public T orElse(T other) {
            return other;
        }

        @Override
        public String getError() {
            return error.get();
        }
    }
}
