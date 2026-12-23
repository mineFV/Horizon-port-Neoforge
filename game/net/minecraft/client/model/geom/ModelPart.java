package net.minecraft.client.model.geom;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public final class ModelPart {
    public java.util.Map children;
    public java.util.List cubes;
    public boolean visible;
    public float xRot;
    public float yRot;
    public float zRot;
    public ModelPart(java.util.List p0, java.util.Map p1) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.ModelPart.<init>");
    }
    public net.minecraft.client.model.geom.ModelPart getChild(java.lang.String p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.ModelPart.getChild");
    }
    public boolean isEmpty() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.ModelPart.isEmpty");
    }
    public void render(com.mojang.blaze3d.vertex.PoseStack p0, com.mojang.blaze3d.vertex.VertexConsumer p1, int p2, int p3) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.ModelPart.render");
    }
    public void render(com.mojang.blaze3d.vertex.PoseStack p0, com.mojang.blaze3d.vertex.VertexConsumer p1, int p2, int p3, int p4) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.ModelPart.render");
    }
    public void translateAndRotate(com.mojang.blaze3d.vertex.PoseStack p0) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.model.geom.ModelPart.translateAndRotate");
    }
}
