package com.mojang.logging;

/**
 * The stand-ins' log native (game/com/mojang/logging/HorizonLog.java) on the JVM that runs the probe: compiled over the
 * model's class for `standins` alone, it writes nothing (what a stack that can't be read logs isn't compared).
 */
final class HorizonLog {
    private HorizonLog() {}

    static void write(String level, String text) {}
}
