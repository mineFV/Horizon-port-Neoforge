package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.RecipeMatcher;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;
import net.neoforged.neoforge.server.permission.nodes.PermissionDynamicContextKey;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

/** Small tools of the game's and NeoForge's: which input goes with which test, angles, numbers at random, ranges of blocks, faces a line enters, files' mistakes, permissions. */
final class MatcherProbe {
    private MatcherProbe() {}

    static void run() {
        matches();
        numbers();
        ranges();
        faces();
        files();
        permissions();
        p("mirrors", () -> {
            StringBuilder b = new StringBuilder();
            for (Mirror m : Mirror.values()) for (Direction d : Direction.values()) b.append(m).append(' ').append(m.getSerializedName()).append(' ').append(m.getRotation(d)).append(' ').append(m.mirror(d)).append(", ");
            return b;
        });
        p("arms", () -> HumanoidArm.LEFT.getOpposite() + " " + HumanoidArm.RIGHT.getOpposite() + " " + HumanoidArm.LEFT.getSerializedName() + " " + HumanoidArm.RIGHT.getId() + " " + HumanoidArm.LEFT.getKey());
        p("time", () -> net.minecraft.util.TimeUtil.MILLISECONDS_PER_SECOND + " " + net.minecraft.util.TimeUtil.NANOSECONDS_PER_MILLISECOND + " " + net.minecraft.util.TimeUtil.NANOSECONDS_PER_SECOND);
        p("slot groups", () -> Arrays.stream(net.minecraft.world.entity.EquipmentSlotGroup.values()).map(g -> g + " " + g.getSerializedName()).toList());
        p("use anims", () -> Arrays.toString(net.minecraft.world.item.UseAnim.values()));
    }

    /** Whether each input goes with each test, at random: as many as can be and how. */
    private static void matches() {
        for (int size = 0; size <= 9; size++) {
            int n = size;
            p("matches of " + n, () -> {
                Random r = new Random(n * 31L + 5);
                StringBuilder b = new StringBuilder();
                long all = 0;
                for (int round = 0; round < 400; round++) {
                    int odds = 1 + r.nextInt(4);
                    BitSet[] takes = new BitSet[n];
                    List<Integer> inputs = new ArrayList<>();
                    List<Predicate<Integer>> tests = new ArrayList<>();
                    for (int i = 0; i < n; i++) {
                        takes[i] = new BitSet();
                        inputs.add(i);
                        for (int t = 0; t < n; t++) if (r.nextInt(odds + 1) != 0) takes[i].set(t);
                    }
                    for (int t = 0; t < n; t++) {
                        int test = t;
                        tests.add(i -> takes[i].get(test));
                    }
                    String said = Arrays.toString(RecipeMatcher.findMatches(inputs, tests));
                    all = all * 31 + said.hashCode();
                    if (round < 12) b.append(said).append(' ');
                }
                return b.append(all);
            });
        }
        p("matches of unlike", () -> Arrays.toString(RecipeMatcher.findMatches(List.of(1, 2), List.<Predicate<Integer>>of(i -> true))));
    }

