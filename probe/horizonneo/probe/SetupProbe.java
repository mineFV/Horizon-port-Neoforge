package horizonneo.probe;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.fml.DeferredWorkQueue;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The events a mod is set up with and its data read with, made here as NeoForge makes them: the work left on their queue
 * (its order, its futures, a failure among them), the messages mods leave one another, what TagsUpdatedEvent,
 * LevelTickEvent and AddReloadListenerEvent hold. In a server only: they need the probe's own container.
 */
final class SetupProbe {
    private SetupProbe() {}

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static String t(Supplier<Object> call) {
        return FastutilProbe.t(call);
    }

    static final class Named implements ResourceManagerReloadListener {
        @Override
        public void onResourceManagerReload(ResourceManager manager) {}
    }

    static final class Other implements ResourceManagerReloadListener {
        @Override
        public void onResourceManagerReload(ResourceManager manager) {}

        @Override
        public String getName() {
            return "its own";
        }
    }

    private static String shown(List<CompletableFuture<?>> futures) {
        StringBuilder s = new StringBuilder();
        for (CompletableFuture<?> f : futures) s.append(f.isDone()).append('/').append(f.isCompletedExceptionally()).append(' ');
        return s.toString();
    }

    static void run() {
        tags();
        ticks();
        reload();
        ModContainer own = ModList.get().getModContainerById("horizonprobe").get();
        work(own);
        messages(own);
    }

    private static void tags() {
        RegistryAccess access = (RegistryAccess) GameProbe.registries();
        for (int i = 0; i < 4; i++) {
            boolean packet = (i & 1) != 0, integrated = (i & 2) != 0;
            p("setup tags " + packet + " " + integrated, () -> {
                TagsUpdatedEvent e = new TagsUpdatedEvent(access, packet, integrated);
                return e.getUpdateCause() + " " + e.shouldUpdateStaticData() + " " + (e.getRegistryAccess() == access);
            });
        }
        p("memoize", () -> {
            java.util.List<Object> asked = new java.util.ArrayList<>();
            java.util.function.Function<Object, String> f = net.minecraft.Util.memoize(o -> {
                asked.add(o);
                return "<" + o + ">";
            });
            String s = f.apply("a") + f.apply("b") + f.apply("a") + asked + f.toString().replaceAll("function=[^,]*", "function=f");
            try {
                f.apply(null);
            } catch (NullPointerException e) {
                s += " none taken";
            }
            return s;
        });
        p("setup tags no access", () -> new TagsUpdatedEvent(null, false, false).getRegistryAccess());
        p("setup tags causes", () -> List.of(TagsUpdatedEvent.UpdateCause.values()));
    }

    private static void ticks() {
        int[] asked = {0};
        p("setup level tick", () -> {
            LevelTickEvent.Post post = new LevelTickEvent.Post(() -> ++asked[0] > 1, GameProbe.level());
            return asked[0] + " " + post.hasTime() + " " + post.hasTime() + " " + (post.getLevel() == new LevelTickEvent.Pre(null, null).getLevel());
        });
        p("setup level tick no time", () -> new LevelTickEvent.Pre(null, null).hasTime());
    }

    private static void reload() {
        p("setup reload", () -> {
            AddReloadListenerEvent e = new AddReloadListenerEvent(null, null);
            e.addListener(null);
            e.addListener(new Named());
            return e.getServerResources() + " " + e.getRegistryAccess();
        });
        p("setup reload names", () -> new Named().getName() + ", " + new Other().getName());
    }

