package net.minecraft.world.damagesource;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.phys.Vec3;

/** The stand-in for the game's DamageSources: what harms, by its name: of which type, by whom (observed: probe/WiringProbe). One of no one and nowhere is the same each time. */
public class DamageSources {
    private final Registry<DamageType> damageTypes;
    private final Map<ResourceKey<DamageType>, DamageSource> plain = new HashMap<>();

    public DamageSources(RegistryAccess registry) {
        this.damageTypes = registry.registryOrThrow(Registries.DAMAGE_TYPE);
    }

    private Holder<DamageType> type(ResourceKey<DamageType> type) {
        return damageTypes.getHolderOrThrow(type);
    }

    private DamageSource plain(ResourceKey<DamageType> type) {
        return plain.computeIfAbsent(type, t -> new DamageSource(type(t)));
    }

    private DamageSource source(ResourceKey<DamageType> type, Entity entity) {
        return new DamageSource(type(type), entity);
    }

    private DamageSource source(ResourceKey<DamageType> type, Entity directEntity, Entity causingEntity) {
        return new DamageSource(type(type), directEntity, causingEntity);
    }

    public DamageSource inFire() {
        return plain(DamageTypes.IN_FIRE);
    }

    public DamageSource campfire() {
        return plain(DamageTypes.CAMPFIRE);
    }

    public DamageSource lightningBolt() {
        return plain(DamageTypes.LIGHTNING_BOLT);
    }

    public DamageSource onFire() {
        return plain(DamageTypes.ON_FIRE);
    }

    public DamageSource lava() {
        return plain(DamageTypes.LAVA);
    }

    public DamageSource hotFloor() {
        return plain(DamageTypes.HOT_FLOOR);
    }

    public DamageSource inWall() {
        return plain(DamageTypes.IN_WALL);
    }

    public DamageSource cramming() {
        return plain(DamageTypes.CRAMMING);
    }

    public DamageSource drown() {
        return plain(DamageTypes.DROWN);
    }

    public DamageSource starve() {
        return plain(DamageTypes.STARVE);
    }

    public DamageSource cactus() {
        return plain(DamageTypes.CACTUS);
    }

    public DamageSource fall() {
        return plain(DamageTypes.FALL);
    }

    public DamageSource flyIntoWall() {
        return plain(DamageTypes.FLY_INTO_WALL);
    }

    public DamageSource fellOutOfWorld() {
        return plain(DamageTypes.FELL_OUT_OF_WORLD);
    }

    public DamageSource generic() {
        return plain(DamageTypes.GENERIC);
    }

    public DamageSource magic() {
        return plain(DamageTypes.MAGIC);
    }

    public DamageSource wither() {
        return plain(DamageTypes.WITHER);
    }

    public DamageSource dragonBreath() {
        return plain(DamageTypes.DRAGON_BREATH);
    }

    public DamageSource dryOut() {
        return plain(DamageTypes.DRY_OUT);
    }

    public DamageSource sweetBerryBush() {
        return plain(DamageTypes.SWEET_BERRY_BUSH);
    }

    public DamageSource freeze() {
        return plain(DamageTypes.FREEZE);
    }

    public DamageSource stalagmite() {
        return plain(DamageTypes.STALAGMITE);
    }

    public DamageSource outOfBorder() {
        return plain(DamageTypes.OUTSIDE_BORDER);
    }

    public DamageSource genericKill() {
        return plain(DamageTypes.GENERIC_KILL);
    }

    public DamageSource fallingBlock(Entity by) {
        return source(DamageTypes.FALLING_BLOCK, by);
    }

    public DamageSource anvil(Entity by) {
        return source(DamageTypes.FALLING_ANVIL, by);
    }

    public DamageSource fallingStalactite(Entity by) {
        return source(DamageTypes.FALLING_STALACTITE, by);
    }

    public DamageSource sting(LivingEntity by) {
        return source(DamageTypes.STING, by);
    }

    public DamageSource mobAttack(LivingEntity by) {
        return source(DamageTypes.MOB_ATTACK, by);
    }

    public DamageSource noAggroMobAttack(LivingEntity by) {
        return source(DamageTypes.MOB_ATTACK_NO_AGGRO, by);
    }

    public DamageSource playerAttack(Player by) {
        return source(DamageTypes.PLAYER_ATTACK, by);
    }

    public DamageSource thorns(Entity by) {
        return source(DamageTypes.THORNS, by);
    }

    public DamageSource sonicBoom(Entity by) {
        return source(DamageTypes.SONIC_BOOM, by);
    }

    public DamageSource arrow(AbstractArrow direct, Entity by) {
        return source(DamageTypes.ARROW, direct, by);
    }

    public DamageSource trident(Entity direct, Entity by) {
        return source(DamageTypes.TRIDENT, direct, by);
    }

    public DamageSource mobProjectile(Entity direct, LivingEntity by) {
        return source(DamageTypes.MOB_PROJECTILE, direct, by);
    }

    public DamageSource spit(Entity direct, LivingEntity by) {
        return source(DamageTypes.SPIT, direct, by);
    }

    public DamageSource windCharge(Entity direct, LivingEntity by) {
        return source(DamageTypes.WIND_CHARGE, direct, by);
    }

    public DamageSource thrown(Entity direct, Entity by) {
        return source(DamageTypes.THROWN, direct, by);
    }

    public DamageSource indirectMagic(Entity direct, Entity by) {
        return source(DamageTypes.INDIRECT_MAGIC, direct, by);
    }

    public DamageSource explosion(Explosion explosion) {
        return explosion != null ? explosion(explosion.getDirectSourceEntity(), explosion.getIndirectSourceEntity()) : explosion(null, null);
    }

    public DamageSource explosion(Entity direct, Entity by) {
        return source(by != null && direct != null ? DamageTypes.PLAYER_EXPLOSION : DamageTypes.EXPLOSION, direct, by);
    }

    public DamageSource badRespawnPointExplosion(Vec3 pos) {
        return new DamageSource(type(DamageTypes.BAD_RESPAWN_POINT), pos);
    }
}
