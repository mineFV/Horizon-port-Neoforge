package net.minecraft.server.network;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public interface ConfigurationTask {

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static record Type(java.lang.String id) {
        public Type {
            if (true) throw net.minecraft.HorizonRefused.of("net.minecraft.server.network.ConfigurationTask$Type.<init>");
        }
        public Type(net.minecraft.resources.ResourceLocation p0) {
            this(net.minecraft.HorizonRefused.<java.lang.String>value("net.minecraft.server.network.ConfigurationTask$Type.<init>"));
        }
    }
}
