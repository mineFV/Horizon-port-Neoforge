package net.neoforged.fml.loading.modscan;

/** The stand-in for FML's ModAnnotation: how it gives an enum's value in an annotation. */
public class ModAnnotation {
    private ModAnnotation() {}

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.fml.loading.modscan.ModAnnotation.toString");
    }

    /** The stand-in for ModAnnotation.EnumHolder: an enum's constant, by its type's descriptor and its name. */
    public record EnumHolder(String desc, String value) {}
}
