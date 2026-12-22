package net.neoforged.fml;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

/**
 * The stand-in for FML's InterModComms: the messages mods leave one another at InterModEnqueueEvent, read at
 * InterModProcessEvent. A mod's translation runs alone, so what is left is its own to itself (Mekanism's modules) or to
 * a mod that isn't there. Observed (SetupProbe): one for a mod that isn't loaded isn't kept (false); its sender is the
 * mod whose event runs, "minecraft" outside one; a message's value isn't asked for until its reader does; a stream of
 * them takes each it gives, as it gives it, and leaves those whose method its test refuses.
 */
public class InterModComms {
    private static final Map<String, ArrayDeque<IMCMessage>> MESSAGES = new HashMap<>();

    public InterModComms() {}

    public record IMCMessage(String senderModId, String modId, String method, Supplier<?> messageSupplier) {
        public String getSenderModId() {
            return senderModId;
        }

        public String getModId() {
            return modId;
        }

        public String getMethod() {
            return method;
        }

        @SuppressWarnings("unchecked")
        public <T> Supplier<T> getMessageSupplier() {
            return (Supplier<T>) messageSupplier;
        }
    }

    public static boolean sendTo(String modId, String method, Supplier<?> thing) {
        ModContainer active = HorizonModContainer.horizonActive();
        return sendTo(active == null ? "minecraft" : active.getNamespace(), modId, method, thing);
    }

    public static boolean sendTo(String senderModId, String modId, String method, Supplier<?> thing) {
        if (!ModList.get().isLoaded(modId)) return false;
        synchronized (MESSAGES) {
            MESSAGES.computeIfAbsent(modId, k -> new ArrayDeque<>()).add(new IMCMessage(senderModId, modId, method, thing));
        }
        return true;
    }

    public static Stream<IMCMessage> getMessages(String modId) {
        return getMessages(modId, method -> true);
    }

    public static Stream<IMCMessage> getMessages(String modId, Predicate<String> methods) {
        return StreamSupport.stream(new HorizonMessages(modId, methods), false);
    }

    /** The next message for a mod whose method a test takes, no longer kept; null when there is none. */
    static IMCMessage next(String modId, Predicate<String> methods) {
        synchronized (MESSAGES) {
            ArrayDeque<IMCMessage> messages = MESSAGES.get(modId);
            if (messages == null) return null;
            for (java.util.Iterator<IMCMessage> i = messages.iterator(); i.hasNext();) {
                IMCMessage message = i.next();
                if (methods.test(message.method())) {
                    i.remove();
                    return message;
                }
            }
            return null;
        }
    }
}
