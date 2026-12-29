package net.minecraft.core.particles;

/**
 * The stand-in for the game's ParticleTypes: its kinds without settings, each by its id and whether it passes the limit of how many there are (all of them, observed: essais' explore Constants and Particles2), and dust. What a mod
 * doesn't name isn't written with it (Library.named). Not here: the other kinds with settings.
 */
public class ParticleTypes {
    public static final SimpleParticleType ANGRY_VILLAGER = named("angry_villager");
    public static final SimpleParticleType BUBBLE = named("bubble");
    public static final SimpleParticleType CLOUD = named("cloud");
    public static final SimpleParticleType CRIT = named("crit");
    public static final SimpleParticleType DAMAGE_INDICATOR = namedAlways("damage_indicator");
    public static final SimpleParticleType DRAGON_BREATH = named("dragon_breath");
    public static final SimpleParticleType DRIPPING_LAVA = named("dripping_lava");
    public static final SimpleParticleType FALLING_LAVA = named("falling_lava");
    public static final SimpleParticleType LANDING_LAVA = named("landing_lava");
    public static final SimpleParticleType DRIPPING_WATER = named("dripping_water");
    public static final SimpleParticleType FALLING_WATER = named("falling_water");
    public static final SimpleParticleType EFFECT = named("effect");
    public static final SimpleParticleType ELDER_GUARDIAN = namedAlways("elder_guardian");
    public static final SimpleParticleType ENCHANTED_HIT = named("enchanted_hit");
    public static final SimpleParticleType ENCHANT = named("enchant");
    public static final SimpleParticleType END_ROD = named("end_rod");
    public static final SimpleParticleType EXPLOSION_EMITTER = namedAlways("explosion_emitter");
    public static final SimpleParticleType EXPLOSION = namedAlways("explosion");
    public static final SimpleParticleType GUST = namedAlways("gust");
    public static final SimpleParticleType SMALL_GUST = named("small_gust");
    public static final SimpleParticleType GUST_EMITTER_LARGE = namedAlways("gust_emitter_large");
    public static final SimpleParticleType GUST_EMITTER_SMALL = namedAlways("gust_emitter_small");
    public static final SimpleParticleType SONIC_BOOM = namedAlways("sonic_boom");
    public static final SimpleParticleType FIREWORK = named("firework");
    public static final SimpleParticleType FISHING = named("fishing");
    public static final SimpleParticleType FLAME = named("flame");
    public static final SimpleParticleType INFESTED = named("infested");
    public static final SimpleParticleType CHERRY_LEAVES = named("cherry_leaves");
    public static final SimpleParticleType SCULK_SOUL = named("sculk_soul");
    public static final SimpleParticleType SCULK_CHARGE_POP = namedAlways("sculk_charge_pop");
    public static final SimpleParticleType SOUL_FIRE_FLAME = named("soul_fire_flame");
    public static final SimpleParticleType SOUL = named("soul");
    public static final SimpleParticleType FLASH = named("flash");
    public static final SimpleParticleType HAPPY_VILLAGER = named("happy_villager");
    public static final SimpleParticleType COMPOSTER = named("composter");
    public static final SimpleParticleType HEART = named("heart");
    public static final SimpleParticleType INSTANT_EFFECT = named("instant_effect");
    public static final SimpleParticleType ITEM_SLIME = named("item_slime");
    public static final SimpleParticleType ITEM_COBWEB = named("item_cobweb");
    public static final SimpleParticleType ITEM_SNOWBALL = named("item_snowball");
    public static final SimpleParticleType LARGE_SMOKE = named("large_smoke");
    public static final SimpleParticleType LAVA = named("lava");
    public static final SimpleParticleType MYCELIUM = named("mycelium");
    public static final SimpleParticleType NOTE = named("note");
    public static final SimpleParticleType POOF = namedAlways("poof");
    public static final SimpleParticleType PORTAL = named("portal");
    public static final SimpleParticleType RAIN = named("rain");
    public static final SimpleParticleType SMOKE = named("smoke");
    public static final SimpleParticleType WHITE_SMOKE = named("white_smoke");
    public static final SimpleParticleType SNEEZE = named("sneeze");
    public static final SimpleParticleType SPIT = namedAlways("spit");
    public static final SimpleParticleType SQUID_INK = namedAlways("squid_ink");
    public static final SimpleParticleType SWEEP_ATTACK = namedAlways("sweep_attack");
    public static final SimpleParticleType TOTEM_OF_UNDYING = named("totem_of_undying");
    public static final SimpleParticleType UNDERWATER = named("underwater");
    public static final SimpleParticleType SPLASH = named("splash");
    public static final SimpleParticleType WITCH = named("witch");
    public static final SimpleParticleType BUBBLE_POP = named("bubble_pop");
    public static final SimpleParticleType CURRENT_DOWN = named("current_down");
    public static final SimpleParticleType BUBBLE_COLUMN_UP = named("bubble_column_up");
    public static final SimpleParticleType NAUTILUS = named("nautilus");
    public static final SimpleParticleType DOLPHIN = named("dolphin");
    public static final SimpleParticleType CAMPFIRE_COSY_SMOKE = namedAlways("campfire_cosy_smoke");
    public static final SimpleParticleType CAMPFIRE_SIGNAL_SMOKE = namedAlways("campfire_signal_smoke");
    public static final SimpleParticleType DRIPPING_HONEY = named("dripping_honey");
    public static final SimpleParticleType FALLING_HONEY = named("falling_honey");
    public static final SimpleParticleType LANDING_HONEY = named("landing_honey");
    public static final SimpleParticleType FALLING_NECTAR = named("falling_nectar");
    public static final SimpleParticleType FALLING_SPORE_BLOSSOM = named("falling_spore_blossom");
    public static final SimpleParticleType ASH = named("ash");
    public static final SimpleParticleType CRIMSON_SPORE = named("crimson_spore");
    public static final SimpleParticleType WARPED_SPORE = named("warped_spore");
    public static final SimpleParticleType SPORE_BLOSSOM_AIR = named("spore_blossom_air");
    public static final SimpleParticleType DRIPPING_OBSIDIAN_TEAR = named("dripping_obsidian_tear");
    public static final SimpleParticleType FALLING_OBSIDIAN_TEAR = named("falling_obsidian_tear");
    public static final SimpleParticleType LANDING_OBSIDIAN_TEAR = named("landing_obsidian_tear");
    public static final SimpleParticleType REVERSE_PORTAL = named("reverse_portal");
    public static final SimpleParticleType WHITE_ASH = named("white_ash");
    public static final SimpleParticleType SMALL_FLAME = named("small_flame");
    public static final SimpleParticleType SNOWFLAKE = named("snowflake");
    public static final SimpleParticleType DRIPPING_DRIPSTONE_LAVA = named("dripping_dripstone_lava");
    public static final SimpleParticleType FALLING_DRIPSTONE_LAVA = named("falling_dripstone_lava");
    public static final SimpleParticleType DRIPPING_DRIPSTONE_WATER = named("dripping_dripstone_water");
    public static final SimpleParticleType FALLING_DRIPSTONE_WATER = named("falling_dripstone_water");
    public static final SimpleParticleType GLOW_SQUID_INK = namedAlways("glow_squid_ink");
    public static final SimpleParticleType GLOW = namedAlways("glow");
    public static final SimpleParticleType WAX_ON = namedAlways("wax_on");
    public static final SimpleParticleType WAX_OFF = namedAlways("wax_off");
    public static final SimpleParticleType ELECTRIC_SPARK = namedAlways("electric_spark");
    public static final SimpleParticleType SCRAPE = namedAlways("scrape");
    public static final SimpleParticleType EGG_CRACK = named("egg_crack");
    public static final SimpleParticleType DUST_PLUME = named("dust_plume");
    public static final SimpleParticleType TRIAL_SPAWNER_DETECTED_PLAYER = namedAlways("trial_spawner_detection");
    public static final SimpleParticleType TRIAL_SPAWNER_DETECTED_PLAYER_OMINOUS = namedAlways("trial_spawner_detection_ominous");
    public static final SimpleParticleType VAULT_CONNECTION = namedAlways("vault_connection");
    public static final SimpleParticleType OMINOUS_SPAWNING = namedAlways("ominous_spawning");
    public static final SimpleParticleType RAID_OMEN = named("raid_omen");
    public static final SimpleParticleType TRIAL_OMEN = named("trial_omen");
    public static final ParticleType<DustParticleOptions> DUST = known("dust", new HorizonParticleType<>(false, type -> com.mojang.serialization.codecs.RecordCodecBuilder.mapCodec(i -> i.group(
            net.minecraft.util.ExtraCodecs.VECTOR3F.fieldOf("color").forGetter(DustParticleOptions::getColor), ScalableParticleOptionsBase.SCALE.fieldOf("scale").forGetter(dust -> dust.getScale())).apply(i, DustParticleOptions::new)), "dust"));
    public static final ParticleType<BlockParticleOption> BLOCK = namedOfBlock("block"), BLOCK_MARKER = namedOfBlock("block_marker"), FALLING_DUST = namedOfBlock("falling_dust"), DUST_PILLAR = namedOfBlock("dust_pillar");
    public static final ParticleType<ItemParticleOption> ITEM = namedOfItem("item");
    public static final ParticleType<ColorParticleOption> ENTITY_EFFECT = namedOfColor("entity_effect");
    // Those whose options aren't modelled.
    public static final ParticleType<?> DUST_COLOR_TRANSITION = namedOther("dust_color_transition"), SCULK_CHARGE = namedOther("sculk_charge"), VIBRATION = namedOther("vibration"), SHRIEK = namedOther("shriek");
    /** Any kind with its options, by its id ("type"). */
    public static final com.mojang.serialization.Codec<ParticleOptions> CODEC = com.mojang.serialization.Codec.<ParticleType<?>>lazyInitialized(() -> net.minecraft.core.registries.BuiltInRegistries.PARTICLE_TYPE.byNameCodec())
            .dispatch("type", ParticleOptions::getType, ParticleType::codec);
    public static final net.minecraft.network.codec.StreamCodec<Object, ParticleOptions> STREAM_CODEC = new net.minecraft.network.codec.HorizonStreamCodecs.Opaque<>("ParticleTypes.STREAM_CODEC");

