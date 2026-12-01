package net.neoforged.fml.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Made up: a stand-in for NeoForge's @Mod, the one class the Counter test mod names that the stand-ins (game/) lack. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Mod {
    String value();

    /** The sides the class is made on (NeoForge's: both, unless said). */
    net.neoforged.api.distmarker.Dist[] dist() default {net.neoforged.api.distmarker.Dist.CLIENT, net.neoforged.api.distmarker.Dist.DEDICATED_SERVER};
}
