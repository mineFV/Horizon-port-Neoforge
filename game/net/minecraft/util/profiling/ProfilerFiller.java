package net.minecraft.util.profiling;

import java.util.function.Supplier;

/** The stand-in for the game's ProfilerFiller: the parts of a tick or a frame a profiler times; none does here (HorizonProfiler). */
public interface ProfilerFiller {
    String ROOT = "root";

    void push(String name);

    void push(Supplier<String> nameSupplier);

    void pop();

    void popPush(String name);

    void popPush(Supplier<String> nameSupplier);
}
