package net.minecraft.world.level.storage.loot.parameters;

/** The stand-in for the game's LootContextParams: the parameters a mod names, each under the game's name (observed). */
public class LootContextParams {
    public static final LootContextParam<net.minecraft.world.level.block.entity.BlockEntity> BLOCK_ENTITY =
            new LootContextParam<>(net.minecraft.resources.ResourceLocation.withDefaultNamespace("block_entity"));
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final LootContextParam<net.minecraft.world.entity.Entity> THIS_ENTITY = named("this_entity");
    public static final LootContextParam<net.minecraft.world.entity.player.Player> LAST_DAMAGE_PLAYER = named("last_damage_player");
    public static final LootContextParam<net.minecraft.world.damagesource.DamageSource> DAMAGE_SOURCE = named("damage_source");
    public static final LootContextParam<net.minecraft.world.entity.Entity> ATTACKING_ENTITY = named("attacking_entity");
    public static final LootContextParam<net.minecraft.world.entity.Entity> DIRECT_ATTACKING_ENTITY = named("direct_attacking_entity");
    public static final LootContextParam<net.minecraft.world.phys.Vec3> ORIGIN = named("origin");
    public static final LootContextParam<net.minecraft.world.level.block.state.BlockState> BLOCK_STATE = named("block_state");
    public static final LootContextParam<net.minecraft.world.item.ItemStack> TOOL = named("tool");
    public static final LootContextParam<java.lang.Float> EXPLOSION_RADIUS = named("explosion_radius");
    public static final LootContextParam<java.lang.Integer> ENCHANTMENT_LEVEL = named("enchantment_level");
    public static final LootContextParam<java.lang.Boolean> ENCHANTMENT_ACTIVE = named("enchantment_active");

    public LootContextParams() {}

    private static <T> LootContextParam<T> named(String id) {
        return new LootContextParam<>(net.minecraft.resources.ResourceLocation.withDefaultNamespace(id));
    }
}