    private static void numbers() {
        p("atan2", () -> {
            Random r = new Random(11);
            long all = 0;
            for (int i = 0; i < 20000; i++) {
                double y = (r.nextDouble() - 0.5) * Math.pow(10, r.nextInt(8) - 3), x = (r.nextDouble() - 0.5) * Math.pow(10, r.nextInt(8) - 3);
                all = all * 31 + Double.doubleToLongBits(Mth.atan2(y, x));
            }
            return all + " " + Mth.atan2(0.0, 0.0) + " " + Mth.atan2(-0.0, -1.0) + " " + Mth.atan2(Double.NaN, 1.0) + " " + Mth.atan2(1.0, 0.0) + " " + Mth.atan2(1e300, 1e300);
        });
        p("between at random", () -> {
            RandomSource r = RandomSource.create(5L);
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < 8; i++) {
                b.append(Mth.nextInt(r, -5, 9)).append(' ').append(Mth.nextInt(r, 4, 4)).append(' ').append(Mth.nextInt(r, 4, 3)).append(' ').append(Mth.nextFloat(r, -1.5F, 2.0F)).append(' ')
                        .append(Mth.nextFloat(r, 3.0F, 2.0F)).append(' ').append(Mth.nextDouble(r, -1.5, 2.0)).append(' ').append(Mth.nextDouble(r, 2.0, 2.0)).append(' ')
                        .append(Mth.randomBetweenInclusive(r, -2, 2)).append(' ').append(Mth.randomBetween(r, 1.0F, 5.0F)).append(", ");
            }
            return b;
        });
        p("one at random", () -> {
            RandomSource r = RandomSource.create(6L);
            StringBuilder b = new StringBuilder();
            String[] names = {"a", "b", "c", "d", "e"};
            int[] numbers = {4, 5, 6};
            for (int i = 0; i < 12; i++) b.append(Util.getRandom(names, r)).append(Util.getRandom(numbers, r)).append(Util.getRandom(List.of(names), r)).append(Util.getRandomSafe(List.of(names), r).get()).append(' ');
            return b.append(Util.getRandomSafe(List.of(), r));
        });
        p("shuffled", () -> {
            RandomSource r = RandomSource.create(7L);
            StringBuilder b = new StringBuilder();
            for (int n = 0; n < 7; n++) {
                List<Integer> list = new ArrayList<>();
                for (int i = 0; i < n * 2; i++) list.add(i);
                Util.shuffle(list, r);
                b.append(list).append(' ');
            }
            return b.append(r.nextInt(1000));
        });
        p("no one at random", () -> Util.getRandom(List.of(), RandomSource.create(1L)));
    }

    private static String all(Iterable<BlockPos> blocks) {
        StringBuilder b = new StringBuilder();
        for (BlockPos pos : blocks) b.append(pos.getX()).append(',').append(pos.getY()).append(',').append(pos.getZ()).append(' ');
        return b.toString();
    }

    private static void ranges() {
        p("range", () -> all(BlockPos.betweenClosed(new BlockPos(3, -2, 5), new BlockPos(1, 0, 6))));
        p("range one", () -> all(BlockPos.betweenClosed(new BlockPos(3, -2, 5), new BlockPos(3, -2, 5))));
        p("range six", () -> all(BlockPos.betweenClosed(0, 0, 0, 1, 1, 2)) + "/" + all(BlockPos.betweenClosed(1, 0, 0, 0, 1, 2)) + "/" + all(BlockPos.betweenClosed(-30000000, 5, 9, -29999999, 5, 9)));
        p("range streams", () -> BlockPos.betweenClosedStream(new BlockPos(0, 2, 0), new BlockPos(2, 1, 1)).map(BlockPos::immutable).toList() + " " + BlockPos.betweenClosedStream(0, 0, 0, 3, 3, 3).count());
        p("section", () -> SectionPos.of(new ChunkPos(-3, 7), 4) + " " + SectionPos.of(1, 2, 3).equals(SectionPos.of(new ChunkPos(1, 3), 2)) + " " + SectionPos.of(new BlockPos(-17, 33, 15)) + " " + SectionPos.of(4, -5, 6).origin() + " "
                + SectionPos.of(4, -5, 6).x() + SectionPos.of(4, -5, 6).y() + SectionPos.of(4, -5, 6).z());
        p("vector", () -> new Vec3(new org.joml.Vector3f(0.1F, -2.5F, 1e10F)));
    }

    /** AABB.getDirection, which a mod's access transformer opens: the face a line enters, and how far along it. */
    private static void faces() {
        p("faces", () -> asked(() -> {
            var method = AABB.class.getDeclaredMethod("getDirection", AABB.class, Vec3.class, double[].class, Direction.class, double.class, double.class, double.class);
            method.setAccessible(true);
            Random r = new Random(3);
            StringBuilder b = new StringBuilder();
            long all = 0;
            for (int i = 0; i < 4000; i++) {
                AABB box = new AABB(r.nextInt(4), r.nextInt(4), r.nextInt(4), r.nextInt(4) + 0.5, r.nextInt(4) + 0.5, r.nextInt(4) + 0.5);
                Vec3 start = new Vec3(r.nextInt(12) - 4, r.nextInt(12) - 4, r.nextInt(12) - 4);
                double[] least = {r.nextInt(3) == 0 ? 0.5 : 1.0};
                Direction given = r.nextBoolean() ? null : Direction.values()[r.nextInt(6)];
                Object face = method.invoke(null, box, start, least, given, (double) r.nextInt(17) - 8, (double) r.nextInt(17) - 8, (double) r.nextInt(17) - 8);
                String said = face + " " + least[0];
                all = all * 31 + said.hashCode();
                if (i < 25) b.append(said).append(", ");
            }
            return b.append(all);
        }));
    }

    /** What reflection asks. */
    static Object asked(java.util.concurrent.Callable<Object> question) {
        try {
            return question.call();
        } catch (Exception e) {
            return e;
        }
    }

    private static void files() {
        var file = com.google.gson.JsonParser.parseString("{\"text\":\"a\",\"number\":12.5,\"yes\":true,\"none\":null,\"list\":[1,2,3,4,5,6,7,8],\"object\":{\"a\":1},\"long\":\"abcdefghijklmnop\"}").getAsJsonObject();
        for (String name : List.of("text", "number", "yes", "none", "list", "object", "long", "missing")) {
            p("file text " + name, () -> GsonHelper.getAsString(file, name));
            p("file list " + name, () -> GsonHelper.getAsJsonArray(file, name));
        }
    }

    private static void permissions() {
        PermissionNode<Boolean> yes = new PermissionNode<>("probe", "yes", PermissionTypes.BOOLEAN, (player, uuid, context) -> player == null);
        PermissionNode<Integer> many = new PermissionNode<>(net.minecraft.resources.ResourceLocation.parse("probe:many"), PermissionTypes.INTEGER, (player, uuid, context) -> context.length, new PermissionDynamicContextKey<>(String.class, "what", s -> s));
        p("permission nodes", () -> yes.getNodeName() + " " + many.getNodeName() + " " + yes.getType() + " " + many.getType() + " " + yes.getReadableName() + " " + yes.getDynamics().length + " " + many.getDynamics()[0].name() + " "
                + many.getDynamics()[0].typeToken() + " " + yes.equals(new PermissionNode<>("probe", "yes", PermissionTypes.BOOLEAN, (a, b, c) -> false)) + " " + yes.equals(new PermissionNode<>("probe", "yes", PermissionTypes.STRING, (a, b, c) -> "")));
        p("permission told", () -> yes.setInformation(net.minecraft.network.chat.Component.literal("a"), net.minecraft.network.chat.Component.literal("b")).getReadableName().getString() + yes.getDescription().getString());
        p("permission event", () -> {
            PermissionGatherEvent.Nodes event = new PermissionGatherEvent.Nodes();
            event.addNodes(yes, many);
            return event.getNodes().size() + " " + event.getNodes().contains(yes);
        });
        p("permission twice", () -> {
            PermissionGatherEvent.Nodes event = new PermissionGatherEvent.Nodes();
            event.addNodes(yes, yes);
            return event.getNodes().size();
        });
        p("permission twice listed", () -> {
            PermissionGatherEvent.Nodes event = new PermissionGatherEvent.Nodes();
            event.addNodes(List.of(yes, many, many));
            return event.getNodes().size();
        });
    }
}
