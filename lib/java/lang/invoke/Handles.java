package java.lang.invoke;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Not the JDK's: the kinds of method handles MethodHandles makes here. */
final class Handles {
    private Handles() {}

    /** A field read, or written. */
    static final class OfField extends MethodHandle {
        private final Field field;
        private final boolean written;

        OfField(Field field, boolean written) {
            super(written ? MethodType.methodType(Void.TYPE, field.getDeclaringClass(), field.getType()) : MethodType.methodType(field.getType(), field.getDeclaringClass()));
            this.field = field;
            this.written = written;
        }

        @Override
        Object run(Object[] given) throws Throwable {
            if (!written) return field.get(given[0]);
            field.set(given[0], given[1]);
            return null;
        }
    }

    /** A method called, its object the first value unless it is static. */
    static final class OfMethod extends MethodHandle {
        private final Method method;
        private final boolean fixed;

        OfMethod(Method method, Class<?> on) {
            super((method.getModifiers() & 8) != 0 ? MethodType.methodType(method.getReturnType(), method.getParameterTypes())
                    : MethodType.methodType(method.getReturnType(), on, method.getParameterTypes()));
            this.method = method;
            this.fixed = (method.getModifiers() & 8) != 0;
        }

        @Override
        Object run(Object[] given) throws Throwable {
            if (fixed) return method.jCall(null, given);
            Object[] values = new Object[given.length - 1];
            System.arraycopy(given, 1, values, 0, values.length);
            return method.jCall(given[0], values);
        }
    }

    /** MethodHandles.exactInvoker: the handle that is its first value, called with the others. */
    static final class Invoker extends MethodHandle {
        Invoker(MethodType type) {
            super(MethodType.methodType(type.returnType(), MethodHandle.class, type.parameterArray()));
        }

        @Override
        Object run(Object[] given) throws Throwable {
            Object[] values = new Object[given.length - 1];
            System.arraycopy(given, 1, values, 0, values.length);
            return ((MethodHandle) given[0]).jInvoke(values);
        }
    }

    /** LambdaMetafactory.metafactory's: given what it captures, an object whose one method runs a handle with that, then its own values. */
    static final class Maker extends MethodHandle {
        private final MethodHandle runs;

        Maker(MethodType type, MethodHandle runs) {
            super(type);
            this.runs = runs;
        }

        @Override
        Object run(Object[] given) {
            Class<?> made = type().returnType();
            if (made == java.util.function.Function.class) return new AFunction(runs, given.clone());
            if (made == java.util.function.BiConsumer.class) return new ABiConsumer(runs, given.clone());
            if (made == java.util.function.ObjIntConsumer.class) return new AnObjIntConsumer(runs, given.clone());
            if (made == java.util.function.ObjLongConsumer.class) return new AnObjLongConsumer(runs, given.clone());
            if (made == java.util.function.ObjDoubleConsumer.class) return new AnObjDoubleConsumer(runs, given.clone());
            throw new UnsupportedOperationException("LambdaMetafactory called by a mod makes no ".concat(made.getName()).concat(" here (horizon-port-neoforge)"));
        }
    }

    /** What an object made so runs: what a lambda's method that declares nothing throws, thrown as it is. */
    private abstract static class Runs {
        private final MethodHandle runs;
        private final Object[] captured;

        Runs(MethodHandle runs, Object[] captured) {
            this.runs = runs;
            this.captured = captured;
        }

        Object with(Object... values) {
            Object[] all = new Object[captured.length + values.length];
            System.arraycopy(captured, 0, all, 0, captured.length);
            System.arraycopy(values, 0, all, captured.length, values.length);
            try {
                return runs.jInvoke(all);
            } catch (Throwable e) {
                throw Handles.<RuntimeException>thrown(e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static <E extends Throwable> RuntimeException thrown(Throwable e) throws E {
        throw (E) e;
    }

    private static final class AFunction extends Runs implements java.util.function.Function<Object, Object> {
        AFunction(MethodHandle runs, Object[] captured) {
            super(runs, captured);
        }

        @Override
        public Object apply(Object t) {
            return with(t);
        }
    }

    private static final class ABiConsumer extends Runs implements java.util.function.BiConsumer<Object, Object> {
        ABiConsumer(MethodHandle runs, Object[] captured) {
            super(runs, captured);
        }

        @Override
        public void accept(Object t, Object u) {
            with(t, u);
        }
    }

    private static final class AnObjIntConsumer extends Runs implements java.util.function.ObjIntConsumer<Object> {
        AnObjIntConsumer(MethodHandle runs, Object[] captured) {
            super(runs, captured);
        }

        @Override
        public void accept(Object t, int value) {
            with(t, Integer.valueOf(value));
        }
    }

    private static final class AnObjLongConsumer extends Runs implements java.util.function.ObjLongConsumer<Object> {
        AnObjLongConsumer(MethodHandle runs, Object[] captured) {
            super(runs, captured);
        }

        @Override
        public void accept(Object t, long value) {
            with(t, Long.valueOf(value));
        }
    }

    private static final class AnObjDoubleConsumer extends Runs implements java.util.function.ObjDoubleConsumer<Object> {
        AnObjDoubleConsumer(MethodHandle runs, Object[] captured) {
            super(runs, captured);
        }

        @Override
        public void accept(Object t, double value) {
            with(t, Double.valueOf(value));
        }
    }
}
