package com.example.numbers;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.invoke.CallSite;
import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.ObjIntConsumer;

/** Members found by their names, as a mod finds those its own annotation is on: read, written, called, through reflection and method handles. */
public final class Named {
    private Named() {}

    /** What the mod marks its fields with, and the methods it says to go through. */
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    @interface Marked {
        String getter() default "";

        String setter() default "";
    }

    enum Mood {
        CALM, LOUD
    }

    static class Base {
        @Marked
        private int many = 4;
        @Marked(getter = "half", setter = "setHalf")
        int halved = 10;
        int asked;

        int half() {
            asked++;
            return halved / 2;
        }

        void setHalf(int half) {
            halved = half * 2;
        }
    }

    static final class Kept extends Base {
        @Marked
        private long big = 1L << 40;
        @Marked
        private float small = 0.5F;
        @Marked
        private double exact = 0.1;
        @Marked
        private boolean on = true;
        @Marked
        private byte tiny = -3;
        @Marked
        private char letter = 'k';
        @Marked
        private short less = -300;
        @Marked
        private String text = "kept";
        @Marked
        private Mood mood = Mood.CALM;
        @Marked
        private int[] row = {1, 2, 3};
        private double digging = 2.5;

        @Override
        int half() {
            return -halved;
        }

        private String join(String with) {
            return text + with;
        }

        private static long twice(long of) {
            return of * 2;
        }

        boolean fails(boolean really) {
            if (really) throw new IllegalStateException("as asked");
            return true;
        }
    }

    private static final MethodHandles.Lookup LOOKUP = MethodHandles.lookup();
    static final Class<?> MARK = Marked.class;

