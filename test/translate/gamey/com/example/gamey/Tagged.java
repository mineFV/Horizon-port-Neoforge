package com.example.gamey;

import java.util.List;
import net.minecraft.world.Light;
import net.minecraft.world.Named;

/** Made up for the translator's tests: a class of the mod that implements an interface of the game. */
public final class Tagged {
    private Tagged() {}

    static final class Tag implements Named {
        @Override
        public String name() {
            return "tag";
        }
    }

    /** Asks whether an object of Tag is a List: only the game's Named, read, can tell. */
    public static int size(int n) {
        Object o = n > 0 ? new Tag() : List.of(1, 2);
        return o instanceof List<?> l ? l.size() : -1;
    }

    static final class Badge implements Named {
        @Override
        public String name() {
            return "badge";
        }
    }

    /** Runs a default method of the game's interface: Badge's makers drop (this one), not Tag's. */
    public static int weight() {
        return new Badge().weight();
    }

    /** The mod's interface over the game's, overriding its default: the mod's is the one a call selects (JVMS 5.4.3.3). */
    interface Heavy extends Named {
        @Override
        default int weight() {
            return 10;
        }
    }

    static final class Anvil implements Heavy {
        @Override
        public String name() {
            return "anvil";
        }
    }

    /** Runs the mod's default, not the game's it overrides: translated. */
    public static int heavier() {
        return new Anvil().weight();
    }

    /** An enum whose initializer calls the game: its values() isn't translated, nor its valueOf. */
    enum Stuck {
        A;

        static final int LEVEL = Light.level();
    }

    enum Shade {
        DARK, BRIGHT
    }

    /**
     * Enum.valueOf reads the values() of every enum with a class object: Stuck's class constant, in its valueOf, drops
     * it at first, and it comes back once that valueOf drops in turn.
     */
    public static int pick(String name) {
        return Enum.valueOf(Shade.class, name).ordinal();
    }

    /** A Consumer of the mod's that calls the game: Iterable.forEach may reach it. */
    static final class Lit implements java.util.function.Consumer<Object> {
        @Override
        public void accept(Object o) {
            Light.level();
        }
    }

    /** Makes a Lit: it drops out, so that the methods that iterate don't. */
    public static Object lit() {
        return new Lit();
    }

    public static int total(List<Integer> xs) {
        int[] t = {0};
        xs.forEach(x -> t[0] += x);
        return t[0];
    }

    /** A class of Java's library the model hasn't. */
    public static int words(String s) {
        return new java.io.StreamTokenizer(new java.io.StringReader(s)).lineno();
    }

    /** A class of the client, named behind a test: a dedicated server doesn't have it, so naming it throws there. */
    public static int screens(boolean client) {
        if (client) return net.minecraft.client.Screenish.open();
        return 0;
    }

    /** An array of a class of the client: making it resolves the class, which the server doesn't have. */
    public static int screenArray(boolean client) {
        if (client) return new net.minecraft.client.Screenish[2].length;
        return 0;
    }

    /** A class of the mod's that extends one of the client's. */
    static final class Sound extends net.minecraft.client.Soundish {
    }

    /**
     * An array of it: a dedicated server can't load Sound, its superclass being the client's, so making the array throws
     * as naming that class does (JavaWorld.absentSupertype).
     */
    public static int sounds() {
        return new Sound[3].length;
    }

    /** A class of the mod whose superclass is the game's (BlockPos, read from the server): it can't be made here. */
    static final class Spot extends net.minecraft.core.BlockPos {
    }

    /** A reference to its constructor, made all the same: it refuses when run, as a lambda whose method isn't translated. */
    public static String spotMaker() {
        java.util.function.Supplier<Spot> make = Spot::new;
        return make != null ? "made" : "none";
    }

    /** A class of the mod whose constructor calls the game (outside the jar): it can't be translated, so none is made. */
    static final class Unfinished implements java.util.function.Supplier<String> {
        Unfinished() {
            Light.level();
        }

        /** Not translated either: a virtual call that may reach an Unfinished would be uncertain, were one made. */
        @Override
        public String get() {
            return "light " + Light.level();
        }
    }

    /** A reference to Unfinished's constructor, made all the same: it makes no Unfinished, so Supplier.get stays certain. */
    public static String stuckMaker() {
        java.util.function.Supplier<Unfinished> make = Unfinished::new;
        return make != null ? "made" : "none";
    }

    /** A reference to a method of the game's that isn't modelled, there on a server: the lambda is made, and refuses when run. */
    public static String lightMaker() {
        java.util.function.IntSupplier level = Light::level;
        return level != null ? "made" : "none";
    }

    /** A virtual call on a Supplier: it may reach every Supplier there is. */
    public static String supplied(java.util.function.Supplier<String> s) {
        return s.get();
    }
}