    /** The same text whichever thread runs it: the mod that is active there. */
    private static void work(ModContainer own) {
        DeferredWorkQueue queue = new DeferredWorkQueue("Probe Setup");
        FMLCommonSetupEvent setup = new FMLCommonSetupEvent(own, queue);
        p("setup event", () -> setup + " " + setup.description() + " " + setup.getIMCStream().count());
        List<String> ran = new ArrayList<>();
        List<CompletableFuture<?>> futures = new ArrayList<>();
        Thread here = Thread.currentThread();
        futures.add(setup.enqueueWork(() -> { ran.add("one " + (Thread.currentThread() == here)); }));
        futures.add(setup.enqueueWork(() -> "two"));
        futures.add(setup.enqueueWork(() -> {
            ran.add("three, before it " + shown(futures));
            futures.add(setup.enqueueWork(() -> { ran.add("three's own"); }));
            InterModComms.sendTo("horizonprobe", "queued", () -> "from work");
        }));
        futures.add(setup.enqueueWork((Runnable) () -> { throw new IllegalStateException("four"); }));
        futures.add(setup.enqueueWork(() -> { ran.add("five"); }));
        futures.get(0).thenRun(() -> ran.add("after one"));
        p("setup work left", () -> shown(futures) + ran);
        p("setup work run", () -> {
            try {
                queue.runTasks();
                return "done";
            } catch (RuntimeException e) {
                return e + " " + e.getSuppressed().length + " " + e.getSuppressed()[0] + " " + e.getCause();
            }
        });
        p("setup work ran", () -> shown(futures) + ran);
        p("setup work gives", () -> futures.get(0).join() + " " + futures.get(1).join() + " " + t(() -> futures.get(3).join()));
        p("setup work again", () -> t(() -> {
            queue.runTasks();
            return "done";
        }) + " " + ran.size());
        // What work leaves for a mod is sent as that mod: the one active while it runs.
        p("setup work sender", () -> setup.getIMCStream(m -> m.equals("queued")).map(m -> m.senderModId() + " " + m.messageSupplier().get()).toList());

        DeferredWorkQueue calm = new DeferredWorkQueue("Probe Calm");
        InterModEnqueueEvent enqueue = new InterModEnqueueEvent(own, calm);
        ran.clear();
        p("setup calm", () -> {
            enqueue.enqueueWork(() -> {
                ran.add("a");
                enqueue.enqueueWork(() -> { ran.add("a's own"); });
            });
            enqueue.enqueueWork(() -> { ran.add("b"); });
            calm.runTasks();
            calm.runTasks();
            return ran;
        });
        p("setup calm null", () -> t(() -> enqueue.enqueueWork((Runnable) null)) + " " + t(() -> enqueue.enqueueWork((Supplier<Object>) null)));
        p("setup calm event", () -> enqueue + " " + enqueue.description());
        p("setup queue's own", () -> {
            DeferredWorkQueue direct = new DeferredWorkQueue("Probe Direct");
            CompletableFuture<Void> first = direct.enqueueWork(own, () -> { ran.add("direct"); });
            CompletableFuture<Integer> second = direct.enqueueWork(own, () -> 5);
            direct.runTasks();
            return first.isDone() + " " + second.join() + " " + ran;
        });
    }

    private static void messages(ModContainer own) {
        int[] asked = {0};
        Supplier<String> value = () -> "value " + ++asked[0];
        InterModProcessEvent process = new InterModProcessEvent(own, new DeferredWorkQueue("Probe Process"));
        p("setup messages none", () -> process.getIMCStream().count() + " " + InterModComms.getMessages("minecraft").count());
        p("setup messages sent", () -> InterModComms.sendTo("horizonprobe", "one", value) + " " + InterModComms.sendTo("nomod", "one", value) + " "
                + InterModComms.sendTo("other", "horizonprobe", "two", value) + " " + InterModComms.sendTo("horizonprobe", "horizonprobe", "three", value) + " "
                + InterModComms.sendTo("horizonprobe", "null", null) + " " + asked[0]);
        p("setup messages filtered", () -> process.getIMCStream(m -> m.startsWith("t")).map(m -> m.senderModId() + ">" + m.modId() + ":" + m.method() + "=" + m.messageSupplier().get()).toList());
        p("setup messages again", () -> process.getIMCStream(m -> m.startsWith("t")).count() + " " + asked[0]);
        // A stream takes the messages it gives one by one: the first only, then the rest.
        p("setup messages first", () -> process.getIMCStream().findFirst().map(m -> m.method() + " " + m.senderModId() + " " + (m.messageSupplier() == value) + " " + (m.getMessageSupplier() == (Object) value)).orElse("none"));
        p("setup messages rest", () -> process.getIMCStream().map(m -> m.getMethod() + " " + m.getSenderModId() + " " + m.getModId() + " " + m.messageSupplier()).toList());
        p("setup messages empty", () -> process.getIMCStream().count() + " " + InterModComms.getMessages("nomod").count());
        p("setup messages kept", () -> {
            InterModComms.sendTo("horizonprobe", "seen", value);
            process.getIMCStream();
            return process.getIMCStream().map(InterModComms.IMCMessage::method).toList();
        });
        p("setup message", () -> new InterModComms.IMCMessage("a", "b", "c", null) + " " + new InterModComms.IMCMessage("a", "b", "c", null).equals(new InterModComms.IMCMessage("a", "b", "c", null)));
    }
}