    private static Field field(Class<?> of, String name) throws ReflectiveOperationException {
        Field field = of.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    /** As Mekanism's LambdaMetaFactoryUtil makes them: a function that reads a field, or calls the method said. */
    @SuppressWarnings("unchecked")
    private static Function<Object, Object> getter(Field field, Class<?> of, String through) throws Throwable {
        if (through.isEmpty()) {
            MethodHandle read = LOOKUP.unreflectGetter(field);
            MethodType type = read.type();
            if (field.getType().isPrimitive()) type = type.wrap().dropParameterTypes(0, 0);
            CallSite site = LambdaMetafactory.metafactory(LOOKUP, "apply", MethodType.methodType(Function.class, MethodHandle.class), type.erase(),
                    MethodHandles.exactInvoker(read.type()), type);
            return (Function<Object, Object>) site.getTarget().invokeExact(read);
        }
        CallSite site = LambdaMetafactory.metafactory(LOOKUP, "apply", MethodType.methodType(Function.class), MethodType.methodType(Object.class, Object.class),
                LOOKUP.findVirtual(of, through, MethodType.methodType(field.getType())), MethodType.methodType(field.getType(), of));
        return (Function<Object, Object>) site.getTarget().invokeExact();
    }

    @SuppressWarnings("unchecked")
    private static BiConsumer<Object, Object> setter(Field field) throws Throwable {
        MethodHandle write = LOOKUP.unreflectSetter(field);
        MethodType type = write.type();
        if (field.getType().isPrimitive()) type = type.wrap().changeReturnType(void.class);
        CallSite site = LambdaMetafactory.metafactory(LOOKUP, "accept", MethodType.methodType(BiConsumer.class, MethodHandle.class), type.erase(),
                MethodHandles.exactInvoker(write.type()), type);
        return (BiConsumer<Object, Object>) site.getTarget().invokeExact(write);
    }

    @SuppressWarnings("unchecked")
    private static ObjIntConsumer<Object> through(Class<?> of, String name) throws Throwable {
        CallSite site = LambdaMetafactory.metafactory(LOOKUP, "accept", MethodType.methodType(ObjIntConsumer.class), MethodType.methodType(void.class, Object.class, int.class),
                LOOKUP.findVirtual(of, name, MethodType.methodType(void.class, int.class)), MethodType.methodType(void.class, of, int.class));
        return (ObjIntConsumer<Object>) site.getTarget().invokeExact();
    }

    private static String said(Throwable e) {
        return e.getClass().getSimpleName() + ": " + e.getMessage() + (e.getCause() == null ? "" : " < " + e.getCause());
    }

    private static final String[] FIELDS = {"big", "small", "exact", "on", "tiny", "letter", "less", "text", "mood", "row"};

    public static String named(int n) throws Throwable {
        Kept kept = new Kept();
        StringBuilder b = new StringBuilder();
        switch (n) {
            case 0 -> {
                for (String name : FIELDS) {
                    Field f = field(Kept.class, name);
                    Object v = f.get(kept);
                    b.append(f.getName()).append(' ').append(f.getType()).append(' ').append(f.getModifiers()).append(' ').append(v instanceof int[] r ? r.length : v)
                            .append(' ').append(f.getDeclaringClass().getSimpleName()).append("; ");
                }
                b.append(field(Base.class, "many").get(kept));
            }
            case 1 -> {
                Object[] news = {7L, -1.5F, 1e300, false, (byte) 9, 'z', (short) 5, null, Mood.LOUD, new int[2]};
                for (int i = 0; i < FIELDS.length; i++) {
                    Field f = field(Kept.class, FIELDS[i]);
                    f.set(kept, news[i]);
                    Object v = f.get(kept);
                    b.append(v instanceof int[] r ? r.length : v).append(' ');
                }
                // What widens, does.
                field(Kept.class, "exact").set(kept, 3);
                field(Kept.class, "big").set(kept, 'a');
                field(Kept.class, "small").set(kept, 12L);
                field(Base.class, "many").set(kept, (short) -8);
                b.append(kept.exact).append(kept.big).append(' ').append(kept.small).append(((Base) kept).many);
            }
            case 2 -> {
                for (String name : FIELDS) {
                    Field f = field(Kept.class, name);
                    Function<Object, Object> get = getter(f, Kept.class, "");
                    BiConsumer<Object, Object> set = setter(f);
                    Object v = get.apply(kept);
                    set.accept(kept, v);
                    b.append(v instanceof int[] r ? r[1] : v).append(' ');
                }
                setter(field(Kept.class, "text")).accept(kept, "new");
                setter(field(Kept.class, "tiny")).accept(kept, (byte) 77);
                b.append(kept.text).append(kept.tiny);
            }
            case 3 -> {
                Base base = new Base();
                Field f = field(Base.class, "halved");
                Function<Object, Object> half = getter(f, Base.class, "half");
                through(Base.class, "setHalf").accept(base, 21);
                through(Base.class, "setHalf").accept(kept, 4);
                b.append(half.apply(base)).append(' ').append(half.apply(kept)).append(' ').append(base.asked).append(base.halved).append(' ').append(kept.halved);
            }
            case 4 -> {
                Method join = found(Kept.class, "join", String.class), twice = found(Kept.class, "twice", long.class);
                b.append(join.invoke(kept, "+")).append(twice.invoke(null, 21L)).append(twice.invoke(null, 4)).append(join.getReturnType().getSimpleName()).append(twice.getParameterCount())
                        .append(join.getModifiers()).append(twice.getModifiers());
                MethodHandle handle = LOOKUP.unreflect(join), dig = LOOKUP.unreflectGetter(dug(Kept.class, "digging"));
                b.append((String) handle.invokeExact(kept, "!")).append((double) dig.invokeExact(kept)).append(handle.type()).append(dig.type());
                double through = (double) dig.invoke(kept);
                b.append(through);
            }
            case 5 -> {
                Method fails = found(Kept.class, "fails", boolean.class);
                b.append(fails.invoke(kept, false));
                try {
                    fails.invoke(kept, true);
                } catch (ReflectiveOperationException e) {
                    b.append(said(e));
                }
                try {
                    boolean never = (boolean) LOOKUP.unreflect(fails).invokeExact(kept, true);
                    b.append(never);
                } catch (IllegalStateException e) {
                    b.append(said(e));
                }
                try {
                    fails.invoke(null, true);
                } catch (NullPointerException e) {
                    b.append("no object");
                }
                try {
                    fails.invoke("text", true);
                } catch (IllegalArgumentException e) {
                    b.append("; not one");
                }
                try {
                    fails.invoke(kept, "text");
                } catch (IllegalArgumentException e) {
                    b.append("; ").append(e.getMessage());
                }
                try {
                    fails.invoke(kept);
                } catch (IllegalArgumentException e) {
                    b.append("; ").append(e.getMessage());
                }
                try {
                    field(Kept.class, "big").set(kept, 1.5);
                } catch (IllegalArgumentException e) {
                    b.append("; no double in a long");
                }
                try {
                    field(Kept.class, "text").set(kept, 1);
                } catch (IllegalArgumentException e) {
                    b.append("; no number in a text");
                }
                try {
                    field(Kept.class, "text").get("text");
                } catch (IllegalArgumentException e) {
                    b.append("; no such object");
                }
            }
            case 6 -> {
                Object[] arrays = {new int[] {1, 2}, new long[] {3}, new double[] {0.5}, new float[] {0.25F}, new boolean[] {true}, new byte[] {-1}, new char[] {'c'}, new short[] {9},
                    new String[] {"s", null}, new int[][] {{5}}};
                Object[] values = {7, 8, 9L, 10, false, (byte) 3, 'd', (byte) 4, "t", new int[] {6}};
                for (int i = 0; i < arrays.length; i++) {
                    Object v = Array.get(arrays[i], 0);
                    Array.set(arrays[i], 0, values[i]);
                    Object w = Array.get(arrays[i], 0);
                    b.append(Array.getLength(arrays[i])).append(v instanceof int[] r ? r[0] : v).append(w instanceof int[] r ? r[0] : w).append(' ');
                }
                Object[] wrong = {new int[] {1}, 1.5, new long[] {1}, "x", new String[] {"s"}, 1, "text", 0, new boolean[] {true}, 1};
                for (int i = 0; i < wrong.length; i += 2) {
                    try {
                        Array.set(wrong[i], 0, wrong[i + 1]);
                        b.append("set");
                    } catch (IllegalArgumentException e) {
                        b.append(e.getMessage()).append(", ");
                    }
                }
                try {
                    Array.getLength(null);
                } catch (NullPointerException e) {
                    b.append("none; ");
                }
                try {
                    Array.get(new int[1], 3);
                } catch (ArrayIndexOutOfBoundsException e) {
                    b.append(e.getMessage());
                }
            }
            case 7 -> {
                MethodType t = MethodType.methodType(int.class, String.class, long.class, Object[].class);
                b.append(t).append(t.wrap()).append(t.wrap().unwrap()).append(t.erase()).append(t.generic()).append(t.dropParameterTypes(0, 2)).append(t.changeReturnType(void.class))
                        .append(t.parameterCount()).append(t.parameterType(1)).append(t.parameterList()).append(t.hasPrimitives()).append(t.equals(MethodType.methodType(int.class, new Class<?>[] {String.class, long.class, Object[].class})))
                        .append(t.equals(t.wrap())).append(MethodType.methodType(void.class).wrap()).append(MethodType.fromMethodDescriptorString("(IJLjava/lang/String;)V", null));
                try {
                    t.dropParameterTypes(2, 5);
                } catch (IndexOutOfBoundsException e) {
                    b.append(" out");
                }
                try {
                    MethodType.methodType(int.class, void.class);
                } catch (IllegalArgumentException e) {
                    b.append(' ').append(e.getMessage());
                }
            }
            default -> {
                Class<?> found = Class.forName("com.example.numbers.Named$Kept");
                b.append(found == Kept.class).append(found.getSimpleName()).append(MARK.getSimpleName());
                for (Mood m : (Mood[]) field(Kept.class, "mood").getType().getEnumConstants()) b.append(m);
                for (ElementType t : ElementType.values()) b.append(' ').append(t.ordinal()).append(t);
            }
        }
        return b.toString();
    }

    private static Method found(Class<?> of, String name, Class<?>... takes) throws ReflectiveOperationException {
        Method method = of.getDeclaredMethod(name, takes);
        method.setAccessible(true);
        return method;
    }

    private static Field dug(Class<?> of, String name) throws ReflectiveOperationException {
        return field(of, name);
    }
}
