package net.minecraft.client.renderer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.LinkedHashMap;
import java.util.Map;

/** The stand-in for the game's MultiBufferSource: the buffers of what a screen draws with a render type of its own. */
public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType renderType);

    /** What was put in a type's buffer is drawn when it ends (HorizonDrawing); the interface's types alone (RenderType.gui and kin). */
    class BufferSource implements MultiBufferSource {
        private final Map<RenderType, BufferBuilder> started = new LinkedHashMap<>();

        /** Not the game's, which is given the graphics card's memory. */
        public BufferSource() {}

        @Override
        public VertexConsumer getBuffer(RenderType renderType) {
            BufferBuilder buffer = started.get(renderType);
            if (buffer == null) {
                buffer = com.mojang.blaze3d.vertex.HorizonBuffers.of(renderType);
                started.put(renderType, buffer);
            }
            return buffer;
        }

        public void endLastBatch() {
            endBatch();
        }

        public void endBatch() {
            for (BufferBuilder buffer : started.values()) com.mojang.blaze3d.vertex.BufferUploader.draw(buffer);
            started.clear();
        }

        public void endBatch(RenderType renderType) {
            BufferBuilder buffer = started.remove(renderType);
            if (buffer != null) com.mojang.blaze3d.vertex.BufferUploader.draw(buffer);
        }
    }
}
