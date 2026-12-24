package java.lang.invoke;

import java.util.ArrayList;
import java.util.List;

/** The model of java.lang.invoke.MethodType: what a method takes and gives. Two alike are equal, not the same object. */
public final class MethodType implements java.io.Serializable {
    private static final long serialVersionUID = 292L;

    private final Class<?> gives;
    private final Class<?>[] takes;

    private MethodType(Class<?> gives, Class<?>[] takes) {
        if (gives == null) throw new NullPointerException();
        for (Class<?> type : takes) if (type == null) throw new NullPointerException();
        for (Class<?> type : takes) if (type == Void.TYPE) throw new IllegalArgumentException("parameter type cannot be void");
        this.gives = gives;
        this.takes = takes;
    }

    public static MethodType methodType(Class<?> rtype, Class<?>[] ptypes) {
        return new MethodType(rtype, ptypes.clone());
    }

    public static MethodType methodType(Class<?> rtype, List<Class<?>> ptypes) {
        return new MethodType(rtype, ptypes.toArray(new Class<?>[0]));
    }

    public static MethodType methodType(Class<?> rtype, Class<?> ptype0, Class<?>... ptypes) {
        Class<?>[] all = new Class<?>[ptypes.length + 1];
        all[0] = ptype0;
        System.arraycopy(ptypes, 0, all, 1, ptypes.length);
        return new MethodType(rtype, all);
    }

    public static MethodType methodType(Class<?> rtype) {
        return new MethodType(rtype, new Class<?>[0]);
    }

    public static MethodType methodType(Class<?> rtype, Class<?> ptype0) {
        return new MethodType(rtype, new Class<?>[] {ptype0});
    }

    public static MethodType methodType(Class<?> rtype, MethodType ptypes) {
        return new MethodType(rtype, ptypes.takes);
    }

    /** The type of a descriptor: Java's own types' and the classes' that Class.forName finds. */
    public static MethodType fromMethodDescriptorString(String descriptor, ClassLoader loader) throws IllegalArgumentException, TypeNotPresentException {
        if (!descriptor.startsWith("(") || descriptor.indexOf(')') < 0 || descriptor.indexOf('.') >= 0) throw new IllegalArgumentException("not a method descriptor: ".concat(descriptor));
        List<Class<?>> takes = new ArrayList<>();
        int at = 1;
        while (descriptor.charAt(at) != ')') {
            int end = end(descriptor, at);
            takes.add(type(descriptor.substring(at, end)));
            at = end;
        }
        int end = end(descriptor, at + 1);
        if (end != descriptor.length()) throw new IllegalArgumentException("not a method descriptor: ".concat(descriptor));
        return methodType(type(descriptor.substring(at + 1)), takes);
    }

    private static int end(String descriptor, int at) {
        while (at < descriptor.length() && descriptor.charAt(at) == '[') at++;
        if (at >= descriptor.length()) throw new IllegalArgumentException("not a method descriptor: ".concat(descriptor));
        if (descriptor.charAt(at) != 'L') return at + 1;
        int end = descriptor.indexOf(';', at);
        if (end < 0) throw new IllegalArgumentException("not a method descriptor: ".concat(descriptor));
        return end + 1;
    }

    private static Class<?> type(String descriptor) {
        return switch (descriptor.charAt(0)) {
            case 'V' -> Void.TYPE;
            case 'Z' -> Boolean.TYPE;
            case 'B' -> Byte.TYPE;
            case 'C' -> Character.TYPE;
            case 'S' -> Short.TYPE;
            case 'I' -> Integer.TYPE;
            case 'J' -> Long.TYPE;
            case 'F' -> Float.TYPE;
            case 'D' -> Double.TYPE;
            case 'L' -> {
                String name = descriptor.substring(1, descriptor.length() - 1).replace('/', '.');
                if (name.equals("java.lang.Object")) yield Object.class;
                if (name.equals("java.lang.String")) yield String.class;
                try {
                    yield Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new TypeNotPresentException(name, e);
                }
            }
            default -> throw new UnsupportedOperationException("an array's class made from its descriptor isn't modelled (horizon-port-neoforge): ".concat(descriptor));
        };
    }

