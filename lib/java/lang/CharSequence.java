package java.lang;

import java.util.Objects;
import java.util.PrimitiveIterator;
import java.util.Spliterator;
import java.util.Spliterators;
import java.util.function.IntConsumer;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

/** The model of java.lang.CharSequence: full Java SE 21 API including chars(), codePoints(), and compare(). */
public interface CharSequence {
    int length();

    char charAt(int index);

    CharSequence subSequence(int start, int end);

    @Override
    String toString();

    default boolean isEmpty() {
        return this.length() == 0;
    }

    default IntStream chars() {
        return StreamSupport.intStream(() -> Spliterators.spliterator(new PrimitiveIterator.OfInt() {
            private int pos = 0;

            @Override
            public boolean hasNext() {
                return pos < length();
            }

            @Override
            public int nextInt() {
                if (!hasNext()) throw new java.util.NoSuchElementException();
                return charAt(pos++);
            }

            @Override
            public void forEachRemaining(IntConsumer action) {
                Objects.requireNonNull(action);
                int n = length();
                while (pos < n) action.accept(charAt(pos++));
            }
        }, length(), Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED), Spliterator.ORDERED | Spliterator.SIZED | Spliterator.SUBSIZED, false);
    }

    default IntStream codePoints() {
        return StreamSupport.intStream(() -> Spliterators.spliteratorUnknownSize(new PrimitiveIterator.OfInt() {
            private int pos = 0;

            @Override
            public boolean hasNext() {
                return pos < length();
            }

            @Override
            public int nextInt() {
                int n = length();
                if (pos >= n) throw new java.util.NoSuchElementException();
                char c1 = charAt(pos++);
                if (Character.isHighSurrogate(c1) && pos < n) {
                    char c2 = charAt(pos);
                    if (Character.isLowSurrogate(c2)) {
                        pos++;
                        return Character.toCodePoint(c1, c2);
                    }
                }
                return c1;
            }
        }, Spliterator.ORDERED), Spliterator.ORDERED, false);
    }

    static int compare(CharSequence cs1, CharSequence cs2) {
        if (Objects.requireNonNull(cs1) == Objects.requireNonNull(cs2)) return 0;
        int len1 = cs1.length();
        int len2 = cs2.length();
        int lim = Math.min(len1, len2);
        for (int i = 0; i < lim; i++) {
            char a = cs1.charAt(i);
            char b = cs2.charAt(i);
            if (a != b) return a - b;
        }
        return len1 - len2;
    }
}
