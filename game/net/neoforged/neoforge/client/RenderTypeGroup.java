package net.neoforged.neoforge.client;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public record RenderTypeGroup(net.minecraft.client.renderer.RenderType block, net.minecraft.client.renderer.RenderType entity, net.minecraft.client.renderer.RenderType entityFabulous) {
    public RenderTypeGroup {
        if (true) throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.RenderTypeGroup.<init>");
    }
    public static final net.neoforged.neoforge.client.RenderTypeGroup EMPTY = net.minecraft.HorizonRefused.<net.neoforged.neoforge.client.RenderTypeGroup>value("net.neoforged.neoforge.client.RenderTypeGroup.EMPTY");
    public RenderTypeGroup(net.minecraft.client.renderer.RenderType p0, net.minecraft.client.renderer.RenderType p1) {
        this(net.minecraft.HorizonRefused.<net.minecraft.client.renderer.RenderType>value("net.neoforged.neoforge.client.RenderTypeGroup.<init>"), (net.minecraft.client.renderer.RenderType) null, (net.minecraft.client.renderer.RenderType) null);
    }
    public boolean isEmpty() {
        throw net.minecraft.HorizonRefused.of("net.neoforged.neoforge.client.RenderTypeGroup.isEmpty");
    }
}
