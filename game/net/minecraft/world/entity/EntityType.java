package net.minecraft.world.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's EntityType: what its Builder gives (category, size, ranges, whether it is saved,
 * summoned, fire immune), its id, description and tags (observed, EntityTypeProbe). The game's types a mod names are
 * here with their own; making an entity isn't modelled: it throws.
 */
public class EntityType<T extends Entity> implements net.minecraft.world.flag.FeatureElement, net.minecraft.world.level.entity.EntityTypeTest<Entity, T> {
    public static final EntityType<net.minecraft.world.entity.decoration.ArmorStand> ARMOR_STAND = game("armor_stand", Builder.<net.minecraft.world.entity.decoration.ArmorStand>of(net.minecraft.world.entity.decoration.ArmorStand::new, MobCategory.MISC).sized(0.5F, 1.975F).eyeHeight(1.7775F).clientTrackingRange(10));
    public static final EntityType<net.minecraft.world.entity.item.ItemEntity> ITEM = game("item", Builder.<net.minecraft.world.entity.item.ItemEntity>of(net.minecraft.world.entity.item.ItemEntity::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(20));
    public static final EntityType<LightningBolt> LIGHTNING_BOLT = game("lightning_bolt", Builder.<LightningBolt>of(LightningBolt::new, MobCategory.MISC).noSave().sized(0.0F, 0.0F).clientTrackingRange(16)
            .updateInterval(Integer.MAX_VALUE));
    public static final EntityType<net.minecraft.world.entity.player.Player> PLAYER = game("player", Builder.<net.minecraft.world.entity.player.Player>of(null, MobCategory.MISC).noSave()
            .noSummon().sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(32).updateInterval(2));
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final EntityType<?> ALLAY = named("allay CREATURE true true false true 0.35 0.6 0.36 false 8 2 true");
    public static final EntityType<?> AREA_EFFECT_CLOUD = named("area_effect_cloud MISC true true true true 6.0 0.5 0.425 false 10 2147483647 true");
    public static final EntityType<?> ARMADILLO = named("armadillo CREATURE true true false true 0.7 0.65 0.26 false 10 3 true");
    public static final EntityType<net.minecraft.world.entity.projectile.Arrow> ARROW = named("arrow MISC true true false true 0.5 0.5 0.13 false 4 20 true", net.minecraft.world.entity.projectile.Arrow::new);
    public static final EntityType<?> AXOLOTL = named("axolotl AXOLOTLS true true false false 0.75 0.42 0.2751 false 10 3 true");
    public static final EntityType<?> BAT = named("bat AMBIENT true true false false 0.5 0.9 0.45 false 5 3 false");
    public static final EntityType<?> BEE = named("bee CREATURE true true false true 0.7 0.6 0.3 false 8 3 true");
    public static final EntityType<?> BLAZE = named("blaze MONSTER true true true false 0.6 1.8 1.53 false 8 3 true");
    public static final EntityType<?> BLOCK_DISPLAY = named("block_display MISC true true false true 0.0 0.0 0.0 false 10 1 true");
    public static final EntityType<?> BOAT = named("boat MISC true true false true 1.375 0.5625 0.5625 false 10 3 true");
    public static final EntityType<?> BOGGED = named("bogged MONSTER true true false false 0.6 1.99 1.74 false 8 3 true");
    public static final EntityType<?> BREEZE = named("breeze MONSTER true true false false 0.6 1.77 1.3452 false 10 3 true");
    public static final EntityType<?> BREEZE_WIND_CHARGE = named("breeze_wind_charge MISC true true false true 0.3125 0.3125 0.0 false 4 10 true");
    public static final EntityType<?> CAMEL = named("camel CREATURE true true false true 1.7 2.375 2.275 false 10 3 true");
    public static final EntityType<?> CAT = named("cat CREATURE true true false true 0.6 0.7 0.35 false 8 3 true");
    public static final EntityType<?> CAVE_SPIDER = named("cave_spider MONSTER true true false false 0.7 0.5 0.45 false 8 3 true");
    public static final EntityType<?> CHEST_BOAT = named("chest_boat MISC true true false true 1.375 0.5625 0.5625 false 10 3 true");
    public static final EntityType<?> CHEST_MINECART = named("chest_minecart MISC true true false true 0.98 0.7 0.595 false 8 3 true");
    public static final EntityType<?> CHICKEN = named("chicken CREATURE true true false true 0.4 0.7 0.644 false 10 3 true");
    public static final EntityType<?> COD = named("cod WATER_AMBIENT true true false false 0.5 0.3 0.195 false 4 3 true");
    public static final EntityType<?> COMMAND_BLOCK_MINECART = named("command_block_minecart MISC true true false true 0.98 0.7 0.595 false 8 3 true");
    public static final EntityType<?> COW = named("cow CREATURE true true false true 0.9 1.4 1.3 false 10 3 true");
    public static final EntityType<?> CREEPER = named("creeper MONSTER true true false false 0.6 1.7 1.445 false 8 3 true");
    public static final EntityType<?> DOLPHIN = named("dolphin WATER_CREATURE true true false false 0.9 0.6 0.3 false 5 3 true");
    public static final EntityType<?> DONKEY = named("donkey CREATURE true true false true 1.3964844 1.5 1.425 false 10 3 true");
    public static final EntityType<?> DRAGON_FIREBALL = named("dragon_fireball MISC true true false true 1.0 1.0 0.85 false 4 10 true");
    public static final EntityType<?> DROWNED = named("drowned MONSTER true true false false 0.6 1.95 1.74 false 8 3 true");
    public static final EntityType<?> EGG = named("egg MISC true true false true 0.25 0.25 0.2125 false 4 10 true");
    public static final EntityType<?> ELDER_GUARDIAN = named("elder_guardian MONSTER true true false false 1.9975 1.9975 0.99875 false 10 3 true");
    public static final EntityType<?> END_CRYSTAL = named("end_crystal MISC true true true true 2.0 2.0 1.7 false 16 2147483647 false");
    public static final EntityType<?> ENDER_DRAGON = named("ender_dragon MONSTER true true true false 16.0 8.0 6.8 false 10 3 true");
    public static final EntityType<?> ENDER_PEARL = named("ender_pearl MISC true true false true 0.25 0.25 0.2125 false 4 10 true");
    public static final EntityType<?> ENDERMAN = named("enderman MONSTER true true false false 0.6 2.9 2.55 false 8 3 true");
    public static final EntityType<?> ENDERMITE = named("endermite MONSTER true true false false 0.4 0.3 0.13 false 8 3 true");
    public static final EntityType<?> EVOKER = named("evoker MONSTER true true false false 0.6 1.95 1.6575 false 8 3 true");
    public static final EntityType<?> EVOKER_FANGS = named("evoker_fangs MISC true true false true 0.5 0.8 0.68 false 6 2 false");
    public static final EntityType<?> EXPERIENCE_BOTTLE = named("experience_bottle MISC true true false true 0.25 0.25 0.2125 false 4 10 true");
    public static final EntityType<ExperienceOrb> EXPERIENCE_ORB = named("experience_orb MISC true true false true 0.5 0.5 0.425 false 6 20 true", ExperienceOrb::new);
    public static final EntityType<?> EYE_OF_ENDER = named("eye_of_ender MISC true true false true 0.25 0.25 0.2125 false 4 4 true");
    public static final EntityType<?> FALLING_BLOCK = named("falling_block MISC true true false true 0.98 0.98 0.83300006 false 10 20 true");
    public static final EntityType<?> FIREWORK_ROCKET = named("firework_rocket MISC true true false true 0.25 0.25 0.2125 false 4 10 true");
    public static final EntityType<?> FOX = named("fox CREATURE true true false true 0.6 0.7 0.4 false 8 3 true");
    public static final EntityType<?> FROG = named("frog CREATURE true true false true 0.5 0.5 0.425 false 10 3 true");
    public static final EntityType<?> FURNACE_MINECART = named("furnace_minecart MISC true true false true 0.98 0.7 0.595 false 8 3 true");
    public static final EntityType<?> GHAST = named("ghast MONSTER true true true false 4.0 4.0 2.6 false 10 3 true");
    public static final EntityType<?> GIANT = named("giant MONSTER true true false false 3.6 12.0 10.44 false 10 3 true");
    public static final EntityType<?> GLOW_ITEM_FRAME = named("glow_item_frame MISC true true false true 0.5 0.5 0.0 false 10 2147483647 false");
    public static final EntityType<?> GLOW_SQUID = named("glow_squid UNDERGROUND_WATER_CREATURE true true false false 0.8 0.8 0.4 false 10 3 true");
    public static final EntityType<?> GOAT = named("goat CREATURE true true false true 0.9 1.3 1.105 false 10 3 true");
    public static final EntityType<?> GUARDIAN = named("guardian MONSTER true true false false 0.85 0.85 0.425 false 8 3 true");
    public static final EntityType<?> HOGLIN = named("hoglin MONSTER true true false false 1.3964844 1.4 1.19 false 8 3 true");
    public static final EntityType<?> HOPPER_MINECART = named("hopper_minecart MISC true true false true 0.98 0.7 0.595 false 8 3 true");
    public static final EntityType<?> HORSE = named("horse CREATURE true true false true 1.3964844 1.6 1.52 false 10 3 true");
    public static final EntityType<?> HUSK = named("husk MONSTER true true false false 0.6 1.95 1.74 false 8 3 true");
    public static final EntityType<?> ILLUSIONER = named("illusioner MONSTER true true false false 0.6 1.95 1.6575 false 8 3 true");
    public static final EntityType<?> INTERACTION = named("interaction MISC true true false true 0.0 0.0 0.0 false 10 3 true");
    public static final EntityType<?> IRON_GOLEM = named("iron_golem MISC true true false true 1.4 2.7 2.295 false 10 3 true");
    public static final EntityType<?> ITEM_DISPLAY = named("item_display MISC true true false true 0.0 0.0 0.0 false 10 1 true");
    public static final EntityType<?> ITEM_FRAME = named("item_frame MISC true true false true 0.5 0.5 0.0 false 10 2147483647 false");
    public static final EntityType<?> OMINOUS_ITEM_SPAWNER = named("ominous_item_spawner MISC true true false true 0.25 0.25 0.2125 false 8 3 true");
    public static final EntityType<?> FIREBALL = named("fireball MISC true true false true 1.0 1.0 0.85 false 4 10 true");
    public static final EntityType<?> LEASH_KNOT = named("leash_knot MISC false true false true 0.375 0.5 0.0625 false 10 2147483647 false");
    public static final EntityType<?> LLAMA = named("llama CREATURE true true false true 0.9 1.87 1.7765 false 10 3 true");
    public static final EntityType<?> LLAMA_SPIT = named("llama_spit MISC true true false true 0.25 0.25 0.2125 false 4 10 false");
    public static final EntityType<?> MAGMA_CUBE = named("magma_cube MONSTER true true true false 0.52 0.52 0.325 false 8 3 true");
    public static final EntityType<?> MARKER = named("marker MISC true true false true 0.0 0.0 0.0 false 0 3 true");
    public static final EntityType<?> MINECART = named("minecart MISC true true false true 0.98 0.7 0.595 false 8 3 true");
    public static final EntityType<?> MOOSHROOM = named("mooshroom CREATURE true true false true 0.9 1.4 1.3 false 10 3 true");
    public static final EntityType<?> MULE = named("mule CREATURE true true false true 1.3964844 1.6 1.52 false 8 3 true");
    public static final EntityType<?> OCELOT = named("ocelot CREATURE true true false true 0.6 0.7 0.595 false 10 3 true");
    public static final EntityType<?> PAINTING = named("painting MISC true true false true 0.5 0.5 0.425 false 10 2147483647 false");
    public static final EntityType<?> PANDA = named("panda CREATURE true true false true 1.3 1.25 1.0625 false 10 3 true");
    public static final EntityType<?> PARROT = named("parrot CREATURE true true false true 0.5 0.9 0.54 false 8 3 true");
    public static final EntityType<?> PHANTOM = named("phantom MONSTER true true false false 0.9 0.5 0.175 false 8 3 true");
    public static final EntityType<?> PIG = named("pig CREATURE true true false true 0.9 0.9 0.765 false 10 3 true");
    public static final EntityType<?> PIGLIN = named("piglin MONSTER true true false false 0.6 1.95 1.79 false 8 3 true");
    public static final EntityType<?> PIGLIN_BRUTE = named("piglin_brute MONSTER true true false false 0.6 1.95 1.79 false 8 3 true");
    public static final EntityType<?> PILLAGER = named("pillager MONSTER true true false true 0.6 1.95 1.6575 false 8 3 true");
    public static final EntityType<?> POLAR_BEAR = named("polar_bear CREATURE true true false true 1.4 1.4 1.19 false 10 3 true");
    public static final EntityType<?> POTION = named("potion MISC true true false true 0.25 0.25 0.2125 false 4 10 true");
    public static final EntityType<?> PUFFERFISH = named("pufferfish WATER_AMBIENT true true false false 0.7 0.7 0.455 false 4 3 true");
    public static final EntityType<?> RABBIT = named("rabbit CREATURE true true false true 0.4 0.5 0.425 false 8 3 true");
    public static final EntityType<?> RAVAGER = named("ravager MONSTER true true false false 1.95 2.2 1.8700001 false 10 3 true");
    public static final EntityType<?> SALMON = named("salmon WATER_AMBIENT true true false false 0.7 0.4 0.26 false 4 3 true");
    public static final EntityType<?> SHEEP = named("sheep CREATURE true true false true 0.9 1.3 1.235 false 10 3 true");
    public static final EntityType<?> SHULKER = named("shulker MONSTER true true true true 1.0 1.0 0.5 false 10 3 true");
    public static final EntityType<?> SHULKER_BULLET = named("shulker_bullet MISC true true false true 0.3125 0.3125 0.265625 false 8 3 true");
    public static final EntityType<?> SILVERFISH = named("silverfish MONSTER true true false false 0.4 0.3 0.13 false 8 3 true");
    public static final EntityType<?> SKELETON = named("skeleton MONSTER true true false false 0.6 1.99 1.74 false 8 3 true");
    public static final EntityType<?> SKELETON_HORSE = named("skeleton_horse CREATURE true true false true 1.3964844 1.6 1.52 false 10 3 true");
    public static final EntityType<?> SLIME = named("slime MONSTER true true false false 0.52 0.52 0.325 false 10 3 true");
    public static final EntityType<?> SMALL_FIREBALL = named("small_fireball MISC true true false true 0.3125 0.3125 0.265625 false 4 10 true");
    public static final EntityType<?> SNIFFER = named("sniffer CREATURE true true false true 1.9 1.75 1.05 false 10 3 true");
    public static final EntityType<?> SNOW_GOLEM = named("snow_golem MISC true true false true 0.7 1.9 1.7 false 8 3 true");
    public static final EntityType<?> SNOWBALL = named("snowball MISC true true false true 0.25 0.25 0.2125 false 4 10 true");
    public static final EntityType<?> SPAWNER_MINECART = named("spawner_minecart MISC true true false true 0.98 0.7 0.595 false 8 3 true");
    public static final EntityType<net.minecraft.world.entity.projectile.SpectralArrow> SPECTRAL_ARROW = named("spectral_arrow MISC true true false true 0.5 0.5 0.13 false 4 20 true", net.minecraft.world.entity.projectile.SpectralArrow::new);
    public static final EntityType<?> SPIDER = named("spider MONSTER true true false false 1.4 0.9 0.65 false 8 3 true");
    public static final EntityType<?> SQUID = named("squid WATER_CREATURE true true false false 0.8 0.8 0.4 false 8 3 true");
    public static final EntityType<?> STRAY = named("stray MONSTER true true false false 0.6 1.99 1.74 false 8 3 true");
    public static final EntityType<?> STRIDER = named("strider CREATURE true true true true 0.9 1.7 1.445 false 10 3 true");
    public static final EntityType<?> TADPOLE = named("tadpole CREATURE true true false true 0.4 0.3 0.19500001 false 10 3 true");
    public static final EntityType<?> TEXT_DISPLAY = named("text_display MISC true true false true 0.0 0.0 0.0 false 10 1 true");
    public static final EntityType<?> TNT = named("tnt MISC true true true true 0.98 0.98 0.15 false 10 10 true");
    public static final EntityType<?> TNT_MINECART = named("tnt_minecart MISC true true false true 0.98 0.7 0.595 false 8 3 true");
    public static final EntityType<?> TRADER_LLAMA = named("trader_llama CREATURE true true false true 0.9 1.87 1.7765 false 10 3 true");
    public static final EntityType<?> TRIDENT = named("trident MISC true true false true 0.5 0.5 0.13 false 4 20 true");
    public static final EntityType<?> TROPICAL_FISH = named("tropical_fish WATER_AMBIENT true true false false 0.5 0.4 0.26 false 4 3 true");
    public static final EntityType<?> TURTLE = named("turtle CREATURE true true false true 1.2 0.4 0.34 false 10 3 true");
    public static final EntityType<?> VEX = named("vex MONSTER true true true false 0.4 0.8 0.51875 false 8 3 true");
    public static final EntityType<?> VILLAGER = named("villager MISC true true false true 0.6 1.95 1.62 false 10 3 true");
    public static final EntityType<?> VINDICATOR = named("vindicator MONSTER true true false false 0.6 1.95 1.6575 false 8 3 true");
    public static final EntityType<?> WANDERING_TRADER = named("wandering_trader CREATURE true true false true 0.6 1.95 1.62 false 10 3 true");
    public static final EntityType<?> WARDEN = named("warden MONSTER true true true false 0.9 2.9 2.4650002 false 16 3 true");
    public static final EntityType<?> WIND_CHARGE = named("wind_charge MISC true true false true 0.3125 0.3125 0.0 false 4 10 true");
    public static final EntityType<?> WITCH = named("witch MONSTER true true false false 0.6 1.95 1.62 false 8 3 true");
    public static final EntityType<?> WITHER = named("wither MONSTER true true true false 0.9 3.5 2.9750001 false 10 3 false");
    public static final EntityType<?> WITHER_SKELETON = named("wither_skeleton MONSTER true true true false 0.7 2.4 2.1 false 8 3 true");
    public static final EntityType<?> WITHER_SKULL = named("wither_skull MISC true true false true 0.3125 0.3125 0.265625 false 4 10 true");
    public static final EntityType<?> WOLF = named("wolf CREATURE true true false true 0.6 0.85 0.68 false 10 3 true");
    public static final EntityType<?> ZOGLIN = named("zoglin MONSTER true true true false 1.3964844 1.4 1.19 false 8 3 true");
    public static final EntityType<?> ZOMBIE = named("zombie MONSTER true true false false 0.6 1.95 1.74 false 8 3 true");
    public static final EntityType<?> ZOMBIE_HORSE = named("zombie_horse CREATURE true true false true 1.3964844 1.6 1.52 false 10 3 true");
    public static final EntityType<?> ZOMBIE_VILLAGER = named("zombie_villager MONSTER true true false false 0.6 1.95 1.74 false 8 3 true");
    public static final EntityType<?> ZOMBIFIED_PIGLIN = named("zombified_piglin MONSTER true true true false 0.6 1.95 1.79 false 8 3 true");
    public static final EntityType<?> FISHING_BOBBER = named("fishing_bobber MISC false false false true 0.25 0.25 0.2125 false 4 5 true");

    private final EntityFactory<T> factory;
    private final MobCategory category;
    private final boolean serialize;
    private final boolean summon;
    private final boolean fireImmune;
    private final boolean canSpawnFarFromPlayer;
    private final float width;
    private final float height;
    private final int clientTrackingRange;
    private final int updateInterval;
    /** Where its eyes are above its feet: what its builder was told, else 0.85 of its height (observed). */
    private final float eyeHeight;
    private String descriptionId;

    private EntityType(Builder<T> b) {
        this.factory = b.factory;
        this.category = b.category;
        this.serialize = b.serialize;
        this.summon = b.summon;
        this.fireImmune = b.fireImmune;
        this.canSpawnFarFromPlayer = b.canSpawnFarFromPlayer;
        this.width = b.width;
        this.height = b.height;
        this.clientTrackingRange = b.clientTrackingRange;
        this.updateInterval = b.updateInterval;
        this.eyeHeight = b.eyeHeight < 0 ? b.height * 0.85F : b.eyeHeight;
        this.attachments = b.attachments;
        this.spawnDimensionsScale = b.spawnDimensionsScale;
        this.immuneTo = b.immuneTo;
    }

    private final EntityAttachments.Builder attachments;
    private final float spawnDimensionsScale;
    private final java.util.Set<net.minecraft.world.level.block.Block> immuneTo;
    private EntityDimensions dimensions;

    /** How large its entities are. */
    public EntityDimensions getDimensions() {
        if (dimensions == null) dimensions = EntityDimensions.scalable(width, height).withEyeHeight(eyeHeight).withAttachments(attachments);
        return dimensions;
    }

    /** The place one would take there as it comes. */
    public net.minecraft.world.phys.AABB getSpawnAABB(double x, double y, double z) {
        float half = spawnDimensionsScale * width / 2.0F, high = spawnDimensionsScale * height;
        return new net.minecraft.world.phys.AABB(x - half, y, z - half, x + half, y + high, z + half);
    }

    /** Not the game's: its entities' eyes (Entity.getEyeHeight). */
    float horizonEyes() {
        return eyeHeight;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Entity> EntityType<T> game(String name, Builder<T> builder) {
        EntityType<T> type = new EntityType<>(builder);
        net.neoforged.neoforge.registries.HorizonRegistries.bind(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE,
                ResourceLocation.withDefaultNamespace(name)), (Object) type);
        return type;
    }

    /**
     * Not the game's API: the game's type of an id as `dump` read it in NeoForge (HorizonRegistries.known,
     * "entity_type": category, saved, summoned, fire immune, spawns far from a player, width's and height's bits,
     * tracking range, update interval), made once and registered under it, when the types are given
     * (HorizonRegistries.known, which holds its lock); the one stood in for here (ARMOR_STAND...) when there is one.
     * Making its entities isn't modelled, as for every type here.
     */
    public static EntityType<?> horizonGame(ResourceLocation id, String given) {
        net.minecraft.resources.ResourceKey<EntityType<?>> key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, id);
        if (net.neoforged.neoforge.registries.HorizonRegistries.get(key) instanceof EntityType<?> bound) return bound;
        String[] f = given.split(",");
        // Its category among MobCategory's own constants, not by Enum.valueOf: that asks a class for its constants,
        // which needs every enum's values() there may be, and the registry's iteration is reached from every
        // Iterable.iterator (CLAUDE.md, "a stand-in's class initializer that many reach").
        MobCategory category = null;
        for (MobCategory c : MobCategory.values()) if (c.name().equals(f[0])) category = c;
        if (category == null) throw new IllegalArgumentException("no mob category " + f[0]);
        Builder<Entity> b = Builder.of(null, category);
        b.serialize = f[1].equals("1");
        b.summon = f[2].equals("1");
        b.fireImmune = f[3].equals("1");
        b.canSpawnFarFromPlayer = f[4].equals("1");
        b.width = Float.intBitsToFloat(Integer.parseInt(f[5]));
        b.height = Float.intBitsToFloat(Integer.parseInt(f[6]));
        b.clientTrackingRange = Integer.parseInt(f[7]);
        b.updateInterval = Integer.parseInt(f[8]);
        EntityType<Entity> type = new EntityType<>(b);
        net.neoforged.neoforge.registries.HorizonRegistries.bind(key, (EntityType<?>) type);
        return type;
    }