    /** The kinds that are their own options, and those of them that ignore how few particles a client shows (observed: essais' explore Constants, ChunkProbe). */
    private static final java.util.Set<String> SIMPLE = java.util.Set.of(("angry_villager bubble cloud crit dragon_breath dripping_lava falling_lava landing_lava dripping_water falling_water effect enchanted_hit enchant end_rod small_gust " +
            "firework fishing flame infested cherry_leaves sculk_soul soul_fire_flame soul flash happy_villager composter heart instant_effect item_slime item_cobweb item_snowball " +
            "large_smoke lava mycelium note portal rain smoke white_smoke sneeze totem_of_undying underwater splash witch bubble_pop current_down bubble_column_up nautilus dolphin " +
            "dripping_honey falling_honey landing_honey falling_nectar falling_spore_blossom ash crimson_spore warped_spore spore_blossom_air dripping_obsidian_tear " +
            "falling_obsidian_tear landing_obsidian_tear reverse_portal white_ash small_flame snowflake dripping_dripstone_lava falling_dripstone_lava dripping_dripstone_water " +
            "falling_dripstone_water egg_crack dust_plume raid_omen trial_omen").split(" "));
    private static final java.util.Set<String> ALWAYS = java.util.Set.of(("damage_indicator elder_guardian explosion_emitter explosion gust gust_emitter_large gust_emitter_small sonic_boom sculk_charge_pop poof spit squid_ink sweep_attack " +
            "campfire_cosy_smoke campfire_signal_smoke glow_squid_ink glow wax_on wax_off electric_spark scrape trial_spawner_detection trial_spawner_detection_ominous " +
            "vault_connection ominous_spawning").split(" "));

