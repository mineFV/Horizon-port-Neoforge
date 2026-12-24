package com.example.absent;

import com.othermod.Gadget;

/**
 * Names another mod's class that isn't there when it runs (com.othermod.Gadget: compiled against, left out): each
 * instruction naming it throws when it runs, and only then, as the JVM resolves it (observed by the probe's
 * AbsentProbe, in a server too); a cast or an instanceof of null resolves nothing. So does naming a class of the mod
 * that implements that mod's interface (Adapter) or extends such a class (Adapted): neither can be loaded. And one that catches
 * its exception (Catcher) is there, but nothing of it runs.
 */
public final class Guarded {
    private Guarded() {}

    /** Whether the other mod is loaded: it isn't. */
    static boolean loaded() {
        return false;
    }

    static Object nothing() {
        return null;
    }

    static Object something() {
        return "text";
    }

    static Object call() {
        return Gadget.value();
    }

    static Object make() {
        return new Gadget();
    }

    static Object read() {
        return Gadget.count;
    }

    static Object write() {
        Gadget.count = 3;
        return "written";
    }

    static Object field() {
        return ((Gadget) nothing()).size;
    }

    static Object array() {
        return new Gadget[2];
    }

    static Object arrays() {
        return new Gadget[2][3];
    }

    static Object constant() {
        return Gadget.class;
    }

    static Object arrayConstant() {
        return Gadget[].class;
    }

    static Object castNull() {
        return (Gadget) nothing();
    }

    static Object testNull() {
        return nothing() instanceof Gadget;
    }

    static Object cast() {
        return (Gadget) something();
    }

    static Object test() {
        return something() instanceof Gadget;
    }

    static Object guarded() {
        return loaded() ? Gadget.value() : "not run";
    }

    static Object caught() {
        try {
            return Gadget.value();
        } catch (NoClassDefFoundError e) {
            return "caught " + e.getMessage();
        }
    }

    static Object adapterCall() {
        return Adapter.value();
    }

    static Object adapterMake() {
        return new Adapter().amount();
    }

    static Object adapterRead() {
        return Adapter.count;
    }

    static Object adapterArray() {
        return new Adapter[2];
    }

    static Object adapterConstant() {
        return Adapter.class;
    }

    static Object adapterArrayConstant() {
        return Adapter[].class;
    }

    static Object adapterCastNull() {
        return (Adapter) nothing();
    }

    static Object adapterTestNull() {
        return nothing() instanceof Adapter;
    }

    static Object adapterCast() {
        return (Adapter) something();
    }

    static Object adapterTest() {
        return something() instanceof Adapter;
    }

    static Object adaptedMake() {
        return new Adapted();
    }

    static Object mixedMake() {
        return new Mixed();
    }

    static Object adapterGuarded() {
        return loaded() ? new Adapter() : "not run";
    }

    static Object catcherCall() {
        return Catcher.value();
    }

    static Object catcherMake() {
        return new Catcher().caught();
    }

    static Object catcherRead() {
        return Catcher.count;
    }

    static Object catcherWrite() {
        Catcher.count = 3;
        return "written";
    }

    static Object catcherFixed() {
        return Catcher.FIXED;
    }

    static Object catcherArray() {
        return new Catcher[2].length;
    }

    static Object catcherConstant() {
        return Catcher.class;
    }

    static Object catcherCastNull() {
        return (Catcher) nothing();
    }

    static Object catcherTest() {
        return something() instanceof Catcher;
    }

    static Object caughtCall() {
        return Caught.own();
    }

    static Object caughtMake() {
        return new Caught();
    }

    static Object reference() {
        java.util.function.Supplier<Object> made = Gadget::value;
        return "made " + made.get();
    }

    static Object madeReference() {
        java.util.function.Supplier<Object> made = Gadget::new;
        return "made " + made.get();
    }

    static Object lambdaOf() {
        java.util.function.Function<Gadget, Object> made = g -> "x";
        return "made " + made;
    }

