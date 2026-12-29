package horizonneo.probe;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.resources.metadata.animation.FrameSize;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceMetadata;

/** Flat pictures given their depth (ItemModelGenerator): every box and its faces, of pictures drawn by chance, of several sizes. */
final class FlatProbe {
    private FlatProbe() {}

    private static String told(BlockElement one) {
        StringBuilder b = new StringBuilder(one.from.x() + "," + one.from.y() + "," + one.from.z() + ">" + one.to.x() + "," + one.to.y() + "," + one.to.z() + (one.shade ? "" : " unshaded") + (one.rotation == null ? "" : " turned"));
        for (Direction side : Direction.values()) {
            BlockElementFace face = one.faces.get(side);
            if (face != null) b.append(' ').append(side).append(Arrays.toString(face.uv().uvs)).append(face.uv().rotation).append(face.texture()).append(face.tintIndex()).append(face.cullForDirection());
        }
        return b.toString();
    }

    static void ask(DrawProbe.Say say) {
        int[][] sizes = {{16, 16}, {4, 4}, {8, 2}, {2, 8}, {1, 1}, {32, 32}, {3, 5}};
        for (int i = 0; i < 60; i++) {
            Random random = new Random(i);
            int[] size = sizes[i % sizes.length];
            int least = random.nextInt(100), layer = i % 5;
            // Clear, half through and whole: what lets a little through is there.
            int[] alphas = {0, 0, 1, 128, 255};
            say.p("flat " + i + " " + size[0] + "x" + size[1], () -> {
                NativeImage image = new NativeImage(size[0], size[1], true);
                for (int y = 0; y < size[1]; y++) for (int x = 0; x < size[0]; x++) image.setPixelRGBA(x, y, (random.nextInt(100) < least ? 0 : alphas[random.nextInt(5)]) << 24 | 0x123456);
                SpriteContents sprite = new SpriteContents(ResourceLocation.parse("horizonprobe:flat"), new FrameSize(size[0], size[1]), image, ResourceMetadata.EMPTY);
                List<BlockElement> all = new ItemModelGenerator().processFrames(layer, "layer" + layer, sprite);
                StringBuilder b = new StringBuilder(all.size() + " ");
                for (BlockElement one : all) b.append(told(one)).append(" | ");
                return b;
            });
        }
    }
}