    public Class<?> returnType() {
        return gives;
    }

    public int parameterCount() {
        return takes.length;
    }

    public Class<?> parameterType(int num) {
        return takes[num];
    }

    public Class<?>[] parameterArray() {
        return takes.clone();
    }

    public List<Class<?>> parameterList() {
        return List.of(takes);
    }

    public MethodType changeReturnType(Class<?> nrtype) {
        return new MethodType(nrtype, takes);
    }

    public MethodType changeParameterType(int num, Class<?> nptype) {
        Class<?>[] all = takes.clone();
        all[num] = nptype;
        return new MethodType(gives, all);
    }

    public MethodType dropParameterTypes(int start, int end) {
        if (start < 0 || start > end || end > takes.length) throw new IndexOutOfBoundsException();
        Class<?>[] all = new Class<?>[takes.length - (end - start)];
        System.arraycopy(takes, 0, all, 0, start);
        System.arraycopy(takes, end, all, start, takes.length - end);
        return new MethodType(gives, all);
    }

    private static final int ERASE = 0, WRAP = 1, UNWRAP = 2, GENERIC = 3;

    private static Class<?> changed(Class<?> type, int how) {
        if (how == GENERIC) return Object.class;
        if (how == ERASE) return type.isPrimitive() ? type : Object.class;
        boolean wrap = how == WRAP;
        if (type == (wrap ? Void.TYPE : Void.class)) return wrap ? Void.class : Void.TYPE;
        if (type == (wrap ? Boolean.TYPE : Boolean.class)) return wrap ? Boolean.class : Boolean.TYPE;
        if (type == (wrap ? Byte.TYPE : Byte.class)) return wrap ? Byte.class : Byte.TYPE;
        if (type == (wrap ? Character.TYPE : Character.class)) return wrap ? Character.class : Character.TYPE;
        if (type == (wrap ? Short.TYPE : Short.class)) return wrap ? Short.class : Short.TYPE;
        if (type == (wrap ? Integer.TYPE : Integer.class)) return wrap ? Integer.class : Integer.TYPE;
        if (type == (wrap ? Long.TYPE : Long.class)) return wrap ? Long.class : Long.TYPE;
        if (type == (wrap ? Float.TYPE : Float.class)) return wrap ? Float.class : Float.TYPE;
        if (type == (wrap ? Double.TYPE : Double.class)) return wrap ? Double.class : Double.TYPE;
        return type;
    }

    private MethodType changed(int how) {
        Class<?>[] all = new Class<?>[takes.length];
        for (int i = 0; i < all.length; i++) all[i] = changed(takes[i], how);
        return new MethodType(changed(gives, how), all);
    }

    public MethodType erase() {
        return changed(ERASE);
    }

    public MethodType generic() {
        return changed(GENERIC);
    }

    public MethodType wrap() {
        return changed(WRAP);
    }

    public MethodType unwrap() {
        return changed(UNWRAP);
    }

    public boolean hasPrimitives() {
        if (gives.isPrimitive()) return true;
        for (Class<?> type : takes) if (type.isPrimitive()) return true;
        return false;
    }

    @Override
    public boolean equals(Object x) {
        if (!(x instanceof MethodType other) || gives != other.gives || takes.length != other.takes.length) return false;
        for (int i = 0; i < takes.length; i++) if (takes[i] != other.takes[i]) return false;
        return true;
    }

    /** As the specification has it, from its types' hashes, which are their objects' own. */
    @Override
    public int hashCode() {
        int hash = 31 + gives.hashCode();
        for (Class<?> type : takes) hash = 31 * hash + type.hashCode();
        return hash;
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder("(");
        for (int i = 0; i < takes.length; i++) {
            if (i > 0) b.append(',');
            b.append(takes[i].getSimpleName());
        }
        return b.append(')').append(gives.getSimpleName()).toString();
    }
}
