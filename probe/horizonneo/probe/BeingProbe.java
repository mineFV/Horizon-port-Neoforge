package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingLookControl;
import net.minecraft.world.entity.ai.control.SmoothSwimmingMoveControl;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.EatBlockGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.RandomSwimmingGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.entity.ai.navigation.WaterBoundPathNavigation;
import net.minecraft.world.entity.ai.util.AirAndWaterRandomPos;
import net.minecraft.world.entity.ai.util.AirRandomPos;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.ai.util.HoverRandomPos;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * What lives, of a mod's own classes: the ways it finds, how it walks, swims, flies and falls, what it means to do, whom it is after, how it grows, loves and is tamed. In a server, its overworld, ticked by
 * hand; with the stand-ins, a world that keeps the blocks and the bodies (probe/natives/HorizonAsk.java). Called by OwnEntityProbe, once its attributes are given.
 */
final class BeingProbe {
    private BeingProbe() {}

    static final DeferredHolder<EntityType<?>, EntityType<Beast>> BEAST = EntityTypeProbe.ENTITIES.register("beast",
            () -> EntityType.Builder.<Beast>of(Beast::new, MobCategory.CREATURE).sized(0.9F, 1.4F).eyeHeight(1.3F).build("beast"));
    static final DeferredHolder<EntityType<?>, EntityType<Tamed>> TAMED = EntityTypeProbe.ENTITIES.register("tamed",
            () -> EntityType.Builder.<Tamed>of(Tamed::new, MobCategory.CREATURE).sized(0.6F, 0.85F).build("tamed"));
    static final DeferredHolder<EntityType<?>, EntityType<Foe>> FOE = EntityTypeProbe.ENTITIES.register("foe",
            () -> EntityType.Builder.<Foe>of(Foe::new, MobCategory.MONSTER).sized(0.6F, 1.95F).eyeHeight(1.74F).build("foe"));

