package judge;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.Comparator;
import java.util.Dictionary;
import java.util.Enumeration;
import java.util.EventObject;
import java.util.Hashtable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.OptionalLong;
import java.util.Stack;
import java.util.StringTokenizer;
import java.util.Vector;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.BinaryOperator;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import java.util.function.DoublePredicate;
import java.util.function.DoubleUnaryOperator;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntPredicate;
import java.util.function.IntUnaryOperator;
import java.util.function.LongConsumer;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

public final class Old {
    private static final int KINDS = 52;

    private Old() {}

    @FunctionalInterface
    private interface Action {
        Object run() throws Exception;
    }

    private static final class Rng {
        private long s;

        Rng(int seed) {
            this.s = ((long) seed * 0x9E3779B97F4A7C15L) ^ 0xBF58476D1CE4E5B9L;
        }

        long nextLong() {
            long z = (s += 0x9E3779B97F4A7C15L);
            z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
            z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
            return z ^ (z >>> 31);
        }

        int nextInt(int bound) {
            return Math.floorMod(nextLong(), bound);
        }

        int range(int lo, int hi) {
            return lo + nextInt(hi - lo + 1);
        }

        boolean nextBool() {
            return (nextLong() & 1L) != 0;
        }

        <T> T pick(T[] arr) {
            return arr[nextInt(arr.length)];
        }
    }

    private static void rec(StringBuilder sb, String tag, Action act) {
        sb.append(tag).append('=');
        try {
            Object v = act.run();
            sb.append(v);
        } catch (Throwable t) {
            sb.append("EXC:").append(t.getClass().getSimpleName());
        }
        sb.append('\n');
    }

    private static String dbl(double d) {
        return Double.toString(d) + "[" + Long.toHexString(Double.doubleToLongBits(d)) + "]";
    }

    private static String flt(float f) {
        return Float.toString(f) + "[" + Integer.toHexString(Float.floatToIntBits(f)) + "]";
    }

    private static double randDouble(Rng r) {
        double[] specials = {0.0, -0.0, 1.0, -1.0, 0.5, -0.5, 2.5, -2.5, Math.PI, -Math.PI,
                Double.MIN_VALUE, Double.MIN_NORMAL, Double.MAX_VALUE, -Double.MAX_VALUE,
                Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1e-10, 1e10};
        if (r.nextBool()) return specials[r.nextInt(specials.length)];
        return r.range(-1000, 1000) / 17.0;
    }

    private static float randFloat(Rng r) {
        float[] specials = {0.0f, -0.0f, 1.0f, -1.0f, 0.5f, -0.5f, 2.5f, -2.5f,
                Float.MIN_VALUE, Float.MIN_NORMAL, Float.MAX_VALUE, -Float.MAX_VALUE,
                Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY};
        if (r.nextBool()) return specials[r.nextInt(specials.length)];
        return r.range(-1000, 1000) / 13.0f;
    }

