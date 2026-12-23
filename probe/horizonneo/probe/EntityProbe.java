package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageEffects;
import net.minecraft.world.damagesource.DamageScaling;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DeathMessageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.EntityGetter;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Entities a mod makes and holds, before the world has them: an item on the ground, a player it acts as; what harms, how it is counted, and
 * the events of all that; how a level is asked for entities; a ray's and a shape's context. What is in the world is Horizon's own, asked of
 * it: essais' explore Entities, Players, Shields, Kinds and Pops say what was seen of the game's.
 */
final class EntityProbe {
    private EntityProbe() {}

    private static void say(String what, Supplier<Object> asked) {
        Object answer;
        try {
            answer = asked.get();
        } catch (RuntimeException e) {
            answer = "threw " + e.getClass().getSimpleName() + " " + e.getMessage();
        }
        Object told = answer;
        p("entity " + what, () -> told);
    }

    private static ItemStack stack(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(id)), count);
    }

    static final String[] TAGS = {"BYPASSES_SHIELD", "IS_FIRE"};

    static void run() {
        ServerLevel level = GameProbe.level();
        say("modes", () -> {
            StringBuilder b = new StringBuilder();
            for (GameType t : GameType.values()) b.append(t).append(' ').append(t.getId()).append(' ').append(t.getName()).append(' ').append(t.getSerializedName()).append(' ').append(t.isBlockPlacingRestricted()).append(t.isCreative()).append(t.isSurvival()).append(' ');
            return b;
        });
        say("harms", () -> {
            StringBuilder b = new StringBuilder();
            for (DamageEffects e : DamageEffects.values()) b.append(e).append(' ').append(e.getSerializedName()).append(' ');
            for (DamageScaling e : DamageScaling.values()) b.append(e).append(' ').append(e.getSerializedName()).append(' ');
            for (DeathMessageType e : DeathMessageType.values()) b.append(e).append(' ').append(e.getSerializedName()).append(' ');
            for (DamageContainer.Reduction r : DamageContainer.Reduction.values()) b.append(r).append(' ');
            for (TriState t : TriState.values()) b.append(t).append(t.isTrue()).append(t.isDefault()).append(t.isFalse()).append(' ');
            for (Entity.RemovalReason r : Entity.RemovalReason.values()) b.append(r).append(r.shouldDestroy()).append(r.shouldSave()).append(' ');
            return b;
        });
        say("harm types", () -> new DamageType("a", 0.5F) + " " + new DamageType("a", 0.5F, DamageEffects.BURNING) + " " + new DamageType("a", DamageScaling.NEVER, 1) + " " + new DamageType("a", DamageScaling.ALWAYS, 1, DamageEffects.THORNS) + " "
                + new DamageType("a", 0.5F).equals(new DamageType("a", 0.5F)));
        say("keys", () -> DamageTypes.IN_FIRE + " " + DamageTypes.MOB_ATTACK_NO_AGGRO + " " + DamageTypes.GENERIC_KILL + " " + net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD + " " + net.minecraft.tags.DamageTypeTags.CAN_BREAK_ARMOR_STAND + " "
                + net.minecraft.tags.DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES);
        items(level);
        harm(level);
        events(level);
        getters(level);
        contexts(level);
        fakes(level);
    }

    /** What a mod asks of an item it is about to drop. */
    private static void items(ServerLevel level) {
        ItemEntity item = new ItemEntity(level, 1.5, 100.25, -2.75, stack("dirt", 5));
        say("item", () -> item.position() + " " + item.getBoundingBox() + " " + item.getEyeHeight() + " " + item.getEyePosition() + " " + item.getDeltaMovement().y + " " + (Math.abs(item.getDeltaMovement().x) <= 0.1) + " " + item.getXRot() + " "
                + (item.getYRot() >= 0 && item.getYRot() < 360) + " " + ItemEntity.EYE_HEIGHT);
        say("item is", () -> item.getType() + " " + item.isAlive() + " " + item.isRemoved() + " " + item.getRemovalReason() + " " + item.tickCount + " " + item.getAge() + " " + item.lifespan + " " + item.hasPickUpDelay() + " " + item.getOwner() + " " + item.getTarget()
                + " " + item.getSoundSource() + " " + item.isAttackable() + " " + item.getRemainingFireTicks() + " " + item.isOnFire() + " " + item.fireImmune() + " " + item.isSpectator() + " " + item.isShiftKeyDown() + " " + item.isInWater() + " " + item.onGround());
        say("item's name", () -> item.getName().equals(item.getItem().getItem().getDescription()) + " " + item.hasCustomName() + " " + item.getCustomName() + " " + item.getScoreboardName().equals(item.getUUID().toString()) + " " + item.getUUID().version() + " " + item.getUUID().variant());
        say("item's text", () -> item.toString().replaceAll("'[^']*'/-?\\d+", "NAME").replaceAll("l='[^']*'", "LEVEL"));
        say("item's delays", () -> {
            StringBuilder b = new StringBuilder();
            item.setDefaultPickUpDelay();
            b.append(item.hasPickUpDelay());
            item.setNoPickUpDelay();
            b.append(item.hasPickUpDelay());
            item.setPickUpDelay(1);
            b.append(item.hasPickUpDelay());
            item.setPickUpDelay(-1);
            b.append(item.hasPickUpDelay());
            item.setNeverPickUp();
            return b.append(item.hasPickUpDelay());
        });
        say("item's stack", () -> {
            ItemStack a = stack("stone", 1), b = stack("coal", 2);
            ItemEntity e = new ItemEntity(level, 0, 0, 0, a);
            boolean same = e.getItem() == a;
            e.setItem(b);
            return same + " " + (e.getItem() == b) + " " + new ItemEntity(level, 0, 0, 0, stack("netherite_ingot", 1)).fireImmune();
        });
        say("item seven", () -> {
            ItemEntity e = new ItemEntity(level, 1, 2, 3, stack("stone", 1), 0.5, 0.25, -0.5);
            return e.getDeltaMovement() + " " + e.position();
        });
        say("item of its type", () -> {
            ItemEntity e = new ItemEntity(net.minecraft.world.entity.EntityType.ITEM, level);
            return e.position() + " " + e.getItem().isEmpty() + " " + e.getDeltaMovement() + " " + e.getBoundingBox() + " " + (net.minecraft.world.entity.EntityType.ITEM.create(level) instanceof ItemEntity) + " " + net.minecraft.world.entity.EntityType.ITEM.tryCast(e).equals(e)
                    + " " + net.minecraft.world.entity.EntityType.ARMOR_STAND.tryCast(e);
        });
        say("item moved", () -> {
            StringBuilder b = new StringBuilder();
            item.setPos(4.5, 101, 6.5);
            b.append(item.position()).append(item.getBoundingBox()).append(item.blockPosition()).append(item.chunkPosition()).append(item.getBlockX()).append(item.getX(0.5)).append(' ').append(item.getY(0.5)).append(' ').append(item.getZ(1));
            item.moveTo(4, 101.5, 6, 370, 95);
            b.append(item.position()).append(item.getYRot()).append(' ').append(item.getXRot());
            item.moveTo(new BlockPos(1, 2, 3), 10, 20);
            b.append(item.position()).append(item.getYRot()).append(' ').append(item.getXRot());
            item.setYRot(Float.NaN);
            item.setXRot(Float.POSITIVE_INFINITY);
            b.append(item.getYRot()).append(' ').append(item.getXRot()).append(' ').append(item.getDirection()).append(item.getLookAngle());
            item.setDeltaMovement(1, 2, 3);
            item.addDeltaMovement(new Vec3(0.5, 0, 0));
            item.push(0, 1, 0);
            b.append(item.getDeltaMovement()).append(item.hasImpulse);
            item.setPosRaw(7, 8, 9);
            return b.append(item.position()).append(item.getBoundingBox());
        });
        java.util.Random random = new java.util.Random(11);
        for (int i = 0; i < 40; i++) {
            double x = random.nextDouble() * 200 - 100, y = random.nextDouble() * 300, z = random.nextDouble() * 200 - 100, u = random.nextDouble() * 200 - 100, v = random.nextDouble() * 300, w = random.nextDouble() * 200 - 100;
            say("far " + i, () -> {
                ItemEntity a = new ItemEntity(level, x, y, z, stack("stone", 1)), b = new ItemEntity(level, u, v, w, stack("stone", 1));
                return a.distanceTo(b) + " " + a.distanceToSqr(b) + " " + a.distanceToSqr(u, v, w) + " " + a.distanceToSqr(b.position()) + " " + a.getBoundingBox() + " " + a.getEyeY();
            });
        }
        for (float s : new float[] {0.99F, 0.05F, 0.049F, 2.55F, -1F, 1000F, 0F}) {
            say("burns " + s, () -> {
                ItemEntity e = new ItemEntity(level, 0, 0, 0, stack("stone", 1));
                e.igniteForSeconds(s);
                int first = e.getRemainingFireTicks();
                e.igniteForTicks(10);
                int second = e.getRemainingFireTicks();
                e.setRemainingFireTicks(7);
                boolean on = e.isOnFire();
                e.clearFire();
                return first + " " + second + " " + e.getRemainingFireTicks() + " " + on + " " + e.isOnFire();
            });
        }
        say("item harmed", () -> {
            DamageSource source = new DamageSource(type(level, "generic"));
            StringBuilder b = new StringBuilder();
            for (float amount : new float[] {1, 4.5F, 5, 0.5F}) {
                ItemEntity e = new ItemEntity(level, 0, 0, 0, stack("stone", 1));
                b.append(e.hurt(source, amount)).append(e.isRemoved()).append(e.hurt(source, 2)).append(e.isRemoved()).append(e.getRemovalReason()).append(' ');
            }
            ItemEntity tough = new ItemEntity(level, 0, 0, 0, stack("netherite_ingot", 1));
            DamageSource fire = new DamageSource(type(level, "in_fire"));
            return b.append(tough.isInvulnerableTo(fire)).append(tough.isInvulnerableTo(source)).append(item.isInvulnerableTo(fire));
        });
        say("item gone", () -> {
            ItemEntity e = new ItemEntity(level, 0, 0, 0, stack("stone", 1));
            e.discard();
            boolean added = level.addFreshEntity(e);
            return e.isRemoved() + " " + e.isAlive() + " " + e.getRemovalReason() + " " + added + " " + e.equals(e) + " " + e.equals(item) + " " + (e.hashCode() == e.getId()) + " " + e.getPassengers() + " " + e.getVehicle() + " " + e.isPassenger() + " " + e.isVehicle() + " "
                    + e.getControllingPassenger() + " " + e.getRootVehicle().equals(e) + " " + item.canUsePortal(false) + " " + item.canUsePortal(true) + " " + e.canUsePortal(true);
        });
    }

    private static Holder<DamageType> type(ServerLevel level, String name) {
        return level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.withDefaultNamespace(name)));
    }

    private static final Vec3 AT = new Vec3(1, 2, 3);

    private static void harm(ServerLevel level) {
        for (String name : new String[] {"generic", "arrow", "in_fire", "fall", "bad_respawn_point"}) {
            say("harm " + name, () -> {
                Holder<DamageType> type = type(level, name);
                DamageSource s = new DamageSource(type, AT);
                return s + " " + s.getMsgId() + " " + s.getFoodExhaustion() + " " + s.isDirect() + " " + s.getEntity() + " " + s.getDirectEntity() + " " + s.getSourcePosition() + " " + s.sourcePositionRaw() + " " + s.scalesWithDifficulty() + " " + s.isCreativePlayer() + " "
                        + s.is(type.unwrapKey().orElseThrow()) + " " + s.is(net.minecraft.tags.DamageTypeTags.IS_FIRE) + " " + s.is(net.minecraft.tags.DamageTypeTags.BYPASSES_SHIELD) + " " + s.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE) + " " + type.value() + " "
                        + (s.typeHolder() == type) + " " + (s.type() == type.value());
            });
        }
        say("harm of none", () -> level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.parse("probe:none"))));
        say("harm by", () -> {
            ItemEntity a = new ItemEntity(level, 1, 2, 3, stack("stone", 1)), b = new ItemEntity(level, 4, 5, 6, stack("stone", 1));
            Holder<DamageType> type = type(level, "arrow");
            DamageSource one = new DamageSource(type, a), two = new DamageSource(type, a, b), three = new DamageSource(type, a, b, AT), none = new DamageSource(type);
            StringBuilder s = new StringBuilder();
            for (DamageSource d : new DamageSource[] {one, two, three, none}) s.append(d.isDirect()).append(d.getEntity() == a).append(d.getEntity() == b).append(d.getDirectEntity() == a).append(d.getSourcePosition()).append(d.sourcePositionRaw()).append(d.scalesWithDifficulty()).append(' ');
            return s;
        });
        java.util.Random random = new java.util.Random(3);
        for (int i = 0; i < 30; i++) {
            long seed = random.nextLong();
            say("container " + i, () -> {
                java.util.Random r = new java.util.Random(seed);
                DamageContainer c = new DamageContainer(new DamageSource(type(level, "generic")), r.nextInt(40) / 2F);
                StringBuilder b = new StringBuilder();
                DamageContainer.Reduction[] all = DamageContainer.Reduction.values();
                for (int n = 0; n < 8; n++) {
                    DamageContainer.Reduction which = all[r.nextInt(all.length)];
                    float amount = r.nextInt(20) / 2F - 2;
                    switch (r.nextInt(5)) {
                        case 0 -> c.addModifier(which, (k, v) -> v * 2 + amount);
                        case 1 -> c.setNewDamage(amount * 3);
                        case 2 -> c.setPostAttackInvulnerabilityTicks((int) amount);
                        default -> c.setReduction(which, amount);
                    }
                    b.append(c.getOriginalDamage()).append(' ').append(c.getNewDamage()).append(' ').append(c.getReduction(which)).append(' ').append(c.getPostAttackInvulnerabilityTicks()).append(" | ");
                }
                return b;
            });
        }
    }

    private static FakePlayer fake(ServerLevel level) {
        return new FakePlayer(level, new com.mojang.authlib.GameProfile(new UUID(7, 9), "Someone"));
    }

    private static void events(ServerLevel level) {
        FakePlayer who = fake(level);
        java.util.Random random = new java.util.Random(4);
        for (int i = 0; i < 40; i++) {
            long seed = random.nextLong();
            say("shield " + i, () -> {
                java.util.Random r = new java.util.Random(seed);
                DamageContainer c = new DamageContainer(new DamageSource(type(level, "arrow"), AT), r.nextInt(40) / 2F);
                LivingShieldBlockEvent e = new LivingShieldBlockEvent(who, c, r.nextBoolean());
                StringBuilder b = new StringBuilder();
                for (int n = 0; n < 8; n++) {
                    float amount = r.nextInt(40) / 2F - 4;
                    switch (r.nextInt(5)) {
                        case 0 -> e.setBlocked(r.nextBoolean());
                        case 1 -> e.setBlockedDamage(amount);
                        case 2 -> e.setShieldDamage(amount);
                        case 3 -> c.setNewDamage(amount);
                        default -> c.setBlockedDamage(e);
                    }
                    b.append(e.getBlocked()).append(e.getOriginalBlock()).append(' ').append(e.getBlockedDamage()).append(' ').append(e.getOriginalBlockedDamage()).append(' ').append(e.shieldDamage()).append(' ').append(c.getNewDamage()).append(' ')
                            .append(c.getBlockedDamage()).append(' ').append(c.getShieldDamage()).append(" | ");
                }
                return b.append(e.getDamageContainer() == c).append(e.getDamageSource() == c.getSource()).append(e.getEntity() == who).append(e.isCanceled());
            });
        }
        say("shield asked", () -> {
            DamageContainer c = new DamageContainer(new DamageSource(type(level, "arrow"), AT), 10);
            LivingShieldBlockEvent yes = CommonHooks.onDamageBlock(who, c, true), no = CommonHooks.onDamageBlock(who, c, false);
            return yes.getBlocked() + " " + yes.getBlockedDamage() + " " + no.getBlocked() + " " + no.getOriginalBlock() + " " + no.getBlockedDamage() + " " + c.getNewDamage() + " " + c.getBlockedDamage() + " " + (yes.getDamageContainer() == c);
        });
        say("events", () -> {
            ItemEntity item = new ItemEntity(level, 1, 2, 3, stack("stone", 1));
            DamageSource s = new DamageSource(type(level, "generic"));
            StringBuilder b = new StringBuilder();
            EntityTeleportEvent t = new EntityTeleportEvent(item, 4, 5, 6);
            t.setTargetX(7);
            t.setTargetZ(8);
            item.setPos(0, 1, 0);
            b.append(t.getTarget()).append(t.getPrev()).append(t.getPrevX()).append(t.getPrevY()).append(t.getPrevZ()).append(t.getTargetY()).append(t.isCanceled());
            t.setCanceled(true);
            b.append(t.isCanceled()).append(t.getEntity() == item).append(' ');
            EntityJoinLevelEvent j = new EntityJoinLevelEvent(item, level), loaded = new EntityJoinLevelEvent(item, level, true);
            b.append(j.loadedFromDisk()).append(loaded.loadedFromDisk()).append(j.getLevel() == level).append(' ');
            EntityInvulnerabilityCheckEvent v = new EntityInvulnerabilityCheckEvent(item, s, true);
            v.setInvulnerable(false);
            b.append(v.isInvulnerable()).append(v.getOriginalInvulnerability()).append(v.getSource() == s).append(' ');
            LivingFallEvent f = new LivingFallEvent(who, 5, 0.5F);
            f.setDistance(3);
            f.setDamageMultiplier(2);
            b.append(f.getDistance()).append(f.getDamageMultiplier()).append(f.getEntity() == who).append(' ');
            DamageContainer c = new DamageContainer(s, 4);
            LivingIncomingDamageEvent d = new LivingIncomingDamageEvent(who, c);
            d.setAmount(3);
            d.setInvulnerabilityTicks(5);
            d.addReductionModifier(DamageContainer.Reduction.ARMOR, (k, x) -> x + 1);
            c.setReduction(DamageContainer.Reduction.ARMOR, 1);
            b.append(d.getAmount()).append(d.getOriginalAmount()).append(d.getSource() == s).append(d.getContainer() == c).append(c.getPostAttackInvulnerabilityTicks()).append(c.getNewDamage()).append(' ');
            b.append(new LivingDeathEvent(who, s).getSource() == s).append(' ');
            return b;
        });
        say("player events", () -> {
            StringBuilder b = new StringBuilder();
            var stone = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace("stone")).defaultBlockState();
            for (BlockPos at : new BlockPos[] {new BlockPos(1, 2, 3), null}) {
                PlayerEvent.BreakSpeed s = new PlayerEvent.BreakSpeed(who, stone, 2.5F, at);
                s.setNewSpeed(3);
                b.append(s.getOriginalSpeed()).append(s.getNewSpeed()).append(s.getPosition()).append(s.getState() == stone).append(s.getEntity() == who).append(' ');
            }
            b.append(new PlayerEvent.PlayerRespawnEvent(who, true).isEndConquered()).append(new PlayerEvent.PlayerLoggedInEvent(who).getEntity() == who).append(new PlayerEvent.PlayerLoggedOutEvent(who).getEntity() == who).append(' ');
            PlayerEvent.PlayerChangedDimensionEvent moved = new PlayerEvent.PlayerChangedDimensionEvent(who, net.minecraft.world.level.Level.OVERWORLD, net.minecraft.world.level.Level.END);
            b.append(moved.getFrom()).append(moved.getTo()).append(new PlayerEvent.StartTracking(who, who).getTarget() == who).append(' ');
            var hit = new net.minecraft.world.phys.BlockHitResult(AT, Direction.EAST, new BlockPos(1, 2, 3), false);
            PlayerInteractEvent.RightClickBlock r = new PlayerInteractEvent.RightClickBlock(who, net.minecraft.world.InteractionHand.OFF_HAND, new BlockPos(1, 2, 3), hit);
            b.append(r.getUseBlock()).append(r.getUseItem()).append(r.getHitVec() == hit).append(r.getCancellationResult()).append(r.getHand()).append(r.getPos()).append(r.getFace()).append(r.getItemStack().isEmpty()).append(r.getSide()).append(r.getLevel() == level).append(' ');
            r.setUseBlock(TriState.TRUE);
            r.setCancellationResult(net.minecraft.world.InteractionResult.FAIL);
            r.setCanceled(false);
            b.append(r.getUseBlock()).append(r.getUseItem()).append(r.isCanceled());
            r.setCanceled(true);
            b.append(r.getUseBlock()).append(r.getUseItem()).append(r.isCanceled()).append(r.getCancellationResult()).append(' ');
            BlockEvent.BreakEvent broken = new BlockEvent.BreakEvent(level, new BlockPos(1, 2, 3), stone, who);
            b.append(broken.isCanceled()).append(broken.getPlayer() == who).append(broken.getPos()).append(broken.getState() == stone).append(broken.getLevel() == level).append(' ');
            List<ItemEntity> drops = new ArrayList<>();
            ItemStack tool = stack("stick", 1);
            BlockDropsEvent dropped = new BlockDropsEvent(level, new BlockPos(1, 2, 3), stone, null, drops, who, tool);
            dropped.setDroppedExperience(4);
            b.append(dropped.getDrops() == drops).append(dropped.getBreaker() == who).append(dropped.getTool() == tool).append(dropped.getBlockEntity()).append(dropped.getDroppedExperience()).append(dropped.isCanceled());
            return b;
        });
    }

    /** A level that says what it is asked. */
    private static void getters(ServerLevel level) {
        ItemEntity live = new ItemEntity(level, 1, 0, 0, stack("stone", 1)), gone = new ItemEntity(level, 2, 0, 0, stack("stone", 1));
        gone.discard();
        ItemEntity ghost = new ItemEntity(level, 3, 0, 0, stack("stone", 1)) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        };
        FakePlayer near = fake(level), far = fake(level), watching = new FakePlayer(level, new com.mojang.authlib.GameProfile(new UUID(1, 2), "Other")) {
            @Override
            public boolean isSpectator() {
                return true;
            }
        }, creative = new FakePlayer(level, new com.mojang.authlib.GameProfile(new UUID(3, 4), "Third")) {
            @Override
            public boolean isCreative() {
                return true;
            }
        };
        near.setPosRaw(0, 0, 5);
        far.setPosRaw(0, 0, 50);
        watching.setPosRaw(0, 0, 1);
        creative.setPosRaw(0, 0, 3);
        StringBuilder asked = new StringBuilder();
        EntityGetter getter = new EntityGetter() {
            @Override
            public List<Entity> getEntities(Entity entity, AABB area, Predicate<? super Entity> predicate) {
                asked.append("any ").append(entity == live).append(area.minX).append(predicate.test(live)).append(predicate.test(gone)).append(predicate.test(ghost)).append(' ');
                return List.of();
            }

            @Override
            public <T extends Entity> List<T> getEntities(EntityTypeTest<Entity, T> test, AABB bounds, Predicate<? super T> predicate) {
                asked.append(test.getBaseClass().getSimpleName()).append(' ');
                for (Entity e : new Entity[] {live, gone, ghost, near}) {
                    T cast = test.tryCast(e);
                    asked.append(cast == null ? "-" : String.valueOf(predicate.test(cast)));
                }
                asked.append(' ');
                return List.of();
            }

            @Override
            public List<? extends Player> players() {
                return List.of(far, watching, near, creative);
            }
        };
        say("asked", () -> {
            AABB box = new AABB(0, 0, 0, 1, 1, 1);
            getter.getEntitiesOfClass(ItemEntity.class, box);
            getter.getEntitiesOfClass(LivingEntity.class, box);
            getter.getEntitiesOfClass(Entity.class, box, e -> true);
            getter.getEntities(live, box);
            getter.getEntities(null, box);
            return asked;
        });
        say("nearest", () -> {
            StringBuilder b = new StringBuilder();
            for (double most : new double[] {-1, 2, 5, 5.0001, 100}) {
                for (Player found : new Player[] {getter.getNearestPlayer(0, 0, 0, most, false), getter.getNearestPlayer(0, 0, 0, most, true), getter.getNearestPlayer(0, 0, 0, most, null), getter.getNearestPlayer(live, most)}) {
                    b.append(found == null ? "none" : found == near ? "near" : found == far ? "far" : found == watching ? "watching" : "creative").append(' ');
                }
            }
            return b.append(getter.getPlayerByUUID(new UUID(3, 4)) == creative).append(getter.getPlayerByUUID(new UUID(9, 9)));
        });
        say("selectors", () -> {
            StringBuilder b = new StringBuilder();
            for (Entity e : new Entity[] {live, gone, ghost, near, watching, creative}) {
                b.append(EntitySelector.NO_SPECTATORS.test(e)).append(EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(e)).append(EntitySelector.ENTITY_STILL_ALIVE.test(e)).append(EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(e)).append(EntitySelector.withinDistance(0, 0, 0, 3).test(e)).append(' ');
            }
            return b;
        });
    }

    private static void contexts(ServerLevel level) {
        BlockPos at = new BlockPos(8, 100, 8);
        say("no one's context", () -> {
            CollisionContext c = CollisionContext.empty();
            return c.isDescending() + " " + c.isHoldingItem(stack("stick", 1).getItem()) + " " + c.isAbove(Shapes.block(), at, true) + " " + c.isAbove(Shapes.block(), at, false) + " " + (c == CollisionContext.empty()) + " " + ((EntityCollisionContext) c).getEntity();
        });
        for (double y : new double[] {100, 100.99, 100.99999, 100.999995, 101, 101.5, 200}) {
            say("context at " + y, () -> {
                ItemEntity e = new ItemEntity(level, 8.5, y, 8.5, stack("stone", 1));
                CollisionContext c = CollisionContext.of(e);
                return c.isAbove(Shapes.block(), at, true) + " " + c.isAbove(Shapes.block(), at, false) + " " + c.isAbove(Shapes.empty(), at, false) + " " + c.isDescending() + " " + c.isHoldingItem(stack("stick", 1).getItem()) + " " + (((EntityCollisionContext) c).getEntity() == e);
            });
        }
        say("rays", () -> {
            StringBuilder b = new StringBuilder();
            ClipContext c = new ClipContext(AT, new Vec3(4, 5, 6), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, CollisionContext.empty());
            b.append(c.getFrom()).append(c.getTo());
            for (ClipContext.Block k : ClipContext.Block.values()) b.append(k).append(' ');
            for (ClipContext.Fluid f : ClipContext.Fluid.values()) {
                b.append(f).append(' ');
                for (String id : new String[] {"empty", "water", "lava", "flowing_water"}) b.append(f.canPick(BuiltInRegistries.FLUID.get(ResourceLocation.withDefaultNamespace(id)).defaultFluidState()));
            }
            return b;
        });
    }

    private static void fakes(ServerLevel level) {
        FakePlayer who = fake(level);
        say("fake", () -> who.isFakePlayer() + " " + who.isAlive() + " " + who.isCreative() + " " + who.isSpectator() + " " + who.getName().getString() + " " + (who.level() == level) + " " + (who.serverLevel() == level) + " "
                + who.isInvulnerableTo(new DamageSource(type(level, "generic"))) + " " + who.getAbilities().instabuild + " " + who.isShiftKeyDown() + " " + who.hasInfiniteMaterials() + " " + who.getGameProfile().getName() + " " + who.canHarmPlayer(who) + " " + who.getUUID() + " "
                + who.getScoreboardName() + " " + who.getType() + " " + who.getSoundSource() + " " + who.getInventory().getContainerSize() + " " + who.getMainHandItem().isEmpty() + " " + who.canUsePortal(false) + " " + who.hasContainerOpen() + " " + who.isUsingItem() + " "
                + who.getUseItem().isEmpty() + " " + who.getUseItemRemainingTicks() + " " + who.getUsedItemHand());
        say("fake moved", () -> {
            AABB before = who.getBoundingBox();
            who.setPosRaw(3, 4, 5);
            return who.position() + " " + who.blockPosition() + " " + who.getBoundingBox().equals(before);
        });
        say("fake fed", () -> {
            var food = who.getFoodData();
            StringBuilder b = new StringBuilder();
            b.append(food.getFoodLevel()).append(' ').append(food.getSaturationLevel()).append(' ').append(food.getExhaustionLevel()).append(food.needsFood()).append(who.canEat(false)).append(who.canEat(true));
            food.setFoodLevel(10);
            food.setSaturation(1);
            food.eat(4, 0.3F);
            b.append(' ').append(food.getFoodLevel()).append(' ').append(food.getSaturationLevel()).append(who.canEat(false));
            food.eat(30, 1);
            b.append(' ').append(food.getFoodLevel()).append(' ').append(food.getSaturationLevel());
            food.addExhaustion(3);
            food.addExhaustion(39);
            b.append(' ').append(food.getExhaustionLevel());
            food.setExhaustion(2);
            return b.append(' ').append(food.getExhaustionLevel());
        });
        say("fake wears", () -> {
            StringBuilder b = new StringBuilder();
            who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, stack("iron_helmet", 1));
            who.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, stack("stick", 3));
            who.getInventory().setItem(0, stack("apple", 1));
            for (ItemStack s : who.getArmorSlots()) b.append(s).append(' ');
            for (ItemStack s : who.getHandSlots()) b.append(s).append(' ');
            for (ItemStack s : who.getAllSlots()) b.append(s).append(' ');
            return b.append(who.hasItemInSlot(net.minecraft.world.entity.EquipmentSlot.HEAD)).append(who.isHolding(stack("stick", 1).getItem())).append(who.isHolding(stack("dirt", 1).getItem()));
        });
        say("fake holds", () -> {
            var h = who.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.ENTITY);
            StringBuilder b = new StringBuilder(h.getClass().getSimpleName()).append(h.getSlots());
            for (int i = 0; i < h.getSlots(); i++) if (!h.getStackInSlot(i).isEmpty()) b.append(' ').append(i).append(':').append(h.getStackInSlot(i)).append('/').append(h.getSlotLimit(i));
            b.append(h.isItemValid(39, stack("dirt", 1))).append(h.insertItem(39, stack("dirt", 1), true)).append(h.insertItem(5, stack("dirt", 70), false)).append(h.getStackInSlot(5)).append(h.insertItem(5, stack("dirt", 10), true))
                    .append(h.insertItem(0, stack("dirt", 10), true)).append(h.extractItem(5, 3, true)).append(h.extractItem(5, 3, false)).append(h.getStackInSlot(5)).append(h.extractItem(0, 5, false)).append(h.getStackInSlot(0)).append(h.extractItem(0, 5, false));
            for (int bad : new int[] {-1, 41}) b.append(h.getStackInSlot(bad)).append(h.insertItem(bad, stack("dirt", 1), true)).append(h.getSlotLimit(bad)).append(h.isItemValid(bad, stack("dirt", 1)));
            return b.append(who.getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.ENTITY_AUTOMATION, null)).append(who.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.ENTITY, null));
        });
        say("fake tires", () -> {
            var c = new net.minecraft.world.item.ItemCooldowns();
            var stick = stack("stick", 1).getItem();
            StringBuilder b = new StringBuilder();
            c.addCooldown(stick, 10);
            for (int i = 0; i < 11; i++) {
                b.append(c.isOnCooldown(stick)).append(c.getCooldownPercent(stick, 0)).append(' ').append(c.getCooldownPercent(stick, 0.5F)).append(' ');
                c.tick();
            }
            c.addCooldown(stick, 3);
            c.removeCooldown(stick);
            return b.append(c.isOnCooldown(stick)).append(c.getCooldownPercent(stack("dirt", 1).getItem(), 1));
        });
    }
}