    static void attributes(EntityAttributeCreationEvent event) {
        event.put(BEAST.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.FLYING_SPEED, 0.6).build());
        event.put(TAMED.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 8.0).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.ATTACK_DAMAGE, 2.0).build());
        event.put(FOE.get(), Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.23).add(Attributes.ATTACK_DAMAGE, 3.0).add(Attributes.FOLLOW_RANGE, 35.0).build());
    }

    /** How the next one made goes: 0 on foot, 1 in water, 2 in the air, 3 both on land and in water, 4 up the walls. */
    static int goes;

    private static PathNavigation way(Mob mob, Level level) {
        return switch (goes) {
            case 1 -> new WaterBoundPathNavigation(mob, level);
            case 2 -> new FlyingPathNavigation(mob, level);
            case 3 -> new AmphibiousPathNavigation(mob, level);
            case 4 -> new WallClimberNavigation(mob, level);
            default -> new GroundPathNavigation(mob, level);
        };
    }

    static class Beast extends Animal {
        final int kind = goes;

        Beast(EntityType<? extends Beast> type, Level level) {
            super(type, level);
            if (kind == 1) {
                moveControl = new SmoothSwimmingMoveControl(this, 85, 10, 0.02F, 0.1F, true);
                lookControl = new SmoothSwimmingLookControl(this, 10);
            }
            if (kind == 2) moveControl = new FlyingMoveControl(this, 20, true);
        }

        @Override
        protected PathNavigation createNavigation(Level level) {
            return way(this, level);
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return stack.is(Items.APPLE);
        }

        @Override
        public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
            return BEAST.get().create(level);
        }

        /** By where it is alone: the server's light under what is put here comes when it comes. */
        @Override
        public float getWalkTargetValue(BlockPos pos, net.minecraft.world.level.LevelReader level) {
            return Math.floorMod(pos.getX() * 31 + pos.getY() * 7 + pos.getZ() * 13, 5);
        }

        float likes(BlockPos pos) {
            return super.getWalkTargetValue(pos, level());
        }

        CompoundTag kept() {
            CompoundTag all = new CompoundTag(), tag = new CompoundTag();
            addAdditionalSaveData(all);
            for (String key : List.of("Age", "ForcedAge", "InLove", "LoveCause")) if (all.contains(key)) tag.put(key, all.get(key));
            return tag;
        }

        void reads(CompoundTag tag) {
            readAdditionalSaveData(tag);
        }
    }

    static class Tamed extends TamableAnimal {
        Tamed(EntityType<? extends Tamed> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean isFood(ItemStack stack) {
            return stack.is(Items.BEEF);
        }

        @Override
        public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
            return null;
        }

        /** But whose it is. */
        CompoundTag kept() {
            CompoundTag all = new CompoundTag(), tag = new CompoundTag();
            addAdditionalSaveData(all);
            for (String key : List.of("Age", "ForcedAge", "InLove", "Sitting")) if (all.contains(key)) tag.put(key, all.get(key));
            tag.putBoolean("owned", all.hasUUID("Owner"));
            return tag;
        }
    }

    static class Foe extends Monster {
        Foe(EntityType<? extends Foe> type, Level level) {
            super(type, level);
        }
    }

    // ---- the place

    static final int X = 20, Y = 200, Z = 20;

    static BlockState block(String text) {
        String id = text.contains("[") ? text.substring(0, text.indexOf('[')) : text;
        BlockState state = BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
        if (!text.contains("[")) return state;
        for (String pair : text.substring(text.indexOf('[') + 1, text.length() - 1).split(",")) state = with(state, pair.substring(0, pair.indexOf('=')), pair.substring(pair.indexOf('=') + 1));
        return state;
    }

    private static <T extends Comparable<T>> BlockState with(BlockState state, String name, String value) {
        @SuppressWarnings("unchecked")
        net.minecraft.world.level.block.state.properties.Property<T> p = (net.minecraft.world.level.block.state.properties.Property<T>) state.getBlock().getStateDefinition().getProperty(name);
        return state.setValue(p, p.getValue(value).orElseThrow());
    }

    private static final List<BlockPos> SET = new ArrayList<>();

    /** A block put there: its neighbours aren't told, nothing flows. */
    static void put(ServerLevel level, int x, int y, int z, String text) {
        BlockPos at = new BlockPos(X + x, Y + y, Z + z);
        level.setBlock(at, block(text), 2 | 16);
        SET.add(at);
    }

    static void clear(ServerLevel level) {
        for (BlockPos at : SET) level.setBlock(at, block("minecraft:air"), 2 | 16);
        SET.clear();
        turnEnded();
    }

    static void floor(ServerLevel level, int size, String text) {
        for (int x = 0; x < size; x++) for (int z = 0; z < size; z++) put(level, x, -1, z, text);
    }

    static <M extends Mob> M there(ServerLevel level, EntityType<M> type, double x, double y, double z, long seed) {
        M mob = type.create(level);
        mob.moveTo(X + x, Y + y, Z + z, 0.0F, 0.0F);
        mob.setYBodyRot(0.0F);
        mob.setYHeadRot(0.0F);
        level.addFreshEntity(mob);
        mob.getRandom().setSeed(seed);
        return mob;
    }

    static void gone(Entity... all) {
        for (Entity e : all) if (e != null && !e.isRemoved()) e.discard();
    }

    static String node(Node n) {
        return (n.x - X) + "," + (n.y - Y) + "," + (n.z - Z) + "/" + n.type + "/" + n.costMalus;
    }

    static String way(Path path) {
        if (path == null) return "none";
        StringBuilder b = new StringBuilder().append(path.getNodeCount()).append(path.canReach() ? " reached " : " short ").append(path.getTarget().offset(-X, -Y, -Z).toShortString()).append(' ').append(path.getDistToTarget());
        for (int i = 0; i < path.getNodeCount(); i++) b.append(' ').append(node(path.getNode(i)));
        return b.toString();
    }

    // ---- the ways it finds

    private static final String[] MIX = {"minecraft:stone", "minecraft:stone", "minecraft:stone", "minecraft:water[level=0]", "minecraft:short_grass", "minecraft:oak_stairs", "minecraft:snow[layers=2]", "minecraft:snow[layers=7]",
        "minecraft:chest", "minecraft:lava[level=0]", "minecraft:powder_snow", "minecraft:oak_fence", "minecraft:oak_door", "minecraft:magma_block", "minecraft:fire"};

    /** A place made by chance: a floor with holes, things on it, some of them two high. */
    private static void rough(ServerLevel level, Random random, int size, int wet) {
        for (int x = 0; x < size; x++) for (int z = 0; z < size; z++) {
            if (random.nextInt(14) != 0) put(level, x, -1, z, "minecraft:stone");
            else if (random.nextBoolean()) put(level, x, -3, z, "minecraft:stone");
            if (wet == 2) {
                for (int y = 0; y < 3; y++) put(level, x, y, z, random.nextInt(7) == 0 ? "minecraft:stone" : "minecraft:water[level=0]");
                continue;
            }
            if (random.nextInt(4) != 0) continue;
            String what = MIX[random.nextInt(MIX.length)];
            // A fire on nothing goes out in the game.
            if (what.equals("minecraft:fire")) put(level, x, -1, z, "minecraft:stone");
            put(level, x, 0, z, what);
            if (random.nextInt(3) == 0) put(level, x, 1, z, MIX[random.nextInt(4)]);
        }
    }

    private static void ways(ServerLevel level) {
        for (int kind = 0; kind < 5; kind++) for (int round = 0; round < (kind == 0 ? 24 : 8); round++) {
            int how = kind, n = round;
            Random random = new Random(1000L * kind + round);
            rough(level, random, 12, kind == 1 ? 2 : 0);
            int[][] at = new int[3][];
            for (int i = 0; i < 3; i++) at[i] = new int[] {random.nextInt(12), kind == 2 ? random.nextInt(5) : kind == 1 ? random.nextInt(3) : 0, random.nextInt(12)};
            goes = kind;
            boolean small = random.nextBoolean(), floats = random.nextBoolean(), opens = random.nextBoolean();
            p("being ways " + kind + " " + round, () -> {
                StringBuilder b = new StringBuilder();
                Mob mob = small ? TAMED.get().create(level) : BEAST.get().create(level);
                if (small && how != 0) mob = BEAST.get().create(level);
                mob.moveTo(X + at[0][0] + 0.5, Y + at[0][1], Z + at[0][2] + 0.5, 0.0F, 0.0F);
                mob.setOnGround(true);
                mob.getNavigation().setCanFloat(floats);
                if (mob.getNavigation() instanceof GroundPathNavigation ground) ground.setCanOpenDoors(opens);
                for (int i = 1; i < 3; i++) b.append(i == 1 ? "" : " | ").append(way(mob.getNavigation().createPath(X + at[i][0], Y + at[i][1], Z + at[i][2], n % 3)));
                return b;
            });
            clear(level);
        }
        goes = 0;
    }

    // ---- how it goes

    /** In the stand-ins', a turn of the bridge's is over: what was asked in it is asked again. */
    static void turnEnded() {
        if (GameProbe.LEVEL != null) return;
        try {
            Class.forName("net.minecraft.world.entity.HorizonEntities").getMethod("turnEnded").invoke(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** One tick of its own: of the stand-ins', between what became of its body and where it goes (HorizonEntities.tick), as the bridge has it. */
    static void tick(ServerLevel level, Entity one) {
        if (GameProbe.LEVEL != null) {
            level.tickNonPassenger(one);
            return;
        }
        try {
            Class.forName("net.minecraft.world.entity.HorizonEntities").getMethod("tick", int.class).invoke(null, Integer.parseInt((String) Entity.class.getMethod("horizonKey").invoke(one)));
            turnEnded();
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw e.getCause() instanceof RuntimeException r ? r : new IllegalStateException(e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static String at(Mob m) {
        Vec3 way = m.getDeltaMovement();
        return (m.getX() - X) + "," + (m.getY() - Y) + "," + (m.getZ() - Z) + " " + way.x + "," + way.y + "," + way.z + " " + m.getYRot() + "/" + m.getXRot() + "/" + m.getVisualRotationYInDegrees() + "/" + m.getYHeadRot() + (m.onGround() ? " stands" : "") + (m.getNavigation().isDone() ? " done" : "");
    }

    /** Where it is and how it is turned, every so many ticks. */
    private static StringBuilder goes(ServerLevel level, Mob mob, int ticks, int each) {
        StringBuilder b = new StringBuilder();
        for (int i = 1; i <= ticks; i++) {
            tick(level, mob);
            if (i % each == 0) b.append(i).append(": ").append(at(mob)).append("; ");
        }
        return b;
    }

    private static void moves(ServerLevel level) {
        String[][] places = {
            {"flat"}, {"stairs", "4 0 5 minecraft:oak_stairs[facing=east]", "5 0 5 minecraft:stone", "6 0 5 minecraft:stone"}, {"block", "4 0 4 minecraft:stone", "4 0 5 minecraft:stone", "4 0 6 minecraft:stone"},
            {"snow", "3 0 5 minecraft:snow[layers=3]", "4 0 5 minecraft:snow[layers=5]", "5 0 5 minecraft:snow[layers=7]"}, {"wall", "4 0 4 minecraft:stone", "4 0 5 minecraft:stone", "4 0 6 minecraft:stone", "4 1 4 minecraft:stone", "4 1 5 minecraft:stone", "4 1 6 minecraft:stone"},
            {"ice", "3 -1 5 minecraft:ice", "4 -1 5 minecraft:ice", "5 -1 5 minecraft:ice", "6 -1 5 minecraft:ice"}, {"soul sand", "3 -1 5 minecraft:soul_sand", "4 -1 5 minecraft:soul_sand", "5 -1 5 minecraft:soul_sand"},
            {"pool", "3 -1 4 minecraft:water[level=0]", "3 -1 5 minecraft:water[level=0]", "3 -1 6 minecraft:water[level=0]", "4 -1 4 minecraft:water[level=0]", "4 -1 5 minecraft:water[level=0]", "4 -1 6 minecraft:water[level=0]", "3 -2 4 minecraft:stone",
                "3 -2 5 minecraft:stone", "3 -2 6 minecraft:stone", "4 -2 4 minecraft:stone", "4 -2 5 minecraft:stone", "4 -2 6 minecraft:stone"},
        };
        for (String[] place : places) for (int kind : new int[] {0, 2, 4}) {
            floor(level, 11, "minecraft:stone");
            for (int i = 1; i < place.length; i++) {
                String[] w = place[i].split(" ");
                put(level, Integer.parseInt(w[0]), Integer.parseInt(w[1]), Integer.parseInt(w[2]), w[3]);
            }
            goes = kind;
            p("being goes " + place[0] + " " + kind, () -> {
                Beast beast = there(level, BEAST.get(), 1.5, 0, 5.5, 7);
                goes(level, beast, 3, 1);
                boolean went = beast.getNavigation().moveTo(X + 8.5, Y, Z + 5.5, 1.0);
                StringBuilder b = new StringBuilder().append(went).append(' ').append(way(beast.getNavigation().getPath())).append("; ").append(goes(level, beast, 70, 5));
                gone(beast);
                return b;
            });
            clear(level);
        }
        goes = 0;
        for (double high : new double[] {0.5, 2.9, 3.3, 4.5, 9}) {
            floor(level, 5, "minecraft:stone");
            p("being falls " + high, () -> {
                Beast beast = there(level, BEAST.get(), 2.5, high, 2.5, 7);
                StringBuilder b = goes(level, beast, 24, 3).append(beast.getHealth()).append(' ').append(beast.isAlive());
                gone(beast);
                return b;
            });
            clear(level);
        }
        for (int deep = 1; deep < 5; deep++) for (int kind : new int[] {0, 1, 3}) {
            int depth = deep;
            for (int x = 0; x < 9; x++) for (int z = 0; z < 9; z++) for (int y = -1; y < 5; y++) {
                boolean side = x == 0 || z == 0 || x == 8 || z == 8 || y < 0;
                if (side || y < depth) put(level, x, y, z, side ? "minecraft:stone" : "minecraft:water[level=0]");
            }
            goes = kind;
            p("being swims " + deep + " " + kind, () -> {
                Beast beast = there(level, BEAST.get(), 2.5, 0, 2.5, 7);
                goes(level, beast, 3, 1);
                boolean went = beast.getNavigation().moveTo(X + 6.5, Y + Math.min(depth, 3) - 1, Z + 6.5, 1.2);
                StringBuilder b = new StringBuilder().append(went).append(' ').append(way(beast.getNavigation().getPath())).append("; ").append(goes(level, beast, 60, 6));
                gone(beast);
                return b;
            });
            clear(level);
        }
        goes = 0;
    }

    /** The stand-ins are given what of the game's tags is asked of the blocks put here, whole; then those they had. */
    static void tags(String text, boolean whole) {
        tags("block", text, whole);
    }

    static void tags(String registry, String text, boolean whole) {
        if (GameProbe.LEVEL != null) return;
        try {
            Class.forName("net.minecraft.tags.HorizonTags").getMethod("given", String.class, String.class, boolean.class).invoke(null, registry, text, whole);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void given() {
        tags(TagProbe.BLOCK_TAGS + ";minecraft:crystal_sound_blocks=minecraft:amethyst_block;minecraft:climbable=minecraft:ladder,minecraft:vine;minecraft:fences=minecraft:oak_fence;minecraft:doors=minecraft:oak_door;minecraft:wooden_doors=minecraft:oak_door"
                + ";minecraft:animals_spawnable_on=minecraft:grass_block"
                + ";minecraft:fall_damage_resetting=minecraft:ladder,minecraft:vine,minecraft:sweet_berry_bush,minecraft:cobweb;minecraft:dirt=minecraft:dirt,minecraft:grass_block,minecraft:podzol,minecraft:mud,minecraft:moss_block", true);
        tags("item", TagProbe.ITEM_TAGS + ";minecraft:freeze_immune_wearables=minecraft:leather_boots", true);
    }

    static void taken() {
        tags(TagProbe.BLOCK_TAGS, false);
        tags("item", TagProbe.ITEM_TAGS, false);
    }

    static void run(ServerLevel level) {
        ways(level);
        moves(level);
        picks(level);
        wanders(level);
        grows(level);
        guests(level);
        fights(level);
        BeingMoreProbe.run(level);
        PlantProbe.run(level);
        SmallProbe.run(level);
        LoadProbe.things();
        TankProbe.run(level);
    }

    // ---- what it means to do

    /** The game's time, for what is done once in so many ticks: the stand-ins' world's, or the server's own. */
    static void time(ServerLevel level, long time) {
        try {
            if (GameProbe.LEVEL == null) Class.forName("net.minecraft.world.level.HorizonAsk").getField("time").setLong(null, time);
            else {
                Object data = level.getClass().getMethod("getLevelData").invoke(level);
                data.getClass().getMethod("setGameTime", long.class).invoke(data, time);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** What each of them does over some ticks: which of its goals are at it when that changes, and where it is every so often. */
    static StringBuilder lives(ServerLevel level, int ticks, int each, Mob... all) {
        StringBuilder b = new StringBuilder();
        String[] was = new String[all.length];
        for (int i = 1; i <= ticks; i++) {
            time(level, 1000 + i);
            for (int k = 0; k < all.length; k++) {
                Mob m = all[k];
                if (m.isRemoved()) continue;
                tick(level, m);
                StringBuilder now = new StringBuilder();
                m.goalSelector.getAvailableGoals().forEach(g -> now.append(g.isRunning() ? g.getGoal().getClass().getSimpleName() + " " : ""));
                m.targetSelector.getAvailableGoals().forEach(g -> now.append(g.isRunning() ? g.getGoal().getClass().getSimpleName() + " " : ""));
                now.append(m.getTarget() == null ? "" : "after " + m.getTarget().getType() + " ").append(m.isAggressive() ? "angry " : "").append(m.getHealth());
                if (!now.toString().equals(was[k])) b.append(i).append('#').append(k).append(' ').append(was[k] = now.toString()).append("; ");
                if (i % each == 0) b.append(i).append('#').append(k).append(' ').append(at(m)).append("; ");
            }
        }
        time(level, 0);
        return b;
    }

    /** By its number, one's goals think at the odd ticks or the even ones: made again until it is an even one's. */
    static <M extends Mob> M even(ServerLevel level, EntityType<M> type, double x, double y, double z, long seed) {
        while (true) {
            M mob = there(level, type, x, y, z, seed);
            if (mob.getId() % 2 == 0) return mob;
            gone(mob);
        }
    }

    static String place(Vec3 at) {
        return at == null ? "none" : (at.x - X) + "," + (at.y - Y) + "," + (at.z - Z);
    }

    /** Where chance sends it: by each of the ways to choose. */
    private static void picks(ServerLevel level) {
        put(level, 1, 0, 1, "minecraft:grass_block");
        p("being likes", () -> {
            Beast beast = BEAST.get().create(level);
            Foe foe = FOE.get().create(level);
            BlockPos grass = new BlockPos(X + 1, Y + 1, Z + 1), air = new BlockPos(X + 3, Y + 1, Z + 3);
            // The light there is each world's own; what they make of it is not.
            return beast.likes(grass) + " " + (beast.likes(air) == level.getPathfindingCostFromLightLevels(air)) + (foe.getWalkTargetValue(grass) == -level.getPathfindingCostFromLightLevels(grass))
                    + (foe.getWalkTargetValue(air) == -level.getPathfindingCostFromLightLevels(air));
        });
        clear(level);
        for (int kind = 0; kind < 4; kind++) for (int round = 0; round < 3; round++) {
            int how = kind, n = round;
            Random random = new Random(77L * kind + round);
            rough(level, random, 16, 0);
            goes = kind;
            p("being picks " + kind + " " + round, () -> {
                StringBuilder b = new StringBuilder();
                Beast beast = BEAST.get().create(level);
                beast.moveTo(X + 8.5, Y + (how == 2 ? n : 0), Z + 8.5, 40.0F * n, 0.0F);
                if (n == 2) beast.restrictTo(new BlockPos(X + 4, Y, Z + 4), 8);
                Vec3 way = beast.getViewVector(0.0F), from = new Vec3(X + 3, Y + 1, Z + 4);
                for (int seed = 0; seed < 25; seed++) {
                    beast.getRandom().setSeed(seed);
                    b.append(place(DefaultRandomPos.getPos(beast, 10, 7))).append(' ').append(place(DefaultRandomPos.getPosAway(beast, 16, 7, from))).append(' ').append(place(DefaultRandomPos.getPosTowards(beast, 16, 7, from, Math.PI / 2))).append(' ');
                    b.append(place(LandRandomPos.getPos(beast, 10, 7))).append(' ').append(place(LandRandomPos.getPosAway(beast, 16, 7, from))).append(' ').append(place(LandRandomPos.getPosTowards(beast, 16, 7, from))).append(' ');
                    b.append(place(HoverRandomPos.getPos(beast, 8, 7, way.x, way.z, (float) (Math.PI / 2), 3, 1))).append(' ').append(place(AirAndWaterRandomPos.getPos(beast, 8, 4, -2, way.x, way.z, (float) (Math.PI / 2)))).append(' ');
                    b.append(place(AirRandomPos.getPosTowards(beast, 8, 7, -2, from, Math.PI / 10))).append("; ");
                }
                return b;
            });
            clear(level);
        }
        goes = 0;
    }

    private static void wanders(ServerLevel level) {
        for (int seed = 0; seed < 4; seed++) for (String how : new String[] {"stroll", "dry", "fly", "swim", "around"}) {
            int by = seed;
            for (int x = 0; x < 20; x++) for (int z = 0; z < 20; z++) {
                boolean wet = how.equals("swim") || how.equals("dry") && x > 12;
                put(level, x, wet ? -3 : -1, z, "minecraft:stone");
                if (wet) for (int y = -2; y < (how.equals("swim") ? 2 : 0); y++) put(level, x, y, z, "minecraft:water[level=0]");
            }
            put(level, 5, 0, 7, "minecraft:stone");
            put(level, 9, 0, 9, "minecraft:oak_fence");
            goes = how.equals("fly") ? 2 : how.equals("swim") ? 1 : 0;
            p("being wanders " + how + " " + seed, () -> {
                Beast beast = even(level, BEAST.get(), 10.5, 0, 10.5, 100 + by);
                beast.goalSelector.addGoal(1, switch (how) {
                    case "stroll" -> new RandomStrollGoal(beast, 1.0, 20);
                    case "dry" -> new WaterAvoidingRandomStrollGoal(beast, 1.2, 0.3F);
                    case "fly" -> new WaterAvoidingRandomFlyingGoal(beast, 1.0);
                    case "swim" -> new RandomSwimmingGoal(beast, 1.0, 10);
                    default -> new RandomLookAroundGoal(beast);
                });
                StringBuilder b = lives(level, 160, 20, beast);
                gone(beast);
                return b;
            });
            clear(level);
        }
        goes = 0;
        for (int seed = 0; seed < 3; seed++) {
            int by = seed;
            floor(level, 16, "minecraft:stone");
            for (int x = 0; x < 16; x++) put(level, x, 0, 8, x == 5 ? "minecraft:oak_door" : "minecraft:stone");
            for (int x = 0; x < 16; x++) put(level, x, 1, 8, x == 5 ? "minecraft:oak_door[half=upper]" : "minecraft:stone");
            put(level, 12, 0, 12, "minecraft:chest");
            p("being goes to a block " + seed, () -> {
                Tamed tamed = even(level, TAMED.get(), 5.5, 0, 3.5, 200 + by);
                ((GroundPathNavigation) tamed.getNavigation()).setCanOpenDoors(true);
                Seeks seeks = new Seeks(tamed, by);
                tamed.goalSelector.addGoal(1, new OpenDoorGoal(tamed, by != 2));
                tamed.goalSelector.addGoal(2, seeks);
                StringBuilder b = lives(level, 220, 20, tamed).append(seeks.said()).append(level.getBlockState(new BlockPos(X + 5, Y, Z + 8)));
                gone(tamed);
                return b;
            });
            clear(level);
            floor(level, 16, "minecraft:stone");
            p("being goes back " + seed, () -> {
                Beast beast = even(level, BEAST.get(), 1.5, 0, 1.5, 300 + by);
                beast.restrictTo(new BlockPos(X + 12, Y, Z + 12), 3);
                beast.goalSelector.addGoal(1, new MoveTowardsRestrictionGoal(beast, 1.0));
                String held = beast.isWithinRestriction() + " " + beast.isWithinRestriction(new BlockPos(X + 12, Y, Z + 14)) + beast.isWithinRestriction(new BlockPos(X + 12, Y, Z + 15)) + beast.hasRestriction() + beast.getRestrictRadius();
                StringBuilder b = lives(level, 160, 20, beast).append(held);
                beast.clearRestriction();
                b.append(beast.hasRestriction()).append(beast.isWithinRestriction()).append(beast.getRestrictRadius());
                gone(beast);
                return b;
            });
            clear(level);
        }
        for (String under : new String[] {"minecraft:grass_block", "minecraft:short_grass", "minecraft:dirt"}) {
            floor(level, 6, under.equals("minecraft:short_grass") ? "minecraft:stone" : under);
            if (under.equals("minecraft:short_grass")) put(level, 2, 0, 2, under);
            p("being eats " + under, () -> {
                Beast beast = even(level, BEAST.get(), 2.5, 0, 2.5, 5);
                beast.setBaby(true);
                EatBlockGoal eats = new EatBlockGoal(beast);
                beast.goalSelector.addGoal(1, eats);
                StringBuilder b = lives(level, 400, 400, beast).append(eats.getEatAnimationTick()).append(level.getBlockState(new BlockPos(X + 2, Y, Z + 2))).append(level.getBlockState(new BlockPos(X + 2, Y - 1, Z + 2)));
                gone(beast);
                return b;
            });
            clear(level);
        }
        for (int deep = 2; deep < 6; deep += 3) {
            int depth = deep;
            for (int x = 0; x < 9; x++) for (int z = 0; z < 9; z++) for (int y = -1; y < 7; y++) {
                boolean side = x == 0 || z == 0 || x == 8 || z == 8 || y < 0;
                if (side || y < depth) put(level, x, y, z, side ? "minecraft:stone" : "minecraft:water[level=0]");
            }
            p("being floats " + deep, () -> {
                Beast beast = even(level, BEAST.get(), 4.5, 0, 4.5, 77);
                beast.goalSelector.addGoal(0, new FloatGoal(beast));
                StringBuilder b = lives(level, 60, 5, beast);
                gone(beast);
                return b;
            });
            clear(level);
        }
    }

    /** It seeks chests. */
    private static class Seeks extends MoveToBlockGoal {
        private final Mob who;

        Seeks(PathfinderMob mob, int first) {
            super(mob, 1.0, 16, 2);
            nextStartTick = first;
            who = mob;
        }

        @Override
        protected boolean isValidTarget(net.minecraft.world.level.LevelReader level, BlockPos pos) {
            return level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.CHEST);
        }

        String said() {
            return blockPos.offset(-X, -Y, -Z) + " " + nextStartTick + " " + tryTicks + " " + isReachedTarget() + acceptedDistance() + canContinueToUse() + (who == null) + " ";
        }
    }

    // ---- how it grows, and loves

    private static void grows(ServerLevel level) {
        for (int ticks : new int[] {24000, 12345, 500, 201, 200, 199, 20, 1, 0, -50, -250}) p("being fed grows " + ticks, () -> AgeableMob.getSpeedUpSecondsWhenFeeding(ticks));
        for (int age : new int[] {-24000, -300, -20, -1, 0, 1, 6000}) p("being ages from " + age, () -> {
            Beast beast = BEAST.get().create(level);
            StringBuilder b = new StringBuilder();
            beast.setAge(age);
            b.append(beast.getAge()).append(beast.isBaby()).append(beast.canBreed()).append(beast.canFallInLove()).append(beast.getAgeScale()).append(beast.getBbWidth()).append(' ').append(beast.getBbHeight()).append(' ').append(beast.getEyeHeight());
            beast.ageUp(3);
            b.append(" up ").append(beast.getAge()).append(beast.kept());
            beast.ageUp(5, true);
            b.append(" forced ").append(beast.getAge()).append(beast.kept());
            beast.ageUp(100000, true);
            b.append(" whole ").append(beast.getAge()).append(beast.kept());
            beast.setBaby(true);
            b.append(" young ").append(beast.getAge()).append(beast.isBaby()).append(beast.getBbHeight());
            beast.setBaby(false);
            CompoundTag tag = new CompoundTag();
            tag.putInt("Age", age);
            tag.putInt("ForcedAge", 7);
            tag.putInt("InLove", 33);
            beast.reads(tag);
            return b.append(" read ").append(beast.kept()).append(beast.isInLove()).append(beast.getInLoveTime());
        });
        floor(level, 12, "minecraft:stone");
        p("being ages", () -> {
            StringBuilder b = new StringBuilder();
            for (int[] of : new int[][] {{-3, 0}, {3, 0}, {0, 25}, {5, 25}}) {
                Beast beast = there(level, BEAST.get(), 5.5, 0, 5.5, 3);
                beast.setAge(of[0]);
                beast.setInLoveTime(of[1]);
                for (int i = 0; i < 6; i++) {
                    tick(level, beast);
                    b.append(beast.getAge()).append('/').append(beast.getInLoveTime()).append(beast.isInLove()).append(' ');
                }
                gone(beast);
            }
            return b;
        });
        for (int seed = 0; seed < 3; seed++) {
            int by = seed;
            p("being breeds " + seed, () -> {
                Beast one = even(level, BEAST.get(), 2.5, 0, 2.5, 400 + by), other = even(level, BEAST.get(), 8.5, 0, 6.5, 500 + by), third = even(level, BEAST.get(), 9.5, 0, 9.5, 600 + by);
                for (Beast b : List.of(one, other, third)) b.goalSelector.addGoal(1, new BreedGoal(b, 1.0));
                StringBuilder b = new StringBuilder().append(one.canMate(other)).append(one.canMate(one));
                one.setInLove(null);
                other.setInLoveTime(600);
                if (by == 2) third.setInLoveTime(500);
                b.append(one.canMate(other)).append(one.canMate(one)).append(one.getInLoveTime()).append(one.getLoveCause()).append("; ");
                b.append(lives(level, 110, 20, one, other, third));
                List<Beast> all = level.getEntitiesOfClass(Beast.class, one.getBoundingBox().inflate(12));
                b.append(all.size());
                for (Beast each : all) b.append(' ').append(each.getAge()).append('/').append(each.getInLoveTime()).append(each == one || each == other || each == third ? "" : " young at " + (each.getX() - X) + "," + (each.getZ() - Z) + " " + each.getYRot() + (each.position().equals(one.position()) || each.position().equals(other.position())));
                gone(all.toArray(new Entity[0]));
                return b;
            });
            p("being follows " + seed, () -> {
                Beast young = even(level, BEAST.get(), 1.5, 0, 1.5, 700 + by), old = even(level, BEAST.get(), 8.5, 0, 3.5, 800 + by), far = even(level, BEAST.get(), 11.5, 0, 11.5, 900 + by);
                young.setBaby(true);
                young.goalSelector.addGoal(1, new FollowParentGoal(young, 1.1));
                old.goalSelector.addGoal(1, new RandomStrollGoal(old, 1.0, 10));
                StringBuilder b = lives(level, 120, 20, young, old, far);
                gone(young, old, far);
                return b;
            });
        }
        clear(level);
        p("being comes with others", () -> {
            StringBuilder b = new StringBuilder();
            for (int seed = 0; seed < 6; seed++) {
                net.minecraft.world.entity.SpawnGroupData group = seed == 4 ? new AgeableMob.AgeableMobGroupData(false) : seed == 5 ? new AgeableMob.AgeableMobGroupData(0.9F) : null;
                level.getRandom().setSeed(seed);
                for (int i = 0; i < 8; i++) {
                    Beast beast = BEAST.get().create(level);
                    beast.moveTo(X + 1, Y, Z + 1);
                    group = beast.finalizeSpawn(level, level.getCurrentDifficultyAt(beast.blockPosition()), net.minecraft.world.entity.MobSpawnType.NATURAL, group);
                    AgeableMob.AgeableMobGroupData of = (AgeableMob.AgeableMobGroupData) group;
                    b.append(beast.getAge()).append(beast.isLeftHanded() ? "l" : "").append(' ').append(of.getGroupSize()).append(of.isShouldSpawnBaby()).append(of.getBabySpawnChance()).append(' ').append(beast.getAttributeValue(Attributes.FOLLOW_RANGE)).append(beast.getSpawnType()).append(' ');
                }
                b.append("| ");
            }
            return b;
        });
    }

    // ---- those who come

    /** A player who stands there, with that in their hand: the server's a fake one among its own; the stand-ins' one of their world's. */
    static Player visitor(ServerLevel level, double x, double y, double z, String item) {
        try {
            if (GameProbe.LEVEL == null) {
                Class.forName("net.minecraft.world.level.HorizonAsk").getMethod("visit", double.class, double.class, double.class, String.class).invoke(null, X + x, Y + y, Z + z, item);
                Class.forName("net.minecraft.world.entity.HorizonEntities").getMethod("turnEnded").invoke(null);
                return level.players().get(0);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        net.minecraft.server.level.ServerPlayer fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        if (!level.players().contains(fake)) level.players().add(fake);
        fake.setPos(X + x, Y + y, Z + z);
        fake.setYRot(0);
        fake.setXRot(0);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, item.isEmpty() ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(item)), 5));
        return fake;
    }

    static void leaves(ServerLevel level) {
        try {
            if (GameProbe.LEVEL == null) Class.forName("net.minecraft.world.level.HorizonAsk").getMethod("leaves").invoke(null);
            else level.players().clear();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void guests(ServerLevel level) {
        for (int seed = 0; seed < 3; seed++) for (boolean shy : new boolean[] {false, true}) {
            int by = seed;
            floor(level, 16, "minecraft:stone");
            p("being tempted " + seed + " " + shy, () -> {
                Beast beast = even(level, BEAST.get(), 2.5, 0, 2.5, 1000 + by);
                TemptGoal tempt = new TemptGoal(beast, 1.1, stack -> stack.is(Items.APPLE), shy);
                beast.goalSelector.addGoal(1, tempt);
                visitor(level, 9.5, 0, 6.5, "minecraft:stone");
                StringBuilder b = lives(level, 10, 10, beast);
                visitor(level, 9.5, 0, 6.5, "minecraft:apple");
                b.append(" | ").append(lives(level, 40, 10, beast)).append(tempt.isRunning());
                visitor(level, 9.5, 0, 7.0, "minecraft:apple");
                b.append(" | ").append(lives(level, 70, 10, beast)).append(tempt.isRunning());
                gone(beast);
                leaves(level);
                return b;
            });
            if (shy) continue;
            p("being shuns " + seed, () -> {
                Beast beast = even(level, BEAST.get(), 5.5, 0, 5.5, 1100 + by);
                beast.goalSelector.addGoal(1, new AvoidEntityGoal<>(beast, Player.class, 8.0F, 1.0, 1.5));
                visitor(level, 9.5, 0, 6.5, "");
                StringBuilder b = lives(level, 100, 10, beast);
                gone(beast);
                leaves(level);
                return b;
            });
            p("being looks " + seed, () -> {
                Beast beast = even(level, BEAST.get(), 5.5, 0, 5.5, 1200 + by);
                beast.goalSelector.addGoal(1, new LookAtPlayerGoal(beast, Player.class, 8.0F, 0.2F));
                visitor(level, 9.5, 0, 8.5, "");
                StringBuilder b = lives(level, 100, 10, beast);
                gone(beast);
                leaves(level);
                return b;
            });
            p("being followed " + seed, () -> {
                Tamed pet = even(level, TAMED.get(), 2.5, 0, 2.5, 1300 + by);
                Player player = visitor(level, 13.5, 0, 11.5, "");
                StringBuilder b = new StringBuilder().append(pet.isTame()).append(pet.getOwnerUUID() == null).append(pet.getOwner() == null).append(pet.isOwnedBy(player)).append(pet.canAttack(player));
                pet.tame(player);
                b.append(pet.isTame()).append(player.getUUID().equals(pet.getOwnerUUID())).append(pet.getOwner() == player).append(pet.isOwnedBy(player)).append(pet.canAttack(player)).append(pet.isAlliedTo(player)).append(pet.unableToMoveToOwner()).append(pet.shouldTryTeleportToOwner());
                pet.goalSelector.addGoal(1, new SitWhenOrderedToGoal(pet));
                pet.goalSelector.addGoal(2, new FollowOwnerGoal(pet, 1.0, 6.0F, 2.0F));
                b.append("; ").append(lives(level, by == 0 ? 20 : 90, 10, pet));
                visitor(level, 3.5, 0, 3.5, "");
                pet.setOrderedToSit(true);
                b.append(" | ").append(pet.isOrderedToSit()).append(pet.isInSittingPose()).append(lives(level, 30, 10, pet)).append(pet.isInSittingPose()).append(pet.unableToMoveToOwner());
                pet.setOrderedToSit(false);
                b.append(" | ").append(lives(level, 60, 10, pet)).append(pet.isInSittingPose()).append(pet.kept());
                gone(pet);
                leaves(level);
                return b;
            });
            p("being given " + seed, () -> {
                StringBuilder b = new StringBuilder();
                for (String item : new String[] {"minecraft:apple", "minecraft:stone", ""}) for (int age : new int[] {0, -1200, 300}) {
                    Beast beast = even(level, BEAST.get(), 5.5, 0, 5.5, 1400 + by);
                    beast.setAge(age);
                    Player player = visitor(level, 6.5, 0, 6.5, item);
                    for (int i = 0; i < 2; i++) b.append(beast.mobInteract(player, net.minecraft.world.InteractionHand.MAIN_HAND)).append(player.getMainHandItem().getCount()).append('/').append(beast.getAge()).append('/').append(beast.getInLoveTime()).append(beast.kept().contains("LoveCause")).append(' ');
                    gone(beast);
                }
                leaves(level);
                return b;
            });
            clear(level);
        }
    }

    // ---- those it is after, and what strikes it

    private static void fights(ServerLevel level) {
        for (int seed = 0; seed < 3; seed++) {
            int by = seed;
            floor(level, 20, "minecraft:stone");
            p("being hunts " + seed, () -> {
                Foe foe = even(level, FOE.get(), 3.5, 0, 3.5, 1500 + by);
                Beast beast = even(level, BEAST.get(), 11.5, 0, 9.5, 1600 + by);
                foe.goalSelector.addGoal(1, new MeleeAttackGoal(foe, 1.0, by == 1));
                foe.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(foe, Beast.class, true));
                StringBuilder b = lives(level, 220, 20, foe, beast).append(beast.isAlive()).append(beast.isDeadOrDying()).append(beast.getLastHurtByMob() == foe).append(beast.getLastHurtByMobTimestamp()).append(' ').append(foe.getLastHurtMob() == beast).append(foe.getLastHurtMobTimestamp());
                gone(foe, beast);
                return b;
            });
            p("being leaps " + seed, () -> {
                Foe foe = even(level, FOE.get(), 3.5, 0, 3.5, 1700 + by);
                Beast beast = even(level, BEAST.get(), 6.5, 0, 4.5, 1800 + by);
                foe.goalSelector.addGoal(1, new LeapAtTargetGoal(foe, 0.4F));
                foe.setTarget(beast);
                StringBuilder b = lives(level, 40, 4, foe);
                gone(foe, beast);
                return b;
            });
            p("being nears " + seed, () -> {
                Foe foe = even(level, FOE.get(), 3.5, 0, 3.5, 1750 + by);
                Beast beast = even(level, BEAST.get(), 14.5, 0, 12.5, 1850 + by);
                foe.goalSelector.addGoal(1, new MoveTowardsTargetGoal(foe, 1.0, 16.0F));
                foe.setTarget(beast);
                StringBuilder b = lives(level, 80, 10, foe);
                gone(foe, beast);
                return b;
            });
            p("being avenges " + seed, () -> {
                Foe foe = even(level, FOE.get(), 3.5, 0, 3.5, 1900 + by);
                Tamed one = even(level, TAMED.get(), 5.5, 0, 5.5, 2000 + by), other = even(level, TAMED.get(), 9.5, 0, 9.5, 2100 + by);
                for (Tamed t : List.of(one, other)) {
                    t.goalSelector.addGoal(1, new MeleeAttackGoal(t, 1.0, true));
                    t.targetSelector.addGoal(1, by == 2 ? new HurtByTargetGoal(t) : new HurtByTargetGoal(t).setAlertOthers());
                }
                goes(level, one, 2, 5);
                StringBuilder b = new StringBuilder().append(one.hurt(level.damageSources().mobAttack(foe), 1.5F)).append(one.getHealth()).append(one.getDeltaMovement()).append(one.getLastHurtByMob() == foe).append(one.getLastDamageSource() != null).append("; ");
                b.append(lives(level, 60, 10, one, other)).append(foe.getHealth());
                gone(foe, one, other);
                return b;
            });
            p("being flees " + seed, () -> {
                Foe foe = even(level, FOE.get(), 3.5, 0, 3.5, 2200 + by);
                Beast beast = even(level, BEAST.get(), 5.5, 0, 5.5, 2300 + by);
                PanicGoal panic = new PanicGoal(beast, 1.5);
                beast.goalSelector.addGoal(1, panic);
                goes(level, beast, 2, 5);
                beast.hurt(level.damageSources().mobAttack(foe), 1.0F);
                StringBuilder b = lives(level, 90, 10, beast).append(panic.isRunning()).append(beast.isPanicking()).append(beast.isInLove());
                gone(foe, beast);
                return b;
            });
            p("being shoots " + seed, () -> {
                Archer archer = new Archer(FOE.get(), level);
                archer.moveTo(X + 3.5, Y, Z + 3.5, 0, 0);
                archer.getRandom().setSeed(2400 + by);
                Beast beast = even(level, BEAST.get(), by == 1 ? 17.5 : 9.5, 0, 9.5, 2500 + by);
                RangedAttackGoal shoots = new RangedAttackGoal(archer, 1.0, 10 + 10 * by, 40, 12.0F);
                archer.after = beast;
                StringBuilder b = new StringBuilder().append(shoots.canUse());
                for (int i = 0; i < 120; i++) {
                    archer.getSensing().tick();
                    shoots.tick();
                    if (!archer.shot.isEmpty()) b.append(' ').append(i).append(archer.shot);
                    archer.shot = "";
                }
                b.append(shoots.canContinueToUse());
                gone(beast);
                return b;
            });
            clear(level);
        }
        p("being aims", () -> {
            StringBuilder b = new StringBuilder();
            floor(level, 20, "minecraft:stone");
            Foe foe = even(level, FOE.get(), 3.5, 0, 3.5, 1);
            Beast beast = even(level, BEAST.get(), 9.5, 0, 3.5, 1);
            Player player = visitor(level, 3.5, 0, 9.5, "");
            for (net.minecraft.world.entity.LivingEntity whom : new net.minecraft.world.entity.LivingEntity[] {beast, player, foe}) for (double far : new double[] {-1, 1, 5.9, 6.1, 20}) {
                for (net.minecraft.world.entity.ai.targeting.TargetingConditions how : List.of(net.minecraft.world.entity.ai.targeting.TargetingConditions.forCombat(), net.minecraft.world.entity.ai.targeting.TargetingConditions.forNonCombat())) {
                    b.append(how.range(far).test(foe, whom)).append(how.copy().selector(e -> e != whom).test(foe, whom)).append(how.copy().ignoreLineOfSight().ignoreInvisibilityTesting().test(foe, whom)).append(how.test(null, whom)).append(' ');
                }
            }
            b.append(foe.canAttack(beast)).append(foe.canAttack(player)).append(foe.canAttackType(EntityType.GHAST)).append(foe.canAttackType(EntityType.CREEPER)).append(player.getVisibilityPercent(foe)).append(beast.getVisibilityPercent(null)).append(foe.canBeSeenAsEnemy()).append(player.canBeSeenAsEnemy()).append(player.canBeSeenByAnyone())
                .append(foe.isWithinMeleeAttackRange(beast));
            gone(foe, beast);
            leaves(level);
            clear(level);
            return b;
        });
    }

    /** One that shoots, and notes it. */
    private static class Archer extends Foe implements net.minecraft.world.entity.monster.RangedAttackMob {
        String shot = "";
        net.minecraft.world.entity.LivingEntity after;

        Archer(EntityType<? extends Foe> type, Level level) {
            super(type, level);
        }

        @Override
        public net.minecraft.world.entity.LivingEntity getTarget() {
            return after;
        }

        @Override
        public boolean hasLineOfSight(Entity entity) {
            return true;
        }

        @Override
        public void performRangedAttack(net.minecraft.world.entity.LivingEntity target, float velocity) {
            shot = "!" + velocity;
        }
    }
}
