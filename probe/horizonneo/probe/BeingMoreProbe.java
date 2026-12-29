package horizonneo.probe;

import static horizonneo.probe.BeingProbe.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.*;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;

/** What lives, further (BeingProbe): what it looks for (water, air, shade), doors, powder snow, whom it guards, what is heard of its steps, what is told of its death and what it leaves. */
final class BeingMoreProbe {
    private BeingMoreProbe() {}

    private static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static void run(ServerLevel level) {
        waters(level);
        doors(level);
        snows(level);
        shades(level);
        others(level);
        guards(level);
        heard(level);
        touched(level);
        deaths(level);
        sizes(level);
        sums(level);
    }

    private static String wanted(Mob mob) {
        return mob.getMoveControl().hasWanted() ? place(new Vec3(mob.getMoveControl().getWantedX(), mob.getMoveControl().getWantedY(), mob.getMoveControl().getWantedZ())) + "/" + mob.getMoveControl().getSpeedModifier() : "none";
    }

    private static String target(Mob mob) {
        BlockPos to = mob.getNavigation().getTargetPos();
        return to == null ? "none" : to.offset(-X, -Y, -Z).toShortString();
    }

    // ---- water and air

    private static void waters(ServerLevel level) {
        for (int round = 0; round < 12; round++) {
            Random random = new Random(100 + round);
            int by = round;
            p("being seeks water " + round, () -> {
                StringBuilder b = new StringBuilder();
                floor(level, 9, "minecraft:stone");
                for (int i = 0; i < 1 + by / 3; i++) put(level, 1 + random.nextInt(7), random.nextInt(5) - 3, 1 + random.nextInt(7), "minecraft:water[level=0]");
                for (int i = 0; i < 6; i++) {
                    Beast beast = BEAST.get().create(level);
                    beast.moveTo(X + 2 + random.nextInt(40) / 8.0, Y + random.nextInt(3) / 4.0, Z + 2 + random.nextInt(40) / 8.0, 0, 0);
                    beast.setOnGround(i != 5);
                    TryFindWaterGoal seeks = new TryFindWaterGoal(beast);
                    boolean can = seeks.canUse();
                    if (can) seeks.start();
                    b.append(can).append(' ').append(wanted(beast)).append(seeks.canContinueToUse()).append("; ");
                }
                return b;
            });
            clear(level);
            p("being surfaces " + round, () -> {
                StringBuilder b = new StringBuilder();
                for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) for (int y = 0; y < 14; y++) {
                    // No air beside water, which would flow there: how a current carries one is Horizon's.
                    if (random.nextInt(by % 2 == 0 ? 14 : 8) == 0) put(level, x, y, z, "minecraft:stone");
                    else put(level, x, y, z, "minecraft:water[level=0]");
                }
                goes = 1;
                Beast beast = there(level, BEAST.get(), 2.5, 2, 2.5, 50 + by);
                goes = 0;
                BreathAirGoal breathes = new BreathAirGoal(beast);
                b.append(breathes.canUse()).append(breathes.isInterruptable()).append(breathes.getFlags().size());
                beast.setAirSupply(139);
                b.append(breathes.canUse()).append(breathes.canContinueToUse());
                breathes.start();
                b.append(' ').append(target(beast)).append("; ");
                for (int i = 0; i < 24; i++) {
                    tick(level, beast);
                    breathes.tick();
                    if (i % 6 == 5) b.append(place(beast.position())).append(' ').append(target(beast)).append("; ");
                }
                gone(beast);
                return b;
            });
            clear(level);
            p("being burns " + round, () -> {
                StringBuilder b = new StringBuilder();
                floor(level, 16, "minecraft:stone");
                for (int i = 0; i < 3; i++) put(level, random.nextInt(16), random.nextInt(4) - 1, random.nextInt(16), "minecraft:water[level=0]");
                Beast beast = there(level, BEAST.get(), 8.5, 0, 8.5, 60 + by);
                Foe foe = there(level, FOE.get(), 7.5, 0, 8.5, 1);
                PanicGoal panic = new PanicGoal(beast, 1.25);
                beast.setOnGround(true);
                b.append(panic.canUse());
                beast.setRemainingFireTicks(100);
                b.append(panic.canUse());
                beast.hurt(by % 2 == 0 ? level.damageSources().onFire() : level.damageSources().mobAttack(foe), 1.0F);
                for (int i = 0; i < 3; i++) {
                    boolean can = panic.canUse();
                    if (can) panic.start();
                    b.append("; ").append(can).append(' ').append(target(beast)).append(panic.isRunning());
                    beast.getNavigation().stop();
                }
                gone(beast, foe);
                return b;
            });
            clear(level);
        }
    }

    // ---- doors

    private static final class Breaks extends BreakDoorGoal {
        Breaks(Mob mob, int time) {
            super(mob, time, d -> true);
        }

        String at() {
            return breakTime + "/" + lastBreakProgress + "/" + doorBreakTime + "/" + getDoorBreakTime() + "/" + (hasDoor ? doorPos.offset(-X, -Y, -Z).toShortString() : "none");
        }
    }

    private static void doors(ServerLevel level) {
        tags("entity_type", "minecraft:powder_snow_walkable_mobs=horizonprobe:foe", true);
        for (int round = 0; round < 6; round++) {
            int by = round;
            for (String how : new String[] {"opens", "closes", "breaks"}) {
                p("being " + how + " a door " + round, () -> {
                    StringBuilder b = new StringBuilder();
                    floor(level, 12, "minecraft:stone");
                    boolean across = by % 2 == 0;
                    for (int i = 0; i < 12; i++) for (int y = 0; y < 2; y++) {
                        String what = i != 5 ? "minecraft:stone" : "minecraft:oak_door[facing=" + (across ? by < 3 ? "south" : "north" : by < 3 ? "east" : "west") + ",half=" + (y == 0 ? "lower" : "upper") + ",hinge=" + (by == 4 ? "right" : "left") + "]";
                        put(level, across ? i : 6, y, across ? 6 : i, what);
                    }
                    Foe foe = even(level, FOE.get(), across ? 5.5 : 2.5, 0, across ? 2.5 : 5.5, 70 + by);
                    ((GroundPathNavigation) foe.getNavigation()).setCanOpenDoors(true);
                    Breaks breaks = new Breaks(foe, by * 60);
                    OpenDoorGoal opens = new OpenDoorGoal(foe, how.equals("closes"));
                    if (how.equals("breaks")) foe.goalSelector.addGoal(1, breaks);
                    else foe.goalSelector.addGoal(1, opens);
                    tick(level, foe);
                    foe.getNavigation().moveTo(X + (across ? 5.5 : 10.5), Y, Z + (across ? 10.5 : 5.5), 1.0);
                    b.append(way(foe.getNavigation().getPath())).append("; ");
                    String was = "";
                    for (int i = 0; i < (how.equals("breaks") ? 330 : 110); i++) {
                        tick(level, foe);
                        if (how.equals("breaks") && i % 40 == 0) foe.getNavigation().moveTo(X + (across ? 5.5 : 10.5), Y, Z + (across ? 10.5 : 5.5), 1.0);
                        net.minecraft.world.level.block.state.BlockState door = level.getBlockState(new BlockPos(X + (across ? 5 : 6), Y, Z + (across ? 6 : 5)));
                        String now = (door.isAir() ? "air" : door.getValue(net.minecraft.world.level.block.DoorBlock.OPEN) + " " + foe.goalSelector.getAvailableGoals().stream().filter(WrappedGoal::isRunning).count())
                                + (how.equals("breaks") ? " " + (breaks.at().split("/")[1]) : "");
                        if (!now.equals(was)) b.append(i).append(' ').append(was = now).append("; ");
                        if (i % 22 == 21) b.append(place(foe.position())).append("; ");
                    }
                    if (how.equals("breaks")) b.append(breaks.at());
                    gone(foe);
                    return b;
                });
                clear(level);
            }
        }
    }

    // ---- powder snow

    private static void snows(ServerLevel level) {
        // The server's: the type's holder bound to that tag as its data would have it.
        if (GameProbe.LEVEL != null) {
            try {
                Holder.Reference<?> holder = BuiltInRegistries.ENTITY_TYPE.getHolder(ResourceLocation.parse("horizonprobe:foe")).orElseThrow();
                java.lang.reflect.Method binds = Holder.Reference.class.getDeclaredMethod("bindTags", java.util.Collection.class);
                binds.setAccessible(true);
                binds.invoke(holder, List.of(TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("minecraft:powder_snow_walkable_mobs"))));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        }
        for (int round = 0; round < 6; round++) {
            int by = round;
            p("being in snow " + round, () -> {
                StringBuilder b = new StringBuilder();
                floor(level, 7, "minecraft:stone");
                for (int x = 1; x < 6; x++) for (int z = 1; z < 6; z++) for (int y = 0; y < 1 + by % 3; y++) put(level, x, y, z, "minecraft:powder_snow");
                Mob mob = by < 3 ? there(level, FOE.get(), 3.5, by == 0 ? 0 : 0.5, 3.5, 80 + by) : there(level, BEAST.get(), 3.5, 2, 3.5, 80 + by);
                ClimbOnTopOfPowderSnowGoal climbs = new ClimbOnTopOfPowderSnowGoal(mob, level);
                mob.goalSelector.addGoal(1, climbs);
                b.append(mob.getType().is(net.minecraft.tags.EntityTypeTags.POWDER_SNOW_WALKABLE_MOBS)).append(climbs.canUse()).append("; ");
                for (int i = 0; i < 40; i++) {
                    tick(level, mob);
                    if (i % 4 == 3) b.append(at(mob)).append(' ').append(mob.isInPowderSnow).append(climbs.canUse()).append("; ");
                }
                gone(mob);
                return b;
            });
            clear(level);
        }
    }

    // ---- the sun

    /** The light under what was just put there: the server's thread for it has done. */
    static void lit(ServerLevel level) {
        if (GameProbe.LEVEL == null) return;
        try {
            Object engine = level.getChunkSource().getClass().getMethod("getLightEngine").invoke(level.getChunkSource());
            List<java.util.concurrent.CompletableFuture<?>> all = new ArrayList<>();
            for (int x = 0; x < 4; x++) for (int z = 0; z < 4; z++) all.add((java.util.concurrent.CompletableFuture<?>) engine.getClass().getMethod("waitForPendingTasks", int.class, int.class).invoke(engine, x, z));
            long until = System.nanoTime() + 5_000_000_000L;
            while (!all.stream().allMatch(java.util.concurrent.CompletableFuture::isDone) && System.nanoTime() < until) {
                engine.getClass().getMethod("tryScheduleUpdate").invoke(engine);
                Thread.sleep(1);
            }
        } catch (ReflectiveOperationException | InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void shades(ServerLevel level) {
        for (int round = 0; round < 8; round++) {
            Random random = new Random(200 + round);
            int by = round;
            floor(level, 20, "minecraft:stone");
            for (int i = 0; i < 70; i++) put(level, random.nextInt(20), 2 + random.nextInt(2), random.nextInt(20), "minecraft:stone");
            lit(level);
            p("being flees the sun " + round, () -> {
                StringBuilder b = new StringBuilder();
                Beast beast = there(level, BEAST.get(), 9.5, 0, 9.5, 90 + by) ;
                FleeSunGoal flees = new FleeSunGoal(beast, 1.1);
                RestrictSunGoal restricts = new RestrictSunGoal(beast);
                b.append(level.isDay()).append(flees.canUse()).append(restricts.canUse());
                beast.setRemainingFireTicks(200);
                beast.setOnGround(true);
                for (int i = 0; i < 4; i++) {
                    boolean can = flees.canUse();
                    b.append(' ').append(can).append(level.canSeeSky(beast.blockPosition()));
                    if (can) {
                        flees.start();
                        b.append(target(beast)).append(flees.canContinueToUse());
                    }
                }
                restricts.start();
                b.append("; ").append(way(beast.getNavigation().createPath(X + 1, Y, Z + 1, 0))).append("; ").append(way(beast.getNavigation().createPath(X + 18, Y, Z + 11, 0)));
                restricts.stop();
                b.append("; ").append(way(beast.getNavigation().createPath(X + 1, Y, Z + 1, 0)));
                gone(beast);
                return b;
            });
            clear(level);
        }
        lit(level);
    }

    // ---- those it goes with, and those it shoots

    private static final class Bowman extends Foe implements net.minecraft.world.entity.monster.RangedAttackMob {
        final StringBuilder shots = new StringBuilder();
        private final ItemStack bow = new ItemStack(net.minecraft.world.item.Items.BOW);

        Bowman(EntityType<? extends Foe> type, Level level) {
            super(type, level);
        }

        @Override
        public ItemStack getItemBySlot(EquipmentSlot slot) {
            return bow == null || slot != EquipmentSlot.MAINHAND ? ItemStack.EMPTY : bow;
        }

        @Override
        public void performRangedAttack(LivingEntity target, float velocity) {
            shots.append(tickCount).append('!').append(velocity).append(' ');
        }
    }

    private static void others(ServerLevel level) {
        for (int round = 0; round < 4; round++) {
            int by = round;
            p("being goes with " + round, () -> {
                floor(level, 20, "minecraft:stone");
                Beast beast = even(level, BEAST.get(), 2.5, 0, 2.5, 3000 + by);
                Foe foe = even(level, FOE.get(), by == 0 ? 3.5 : 9.5 + by, 0, 7.5 + by, 3100 + by);
                FollowMobGoal follows = new FollowMobGoal(beast, 1.0, 3.0F, by == 3 ? 4.0F : 16.0F);
                beast.goalSelector.addGoal(1, follows);
                if (by == 2) foe.goalSelector.addGoal(1, new LookAtPlayerGoal(foe, Beast.class, 16.0F, 1.0F));
                StringBuilder b = lives(level, 100, 10, beast, foe);
                gone(beast, foe);
                return b;
            });
            clear(level);
            p("being draws " + round, () -> {
                floor(level, 24, "minecraft:stone");
                if (by == 3) for (int i = 0; i < 24; i++) for (int y = 0; y < 3; y++) if (i != 20) put(level, i, y, 8, "minecraft:stone");
                Bowman one = new Bowman(FOE.get(), level);
                one.moveTo(X + 3.5, Y, Z + 3.5, 0, 0);
                one.setYBodyRot(0.0F);
                one.setYHeadRot(0.0F);
                level.addFreshEntity(one);
                one.getRandom().setSeed(3200 + by);
                Beast beast = even(level, BEAST.get(), by == 0 ? 7.5 : by == 1 ? 13.5 : 5.5, 0, by == 1 ? 20.5 : by == 0 ? 4.5 : 14.5, 3300 + by);
                RangedBowAttackGoal<Bowman> draws = new RangedBowAttackGoal<>(one, 1.0, 20 - by, 12.0F);
                one.setTarget(beast);
                StringBuilder b = new StringBuilder().append(draws.canUse()).append(draws.requiresUpdateEveryTick());
                draws.start();
                b.append(one.isAggressive());
                for (int i = 0; i < 150; i++) {
                    one.getSensing().tick();
                    draws.tick();
                    tick(level, one);
                    if (i % 15 == 14) b.append("; ").append(at(one)).append(' ').append(one.isUsingItem()).append(one.getTicksUsingItem());
                    else b.append("; ").append(i).append(' ').append(one.getYRot()).append('/').append(one.getYHeadRot());
                }
                draws.stop();
                b.append("; ").append(one.shots).append(one.isUsingItem()).append(one.isAggressive()).append(one.getRandom().nextInt(1000));
                gone(one, beast);
                return b;
            });
            clear(level);
            p("being reaches " + round, () -> {
                Random random = new Random(300 + by);
                floor(level, 16, "minecraft:stone");
                for (int i = 0; i < 90; i++) {
                    int x = random.nextInt(16), z = random.nextInt(16);
                    if (Math.abs(x - 3) + Math.abs(z - 3) < 2 || Math.abs(x - 12) + Math.abs(z - 10) < 2) continue;
                    put(level, x, 0, z, "minecraft:stone");
                    if (random.nextBoolean()) put(level, x, 1, z, "minecraft:oak_fence");
                }
                Foe foe = even(level, FOE.get(), 3.5, 0, 3.5, 3400 + by);
                Beast beast = even(level, BEAST.get(), 12.5, 0, 10.5, 3500 + by);
                foe.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(foe, Beast.class, by, by % 2 == 0, true, null));
                StringBuilder b = lives(level, 90, 90, foe).append(foe.getRandom().nextInt(1000));
                gone(foe, beast);
                return b;
            });
            clear(level);
            p("being untamed after " + round, () -> {
                floor(level, 16, "minecraft:stone");
                Tamed pet = even(level, TAMED.get(), 3.5, 0, 3.5, 3600 + by);
                Beast beast = even(level, BEAST.get(), 8.5, 0, 7.5, 3700 + by);
                pet.targetSelector.addGoal(1, new NonTameRandomTargetGoal<>(pet, Beast.class, by == 1, e -> by != 3));
                StringBuilder b = lives(level, 60, 60, pet);
                pet.setTame(true, false);
                b.append(" | ").append(lives(level, 60, 60, pet));
                pet.setTarget(null);
                b.append(" | ").append(lives(level, 60, 60, pet));
                gone(pet, beast);
                return b;
            });
            clear(level);
        }
    }

    private static void guards(ServerLevel level) {
        for (int round = 0; round < 4; round++) {
            int by = round;
            p("being guards " + round, () -> {
                floor(level, 20, "minecraft:stone");
                Tamed pet = even(level, TAMED.get(), 3.5, 0, 3.5, 4000 + by);
                Foe foe = even(level, FOE.get(), 8.5, 0, 7.5, 4100 + by);
                Beast beast = even(level, BEAST.get(), 5.5, 0, 9.5, 4200 + by);
                Player player = visitor(level, 6.5, 0, 3.5, "");
                pet.tame(player);
                if (by == 3) pet.setOrderedToSit(true);
                pet.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(pet));
                pet.targetSelector.addGoal(2, new OwnerHurtTargetGoal(pet));
                StringBuilder b = lives(level, 10, 10, pet);
                if (by != 1) player.setLastHurtMob(beast);
                b.append(" | ").append(lives(level, 10, 10, pet));
                if (by != 2) player.setLastHurtByMob(foe);
                b.append(" | ").append(lives(level, 10, 10, pet)).append(player.getLastHurtByMob() == foe).append(player.getLastHurtMob() == beast);
                player.setLastHurtByMob(null);
                player.setLastHurtMob(player);
                pet.setTarget(null);
                b.append(" | ").append(lives(level, 10, 10, pet)).append(pet.wantsToAttack(beast, player)).append(pet.wantsToAttack(player, player)).append(pet.canAttack(player));
                gone(pet, foe, beast);
                leaves(level);
                return b;
            });
            clear(level);
        }
    }

    // ---- what is heard of it

    /** One that notes what it is heard by. */
    private static final class Noisy extends Foe {
        final StringBuilder heard = new StringBuilder();
        boolean notes;

        Noisy(EntityType<? extends Foe> type, Level level) {
            super(type, level);
        }

        @Override
        public void playSound(SoundEvent sound, float volume, float pitch) {
            if (notes) heard.append(tickCount).append(' ').append(sound.getLocation().getPath()).append(' ').append(volume).append(' ').append(pitch).append("; ");
        }

        @Override
        public void gameEvent(Holder<GameEvent> event, Entity by) {
            // Its harm and its death are told by Horizon, whose body it is.
            String what = event.unwrapKey().orElseThrow().location().getPath();
            if (what.equals("entity_damage") || what.equals("entity_die")) return;
            if (notes) heard.append(tickCount).append(" -").append(event.unwrapKey().orElseThrow().location().getPath()).append(by == this ? "" : " by no one").append("; ");
        }
    }

    private static final String[] GROUNDS = {"minecraft:stone", "minecraft:sand", "minecraft:oak_planks", "minecraft:white_wool", "minecraft:amethyst_block", "minecraft:grass_block", "minecraft:soul_sand"};

    private static void heard(ServerLevel level) {
        for (int round = 0; round < 10; round++) {
            int by = round;
            p("being heard " + round, () -> {
                for (int x = 0; x < 7; x++) for (int z = 0; z < 24; z++) {
                    if (by < 7) put(level, x, -1, z, GROUNDS[by]);
                    else {
                        put(level, x, -1, z, "minecraft:stone");
                        if (by == 7 && z > 4) put(level, x, 0, z, "minecraft:snow[layers=1]");
                        if (by == 8 && z > 4) put(level, x, 0, z, "minecraft:white_carpet");
                        if (by == 9 && z > 4) for (int y = -1; y < 3; y++) put(level, x, y, z, "minecraft:water[level=0]");
                    }
                }
                Noisy one = new Noisy(FOE.get(), level);
                one.moveTo(X + 3.5, Y + (by == 0 ? 3.2 : by == 9 ? 7 : 0), Z + (by == 9 ? 10.5 : 2.5), 0, 0);
                one.setYBodyRot(0.0F);
                one.setYHeadRot(0.0F);
                level.addFreshEntity(one);
                one.getRandom().setSeed(5000 + by);
                for (int i = 0; i < 6; i++) tick(level, one);
                one.notes = true;
                time(level, 1000);
                one.getNavigation().moveTo(X + 3.5, Y, Z + 21.5, 1.3);
                for (int i = 0; i < 90; i++) {
                    time(level, 1000 + i);
                    tick(level, one);
                }
                String said = one.heard + place(one.position());
                gone(one);
                time(level, 0);
                return said;
            });
            clear(level);
        }
    }

    /** What it goes through, falls on and slides along. */
    private static final String[] THROUGH = {"minecraft:cobweb", "minecraft:sweet_berry_bush[age=0]", "minecraft:sweet_berry_bush[age=3]", "minecraft:honey_block", "minecraft:slime_block", "minecraft:powder_snow"};
    private static final String[] ONTO = {"minecraft:slime_block", "minecraft:honey_block", "minecraft:hay_block", "minecraft:red_bed", "minecraft:powder_snow", "minecraft:farmland", "minecraft:cobweb", "minecraft:water[level=0]", "minecraft:sand"};

    private static Noisy noisy(ServerLevel level, double x, double y, double z, long seed) {
        Noisy one = new Noisy(FOE.get(), level);
        one.moveTo(X + x, Y + y, Z + z, 0, 0);
        one.setYBodyRot(0.0F);
        one.setYHeadRot(0.0F);
        level.addFreshEntity(one);
        one.getRandom().setSeed(seed);
        level.random.setSeed(seed);
        return one;
    }

    private static void touched(ServerLevel level) {
        tags("entity_type", "minecraft:powder_snow_walkable_mobs=horizonprobe:foe;minecraft:fall_damage_immune=minecraft:cat", true);
        for (int kind = 0; kind < THROUGH.length; kind++) {
            String what = THROUGH[kind];
            int by = kind;
            p("being goes through " + what, () -> {
                for (int x = 0; x < 7; x++) for (int z = 0; z < 20; z++) {
                    boolean under = by == 3 || by == 4;
                    put(level, x, -1, z, under && z > 4 && z < 14 ? what : "minecraft:stone");
                    if (!under && z > 5 && z < 9) for (int y = 0; y < 2; y++) put(level, x, y, z, what);
                }
                Noisy one = noisy(level, 3.5, 0, 2.5, 5200 + by);
                for (int i = 0; i < 4; i++) tick(level, one);
                one.notes = true;
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 100; i++) {
                    one.setZza(1.0F);
                    one.setSpeed(0.2F);
                    if (i % 30 == 20) one.getJumpControl().jump();
                    tick(level, one);
                    one.moveRelative(0.1F, new Vec3(0, 0, 1));
                    if (i % 6 == 5) b.append(i).append(' ').append(place(one.position())).append('/').append(one.getHealth()).append("; ");
                }
                b.append(one.heard);
                gone(one);
                return b;
            });
            clear(level);
        }
        for (int kind = 0; kind < ONTO.length; kind++) for (double high : new double[] {1.2, 2.9, 4.6, 8.3, 14.7}) {
            String what = ONTO[kind];
            p("being falls " + high + " onto " + what, () -> {
                for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++) for (int y = -3; y < 0; y++) put(level, x, y, z, y == -3 || y == -2 && !what.contains("snow") && !what.contains("web") && !what.contains("water") ? "minecraft:stone" : what);
                Noisy one = noisy(level, 3.5, high, 3.5, 5300 + (long) (high * 10));
                one.notes = true;
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 60; i++) {
                    tick(level, one);
                    if (i % 4 == 3) b.append(i).append(' ').append(place(one.position())).append('/').append(one.getDeltaMovement().y).append('/').append(one.getHealth()).append('/').append(fell(one, -1)).append("; ");
                }
                b.append(one.heard).append(level.getBlockState(new BlockPos(X + 3, Y - 1, Z + 3)));
                gone(one);
                return b;
            });
            clear(level);
        }
        for (int round = 0; round < 6; round++) {
            int by = round;
            p("being slides " + round, () -> {
                floor(level, 7, "minecraft:stone");
                for (int y = 0; y < 9; y++) for (int z = 0; z < 7; z++) put(level, 4, y, z, "minecraft:honey_block");
                Noisy one = noisy(level, 3.7, 7.5, 3.5, 5400 + by);
                one.notes = true;
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 60; i++) {
                    one.setDeltaMovement(by * 0.03, one.getDeltaMovement().y, by > 3 ? 0.02 : 0.0);
                    tick(level, one);
                    if (i % 4 == 3) b.append(i).append(' ').append(place(one.position())).append('/').append(one.getDeltaMovement().y).append('/').append(fell(one, -1)).append("; ");
                }
                b.append(one.heard);
                gone(one);
                return b;
            });
            clear(level);
            p("being bubbles " + round, () -> {
                for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) for (int y = 0; y < 8; y++) put(level, x, y, z, x == 2 && z == 2 ? "minecraft:bubble_column[drag=" + (by % 2 == 0) + "]" : "minecraft:water[level=0]");
                floor(level, 5, "minecraft:stone");
                Noisy one = noisy(level, 2.5, by < 2 ? 1 : by < 4 ? 6 : 9, 2.5, 5500 + by);
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 40; i++) {
                    tick(level, one);
                    if (i % 4 == 3) b.append(i).append(' ').append(place(one.position())).append('/').append(one.getDeltaMovement().y).append('/').append(fell(one, -1)).append("; ");
                }
                gone(one);
                return b;
            });
            clear(level);
        }
    }

    // ---- its death

    private static String told(Component c) {
        if (!(c.getContents() instanceof TranslatableContents t)) return "[" + c.getString() + "]";
        StringBuilder b = new StringBuilder(t.getKey());
        for (Object arg : t.getArgs()) b.append('(').append(arg instanceof Component inner ? told(inner) : arg).append(')');
        return b.toString();
    }

    /** How far one has fallen, after that is told it unless it is below zero: a field of the game's, two methods here (Entity). */
    private static float fell(Entity one, float far) {
        try {
            if (GameProbe.LEVEL != null) {
                java.lang.reflect.Field field = Entity.class.getField("fallDistance");
                if (far >= 0) field.setFloat(one, far);
                return field.getFloat(one);
            }
            if (far >= 0) Entity.class.getMethod("horizonPut_fallDistance", float.class).invoke(one, far);
            return (float) Entity.class.getMethod("horizonField_fallDistance").invoke(one);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void deaths(ServerLevel level) {
        for (int round = 0; round < 30; round++) {
            Random random = new Random(600 + round);
            int by = round;
            p("being dies " + round, () -> {
                StringBuilder b = new StringBuilder();
                floor(level, 8, "minecraft:stone");
                String[] holds = {"minecraft:air", "minecraft:ladder", "minecraft:vine[north=true]", "minecraft:water[level=0]"};
                // On the ground among it, or hanging from it.
                double high = by % 2 == 0 ? 0 : 3.2;
                put(level, 3, (int) high, 3, holds[random.nextInt(4)]);
                Beast one = there(level, BEAST.get(), 3.5, high, 3.5, 6000 + by);
                Foe foe = there(level, FOE.get(), 5.5, 0, 5.5, 6100 + by);
                Player player = visitor(level, 2.5, 0, 6.5, "");
                for (int i = 0; i < 2; i++) tick(level, one);
                b.append(one.getLastClimbablePos().isPresent()).append(' ');
                int blows = 1 + random.nextInt(4);
                for (int i = 0; i < blows; i++) {
                    fell(one, random.nextBoolean() ? random.nextInt(12) : 0);
                    int which = random.nextInt(8);
                    DamageSource source = switch (which) {
                        case 0, 1 -> level.damageSources().fall();
                        case 2 -> level.damageSources().mobAttack(foe);
                        case 3 -> level.damageSources().playerAttack(player);
                        case 4 -> level.damageSources().lava();
                        case 5 -> level.damageSources().genericKill();
                        case 6 -> level.damageSources().stalagmite();
                        default -> level.damageSources().fellOutOfWorld();
                    };
                    float amount = i == blows - 1 ? 40.0F : 1.0F + i;
                    b.append(which).append('/').append(fell(one, -1)).append(one.hurt(source, amount)).append(one.getHealth()).append(one.getLastDamageSource() == source).append(' ');
                    b.append(told(one.getCombatTracker().getDeathMessage())).append("; ");
                    for (int k = 0; k < 11; k++) if (!one.isRemoved() && one.isAlive()) tick(level, one);
                }
                b.append(one.getKillCredit() == foe ? "foe" : one.getKillCredit() == player ? "player" : one.getKillCredit() == null ? "none" : "other").append(one.getCombatTracker().getCombatDuration());
                gone(one, foe);
                leaves(level);
                return b;
            });
            clear(level);
        }
        List<String> given = new ArrayList<>();
        Consumer<LivingExperienceDropEvent> notes = e -> given.add(e.getOriginalExperience() + "/" + e.getDroppedExperience() + "/" + (e.getAttackingPlayer() != null) + "/" + e.getEntity().getType().getDescriptionId());
        NeoForge.EVENT_BUS.addListener(LivingExperienceDropEvent.class, notes);
        for (int round = 0; round < 12; round++) {
            int by = round;
            p("being leaves " + round, () -> {
                given.clear();
                floor(level, 8, "minecraft:stone");
                level.random.setSeed(7200 + by);
                Mob one = by % 3 == 0 ? there(level, FOE.get(), 3.5, 0, 3.5, 7000 + by) : by % 3 == 1 ? there(level, BEAST.get(), 3.5, 0, 3.5, 7000 + by) : there(level, TAMED.get(), 3.5, 0, 3.5, 7000 + by);
                if (by == 4) ((Beast) one).setAge(-100);
                Foe foe = there(level, FOE.get(), 5.5, 0, 5.5, 7100 + by);
                Player player = visitor(level, 2.5, 0, 6.5, "");
                if (by >= 6) one.hurt(level.damageSources().playerAttack(player), 1.0F);
                if (by >= 9) for (int i = 0; i < 105; i++) tick(level, one);
                else for (int i = 0; i < 12; i++) tick(level, one);
                one.hurt(by < 3 ? level.damageSources().playerAttack(player) : level.damageSources().mobAttack(foe), 100.0F);
                StringBuilder b = new StringBuilder().append(one.isAlive()).append(one.isDeadOrDying()).append(one.deathTime).append(given).append(one.shouldDropExperience());
                level.random.setSeed(7300 + by);
                b.append(one.getExperienceReward(level, null)).append(one.getRandom().nextInt(1000));
                for (int i = 0; i < 25; i++) if (!one.isRemoved()) tick(level, one);
                b.append(one.deathTime).append(one.isRemoved()).append(one.getRemovalReason());
                gone(one, foe);
                for (Entity orb : level.getEntities((Entity) null, new net.minecraft.world.phys.AABB(X - 10, Y - 10, Z - 10, X + 30, Y + 30, Z + 30), e -> true)) if (!(orb instanceof Player)) orb.discard();
                leaves(level);
                return b;
            });
            clear(level);
        }
        NeoForge.EVENT_BUS.unregister(notes);
        p("a listener taken away", () -> {
            Beast one = BEAST.get().create(level);
            int[] heard = new int[1];
            Consumer<LivingExperienceDropEvent> once = e -> heard[0]++, other = e -> heard[0] += 100;
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 6; i++) {
                if (i == 1 || i == 2) NeoForge.EVENT_BUS.addListener(LivingExperienceDropEvent.class, once);
                if (i == 2) NeoForge.EVENT_BUS.addListener(LivingExperienceDropEvent.class, other);
                if (i == 3 || i == 4) NeoForge.EVENT_BUS.unregister(once);
                if (i == 5) NeoForge.EVENT_BUS.unregister(other);
                NeoForge.EVENT_BUS.post(new LivingExperienceDropEvent(one, null, 5));
                b.append(heard[0]).append(' ');
            }
            return b.toString() + given.isEmpty();
        });
        p("being falls so far", () -> {
            StringBuilder b = new StringBuilder();
            Foe foe = there(level, FOE.get(), 3.5, 0, 3.5, 1);
            Beast beast = there(level, BEAST.get(), 5.5, 0, 3.5, 1);
            b.append(level.getDifficulty().getId()).append(' ').append(foe.getMaxFallDistance());
            foe.setTarget(beast);
            for (float health : new float[] {20, 19, 15, 12, 10, 9, 8, 7, 6.5F, 5, 1}) {
                foe.setHealth(health);
                b.append(' ').append(foe.getMaxFallDistance());
            }
            gone(foe, beast);
            return b;
        });
    }

    // ---- how large it is, and its attributes

    private static void sizes(ServerLevel level) {
        for (int round = 0; round < 24; round++) {
            Random random = new Random(800 + round);
            int by = round;
            p("being grown " + round, () -> {
                StringBuilder b = new StringBuilder();
                floor(level, 7, "minecraft:stone");
                for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++) for (int y = 0; y < 3; y++) {
                    if ((x == 3 && z == 3 && y < 1) || random.nextInt(3) != 0) continue;
                    put(level, x, y, z, random.nextInt(3) == 0 ? "minecraft:oak_fence" : "minecraft:stone");
                }
                Beast one = there(level, BEAST.get(), 3.3 + random.nextInt(5) / 10.0, 0, 3.3 + random.nextInt(5) / 10.0, 8000 + by);
                one.setAge(-1000);
                b.append(one.getBbWidth()).append('/').append(one.getBbHeight()).append('/').append(one.getEyeHeight()).append(one.getAgeScale()).append(one.getScale());
                for (int i = 0; i < 2; i++) tick(level, one);
                b.append(' ').append(place(one.position()));
                one.setAge(0);
                b.append(' ').append(one.getBbWidth()).append('/').append(one.getBbHeight()).append(' ').append(place(one.position())).append(one.getBoundingBox().move(-X, -Y, -Z));
                gone(one);
                return b;
            });
            clear(level);
        }
    }

    private static void sums(ServerLevel level) {
        for (int round = 0; round < 12; round++) {
            Random random = new Random(900 + round);
            int by = round;
            p("being sums " + round, () -> {
                StringBuilder b = new StringBuilder();
                Beast one = there(level, BEAST.get(), 3.5, 0, 3.5, 1);
                AttributeInstance its = one.getAttribute(by % 2 == 0 ? Attributes.FLYING_SPEED : Attributes.JUMP_STRENGTH);
                b.append(its == null);
                if (its == null) return b;
                b.append(its.getValue()).append(' ').append(its.getBaseValue());
                for (int i = 0; i < 10; i++) {
                    ResourceLocation id = ResourceLocation.fromNamespaceAndPath("horizonprobe", "m" + random.nextInt(4));
                    AttributeModifier.Operation how = AttributeModifier.Operation.values()[random.nextInt(3)];
                    AttributeModifier modifier = new AttributeModifier(id, (random.nextInt(80) - 30) / 16.0, how);
                    int what = random.nextInt(6);
                    b.append("; ").append(what).append(' ');
                    try {
                        switch (what) {
                            case 0 -> its.addTransientModifier(modifier);
                            case 1 -> its.addPermanentModifier(modifier);
                            case 2 -> its.addOrUpdateTransientModifier(modifier);
                            case 3 -> b.append(its.removeModifier(id));
                            case 4 -> its.addOrReplacePermanentModifier(modifier);
                            default -> its.setBaseValue(random.nextInt(90) / 32.0 - 0.5);
                        }
                    } catch (IllegalArgumentException e) {
                        b.append(e.getMessage());
                    }
                    b.append(its.getValue()).append('/').append(its.getBaseValue()).append('/').append(its.getModifiers().size()).append(its.hasModifier(id)).append(its.getModifier(id) == null ? "" : its.getModifier(id).amount());
                }
                CompoundTag kept = its.save();
                b.append("; ").append(kept.getString("id")).append(kept.getDouble("base")).append(kept.contains("modifiers") ? kept.getList("modifiers", 10).size() : -1);
                its.removeModifiers();
                b.append("; ").append(its.getValue());
                its.load(kept);
                b.append("; ").append(its.getValue()).append(one.getAttributeValue(its.getAttribute()));
                gone(one);
                return b;
            });
        }
    }
}
