package java.util;

/** The model of java.util.SequencedSet (Java 21). */
public interface SequencedSet<E> extends SequencedCollection<E>, Set<E> {
    @Override
    SequencedSet<E> reversed();
}