    public ParticleTypes() {}

    /** Not the game's: one of its kinds by its id, the constant's own; null for one that isn't there. */
    public static ParticleType<?> horizonOf(net.minecraft.resources.ResourceLocation id) {
        if (!id.getNamespace().equals("minecraft")) return null;
        String name = id.getPath();
        if (SIMPLE.contains(name)) return named(name);
        if (ALWAYS.contains(name)) return namedAlways(name);
        return switch (name) {
            case "dust" -> DUST;
            case "block", "block_marker", "falling_dust", "dust_pillar" -> namedOfBlock(name);
            case "item" -> namedOfItem(name);
            case "entity_effect" -> namedOfColor(name);
            case "dust_color_transition", "sculk_charge", "vibration", "shriek" -> namedOther(name);
            default -> null;
        };
    }

    private static SimpleParticleType named(String id) {
        return there(id) instanceof SimpleParticleType made ? made : known(id, new SimpleParticleType(false));
    }

    private static SimpleParticleType namedAlways(String id) {
        return there(id) instanceof SimpleParticleType made ? made : known(id, new SimpleParticleType(true));
    }

    @SuppressWarnings("unchecked")
    private static ParticleType<BlockParticleOption> namedOfBlock(String id) {
        return there(id) instanceof ParticleType<?> made ? (ParticleType<BlockParticleOption>) made : known(id, new HorizonParticleType<>(!id.equals("block") && !id.equals("falling_dust") && !id.equals("dust_pillar"), BlockParticleOption::codec, id));
    }

    @SuppressWarnings("unchecked")
    private static ParticleType<ItemParticleOption> namedOfItem(String id) {
        return there(id) instanceof ParticleType<?> made ? (ParticleType<ItemParticleOption>) made : known(id, new HorizonParticleType<>(false, ItemParticleOption::codec, id));
    }

    @SuppressWarnings("unchecked")
    private static ParticleType<ColorParticleOption> namedOfColor(String id) {
        return there(id) instanceof ParticleType<?> made ? (ParticleType<ColorParticleOption>) made : known(id, new HorizonParticleType<>(false, ColorParticleOption::codec, id));
    }

    private static ParticleType<?> namedOther(String id) {
        return there(id) instanceof ParticleType<?> made ? made : known(id, new HorizonParticleType<ParticleOptions>(!id.equals("dust_color_transition") && !id.equals("shriek"), type -> com.mojang.serialization.HorizonCodecs.gameMap("ParticleTypes." + id), id));
    }

    private static Object there(String id) {
        return net.neoforged.neoforge.registries.HorizonRegistries.get(key(id));
    }

    private static net.minecraft.resources.ResourceKey<?> key(String id) {
        return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.PARTICLE_TYPE, net.minecraft.resources.ResourceLocation.withDefaultNamespace(id));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static <T extends ParticleType<?>> T known(String id, T type) {
        net.neoforged.neoforge.registries.HorizonRegistries.bind((net.minecraft.resources.ResourceKey) key(id), type);
        return type;
    }
}
