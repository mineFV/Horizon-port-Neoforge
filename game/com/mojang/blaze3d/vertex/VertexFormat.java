package com.mojang.blaze3d.vertex;

import com.google.common.collect.ImmutableMap;
import java.util.List;

/** The stand-in for the game's VertexFormat: what each corner drawn holds, in which order. */
public class VertexFormat {
    public static final int UNKNOWN_ELEMENT = -1;

    private final List<VertexFormatElement> elements;
    private final List<String> names;
    private final int elementsMask;
    private final int vertexSize;
    private final int[] offsetsByElement = new int[32];

    VertexFormat(List<VertexFormatElement> elements, List<String> names) {
        this.elements = elements;
        this.names = names;
        int mask = 0, size = 0;
        java.util.Arrays.fill(offsetsByElement, UNKNOWN_ELEMENT);
        for (VertexFormatElement element : elements) {
            offsetsByElement[element.id()] = size;
            size += element.byteSize();
            mask |= element.mask();
        }
        // A corner takes whole ints.
        this.vertexSize = (size + 3) / 4 * 4;
        this.elementsMask = mask;
    }

    public int getVertexSize() {
        return vertexSize;
    }

    public List<VertexFormatElement> getElements() {
        return elements;
    }

    public List<String> getElementAttributeNames() {
        return names;
    }

    public int[] getOffsetsByElement() {
        return offsetsByElement;
    }

    public int getOffset(VertexFormatElement element) {
        return offsetsByElement[element.id()];
    }

    public boolean contains(VertexFormatElement element) {
        return (elementsMask & element.mask()) != 0;
    }

    public int getElementsMask() {
        return elementsMask;
    }

    public ImmutableMap<String, VertexFormatElement> getElementMapping() {
        ImmutableMap.Builder<String, VertexFormatElement> out = ImmutableMap.builder();
        for (int i = 0; i < elements.size(); i++) out.put(names.get(i), elements.get(i));
        return out.build();
    }

    public boolean hasPosition() {
        return contains(VertexFormatElement.POSITION);
    }

    public boolean hasNormal() {
        return contains(VertexFormatElement.NORMAL);
    }

    public boolean hasColor() {
        return contains(VertexFormatElement.COLOR);
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.vertex.VertexFormat.toString");
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof VertexFormat f && elementsMask == f.elementsMask && vertexSize == f.vertexSize && names.equals(f.names) && java.util.Arrays.equals(offsetsByElement, f.offsetsByElement);
    }

    @Override
    public int hashCode() {
        return elementsMask * 31 + java.util.Arrays.hashCode(offsetsByElement);
    }

    /** How corners make shapes: OpenGL's number for it, the corners of one, those the next one adds, whether they share some. */
    public enum Mode {
        LINES(4, 2, 2, false), LINE_STRIP(5, 2, 1, true), DEBUG_LINES(1, 2, 2, false), DEBUG_LINE_STRIP(3, 2, 1, true), TRIANGLES(4, 3, 3, false),
        TRIANGLE_STRIP(5, 3, 1, true), TRIANGLE_FAN(6, 3, 1, true), QUADS(4, 4, 4, false);

        public final int asGLMode;
        public final int primitiveLength;
        public final int primitiveStride;
        public final boolean connectedPrimitives;

        Mode(int asGLMode, int primitiveLength, int primitiveStride, boolean connectedPrimitives) {
            this.asGLMode = asGLMode;
            this.primitiveLength = primitiveLength;
            this.primitiveStride = primitiveStride;
            this.connectedPrimitives = connectedPrimitives;
        }

        public int indexCount(int vertices) {
            return switch (this) {
                case LINES, QUADS -> vertices / 4 * 6;
                default -> vertices;
            };
        }
    }
}
