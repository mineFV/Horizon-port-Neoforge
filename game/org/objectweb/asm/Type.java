package org.objectweb.asm;

/**
 * The stand-in for ASM's Type (shipped with the game), of a field or a class: made of its descriptor or a class, its name as Java writes it, equal to
 * another of the same descriptor. From its documentation, observed (probe/ScanProbe). A method's types aren't modelled.
 */
public final class Type {
    public static final int VOID = 0, BOOLEAN = 1, CHAR = 2, BYTE = 3, SHORT = 4, INT = 5, FLOAT = 6, LONG = 7, DOUBLE = 8, ARRAY = 9, OBJECT = 10, METHOD = 11;
    public static final Type VOID_TYPE = new Type(VOID, "V");
    public static final Type BOOLEAN_TYPE = new Type(BOOLEAN, "Z");
    public static final Type CHAR_TYPE = new Type(CHAR, "C");
    public static final Type BYTE_TYPE = new Type(BYTE, "B");
    public static final Type SHORT_TYPE = new Type(SHORT, "S");
    public static final Type INT_TYPE = new Type(INT, "I");
    public static final Type FLOAT_TYPE = new Type(FLOAT, "F");
    public static final Type LONG_TYPE = new Type(LONG, "J");
    public static final Type DOUBLE_TYPE = new Type(DOUBLE, "D");

    private final int sort;
    private final String descriptor;

    private Type(int sort, String descriptor) {
        this.sort = sort;
        this.descriptor = descriptor;
    }

    public static Type getType(String typeDescriptor) {
        switch (typeDescriptor.charAt(0)) {
            case 'V':
                return VOID_TYPE;
            case 'Z':
                return BOOLEAN_TYPE;
            case 'C':
                return CHAR_TYPE;
            case 'B':
                return BYTE_TYPE;
            case 'S':
                return SHORT_TYPE;
            case 'I':
                return INT_TYPE;
            case 'F':
                return FLOAT_TYPE;
            case 'J':
                return LONG_TYPE;
            case 'D':
                return DOUBLE_TYPE;
            case '[':
                return new Type(ARRAY, typeDescriptor);
            case 'L':
                return new Type(OBJECT, typeDescriptor);
            case '(':
                throw new UnsupportedOperationException("a method's type isn't modelled (horizon-port-neoforge): ".concat(typeDescriptor));
            default:
                throw new IllegalArgumentException("Invalid descriptor: ".concat(typeDescriptor));
        }
    }

    public static Type getType(Class<?> clazz) {
        return getType(getDescriptor(clazz));
    }

    public static Type getObjectType(String internalName) {
        return internalName.charAt(0) == '[' ? new Type(ARRAY, internalName) : new Type(OBJECT, "L".concat(internalName).concat(";"));
    }

    public static String getDescriptor(Class<?> clazz) {
        if (clazz.isArray()) return "[".concat(getDescriptor(clazz.getComponentType()));
        if (clazz == Void.TYPE) return "V";
        if (clazz == Boolean.TYPE) return "Z";
        if (clazz == Character.TYPE) return "C";
        if (clazz == Byte.TYPE) return "B";
        if (clazz == Short.TYPE) return "S";
        if (clazz == Integer.TYPE) return "I";
        if (clazz == Float.TYPE) return "F";
        if (clazz == Long.TYPE) return "J";
        if (clazz == Double.TYPE) return "D";
        return "L".concat(clazz.getName().replace('.', '/')).concat(";");
    }

    public int getSort() {
        return sort;
    }

    public String getDescriptor() {
        return descriptor;
    }

    public String getInternalName() {
        return sort == OBJECT ? descriptor.substring(1, descriptor.length() - 1) : descriptor;
    }

    public int getDimensions() {
        int n = 0;
        while (descriptor.charAt(n) == '[') n++;
        return n;
    }

    public Type getElementType() {
        return getType(descriptor.substring(getDimensions()));
    }

    public String getClassName() {
        switch (sort) {
            case VOID:
                return "void";
            case BOOLEAN:
                return "boolean";
            case CHAR:
                return "char";
            case BYTE:
                return "byte";
            case SHORT:
                return "short";
            case INT:
                return "int";
            case FLOAT:
                return "float";
            case LONG:
                return "long";
            case DOUBLE:
                return "double";
            case ARRAY:
                StringBuilder b = new StringBuilder(getElementType().getClassName());
                for (int i = getDimensions(); i > 0; i--) b.append("[]");
                return b.toString();
            default:
                return descriptor.substring(1, descriptor.length() - 1).replace('/', '.');
        }
    }

    public int getSize() {
        return sort == VOID ? 0 : sort == LONG || sort == DOUBLE ? 2 : 1;
    }

    @Override
    public boolean equals(Object object) {
        return object instanceof Type other && other.descriptor.equals(descriptor);
    }

    @Override
    public int hashCode() {
        int hashCode = 13 * (sort == OBJECT ? OBJECT : sort);
        if (sort >= ARRAY) for (int i = sort == OBJECT ? 1 : 0, end = sort == OBJECT ? descriptor.length() - 1 : descriptor.length(); i < end; i++) hashCode = 17 * (hashCode + descriptor.charAt(i));
        return hashCode;
    }

    @Override
    public String toString() {
        return descriptor;
    }
}
