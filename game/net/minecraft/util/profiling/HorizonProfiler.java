package net.minecraft.util.profiling;

import java.util.function.Supplier;

/** Not the game's: the profiler of a client whose profiler isn't on, which does nothing, as the game's InactiveProfiler does. */
public final class HorizonProfiler implements ProfilerFiller {
    public static final HorizonProfiler INSTANCE = new HorizonProfiler();

    private HorizonProfiler() {}

    @Override
    public void push(String name) {}

    @Override
    public void push(Supplier<String> nameSupplier) {}

    @Override
    public void pop() {}

    @Override
    public void popPush(String name) {}

    @Override
    public void popPush(Supplier<String> nameSupplier) {}
}
