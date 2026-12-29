package horizonneo.probe;

import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** The game's entity types: their builders' defaults and values, ids, descriptions and texts (in a server). */
final class EntityTypeProbe {
    private EntityTypeProbe() {}

    /** Registered while the mod loads (InServer): a type made after, the game refuses (its registry is frozen). */
    static final net.neoforged.neoforge.registries.DeferredRegister<EntityType<?>> ENTITIES = net.neoforged.neoforge.registries.DeferredRegister.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE, "horizonprobe");
    static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<net.minecraft.world.entity.Entity>> THING = ENTITIES.register("thing",
            () -> EntityType.Builder.<net.minecraft.world.entity.Entity>of(null, MobCategory.MONSTER).build("thing"));
    static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<net.minecraft.world.entity.Entity>> OTHER = ENTITIES.register("other",
            () -> EntityType.Builder.<net.minecraft.world.entity.Entity>of(null, MobCategory.CREATURE).sized(1.5F, 0.25F).eyeHeight(0.1F).fireImmune().noSummon().noSave()
                    .clientTrackingRange(4).updateInterval(7).canSpawnFarFromPlayer().build("other"));

    static void run() {
        for (MobCategory c : MobCategory.values()) {
            p("mob category " + c.ordinal(), () -> c + " " + c.getName() + " " + c.getSerializedName() + " " + c.getMaxInstancesPerChunk() + " " + c.isFriendly() + " "
                    + c.isPersistent() + " " + c.getDespawnDistance() + " " + c.getNoDespawnDistance());
        }
        p("entity type armor_stand", () -> describe(EntityType.ARMOR_STAND));
        p("entity type item", () -> describe(EntityType.ITEM));
        p("entity type lightning_bolt", () -> describe(EntityType.LIGHTNING_BOLT));
        p("entity type player", () -> describe(EntityType.PLAYER));
        p("entity type built", () -> describe(THING.get()));
        p("entity type built set", () -> describe(OTHER.get()) + " " + EntityType.getKey(OTHER.get()));
        p("entity type key", () -> EntityType.getKey(EntityType.ITEM) + " " + net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.PLAYER) + " "
                + EntityType.ITEM.getBaseClass().getName());
        // The registry whole, in its order, as `dump` writes it (MachinesExporter.entityTypes): the stand-ins are given
        // the game's list and give it back through their own iteration, the probe's types in their place.
        given();
        p("entity types", () -> {
            StringBuilder b = new StringBuilder();
            for (EntityType<?> t : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
                if (b.length() > 0) b.append(';');
                b.append(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t)).append('=').append(t.getCategory().name()).append(',')
                        .append(t.canSerialize() ? 1 : 0).append(',').append(t.canSummon() ? 1 : 0).append(',').append(t.fireImmune() ? 1 : 0).append(',')
                        .append(t.canSpawnFarFromPlayer() ? 1 : 0).append(',').append(Float.floatToRawIntBits(t.getWidth())).append(',')
                        .append(Float.floatToRawIntBits(t.getHeight())).append(',').append(t.clientTrackingRange()).append(',').append(t.updateInterval());
            }
            return b;
        });
        p("entity types same", () -> {
            var registry = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE;
            EntityType<?> first = registry.iterator().next(), pig = registry.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("pig"));
            int stands = 0, things = 0, count = 0;
            for (EntityType<?> t : registry) {
                count++;
                if (t == EntityType.ARMOR_STAND) stands++;
                if (t == THING.get()) things++;
            }
            return count + " " + stands + " " + things + " " + registry.getKey(first) + " " + (registry.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("armor_stand")) == EntityType.ARMOR_STAND)
                    + " " + (registry.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("horizonprobe", "thing")) == THING.get()) + " " + describe(pig) + " "
                    + EntityType.getKey(pig) + " " + (pig == registry.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace("pig"))) + " "
                    + registry.getOptional(net.minecraft.resources.ResourceLocation.withDefaultNamespace("nope")).isPresent();
        });
    }

    /**
     * The game's entity types as `dump` gives them to the bridge (HorizonRegistries.known, which isn't the game's: absent
     * in a server, whose registry has them): the list the game's own iteration gives in the probe's server.
     */
    private static void given() {
        OwnEntityProbe.DART.getId();
        ArrowProbe.SHAFT.getId();
        ShotProbe.BALL.getId();
        try {
            Class.forName("net.neoforged.neoforge.registries.HorizonRegistries").getMethod("known", String.class, String.class).invoke(null, "entity_type", GIVEN);
        } catch (ClassNotFoundException e) {
            // The game's own classes: nothing to give.
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Observed in the probe's server: the game's 130 types, then the probe's own, as the game iterates them. */
    static final String GIVEN = String.join(";",
            "minecraft:allay=CREATURE,1,1,0,1,1051931443,1058642330,8,2",
            "minecraft:area_effect_cloud=MISC,1,1,1,1,1086324736,1056964608,10,2147483647",
            "minecraft:armadillo=CREATURE,1,1,0,1,1060320051,1059481190,10,3",
            "minecraft:armor_stand=MISC,1,1,0,1,1056964608,1073532109,10,3",
            "minecraft:arrow=MISC,1,1,0,1,1056964608,1056964608,4,20",
            "minecraft:axolotl=AXOLOTLS,1,1,0,0,1061158912,1054280253,10,3",
            "minecraft:bat=AMBIENT,1,1,0,0,1056964608,1063675494,5,3",
            "minecraft:bee=CREATURE,1,1,0,1,1060320051,1058642330,8,3",
            "minecraft:blaze=MONSTER,1,1,1,0,1058642330,1072064102,8,3",
            "minecraft:block_display=MISC,1,1,0,1,0,0,10,1",
            "minecraft:boat=MISC,1,1,0,1,1068498944,1058013184,10,3",
            "minecraft:bogged=MONSTER,1,1,0,0,1058642330,1073657938,8,3",
            "minecraft:breeze=MONSTER,1,1,0,0,1058642330,1071812444,10,3",
            "minecraft:breeze_wind_charge=MISC,1,1,0,1,1050673152,1050673152,4,10",
            "minecraft:camel=CREATURE,1,1,0,1,1071225242,1075314688,10,3",
            "minecraft:cat=CREATURE,1,1,0,1,1058642330,1060320051,8,3",
            "minecraft:cave_spider=MONSTER,1,1,0,0,1060320051,1056964608,8,3",
            "minecraft:chest_boat=MISC,1,1,0,1,1068498944,1058013184,10,3",
            "minecraft:chest_minecart=MISC,1,1,0,1,1065017672,1060320051,8,3",
            "minecraft:chicken=CREATURE,1,1,0,1,1053609165,1060320051,10,3",
            "minecraft:cod=WATER_AMBIENT,1,1,0,0,1056964608,1050253722,4,3",
            "minecraft:command_block_minecart=MISC,1,1,0,1,1065017672,1060320051,8,3",
            "minecraft:cow=CREATURE,1,1,0,1,1063675494,1068708659,10,3",
            "minecraft:creeper=MONSTER,1,1,0,0,1058642330,1071225242,8,3",
            "minecraft:dolphin=WATER_CREATURE,1,1,0,0,1063675494,1058642330,5,3",
            "minecraft:donkey=CREATURE,1,1,0,1,1068679168,1069547520,10,3",
            "minecraft:dragon_fireball=MISC,1,1,0,1,1065353216,1065353216,4,10",
            "minecraft:drowned=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:egg=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "minecraft:elder_guardian=MONSTER,1,1,0,0,1073720852,1073720852,10,3",
            "minecraft:end_crystal=MISC,1,1,1,1,1073741824,1073741824,16,2147483647",
            "minecraft:ender_dragon=MONSTER,1,1,1,0,1098907648,1090519040,10,3",
            "minecraft:ender_pearl=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "minecraft:enderman=MONSTER,1,1,0,0,1058642330,1077516698,8,3",
            "minecraft:endermite=MONSTER,1,1,0,0,1053609165,1050253722,8,3",
            "minecraft:evoker=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:evoker_fangs=MISC,1,1,0,1,1056964608,1061997773,6,2",
            "minecraft:experience_bottle=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "minecraft:experience_orb=MISC,1,1,0,1,1056964608,1056964608,6,20",
            "minecraft:eye_of_ender=MISC,1,1,0,1,1048576000,1048576000,4,4",
            "minecraft:falling_block=MISC,1,1,0,1,1065017672,1065017672,10,20",
            "minecraft:firework_rocket=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "minecraft:fox=CREATURE,1,1,0,1,1058642330,1060320051,8,3",
            "minecraft:frog=CREATURE,1,1,0,1,1056964608,1056964608,10,3",
            "minecraft:furnace_minecart=MISC,1,1,0,1,1065017672,1060320051,8,3",
            "minecraft:ghast=MONSTER,1,1,1,0,1082130432,1082130432,10,3",
            "minecraft:giant=MONSTER,1,1,0,0,1080452710,1094713344,10,3",
            "minecraft:glow_item_frame=MISC,1,1,0,1,1056964608,1056964608,10,2147483647",
            "minecraft:glow_squid=UNDERGROUND_WATER_CREATURE,1,1,0,0,1061997773,1061997773,10,3",
            "minecraft:goat=CREATURE,1,1,0,1,1063675494,1067869798,10,3",
            "minecraft:guardian=MONSTER,1,1,0,0,1062836634,1062836634,8,3",
            "minecraft:hoglin=MONSTER,1,1,0,0,1068679168,1068708659,8,3",
            "minecraft:hopper_minecart=MISC,1,1,0,1,1065017672,1060320051,8,3",
            "minecraft:horse=CREATURE,1,1,0,1,1068679168,1070386381,10,3",
            "minecraft:husk=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:illusioner=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:interaction=MISC,1,1,0,1,0,0,10,3",
            "minecraft:iron_golem=MISC,1,1,0,1,1068708659,1076677837,10,3",
            "minecraft:item=MISC,1,1,0,1,1048576000,1048576000,6,20",
            "minecraft:item_display=MISC,1,1,0,1,0,0,10,1",
            "minecraft:item_frame=MISC,1,1,0,1,1056964608,1056964608,10,2147483647",
            "minecraft:ominous_item_spawner=MISC,1,1,0,1,1048576000,1048576000,8,3",
            "minecraft:fireball=MISC,1,1,0,1,1065353216,1065353216,4,10",
            "minecraft:leash_knot=MISC,0,1,0,1,1052770304,1056964608,10,2147483647",
            "minecraft:lightning_bolt=MISC,0,1,0,1,0,0,16,2147483647",
            "minecraft:llama=CREATURE,1,1,0,1,1063675494,1072651305,10,3",
            "minecraft:llama_spit=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "minecraft:magma_cube=MONSTER,1,1,1,0,1057300152,1057300152,8,3",
            "minecraft:marker=MISC,1,1,0,1,0,0,0,3",
            "minecraft:minecart=MISC,1,1,0,1,1065017672,1060320051,8,3",
            "minecraft:mooshroom=CREATURE,1,1,0,1,1063675494,1068708659,10,3",
            "minecraft:mule=CREATURE,1,1,0,1,1068679168,1070386381,8,3",
            "minecraft:ocelot=CREATURE,1,1,0,1,1058642330,1060320051,10,3",
            "minecraft:painting=MISC,1,1,0,1,1056964608,1056964608,10,2147483647",
            "minecraft:panda=CREATURE,1,1,0,1,1067869798,1067450368,10,3",
            "minecraft:parrot=CREATURE,1,1,0,1,1056964608,1063675494,8,3",
            "minecraft:phantom=MONSTER,1,1,0,0,1063675494,1056964608,8,3",
            "minecraft:pig=CREATURE,1,1,0,1,1063675494,1063675494,10,3",
            "minecraft:piglin=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:piglin_brute=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:pillager=MONSTER,1,1,0,1,1058642330,1073322394,8,3",
            "minecraft:polar_bear=CREATURE,1,1,0,1,1068708659,1068708659,10,3",
            "minecraft:potion=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "minecraft:pufferfish=WATER_AMBIENT,1,1,0,0,1060320051,1060320051,4,3",
            "minecraft:rabbit=CREATURE,1,1,0,1,1053609165,1056964608,8,3",
            "minecraft:ravager=MONSTER,1,1,0,0,1073322394,1074580685,10,3",
            "minecraft:salmon=WATER_AMBIENT,1,1,0,0,1060320051,1053609165,4,3",
            "minecraft:sheep=CREATURE,1,1,0,1,1063675494,1067869798,10,3",
            "minecraft:shulker=MONSTER,1,1,1,1,1065353216,1065353216,10,3",
            "minecraft:shulker_bullet=MISC,1,1,0,1,1050673152,1050673152,8,3",
            "minecraft:silverfish=MONSTER,1,1,0,0,1053609165,1050253722,8,3",
            "minecraft:skeleton=MONSTER,1,1,0,0,1058642330,1073657938,8,3",
            "minecraft:skeleton_horse=CREATURE,1,1,0,1,1068679168,1070386381,10,3",
            "minecraft:slime=MONSTER,1,1,0,0,1057300152,1057300152,10,3",
            "minecraft:small_fireball=MISC,1,1,0,1,1050673152,1050673152,4,10",
            "minecraft:sniffer=CREATURE,1,1,0,1,1072902963,1071644672,10,3",
            "minecraft:snow_golem=MISC,1,1,0,1,1060320051,1072902963,8,3",
            "minecraft:snowball=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "minecraft:spawner_minecart=MISC,1,1,0,1,1065017672,1060320051,8,3",
            "minecraft:spectral_arrow=MISC,1,1,0,1,1056964608,1056964608,4,20",
            "minecraft:spider=MONSTER,1,1,0,0,1068708659,1063675494,8,3",
            "minecraft:squid=WATER_CREATURE,1,1,0,0,1061997773,1061997773,8,3",
            "minecraft:stray=MONSTER,1,1,0,0,1058642330,1073657938,8,3",
            "minecraft:strider=CREATURE,1,1,1,1,1063675494,1071225242,10,3",
            "minecraft:tadpole=CREATURE,1,1,0,1,1053609165,1050253722,10,3",
            "minecraft:text_display=MISC,1,1,0,1,0,0,10,1",
            "minecraft:tnt=MISC,1,1,1,1,1065017672,1065017672,10,10",
            "minecraft:tnt_minecart=MISC,1,1,0,1,1065017672,1060320051,8,3",
            "minecraft:trader_llama=CREATURE,1,1,0,1,1063675494,1072651305,10,3",
            "minecraft:trident=MISC,1,1,0,1,1056964608,1056964608,4,20",
            "minecraft:tropical_fish=WATER_AMBIENT,1,1,0,0,1056964608,1053609165,4,3",
            "minecraft:turtle=CREATURE,1,1,0,1,1067030938,1053609165,10,3",
            "minecraft:vex=MONSTER,1,1,1,0,1053609165,1061997773,8,3",
            "minecraft:villager=MISC,1,1,0,1,1058642330,1073322394,10,3",
            "minecraft:vindicator=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:wandering_trader=CREATURE,1,1,0,1,1058642330,1073322394,10,3",
            "minecraft:warden=MONSTER,1,1,1,0,1063675494,1077516698,16,3",
            "minecraft:wind_charge=MISC,1,1,0,1,1050673152,1050673152,4,10",
            "minecraft:witch=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:wither=MONSTER,1,1,1,0,1063675494,1080033280,10,3",
            "minecraft:wither_skeleton=MONSTER,1,1,1,0,1060320051,1075419546,8,3",
            "minecraft:wither_skull=MISC,1,1,0,1,1050673152,1050673152,4,10",
            "minecraft:wolf=CREATURE,1,1,0,1,1058642330,1062836634,10,3",
            "minecraft:zoglin=MONSTER,1,1,1,0,1068679168,1068708659,8,3",
            "minecraft:zombie=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:zombie_horse=CREATURE,1,1,0,1,1068679168,1070386381,10,3",
            "minecraft:zombie_villager=MONSTER,1,1,0,0,1058642330,1073322394,8,3",
            "minecraft:zombified_piglin=MONSTER,1,1,1,0,1058642330,1073322394,8,3",
            "minecraft:player=MISC,0,0,0,1,1058642330,1072064102,32,2",
            "minecraft:fishing_bobber=MISC,0,0,0,1,1048576000,1048576000,4,5",
            "horizonprobe:thing=MONSTER,1,1,0,0,1058642330,1072064102,5,3",
            "horizonprobe:other=CREATURE,0,0,1,1,1069547520,1048576000,4,7",
            "horizonprobe:dart=MISC,1,1,0,1,1048576000,1048576000,5,3",
            "horizonprobe:pet=MISC,1,1,0,1,1063675494,1068708659,5,3",
            "horizonprobe:beast=CREATURE,1,1,0,1,1063675494,1068708659,5,3",
            "horizonprobe:tamed=CREATURE,1,1,0,1,1058642330,1062836634,5,3",
            "horizonprobe:foe=MONSTER,1,1,0,0,1058642330,1073322394,5,3",
            "horizonprobe:shaft=MISC,1,1,0,1,1056964608,1056964608,4,20",
            "horizonprobe:ball=MISC,1,1,0,1,1048576000,1048576000,4,10",
            "horizonprobe:flame=MISC,1,1,0,1,1065353216,1065353216,4,10");

    private static String describe(EntityType<?> t) {
        return t.getCategory() + " " + t.canSerialize() + " " + t.canSummon() + " " + t.fireImmune() + " " + t.canSpawnFarFromPlayer() + " " + t.getWidth() + " " + t.getHeight()
                + " " + t.clientTrackingRange() + " " + t.updateInterval() + " " + t.getDescriptionId() + " " + t.getDescription() + " " + t + " " + t.toShortString();
    }

    static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
