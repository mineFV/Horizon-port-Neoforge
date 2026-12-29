package net.minecraft.world.level;

/**
 * The stand-in for the game's GameRules: whether one is on, asked of Horizon's world by the name Minecraft 26.3 gives it
 * ("gamerule": HorizonWorld). Their ids and keys' texts observed (GameBlocksProbe). Not here: rules of a mod's own.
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
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final Key<BooleanValue> RULE_DOFIRETICK = named("doFireTick UPDATES");
    public static final Key<BooleanValue> RULE_DOMOBLOOT = named("doMobLoot DROPS");
    public static final Key<BooleanValue> RULE_PROJECTILESCANBREAKBLOCKS = named("projectilesCanBreakBlocks DROPS");
    public static final Key<BooleanValue> RULE_DOENTITYDROPS = named("doEntityDrops DROPS");
    public static final Key<BooleanValue> RULE_COMMANDBLOCKOUTPUT = named("commandBlockOutput CHAT");
    public static final Key<BooleanValue> RULE_NATURAL_REGENERATION = named("naturalRegeneration PLAYER");
    public static final Key<BooleanValue> RULE_LOGADMINCOMMANDS = named("logAdminCommands CHAT");
    public static final Key<BooleanValue> RULE_SHOWDEATHMESSAGES = named("showDeathMessages CHAT");
    public static final Key<IntegerValue> RULE_RANDOMTICKING = named("randomTickSpeed UPDATES");
    public static final Key<BooleanValue> RULE_SENDCOMMANDFEEDBACK = named("sendCommandFeedback CHAT");
    public static final Key<BooleanValue> RULE_REDUCEDDEBUGINFO = named("reducedDebugInfo MISC");
    public static final Key<BooleanValue> RULE_SPECTATORSGENERATECHUNKS = named("spectatorsGenerateChunks PLAYER");
    public static final Key<IntegerValue> RULE_SPAWN_RADIUS = named("spawnRadius PLAYER");
    public static final Key<BooleanValue> RULE_DISABLE_ELYTRA_MOVEMENT_CHECK = named("disableElytraMovementCheck PLAYER");
    public static final Key<IntegerValue> RULE_MAX_ENTITY_CRAMMING = named("maxEntityCramming MOBS");
    public static final Key<IntegerValue> RULE_MAX_COMMAND_CHAIN_LENGTH = named("maxCommandChainLength MISC");
    public static final Key<IntegerValue> RULE_MAX_COMMAND_FORK_COUNT = named("maxCommandForkCount MISC");
    public static final Key<IntegerValue> RULE_COMMAND_MODIFICATION_BLOCK_LIMIT = named("commandModificationBlockLimit MISC");
    public static final Key<BooleanValue> RULE_ANNOUNCE_ADVANCEMENTS = named("announceAdvancements CHAT");
    public static final Key<BooleanValue> RULE_DISABLE_RAIDS = named("disableRaids MOBS");
    public static final Key<BooleanValue> RULE_DOINSOMNIA = named("doInsomnia SPAWNING");
    public static final Key<BooleanValue> RULE_DO_IMMEDIATE_RESPAWN = named("doImmediateRespawn PLAYER");
    public static final Key<IntegerValue> RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY = named("playersNetherPortalDefaultDelay PLAYER");
    public static final Key<IntegerValue> RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY = named("playersNetherPortalCreativeDelay PLAYER");
    public static final Key<BooleanValue> RULE_DROWNING_DAMAGE = named("drowningDamage PLAYER");
    public static final Key<BooleanValue> RULE_FALL_DAMAGE = named("fallDamage PLAYER");
    public static final Key<BooleanValue> RULE_FIRE_DAMAGE = named("fireDamage PLAYER");
    public static final Key<BooleanValue> RULE_FREEZE_DAMAGE = named("freezeDamage PLAYER");
    public static final Key<BooleanValue> RULE_DO_PATROL_SPAWNING = named("doPatrolSpawning SPAWNING");
    public static final Key<BooleanValue> RULE_DO_TRADER_SPAWNING = named("doTraderSpawning SPAWNING");
    public static final Key<BooleanValue> RULE_DO_WARDEN_SPAWNING = named("doWardenSpawning SPAWNING");
    public static final Key<BooleanValue> RULE_FORGIVE_DEAD_PLAYERS = named("forgiveDeadPlayers MOBS");
    public static final Key<BooleanValue> RULE_UNIVERSAL_ANGER = named("universalAnger MOBS");
    public static final Key<IntegerValue> RULE_PLAYERS_SLEEPING_PERCENTAGE = named("playersSleepingPercentage PLAYER");
    public static final Key<BooleanValue> RULE_MOB_EXPLOSION_DROP_DECAY = named("mobExplosionDropDecay DROPS");
    public static final Key<BooleanValue> RULE_TNT_EXPLOSION_DROP_DECAY = named("tntExplosionDropDecay DROPS");
    public static final Key<IntegerValue> RULE_SNOW_ACCUMULATION_HEIGHT = named("snowAccumulationHeight UPDATES");
    public static final Key<BooleanValue> RULE_GLOBAL_SOUND_EVENTS = named("globalSoundEvents MISC");
    public static final Key<BooleanValue> RULE_DO_VINES_SPREAD = named("doVinesSpread UPDATES");
    public static final Key<BooleanValue> RULE_ENDER_PEARLS_VANISH_ON_DEATH = named("enderPearlsVanishOnDeath PLAYER");
    public static final Key<IntegerValue> RULE_SPAWN_CHUNK_RADIUS = named("spawnChunkRadius MISC");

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
        String said = later(key.getId());
        // Fire spreads as far around a player as a number says: none is off (Horizon's own reading of an old world: datafix, game_rule_registry).
        if (key.getId().equals("doFireTick")) return number(key, said) != 0;
        boolean not = said.startsWith("!");
        String answer = HorizonWorld.gameRule(not ? said.substring(1) : said);
        if (!"true".equals(answer) && !"false".equals(answer)) throw new UnsupportedOperationException("the game rule " + key + " isn't answered: " + answer + " (horizon-port-neoforge)");
        return answer.equals("true") != not;
    }

    public int getInt(Key<IntegerValue> key) {
        return number(key, later(key.getId()));
    }

    private static int number(Key<?> key, String later) {
        String answer = HorizonWorld.gameRule(later);
        if (answer == null || answer.isEmpty() || answer.charAt(0) != '-' && !Character.isDigit(answer.charAt(0))) throw new UnsupportedOperationException("the game rule " + key + " isn't answered: " + answer + " (horizon-port-neoforge)");
        return Integer.parseInt(answer);
    }

    /** Minecraft 26.3's name of a rule, an exclamation mark before one that says the contrary: those of Horizon's own reading of an old world (horizon-world's datafix). */
    private static String later(String id) {
        return switch (id) {
            case "announceAdvancements" -> "show_advancement_messages";
            case "blockExplosionDropDecay" -> "block_explosion_drop_decay";
            case "commandBlockOutput" -> "command_block_output";
            case "commandModificationBlockLimit" -> "max_block_modifications";
            case "disableElytraMovementCheck" -> "!elytra_movement_check";
            case "disableRaids" -> "!raids";
            case "doDaylightCycle" -> "advance_time";
            case "doEntityDrops" -> "entity_drops";
            case "doFireTick" -> "fire_spread_radius_around_player";
            case "doImmediateRespawn" -> "immediate_respawn";
            case "doInsomnia" -> "spawn_phantoms";
            case "doLimitedCrafting" -> "limited_crafting";
            case "doMobLoot" -> "mob_drops";
            case "doMobSpawning" -> "spawn_mobs";
            case "doPatrolSpawning" -> "spawn_patrols";
            case "doTileDrops" -> "block_drops";
            case "doTraderSpawning" -> "spawn_wandering_traders";
            case "doVinesSpread" -> "spread_vines";
            case "doWardenSpawning" -> "spawn_wardens";
            case "doWeatherCycle" -> "advance_weather";
            case "drowningDamage" -> "drowning_damage";
            case "enderPearlsVanishOnDeath" -> "ender_pearls_vanish_on_death";
            case "fallDamage" -> "fall_damage";
            case "fireDamage" -> "fire_damage";
            case "forgiveDeadPlayers" -> "forgive_dead_players";
            case "freezeDamage" -> "freeze_damage";
            case "globalSoundEvents" -> "global_sound_events";
            case "keepInventory" -> "keep_inventory";
            case "lavaSourceConversion" -> "lava_source_conversion";
            case "logAdminCommands" -> "log_admin_commands";
            case "maxCommandChainLength" -> "max_command_sequence_length";
            case "maxCommandForkCount" -> "max_command_forks";
            case "maxEntityCramming" -> "max_entity_cramming";
            case "mobExplosionDropDecay" -> "mob_explosion_drop_decay";
            case "mobGriefing" -> "mob_griefing";
            case "naturalRegeneration" -> "natural_health_regeneration";
            case "playersNetherPortalCreativeDelay" -> "players_nether_portal_creative_delay";
            case "playersNetherPortalDefaultDelay" -> "players_nether_portal_default_delay";
            case "playersSleepingPercentage" -> "players_sleeping_percentage";
            case "projectilesCanBreakBlocks" -> "projectiles_can_break_blocks";
            case "randomTickSpeed" -> "random_tick_speed";
            case "reducedDebugInfo" -> "reduced_debug_info";
            case "sendCommandFeedback" -> "send_command_feedback";
            case "showDeathMessages" -> "show_death_messages";
            case "snowAccumulationHeight" -> "max_snow_accumulation_height";
            case "spawnRadius" -> "respawn_radius";
            case "spectatorsGenerateChunks" -> "spectators_generate_chunks";
            case "tntExplosionDropDecay" -> "tnt_explosion_drop_decay";
            case "universalAnger" -> "universal_anger";
            case "waterSourceConversion" -> "water_source_conversion";
            default -> throw new UnsupportedOperationException("the game rule " + id + " isn't modelled (horizon-port-neoforge)");
        };
    }

    /** A rule as an object, whose value is Horizon's. */
    @SuppressWarnings("unchecked")
    public <T extends Value<T>> T getRule(Key<T> key) {
        later(key.getId());
        return numbers(key.getId()) ? (T) new IntegerValue((Key<IntegerValue>) key) : (T) new BooleanValue((Key<BooleanValue>) key);
    }

    /** Those whose value is a number (observed: essais' explore Constants2). */
    private static boolean numbers(String id) {
        return switch (id) {
            case "randomTickSpeed", "spawnRadius", "maxEntityCramming", "maxCommandChainLength", "maxCommandForkCount", "commandModificationBlockLimit", "playersNetherPortalDefaultDelay", "playersNetherPortalCreativeDelay",
                "playersSleepingPercentage", "snowAccumulationHeight", "spawnChunkRadius" -> true;
            default -> false;
        };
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

    /** The stand-in for GameRules.BooleanValue: one of Horizon's world's rules, on or off there ("gamerule", "setgamerule"). */
    public static class BooleanValue extends Value<BooleanValue> {
        private final Key<BooleanValue> key;

        /** Not the game's constructor: a rule's in Horizon's world. */
        BooleanValue(Key<BooleanValue> key) {
            this.key = key;
        }

        public boolean get() {
            return WORLD.getBoolean(key);
        }

        public void set(boolean value, net.minecraft.server.MinecraftServer server) {
            String later = later(key.getId());
            boolean not = later.startsWith("!");
            if (key.getId().equals("doFireTick") || !net.minecraft.world.entity.HorizonEntities.did("setgamerule " + (not ? later.substring(1) : later) + " " + (value != not))) throw new UnsupportedOperationException("the game rule " + key + " isn't set (horizon-port-neoforge)");
        }

        @Override
        public String toString() {
            return Boolean.toString(get());
        }
    }

    /** The stand-in for GameRules.IntegerValue: one of Horizon's world's rules, a number there. */
    public static class IntegerValue extends Value<IntegerValue> {
        private final Key<IntegerValue> key;

        /** Not the game's constructor: a rule's in Horizon's world. */
        IntegerValue(Key<IntegerValue> key) {
            this.key = key;
        }

        public int get() {
            return WORLD.getInt(key);
        }

        public void set(int value, net.minecraft.server.MinecraftServer server) {
            if (!net.minecraft.world.entity.HorizonEntities.did("setgamerule " + later(key.getId()) + " " + value)) throw new UnsupportedOperationException("the game rule " + key + " isn't set (horizon-port-neoforge)");
        }

        @Override
        public String toString() {
            return Integer.toString(get());
        }
    }

    /** The stand-in for GameRules.Value: a rule's value as an object. */
    public abstract static class Value<T extends Value<T>> {
        /** Its own text (a rule's of Horizon's: whether it is on). */
        @Override
        public String toString() {
            return super.toString();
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

    private static <T extends Value<T>> Key<T> named(String idAndCategory) {
        String[] of = idAndCategory.split(" ");
        for (Category c : Category.values()) if (c.name().equals(of[1])) return new Key<>(of[0], c);
        throw new IllegalArgumentException(idAndCategory);
    }
}
