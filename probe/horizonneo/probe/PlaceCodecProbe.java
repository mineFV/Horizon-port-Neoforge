package horizonneo.probe;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The codecs of a block's state, of a place and of a place in a level: what they write and read, their errors (in a server: the blocks' states are). */
final class PlaceCodecProbe {
    private PlaceCodecProbe() {}

    static void run() {
        for (BlockState s : new BlockState[] {state("stone"), state("furnace").setValue(BlockStateProperties.LIT, true), state("air"), state("repeater")}) {
            p("state written " + s, () -> BlockState.CODEC.encodeStart(NbtOps.INSTANCE, s) + " " + BlockState.CODEC.encodeStart(NbtOps.INSTANCE, s).lifecycle());
        }
        for (String t : new String[] {"{\"Name\":\"minecraft:stone\"}", "{\"Name\":\"minecraft:furnace\"}", "{\"Name\":\"minecraft:furnace\",\"Properties\":{\"lit\":\"true\"}}", "{\"Name\":\"minecraft:furnace\",\"Properties\":{\"lit\":\"maybe\",\"facing\":\"south\"}}",
                "{\"Name\":\"minecraft:furnace\",\"Properties\":{\"facing\":\"up\",\"nothing\":\"x\"}}", "{\"Name\":\"minecraft:stone\",\"Properties\":{\"lit\":\"true\"}}", "{\"Name\":\"minecraft:none\"}", "{\"Properties\":{}}", "{\"Name\":3}", "{\"Name\":\"minecraft:furnace\",\"Properties\":3}",
                "{\"Name\":\"minecraft:furnace\",\"Properties\":{\"lit\":1}}", "{\"Name\":\"stone\"}"}) {
            p("state read " + t, () -> read(BlockState.CODEC, t));
        }
        p("place written", () -> BlockPos.CODEC.encodeStart(NbtOps.INSTANCE, new BlockPos(1, -2, 3)) + " " + BlockPos.CODEC.encodeStart(JsonOps.INSTANCE, new BlockPos(1, -2, 3)) + " " + BlockPos.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString("[1,2]"))
                + " " + GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, GlobalPos.of(Level.NETHER, new BlockPos(1, -2, 3))) + " " + GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, GlobalPos.of(Level.NETHER, new BlockPos(1, -2, 3))).lifecycle());
        for (String t : new String[] {"{\"dimension\":\"minecraft:the_nether\",\"pos\":[1,-2,3]}", "{\"dimension\":\"minecraft:x\",\"pos\":[1,2]}", "{\"dimension\":\"Bad Id\",\"pos\":[1,2,3,4]}", "{\"pos\":[1,2,3]}", "{\"dimension\":\"minecraft:overworld\"}",
                "{\"dimension\":\"minecraft:overworld\",\"pos\":[1,2,3]}", "{\"dimension\":\"minecraft:overworld\",\"pos\":\"x\"}", "{}"}) {
            p("place read " + t, () -> read(GlobalPos.CODEC, t));
        }
    }

    private static BlockState state(String id) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)).defaultBlockState();
    }

    private static String read(Codec<?> codec, String text) {
        JsonElement json = JsonParser.parseString(text);
        return codec.parse(JsonOps.INSTANCE, json) + " " + codec.parse(JsonOps.INSTANCE, json).lifecycle() + " " + codec.parse(JsonOps.INSTANCE, json).resultOrPartial() + " " + codec.decode(JsonOps.INSTANCE, json).result().map(left -> left.getSecond());
    }

    private static void p(String key, Supplier<Object> call) {
        GameProbe.p(key, call);
    }
}
