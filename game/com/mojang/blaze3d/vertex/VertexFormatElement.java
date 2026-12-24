package com.mojang.blaze3d.vertex;

/** The stand-in for the game's VertexFormatElement: one of the things a corner holds: how many numbers of which type. */
public record VertexFormatElement(int id, int index, Type type, Usage usage, int count) {
    public static final int MAX_COUNT = 32;
    public static final VertexFormatElement POSITION = new VertexFormatElement(0, 0, Type.FLOAT, Usage.POSITION, 3);
    public static final VertexFormatElement COLOR = new VertexFormatElement(1, 0, Type.UBYTE, Usage.COLOR, 4);
    public static final VertexFormatElement UV0 = new VertexFormatElement(2, 0, Type.FLOAT, Usage.UV, 2);
    public static final VertexFormatElement UV = UV0;
    public static final VertexFormatElement UV1 = new VertexFormatElement(3, 1, Type.SHORT, Usage.UV, 2);
    public static final VertexFormatElement UV2 = new VertexFormatElement(4, 2, Type.SHORT, Usage.UV, 2);
    public static final VertexFormatElement NORMAL = new VertexFormatElement(5, 0, Type.BYTE, Usage.NORMAL, 3);

    @Override
    public String toString() {
        return count + "," + usage + "," + type + " (" + id + ")";
    }

    public int mask() {
        return 1 << id;
    }

    public int byteSize() {
        return type.size() * count;
    }

    public enum Type {
        FLOAT(4, "Float"), UBYTE(1, "Unsigned Byte"), BYTE(1, "Byte"), USHORT(2, "Unsigned Short"), SHORT(2, "Short"), UINT(4, "Unsigned Int"), INT(4, "Int");

        private final int size;
        private final String name;

        Type(int size, String name) {
            this.size = size;
            this.name = name;
        }

        public int size() {
            return size;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public enum Usage implements net.neoforged.fml.common.asm.enumextension.IExtensibleEnum {
        POSITION("Position"), NORMAL("Normal"), COLOR("Vertex Color"), UV("UV"), GENERIC("Generic");

        private final String name;

        Usage(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
