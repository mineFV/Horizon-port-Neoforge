package com.example.counter;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.TreeMap;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.objectweb.asm.Type;

/** What the mod's own annotation is on, as FML's scan of its jar finds it, then read by its name: as Mekanism finds the fields its containers keep in step. */
@Notes.Noted("the class")
final class Notes {
    private Notes() {}

    @Retention(RetentionPolicy.RUNTIME)
    @interface Noted {
        String value() default "";

        long many() default 0;

        Class<?> of() default Object.class;

        EventPriority first() default EventPriority.NORMAL;

        String[] names() default {};

        float[] parts() default {};
    }

    static final class Kept {
        @Noted(value = "two\nlines \\ of it", many = 3, of = Counter.class, first = EventPriority.HIGH, names = {"a", "b"}, parts = {0.5F, 2})
        private int counted = 7;
        @Noted
        private String said = "kept";

        @Noted(names = {})
        int count(long by) {
            return counted + (int) by;
        }
    }

    static String read() throws ReflectiveOperationException {
        StringBuilder b = new StringBuilder();
        Kept kept = new Kept();
        for (ModFileScanData data : ModList.get().getAllScanData()) {
            for (ModFileScanData.AnnotationData a : data.getAnnotations()) {
                if (!a.annotationType().equals(Type.getType(Noted.class))) continue;
                b.append(a.targetType()).append(' ').append(a.memberName()).append(" of ").append(a.clazz().getClassName()).append(' ');
                for (java.util.Map.Entry<String, Object> v : new TreeMap<>(a.annotationData()).entrySet()) {
                    b.append(v.getKey()).append('=').append(v.getValue() instanceof float[] f ? java.util.Arrays.toString(f) : v.getValue()).append(' ');
                }
                if (a.targetType() == ElementType.FIELD) {
                    java.lang.reflect.Field field = Class.forName(a.clazz().getClassName()).getDeclaredField(a.memberName());
                    field.setAccessible(true);
                    b.append(" holds ").append(field.get(kept));
                }
                b.append("; ");
            }
        }
        return b.toString();
    }
}
