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
    public static class Builder<T extends Entity> {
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
            return new EntityType<>(this);
        }
    }
}
