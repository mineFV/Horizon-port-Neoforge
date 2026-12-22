package net.neoforged.fml;

import java.util.Spliterator;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Not FML's: InterModComms.getMessages' messages, each taken from those kept as the stream reaches it. */
final class HorizonMessages implements Spliterator<InterModComms.IMCMessage> {
    private final String modId;
    private final Predicate<String> methods;

    HorizonMessages(String modId, Predicate<String> methods) {
        this.modId = modId;
        this.methods = methods;
    }

    @Override
    public boolean tryAdvance(Consumer<? super InterModComms.IMCMessage> action) {
        InterModComms.IMCMessage message = InterModComms.next(modId, methods);
        if (message == null) return false;
        action.accept(message);
        return true;
    }

    @Override
    public Spliterator<InterModComms.IMCMessage> trySplit() {
        return null;
    }

    @Override
    public long estimateSize() {
        return Long.MAX_VALUE;
    }

    @Override
    public int characteristics() {
        return ORDERED;
    }
}
