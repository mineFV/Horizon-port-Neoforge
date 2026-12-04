package horizonneo.probe;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;

/**
 * DataFixerUpper's Either, as GameProbe observes the rest (see there): both sides through every method, their texts,
 * equality and hashes (null values too), and what orThrow throws for a text and for a Throwable.
 */
final class EitherProbe {
    private EitherProbe() {}

    static void run() {
        List<Either<Object, Object>> all = List.of(Either.left("a"), Either.right("b"), Either.left(3), Either.right(4L), Either.left(null), Either.right(null));
        for (int i = 0; i < all.size(); i++) {
            Either<Object, Object> e = all.get(i);
            p("either " + i, () -> {
                StringBuilder b = new StringBuilder();
                b.append(e).append(" | ").append(e.hashCode()).append(" | ").append(e.left()).append(' ').append(e.right());
                Object mapped = e.map(l -> "L" + l, r -> "R" + r);
                b.append(" | ").append(mapped).append(' ').append(e.mapBoth(l -> "l" + l, r -> "r" + r));
                b.append(' ').append(e.mapLeft(l -> "ml" + l)).append(' ').append(e.mapRight(r -> "mr" + r)).append(' ').append(e.swap());
                b.append(' ').append(e.flatMap(l -> Either.left("f" + l))).append(' ').append(e.flatMap(l -> Either.right("g" + l)));
                List<Object> seen = new ArrayList<>();
                b.append(' ').append(e.ifLeft(l -> seen.add("left " + l)) == e).append(e.ifRight(r -> seen.add("right " + r)) == e).append(seen);
                Object unwrapped = Either.unwrap(e);
                b.append(' ').append(unwrapped).append(' ').append(Either.unbox(e) == e);
                for (Either<Object, Object> o : all) b.append(e.equals(o) ? '=' : '.');
                b.append(e.equals(null)).append(e.equals("a"));
                return b;
            });
        }
        p("either null left hash", () -> Either.left(null).hashCode());
        p("either null right hash", () -> Either.right(null).hashCode());
        p("either null equals", () -> Either.left(null).equals(Either.left(null)) + " " + Either.left(null).equals(Either.left("a")) + " " + Either.left("a").equals(Either.left(null))
                + " " + Either.right(null).equals(Either.right(null)) + " " + Either.right(null).equals(Either.left(null)));
        p("either orThrow", () -> {
            StringBuilder b = new StringBuilder();
            Object[] rights = {"text", 7, new IllegalStateException("inner"), null};
            Object kept = Either.left("kept").orThrow();
            b.append(kept).append(' ');
            for (Object r : rights) {
                try {
                    Either.right(r).orThrow();
                    b.append("none ");
                } catch (NullPointerException ex) {
                    // Its message is the JVM's, built from the bytecode's names (GameProbe.p): its class alone is compared.
                    b.append(ex.getClass().getName()).append(' ');
                } catch (RuntimeException ex) {
                    b.append(ex.getClass().getName()).append(':').append(ex.getMessage()).append(':').append(ex.getCause()).append(' ');
                }
            }
            return b;
        });
    }

    private static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
