package java.util;

/**
 * Clean-room model of java.util.EnumSet backed by a single unified implementation (OrdinalSet) for enums of any size.
 */
public abstract class EnumSet<E extends Enum<E>> extends AbstractSet<E> implements Cloneable, java.io.Serializable {
    final Class<E> enumClass;
    final Enum<?>[] constants;

    EnumSet(Class<E> enumClass, Enum<?>[] constants) {
        this.enumClass = enumClass;
        this.constants = constants;
    }

    private static <E extends Enum<E>> OrdinalSet<E> emptyFor(Class<E> type) {
        Enum<?>[] list = type.jEnumUniverse();
        if (list == null) {
            throw new ClassCastException(type.toString().concat(" not an enum"));
        }
        return new OrdinalSet<>(type, list);
    }

    public static <E extends Enum<E>> EnumSet<E> noneOf(Class<E> elementType) {
        return emptyFor(elementType);
    }

    public static <E extends Enum<E>> EnumSet<E> allOf(Class<E> elementType) {
        OrdinalSet<E> set = emptyFor(elementType);
        set.selectAll();
        return set;
    }

    public static <E extends Enum<E>> EnumSet<E> copyOf(EnumSet<E> s) {
        return s.clone();
    }

    public static <E extends Enum<E>> EnumSet<E> copyOf(Collection<E> c) {
        if (c instanceof EnumSet<E> es) return es.clone();
        Iterator<E> it = c.iterator();
        if (!it.hasNext()) throw new IllegalArgumentException("Collection is empty");
        E head = it.next();
        OrdinalSet<E> set = emptyFor(head.getDeclaringClass());
        set.include(head);
        while (it.hasNext()) set.include(it.next());
        return set;
    }

    public static <E extends Enum<E>> EnumSet<E> complementOf(EnumSet<E> s) {
        OrdinalSet<E> copy = (OrdinalSet<E>) s.clone();
        copy.invertAll();
        return copy;
    }

    public static <E extends Enum<E>> EnumSet<E> of(E e) {
        return emptyFor(e.getDeclaringClass()).include(e);
    }

    public static <E extends Enum<E>> EnumSet<E> of(E e1, E e2) {
        return emptyFor(e1.getDeclaringClass()).include(e1).include(e2);
    }

    public static <E extends Enum<E>> EnumSet<E> of(E e1, E e2, E e3) {
        return emptyFor(e1.getDeclaringClass()).include(e1).include(e2).include(e3);
    }

    public static <E extends Enum<E>> EnumSet<E> of(E e1, E e2, E e3, E e4) {
        return emptyFor(e1.getDeclaringClass()).include(e1).include(e2).include(e3).include(e4);
    }

    public static <E extends Enum<E>> EnumSet<E> of(E e1, E e2, E e3, E e4, E e5) {
        return emptyFor(e1.getDeclaringClass()).include(e1).include(e2).include(e3).include(e4).include(e5);
    }

    @SafeVarargs
    public static <E extends Enum<E>> EnumSet<E> of(E first, E... rest) {
        OrdinalSet<E> set = emptyFor(first.getDeclaringClass()).include(first);
        set.includeArray(rest);
        return set;
    }

    public static <E extends Enum<E>> EnumSet<E> range(E from, E to) {
        if (from.compareTo(to) > 0) {
            throw new IllegalArgumentException(from.toString().concat(" > ").concat(to.toString()));
        }
        OrdinalSet<E> set = emptyFor(from.getDeclaringClass());
        set.selectRange(from.ordinal(), to.ordinal());
        return set;
    }

    @Override
    @SuppressWarnings("unchecked")
    public EnumSet<E> clone() {
        try {
            return (EnumSet<E>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new InternalError(e);
        }
    }
}
