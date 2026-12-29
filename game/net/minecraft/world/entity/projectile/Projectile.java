package net.minecraft.world.entity.projectile;

/**
 * The stand-in for the game's Projectile: one shot or thrown, by whom. One of the mod's flies as its class's tick has it (observed:
 * probe/OwnEntityProbe, essais' explore Own; its aim after Horizon's projectiles).
 */
public abstract class Projectile extends net.minecraft.world.entity.Entity implements net.minecraft.world.entity.TraceableEntity {
    protected Projectile(net.minecraft.world.entity.EntityType<? extends Projectile> entityType, net.minecraft.world.level.Level level) {
        super(entityType, level);
    }

    /** Not the game's: one of Horizon's world's (HorizonEntities). */
    protected Projectile(net.minecraft.world.entity.HorizonFacts facts) {
        super(facts);
    }

    private java.util.UUID ownerUUID;
    private net.minecraft.world.entity.Entity cachedOwner;
    private boolean leftOwner;
    private boolean hasBeenShot;

    /** Observed: no one leaves it as it was. */
    public void setOwner(net.minecraft.world.entity.Entity owner) {
        if (owner == null) return;
        if (horizonThere() && !horizonAlone()) net.minecraft.world.entity.HorizonEntities.did("setowner " + horizonKey() + " " + (owner.horizonThere() && !owner.horizonAlone() ? owner.horizonKey() : "-"));
        ownerUUID = owner.getUUID();
        cachedOwner = owner;
    }

    /** Who shot it: Horizon's own answer for one of its world's; null for no one known. */
    @Override
    public net.minecraft.world.entity.Entity getOwner() {
        if (entityData == null) return horizonOwner();
        if (cachedOwner != null && !cachedOwner.isRemoved()) return cachedOwner;
        if (ownerUUID == null || !(level() instanceof net.minecraft.server.level.ServerLevel)) return null;
        cachedOwner = net.minecraft.world.entity.HorizonEntities.byUuid(ownerUUID);
        return cachedOwner;
    }

    public net.minecraft.world.entity.Entity getEffectSource() {
        net.minecraft.world.entity.Entity owner = getOwner();
        return owner == null ? this : owner;
    }

    protected boolean ownedBy(net.minecraft.world.entity.Entity entity) {
        return entity.getUUID().equals(ownerUUID);
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        if (ownerUUID != null) compound.putUUID("Owner", ownerUUID);
        if (leftOwner) compound.putBoolean("LeftOwner", true);
        compound.putBoolean("HasBeenShot", hasBeenShot);
    }

    @Override
    protected void readAdditionalSaveData(net.minecraft.nbt.CompoundTag compound) {
        if (compound.hasUUID("Owner")) {
            ownerUUID = compound.getUUID("Owner");
            cachedOwner = null;
        }
        leftOwner = compound.getBoolean("LeftOwner");
        hasBeenShot = compound.getBoolean("HasBeenShot");
    }

    @Override
    public void tick() {
        if (!hasBeenShot) {
            gameEvent(net.minecraft.world.level.gameevent.GameEvent.PROJECTILE_SHOOT, getOwner());
            hasBeenShot = true;
        }
        if (!leftOwner) leftOwner = checkLeftOwner();
        super.tick();
    }

    /** Observed: once neither its owner nor what rides with it is within a block of its way. */
    private boolean checkLeftOwner() {
        net.minecraft.world.entity.Entity owner = getOwner();
        if (owner == null) return true;
        for (net.minecraft.world.entity.Entity e : level().getEntities(this, getBoundingBox().expandTowards(getDeltaMovement()).inflate(1.0), e -> !e.isSpectator() && e.isPickable())) {
            if (e.getRootVehicle() == owner.getRootVehicle()) return false;
        }
        return true;
    }

    /** That way, of that length, each part off by a triangle's noise. */
    public net.minecraft.world.phys.Vec3 getMovementToShoot(double x, double y, double z, float velocity, float inaccuracy) {
        double off = 0.0172275 * inaccuracy;
        return new net.minecraft.world.phys.Vec3(x, y, z).normalize().add(random.triangle(0.0, off), random.triangle(0.0, off), random.triangle(0.0, off)).scale(velocity);
    }

    private static float degrees(double y, double x) {
        return (float) (net.minecraft.util.Mth.atan2(y, x) * 180.0F / (float) Math.PI);
    }

