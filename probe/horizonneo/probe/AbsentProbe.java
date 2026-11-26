package horizonneo.probe;

/**
 * What naming a class that isn't there does, as another mod's class that isn't installed: StandIns deletes
 * HorizonProbeAbsent once the probe is compiled (StandIns.ABSENT). The JVM resolves a class the first time an
 * instruction naming it runs, so each throws there, and only there; a type test on null resolves nothing. So for a
 * class that is there but implements another mod's interface that isn't (HorizonProbeOrphan, as Mekanism's
 * GPIntegration implements GrandPower's ILongEnergyStorage), and for a class extending it.
 */
final class AbsentProbe {
    private AbsentProbe() {}

    static void run() {
        p("absent class call", () -> thrown(() -> HorizonProbeAbsent.value()));
        p("absent class call again", () -> thrown(() -> HorizonProbeAbsent.value()));
        p("absent class new", () -> thrown(() -> new HorizonProbeAbsent()));
        p("absent class static field", () -> thrown(() -> HorizonProbeAbsent.count));
        p("absent class static field set", () -> thrown(() -> HorizonProbeAbsent.count = 3));
        p("absent class field of null", () -> thrown(() -> ((HorizonProbeAbsent) nothing()).size));
        p("absent class array", () -> thrown(() -> new HorizonProbeAbsent[2]));
        p("absent class arrays", () -> thrown(() -> new HorizonProbeAbsent[2][3]));
        p("absent class constant", () -> thrown(() -> HorizonProbeAbsent.class));
        p("absent class array constant", () -> thrown(() -> HorizonProbeAbsent[].class));
        p("absent class cast of null", () -> thrown(() -> (HorizonProbeAbsent) nothing()));
        p("absent class test of null", () -> thrown(() -> nothing() instanceof HorizonProbeAbsent));
        p("absent class cast", () -> thrown(() -> (HorizonProbeAbsent) something()));
        p("absent class test", () -> thrown(() -> something() instanceof HorizonProbeAbsent));
        p("absent class not run", () -> thrown(() -> guarded(false)));
        p("orphan class call", () -> thrown(() -> HorizonProbeOrphan.value()));
        p("orphan class call again", () -> thrown(() -> HorizonProbeOrphan.value()));
        p("orphan class new", () -> thrown(() -> new HorizonProbeOrphan().amount()));
        p("orphan class new again", () -> thrown(() -> new HorizonProbeOrphan().amount()));
        p("orphan class static field", () -> thrown(() -> HorizonProbeOrphan.count));
        p("orphan class array", () -> thrown(() -> new HorizonProbeOrphan[2]));
        p("orphan class constant", () -> thrown(() -> HorizonProbeOrphan.class));
        p("orphan class array constant", () -> thrown(() -> HorizonProbeOrphan[].class));
        p("orphan class cast of null", () -> thrown(() -> (HorizonProbeOrphan) nothing()));
        p("orphan class test of null", () -> thrown(() -> nothing() instanceof HorizonProbeOrphan));
        p("orphan class cast", () -> thrown(() -> (HorizonProbeOrphan) something()));
        p("orphan class test", () -> thrown(() -> something() instanceof HorizonProbeOrphan));
        p("orphan class child new", () -> thrown(() -> new HorizonProbeOrphanChild()));
        p("orphan of a class new", () -> thrown(() -> new HorizonProbeOrphanOfClass()));
        p("orphan of a class array", () -> thrown(() -> new HorizonProbeOrphanOfClass[1]));
    }

    static Object nothing() {
        return null;
    }

    static Object something() {
        return "text";
    }

    /** A branch that names the class, not taken: the class naming it loads and runs all the same. */
    static String guarded(boolean run) {
        if (run) return String.valueOf(HorizonProbeAbsent.value());
        return "not run";
    }

    /** What running call gives, or what it throws: its class and message, its cause's, and that one's cause. */
    static String thrown(java.util.function.Supplier<Object> call) {
        try {
            return "gives " + call.get();
        } catch (Throwable e) {
            Throwable c = e.getCause();
            return e.getClass().getName() + ": " + e.getMessage() + " | cause "
                    + (c == null ? "null" : c.getClass().getName() + ": " + c.getMessage() + " | its cause " + c.getCause());
        }
    }

    static void p(String key, java.util.function.Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}

/** A class the probe names, deleted once it is compiled: it isn't there when the probe runs. */
final class HorizonProbeAbsent {
    static int count = 1;
    int size;

    static int value() {
        return 2;
    }
}

/** Another mod's interface the probe names, deleted once it is compiled: it isn't there when the probe runs. */
interface HorizonProbeAbsentFace {
    long amount();
}

/** A class of the probe implementing that interface: it is there, but can't be loaded. */
class HorizonProbeOrphan implements HorizonProbeAbsentFace {
    static int count = 1;

    @Override
    public long amount() {
        return 7;
    }

    static int value() {
        return 2;
    }
}

/** A class of the probe extending that one: neither can it be loaded. */
class HorizonProbeOrphanChild extends HorizonProbeOrphan {
}

/** Another mod's class the probe names, deleted once it is compiled: it isn't there when the probe runs. */
class HorizonProbeAbsentBase {
}

/** A class of the probe extending that class (as a mod's class may extend the client's): it can't be loaded. */
class HorizonProbeOrphanOfClass extends HorizonProbeAbsentBase {
}
