package net.minecraft.world.level.storage.loot.parameters;

/** The stand-in for the game's LootContextParamSets: what each kind of loot is told, and may be (observed: essais' explore Sets). */
public class LootContextParamSets {
    public static final LootContextParamSet EMPTY = of(new LootContextParam<?>[] {});
    public static final LootContextParamSet CHEST = of(new LootContextParam<?>[] {LootContextParams.ORIGIN}, LootContextParams.ATTACKING_ENTITY, LootContextParams.THIS_ENTITY);
    public static final LootContextParamSet COMMAND = of(new LootContextParam<?>[] {LootContextParams.ORIGIN}, LootContextParams.THIS_ENTITY);
    public static final LootContextParamSet SELECTOR = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY});
    public static final LootContextParamSet FISHING = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.TOOL}, LootContextParams.ATTACKING_ENTITY, LootContextParams.THIS_ENTITY);
    public static final LootContextParamSet ENTITY = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.DAMAGE_SOURCE, LootContextParams.THIS_ENTITY}, LootContextParams.DIRECT_ATTACKING_ENTITY, LootContextParams.LAST_DAMAGE_PLAYER, LootContextParams.ATTACKING_ENTITY);
    public static final LootContextParamSet EQUIPMENT = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY});
    public static final LootContextParamSet ARCHAEOLOGY = of(new LootContextParam<?>[] {LootContextParams.ORIGIN}, LootContextParams.THIS_ENTITY);
    public static final LootContextParamSet GIFT = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY});
    public static final LootContextParamSet PIGLIN_BARTER = of(new LootContextParam<?>[] {LootContextParams.THIS_ENTITY});
    public static final LootContextParamSet VAULT = of(new LootContextParam<?>[] {LootContextParams.ORIGIN}, LootContextParams.THIS_ENTITY);
    public static final LootContextParamSet ADVANCEMENT_REWARD = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY});
    public static final LootContextParamSet ADVANCEMENT_ENTITY = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY});
    public static final LootContextParamSet ADVANCEMENT_LOCATION = of(new LootContextParam<?>[] {LootContextParams.BLOCK_STATE, LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY, LootContextParams.TOOL});
    public static final LootContextParamSet BLOCK_USE = of(new LootContextParam<?>[] {LootContextParams.BLOCK_STATE, LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY});
    public static final LootContextParamSet ALL_PARAMS = of(new LootContextParam<?>[] {LootContextParams.BLOCK_STATE, LootContextParams.DIRECT_ATTACKING_ENTITY, LootContextParams.LAST_DAMAGE_PLAYER, LootContextParams.ORIGIN, LootContextParams.ATTACKING_ENTITY, LootContextParams.DAMAGE_SOURCE, LootContextParams.THIS_ENTITY, LootContextParams.BLOCK_ENTITY, LootContextParams.TOOL, LootContextParams.EXPLOSION_RADIUS});
    public static final LootContextParamSet BLOCK = of(new LootContextParam<?>[] {LootContextParams.BLOCK_STATE, LootContextParams.ORIGIN, LootContextParams.TOOL}, LootContextParams.THIS_ENTITY, LootContextParams.BLOCK_ENTITY, LootContextParams.EXPLOSION_RADIUS);
    public static final LootContextParamSet SHEARING = of(new LootContextParam<?>[] {LootContextParams.ORIGIN}, LootContextParams.THIS_ENTITY);
    public static final LootContextParamSet ENCHANTED_DAMAGE = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.DAMAGE_SOURCE, LootContextParams.THIS_ENTITY, LootContextParams.ENCHANTMENT_LEVEL}, LootContextParams.DIRECT_ATTACKING_ENTITY, LootContextParams.ATTACKING_ENTITY);
    public static final LootContextParamSet ENCHANTED_ITEM = of(new LootContextParam<?>[] {LootContextParams.ENCHANTMENT_LEVEL, LootContextParams.TOOL});
    public static final LootContextParamSet ENCHANTED_LOCATION = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY, LootContextParams.ENCHANTMENT_ACTIVE, LootContextParams.ENCHANTMENT_LEVEL});
    public static final LootContextParamSet ENCHANTED_ENTITY = of(new LootContextParam<?>[] {LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY, LootContextParams.ENCHANTMENT_LEVEL});
    public static final LootContextParamSet HIT_BLOCK = of(new LootContextParam<?>[] {LootContextParams.BLOCK_STATE, LootContextParams.ORIGIN, LootContextParams.THIS_ENTITY, LootContextParams.ENCHANTMENT_LEVEL});

    public LootContextParamSets() {}

    private static LootContextParamSet of(LootContextParam<?>[] required, LootContextParam<?>... optional) {
        LootContextParamSet.Builder builder = LootContextParamSet.builder();
        for (LootContextParam<?> param : required) builder.required(param);
        for (LootContextParam<?> param : optional) builder.optional(param);
        return builder.build();
    }
}
