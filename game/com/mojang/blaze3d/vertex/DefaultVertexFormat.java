package com.mojang.blaze3d.vertex;

import java.util.ArrayList;
import java.util.List;

/** The stand-in for the game's DefaultVertexFormat: what each of its kinds of corner holds. */
public class DefaultVertexFormat {
    public static final VertexFormat BLIT_SCREEN = of("Position");
    public static final VertexFormat BLOCK = of("Position", "Color", "UV0", "UV2", "Normal");
    public static final VertexFormat NEW_ENTITY = of("Position", "Color", "UV0", "UV1", "UV2", "Normal");
    public static final VertexFormat PARTICLE = of("Position", "UV0", "Color", "UV2");
    public static final VertexFormat POSITION = of("Position");
    public static final VertexFormat POSITION_COLOR = of("Position", "Color");
    public static final VertexFormat POSITION_COLOR_NORMAL = of("Position", "Color", "Normal");
    public static final VertexFormat POSITION_COLOR_LIGHTMAP = of("Position", "Color", "UV2");
    public static final VertexFormat POSITION_TEX = of("Position", "UV0");
    public static final VertexFormat POSITION_TEX_COLOR = of("Position", "UV0", "Color");
    public static final VertexFormat POSITION_COLOR_TEX_LIGHTMAP = of("Position", "Color", "UV0", "UV2");
    public static final VertexFormat POSITION_TEX_LIGHTMAP_COLOR = of("Position", "UV0", "UV2", "Color");
    public static final VertexFormat POSITION_TEX_COLOR_NORMAL = of("Position", "UV0", "Color", "Normal");

    private static VertexFormat of(String... names) {
        List<VertexFormatElement> elements = new ArrayList<>();
        for (String name : names) {
            elements.add(switch (name) {
                case "Position" -> VertexFormatElement.POSITION;
                case "Color" -> VertexFormatElement.COLOR;
                case "UV0" -> VertexFormatElement.UV0;
                case "UV1" -> VertexFormatElement.UV1;
                case "UV2" -> VertexFormatElement.UV2;
                default -> VertexFormatElement.NORMAL;
            });
        }
        return new VertexFormat(List.copyOf(elements), List.of(names));
    }
}
