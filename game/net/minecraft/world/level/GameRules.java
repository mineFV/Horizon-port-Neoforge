package net.minecraft.world.level;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public class GameRules {
    public static final net.minecraft.world.level.GameRules.Key RULE_BLOCK_EXPLOSION_DROP_DECAY = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_BLOCK_EXPLOSION_DROP_DECAY");
    public static final net.minecraft.world.level.GameRules.Key RULE_DAYLIGHT = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_DAYLIGHT");
    public static final net.minecraft.world.level.GameRules.Key RULE_DOMOBSPAWNING = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING");
    public static final net.minecraft.world.level.GameRules.Key RULE_KEEPINVENTORY = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_KEEPINVENTORY");
    public static final net.minecraft.world.level.GameRules.Key RULE_LAVA_SOURCE_CONVERSION = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_LAVA_SOURCE_CONVERSION");
    public static final net.minecraft.world.level.GameRules.Key RULE_LIMITED_CRAFTING = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_LIMITED_CRAFTING");
    public static final net.minecraft.world.level.GameRules.Key RULE_MOBGRIEFING = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_MOBGRIEFING");
    public static final net.minecraft.world.level.GameRules.Key RULE_WATER_SOURCE_CONVERSION = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_WATER_SOURCE_CONVERSION");
    public static final net.minecraft.world.level.GameRules.Key RULE_WEATHER_CYCLE = net.minecraft.HorizonRefused.<net.minecraft.world.level.GameRules.Key>value("net.minecraft.world.level.GameRules.RULE_WEATHER_CYCLE");
    public GameRules() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules.<init>");
    }
    public boolean getBoolean(net.minecraft.world.level.GameRules.Key p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules.getBoolean");
    }
    public net.minecraft.world.level.GameRules.Value getRule(net.minecraft.world.level.GameRules.Key p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules.getRule");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static class BooleanValue extends net.minecraft.world.level.GameRules.Value {
        protected BooleanValue() {
            super();
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$BooleanValue.<init>");
        }
        public void set(boolean p0, net.minecraft.server.MinecraftServer p1) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$BooleanValue.set");
        }
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static abstract class Value {
        protected Value() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Value.<init>");
        }
        public java.lang.String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Value.toString");
        }
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static final class Key {
        protected Key() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Key.<init>");
        }
        public boolean equals(java.lang.Object p0) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Key.equals");
        }
        public int hashCode() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Key.hashCode");
        }
        public java.lang.String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Key.toString");
        }
    }
}
