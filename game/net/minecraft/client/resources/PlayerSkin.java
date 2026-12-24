package net.minecraft.client.resources;

import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's PlayerSkin: what a player looks like. */
public record PlayerSkin(ResourceLocation texture, String textureUrl, ResourceLocation capeTexture, ResourceLocation elytraTexture, Model model, boolean secure) {
    /** The stand-in for PlayerSkin.Model: slim arms or not. */
    public enum Model {
        SLIM("slim"), WIDE("default");

        private final String id;

        Model(String id) {
            this.id = id;
        }

        public static Model byName(String name) {
            return "slim".equals(name) ? SLIM : WIDE;
        }

        public String id() {
            return id;
        }
    }
}
