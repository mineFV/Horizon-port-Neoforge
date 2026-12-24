package java.lang.reflect;

/** The model of java.lang.reflect.Method: one of the mod's classes' that its code finds by its name (JarMembers), called with one parameter at most. */
public final class Method extends Executable {
    private final int number;
    private final Class<?> owner;
    private final Class<?>[] takes;

    private Method(int number, Class<?> owner) {
        this.number = number;
        this.owner = owner;
        this.takes = types(number);
    }

    private static Class<?>[] types(int number) {
        int n = 0;
        while (JarMembers.type(number, n) != null) n++;
        Class<?>[] types = new Class<?>[n];
        for (int i = 0; i < n; i++) types[i] = JarMembers.type(number, i);
        return types;
    }

    private static boolean same(Class<?>[] a, Class<?>[] b) {
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) if (a[i] != b[i]) return false;
        return true;
    }

    /** Class.getDeclaredMethod's. Not the JDK's API. */
    public static Method jDeclared(Class<?> owner, String name, Class<?>[] takes) {
        for (int i = 0; i < JarMembers.count(); i++) if (JarMembers.is(i, owner, name, true) && same(types(i), takes)) return new Method(i, owner);
        throw JarMembers.unknown(owner, "method", name);
    }

    /** MethodHandles.Lookup.findVirtual's: a class's own, else the nearest above it. Not the JDK's API. */
    public static Method jFound(Class<?> of, String name, Class<?> gives, Class<?>[] takes) {
        for (Class<?> c = of; c != null; c = c.getSuperclass()) {
            for (int i = 0; i < JarMembers.count(); i++) {
                if (JarMembers.is(i, c, name, true) && JarMembers.type(i, -1) == gives && same(types(i), takes)) return new Method(i, c);
            }
        }
        throw JarMembers.unknown(of, "method", name);
    }

    @Override
    public Class<?> getDeclaringClass() {
        return owner;
    }

    @Override
    public String getName() {
        return JarMembers.name(number);
    }

    @Override
    public int getModifiers() {
        return JarMembers.access(number) & 0xD3F;
    }

    @Override
    public boolean isSynthetic() {
        return (JarMembers.access(number) & 0x1000) != 0;
    }

    public Class<?> getReturnType() {
        return JarMembers.type(number, -1);
    }

    @Override
    public Class<?>[] getParameterTypes() {
        return takes.clone();
    }

    public Object invoke(Object obj, Object... args) throws IllegalAccessException, InvocationTargetException {
        Object[] given = args == null ? new Object[0] : args;
        check(obj, given);
        try {
            return run(obj, given);
        } catch (Throwable e) {
            throw new InvocationTargetException(e);
        }
    }

    /** Called: what it gives in its box (null for nothing), what it throws as it is. Not the JDK's API. */
    public Object jCall(Object on, Object[] given) throws Throwable {
        check(on, given);
        return run(on, given);
    }

    private void check(Object on, Object[] given) {
        boolean fixed = (JarMembers.access(number) & 8) != 0;
        if (!fixed && on == null) throw new NullPointerException("the object of a method called by reflection is null");
        if (!fixed && !owner.isInstance(on)) throw new IllegalArgumentException("object is not an instance of declaring class");
        if (given.length != takes.length) throw new IllegalArgumentException("wrong number of arguments: ".concat(String.valueOf(given.length)).concat(" expected: ").concat(String.valueOf(takes.length)));
        if (takes.length > 1) throw new UnsupportedOperationException("a method of several parameters called by its name isn't modelled (horizon-port-neoforge): ".concat(getName()));
        if (takes.length == 1) {
            Class<?> type = takes[0];
            if (!type.isPrimitive() ? given[0] != null && !type.isInstance(given[0]) : !JarMembers.fits(type, given[0])) throw new IllegalArgumentException("argument type mismatch");
        }
    }

    private Object run(Object on, Object[] given) throws Throwable {
        Object a = null;
        int n = 0;
        long l = 0;
        float f = 0;
        double d = 0;
        if (takes.length == 1) {
            Class<?> type = takes[0];
            if (!type.isPrimitive()) a = given[0];
            else if (type == Long.TYPE) l = JarMembers.toLong(type, given[0]);
            else if (type == Float.TYPE) f = JarMembers.toFloat(type, given[0]);
            else if (type == Double.TYPE) d = JarMembers.toDouble(type, given[0]);
            else n = JarMembers.toInt(type, given[0]);
        }
        Class<?> gives = getReturnType();
        if (gives == Void.TYPE) {
            JarMembers.callV(number, on, a, n, l, f, d);
            return null;
        }
        if (!gives.isPrimitive()) return JarMembers.callA(number, on, a, n, l, f, d);
        if (gives == Long.TYPE) return Long.valueOf(JarMembers.callJ(number, on, a, n, l, f, d));
        if (gives == Float.TYPE) return Float.valueOf(JarMembers.callF(number, on, a, n, l, f, d));
        if (gives == Double.TYPE) return Double.valueOf(JarMembers.callD(number, on, a, n, l, f, d));
        return JarMembers.boxed(gives, JarMembers.callI(number, on, a, n, l, f, d));
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Method m && m.number == number;
    }

    @Override
    public int hashCode() {
        return owner.getName().hashCode() ^ getName().hashCode();
    }
}