    static Object lambdaGiven() {
        Gadget given = (Gadget) nothing();
        java.util.function.Supplier<Object> made = () -> given;
        return "made " + made;
    }

    static Object lambdaGiving() {
        java.util.function.Function<String, Gadget> made = t -> null;
        return "made " + made;
    }

    static Object lambdaFace() {
        com.othermod.Face made = () -> 4;
        return "made " + made;
    }

    static Object adapterReference() {
        java.util.function.Supplier<Object> made = Adapter::value;
        return "made " + made;
    }

    static Object joined() {
        Gadget given = (Gadget) nothing();
        return "joined " + given;
    }

    static String show(int k) {
        try {
            Object v = switch (k) {
                case 0 -> call();
                case 1 -> make();
                case 2 -> read();
                case 3 -> write();
                case 4 -> field();
                case 5 -> array();
                case 6 -> arrays();
                case 7 -> constant();
                case 8 -> arrayConstant();
                case 9 -> castNull();
                case 10 -> testNull();
                case 11 -> cast();
                case 12 -> test();
                case 13 -> guarded();
                case 14 -> caught();
                case 15 -> adapterCall();
                case 16 -> adapterMake();
                case 17 -> adapterRead();
                case 18 -> adapterArray();
                case 19 -> adapterConstant();
                case 20 -> adapterCastNull();
                case 21 -> adapterTestNull();
                case 22 -> adapterCast();
                case 23 -> adapterTest();
                case 24 -> adaptedMake();
                case 25 -> adapterGuarded();
                case 26 -> adapterArrayConstant();
                case 27 -> catcherCall();
                case 28 -> catcherMake();
                case 29 -> catcherRead();
                case 30 -> catcherWrite();
                case 31 -> catcherFixed();
                case 32 -> catcherArray();
                case 33 -> catcherConstant();
                case 34 -> catcherCastNull();
                case 35 -> catcherTest();
                case 36 -> caughtCall();
                case 37 -> caughtMake();
                case 38 -> reference();
                case 39 -> madeReference();
                case 40 -> lambdaOf();
                case 41 -> lambdaGiven();
                case 42 -> lambdaGiving();
                case 43 -> lambdaFace();
                case 44 -> adapterReference();
                case 45 -> joined();
                default -> mixedMake();
            };
            return "gives " + v;
        } catch (Throwable e) {
            Throwable c = e.getCause();
            return e.getClass().getName() + ": " + e.getMessage() + " | cause "
                    + (c == null ? "null" : c.getClass().getName() + ": " + c.getMessage() + " | its cause " + c.getCause());
        }
    }

    /** Each way of naming the class, and what it gives or throws, a line each (twice the call: the second throws alike). */
    public static String all() {
        String[] names = {"call", "make", "read", "write", "field", "array", "arrays", "constant", "arrayConstant", "castNull", "testNull", "cast", "test", "guarded", "caught",
            "adapterCall", "adapterMake", "adapterRead", "adapterArray", "adapterConstant", "adapterCastNull", "adapterTestNull", "adapterCast", "adapterTest", "adaptedMake",
            "adapterGuarded", "adapterArrayConstant", "catcherCall", "catcherMake", "catcherRead", "catcherWrite", "catcherFixed", "catcherArray", "catcherConstant", "catcherCastNull", "catcherTest", "caughtCall", "caughtMake", "reference", "madeReference",
            "lambdaOf", "lambdaGiven", "lambdaGiving", "lambdaFace", "adapterReference", "joined", "mixedMake"};
        StringBuilder b = new StringBuilder();
        for (int k = 0; k < names.length; k++) b.append(names[k]).append(" -> ").append(show(k)).append('\n');
        b.append("call again -> ").append(show(0)).append('\n');
        b.append("adapterCall again -> ").append(show(15)).append('\n');
        b.append("adapterMake again -> ").append(show(16)).append('\n');
        b.append("catcherCall again -> ").append(show(27)).append('\n');
        b.append("catcherMake again -> ").append(show(28)).append('\n');
        return b.toString();
    }
}
