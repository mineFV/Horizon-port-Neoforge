package net.neoforged.neoforge.client.model;

/** The stand-in for NeoForge's ExtraFaceData: a face's colour (ARGB), the light it gives itself, and whether its corners are shaded by what is beside them. */
public record ExtraFaceData(int color, int blockLight, int skyLight, boolean ambientOcclusion) {
    public static final ExtraFaceData DEFAULT = new ExtraFaceData(0xFFFFFFFF, 0, 0, true);
}
