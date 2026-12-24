package net.neoforged.fml.util;

import java.lang.reflect.Field;

/** The stand-in for FML's ObfuscationReflectionHelper: a field found by its name (java.lang.reflect.Field's: the mod's own; one of the game's says it isn't known). */
public class ObfuscationReflectionHelper {
    public static <T> Field findField(Class<? super T> clazz, String fieldName) {
        try {
            Field f = clazz.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f;
        } catch (ReflectiveOperationException e) {
            throw new UnableToFindFieldException(e);
        }
    }

    /** The stand-in for ObfuscationReflectionHelper.UnableToFindFieldException. */
    public static class UnableToFindFieldException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private UnableToFindFieldException(Exception e) {
            super(e);
        }
    }

    /** The stand-in for ObfuscationReflectionHelper.UnableToAccessFieldException. */
    public static class UnableToAccessFieldException extends RuntimeException {
        private static final long serialVersionUID = 1L;

        private UnableToAccessFieldException(Exception e) {
            super(e);
        }
    }
}
