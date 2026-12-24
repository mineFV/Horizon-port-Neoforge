package java.lang.reflect;

/** The model of java.lang.reflect.Field: one of the mod's classes' that its code finds by its name (JarMembers). A static one's value isn't modelled. */
public final class Field extends AccessibleObject implements Member {
    private final int number;
    private final Class<?> owner;
    private final Class<?> type;

    private Field(int number, Class<?> owner) {
        this.number = number;
        this.owner = owner;
        this.type = JarMembers.type(number, -1);
    }

    /** Class.getDeclaredField's. Not the JDK's API. */
    public static Field jDeclared(Class<?> owner, String name) {
        for (int i = 0; i < JarMembers.count(); i++) if (JarMembers.is(i, owner, name, false)) return new Field(i, owner);
        throw JarMembers.unknown(owner, "field", name);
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
        return JarMembers.access(number) & 0x50DF;
    }

    @Override
    public boolean isSynthetic() {
        return (JarMembers.access(number) & 0x1000) != 0;
    }

    public Class<?> getType() {
        return type;
    }

    private Object of(Object obj) {
        if ((JarMembers.access(number) & 8) != 0) throw new UnsupportedOperationException("a static field's value by reflection isn't modelled (horizon-port-neoforge)");
        if (obj == null) throw new NullPointerException("Cannot invoke \"Object.getClass()\" because \"obj\" is null");
        if (!owner.isInstance(obj)) throw new IllegalArgumentException("Can not get ".concat(type.getName()).concat(" field ").concat(owner.getName()).concat(".").concat(getName()).concat(" on ").concat(obj.getClass().getName()));
        return obj;
    }

    public Object get(Object obj) throws IllegalAccessException {
        Object from = of(obj);
        if (!type.isPrimitive()) return JarMembers.getA(number, from);
        if (type == Long.TYPE) return Long.valueOf(JarMembers.getJ(number, from));
        if (type == Float.TYPE) return Float.valueOf(JarMembers.getF(number, from));
        if (type == Double.TYPE) return Double.valueOf(JarMembers.getD(number, from));
        return JarMembers.boxed(type, JarMembers.getI(number, from));
    }

    public void set(Object obj, Object value) throws IllegalAccessException {
        Object to = of(obj);
        if (!type.isPrimitive()) {
            if (value != null && !type.isInstance(value)) throw JarMembers.wrong(type, value);
            JarMembers.putA(number, to, value);
        } else if (type == Long.TYPE) JarMembers.putJ(number, to, JarMembers.toLong(type, value));
        else if (type == Float.TYPE) JarMembers.putF(number, to, JarMembers.toFloat(type, value));
        else if (type == Double.TYPE) JarMembers.putD(number, to, JarMembers.toDouble(type, value));
        else JarMembers.putI(number, to, JarMembers.toInt(type, value));
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof Field f && f.number == number;
    }

    @Override
    public int hashCode() {
        return owner.getName().hashCode() ^ getName().hashCode();
    }
}
