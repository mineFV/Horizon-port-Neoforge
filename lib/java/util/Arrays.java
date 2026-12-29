package java.util;

import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.DoubleBinaryOperator;
import java.util.function.IntBinaryOperator;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;
import java.util.function.IntToLongFunction;
import java.util.function.IntUnaryOperator;
import java.util.function.LongBinaryOperator;
import java.util.function.UnaryOperator;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * The model of java.util.Arrays: sorting (bottom-up merge sort for objects, introsort for primitives),
 * binary search, copying, equality, comparison, mismatch, formatting, hashing, asList, and streams/spliterators.
 */
public class Arrays {
    private Arrays() {}

    /** Allocates a fresh array with the same runtime class as prototype. Implemented natively by the translator. */
    static native Object[] newArrayLike(Object[] prototype, int length);

    static Object[] copyOfObjects(Object[] src, int newLength) {
        Object[] out = new Object[newLength];
        int n = Math.min(src.length, newLength);
        System.arraycopy(src, 0, out, 0, n);
        return out;
    }

    private static void verifyRange(int arrayLength, int fromIndex, int toIndex) {
        if (fromIndex > toIndex) {
            throw new IllegalArgumentException("fromIndex(".concat(Integer.toString(fromIndex))
                    .concat(") > toIndex(").concat(Integer.toString(toIndex)).concat(")"));
        }
        if (fromIndex < 0) {
            throw new ArrayIndexOutOfBoundsException("Array index out of range: ".concat(Integer.toString(fromIndex)));
        }
        if (toIndex > arrayLength) {
            throw new ArrayIndexOutOfBoundsException("Array index out of range: ".concat(Integer.toString(toIndex)));
        }
    }

    private static int maxDepth(int n) {
        return n <= 1 ? 0 : (31 - Integer.numberOfLeadingZeros(n)) * 2;
    }

    // ---- Primitive sorting (introsort: quicksort + heapsort fallback + insertion sort) ----

