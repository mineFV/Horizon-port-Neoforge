package net.neoforged.neoforgespi.language;

import java.lang.annotation.ElementType;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.objectweb.asm.Type;

/**
 * The stand-in for FML's ModFileScanData: the annotations in the mod's jar, of those its code looks for (HorizonScan). Its classes and its file's
 * info aren't modelled.
 */
public class ModFileScanData {
    private final Set<AnnotationData> annotations = new LinkedHashSet<>();

    public ModFileScanData() {}

    public Set<AnnotationData> getAnnotations() {
        return annotations;
    }

    public Stream<AnnotationData> getAnnotatedBy(Class<? extends java.lang.annotation.Annotation> type, ElementType elementType) {
        Type wanted = Type.getType(type);
        return annotations.stream().filter(a -> a.targetType() == elementType && a.annotationType().equals(wanted));
    }

    public List<IModFileInfo> getIModInfoData() {
        return List.of();
    }

    /** The stand-in for ModFileScanData.AnnotationData: an annotation, what it is on, and what it says. */
    public record AnnotationData(Type annotationType, ElementType targetType, Type clazz, String memberName, Map<String, Object> annotationData) {}
}