    public static String run(int n) {
        Rng r = new Rng(n);
        StringBuilder sb = new StringBuilder(1024);
        int kind = Math.floorMod(n, KINDS);
        sb.append("k=").append(kind).append('\n');

        switch (kind) {
            case 0 -> { // Hashtable & Dictionary full API
                Hashtable<String, Integer> ht = new Hashtable<>(4, 0.75f);
                Dictionary<String, Integer> dict = ht;
                dict.put("a", 1);
                dict.put("b", 2);
                ht.putIfAbsent("a", 99);
                ht.putIfAbsent("c", 3);
                ht.replace("b", 2, 20);
                ht.replace("b", 21);
                ht.computeIfAbsent("d", k -> 4);
                ht.computeIfPresent("d", (k, v) -> v + 10);
                ht.compute("e", (k, v) -> v == null ? 5 : v);
                ht.merge("e", 5, Integer::sum);
                List<String> ks = new ArrayList<>();
                Enumeration<String> ke = dict.keys();
                while (ke.hasMoreElements()) ks.add(ke.nextElement());
                Collections.sort(ks);
                List<Integer> es = new ArrayList<>();
                Enumeration<Integer> ee = dict.elements();
                while (ee.hasMoreElements()) es.add(ee.nextElement());
                Collections.sort(es);
                rec(sb, "ht", () -> dict.size() + "," + dict.isEmpty() + "," + dict.get("a") + "|ks=" + ks + "|es=" + es
                        + "|cont=" + ht.contains(21) + "," + ht.containsValue(14) + "," + ht.containsKey("c")
                        + "|def=" + ht.getOrDefault("z", -1) + "|h=" + ht.hashCode());
                @SuppressWarnings("unchecked")
                Hashtable<String, Integer> cl = (Hashtable<String, Integer>) ht.clone();
                cl.putAll(Map.of("m", 7));
                int hk = 0; for (Enumeration<String> e = cl.keys(); e.hasMoreElements(); e.nextElement()) hk++;
                int he = 0; for (Enumeration<Integer> e = cl.elements(); e.hasMoreElements(); e.nextElement()) he++;
                int hkF = hk, heF = he;
                rec(sb, "cl", () -> cl.equals(ht) + "," + cl.remove("m") + "," + cl.remove("a", 2) + "," + cl.remove("a", 1) + "," + dict.remove("z") + "|" + hkF + "," + heF);
                cl.replaceAll((k, v) -> v * 2);
                List<String> fe = new ArrayList<>();
                cl.forEach((k, v) -> fe.add(k + "=" + v));
                Collections.sort(fe);
                rec(sb, "fe", () -> fe + "|ksSz=" + cl.keySet().size() + "|vsSz=" + cl.values().size() + "|esSz=" + cl.entrySet().size());
                cl.clear();
                rec(sb, "clr", () -> cl.isEmpty() + "|mCtor=" + new Hashtable<>(Map.of("k", 1)).get("k"));
                rec(sb, "n1", () -> ht.put(null, 1));
                rec(sb, "n2", () -> ht.put("x", null));
                rec(sb, "badCap", () -> new Hashtable<String, Integer>(-1));
            }
            case 1 -> { // EventObject, Vector, Stack
                EventObject ev = new EventObject("src-" + r.range(1, 99));
                rec(sb, "ev", () -> ev.getSource() + "|" + ev);
                rec(sb, "evNull", () -> new EventObject(null));
                Vector<String> v = new Vector<>(2, 3);
                v.addElement("a"); v.addElement("b"); v.insertElementAt("x", 1);
                v.add("c"); v.add(0, "0"); v.setElementAt("B", 3);
                Object[] copy = new Object[v.size()];
                v.copyInto(copy);
                v.ensureCapacity(10);
                int cap1 = v.capacity();
                v.trimToSize();
                int cap2 = v.capacity();
                rec(sb, "vec", () -> v + "|fe=" + v.firstElement() + "|le=" + v.lastElement() + "|e2=" + v.elementAt(2)
                        + "|idx=" + v.indexOf("B") + "," + v.indexOf("B", 4) + "," + v.lastIndexOf("B") + "," + v.lastIndexOf("B", 2)
                        + "|cap=" + cap1 + "->" + cap2 + "|cp=" + Arrays.toString(copy));
                v.removeElement("x"); v.removeElementAt(0); v.setSize(5);
                v.set(4, "E");
                int ec = 0; for (Enumeration<String> ve = v.elements(); ve.hasMoreElements(); ve.nextElement()) ec++;
                int ecF = ec;
                rec(sb, "vec2", () -> v + "|eq=" + v.equals(v.clone()) + "|h=" + v.hashCode() + "|g=" + v.get(4)
                        + "|c=" + v.contains("E") + "," + v.containsAll(List.of("E")) + "|emp=" + v.isEmpty()
                        + "|ta=" + v.toArray().length + "," + v.toArray(new String[0]).length + "|ec=" + ecF);
                v.remove("E"); v.remove(0); v.addAll(List.of("p", "q"));
                List<String> vfe = new ArrayList<>();
                v.forEach(vfe::add);
                rec(sb, "vec3", () -> vfe + "|it=" + v.iterator().next() + "|li=" + v.listIterator().next() + "|sp=" + v.spliterator().estimateSize());
                v.clear();
                v.removeAllElements();
                Stack<Integer> st = new Stack<>();
                rec(sb, "st0", () -> st.empty());
                st.push(10); st.push(20); st.push(30);
                rec(sb, "st1", () -> st.peek() + "|srch=" + st.search(30) + "," + st.search(10) + "," + st.search(99)
                        + "|pop=" + st.pop() + "," + st.pop() + "," + st.pop() + "|emp=" + st.empty());
                rec(sb, "stEmp", () -> st.pop());
            }
            case 2 -> { // BitSet & StringTokenizer full API
                BitSet a = new BitSet(16);
                a.set(0); a.set(3); a.set(5, 9); a.set(12, true); a.set(14, 16, true); a.flip(6); a.flip(10, 14);
                BitSet b = BitSet.valueOf(new byte[]{0x55, 0x0F});
                BitSet c = BitSet.valueOf(new long[]{0xF0F0L});
                BitSet d = BitSet.valueOf(ByteBuffer.wrap(new byte[]{0x03}));
                BitSet e = BitSet.valueOf(LongBuffer.wrap(new long[]{0x05L}));
                rec(sb, "bs", () -> a + "|g0=" + a.get(0) + "|len=" + a.length() + "|card=" + a.cardinality() + "|emp=" + a.isEmpty()
                        + "|ns=" + a.nextSetBit(4) + "|nc=" + a.nextClearBit(5)
                        + "|ps=" + a.previousSetBit(11) + "|pc=" + a.previousClearBit(8)
                        + "|sub=" + a.get(3, 10) + "|int=" + a.intersects(b)
                        + "|ba=" + Arrays.toString(a.toByteArray()) + "|la=" + Arrays.toString(a.toLongArray()));
                BitSet cl = (BitSet) a.clone();
                cl.and(b); cl.or(d); cl.xor(e); cl.andNot(c);
                rec(sb, "ops", () -> cl + "|str=" + cl.stream().boxed().toList() + "|eq=" + a.equals(a.clone()) + "|h=" + a.hashCode());
                a.clear(5, 8); a.clear(0); a.clear();
                rec(sb, "clr", () -> a.isEmpty() + "," + a.length());
                StringTokenizer st1 = new StringTokenizer("a b\tc\nd");
                StringTokenizer st2 = new StringTokenizer("x:y;z", ":;", true);
                List<String> t1 = new ArrayList<>();
                int cnt1 = st1.countTokens();
                while (st1.hasMoreTokens()) t1.add(st1.nextToken());
                List<Object> t2 = new ArrayList<>();
                while (st2.hasMoreElements()) t2.add(st2.nextElement());
                StringTokenizer st3 = new StringTokenizer("a-b+c", "-");
                rec(sb, "tok", () -> cnt1 + ":" + t1 + "|" + t2 + "|chg=" + st3.nextToken() + "," + st3.nextToken("+"));
                rec(sb, "tokE", () -> st1.nextToken());
            }
            case 3 -> { // StringBuffer constructors, capacity, append, insert, delete, replace, reverse, repeat
                StringBuffer sb1 = new StringBuffer("Hello");
                sb1.append(' ').append("World").append((Object) "!").append((CharSequence) "cs")
                   .append(new char[]{'*'}).append(123).append(45L).append(true)
                   .append(1.5f).append(2.25d).append(new char[]{'!', '?'}, 0, 1)
                   .append(new StringBuffer("+")).append("abcd", 1, 3).appendCodePoint(0x1F600);
                rec(sb, "app", () -> sb1.toString() + "|len=" + sb1.length() + "|capOk=" + (sb1.capacity() >= sb1.length())
                        + "|cpc=" + sb1.codePointCount(0, sb1.length()));
                StringBuffer sb2 = new StringBuffer(4);
                sb2.append("abcdef");
                sb2.insert(2, "XY").insert(0, (Object) "O").insert(0, (CharSequence) "C").insert(0, new char[]{'K'})
                   .insert(0, 9).insert(1, true).insert(2, 'Z').insert(3, 7L)
                   .insert(4, 1.5f).insert(5, 2.5d).insert(6, new char[]{'p', 'q', 'r'}, 1, 2)
                   .insert(0, "0123", 1, 3);
                sb2.delete(2, 5).deleteCharAt(0).replace(1, 3, "RR");
                sb2.setCharAt(0, 'M');
                char[] dst = new char[4];
                sb2.getChars(0, 4, dst, 0);
                rec(sb, "mut", () -> sb2.toString() + "|dst=" + new String(dst) + "|sub=" + sb2.substring(2, 6)
                        + "|sub1=" + sb2.substring(10) + "|ss=" + sb2.subSequence(1, 4)
                        + "|idx=" + sb2.indexOf("RR") + "," + sb2.indexOf("R", 2) + "," + sb2.lastIndexOf("R") + "," + sb2.lastIndexOf("R", 5));
                StringBuffer sb3 = new StringBuffer("ab\uD83D\uDE00cd");
                sb3.reverse();
                rec(sb, "rev", () -> sb3.toString() + "|cp=" + sb3.codePointAt(2) + "," + sb3.codePointBefore(4)
                        + "|off=" + sb3.offsetByCodePoints(0, 3) + "|chars=" + sb3.chars().count()
                        + "|cps=" + sb3.codePoints().boxed().toList());
                StringBuffer sb4 = new StringBuffer("hi");
                sb4.repeat("!", 3).repeat(0x41, 2);
                sb4.ensureCapacity(32); sb4.trimToSize(); sb4.setLength(5);
                rec(sb, "rep", () -> sb4.toString() + "|cmp=" + sb4.compareTo(new StringBuffer("hi!!!")));
            }
            case 4 -> { // Character basic checks, case, digits, numericValue, type, directionality, mirrored
                int[] cps = {'a', 'Z', '0', ' ', '\t', '\n', '\u0000', '\u00E9', '\u01C5', '\u03A9',
                        '\u0663', '\u2167', '\u4E2D', '\u0028', 0x1F600, 0x1D400, 0x10FFFF, -1, 0x110000};
                int cp = cps[r.nextInt(cps.length)];
                rec(sb, "cp", () -> Integer.toHexString(cp) + "|valid=" + Character.isValidCodePoint(cp)
                        + ",bmp=" + Character.isBmpCodePoint(cp) + ",sup=" + Character.isSupplementaryCodePoint(cp)
                        + ",cc=" + Character.charCount(cp));
                rec(sb, "cls", () -> Character.isLowerCase(cp) + "," + Character.isUpperCase(cp) + "," + Character.isTitleCase(cp)
                        + "," + Character.isDigit(cp) + "," + Character.isDefined(cp) + "," + Character.isLetter(cp)
                        + "," + Character.isLetterOrDigit(cp) + "," + Character.isAlphabetic(cp) + "," + Character.isIdeographic(cp));
                rec(sb, "id", () -> Character.isJavaIdentifierStart(cp) + "," + Character.isJavaIdentifierPart(cp)
                        + "," + Character.isUnicodeIdentifierStart(cp) + "," + Character.isUnicodeIdentifierPart(cp)
                        + "," + Character.isIdentifierIgnorable(cp));
                rec(sb, "conv", () -> Integer.toHexString(Character.toLowerCase(cp)) + "," + Integer.toHexString(Character.toUpperCase(cp))
                        + "," + Integer.toHexString(Character.toTitleCase(cp)) + "|dig=" + Character.digit(cp, 16)
                        + "|nv=" + Character.getNumericValue(cp) + "|ty=" + Character.getType(cp)
                        + "|dir=" + Character.getDirectionality(cp) + "|mir=" + Character.isMirrored(cp)
                        + "|ws=" + Character.isWhitespace(cp) + "," + Character.isSpaceChar(cp) + "," + Character.isISOControl(cp));
            }
            case 5 -> { // Character surrogates, codePointAt/Before/Count/offset, toChars, emoji, getName/codePointOf
                int cp = r.pick(new Integer[]{0x41, 0x03B1, 0x1F600, 0x1F3FB, 0x1F44D, 0x200D, 0x2764, 0x10000});
                char[] chs = Character.toChars(cp);
                char[] chs2 = new char[4];
                int tc = Character.toChars(cp, chs2, 1);
                String s = "A" + new String(chs) + "B";
                rec(sb, "sur", () -> Integer.toHexString(cp) + "|chs=" + chs.length + "," + tc + "|str=" + Character.toString(cp) + "," + Character.toString('Q')
                        + "|hs=" + Integer.toHexString(Character.highSurrogate(cp))
                        + "|ls=" + Integer.toHexString(Character.lowSurrogate(cp))
                        + "|isSur=" + Character.isHighSurrogate(chs[0]) + "," + Character.isLowSurrogate(chs[chs.length - 1])
                        + "," + Character.isSurrogate(chs[0]));
                if (chs.length == 2) {
                    rec(sb, "pair", () -> Character.isSurrogatePair(chs[0], chs[1]) + "," + (Character.toCodePoint(chs[0], chs[1]) == cp));
                }
                rec(sb, "idx", () -> Character.codePointAt(s, 1) + "," + Character.codePointAt(s.toCharArray(), 1)
                        + "," + Character.codePointAt(s.toCharArray(), 1, s.length())
                        + "|" + Character.codePointBefore(s, s.length() - 1)
                        + "," + Character.codePointBefore(s.toCharArray(), s.length() - 1)
                        + "," + Character.codePointBefore(s.toCharArray(), s.length() - 1, 1)
                        + "|cnt=" + Character.codePointCount(s, 0, s.length()) + "," + Character.codePointCount(s.toCharArray(), 0, s.length())
                        + "|off=" + Character.offsetByCodePoints(s, 0, 2) + "," + Character.offsetByCodePoints(s.toCharArray(), 0, s.length(), 0, 2));
                rec(sb, "emoji", () -> Character.isEmoji(cp) + "," + Character.isEmojiPresentation(cp)
                        + "," + Character.isEmojiModifier(cp) + "," + Character.isEmojiModifierBase(cp)
                        + "," + Character.isEmojiComponent(cp) + "," + Character.isExtendedPictographic(cp));
                String nm = Character.getName(cp);
                rec(sb, "nm", () -> nm + "|back=" + (Character.codePointOf(nm) == cp));
                rec(sb, "badNm", () -> Character.codePointOf("NO_SUCH_CHAR_NAME"));
            }
            case 6 -> { // Character char overloads, valueOf, compare, reverseBytes, forDigit, UnicodeBlock, UnicodeScript
                char c = (char) r.pick(new Integer[]{(int) 'a', (int) '7', (int) '\u00E9', (int) '\u03A9', (int) '\u4E2D', 0x0000, 0xFFFF}).intValue();
                Character boxed = Character.valueOf(c);
                rec(sb, "box", () -> boxed.charValue() + "," + boxed.hashCode() + "," + Character.hashCode(c)
                        + "," + boxed.equals(Character.valueOf(c)) + "," + Character.compare(c, 'M')
                        + "," + boxed.compareTo('M') + "," + Integer.toHexString(Character.reverseBytes(c))
                        + "," + Character.forDigit(r.range(0, 36), 36) + "," + boxed.describeConstable().isPresent());
                rec(sb, "ch", () -> Character.isLowerCase(c) + "," + Character.isUpperCase(c) + "," + Character.isTitleCase(c)
                        + "," + Character.isDigit(c) + "," + Character.isDefined(c) + "," + Character.isLetter(c)
                        + "," + Character.isLetterOrDigit(c) + "," + Character.isJavaIdentifierStart(c)
                        + "," + Character.isJavaIdentifierPart(c) + "," + Character.isUnicodeIdentifierStart(c)
                        + "," + Character.isUnicodeIdentifierPart(c) + "," + Character.isIdentifierIgnorable(c)
                        + "," + Character.toLowerCase(c) + "," + Character.toUpperCase(c) + "," + Character.toTitleCase(c)
                        + "," + Character.digit(c, 16) + "," + Character.getNumericValue(c)
                        + "," + Character.isSpaceChar(c) + "," + Character.isWhitespace(c) + "," + Character.isISOControl(c)
                        + "," + Character.getType(c) + "," + Character.getDirectionality(c) + "," + Character.isMirrored(c));
                int cp = r.pick(new Integer[]{(int) 'A', 0x03B1, 0x0410, 0x05D0, 0x0627, 0x3042, 0x4E2D, 0x1F600});
                Character.UnicodeBlock ub1 = Character.UnicodeBlock.of(cp);
                Character.UnicodeBlock ub2 = Character.UnicodeBlock.forName(ub1.toString());
                Character.UnicodeScript us1 = Character.UnicodeScript.of(cp);
                Character.UnicodeScript us2 = Character.UnicodeScript.forName(us1.name());
                rec(sb, "ubus", () -> ub1 + "|eq=" + ub1.equals(ub2) + "|ch=" + Character.UnicodeBlock.of(c)
                        + "|us=" + us1 + "," + (us1 == us2) + "," + Character.UnicodeScript.valueOf(us1.name())
                        + "|usCnt=" + Character.UnicodeScript.values().length);
                rec(sb, "badUb", () -> Character.UnicodeBlock.forName("NO_SUCH_BLOCK"));
                rec(sb, "badUs", () -> Character.UnicodeScript.forName("NO_SUCH_SCRIPT"));
            }
            case 7 -> { // StrictMath transcendentals ONLY (sin, cos, tan, asin, acos, atan, atan2, exp, log, log10, pow)
                double x = randDouble(r);
                double y = randDouble(r);
                rec(sb, "xy", () -> dbl(x) + " ; " + dbl(y));
                rec(sb, "trig", () -> dbl(StrictMath.sin(x)) + "|" + dbl(StrictMath.cos(x)) + "|" + dbl(StrictMath.tan(x)));
                rec(sb, "atrig", () -> dbl(StrictMath.asin(x)) + "|" + dbl(StrictMath.acos(x)) + "|" + dbl(StrictMath.atan(x))
                        + "|" + dbl(StrictMath.atan2(y, x)));
                rec(sb, "exp", () -> dbl(StrictMath.exp(x)) + "|" + dbl(StrictMath.log(x)) + "|" + dbl(StrictMath.log10(x))
                        + "|" + dbl(StrictMath.pow(x, y)));
            }
            case 8 -> { // StrictMath transcendentals ONLY (sinh, cosh, tanh, expm1, log1p, cbrt, hypot)
                double x = randDouble(r);
                double y = randDouble(r);
                rec(sb, "xy", () -> dbl(x) + " ; " + dbl(y));
                rec(sb, "hyp", () -> dbl(StrictMath.sinh(x)) + "|" + dbl(StrictMath.cosh(x)) + "|" + dbl(StrictMath.tanh(x)));
                rec(sb, "elch", () -> dbl(StrictMath.expm1(x)) + "|" + dbl(StrictMath.log1p(x))
                        + "|" + dbl(StrictMath.cbrt(x)) + "|" + dbl(StrictMath.hypot(x, y)));
            }
            case 9 -> { // Math & StrictMath exact-spec FP ops: sqrt, IEEEremainder, ceil, floor, rint, round, toRadians, toDegrees
                double x = randDouble(r);
                double y = randDouble(r);
                float fx = randFloat(r);
                rec(sb, "c", () -> dbl(Math.E) + "|" + dbl(Math.PI) + "|" + dbl(Math.TAU)
                        + "|eq=" + (Math.E == StrictMath.E && Math.PI == StrictMath.PI && Math.TAU == StrictMath.TAU));
                rec(sb, "s", () -> dbl(Math.sqrt(x)) + "|" + dbl(StrictMath.sqrt(x))
                        + "|" + dbl(Math.IEEEremainder(x, y)) + "|" + dbl(StrictMath.IEEEremainder(x, y)));
                rec(sb, "r", () -> dbl(Math.ceil(x)) + "|" + dbl(StrictMath.ceil(x))
                        + "|" + dbl(Math.floor(x)) + "|" + dbl(StrictMath.floor(x))
                        + "|" + dbl(Math.rint(x)) + "|" + dbl(StrictMath.rint(x))
                        + "|" + Math.round(fx) + "," + StrictMath.round(fx) + "," + Math.round(x) + "," + StrictMath.round(x));
                rec(sb, "deg", () -> dbl(Math.toRadians(x)) + "|" + dbl(StrictMath.toRadians(x))
                        + "|" + dbl(Math.toDegrees(x)) + "|" + dbl(StrictMath.toDegrees(x)));
            }
            case 10 -> { // Math & StrictMath FP manipulation: abs, min, max, clamp, fma, ulp, signum, copySign, getExponent, next*, scalb
                double x = randDouble(r);
                double y = randDouble(r);
                double z = randDouble(r);
                float fx = randFloat(r);
                float fy = randFloat(r);
                float fz = randFloat(r);
                int sf = r.range(-30, 30);
                rec(sb, "d1", () -> dbl(Math.abs(x)) + "|" + dbl(StrictMath.abs(x))
                        + "|" + dbl(Math.min(x, y)) + "|" + dbl(StrictMath.min(x, y))
                        + "|" + dbl(Math.max(x, y)) + "|" + dbl(StrictMath.max(x, y))
                        + "|" + dbl(Math.fma(x, y, z)) + "|" + dbl(StrictMath.fma(x, y, z)));
                rec(sb, "d2", () -> dbl(Math.ulp(x)) + "|" + dbl(StrictMath.ulp(x))
                        + "|" + dbl(Math.signum(x)) + "|" + dbl(StrictMath.signum(x))
                        + "|" + dbl(Math.copySign(x, y)) + "|" + dbl(StrictMath.copySign(x, y))
                        + "|" + Math.getExponent(x) + "," + StrictMath.getExponent(x));
                rec(sb, "d3", () -> dbl(Math.nextAfter(x, y)) + "|" + dbl(StrictMath.nextAfter(x, y))
                        + "|" + dbl(Math.nextUp(x)) + "|" + dbl(StrictMath.nextUp(x))
                        + "|" + dbl(Math.nextDown(x)) + "|" + dbl(StrictMath.nextDown(x))
                        + "|" + dbl(Math.scalb(x, sf)) + "|" + dbl(StrictMath.scalb(x, sf)));
                rec(sb, "f", () -> flt(Math.abs(fx)) + "|" + flt(Math.min(fx, fy)) + "|" + flt(Math.max(fx, fy))
                        + "|" + flt(Math.fma(fx, fy, fz)) + "|" + flt(Math.ulp(fx)) + "|" + flt(Math.signum(fx))
                        + "|" + flt(Math.copySign(fx, fy)) + "|" + Math.getExponent(fx)
                        + "|" + flt(Math.nextAfter(fx, y)) + "|" + flt(Math.nextUp(fx))
                        + "|" + flt(Math.nextDown(fx)) + "|" + flt(Math.scalb(fx, sf)));
                rec(sb, "smf", () -> flt(StrictMath.abs(fx)) + "|" + flt(StrictMath.min(fx, fy)) + "|" + flt(StrictMath.max(fx, fy))
                        + "|" + flt(StrictMath.fma(fx, fy, fz)) + "|" + flt(StrictMath.ulp(fx)) + "|" + flt(StrictMath.signum(fx))
                        + "|" + flt(StrictMath.copySign(fx, fy)) + "|" + StrictMath.getExponent(fx)
                        + "|" + flt(StrictMath.nextAfter(fx, y)) + "|" + flt(StrictMath.nextUp(fx))
                        + "|" + flt(StrictMath.nextDown(fx)) + "|" + flt(StrictMath.scalb(fx, sf)));
            }
            case 11 -> { // Math & StrictMath int/long exact arithmetic & overflow exceptions
                int a = r.pick(new Integer[]{0, 1, -1, 7, -7, Integer.MIN_VALUE, Integer.MAX_VALUE});
                int b = r.pick(new Integer[]{0, 1, -1, 3, -3, Integer.MIN_VALUE, Integer.MAX_VALUE});
                rec(sb, "ab", () -> a + "," + b);
                rec(sb, "add", () -> Math.addExact(a, b) + "," + StrictMath.addExact(a, b));
                rec(sb, "sub", () -> Math.subtractExact(a, b) + "," + StrictMath.subtractExact(a, b));
                rec(sb, "mul", () -> Math.multiplyExact(a, b) + "," + StrictMath.multiplyExact(a, b));
                rec(sb, "div", () -> Math.divideExact(a, b) + "," + StrictMath.divideExact(a, b));
                rec(sb, "fdiv", () -> Math.floorDivExact(a, b) + "," + StrictMath.floorDivExact(a, b));
                rec(sb, "cdiv", () -> Math.ceilDivExact(a, b) + "," + StrictMath.ceilDivExact(a, b));
                rec(sb, "inc", () -> Math.incrementExact(a) + "," + StrictMath.incrementExact(a));
                rec(sb, "dec", () -> Math.decrementExact(a) + "," + StrictMath.decrementExact(a));
                rec(sb, "neg", () -> Math.negateExact(a) + "," + StrictMath.negateExact(a));
                rec(sb, "absE", () -> Math.absExact(a) + "," + StrictMath.absExact(a));
                rec(sb, "abs", () -> Math.abs(a) + "," + StrictMath.abs(a) + "|" + Math.min(a, b) + "," + StrictMath.min(a, b)
                        + "|" + Math.max(a, b) + "," + StrictMath.max(a, b));
            }
            case 12 -> { // Math & StrictMath long exact ops, multiplyFull/High/UnsignedHigh, floor/ceil div/mod, clamp
                long a = r.pick(new Long[]{0L, 1L, -1L, 17L, -17L, Long.MIN_VALUE, Long.MAX_VALUE, 0x123456789ABCDEF0L});
                long b = r.pick(new Long[]{0L, 1L, -1L, 5L, -5L, Long.MIN_VALUE, Long.MAX_VALUE});
                int bi = r.pick(new Integer[]{0, 1, -1, 5, -5, Integer.MIN_VALUE});
                rec(sb, "add", () -> Math.addExact(a, b) + "," + StrictMath.addExact(a, b));
                rec(sb, "sub", () -> Math.subtractExact(a, b) + "," + StrictMath.subtractExact(a, b));
                rec(sb, "mul", () -> Math.multiplyExact(a, b) + "," + StrictMath.multiplyExact(a, b));
                rec(sb, "muli", () -> Math.multiplyExact(a, bi) + "," + StrictMath.multiplyExact(a, bi));
                rec(sb, "div", () -> Math.divideExact(a, b) + "," + StrictMath.divideExact(a, b));
                rec(sb, "fdE", () -> Math.floorDivExact(a, b) + "," + StrictMath.floorDivExact(a, b));
                rec(sb, "cdE", () -> Math.ceilDivExact(a, b) + "," + StrictMath.ceilDivExact(a, b));
                rec(sb, "un", () -> Math.incrementExact(a) + "," + StrictMath.incrementExact(a)
                        + "|" + Math.decrementExact(a) + "," + StrictMath.decrementExact(a)
                        + "|" + Math.negateExact(a) + "," + StrictMath.negateExact(a)
                        + "|" + Math.absExact(a) + "," + StrictMath.absExact(a)
                        + "|" + Math.toIntExact(a) + "," + StrictMath.toIntExact(a));
                rec(sb, "mh", () -> Math.multiplyFull(bi, 12345) + "," + StrictMath.multiplyFull(bi, 12345)
                        + "|" + Math.multiplyHigh(a, b) + "," + StrictMath.multiplyHigh(a, b)
                        + "|" + Math.unsignedMultiplyHigh(a, b) + "," + StrictMath.unsignedMultiplyHigh(a, b));
                rec(sb, "dm", () -> Math.floorDiv(a, bi) + "," + StrictMath.floorDiv(a, bi)
                        + "," + Math.floorMod(a, bi) + "," + StrictMath.floorMod(a, bi)
                        + "," + Math.ceilDiv(a, bi) + "," + StrictMath.ceilDiv(a, bi)
                        + "," + Math.ceilMod(a, bi) + "," + StrictMath.ceilMod(a, bi));
                rec(sb, "dmL", () -> Math.floorDiv(a, b) + "," + StrictMath.floorDiv(a, b)
                        + "," + Math.floorMod(a, b) + "," + StrictMath.floorMod(a, b)
                        + "," + Math.ceilDiv(a, b) + "," + StrictMath.ceilDiv(a, b)
                        + "," + Math.ceilMod(a, b) + "," + StrictMath.ceilMod(a, b));
                rec(sb, "cl", () -> Math.clamp(a, -10, 10) + "," + StrictMath.clamp(a, -10, 10)
                        + "," + Math.clamp(a, -10L, 10L) + "," + StrictMath.clamp(a, -10L, 10L)
                        + "," + Math.clamp(1.5, -1.0, 1.0) + "," + StrictMath.clamp(1.5, -1.0, 1.0)
                        + "," + Math.clamp(-2.5f, -1.0f, 1.0f) + "," + StrictMath.clamp(-2.5f, -1.0f, 1.0f));
                rec(sb, "badCl", () -> Math.clamp(5L, 10, 2));
            }
            case 13 -> { // Math & StrictMath int floorDiv/floorMod/ceilDiv/ceilMod + long abs/min/max
                int a = r.pick(new Integer[]{0, 1, -1, 7, -7, 10, -10, Integer.MIN_VALUE, Integer.MAX_VALUE});
                int b = r.pick(new Integer[]{0, 1, -1, 3, -3, 4, -4, Integer.MIN_VALUE});
                rec(sb, "fd", () -> Math.floorDiv(a, b) + "," + StrictMath.floorDiv(a, b));
                rec(sb, "fm", () -> Math.floorMod(a, b) + "," + StrictMath.floorMod(a, b));
                rec(sb, "cd", () -> Math.ceilDiv(a, b) + "," + StrictMath.ceilDiv(a, b));
                rec(sb, "cm", () -> Math.ceilMod(a, b) + "," + StrictMath.ceilMod(a, b));
                long la = a, lb = b;
                rec(sb, "l", () -> Math.abs(la) + "," + StrictMath.abs(la) + "," + Math.min(la, lb) + "," + StrictMath.min(la, lb)
                        + "," + Math.max(la, lb) + "," + StrictMath.max(la, lb));
            }
            case 14 -> { // Integer whole API (strings, parsing, unsigned, bit ops, compress/expand, decode, getInteger)
                int a = r.pick(new Integer[]{0, 1, -1, 42, -42, 0x12345678, Integer.MIN_VALUE, Integer.MAX_VALUE});
                int b = r.pick(new Integer[]{1, -1, 7, -7, 0x0F0F0F0F, Integer.MIN_VALUE});
                int rad = r.pick(new Integer[]{2, 8, 10, 16, 36});
                Integer box = Integer.valueOf(a);
                rec(sb, "str", () -> Integer.toString(a) + "|" + Integer.toString(a, rad) + "|" + Integer.toUnsignedString(a)
                        + "|" + Integer.toUnsignedString(a, rad) + "|" + Integer.toHexString(a)
                        + "|" + Integer.toOctalString(a) + "|" + Integer.toBinaryString(a));
                rec(sb, "prs", () -> Integer.parseInt(Integer.toString(a, rad), rad) + "," + Integer.parseInt(Integer.toString(a))
                        + "," + Integer.parseInt("xx" + Integer.toString(a, rad) + "yy", 2, 2 + Integer.toString(a, rad).length(), rad)
                        + "," + Integer.parseUnsignedInt(Integer.toUnsignedString(a))
                        + "," + Integer.parseUnsignedInt(Integer.toUnsignedString(a, rad), rad)
                        + "," + Integer.parseUnsignedInt("_" + Integer.toUnsignedString(a, rad) + "_", 1, 1 + Integer.toUnsignedString(a, rad).length(), rad)
                        + "," + Integer.valueOf(Integer.toString(a)) + "," + Integer.valueOf(Integer.toString(a, rad), rad));
                rec(sb, "dec", () -> Integer.decode("0x1a") + "," + Integer.decode("-010") + "," + Integer.decode("#FF")
                        + "|" + Integer.getInteger("judge.no.such.prop") + "," + Integer.getInteger("judge.no.such.prop", 7)
                        + "," + Integer.getInteger("judge.no.such.prop", Integer.valueOf(9)));
                rec(sb, "bits", () -> Integer.highestOneBit(a) + "," + Integer.lowestOneBit(a)
                        + "," + Integer.numberOfLeadingZeros(a) + "," + Integer.numberOfTrailingZeros(a)
                        + "," + Integer.bitCount(a) + "," + Integer.rotateLeft(a, 5) + "," + Integer.rotateRight(a, 5)
                        + "," + Integer.reverse(a) + "," + Integer.reverseBytes(a) + "," + Integer.signum(a)
                        + "," + Integer.compress(a, b) + "," + Integer.expand(a, b));
                rec(sb, "cmp", () -> Integer.compare(a, b) + "," + Integer.compareUnsigned(a, b) + "," + Integer.toUnsignedLong(a)
                        + "," + Integer.divideUnsigned(a, b) + "," + Integer.remainderUnsigned(a, b)
                        + "," + Integer.sum(a, b) + "," + Integer.min(a, b) + "," + Integer.max(a, b)
                        + "|" + box.byteValue() + "," + box.shortValue() + "," + box.intValue() + "," + box.longValue()
                        + "," + flt(box.floatValue()) + "," + dbl(box.doubleValue())
                        + "|" + box.hashCode() + "," + Integer.hashCode(a) + "," + box.equals(Integer.valueOf(b)) + "," + box.compareTo(b) + "," + box.describeConstable().isPresent());
            }
            case 15 -> { // Long whole API
                long a = r.pick(new Long[]{0L, 1L, -1L, 42L, 0x0123456789ABCDEFL, Long.MIN_VALUE, Long.MAX_VALUE});
                long b = r.pick(new Long[]{1L, -1L, 7L, 0x0F0F0F0F0F0F0F0FL, Long.MIN_VALUE});
                int rad = r.pick(new Integer[]{2, 8, 10, 16, 36});
                Long box = Long.valueOf(a);
                rec(sb, "str", () -> Long.toString(a) + "|" + Long.toString(a, rad) + "|" + Long.toUnsignedString(a)
                        + "|" + Long.toUnsignedString(a, rad) + "|" + Long.toHexString(a)
                        + "|" + Long.toOctalString(a) + "|" + Long.toBinaryString(a));
                rec(sb, "prs", () -> Long.parseLong(Long.toString(a, rad), rad) + "," + Long.parseLong(Long.toString(a))
                        + "," + Long.parseLong("x" + Long.toString(a, rad) + "y", 1, 1 + Long.toString(a, rad).length(), rad)
                        + "," + Long.parseUnsignedLong(Long.toUnsignedString(a))
                        + "," + Long.parseUnsignedLong(Long.toUnsignedString(a, rad), rad)
                        + "," + Long.parseUnsignedLong("_" + Long.toUnsignedString(a, rad) + "_", 1, 1 + Long.toUnsignedString(a, rad).length(), rad)
                        + "," + Long.valueOf(Long.toString(a)) + "," + Long.valueOf(Long.toString(a, rad), rad));
                rec(sb, "dec", () -> Long.decode("0x1a") + "," + Long.decode("-010") + "," + Long.decode("#FF")
                        + "|" + Long.getLong("judge.no.such.prop") + "," + Long.getLong("judge.no.such.prop", 7L)
                        + "," + Long.getLong("judge.no.such.prop", Long.valueOf(9L)));
                rec(sb, "bits", () -> Long.highestOneBit(a) + "," + Long.lowestOneBit(a)
                        + "," + Long.numberOfLeadingZeros(a) + "," + Long.numberOfTrailingZeros(a)
                        + "," + Long.bitCount(a) + "," + Long.rotateLeft(a, 7) + "," + Long.rotateRight(a, 7)
                        + "," + Long.reverse(a) + "," + Long.reverseBytes(a) + "," + Long.signum(a)
                        + "," + Long.compress(a, b) + "," + Long.expand(a, b));
                rec(sb, "cmp", () -> Long.compare(a, b) + "," + Long.compareUnsigned(a, b)
                        + "," + Long.divideUnsigned(a, b) + "," + Long.remainderUnsigned(a, b)
                        + "," + Long.sum(a, b) + "," + Long.min(a, b) + "," + Long.max(a, b)
                        + "|" + box.byteValue() + "," + box.shortValue() + "," + box.intValue() + "," + box.longValue()
                        + "," + flt(box.floatValue()) + "," + dbl(box.doubleValue())
                        + "|" + box.hashCode() + "," + Long.hashCode(a) + "," + box.equals(Long.valueOf(b)) + "," + box.compareTo(b) + "," + box.describeConstable().isPresent());
            }
            case 16 -> { // Short & Byte whole API
                short s = r.pick(new Integer[]{0, 1, -1, 1234, -1234, (int) Short.MIN_VALUE, (int) Short.MAX_VALUE}).shortValue();
                short s2 = r.pick(new Integer[]{0, -1, 500, (int) Short.MIN_VALUE}).shortValue();
                Short sb1 = Short.valueOf(s);
                rec(sb, "sh", () -> Short.toString(s) + "|" + Short.parseShort(Short.toString(s))
                        + "," + Short.parseShort("1a", 16) + "," + Short.valueOf(Short.toString(s)) + "," + Short.valueOf("-1f", 16)
                        + "," + Short.decode("-0x10") + "|" + Short.compare(s, s2) + "," + Short.compareUnsigned(s, s2)
                        + "," + Short.reverseBytes(s) + "," + Short.toUnsignedInt(s) + "," + Short.toUnsignedLong(s)
                        + "|" + sb1.byteValue() + "," + sb1.shortValue() + "," + sb1.intValue() + "," + sb1.longValue()
                        + "," + flt(sb1.floatValue()) + "," + dbl(sb1.doubleValue())
                        + "|" + sb1.hashCode() + "," + Short.hashCode(s) + "," + sb1.equals(Short.valueOf(s2)) + "," + sb1.compareTo(s2) + "," + sb1.describeConstable().isPresent());
                byte by = r.pick(new Integer[]{0, 1, -1, 42, -42, (int) Byte.MIN_VALUE, (int) Byte.MAX_VALUE}).byteValue();
                byte by2 = r.pick(new Integer[]{0, -1, 10, (int) Byte.MIN_VALUE}).byteValue();
                Byte bb = Byte.valueOf(by);
                rec(sb, "by", () -> Byte.toString(by) + "|" + Byte.parseByte(Byte.toString(by))
                        + "," + Byte.parseByte("1a", 16) + "," + Byte.valueOf(Byte.toString(by)) + "," + Byte.valueOf("-1f", 16)
                        + "," + Byte.decode("0x7f") + "|" + Byte.compare(by, by2) + "," + Byte.compareUnsigned(by, by2)
                        + "," + Byte.toUnsignedInt(by) + "," + Byte.toUnsignedLong(by)
                        + "|" + bb.byteValue() + "," + bb.shortValue() + "," + bb.intValue() + "," + bb.longValue()
                        + "," + flt(bb.floatValue()) + "," + dbl(bb.doubleValue())
                        + "|" + bb.hashCode() + "," + Byte.hashCode(by) + "," + bb.equals(Byte.valueOf(by2)) + "," + bb.compareTo(by2) + "," + bb.describeConstable().isPresent());
                rec(sb, "badS", () -> Short.parseShort("40000"));
                rec(sb, "badB", () -> Byte.parseByte("200"));
            }
            case 17 -> { // Float whole API (incl. float16ToFloat & floatToFloat16)
                float a = randFloat(r);
                float b = randFloat(r);
                Float box = Float.valueOf(a);
                short f16 = Float.floatToFloat16(a);
                rec(sb, "str", () -> Float.toString(a) + "|" + Float.toHexString(a)
                        + "|rt=" + (Float.floatToIntBits(Float.parseFloat(Float.toString(a))) == Float.floatToIntBits(a))
                        + "|vo=" + Float.valueOf(Float.toString(a)));
                rec(sb, "pred", () -> Float.isNaN(a) + "," + box.isNaN() + "," + Float.isInfinite(a) + "," + box.isInfinite()
                        + "," + Float.isFinite(a) + "|bits=" + Integer.toHexString(Float.floatToIntBits(a))
                        + "|raw=" + (Float.isNaN(a) ? "nan" : Integer.toHexString(Float.floatToRawIntBits(a)))
                        + "|back=" + flt(Float.intBitsToFloat(Float.floatToIntBits(a))));
                rec(sb, "f16", () -> Integer.toHexString(f16 & 0xFFFF) + "->" + flt(Float.float16ToFloat(f16)));
                rec(sb, "cmp", () -> Float.compare(a, b) + "," + box.compareTo(b) + "," + box.equals(Float.valueOf(b))
                        + "," + box.hashCode() + "," + Float.hashCode(a)
                        + "|" + flt(Float.sum(a, b)) + "|" + flt(Float.min(a, b)) + "|" + flt(Float.max(a, b))
                        + "|" + box.byteValue() + "," + box.shortValue() + "," + box.intValue() + "," + box.longValue()
                        + "," + flt(box.floatValue()) + "," + dbl(box.doubleValue()) + "," + box.describeConstable().isPresent());
            }
            case 18 -> { // Double whole API
                double a = randDouble(r);
                double b = randDouble(r);
                Double box = Double.valueOf(a);
                rec(sb, "str", () -> Double.toString(a) + "|" + Double.toHexString(a)
                        + "|rt=" + (Double.doubleToLongBits(Double.parseDouble(Double.toString(a))) == Double.doubleToLongBits(a))
                        + "|vo=" + Double.valueOf(Double.toString(a)));
                rec(sb, "pred", () -> Double.isNaN(a) + "," + box.isNaN() + "," + Double.isInfinite(a) + "," + box.isInfinite()
                        + "," + Double.isFinite(a) + "|bits=" + Long.toHexString(Double.doubleToLongBits(a))
                        + "|raw=" + (Double.isNaN(a) ? "nan" : Long.toHexString(Double.doubleToRawLongBits(a)))
                        + "|back=" + dbl(Double.longBitsToDouble(Double.doubleToLongBits(a))));
                rec(sb, "cmp", () -> Double.compare(a, b) + "," + box.compareTo(b) + "," + box.equals(Double.valueOf(b))
                        + "," + box.hashCode() + "," + Double.hashCode(a)
                        + "|" + dbl(Double.sum(a, b)) + "|" + dbl(Double.min(a, b)) + "|" + dbl(Double.max(a, b))
                        + "|" + box.byteValue() + "," + box.shortValue() + "," + box.intValue() + "," + box.longValue()
                        + "," + flt(box.floatValue()) + "," + dbl(box.doubleValue()) + "," + box.describeConstable().isPresent());
            }
            case 19 -> { // Objects full API (except toIdentityString)
                Object a = r.pick(new Object[]{null, "hi", new int[]{1, 2}, new Object[]{"a", new int[]{3}}});
                Object b = r.pick(new Object[]{null, "hi", new int[]{1, 2}, new Object[]{"a", new int[]{3}}});
                rec(sb, "eq", () -> Objects.equals(a, b) + "," + Objects.deepEquals(a, b)
                        + "," + Objects.isNull(a) + "," + Objects.nonNull(a)
                        + "," + Objects.hashCode("hi") + "," + Objects.hashCode(null) + "," + Objects.hash("a", 1, null));
                rec(sb, "str", () -> Objects.toString(null) + "|" + Objects.toString(null, "N/A")
                        + "|" + Objects.toString("ok", "N/A") + "|" + Objects.compare("a", "b", String::compareTo)
                        + "|" + Objects.compare(null, null, String::compareTo));
                rec(sb, "req", () -> Objects.requireNonNull("x") + "|" + Objects.requireNonNull("x", "m")
                        + "|" + Objects.requireNonNull("x", () -> "m")
                        + "|" + Objects.requireNonNullElse(null, "def") + "|" + Objects.requireNonNullElseGet(null, () -> "sup"));
                rec(sb, "chk", () -> Objects.checkIndex(2, 5) + "," + Objects.checkFromToIndex(1, 4, 5)
                        + "," + Objects.checkFromIndexSize(1, 3, 5)
                        + "|" + Objects.checkIndex(2L, 5L) + "," + Objects.checkFromToIndex(1L, 4L, 5L)
                        + "," + Objects.checkFromIndexSize(1L, 3L, 5L));
                rec(sb, "e1", () -> Objects.requireNonNull(null));
                rec(sb, "e2", () -> Objects.requireNonNull(null, "custom"));
                rec(sb, "e3", () -> Objects.requireNonNull(null, () -> "lazy"));
                rec(sb, "e4", () -> Objects.requireNonNullElse(null, null));
                rec(sb, "e5", () -> Objects.checkIndex(5, 5));
                rec(sb, "e6", () -> Objects.checkFromToIndex(3, 2, 5));
                rec(sb, "e7", () -> Objects.checkFromIndexSize(4, 3, 5));
                rec(sb, "e8", () -> Objects.checkIndex(-1L, 5L));
            }
            case 20 -> { // Optional<T> full API
                Optional<String> o = r.nextBool() ? Optional.of("val" + r.range(1, 9)) : Optional.empty();
                Optional<String> on = Optional.ofNullable(r.nextBool() ? "n" : null);
                StringBuilder log = new StringBuilder();
                o.ifPresent(s -> log.append("P:").append(s));
                o.ifPresentOrElse(s -> log.append("|PE:").append(s), () -> log.append("|E"));
                rec(sb, "o", () -> o + "|p=" + o.isPresent() + ",e=" + o.isEmpty() + "|log=" + log
                        + "|flt=" + o.filter(s -> s.endsWith("2")) + "|map=" + o.map(String::length)
                        + "|fm=" + o.flatMap(s -> Optional.of(s + "!")) + "|or=" + o.or(() -> Optional.of("fb"))
                        + "|st=" + o.stream().toList() + "|oe=" + o.orElse("d") + "|oeg=" + o.orElseGet(() -> "g")
                        + "|eq=" + o.equals(on) + "|h=" + o.hashCode());
                rec(sb, "get", () -> o.get());
                rec(sb, "oet", () -> o.orElseThrow());
                rec(sb, "oet2", () -> o.orElseThrow(IllegalStateException::new));
                rec(sb, "ofNull", () -> Optional.of(null));
            }
            case 21 -> { // OptionalInt, OptionalLong, OptionalDouble full API
                OptionalInt oi = r.nextBool() ? OptionalInt.of(r.range(-10, 10)) : OptionalInt.empty();
                OptionalLong ol = r.nextBool() ? OptionalLong.of(r.range(-10, 10)) : OptionalLong.empty();
                OptionalDouble od = r.nextBool() ? OptionalDouble.of(r.range(-10, 10) / 2.0) : OptionalDouble.empty();
                int[] acc = {0};
                oi.ifPresent(x -> acc[0] += x);
                oi.ifPresentOrElse(x -> acc[0] += 1, () -> acc[0] -= 1);
                rec(sb, "oi", () -> oi + "|p=" + oi.isPresent() + ",e=" + oi.isEmpty() + "|acc=" + acc[0]
                        + "|st=" + oi.stream().boxed().toList() + "|oe=" + oi.orElse(-9) + "|oeg=" + oi.orElseGet(() -> -8)
                        + "|eq=" + oi.equals(OptionalInt.of(0)) + "|h=" + oi.hashCode());
                rec(sb, "oiGet", () -> oi.getAsInt() + "," + oi.orElseThrow() + "," + oi.orElseThrow(IllegalArgumentException::new));
                long[] lacc = {0};
                ol.ifPresent(x -> lacc[0] += x);
                ol.ifPresentOrElse(x -> lacc[0] += 1, () -> lacc[0] -= 1);
                rec(sb, "ol", () -> ol + "|p=" + ol.isPresent() + ",e=" + ol.isEmpty() + "|acc=" + lacc[0]
                        + "|st=" + ol.stream().boxed().toList() + "|oe=" + ol.orElse(-9L) + "|oeg=" + ol.orElseGet(() -> -8L)
                        + "|eq=" + ol.equals(OptionalLong.empty()) + "|h=" + ol.hashCode());
                rec(sb, "olGet", () -> ol.getAsLong() + "," + ol.orElseThrow() + "," + ol.orElseThrow(IllegalArgumentException::new));
                double[] dacc = {0};
                od.ifPresent(x -> dacc[0] += x);
                od.ifPresentOrElse(x -> dacc[0] += 1, () -> dacc[0] -= 1);
                rec(sb, "od", () -> od + "|p=" + od.isPresent() + ",e=" + od.isEmpty() + "|acc=" + dacc[0]
                        + "|st=" + od.stream().boxed().toList() + "|oe=" + od.orElse(-9.0) + "|oeg=" + od.orElseGet(() -> -8.0)
                        + "|eq=" + od.equals(OptionalDouble.of(Double.NaN)) + "|h=" + od.hashCode());
                rec(sb, "odGet", () -> od.getAsDouble() + "," + od.orElseThrow() + "," + od.orElseThrow(IllegalArgumentException::new));
            }
            case 22 -> { // java.util.function default & static methods: Function, BiFunction, UnaryOperator, BinaryOperator
                int x = r.range(-20, 20);
                int y = r.range(-20, 20);
                Function<Integer, Integer> add3 = a -> a + 3;
                Function<Integer, Integer> mul2 = a -> a * 2;
                BiFunction<Integer, Integer, Integer> sub = (a, b) -> a - b;
                rec(sb, "fn", () -> add3.compose(mul2).apply(x) + "," + add3.andThen(mul2).apply(x)
                        + "," + Function.identity().apply(x) + "," + UnaryOperator.identity().apply(x)
                        + "," + sub.andThen(mul2).apply(x, y)
                        + "," + BinaryOperator.<Integer>minBy(Comparator.naturalOrder()).apply(x, y)
                        + "," + BinaryOperator.<Integer>maxBy(Comparator.naturalOrder()).apply(x, y));
                IntUnaryOperator i1 = a -> a + 5;
                IntUnaryOperator i2 = a -> a * 3;
                LongUnaryOperator l1 = a -> a - 2;
                LongUnaryOperator l2 = a -> a * 4;
                DoubleUnaryOperator d1 = a -> a + 0.5;
                DoubleUnaryOperator d2 = a -> a * 2.0;
                rec(sb, "prim", () -> i1.compose(i2).applyAsInt(x) + "," + i1.andThen(i2).applyAsInt(x) + "," + IntUnaryOperator.identity().applyAsInt(x)
                        + "|" + l1.compose(l2).applyAsLong(x) + "," + l1.andThen(l2).applyAsLong(x) + "," + LongUnaryOperator.identity().applyAsLong(x)
                        + "|" + d1.compose(d2).applyAsDouble(x) + "," + d1.andThen(d2).applyAsDouble(x) + "," + DoubleUnaryOperator.identity().applyAsDouble(x));
                rec(sb, "npe", () -> add3.compose(null));
                rec(sb, "npe2", () -> BinaryOperator.minBy(null));
            }
            case 23 -> { // java.util.function default & static methods: Predicate, BiPredicate, Consumer, BiConsumer & prims
                int x = r.range(-10, 10);
                Predicate<Integer> pos = a -> a > 0;
                Predicate<Integer> even = a -> a % 2 == 0;
                BiPredicate<Integer, Integer> lt = (a, b) -> a < b;
                BiPredicate<Integer, Integer> sameSign = (a, b) -> (a >= 0) == (b >= 0);
                rec(sb, "p", () -> pos.and(even).test(x) + "," + pos.or(even).test(x) + "," + pos.negate().test(x)
                        + "," + Predicate.not(pos).test(x) + "," + Predicate.isEqual(x).test(x) + "," + Predicate.isEqual(null).test(null)
                        + "|" + lt.and(sameSign).test(x, 5) + "," + lt.or(sameSign).test(x, 5) + "," + lt.negate().test(x, 5));
                IntPredicate ip1 = a -> a > 0, ip2 = a -> a < 5;
                LongPredicate lp1 = a -> a >= 0, lp2 = a -> a % 2 == 0;
                DoublePredicate dp1 = a -> a > 0.0, dp2 = a -> a < 10.0;
                rec(sb, "pp", () -> ip1.and(ip2).test(x) + "," + ip1.or(ip2).test(x) + "," + ip1.negate().test(x)
                        + "|" + lp1.and(lp2).test(x) + "," + lp1.or(lp2).test(x) + "," + lp1.negate().test(x)
                        + "|" + dp1.and(dp2).test(x) + "," + dp1.or(dp2).test(x) + "," + dp1.negate().test(x));
                List<String> log = new ArrayList<>();
                Consumer<String> c1 = s -> log.add("1:" + s), c2 = s -> log.add("2:" + s);
                c1.andThen(c2).accept("a");
                BiConsumer<String, Integer> bc1 = (a, b) -> log.add(a + b), bc2 = (a, b) -> log.add(b + a);
                bc1.andThen(bc2).accept("k", x);
                IntConsumer ic = a -> log.add("i" + a);
                ic.andThen(a -> log.add("I" + (a + 1))).accept(x);
                LongConsumer lc = a -> log.add("l" + a);
                lc.andThen(a -> log.add("L" + (a + 1))).accept(x);
                DoubleConsumer dc = a -> log.add("d" + a);
                dc.andThen(a -> log.add("D" + (a + 1))).accept(x);
                rec(sb, "con", () -> log);
                rec(sb, "npe", () -> pos.and(null));
            }
            case 24 -> { // StrictMath.pow special cases (IEEE 754 / Java spec edge matrix)
                double[] xs = {-Double.POSITIVE_INFINITY, -2.0, -1.0, -0.5, -0.0, 0.0, 0.5, 1.0, 2.0, Double.POSITIVE_INFINITY, Double.NaN};
                double x = xs[r.nextInt(xs.length)];
                double y = xs[r.nextInt(xs.length)];
                rec(sb, "pow", () -> dbl(x) + "^" + dbl(y) + "=" + dbl(StrictMath.pow(x, y)));
                rec(sb, "pow2", () -> dbl(StrictMath.pow(x, 3.0)) + "|" + dbl(StrictMath.pow(x, -3.0)) + "|" + dbl(StrictMath.pow(x, 0.5)));
            }
            case 25 -> { // StrictMath.atan2 special cases (all 4 quadrants + signed zeros + infinities)
                double[] vs = {-Double.POSITIVE_INFINITY, -1.0, -0.0, 0.0, 1.0, Double.POSITIVE_INFINITY, Double.NaN};
                double y = vs[r.nextInt(vs.length)];
                double x = vs[r.nextInt(vs.length)];
                rec(sb, "atan2", () -> dbl(y) + "," + dbl(x) + "->" + dbl(StrictMath.atan2(y, x)));
            }
            case 26 -> { // StrictMath.hypot, cbrt, expm1, log1p near zero and extreme exponents
                double[] vs = {0.0, -0.0, 1e-16, -1e-16, 1e-300, 1e300, Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN};
                double x = vs[r.nextInt(vs.length)];
                double y = vs[r.nextInt(vs.length)];
                rec(sb, "v", () -> dbl(StrictMath.hypot(x, y)) + "|" + dbl(StrictMath.cbrt(x))
                        + "|" + dbl(StrictMath.expm1(x)) + "|" + dbl(StrictMath.log1p(x)));
            }
            case 27 -> { // Float16 exhaustive edge encodings (subnormal, normal, Inf, NaN, -0.0, rounding ties)
                short[] h16 = {0x0000, (short) 0x8000, 0x0001, 0x03FF, 0x0400, 0x3C00, (short) 0xBC00,
                        0x7BFF, 0x7C00, (short) 0xFC00, 0x7E00, (short) 0xFFFF};
                short h = h16[r.nextInt(h16.length)];
                float f = Float.float16ToFloat(h);
                short back = Float.floatToFloat16(f);
                rec(sb, "h16", () -> Integer.toHexString(h & 0xFFFF) + "->" + flt(f) + "->" + Integer.toHexString(back & 0xFFFF));
                float rnd = r.pick(new Float[]{65504.0f, 65520.0f, 65536.0f, 5.9604645e-8f, 2.9802322e-8f, 1.0004883f, 1.0014648f});
                rec(sb, "rnd", () -> flt(rnd) + "->" + Integer.toHexString(Float.floatToFloat16(rnd) & 0xFFFF));
            }
            case 28 -> { // Integer & Long compress/expand bit-level identities
                int iv = r.nextInt(1_000_000) - 500_000;
                int im = (int) r.nextLong();
                long lv = r.nextLong();
                long lm = r.nextLong();
                rec(sb, "i", () -> Integer.compress(Integer.expand(iv, im), im) + "==" + (iv & ((1 << Integer.bitCount(im)) - 1))
                        + "|c=" + Integer.compress(iv, im) + "|e=" + Integer.expand(iv, im)
                        + "|z=" + Integer.compress(iv, 0) + "," + Integer.expand(iv, 0)
                        + "|all=" + Integer.compress(iv, -1) + "," + Integer.expand(iv, -1));
                rec(sb, "l", () -> Long.compress(lv, lm) + "|" + Long.expand(lv, lm)
                        + "|z=" + Long.compress(lv, 0L) + "," + Long.expand(lv, 0L)
                        + "|all=" + Long.compress(lv, -1L) + "," + Long.expand(lv, -1L));
            }
            case 29 -> { // Integer & Long unsigned division/remainder & parsing errors
                rec(sb, "iu", () -> Integer.divideUnsigned(-1, 2) + "," + Integer.remainderUnsigned(-1, 2)
                        + "|" + Integer.divideUnsigned(Integer.MIN_VALUE, 3) + "," + Integer.remainderUnsigned(Integer.MIN_VALUE, 3));
                rec(sb, "lu", () -> Long.divideUnsigned(-1L, 2L) + "," + Long.remainderUnsigned(-1L, 2L)
                        + "|" + Long.divideUnsigned(Long.MIN_VALUE, 3L) + "," + Long.remainderUnsigned(Long.MIN_VALUE, 3L));
                rec(sb, "e1", () -> Integer.divideUnsigned(1, 0));
                rec(sb, "e2", () -> Long.remainderUnsigned(1L, 0L));
                rec(sb, "e3", () -> Integer.parseUnsignedInt("-1"));
                rec(sb, "e4", () -> Integer.parseUnsignedInt("4294967296"));
                rec(sb, "e5", () -> Long.parseUnsignedLong("18446744073709551616"));
                rec(sb, "e6", () -> Integer.parseInt("2147483648"));
                rec(sb, "e7", () -> Integer.parseInt("", 10));
            }
            case 30 -> { // Float & Double parsing edge cases (hex floats, whitespace, suffixes, NaN, Infinity, bad)
                String[] ss = {"0.0", "-0.0", "NaN", "-NaN", "Infinity", "-Infinity", "  1.5e-2f ", "0x1.8p1", "-0x1.fffffep+127", "1e400", "1e-400", "bad", ""};
                String s = ss[r.nextInt(ss.length)];
                rec(sb, "f", () -> flt(Float.parseFloat(s)));
                rec(sb, "d", () -> dbl(Double.parseDouble(s)));
            }
            case 31 -> { // Math.fma exact rounding (cancelling intermediate products!)
                double a = 1.0 + Math.ulp(1.0);
                double b = 1.0 - Math.ulp(1.0);
                double c = -1.0;
                rec(sb, "fmaD", () -> dbl(Math.fma(a, b, c)) + "|naive=" + dbl(a * b + c)
                        + "|eqS=" + (Double.doubleToLongBits(Math.fma(a, b, c)) == Double.doubleToLongBits(StrictMath.fma(a, b, c))));
                float fa = 1.0f + Math.ulp(1.0f);
                float fb = 1.0f - Math.ulp(1.0f);
                rec(sb, "fmaF", () -> flt(Math.fma(fa, fb, -1.0f)) + "|naive=" + flt(fa * fb - 1.0f));
                rec(sb, "fmaInf", () -> dbl(Math.fma(Double.MAX_VALUE, 2.0, -Double.MAX_VALUE)));
            }
            case 32 -> { // Math.round & rint half-way tie-breaking rules (+0.5, -0.5, 1.5, 2.5, -1.5, -2.5, NaN, Inf)
                double[] ds = {-2.5, -1.5, -0.5, -0.49999999999999994, -0.0, 0.0, 0.49999999999999994, 0.5, 1.5, 2.5,
                        Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 9e18, -9e18};
                double d = ds[r.nextInt(ds.length)];
                rec(sb, "d", () -> dbl(d) + "|rint=" + dbl(Math.rint(d)) + "|round=" + Math.round(d)
                        + "|fl=" + dbl(Math.floor(d)) + "|cl=" + dbl(Math.ceil(d)));
                float f = (float) d;
                rec(sb, "f", () -> flt(f) + "|round=" + Math.round(f));
            }
            case 33 -> { // Math.nextAfter, nextUp, nextDown, ulp, scalb around 0, MIN_VALUE, MAX_VALUE, Inf
                double[] ds = {0.0, -0.0, Double.MIN_VALUE, -Double.MIN_VALUE, Double.MIN_NORMAL, Double.MAX_VALUE,
                        -Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, Double.NaN};
                double d = ds[r.nextInt(ds.length)];
                rec(sb, "nxt", () -> dbl(d) + "|up=" + dbl(Math.nextUp(d)) + "|dn=" + dbl(Math.nextDown(d))
                        + "|na0=" + dbl(Math.nextAfter(d, 0.0)) + "|naInf=" + dbl(Math.nextAfter(d, Double.POSITIVE_INFINITY))
                        + "|ulp=" + dbl(Math.ulp(d)) + "|exp=" + Math.getExponent(d) + "|sc=" + dbl(Math.scalb(d, 1024)));
            }
            case 34 -> { // Math.min & max with -0.0, +0.0, NaN
                double[] ds = {-0.0, +0.0, Double.NaN, 1.0, -1.0};
                double a = ds[r.nextInt(ds.length)];
                double b = ds[r.nextInt(ds.length)];
                rec(sb, "d", () -> dbl(a) + "," + dbl(b) + "|min=" + dbl(Math.min(a, b)) + "|max=" + dbl(Math.max(a, b)));
                float fa = (float) a, fb = (float) b;
                rec(sb, "f", () -> flt(fa) + "," + flt(fb) + "|min=" + flt(Math.min(fa, fb)) + "|max=" + flt(Math.max(fa, fb)));
            }
            case 35 -> { // Math.clamp edge cases (-0.0, +0.0, NaN, inverted bounds)
                rec(sb, "z", () -> dbl(Math.clamp(-0.0, 0.0, 1.0)) + "|" + dbl(Math.clamp(0.0, -1.0, -0.0)));
                rec(sb, "nan", () -> dbl(Math.clamp(Double.NaN, 0.0, 1.0)));
                rec(sb, "bad1", () -> Math.clamp(0.5, 1.0, 0.0));
                rec(sb, "bad2", () -> Math.clamp(0.5, Double.NaN, 1.0));
                rec(sb, "bad3", () -> Math.clamp(0.5, 0.0, -0.0));
                rec(sb, "bad4", () -> Math.clamp(0.5f, 0.0f, -0.0f));
                rec(sb, "bad5", () -> Math.clamp(5L, 10L, 2L));
            }
            case 36 -> { // Math.IEEEremainder edge cases
                double[] ds = {5.0, -5.0, 3.0, -3.0, 6.0, 4.0, 0.0, -0.0, Double.POSITIVE_INFINITY, Double.NaN};
                double a = ds[r.nextInt(ds.length)];
                double b = ds[r.nextInt(ds.length)];
                rec(sb, "rem", () -> dbl(a) + "%" + dbl(b) + "=" + dbl(Math.IEEEremainder(a, b))
                        + "|eq=" + (Double.doubleToLongBits(Math.IEEEremainder(a, b)) == Double.doubleToLongBits(StrictMath.IEEEremainder(a, b))));
            }
            case 37 -> { // Character.codePointAt/Before/Count/offsetByCodePoints with unpaired surrogates & bounds
                char[] arr = {'A', '\uD800', '\uDC00', '\uD800', 'B', '\uDC00', 'C'};
                String s = new String(arr);
                List<String> out = new ArrayList<>();
                for (int i = 0; i < arr.length; i++) {
                    out.add(Integer.toHexString(Character.codePointAt(arr, i)) + "/" + Integer.toHexString(Character.codePointBefore(arr, i + 1)));
                }
                rec(sb, "unp", () -> out + "|cnt=" + Character.codePointCount(s, 0, s.length()));
                rec(sb, "oob1", () -> Character.codePointAt(arr, -1));
                rec(sb, "oob2", () -> Character.codePointBefore(arr, 0));
                rec(sb, "oob3", () -> Character.toChars(0x110000));
                rec(sb, "oob4", () -> Character.offsetByCodePoints(s, 0, 20));
            }
            case 38 -> { // Character.getName on unassigned, private use, CJK, Hangul, control, invalid
                int[] cps = {0x0000, 0x0041, 0x4E00, 0xAC00, 0xE000, 0x0378, 0x1F600, -1, 0x110000};
                int cp = cps[r.nextInt(cps.length)];
                rec(sb, "nm", () -> Integer.toHexString(cp) + "->" + Character.getName(cp));
            }
            case 39 -> { // StringBuffer edge cases: negative capacity/length, invalid indices, surrogates in reverse
                StringBuffer b = new StringBuffer("a\uD83D\uDE00\uD800\uDC01\uDC02\uD803z");
                b.reverse();
                rec(sb, "rev", () -> Arrays.toString(b.chars().toArray()));
                rec(sb, "e1", () -> new StringBuffer(-1));
                rec(sb, "e2", () -> { b.setLength(-1); return "ok"; });
                rec(sb, "e3", () -> b.repeat("x", -1));
                rec(sb, "e4", () -> b.charAt(100));
                rec(sb, "e5", () -> b.delete(5, 2));
                rec(sb, "e6", () -> b.appendCodePoint(0x110000));
            }
            case 40 -> { // BitSet edge cases: empty, large bit index, negative index exceptions, valueOf empty
                BitSet bs = new BitSet();
                bs.set(129);
                rec(sb, "big", () -> bs.length() + "," + bs.cardinality() + "," + bs.size()
                        + "|ps=" + bs.previousSetBit(128) + "|pc=" + bs.previousClearBit(129)
                        + "|ns=" + bs.nextSetBit(130));
                rec(sb, "emp", () -> BitSet.valueOf(new byte[0]).isEmpty() + "," + BitSet.valueOf(new long[0]).length());
                rec(sb, "e1", () -> new BitSet(-1));
                rec(sb, "e2", () -> { bs.set(-1); return "ok"; });
                rec(sb, "e3", () -> bs.get(5, 2));
                rec(sb, "e4", () -> bs.nextSetBit(-1));
                rec(sb, "e5", () -> bs.previousSetBit(-2));
            }
            case 41 -> { // Vector & Stack: subList, listIterator, sort, removeIf, replaceAll, retainAll, removeAll
                Vector<Integer> v = new Vector<>(List.of(5, 2, 8, 1, 9, 3));
                v.sort(Comparator.naturalOrder());
                v.replaceAll(x -> x * 10);
                v.removeIf(x -> x > 70);
                v.retainAll(List.of(10, 20, 30, 50));
                v.removeAll(List.of(20));
                List<Integer> sub = v.subList(0, 2);
                List<Integer> lit = new ArrayList<>();
                v.listIterator(1).forEachRemaining(lit::add);
                rec(sb, "v", () -> v + "|sub=" + sub + "|lit=" + lit + "|addAll=" + v.addAll(1, List.of(15, 16)) + "|" + v);
                rec(sb, "oob", () -> v.elementAt(99));
            }
            case 42 -> { // Hashtable: compute returning null removes entry, merge returning null removes entry, fail-fast iterator
                Hashtable<String, Integer> ht = new Hashtable<>();
                ht.put("a", 1); ht.put("b", 2);
                ht.compute("a", (k, v) -> null);
                ht.merge("b", 2, (o, nv) -> null);
                rec(sb, "rm", () -> ht.size() + "," + ht.isEmpty());
                ht.put("x", 1); ht.put("y", 2);
                var it = ht.keySet().iterator();
                it.next();
                ht.put("z", 3);
                rec(sb, "cme", () -> it.next());
            }
            case 43 -> { // Double & Float equals vs == on -0.0 and NaN, hashCode consistency
                Double dn1 = Double.valueOf(Double.NaN);
                Double dn2 = Double.valueOf(Double.longBitsToDouble(0x7FF8000000000001L));
                Double dp0 = Double.valueOf(+0.0);
                Double dm0 = Double.valueOf(-0.0);
                rec(sb, "d", () -> dn1.equals(dn2) + "," + (dn1.hashCode() == dn2.hashCode()) + "," + dn1.compareTo(dn2)
                        + "|" + dp0.equals(dm0) + "," + dp0.compareTo(dm0) + "," + Double.compare(-0.0, +0.0));
                Float fn1 = Float.valueOf(Float.NaN);
                Float fn2 = Float.valueOf(Float.intBitsToFloat(0x7FC00001));
                Float fp0 = Float.valueOf(+0.0f);
                Float fm0 = Float.valueOf(-0.0f);
                rec(sb, "f", () -> fn1.equals(fn2) + "," + (fn1.hashCode() == fn2.hashCode()) + "," + fn1.compareTo(fn2)
                        + "|" + fp0.equals(fm0) + "," + fp0.compareTo(fm0) + "," + Float.compare(-0.0f, +0.0f));
            }
            case 44 -> { // OptionalDouble equals/hashCode with -0.0 and NaN
                OptionalDouble a = OptionalDouble.of(-0.0);
                OptionalDouble b = OptionalDouble.of(+0.0);
                OptionalDouble n1 = OptionalDouble.of(Double.NaN);
                OptionalDouble n2 = OptionalDouble.of(Double.longBitsToDouble(0x7FF8000000000005L));
                rec(sb, "od", () -> a.equals(b) + "," + n1.equals(n2) + "," + (n1.hashCode() == n2.hashCode()));
            }
            case 45 -> { // Objects.deepEquals nested primitive & object arrays
                Object[] x1 = {new int[]{1, 2}, new double[]{-0.0, Double.NaN}, "s"};
                Object[] x2 = {new int[]{1, 2}, new double[]{+0.0, Double.NaN}, "s"};
                Object[] x3 = {new int[]{1, 2}, new double[]{-0.0, Double.NaN}, "s"};
                rec(sb, "de", () -> Objects.deepEquals(x1, x2) + "," + Objects.deepEquals(x1, x3)
                        + "," + Objects.deepEquals(new byte[]{1}, new short[]{1}));
            }
            case 46 -> { // StringTokenizer empty string, only delimiters, null string
                StringTokenizer empty = new StringTokenizer("");
                StringTokenizer only = new StringTokenizer("   \t\n  ");
                StringTokenizer ret = new StringTokenizer("::", ":", true);
                List<String> rt = new ArrayList<>();
                while (ret.hasMoreTokens()) rt.add(ret.nextToken());
                rec(sb, "st", () -> empty.countTokens() + "," + only.countTokens() + "|" + rt);
                rec(sb, "npe", () -> new StringTokenizer(null));
            }
            case 47 -> { // Math.floorDiv/ceilDiv/floorMod/ceilMod sign matrix
                int[] ns = {-7, -6, -1, 0, 1, 6, 7};
                int[] ds = {-3, -2, 2, 3};
                int a = ns[r.nextInt(ns.length)];
                int b = ds[r.nextInt(ds.length)];
                rec(sb, "mat", () -> a + "/" + b + " fd=" + Math.floorDiv(a, b) + " fm=" + Math.floorMod(a, b)
                        + " cd=" + Math.ceilDiv(a, b) + " cm=" + Math.ceilMod(a, b)
                        + " chkF=" + (Math.floorDiv(a, b) * b + Math.floorMod(a, b) == a)
                        + " chkC=" + (Math.ceilDiv(a, b) * b + Math.ceilMod(a, b) == a));
            }
            case 48 -> { // Character.UnicodeBlock & UnicodeScript boundary code points
                int[] cps = {0x0000, 0x007F, 0x0080, 0x00FF, 0x0100, 0x0370, 0x0400, 0x2000, 0x3040, 0x30A0, 0x4E00, 0xAC00, 0x1F600, 0x10FFFF};
                int cp = cps[r.nextInt(cps.length)];
                rec(sb, "cp", () -> Integer.toHexString(cp) + "|ub=" + Character.UnicodeBlock.of(cp)
                        + "|us=" + Character.UnicodeScript.of(cp));
                rec(sb, "invUb", () -> Character.UnicodeBlock.of(-1));
                rec(sb, "invUs", () -> Character.UnicodeScript.of(0x110000));
            }
            case 49 -> { // Integer/Long/Short/Byte parse/decode edge errors & leading '+'/'-'
                rec(sb, "ok", () -> Integer.parseInt("+42") + "," + Long.parseLong("+42")
                        + "," + Short.parseShort("+42") + "," + Byte.parseByte("+42")
                        + "," + Integer.decode("+0x10") + "," + Long.decode("+010"));
                rec(sb, "e1", () -> Integer.decode("0x"));
                rec(sb, "e2", () -> Short.decode("0x8000"));
                rec(sb, "e3", () -> Byte.decode("0x80"));
                rec(sb, "e4", () -> Integer.parseInt("10", 1));
                rec(sb, "e5", () -> Long.parseLong("10", 37));
            }
            case 50 -> { // java.util.function short-circuiting of Predicate.and / or & Consumer ordering
                int[] calls = {0};
                Predicate<Integer> f = x -> { calls[0] |= 1; return false; };
                Predicate<Integer> t = x -> { calls[0] |= 2; return true; };
                boolean r1 = f.and(t).test(0);
                int c1 = calls[0];
                calls[0] = 0;
                boolean r2 = t.or(f).test(0);
                int c2 = calls[0];
                rec(sb, "sc", () -> r1 + ":" + c1 + "|" + r2 + ":" + c2);
            }
            default -> { // case 51: StrictMath trigonometric identities & range boundaries
                double x = r.range(-100, 100) / 10.0;
                double s = StrictMath.sin(x);
                double c = StrictMath.cos(x);
                double t = StrictMath.tan(x);
                rec(sb, "id", () -> dbl(s) + "|" + dbl(c) + "|" + dbl(t)
                        + "|pyth=" + (StrictMath.abs(s * s + c * c - 1.0) < 1e-12)
                        + "|asin=" + dbl(StrictMath.asin(StrictMath.clamp(s, -1.0, 1.0)))
                        + "|acos=" + dbl(StrictMath.acos(StrictMath.clamp(c, -1.0, 1.0)))
                        + "|atan=" + dbl(StrictMath.atan(t)));
            }
        }
        return sb.toString();
    }
}
