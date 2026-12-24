package net.neoforged.neoforgespi.language;

import java.lang.annotation.ElementType;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.loading.modscan.ModAnnotation;
import org.objectweb.asm.Type;

/**
 * Not FML's: what its scan of the mod's jar gives, from the annotations the translator listed (its Reflection): those of the types the mod's code has the
 * class of. As FML gives them (observed on Mekanism's: essais' explore Scan): a class's member is its own name, a method's its name and descriptor;
 * an enum's value is a holder of its type and name, an array's a list.
 */
public final class HorizonScan {
    private HorizonScan() {}

    private static ModFileScanData data;

    private static native int count();

    private static native String text(int i);

    /** The mod's own. */
    public static synchronized ModFileScanData own() {
        if (data == null) {
            data = new ModFileScanData();
            for (int i = 0; i < count(); i++) data.getAnnotations().add(new Reader(text(i)).annotation());
        }
        return data;
    }

    /** One text read, a line after another (Reflection.text). */
    private static final class Reader {
        private final String text;
        private int at;

        Reader(String text) {
            this.text = text;
        }

        private String line() {
            int end = text.indexOf('\n', at);
            String line = end < 0 ? text.substring(at) : text.substring(at, end);
            at = end < 0 ? text.length() + 1 : end + 1;
            return line;
        }

        ModFileScanData.AnnotationData annotation() {
            Type type = Type.getType(line());
            ElementType on = ElementType.valueOf(line());
            Type clazz = Type.getType(line());
            String member = line();
            Map<String, Object> values = new HashMap<>();
            while (at <= text.length()) {
                String name = line();
                values.put(name, value());
            }
            return new ModFileScanData.AnnotationData(type, on, clazz, member, values);
        }

        private Object value() {
            String line = line(), rest = line.substring(1);
            switch (line.charAt(0)) {
                case 'S':
                    return plain(rest);
                case 'Z':
                    return Boolean.valueOf(rest.equals("true"));
                case 'C':
                    return Character.valueOf((char) Integer.parseInt(rest));
                case 'B':
                    return Byte.valueOf((byte) Integer.parseInt(rest));
                case 'H':
                    return Short.valueOf((short) Integer.parseInt(rest));
                case 'I':
                    return Integer.valueOf(rest);
                case 'J':
                    return Long.valueOf(rest);
                case 'F':
                    return Float.valueOf(Float.intBitsToFloat(Integer.parseInt(rest)));
                case 'D':
                    return Double.valueOf(Double.longBitsToDouble(Long.parseLong(rest)));
                case 'T':
                    return Type.getType(rest);
                case 'E':
                    return new ModAnnotation.EnumHolder(rest.substring(0, rest.indexOf(' ')), rest.substring(rest.indexOf(' ') + 1));
                case 'L':
                    List<Object> all = new ArrayList<>();
                    for (int n = Integer.parseInt(rest); n > 0; n--) all.add(value());
                    return all;
                case 'P':
                    Object[] values = new Object[Integer.parseInt(rest)];
                    for (int i = 0; i < values.length; i++) values[i] = value();
                    return array(values);
                default:
                    throw new UnsupportedOperationException("an annotation within an annotation isn't modelled (horizon-port-neoforge)");
            }
        }

        /** An array of the primitive type its values are of. */
        private static Object array(Object[] values) {
            Object made = switch (values[0]) {
                case Boolean b -> new boolean[values.length];
                case Character c -> new char[values.length];
                case Byte b -> new byte[values.length];
                case Short s -> new short[values.length];
                case Integer i -> new int[values.length];
                case Long l -> new long[values.length];
                case Float f -> new float[values.length];
                default -> new double[values.length];
            };
            for (int i = 0; i < values.length; i++) java.lang.reflect.Array.set(made, i, values[i]);
            return made;
        }

        private static String plain(String text) {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c == '\\') c = text.charAt(++i) == 'n' ? '\n' : '\\';
                b.append(c);
            }
            return b.toString();
        }
    }
}