    /** The types of a later version's than the mod's, by id (HorizonEntities). */
    private static final java.util.Map<ResourceLocation, EntityType<?>> OTHERS = new java.util.HashMap<>();
    /** What isn't known of one of those: what isn't in what Horizon says of a type. */
    private ResourceLocation other;

    /** Not the game's: a type of Horizon's game that the mod's hasn't, of which Horizon says its category, whether it doesn't burn and its size ("entitytype"). */
    static synchronized EntityType<?> horizonOther(ResourceLocation id, String says) {
        EntityType<?> known = OTHERS.get(id);
        if (known != null) return known;
        String[] f = says.split(" ");
        MobCategory category = MobCategory.MISC;
        for (MobCategory c : MobCategory.values()) if (c.getName().equals(f[0])) category = c;
        Builder<Entity> b = Builder.of(null, category);
        b.fireImmune = f[1].equals("true");
        b.width = Float.intBitsToFloat(Integer.parseInt(f[2]));
        b.height = Float.intBitsToFloat(Integer.parseInt(f[3]));
        EntityType<Entity> type = new EntityType<>(b);
        type.other = id;
        OTHERS.put(id, type);
        return type;
    }

    private void known(String what) {
        if (other != null) throw new UnsupportedOperationException(what + " of the entity type " + other + ", a later version's, isn't known (horizon-port-neoforge)");
    }

