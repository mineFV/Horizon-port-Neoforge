package horizonneo.probe;

import static horizonneo.probe.BeingProbe.*;

import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipBlockStateContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.block.CropGrowEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

/** Plants on their soils, how they grow and what bone meal does; what holds to a face; rays that a mod follows itself, block by block; a section's position, directions of looking. */
final class PlantProbe {
    private PlantProbe() {}

    private static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }

    static final class Plant extends CropBlock {
        Plant(Properties properties) {
            super(properties);
        }

        float speed(BlockState state, BlockGetter level, BlockPos pos) {
            return getGrowthSpeed(state, level, pos);
        }

        String says() {
            StringBuilder b = new StringBuilder();
            for (int age = 0; age < 8; age++) {
                BlockState state = getStateForAge(age);
                b.append(getAge(state)).append(isMaxAge(state)).append(isRandomlyTicking(state)).append(state.isRandomlyTicking()).append(state.isPathfindable(PathComputationType.AIR))
                        .append(state.isPathfindable(PathComputationType.LAND)).append(state.getShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO)).append(' ');
            }
            return b.append(getMaxAge()).append(getAgeProperty().getName()).append(getBaseSeedId().asItem()).append(hasCollision).append(isRandomlyTicking).append(friction)
                    .append(speedFactor).append(jumpFactor).append(explosionResistance).append(dynamicShape).toString();
        }

        boolean soil(BlockState ground, BlockGetter level) {
            return mayPlaceOn(ground, level, BlockPos.ZERO);
        }
    }

    /** One that stands on what a bush does. */
    static final class Bush extends net.minecraft.world.level.block.BushBlock {
        Bush(Properties properties) {
            super(properties);
        }

        @Override
        protected com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BushBlock> codec() {
            return simpleCodec(Bush::new);
        }

        boolean soil(BlockState ground, BlockGetter level) {
            return mayPlaceOn(ground, level, BlockPos.ZERO);
        }
    }

    static final class Hung extends FaceAttachedHorizontalDirectionalBlock {
        Hung(Properties properties) {
            super(properties);
            registerDefaultState(stateDefinition.any().setValue(FACE, AttachFace.WALL).setValue(FACING, Direction.NORTH));
        }

        @Override
        protected com.mojang.serialization.MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
            return simpleCodec(Hung::new);
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            builder.add(FACE, FACING);
        }

        static Direction holds(BlockState state) {
            return getConnectedDirection(state);
        }
    }

    static final DeferredBlock<Plant> PLANT = BlockItemProbe.BLOCKS.register("plant", () -> new Plant(BlockBehaviour.Properties.of().noCollission().randomTicks().instabreak()));
    static final DeferredBlock<Bush> BUSH = BlockItemProbe.BLOCKS.register("bush", () -> new Bush(BlockBehaviour.Properties.of().noCollission()));
    static final DeferredBlock<Hung> HUNG = BlockItemProbe.BLOCKS.register("hung", () -> new Hung(BlockBehaviour.Properties.of().strength(1.5F, 6.0F).friction(0.8F).speedFactor(0.5F).jumpFactor(0.25F)));

    /** Its points of interest: places for two. */
    static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.entity.ai.village.poi.PoiType> POINTS =
            net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.POINT_OF_INTEREST_TYPE, "horizonprobe");
    static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.entity.ai.village.poi.PoiType, net.minecraft.world.entity.ai.village.poi.PoiType> POINT = POINTS.register("hung",
            () -> new net.minecraft.world.entity.ai.village.poi.PoiType(java.util.Set.copyOf(HUNG.get().getStateDefinition().getPossibleStates()), 2, 1));

    private static final String[] SOILS = {"minecraft:farmland[moisture=0]", "minecraft:farmland[moisture=3]", "minecraft:farmland[moisture=7]", "minecraft:dirt", "minecraft:grass_block[snowy=false]", "minecraft:sand",
            "minecraft:stone", "minecraft:air", "minecraft:soul_sand", "minecraft:water[level=0]", "minecraft:mud", "minecraft:moss_block", "minecraft:clay", "minecraft:podzol[snowy=false]"};

    /** What Horizon says of those the other probes don't put (GameBlocksProbe.BLOCKS). */
    static final String[] BLOCKS = {
        "minecraft:cactus age=0|1|2|3|4|5|6|7|8|9|10|11|12|13|14|15;minecraft:cactus[age=0] false 1053609165 0 1053609165",
        "minecraft:clay ;minecraft:clay false 1058642330 0 1058642330",
        "minecraft:glass ;minecraft:glass false 1050253722 0 1050253722",
        "minecraft:moss_block ;minecraft:moss_block false 1036831949 0 1036831949",
        "minecraft:mud ;minecraft:mud false 1056964608 0 1056964608",
        "minecraft:oak_slab type=top|bottom|double,waterlogged=true|false;minecraft:oak_slab[type=bottom,waterlogged=false] false 1073741824 0 1077936128",
        "minecraft:podzol snowy=true|false;minecraft:podzol[snowy=false] false 1056964608 0 1056964608",
        "minecraft:torch ;minecraft:torch false 0 14 0",
    };

    private static final StringBuilder GROWS = new StringBuilder();

    static void run(ServerLevel level) {
        p("plant says", () -> PLANT.get().says());
        p("plant's soils", () -> {
            StringBuilder b = new StringBuilder();
            for (String soil : SOILS) {
                BlockState ground = block(soil);
                b.append(PLANT.get().soil(ground, level)).append(BUSH.get().soil(ground, level)).append(ground.isFertile(level, BlockPos.ZERO))
                        .append(ground.canSustainPlant(level, BlockPos.ZERO, Direction.UP, PLANT.get().defaultBlockState())).append(' ');
            }
            return b;
        });
        NeoForge.EVENT_BUS.addListener(CropGrowEvent.Pre.class, e -> GROWS.append("pre ").append(e.getState().getValue(CropBlock.AGE)).append(' '));
        NeoForge.EVENT_BUS.addListener(CropGrowEvent.Post.class, e -> GROWS.append("post ").append(e.getOriginalState().getValue(CropBlock.AGE)).append(e.getState().getValue(CropBlock.AGE)).append(' '));
        grown(level);
        hung(level);
        rays(level);
        points(level);
        numbers();
    }

    /** Where they are, by how near, in which order; who has a place there. */
    private static void points(ServerLevel level) {
        for (int round = 0; round < 20; round++) {
            Random random = new Random(7000 + round);
            p("points " + round, () -> {
                StringBuilder b = new StringBuilder();
                java.util.List<BlockPos> set = new java.util.ArrayList<>();
                for (int i = 0; i < 12; i++) {
                    BlockPos at = at(random.nextInt(30) - 10, random.nextInt(24) - 4, random.nextInt(30) - 10);
                    set.add(at);
                }
                // The game's come in the order they were put there where their numbers fall together: as the stand-ins find them.
                set.sort(java.util.Comparator.<BlockPos>comparingInt(at -> at.getY()).thenComparingInt(at -> at.getZ()).thenComparingInt(at -> at.getX()));
                for (BlockPos at : set) level.setBlock(at, HUNG.get().defaultBlockState(), 2 | 16);
                net.minecraft.world.entity.ai.village.poi.PoiManager all = level.getPoiManager();
                java.util.function.Predicate<net.minecraft.core.Holder<net.minecraft.world.entity.ai.village.poi.PoiType>> ours = kind -> kind.is(POINT.getKey());
                var any = net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.ANY;
                var free = net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.HAS_SPACE;
                var taken = net.minecraft.world.entity.ai.village.poi.PoiManager.Occupancy.IS_OCCUPIED;
                BlockPos from = at(random.nextInt(8), random.nextInt(8), random.nextInt(8));
                int far = 4 + random.nextInt(20);
                all.findAll(ours, at -> true, from, far, any).forEach(at -> b.append(near(at)).append(' '));
                b.append(all.getCountInRange(ours, from, far, any)).append(' ').append(all.findClosest(ours, from, far, any).map(PlantProbe::near)).append(all.find(ours, at -> at.getY() > Y + 4, from, far, any).map(PlantProbe::near)).append("; ");
                for (int i = 0; i < 5; i++) {
                    b.append(all.take(ours, (kind, at) -> true, from, far).map(PlantProbe::near)).append(' ');
                    BlockPos one = set.get(random.nextInt(set.size()));
                    b.append(all.getFreeTickets(one)).append(all.exists(one, ours)).append(all.existsAtPosition(POINT.getKey(), one)).append(all.getType(one).map(kind -> kind.is(POINT.getKey())));
                    if (random.nextBoolean()) b.append(all.release(one));
                }
                b.append(all.getCountInRange(ours, from, far, free)).append(all.getCountInRange(ours, from, far, taken));
                all.findAllClosestFirstWithType(ours, at -> true, from, far, any).forEach(at -> b.append(' ').append(near(at.getSecond())));
                b.append(all.getRandom(ours, at -> true, any, from, far, RandomSource.create(5)).map(PlantProbe::near)).append(all.exists(from.below(200), ours));
                for (BlockPos at : set) level.setBlock(at, block("minecraft:air"), 2 | 16);
                return b.append(all.getCountInRange(ours, from, far, any));
            });
            clear(level);
        }
    }

    private static String near(BlockPos at) {
        return at.subtract(new BlockPos(X, Y, Z)).toShortString();
    }

    private static BlockPos at(int x, int y, int z) {
        return new BlockPos(X + x, Y + y, Z + z);
    }

    private static void grown(ServerLevel level) {
        for (int round = 0; round < 60; round++) {
            Random random = new Random(3000 + round);
            p("plant grows " + round, () -> {
                StringBuilder b = new StringBuilder();
                boolean poor = random.nextInt(3) == 0;
                for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) put(level, x, -1, z, SOILS[random.nextInt(poor ? SOILS.length : 3)]);
                put(level, 2, -1, 2, SOILS[random.nextInt(4) == 0 ? random.nextInt(SOILS.length) : random.nextInt(3)]);
                Plant plant = PLANT.get();
                BlockPos middle = at(2, 0, 2);
                // Those beside it on soil of theirs: another would go as this one grows.
                for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) {
                    if (random.nextInt(4) == 0 && plant.soil(level.getBlockState(at(x, -1, z)), level)) level.setBlock(at(x, 0, z), plant.getStateForAge(random.nextInt(8)), 2 | 16);
                }
                // A roof makes it dark, a lamp under it lights it.
                boolean roofed = random.nextInt(3) == 0;
                if (roofed) for (int x = -2; x < 7; x++) for (int z = -2; z < 7; z++) put(level, x, 2, z, "minecraft:stone");
                level.setBlock(middle, plant.getStateForAge(random.nextInt(8)), 2 | 16);
                BeingMoreProbe.lit(level);
                BlockState state = level.getBlockState(middle);
                b.append(plant.speed(state, level, middle)).append(' ').append(level.getRawBrightness(middle, 0)).append(' ').append(state.canSurvive(level, middle)).append(BUSH.get().defaultBlockState().canSurvive(level, middle)).append(' ');
                b.append(name(state.updateShape(Direction.UP, block("minecraft:stone"), level, middle, middle.above()))).append(name(state.updateShape(Direction.DOWN, block("minecraft:air"), level, middle, middle.below()))).append(' ');
                GROWS.setLength(0);
                RandomSource source = RandomSource.create(77 + random.nextInt(1000));
                for (int i = 0; i < 120; i++) if (level.getBlockState(middle).is(plant)) level.getBlockState(middle).randomTick(level, middle, source);
                b.append(GROWS).append(name(level.getBlockState(middle))).append(source.nextInt(1000)).append(' ');
                level.setBlock(middle, plant.getStateForAge(random.nextInt(8)), 2 | 16);
                state = level.getBlockState(middle);
                level.random.setSeed(500 + random.nextInt(1000));
                b.append(plant.isValidBonemealTarget(level, middle, state)).append(plant.isBonemealSuccess(level, level.random, middle, state));
                plant.performBonemeal(level, level.random, middle, state);
                b.append(name(level.getBlockState(middle))).append(level.random.nextInt(1000)).append(plant.getCloneItemStack(level, middle, state));
                for (int x = 0; x < 5; x++) for (int z = 0; z < 5; z++) level.setBlock(at(x, 0, z), block("minecraft:air"), 2 | 16);
                return b;
            });
            clear(level);
        }
    }

    private static String name(BlockState state) {
        return state.isAir() ? "air" : state.getBlock() instanceof CropBlock ? "plant" + state.getValue(CropBlock.AGE) : state.getBlock() == HUNG.get() ? "hung" : BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
    }

    private static void hung(ServerLevel level) {
        String[] around = {"minecraft:stone", "minecraft:air", "minecraft:oak_slab[type=bottom,waterlogged=false]", "minecraft:oak_slab[type=top,waterlogged=false]", "minecraft:glass", "minecraft:torch",
                "minecraft:oak_fence[east=false,north=false,south=false,waterlogged=false,west=false]", "minecraft:honey_block"};
        for (int round = 0; round < 40; round++) {
            Random random = new Random(4000 + round);
            p("hung " + round, () -> {
                StringBuilder b = new StringBuilder();
                BlockPos middle = at(3, 1, 3);
                for (Direction side : Direction.values()) put(level, 3 + side.getStepX(), 1 + side.getStepY(), 3 + side.getStepZ(), around[random.nextInt(around.length)]);
                for (BlockState state : HUNG.get().getStateDefinition().getPossibleStates()) {
                    b.append(state.canSurvive(level, middle)).append(Hung.holds(state).getName().charAt(0));
                    Direction side = Direction.values()[random.nextInt(6)];
                    b.append(name(state.updateShape(side, level.getBlockState(middle.relative(side)), level, middle, middle.relative(side)))).append(' ');
                }
                for (Direction side : Direction.values()) b.append(FaceAttachedHorizontalDirectionalBlock.canAttach(level, middle, side)).append(' ');
                return b;
            });
            clear(level);
        }
    }

    /** One of a mod's own, which the level follows by itself. */
    private static final class Ray extends ClipContext {
        Ray(Vec3 from, Vec3 to, Block block, Fluid fluid) {
            super(from, to, block, fluid, CollisionContext.empty());
        }
    }

    private static void rays(ServerLevel level) {
        String[] what = {"minecraft:stone", "minecraft:oak_slab[type=bottom,waterlogged=false]", "minecraft:oak_fence[east=false,north=false,south=false,waterlogged=false,west=false]", "minecraft:water[level=0]",
                "minecraft:water[level=5]", "minecraft:lava[level=0]", "minecraft:honey_block", "minecraft:glass", "minecraft:torch", "minecraft:cactus[age=0]", "minecraft:sweet_berry_bush[age=3]"};
        for (int round = 0; round < 60; round++) {
            Random random = new Random(5000 + round);
            p("rays " + round, () -> {
                StringBuilder b = new StringBuilder();
                for (int i = 0; i < 24; i++) put(level, random.nextInt(6), random.nextInt(5), random.nextInt(6), what[random.nextInt(what.length)]);
                for (int i = 0; i < 12; i++) {
                    Vec3 from = new Vec3(X + spot(random), Y + spot(random), Z + spot(random)), to = random.nextInt(12) == 0 ? from : new Vec3(X + spot(random), Y + spot(random), Z + spot(random));
                    ClipContext.Block shape = ClipContext.Block.values()[random.nextInt(4)];
                    ClipContext.Fluid fluid = ClipContext.Fluid.values()[random.nextInt(4)];
                    b.append(of(level.clip(new Ray(from, to, shape, fluid))));
                    b.append(of(level.isBlockInLine(new ClipBlockStateContext(from, to, state -> state.getBlock() == block("minecraft:stone").getBlock()))));
                    StringBuilder way = new StringBuilder();
                    String met = BlockGetter.<String, StringBuilder>traverseBlocks(from, to, way, (w, pos) -> {
                        w.append(pos.getX() - X).append(pos.getY() - Y).append(pos.getZ() - Z).append(',');
                        return w.length() > 60 ? "far" : null;
                    }, w -> "all");
                    b.append(met).append(way).append(' ');
                    BlockPos stands = BlockPos.containing(from);
                    b.append(level.getBlockFloorHeight(stands)).append("; ");
                }
                return b;
            });
            clear(level);
        }
    }

    /** A place in the little world, on an edge now and then. */
    private static double spot(Random random) {
        return random.nextInt(5) == 0 ? random.nextInt(6) : random.nextDouble() * 6 - 0.2;
    }

    private static String of(net.minecraft.world.phys.BlockHitResult hit) {
        return hit.getType() == HitResult.Type.MISS ? "miss" + hit.getDirection() : hit.getBlockPos().subtract(new BlockPos(X, Y, Z)).toShortString() + hit.getDirection() + hit.getLocation().subtract(X, Y, Z) + hit.isInside();
    }

    private static void numbers() {
        for (int round = 0; round < 30; round++) {
            Random random = new Random(6000 + round);
            p("section " + round, () -> {
                BlockPos pos = new BlockPos(random.nextInt(60000000) - 30000000, random.nextInt(4000) - 2000, random.nextInt(60000000) - 30000000);
                SectionPos one = SectionPos.of(pos);
                long packed = SectionPos.asLong(pos);
                short within = SectionPos.sectionRelativePos(pos);
                Direction side = Direction.values()[random.nextInt(6)];
                return packed + " " + one + one.asLong() + SectionPos.of(packed) + SectionPos.offset(packed, side) + " " + SectionPos.offset(packed, 1, -2, 3) + " " + SectionPos.blockToSection(pos.asLong()) + " " + SectionPos.getZeroNode(packed)
                        + " " + SectionPos.getZeroNode(one.x(), one.z()) + " " + within + " " + SectionPos.sectionRelativeX(within) + "," + SectionPos.sectionRelativeY(within) + "," + SectionPos.sectionRelativeZ(within)
                        + one.relativeToBlockPos(within) + one.minBlockX() + one.maxBlockY() + one.minBlockZ() + one.center() + one.origin() + one.chunk();
            });
            p("looks " + round, () -> {
                float pitch = random.nextFloat() * 720 - 360, yaw = random.nextFloat() * 1440 - 720;
                Vec2 a = new Vec2(random.nextFloat() * 4 - 2, random.nextFloat() * 4 - 2), c = new Vec2(random.nextInt(3) / 50000.0F, random.nextInt(3) / 50000.0F);
                Vec3 at = new Vec3(random.nextDouble() * 9 - 4, random.nextDouble() * 9 - 4, random.nextDouble() * 9 - 4);
                java.util.EnumSet<Direction.Axis> axes = java.util.EnumSet.noneOf(Direction.Axis.class);
                for (Direction.Axis axis : Direction.Axis.values()) if (random.nextBoolean()) axes.add(axis);
                StringBuilder b = new StringBuilder().append(Vec3.directionFromRotation(pitch, yaw)).append(Vec3.directionFromRotation(new Vec2(pitch, yaw))).append(Vec3.fromRGB24(random.nextInt()))
                        .append(at.offsetRandom(RandomSource.create(random.nextInt()), 0.75F)).append(at.align(axes));
                for (Vec2 v : new Vec2[] {a, c, a.add(c), a.add(0.5F), a.scale(1.5F), a.normalized(), c.normalized(), a.negated()}) b.append(' ').append(v.x).append(',').append(v.y);
                return b.append(' ').append(a.dot(c)).append(' ').append(a.length()).append(' ').append(a.lengthSquared()).append(' ').append(a.distanceToSqr(c)).append(a.equals(c)).append(a.equals(new Vec2(a.x, a.y)))
                        .append(a.equals((Object) new Vec2(a.x, a.y)));
            });
        }
    }
}
