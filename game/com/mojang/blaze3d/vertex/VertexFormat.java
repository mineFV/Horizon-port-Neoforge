package com.mojang.blaze3d.vertex;

/** The stand-in for the game's VertexFormat: which one a buffer is given (its elements, the graphics card's, aren't modelled). */
public class VertexFormat {
    private final String name;

    VertexFormat(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        throw net.minecraft.HorizonRefused.of("com.mojang.blaze3d.vertex.VertexFormat.toString");
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    public enum Mode {
        LINES, LINE_STRIP, DEBUG_LINES, DEBUG_LINE_STRIP, TRIANGLES, TRIANGLE_STRIP, TRIANGLE_FAN, QUADS
    }
}