    /** Its registered id; the registry's default, pig, when it isn't registered (observed). */
    public static ResourceLocation getKey(EntityType<?> type) {
        if (type.other != null) return type.other;
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type);
    }

    public boolean canSerialize() {
        known("whether it is saved,");
        return serialize;
    }

    public boolean canSummon() {
        known("whether it is summoned,");
        return summon;
    }

    public boolean fireImmune() {
        return fireImmune;
    }

    public boolean canSpawnFarFromPlayer() {
        known("whether it spawns far from players,");
        return canSpawnFarFromPlayer;
    }

    public MobCategory getCategory() {
        return category;
    }

    public String getDescriptionId() {
        if (descriptionId == null) descriptionId = net.minecraft.Util.makeDescriptionId("entity", getKey(this));
        return descriptionId;
    }

    public Component getDescription() {
        return Component.translatable(getDescriptionId());
    }

    /** Observed: its description's key. */
    @Override
    public String toString() {
        return getDescriptionId();
    }

    public String toShortString() {
        return getKey(this).getPath();
    }

    public float getWidth() {
        return width;
    }

    public float getHeight() {
        return height;
    }

    public int clientTrackingRange() {
        known("the tracking range");
        return clientTrackingRange;
    }

    public int updateInterval() {
        known("the update interval");
        return updateInterval;
    }

    /** What its factory makes, for a mod's own and those of the game's the stand-ins make. */
    public T create(net.minecraft.world.level.Level level) {
        if (factory == null) throw new UnsupportedOperationException("making an entity of the type " + this + " isn't modelled (horizon-port-neoforge)");
        return factory.create(this, level);
    }

    /** Observed: the entity when it is of this very type, null otherwise. */
    @Override
    @SuppressWarnings("unchecked")
    public T tryCast(Entity entity) {
        return entity.getType() == this ? (T) entity : null;
    }

    @Override
    public Class<? extends Entity> getBaseClass() {
        return Entity.class;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private net.minecraft.resources.ResourceKey<?> horizonKey() {
        return net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ENTITY_TYPE, getKey(this));
    }

    public boolean is(net.minecraft.tags.TagKey<EntityType<?>> tag) {
        return net.minecraft.tags.HorizonTags.is(horizonKey(), tag);
    }

    public java.util.stream.Stream<net.minecraft.tags.TagKey<EntityType<?>>> getTags() {
        java.util.List<net.minecraft.tags.TagKey<EntityType<?>>> out = new java.util.ArrayList<>();
        for (net.minecraft.tags.TagKey<?> t : net.minecraft.tags.HorizonTags.tags(horizonKey())) out.add(cast(t));
        return out.stream();
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.tags.TagKey<EntityType<?>> cast(net.minecraft.tags.TagKey<?> t) {
        return (net.minecraft.tags.TagKey<EntityType<?>>) t;
    }

    /** The stand-in for EntityType.EntityFactory: what makes the type's entities. */
    public interface EntityFactory<T extends Entity> {
        T create(EntityType<T> type, net.minecraft.world.level.Level level);
    }

    /** The stand-in for EntityType.Builder: its defaults observed. */
    private net.minecraft.world.flag.FeatureFlagSet requiredFeatures = net.minecraft.world.flag.FeatureFlags.VANILLA_SET;

    @Override
    public net.minecraft.world.flag.FeatureFlagSet requiredFeatures() {
        return requiredFeatures;
    }

    public static class Builder<T extends Entity> {
        private net.minecraft.world.flag.FeatureFlagSet requiredFeatures = net.minecraft.world.flag.FeatureFlags.VANILLA_SET;
        private final EntityFactory<T> factory;
        private final MobCategory category;
        private boolean serialize = true;
        private boolean summon = true;
        private boolean fireImmune;
        private boolean canSpawnFarFromPlayer;
        private float width = 0.6F;
        private float height = 1.8F;
        private int clientTrackingRange = 5;
        private int updateInterval = 3;

        private Builder(EntityFactory<T> factory, MobCategory category) {
            this.factory = factory;
            this.category = category;
            this.canSpawnFarFromPlayer = category == MobCategory.CREATURE || category == MobCategory.MISC;
        }

        public static <T extends Entity> Builder<T> of(EntityFactory<T> factory, MobCategory category) {
            return new Builder<>(factory, category);
        }

        public Builder<T> sized(float width, float height) {
            this.width = width;
            this.height = height;
            return this;
        }

        private float eyeHeight = -1;
        private final EntityAttachments.Builder attachments = EntityAttachments.builder();
        private float spawnDimensionsScale = 1.0F;
        private java.util.Set<net.minecraft.world.level.block.Block> immuneTo = java.util.Set.of();

        public Builder<T> spawnDimensionsScale(float spawnDimensionsScale) {
            this.spawnDimensionsScale = spawnDimensionsScale;
            return this;
        }

        public Builder<T> attach(EntityAttachment attachment, float x, float y, float z) {
            attachments.attach(attachment, x, y, z);
            return this;
        }

        public Builder<T> attach(EntityAttachment attachment, net.minecraft.world.phys.Vec3 pos) {
            attachments.attach(attachment, pos);
            return this;
        }

        public Builder<T> passengerAttachments(float... heights) {
            for (float height : heights) attachments.attach(EntityAttachment.PASSENGER, 0.0F, height, 0.0F);
            return this;
        }

        public Builder<T> passengerAttachments(net.minecraft.world.phys.Vec3... points) {
            for (net.minecraft.world.phys.Vec3 at : points) attachments.attach(EntityAttachment.PASSENGER, at);
            return this;
        }

        public Builder<T> vehicleAttachment(net.minecraft.world.phys.Vec3 pos) {
            return attach(EntityAttachment.VEHICLE, pos);
        }

        public Builder<T> ridingOffset(float offset) {
            return attach(EntityAttachment.VEHICLE, 0.0F, -offset, 0.0F);
        }

        public Builder<T> nameTagOffset(float height) {
            return attach(EntityAttachment.NAME_TAG, 0.0F, height, 0.0F);
        }

        public Builder<T> immuneTo(net.minecraft.world.level.block.Block... blocks) {
            immuneTo = new java.util.HashSet<>(java.util.Arrays.asList(blocks));
            return this;
        }

        public Builder<T> requiredFeatures(net.minecraft.world.flag.FeatureFlag... features) {
            requiredFeatures = net.minecraft.world.flag.FeatureFlags.REGISTRY.subset(features);
            return this;
        }

        /** NeoForge's: the same as the game's. */
        public Builder<T> setUpdateInterval(int interval) {
            return updateInterval(interval);
        }

        public Builder<T> setTrackingRange(int range) {
            return clientTrackingRange(range);
        }

        /** Whether its clients are told how fast it goes, which Horizon tells of all. */
        public Builder<T> setShouldReceiveVelocityUpdates(boolean value) {
            return this;
        }

        public static <T extends Entity> Builder<T> createNothing(MobCategory category) {
            return new Builder<>((type, level) -> null, category);
        }

        public Builder<T> eyeHeight(float eyeHeight) {
            this.eyeHeight = eyeHeight;
            return this;
        }

        public Builder<T> noSummon() {
            summon = false;
            return this;
        }

        public Builder<T> noSave() {
            serialize = false;
            return this;
        }

        public Builder<T> fireImmune() {
            fireImmune = true;
            return this;
        }

        public Builder<T> canSpawnFarFromPlayer() {
            canSpawnFarFromPlayer = true;
            return this;
        }

        public Builder<T> clientTrackingRange(int range) {
            clientTrackingRange = range;
            return this;
        }

        public Builder<T> updateInterval(int interval) {
            updateInterval = interval;
            return this;
        }

        public EntityType<T> build(String id) {
            EntityType<T> made = new EntityType<>(this);
            made.requiredFeatures = requiredFeatures;
            return made;
        }
    }

    /** One of the game's: its id, category, whether it is saved, summoned, fire immune, spawns far from a player, its width, height, eyes, whether these don't change, its ranges, whether its speed is told. Making one is Horizon's. */
    private static EntityType<?> named(String said) {
        return named(said, null);
    }

    /** With how the mod's Java makes one (create): of those the stand-ins have a class for. */
    @SuppressWarnings("unchecked")
    private static <T extends Entity> EntityType<T> named(String said, EntityFactory<T> factory) {
        String[] f = said.split(" ");
        MobCategory category = null;
        for (MobCategory c : MobCategory.values()) if (c.name().equals(f[1])) category = c;
        Builder<T> b = Builder.<T>of(factory, category).sized(Float.parseFloat(f[6]), Float.parseFloat(f[7])).eyeHeight(Float.parseFloat(f[8])).clientTrackingRange(Integer.parseInt(f[10])).updateInterval(Integer.parseInt(f[11]));
        if (f[2].equals("false")) b.noSave();
        if (f[3].equals("false")) b.noSummon();
        if (f[4].equals("true")) b.fireImmune();
        if (f[5].equals("true")) b.canSpawnFarFromPlayer();
        return (EntityType<T>) game(f[0], b);
    }
}
