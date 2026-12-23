package net.minecraft.world.level;

/**
 * The stand-in for the game's GameRules: whether one is on, asked of Horizon's world by the name Minecraft 26.3 gives it
 * ("gamerule": HorizonWorld). The rules a mod names, their ids and keys' texts observed (GameRulesProbe). A rule
 * 26.3 has under another meaning isn't answered.
 */
public class GameRules {
    public static final Key<BooleanValue> RULE_BLOCK_EXPLOSION_DROP_DECAY = new Key<>("blockExplosionDropDecay", Category.DROPS);
    public static final Key<BooleanValue> RULE_DAYLIGHT = new Key<>("doDaylightCycle", Category.UPDATES);
    public static final Key<BooleanValue> RULE_DOBLOCKDROPS = new Key<>("doTileDrops", Category.DROPS);
    public static final Key<BooleanValue> RULE_DOMOBSPAWNING = new Key<>("doMobSpawning", Category.SPAWNING);
    public static final Key<BooleanValue> RULE_KEEPINVENTORY = new Key<>("keepInventory", Category.PLAYER);
    public static final Key<BooleanValue> RULE_LAVA_SOURCE_CONVERSION = new Key<>("lavaSourceConversion", Category.UPDATES);
    public static final Key<BooleanValue> RULE_LIMITED_CRAFTING = new Key<>("doLimitedCrafting", Category.PLAYER);
    public static final Key<BooleanValue> RULE_MOBGRIEFING = new Key<>("mobGriefing", Category.MOBS);
    public static final Key<BooleanValue> RULE_WATER_SOURCE_CONVERSION = new Key<>("waterSourceConversion", Category.UPDATES);
    public static final Key<BooleanValue> RULE_WEATHER_CYCLE = new Key<>("doWeatherCycle", Category.UPDATES);

    /** Horizon's world's, the only ones: the game's own constructor makes a set of defaults. */
    private static final GameRules WORLD = new GameRules(true);

    private GameRules(boolean world) {}

    public GameRules() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules.<init>");
    }

    /** A server's and its levels', one object (observed). Not the game's API. */
    public static GameRules horizonWorld() {
        return WORLD;
    }

    public boolean getBoolean(Key<BooleanValue> key) {
        String answer = HorizonWorld.gameRule(later(key));
        if (!"true".equals(answer) && !"false".equals(answer)) throw new UnsupportedOperationException("the game rule " + key + " isn't answered: " + answer + " (horizon-port-neoforge)");
        return answer.equals("true");
    }

    /** Minecraft 26.3's name of a rule: its words with underscores, for those that kept them. */
    private static String later(Key<?> key) {
        return switch (key.getId()) {
            case "blockExplosionDropDecay" -> "block_explosion_drop_decay";
            case "doTileDrops" -> "block_drops";
            case "doDaylightCycle" -> "advance_time";
            case "doMobSpawning" -> "spawn_mobs";
            case "keepInventory" -> "keep_inventory";
            case "lavaSourceConversion" -> "lava_source_conversion";
            case "doLimitedCrafting" -> "limited_crafting";
            case "mobGriefing" -> "mob_griefing";
            case "waterSourceConversion" -> "water_source_conversion";
            case "doWeatherCycle" -> "advance_weather";
            default -> throw new UnsupportedOperationException("the game rule " + key + " isn't modelled (horizon-port-neoforge)");
        };
    }

    public <T extends Value<T>> T getRule(Key<T> key) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules.getRule");
    }

    /** The stand-in for GameRules.Category, its translation keys observed (GameBlocksProbe). */
    public enum Category {
        PLAYER("gamerule.category.player"),
        MOBS("gamerule.category.mobs"),
        SPAWNING("gamerule.category.spawning"),
        DROPS("gamerule.category.drops"),
        UPDATES("gamerule.category.updates"),
        CHAT("gamerule.category.chat"),
        MISC("gamerule.category.misc");

        private final String descriptionId;

        Category(String descriptionId) {
            this.descriptionId = descriptionId;
        }

        public String getDescriptionId() {
            return descriptionId;
        }
    }

    /** The stand-in for GameRules.BooleanValue: setting a rule isn't modelled. */
    public static class BooleanValue extends Value<BooleanValue> {
        protected BooleanValue() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$BooleanValue.<init>");
        }

        public void set(boolean value, net.minecraft.server.MinecraftServer server) {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$BooleanValue.set");
        }
    }

    /** The stand-in for GameRules.Value: a rule's value as an object isn't modelled. */
    public abstract static class Value<T extends Value<T>> {
        protected Value() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Value.<init>");
        }

        @Override
        public String toString() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.world.level.GameRules$Value.toString");
        }
    }

    /** The stand-in for GameRules.Key: a rule's id and category (observed: equal by its id, which is its text). */
    public static final class Key<T extends Value<T>> {
        private final String id;
        private final Category category;

        public Key(String id, Category category) {
            this.id = id;
            this.category = category;
        }

        public String getId() {
            return id;
        }

        public String getDescriptionId() {
            return "gamerule." + id;
        }

        public Category getCategory() {
            return category;
        }

        @Override
        public boolean equals(Object o) {
            return this == o || o instanceof Key<?> k && k.id.equals(id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }

        @Override
        public String toString() {
            return id;
        }
    }
}
