package net.minecraft.world.item;

/** The stand-in for the game's SpawnEggItem: what comes out of it (observed: each of the game's is named for its own, essais' explore Potions). */
public class SpawnEggItem extends Item {
    private final net.minecraft.world.entity.EntityType<?> defaultType;

    public SpawnEggItem(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> defaultType, int backgroundColor, int highlightColor, Item.Properties properties) {
        super(properties);
        this.defaultType = defaultType;
    }

    /** One of the game's, whose kind its id says (HorizonRegistries). */
    SpawnEggItem(Item.Properties properties) {
        super(properties);
        this.defaultType = null;
    }

    /** Not the game's: whether an id is one of the game's eggs'. */
    public static boolean horizonEgg(String id) {
        return id.startsWith("minecraft:") && id.endsWith("_spawn_egg");
    }

    public static Item horizonOf(Item.Properties properties) {
        return new SpawnEggItem(properties);
    }

    protected net.minecraft.world.entity.EntityType<?> getDefaultType() {
        if (defaultType != null) return defaultType;
        String id = String.valueOf(horizonId());
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.parse(id.substring(0, id.length() - "_spawn_egg".length())));
    }

    /** What its data say ("entity_data", its id), else its own. */
    public net.minecraft.world.entity.EntityType<?> getType(ItemStack stack) {
        for (net.minecraft.core.component.DataComponentType<?> type : stack.getComponents().keySet()) {
            if (String.valueOf(net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type)).equals("minecraft:entity_data")
                    && stack.get(type) instanceof net.minecraft.core.component.HorizonCarried carried && carried.data() instanceof net.minecraft.nbt.CompoundTag data && data.get("id") instanceof net.minecraft.nbt.StringTag id) {
                net.minecraft.world.entity.EntityType<?> said = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(net.minecraft.resources.ResourceLocation.parse(id.getAsString())).orElse(null);
                if (said != null) return said;
            }
        }
        return getDefaultType();
    }

    /** What comes out where one uses it is Horizon's to do. */
    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext context) {
        throw new UnsupportedOperationException("using a spawn egg is the game's own, Horizon's to do (horizon-port-neoforge)");
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        throw new UnsupportedOperationException("using a spawn egg is the game's own, Horizon's to do (horizon-port-neoforge)");
    }

    /** Its being's (observed: LoadProbe). */
    @Override
    public net.minecraft.world.flag.FeatureFlagSet requiredFeatures() {
        return getDefaultType().requiredFeatures();
    }
}