    public static void sort(int[] a) { sort(a, 0, a.length); }
    public static void sort(int[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        introSortInt(a, fromIndex, toIndex, maxDepth(toIndex - fromIndex));
    }

    private static void introSortInt(int[] a, int lo, int hi, int depth) {
        while (hi - lo > 16) {
            if (depth == 0) {
                heapSortInt(a, lo, hi);
                return;
            }
            depth--;
            int mid = (lo + hi) >>> 1;
            int pivot = median3(a[lo], a[mid], a[hi - 1]);
            int lt = lo, i = lo, gt = hi - 1;
            while (i <= gt) {
                int v = a[i];
                if (v < pivot) {
                    a[i++] = a[lt];
                    a[lt++] = v;
                } else if (v > pivot) {
                    a[i] = a[gt];
                    a[gt--] = v;
                } else {
                    i++;
                }
            }
            if (lt - lo < hi - gt - 1) {
                introSortInt(a, lo, lt, depth);
                lo = gt + 1;
            } else {
                introSortInt(a, gt + 1, hi, depth);
                hi = lt;
            }
        }
        for (int i = lo + 1; i < hi; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= lo && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    private static int median3(int x, int y, int z) {
        return x < y ? (y < z ? y : (x < z ? z : x)) : (x < z ? x : (y < z ? z : y));
    }

    private static void heapSortInt(int[] a, int lo, int hi) {
        int n = hi - lo;
        for (int i = (n >>> 1) - 1; i >= 0; i--) siftInt(a, lo, n, i);
        for (int end = n - 1; end > 0; end--) {
            int tmp = a[lo];
            a[lo] = a[lo + end];
            a[lo + end] = tmp;
            siftInt(a, lo, end, 0);
        }
    }

    private static void siftInt(int[] a, int base, int len, int root) {
        int val = a[base + root];
        int half = len >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            int right = child + 1;
            if (right < len && a[base + right] > a[base + child]) child = right;
            if (val >= a[base + child]) break;
            a[base + root] = a[base + child];
            root = child;
        }
        a[base + root] = val;
    }

    public static void sort(long[] a) { sort(a, 0, a.length); }
    public static void sort(long[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        introSortLong(a, fromIndex, toIndex, maxDepth(toIndex - fromIndex));
    }

    private static void introSortLong(long[] a, int lo, int hi, int depth) {
        while (hi - lo > 16) {
            if (depth == 0) {
                heapSortLong(a, lo, hi);
                return;
            }
            depth--;
            int mid = (lo + hi) >>> 1;
            long pivot = median3Long(a[lo], a[mid], a[hi - 1]);
            int lt = lo, i = lo, gt = hi - 1;
            while (i <= gt) {
                long v = a[i];
                if (v < pivot) {
                    a[i++] = a[lt];
                    a[lt++] = v;
                } else if (v > pivot) {
                    a[i] = a[gt];
                    a[gt--] = v;
                } else {
                    i++;
                }
            }
            if (lt - lo < hi - gt - 1) {
                introSortLong(a, lo, lt, depth);
                lo = gt + 1;
            } else {
                introSortLong(a, gt + 1, hi, depth);
                hi = lt;
            }
        }
        for (int i = lo + 1; i < hi; i++) {
            long key = a[i];
            int j = i - 1;
            while (j >= lo && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    private static long median3Long(long x, long y, long z) {
        return x < y ? (y < z ? y : (x < z ? z : x)) : (x < z ? x : (y < z ? z : y));
    }

    private static void heapSortLong(long[] a, int lo, int hi) {
        int n = hi - lo;
        for (int i = (n >>> 1) - 1; i >= 0; i--) siftLong(a, lo, n, i);
        for (int end = n - 1; end > 0; end--) {
            long tmp = a[lo];
            a[lo] = a[lo + end];
            a[lo + end] = tmp;
            siftLong(a, lo, end, 0);
        }
    }

    private static void siftLong(long[] a, int base, int len, int root) {
        long val = a[base + root];
        int half = len >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            int right = child + 1;
            if (right < len && a[base + right] > a[base + child]) child = right;
            if (val >= a[base + child]) break;
            a[base + root] = a[base + child];
            root = child;
        }
        a[base + root] = val;
    }

    public static void sort(short[] a) { sort(a, 0, a.length); }
    public static void sort(short[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        int n = toIndex - fromIndex;
        if (n < 2) return;
        for (int i = (n >>> 1) - 1; i >= 0; i--) siftShort(a, fromIndex, n, i);
        for (int end = n - 1; end > 0; end--) {
            short tmp = a[fromIndex];
            a[fromIndex] = a[fromIndex + end];
            a[fromIndex + end] = tmp;
            siftShort(a, fromIndex, end, 0);
        }
    }

    private static void siftShort(short[] a, int base, int len, int root) {
        short val = a[base + root];
        int half = len >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            int right = child + 1;
            if (right < len && a[base + right] > a[base + child]) child = right;
            if (val >= a[base + child]) break;
            a[base + root] = a[base + child];
            root = child;
        }
        a[base + root] = val;
    }

    public static void sort(char[] a) { sort(a, 0, a.length); }
    public static void sort(char[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        int n = toIndex - fromIndex;
        if (n < 2) return;
        for (int i = (n >>> 1) - 1; i >= 0; i--) siftChar(a, fromIndex, n, i);
        for (int end = n - 1; end > 0; end--) {
            char tmp = a[fromIndex];
            a[fromIndex] = a[fromIndex + end];
            a[fromIndex + end] = tmp;
            siftChar(a, fromIndex, end, 0);
        }
    }

    private static void siftChar(char[] a, int base, int len, int root) {
        char val = a[base + root];
        int half = len >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            int right = child + 1;
            if (right < len && a[base + right] > a[base + child]) child = right;
            if (val >= a[base + child]) break;
            a[base + root] = a[base + child];
            root = child;
        }
        a[base + root] = val;
    }

    public static void sort(byte[] a) { sort(a, 0, a.length); }
    public static void sort(byte[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        int n = toIndex - fromIndex;
        if (n < 2) return;
        if (n > 64) {
            int[] counts = new int[256];
            for (int i = fromIndex; i < toIndex; i++) counts[a[i] + 128]++;
            int pos = fromIndex;
            for (int b = 0; b < 256; b++) {
                int c = counts[b];
                byte v = (byte) (b - 128);
                while (c-- > 0) a[pos++] = v;
            }
            return;
        }
        for (int i = fromIndex + 1; i < toIndex; i++) {
            byte key = a[i];
            int j = i - 1;
            while (j >= fromIndex && a[j] > key) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = key;
        }
    }

    public static void sort(float[] a) { sort(a, 0, a.length); }
    public static void sort(float[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        int n = toIndex - fromIndex;
        if (n < 2) return;
        for (int i = (n >>> 1) - 1; i >= 0; i--) siftFloat(a, fromIndex, n, i);
        for (int end = n - 1; end > 0; end--) {
            float tmp = a[fromIndex];
            a[fromIndex] = a[fromIndex + end];
            a[fromIndex + end] = tmp;
            siftFloat(a, fromIndex, end, 0);
        }
    }

    private static void siftFloat(float[] a, int base, int len, int root) {
        float val = a[base + root];
        int half = len >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            int right = child + 1;
            if (right < len && Float.compare(a[base + right], a[base + child]) > 0) child = right;
            if (Float.compare(val, a[base + child]) >= 0) break;
            a[base + root] = a[base + child];
            root = child;
        }
        a[base + root] = val;
    }

    public static void sort(double[] a) { sort(a, 0, a.length); }
    public static void sort(double[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        int n = toIndex - fromIndex;
        if (n < 2) return;
        for (int i = (n >>> 1) - 1; i >= 0; i--) siftDouble(a, fromIndex, n, i);
        for (int end = n - 1; end > 0; end--) {
            double tmp = a[fromIndex];
            a[fromIndex] = a[fromIndex + end];
            a[fromIndex + end] = tmp;
            siftDouble(a, fromIndex, end, 0);
        }
    }

    private static void siftDouble(double[] a, int base, int len, int root) {
        double val = a[base + root];
        int half = len >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            int right = child + 1;
            if (right < len && Double.compare(a[base + right], a[base + child]) > 0) child = right;
            if (Double.compare(val, a[base + child]) >= 0) break;
            a[base + root] = a[base + child];
            root = child;
        }
        a[base + root] = val;
    }

    // ---- Stable object sorting (bottom-up merge sort with small-run insertion sort) ----

    public static void sort(Object[] a) { sort(a, 0, a.length); }
    public static void sort(Object[] a, int fromIndex, int toIndex) {
        verifyRange(a.length, fromIndex, toIndex);
        stableMergeSortNatural(a, fromIndex, toIndex);
    }

    public static <T> void sort(T[] a, Comparator<? super T> c) {
        if (c == null) sort((Object[]) a);
        else sort(a, 0, a.length, c);
    }

    public static <T> void sort(T[] a, int fromIndex, int toIndex, Comparator<? super T> c) {
        verifyRange(a.length, fromIndex, toIndex);
        if (c == null) {
            stableMergeSortNatural(a, fromIndex, toIndex);
            return;
        }
        stableMergeSortWith(a, fromIndex, toIndex, c);
    }

    @SuppressWarnings("unchecked")
    private static void stableMergeSortNatural(Object[] a, int from, int to) {
        int len = to - from;
        if (len < 2) return;
        final int runSize = 16;
        for (int start = from; start < to; start += runSize) {
            int end = Math.min(start + runSize, to);
            for (int i = start + 1; i < end; i++) {
                Object item = a[i];
                Comparable<Object> key = (Comparable<Object>) item;
                int j = i - 1;
                while (j >= start && key.compareTo(a[j]) < 0) {
                    a[j + 1] = a[j];
                    j--;
                }
                a[j + 1] = item;
            }
        }
        if (len <= runSize) return;
        Object[] scratch = new Object[len];
        for (int width = runSize; width < len; width <<= 1) {
            for (int lo = from; lo < to; lo += width << 1) {
                int mid = Math.min(lo + width, to);
                int hi = Math.min(mid + width, to);
                if (mid >= hi) continue;
                if (((Comparable<Object>) a[mid - 1]).compareTo(a[mid]) <= 0) continue;
                int left = lo, right = mid, dst = 0;
                while (left < mid && right < hi) {
                    if (((Comparable<Object>) a[right]).compareTo(a[left]) < 0) {
                        scratch[dst++] = a[right++];
                    } else {
                        scratch[dst++] = a[left++];
                    }
                }
                while (left < mid) scratch[dst++] = a[left++];
                System.arraycopy(scratch, 0, a, lo, dst);
            }
        }
    }

    private static <T> void stableMergeSortWith(T[] a, int from, int to, Comparator<? super T> cmp) {
        int len = to - from;
        if (len < 2) return;
        final int runSize = 16;
        for (int start = from; start < to; start += runSize) {
            int end = Math.min(start + runSize, to);
            for (int i = start + 1; i < end; i++) {
                T key = a[i];
                int j = i - 1;
                while (j >= start && cmp.compare(key, a[j]) < 0) {
                    a[j + 1] = a[j];
                    j--;
                }
                a[j + 1] = key;
            }
        }
        if (len <= runSize) return;
        Object[] scratch = new Object[len];
        for (int width = runSize; width < len; width <<= 1) {
            for (int lo = from; lo < to; lo += width << 1) {
                int mid = Math.min(lo + width, to);
                int hi = Math.min(mid + width, to);
                if (mid >= hi) continue;
                if (cmp.compare(a[mid - 1], a[mid]) <= 0) continue;
                int left = lo, right = mid, dst = 0;
                while (left < mid && right < hi) {
                    if (cmp.compare(a[right], a[left]) < 0) {
                        scratch[dst++] = a[right++];
                    } else {
                        scratch[dst++] = a[left++];
                    }
                }
                while (left < mid) scratch[dst++] = a[left++];
                System.arraycopy(scratch, 0, a, lo, dst);
            }
        }
    }

    public static void parallelSort(byte[] a) { sort(a); }
    public static void parallelSort(byte[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static void parallelSort(char[] a) { sort(a); }
    public static void parallelSort(char[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static void parallelSort(short[] a) { sort(a); }
    public static void parallelSort(short[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static void parallelSort(int[] a) { sort(a); }
    public static void parallelSort(int[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static void parallelSort(long[] a) { sort(a); }
    public static void parallelSort(long[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static void parallelSort(float[] a) { sort(a); }
    public static void parallelSort(float[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static void parallelSort(double[] a) { sort(a); }
    public static void parallelSort(double[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static <T extends Comparable<? super T>> void parallelSort(T[] a) { sort(a); }
    public static <T extends Comparable<? super T>> void parallelSort(T[] a, int fromIndex, int toIndex) { sort(a, fromIndex, toIndex); }
    public static <T> void parallelSort(T[] a, Comparator<? super T> cmp) { sort(a, cmp); }
    public static <T> void parallelSort(T[] a, int fromIndex, int toIndex, Comparator<? super T> cmp) { sort(a, fromIndex, toIndex, cmp); }

    // ---- parallelPrefix ----

    public static <T> void parallelPrefix(T[] array, BinaryOperator<T> op) {
        Objects.requireNonNull(op);
        for (int i = 1; i < array.length; i++) array[i] = op.apply(array[i - 1], array[i]);
    }

    public static <T> void parallelPrefix(T[] array, int fromIndex, int toIndex, BinaryOperator<T> op) {
        Objects.requireNonNull(op);
        verifyRange(array.length, fromIndex, toIndex);
        for (int i = fromIndex + 1; i < toIndex; i++) array[i] = op.apply(array[i - 1], array[i]);
    }

    public static void parallelPrefix(long[] array, LongBinaryOperator op) {
        Objects.requireNonNull(op);
        for (int i = 1; i < array.length; i++) array[i] = op.applyAsLong(array[i - 1], array[i]);
    }

    public static void parallelPrefix(long[] array, int fromIndex, int toIndex, LongBinaryOperator op) {
        Objects.requireNonNull(op);
        verifyRange(array.length, fromIndex, toIndex);
        for (int i = fromIndex + 1; i < toIndex; i++) array[i] = op.applyAsLong(array[i - 1], array[i]);
    }

    public static void parallelPrefix(double[] array, DoubleBinaryOperator op) {
        Objects.requireNonNull(op);
        for (int i = 1; i < array.length; i++) array[i] = op.applyAsDouble(array[i - 1], array[i]);
    }

    public static void parallelPrefix(double[] array, int fromIndex, int toIndex, DoubleBinaryOperator op) {
        Objects.requireNonNull(op);
        verifyRange(array.length, fromIndex, toIndex);
        for (int i = fromIndex + 1; i < toIndex; i++) array[i] = op.applyAsDouble(array[i - 1], array[i]);
    }

    public static void parallelPrefix(int[] array, IntBinaryOperator op) {
        Objects.requireNonNull(op);
        for (int i = 1; i < array.length; i++) array[i] = op.applyAsInt(array[i - 1], array[i]);
    }

    public static void parallelPrefix(int[] array, int fromIndex, int toIndex, IntBinaryOperator op) {
        Objects.requireNonNull(op);
        verifyRange(array.length, fromIndex, toIndex);
        for (int i = fromIndex + 1; i < toIndex; i++) array[i] = op.applyAsInt(array[i - 1], array[i]);
    }

    // ---- binarySearch ----

    public static int binarySearch(long[] a, long key) { return binarySearch(a, 0, a.length, key); }
    public static int binarySearch(long[] a, int fromIndex, int toIndex, long key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            long v = a[mid];
            if (v < key) lo = mid + 1;
            else if (v > key) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static int binarySearch(int[] a, int key) { return binarySearch(a, 0, a.length, key); }
    public static int binarySearch(int[] a, int fromIndex, int toIndex, int key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int v = a[mid];
            if (v < key) lo = mid + 1;
            else if (v > key) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static int binarySearch(short[] a, short key) { return binarySearch(a, 0, a.length, key); }
    public static int binarySearch(short[] a, int fromIndex, int toIndex, short key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            short v = a[mid];
            if (v < key) lo = mid + 1;
            else if (v > key) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static int binarySearch(char[] a, char key) { return binarySearch(a, 0, a.length, key); }
    public static int binarySearch(char[] a, int fromIndex, int toIndex, char key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            char v = a[mid];
            if (v < key) lo = mid + 1;
            else if (v > key) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static int binarySearch(byte[] a, byte key) { return binarySearch(a, 0, a.length, key); }
    public static int binarySearch(byte[] a, int fromIndex, int toIndex, byte key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            byte v = a[mid];
            if (v < key) lo = mid + 1;
            else if (v > key) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static int binarySearch(double[] a, double key) { return binarySearch(a, 0, a.length, key); }
    public static int binarySearch(double[] a, int fromIndex, int toIndex, double key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = Double.compare(a[mid], key);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static int binarySearch(float[] a, float key) { return binarySearch(a, 0, a.length, key); }
    public static int binarySearch(float[] a, int fromIndex, int toIndex, float key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = Float.compare(a[mid], key);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static int binarySearch(Object[] a, Object key) { return binarySearch(a, 0, a.length, key); }
    @SuppressWarnings("unchecked")
    public static int binarySearch(Object[] a, int fromIndex, int toIndex, Object key) {
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = ((Comparable<Object>) a[mid]).compareTo(key);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    public static <T> int binarySearch(T[] a, T key, Comparator<? super T> c) {
        return binarySearch(a, 0, a.length, key, c);
    }

    public static <T> int binarySearch(T[] a, int fromIndex, int toIndex, T key, Comparator<? super T> c) {
        if (c == null) return binarySearch(a, fromIndex, toIndex, (Object) key);
        verifyRange(a.length, fromIndex, toIndex);
        int lo = fromIndex, hi = toIndex - 1;
        while (lo <= hi) {
            int mid = (lo + hi) >>> 1;
            int cmp = c.compare(a[mid], key);
            if (cmp < 0) lo = mid + 1;
            else if (cmp > 0) hi = mid - 1;
            else return mid;
        }
        return -(lo + 1);
    }

    // ---- equals ----

    public static boolean equals(long[] a, long[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != a2[i]) return false;
        return true;
    }

    public static boolean equals(long[] a, int aFromIndex, int aToIndex, long[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return false;
        return true;
    }

    public static boolean equals(int[] a, int[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != a2[i]) return false;
        return true;
    }

    public static boolean equals(int[] a, int aFromIndex, int aToIndex, int[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return false;
        return true;
    }

    public static boolean equals(short[] a, short[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != a2[i]) return false;
        return true;
    }

    public static boolean equals(short[] a, int aFromIndex, int aToIndex, short[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return false;
        return true;
    }

    public static boolean equals(char[] a, char[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != a2[i]) return false;
        return true;
    }

    public static boolean equals(char[] a, int aFromIndex, int aToIndex, char[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return false;
        return true;
    }

    public static boolean equals(byte[] a, byte[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != a2[i]) return false;
        return true;
    }

    public static boolean equals(byte[] a, int aFromIndex, int aToIndex, byte[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return false;
        return true;
    }

    public static boolean equals(boolean[] a, boolean[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != a2[i]) return false;
        return true;
    }

    public static boolean equals(boolean[] a, int aFromIndex, int aToIndex, boolean[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return false;
        return true;
    }

    public static boolean equals(double[] a, double[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (Double.doubleToLongBits(a[i]) != Double.doubleToLongBits(a2[i])) return false;
        }
        return true;
    }

    public static boolean equals(double[] a, int aFromIndex, int aToIndex, double[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) {
            if (Double.doubleToLongBits(a[aFromIndex + i]) != Double.doubleToLongBits(b[bFromIndex + i])) return false;
        }
        return true;
    }

    public static boolean equals(float[] a, float[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (Float.floatToIntBits(a[i]) != Float.floatToIntBits(a2[i])) return false;
        }
        return true;
    }

    public static boolean equals(float[] a, int aFromIndex, int aToIndex, float[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) {
            if (Float.floatToIntBits(a[aFromIndex + i]) != Float.floatToIntBits(b[bFromIndex + i])) return false;
        }
        return true;
    }

    public static boolean equals(Object[] a, Object[] a2) {
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (!Objects.equals(a[i], a2[i])) return false;
        return true;
    }

    public static boolean equals(Object[] a, int aFromIndex, int aToIndex, Object[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (!Objects.equals(a[aFromIndex + i], b[bFromIndex + i])) return false;
        return true;
    }

    public static <T> boolean equals(T[] a, T[] a2, Comparator<? super T> cmp) {
        Objects.requireNonNull(cmp);
        if (a == a2) return true;
        if (a == null || a2 == null || a.length != a2.length) return false;
        for (int i = 0; i < a.length; i++) if (cmp.compare(a[i], a2[i]) != 0) return false;
        return true;
    }

    public static <T> boolean equals(T[] a, int aFromIndex, int aToIndex, T[] b, int bFromIndex, int bToIndex, Comparator<? super T> cmp) {
        Objects.requireNonNull(cmp);
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int len = aToIndex - aFromIndex;
        if (len != bToIndex - bFromIndex) return false;
        for (int i = 0; i < len; i++) if (cmp.compare(a[aFromIndex + i], b[bFromIndex + i]) != 0) return false;
        return true;
    }

    // ---- fill ----

    public static void fill(long[] a, long val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(long[] a, int fromIndex, int toIndex, long val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(int[] a, int val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(int[] a, int fromIndex, int toIndex, int val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(short[] a, short val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(short[] a, int fromIndex, int toIndex, short val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(char[] a, char val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(char[] a, int fromIndex, int toIndex, char val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(byte[] a, byte val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(byte[] a, int fromIndex, int toIndex, byte val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(boolean[] a, boolean val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(boolean[] a, int fromIndex, int toIndex, boolean val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(double[] a, double val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(double[] a, int fromIndex, int toIndex, double val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(float[] a, float val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(float[] a, int fromIndex, int toIndex, float val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    public static void fill(Object[] a, Object val) { for (int i = 0; i < a.length; i++) a[i] = val; }
    public static void fill(Object[] a, int fromIndex, int toIndex, Object val) {
        verifyRange(a.length, fromIndex, toIndex);
        for (int i = fromIndex; i < toIndex; i++) a[i] = val;
    }

    // ---- copyOf / copyOfRange ----

    @SuppressWarnings("unchecked")
    public static <T> T[] copyOf(T[] original, int newLength) {
        if (newLength < 0) throw new NegativeArraySizeException(Integer.toString(newLength));
        T[] out = (T[]) newArrayLike(original, newLength);
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    @SuppressWarnings("unchecked")
    public static <T, U> T[] copyOf(U[] original, int newLength, Class<? extends T[]> newType) {
        if (newLength < 0) throw new NegativeArraySizeException(Integer.toString(newLength));
        T[] out;
        if (newType == (Object) Object[].class) {
            out = (T[]) new Object[newLength];
        } else if (newType == (Object) original.getClass()) {
            out = (T[]) newArrayLike(original, newLength);
        } else {
            throw new UnsupportedOperationException("Arrays.copyOf to a different array class isn't modelled");
        }
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static byte[] copyOf(byte[] original, int newLength) {
        byte[] out = new byte[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static short[] copyOf(short[] original, int newLength) {
        short[] out = new short[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static int[] copyOf(int[] original, int newLength) {
        int[] out = new int[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static long[] copyOf(long[] original, int newLength) {
        long[] out = new long[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static char[] copyOf(char[] original, int newLength) {
        char[] out = new char[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static float[] copyOf(float[] original, int newLength) {
        float[] out = new float[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static double[] copyOf(double[] original, int newLength) {
        double[] out = new double[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    public static boolean[] copyOf(boolean[] original, int newLength) {
        boolean[] out = new boolean[newLength];
        System.arraycopy(original, 0, out, 0, Math.min(original.length, newLength));
        return out;
    }

    private static int rangeLength(int from, int to) {
        int len = to - from;
        if (len < 0) {
            throw new IllegalArgumentException(Integer.toString(from).concat(" > ").concat(Integer.toString(to)));
        }
        return len;
    }

    @SuppressWarnings("unchecked")
    public static <T> T[] copyOfRange(T[] original, int from, int to) {
        int len = rangeLength(from, to);
        T[] out = (T[]) newArrayLike(original, len);
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    @SuppressWarnings("unchecked")
    public static <T, U> T[] copyOfRange(U[] original, int from, int to, Class<? extends T[]> newType) {
        int len = rangeLength(from, to);
        T[] out;
        if (newType == (Object) Object[].class) {
            out = (T[]) new Object[len];
        } else if (newType == (Object) original.getClass()) {
            out = (T[]) newArrayLike(original, len);
        } else {
            throw new UnsupportedOperationException("Arrays.copyOfRange to a different array class isn't modelled");
        }
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static byte[] copyOfRange(byte[] original, int from, int to) {
        int len = rangeLength(from, to);
        byte[] out = new byte[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static short[] copyOfRange(short[] original, int from, int to) {
        int len = rangeLength(from, to);
        short[] out = new short[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static int[] copyOfRange(int[] original, int from, int to) {
        int len = rangeLength(from, to);
        int[] out = new int[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static long[] copyOfRange(long[] original, int from, int to) {
        int len = rangeLength(from, to);
        long[] out = new long[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static char[] copyOfRange(char[] original, int from, int to) {
        int len = rangeLength(from, to);
        char[] out = new char[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static float[] copyOfRange(float[] original, int from, int to) {
        int len = rangeLength(from, to);
        float[] out = new float[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static double[] copyOfRange(double[] original, int from, int to) {
        int len = rangeLength(from, to);
        double[] out = new double[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    public static boolean[] copyOfRange(boolean[] original, int from, int to) {
        int len = rangeLength(from, to);
        boolean[] out = new boolean[len];
        System.arraycopy(original, from, out, 0, Math.min(original.length - from, len));
        return out;
    }

    // ---- asList ----

    @SafeVarargs
    public static <T> List<T> asList(T... a) {
        return new FixedArrayList<>(a);
    }

    private static final class FixedArrayList<E> extends AbstractList<E> implements RandomAccess, java.io.Serializable {
        private final E[] backing;

        FixedArrayList(E[] array) {
            this.backing = Objects.requireNonNull(array);
        }

        @Override public int size() { return backing.length; }

        @Override
        public Object[] toArray() {
            return copyOfObjects(backing, backing.length);
        }

        @Override
        @SuppressWarnings("unchecked")
        public <T> T[] toArray(T[] a) {
            int n = backing.length;
            T[] out = a.length >= n ? a : (T[]) newArrayLike(a, n);
            System.arraycopy(backing, 0, out, 0, n);
            if (out.length > n) out[n] = null;
            return out;
        }

        @Override
        public E get(int index) {
            return backing[index];
        }

        @Override
        public E set(int index, E element) {
            E old = backing[index];
            backing[index] = element;
            return old;
        }

        @Override
        public int indexOf(Object o) {
            if (o == null) {
                for (int i = 0; i < backing.length; i++) if (backing[i] == null) return i;
            } else {
                for (int i = 0; i < backing.length; i++) if (o.equals(backing[i])) return i;
            }
            return -1;
        }

        @Override
        public boolean contains(Object o) {
            return indexOf(o) >= 0;
        }

        @Override
        public Spliterator<E> spliterator() {
            return Spliterators.spliterator(backing, Spliterator.ORDERED);
        }

        @Override
        public void forEach(Consumer<? super E> action) {
            Objects.requireNonNull(action);
            for (E e : backing) action.accept(e);
        }

        @Override
        public void replaceAll(UnaryOperator<E> operator) {
            Objects.requireNonNull(operator);
            for (int i = 0; i < backing.length; i++) backing[i] = operator.apply(backing[i]);
        }

        @Override
        public void sort(Comparator<? super E> c) {
            Arrays.sort(backing, c);
        }
    }

    // ---- hashCode / deepHashCode / deepEquals ----

    public static int hashCode(long[] a) {
        if (a == null) return 0;
        int h = 1;
        for (long v : a) h = 31 * h + Long.hashCode(v);
        return h;
    }

    public static int hashCode(int[] a) {
        if (a == null) return 0;
        int h = 1;
        for (int v : a) h = 31 * h + v;
        return h;
    }

    public static int hashCode(short[] a) {
        if (a == null) return 0;
        int h = 1;
        for (short v : a) h = 31 * h + v;
        return h;
    }

    public static int hashCode(char[] a) {
        if (a == null) return 0;
        int h = 1;
        for (char v : a) h = 31 * h + v;
        return h;
    }

    public static int hashCode(byte[] a) {
        if (a == null) return 0;
        int h = 1;
        for (byte v : a) h = 31 * h + v;
        return h;
    }

    public static int hashCode(boolean[] a) {
        if (a == null) return 0;
        int h = 1;
        for (boolean v : a) h = 31 * h + (v ? 1231 : 1237);
        return h;
    }

    public static int hashCode(float[] a) {
        if (a == null) return 0;
        int h = 1;
        for (float v : a) h = 31 * h + Float.floatToIntBits(v);
        return h;
    }

    public static int hashCode(double[] a) {
        if (a == null) return 0;
        int h = 1;
        for (double v : a) h = 31 * h + Long.hashCode(Double.doubleToLongBits(v));
        return h;
    }

    public static int hashCode(Object[] a) {
        if (a == null) return 0;
        int h = 1;
        for (Object v : a) h = 31 * h + (v == null ? 0 : v.hashCode());
        return h;
    }

    public static int deepHashCode(Object[] a) {
        if (a == null) return 0;
        int h = 1;
        for (Object elem : a) {
            int part;
            if (elem == null) part = 0;
            else if (elem instanceof Object[] arr) part = deepHashCode(arr);
            else if (elem instanceof byte[] arr) part = hashCode(arr);
            else if (elem instanceof short[] arr) part = hashCode(arr);
            else if (elem instanceof int[] arr) part = hashCode(arr);
            else if (elem instanceof long[] arr) part = hashCode(arr);
            else if (elem instanceof char[] arr) part = hashCode(arr);
            else if (elem instanceof float[] arr) part = hashCode(arr);
            else if (elem instanceof double[] arr) part = hashCode(arr);
            else if (elem instanceof boolean[] arr) part = hashCode(arr);
            else part = elem.hashCode();
            h = 31 * h + part;
        }
        return h;
    }

    public static boolean deepEquals(Object[] a1, Object[] a2) {
        if (a1 == a2) return true;
        if (a1 == null || a2 == null || a1.length != a2.length) return false;
        for (int i = 0; i < a1.length; i++) {
            if (!deepEquals0(a1[i], a2[i])) return false;
        }
        return true;
    }

    static boolean deepEquals0(Object e1, Object e2) {
        if (e1 == e2) return true;
        if (e1 == null || e2 == null) return false;
        if (e1 instanceof Object[] a1 && e2 instanceof Object[] a2) return deepEquals(a1, a2);
        if (e1 instanceof byte[] a1 && e2 instanceof byte[] a2) return equals(a1, a2);
        if (e1 instanceof short[] a1 && e2 instanceof short[] a2) return equals(a1, a2);
        if (e1 instanceof int[] a1 && e2 instanceof int[] a2) return equals(a1, a2);
        if (e1 instanceof long[] a1 && e2 instanceof long[] a2) return equals(a1, a2);
        if (e1 instanceof char[] a1 && e2 instanceof char[] a2) return equals(a1, a2);
        if (e1 instanceof float[] a1 && e2 instanceof float[] a2) return equals(a1, a2);
        if (e1 instanceof double[] a1 && e2 instanceof double[] a2) return equals(a1, a2);
        if (e1 instanceof boolean[] a1 && e2 instanceof boolean[] a2) return equals(a1, a2);
        return e1.equals(e2);
    }

    // ---- toString / deepToString ----

    public static String toString(long[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(int[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(short[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(char[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(byte[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(boolean[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(float[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(double[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(a[0]);
        for (int i = 1; i < a.length; i++) out.append(", ").append(a[i]);
        return out.append(']').toString();
    }

    public static String toString(Object[] a) {
        if (a == null) return "null";
        if (a.length == 0) return "[]";
        StringBuilder out = new StringBuilder();
        out.append('[').append(String.valueOf(a[0]));
        for (int i = 1; i < a.length; i++) out.append(", ").append(String.valueOf(a[i]));
        return out.append(']').toString();
    }

    public static String deepToString(Object[] a) {
        if (a == null) return "null";
        StringBuilder out = new StringBuilder();
        formatDeepArray(a, out, new IdentityHashMap<>());
        return out.toString();
    }

    private static void formatDeepArray(Object[] a, StringBuilder out, IdentityHashMap<Object[], Boolean> seen) {
        if (a.length == 0) {
            out.append("[]");
            return;
        }
        seen.put(a, Boolean.TRUE);
        out.append('[');
        for (int i = 0; i < a.length; i++) {
            if (i > 0) out.append(", ");
            Object elem = a[i];
            if (elem == null) out.append("null");
            else if (elem instanceof Object[] nested) {
                if (seen.containsKey(nested)) out.append("[...]");
                else formatDeepArray(nested, out, seen);
            } else if (elem instanceof byte[] arr) out.append(toString(arr));
            else if (elem instanceof short[] arr) out.append(toString(arr));
            else if (elem instanceof int[] arr) out.append(toString(arr));
            else if (elem instanceof long[] arr) out.append(toString(arr));
            else if (elem instanceof char[] arr) out.append(toString(arr));
            else if (elem instanceof float[] arr) out.append(toString(arr));
            else if (elem instanceof double[] arr) out.append(toString(arr));
            else if (elem instanceof boolean[] arr) out.append(toString(arr));
            else out.append(elem.toString());
        }
        out.append(']');
        seen.remove(a);
    }

    // ---- setAll / parallelSetAll ----

    public static <T> void setAll(T[] array, IntFunction<? extends T> generator) {
        Objects.requireNonNull(generator);
        for (int i = 0; i < array.length; i++) array[i] = generator.apply(i);
    }

    public static <T> void parallelSetAll(T[] array, IntFunction<? extends T> generator) {
        setAll(array, generator);
    }

    public static void setAll(int[] array, IntUnaryOperator generator) {
        Objects.requireNonNull(generator);
        for (int i = 0; i < array.length; i++) array[i] = generator.applyAsInt(i);
    }

    public static void parallelSetAll(int[] array, IntUnaryOperator generator) {
        setAll(array, generator);
    }

    public static void setAll(long[] array, IntToLongFunction generator) {
        Objects.requireNonNull(generator);
        for (int i = 0; i < array.length; i++) array[i] = generator.applyAsLong(i);
    }

    public static void parallelSetAll(long[] array, IntToLongFunction generator) {
        setAll(array, generator);
    }

    public static void setAll(double[] array, IntToDoubleFunction generator) {
        Objects.requireNonNull(generator);
        for (int i = 0; i < array.length; i++) array[i] = generator.applyAsDouble(i);
    }

    public static void parallelSetAll(double[] array, IntToDoubleFunction generator) {
        setAll(array, generator);
    }

    // ---- spliterator / stream ----

    public static <T> Spliterator<T> spliterator(T[] array) {
        return Spliterators.spliterator(array, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static <T> Spliterator<T> spliterator(T[] array, int startInclusive, int endExclusive) {
        return Spliterators.spliterator(array, startInclusive, endExclusive, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static Spliterator.OfInt spliterator(int[] array) {
        return Spliterators.spliterator(array, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static Spliterator.OfInt spliterator(int[] array, int startInclusive, int endExclusive) {
        return Spliterators.spliterator(array, startInclusive, endExclusive, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static Spliterator.OfLong spliterator(long[] array) {
        return Spliterators.spliterator(array, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static Spliterator.OfLong spliterator(long[] array, int startInclusive, int endExclusive) {
        return Spliterators.spliterator(array, startInclusive, endExclusive, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static Spliterator.OfDouble spliterator(double[] array) {
        return Spliterators.spliterator(array, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static Spliterator.OfDouble spliterator(double[] array, int startInclusive, int endExclusive) {
        return Spliterators.spliterator(array, startInclusive, endExclusive, Spliterator.ORDERED | Spliterator.IMMUTABLE);
    }

    public static <T> Stream<T> stream(T[] array) {
        return stream(array, 0, array.length);
    }

    public static <T> Stream<T> stream(T[] array, int startInclusive, int endExclusive) {
        return StreamSupport.stream(spliterator(array, startInclusive, endExclusive), false);
    }

    public static IntStream stream(int[] array) {
        return stream(array, 0, array.length);
    }

    public static IntStream stream(int[] array, int startInclusive, int endExclusive) {
        return StreamSupport.intStream(spliterator(array, startInclusive, endExclusive), false);
    }

    public static LongStream stream(long[] array) {
        return stream(array, 0, array.length);
    }

    public static LongStream stream(long[] array, int startInclusive, int endExclusive) {
        return StreamSupport.longStream(spliterator(array, startInclusive, endExclusive), false);
    }

    public static DoubleStream stream(double[] array) {
        return stream(array, 0, array.length);
    }

    public static DoubleStream stream(double[] array, int startInclusive, int endExclusive) {
        return StreamSupport.doubleStream(spliterator(array, startInclusive, endExclusive), false);
    }

    // ---- compare / compareUnsigned ----

    public static int compare(boolean[] a, boolean[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(boolean[] a, int aFromIndex, int aToIndex, boolean[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Boolean.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compare(byte[] a, byte[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(byte[] a, int aFromIndex, int aToIndex, byte[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Byte.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compareUnsigned(byte[] a, byte[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compareUnsigned(a, 0, a.length, b, 0, b.length);
    }

    public static int compareUnsigned(byte[] a, int aFromIndex, int aToIndex, byte[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Integer.compare(a[aFromIndex + i] & 0xff, b[bFromIndex + i] & 0xff);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compare(short[] a, short[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(short[] a, int aFromIndex, int aToIndex, short[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Short.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compareUnsigned(short[] a, short[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compareUnsigned(a, 0, a.length, b, 0, b.length);
    }

    public static int compareUnsigned(short[] a, int aFromIndex, int aToIndex, short[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Integer.compare(a[aFromIndex + i] & 0xffff, b[bFromIndex + i] & 0xffff);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compare(char[] a, char[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(char[] a, int aFromIndex, int aToIndex, char[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Character.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compare(int[] a, int[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(int[] a, int aFromIndex, int aToIndex, int[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Integer.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compareUnsigned(int[] a, int[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compareUnsigned(a, 0, a.length, b, 0, b.length);
    }

    public static int compareUnsigned(int[] a, int aFromIndex, int aToIndex, int[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Integer.compareUnsigned(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compare(long[] a, long[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(long[] a, int aFromIndex, int aToIndex, long[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Long.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compareUnsigned(long[] a, long[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compareUnsigned(a, 0, a.length, b, 0, b.length);
    }

    public static int compareUnsigned(long[] a, int aFromIndex, int aToIndex, long[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Long.compareUnsigned(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compare(float[] a, float[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(float[] a, int aFromIndex, int aToIndex, float[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Float.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static int compare(double[] a, double[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static int compare(double[] a, int aFromIndex, int aToIndex, double[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = Double.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static <T extends Comparable<? super T>> int compare(T[] a, T[] b) {
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length);
    }

    public static <T extends Comparable<? super T>> int compare(T[] a, int aFromIndex, int aToIndex, T[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            T x = a[aFromIndex + i], y = b[bFromIndex + i];
            if (x == y) continue;
            if (x == null) return -1;
            if (y == null) return 1;
            int c = x.compareTo(y);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    public static <T> int compare(T[] a, T[] b, Comparator<? super T> cmp) {
        Objects.requireNonNull(cmp);
        if (a == b) return 0;
        if (a == null) return -1;
        if (b == null) return 1;
        return compare(a, 0, a.length, b, 0, b.length, cmp);
    }

    public static <T> int compare(T[] a, int aFromIndex, int aToIndex, T[] b, int bFromIndex, int bToIndex, Comparator<? super T> cmp) {
        Objects.requireNonNull(cmp);
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            int c = cmp.compare(a[aFromIndex + i], b[bFromIndex + i]);
            if (c != 0) return c;
        }
        return alen - blen;
    }

    // ---- mismatch ----

    public static int mismatch(boolean[] a, boolean[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(boolean[] a, int aFromIndex, int aToIndex, boolean[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return i;
        return alen != blen ? lim : -1;
    }

    public static int mismatch(byte[] a, byte[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(byte[] a, int aFromIndex, int aToIndex, byte[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return i;
        return alen != blen ? lim : -1;
    }

    public static int mismatch(char[] a, char[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(char[] a, int aFromIndex, int aToIndex, char[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return i;
        return alen != blen ? lim : -1;
    }

    public static int mismatch(short[] a, short[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(short[] a, int aFromIndex, int aToIndex, short[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return i;
        return alen != blen ? lim : -1;
    }

    public static int mismatch(int[] a, int[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(int[] a, int aFromIndex, int aToIndex, int[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return i;
        return alen != blen ? lim : -1;
    }

    public static int mismatch(long[] a, long[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(long[] a, int aFromIndex, int aToIndex, long[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (a[aFromIndex + i] != b[bFromIndex + i]) return i;
        return alen != blen ? lim : -1;
    }

    public static int mismatch(float[] a, float[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(float[] a, int aFromIndex, int aToIndex, float[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            if (Float.floatToIntBits(a[aFromIndex + i]) != Float.floatToIntBits(b[bFromIndex + i])) return i;
        }
        return alen != blen ? lim : -1;
    }

    public static int mismatch(double[] a, double[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(double[] a, int aFromIndex, int aToIndex, double[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) {
            if (Double.doubleToLongBits(a[aFromIndex + i]) != Double.doubleToLongBits(b[bFromIndex + i])) return i;
        }
        return alen != blen ? lim : -1;
    }

    public static int mismatch(Object[] a, Object[] b) {
        return mismatch(a, 0, a.length, b, 0, b.length);
    }

    public static int mismatch(Object[] a, int aFromIndex, int aToIndex, Object[] b, int bFromIndex, int bToIndex) {
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (!Objects.equals(a[aFromIndex + i], b[bFromIndex + i])) return i;
        return alen != blen ? lim : -1;
    }

    public static <T> int mismatch(T[] a, T[] b, Comparator<? super T> cmp) {
        Objects.requireNonNull(cmp);
        return mismatch(a, 0, a.length, b, 0, b.length, cmp);
    }

    public static <T> int mismatch(T[] a, int aFromIndex, int aToIndex, T[] b, int bFromIndex, int bToIndex, Comparator<? super T> cmp) {
        Objects.requireNonNull(cmp);
        verifyRange(a.length, aFromIndex, aToIndex);
        verifyRange(b.length, bFromIndex, bToIndex);
        int alen = aToIndex - aFromIndex, blen = bToIndex - bFromIndex;
        int lim = Math.min(alen, blen);
        for (int i = 0; i < lim; i++) if (cmp.compare(a[aFromIndex + i], b[bFromIndex + i]) != 0) return i;
        return alen != blen ? lim : -1;
    }
}