    public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
        net.minecraft.world.phys.Vec3 way = getMovementToShoot(x, y, z, velocity, inaccuracy);
        setDeltaMovement(way);
        hasImpulse = true;
        setYRot(degrees(way.x, way.z));
        setXRot(degrees(way.y, way.horizontalDistance()));
        yRotO = getYRot();
        xRotO = getXRot();
    }

    /** From how one is turned (x its pitch, y its yaw, z added to its pitch for the height alone), with how it goes itself. */
    public void shootFromRotation(net.minecraft.world.entity.Entity shooter, float x, float y, float z, float velocity, float inaccuracy) {
        float rad = (float) Math.PI / 180.0F;
        float dx = -net.minecraft.util.Mth.sin(y * rad) * net.minecraft.util.Mth.cos(x * rad);
        float dy = -net.minecraft.util.Mth.sin((x + z) * rad);
        float dz = net.minecraft.util.Mth.cos(y * rad) * net.minecraft.util.Mth.cos(x * rad);
        shoot(dx, dy, dz, velocity, inaccuracy);
        net.minecraft.world.phys.Vec3 own = shooter.getKnownMovement();
        setDeltaMovement(getDeltaMovement().add(own.x, shooter.onGround() ? 0.0 : own.y, own.z));
    }

    /** What it meets turns it, once each, or takes it. */
    protected ProjectileDeflection hitTargetOrDeflectSelf(net.minecraft.world.phys.HitResult hitResult) {
        if (hitResult instanceof net.minecraft.world.phys.EntityHitResult hit && hitResult.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) {
            net.minecraft.world.entity.Entity met = hit.getEntity();
            ProjectileDeflection turned = met.deflection(this);
            if (turned != ProjectileDeflection.NONE) {
                if (met != lastDeflectedBy && deflect(turned, met, getOwner(), false)) lastDeflectedBy = met;
                return turned;
            }
        }
        onHit(hitResult);
        return ProjectileDeflection.NONE;
    }

    private net.minecraft.world.entity.Entity lastDeflectedBy;

    public boolean deflect(ProjectileDeflection deflection, net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.Entity owner, boolean deflectedByPlayer) {
        if (!level().isClientSide()) {
            deflection.deflect(this, entity, random);
            setOwner(owner);
            onDeflection(entity, deflectedByPlayer);
        }
        return true;
    }

    protected void onDeflection(net.minecraft.world.entity.Entity entity, boolean deflectedByPlayer) {}

    public float getPickRadius() {
        return isPickable() ? 1.0F : 0.0F;
    }

    /** What it meets. Not modelled: what it hits of the game's that turns back (a ghast's fireball). */
    protected void onHit(net.minecraft.world.phys.HitResult result) {
        if (result instanceof net.minecraft.world.phys.EntityHitResult entity && result.getType() == net.minecraft.world.phys.HitResult.Type.ENTITY) {
            onHitEntity(entity);
            level().gameEvent(net.minecraft.world.level.gameevent.GameEvent.PROJECTILE_LAND, result.getLocation(), net.minecraft.world.level.gameevent.GameEvent.Context.of(this, null));
        } else if (result instanceof net.minecraft.world.phys.BlockHitResult block && result.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
            onHitBlock(block);
            net.minecraft.core.BlockPos pos = block.getBlockPos();
            level().gameEvent(net.minecraft.world.level.gameevent.GameEvent.PROJECTILE_LAND, pos, net.minecraft.world.level.gameevent.GameEvent.Context.of(this, level().getBlockState(pos)));
        }
    }

    protected void onHitEntity(net.minecraft.world.phys.EntityHitResult result) {}

    protected void onHitBlock(net.minecraft.world.phys.BlockHitResult result) {
        net.minecraft.world.level.block.state.BlockState state = level().getBlockState(result.getBlockPos());
        state.onProjectileHit(level(), state, result, this);
    }

    /** Not its owner, nor what rides with it, before it left them (observed). */
    protected boolean canHitEntity(net.minecraft.world.entity.Entity target) {
        if (!target.canBeHitByProjectile()) return false;
        net.minecraft.world.entity.Entity owner = getOwner();
        return owner == null || leftOwner || !owner.isPassengerOfSameVehicle(target);
    }

    protected void updateRotation() {
        net.minecraft.world.phys.Vec3 way = getDeltaMovement();
        setXRot(lerpRotation(xRotO, degrees(way.y, way.horizontalDistance())));
        setYRot(lerpRotation(yRotO, degrees(way.x, way.z)));
    }

    /** A fifth of the way, the shortest round. */
    protected static float lerpRotation(float currentRotation, float targetRotation) {
        while (targetRotation - currentRotation < -180.0F) currentRotation -= 360.0F;
        while (targetRotation - currentRotation >= 180.0F) currentRotation += 360.0F;
        return net.minecraft.util.Mth.lerp(0.2F, currentRotation, targetRotation);
    }

    /** Observed: one of a kind that is turned back may be pointed at (a ghast's fireball): Horizon's own answer. */
    @Override
    public boolean isPickable() {
        return super.isPickable();
    }

    @Override
    public void lerpMotion(double x, double y, double z) {
        setDeltaMovement(x, y, z);
        if (xRotO != 0.0F || yRotO != 0.0F) return;
        double flat = Math.sqrt(x * x + z * z);
        setXRot(degrees(y, flat));
        setYRot(degrees(x, z));
        xRotO = getXRot();
        yRotO = getYRot();
        moveTo(getX(), getY(), getZ(), getYRot(), getXRot());
    }

    /** As who threw it may: any player where they may, no one's always, a mob's where mobs may change the world (Horizon's projectiles). */
    @Override
    public boolean mayInteract(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) {
        net.minecraft.world.entity.Entity owner = getOwner();
        return owner instanceof net.minecraft.world.entity.player.Player ? owner.mayInteract(level, pos) : owner == null || net.neoforged.neoforge.event.EventHooks.canEntityGrief(level, owner);
    }
}
