package net.minecraft.client.resources.model;

import java.util.Comparator;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's Material: a sprite of an atlas, by the two names. */
public class Material {
    public static final Comparator<Material> COMPARATOR = Comparator.comparing(Material::atlasLocation).thenComparing(Material::texture);

    private final ResourceLocation atlasLocation;
    private final ResourceLocation texture;

    public Material(ResourceLocation atlasLocation, ResourceLocation texture) {
        this.atlasLocation = atlasLocation;
        this.texture = texture;
    }

    public ResourceLocation atlasLocation() {
        return atlasLocation;
    }

    public ResourceLocation texture() {
        return texture;
    }

    public TextureAtlasSprite sprite() {
        return Minecraft.getInstance().getTextureAtlas(atlasLocation).apply(texture);
    }

    public RenderType renderType(java.util.function.Function<ResourceLocation, RenderType> type) {
        return type.apply(atlasLocation);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o != null && getClass() == o.getClass() && atlasLocation.equals(((Material) o).atlasLocation) && texture.equals(((Material) o).texture);
    }

    @Override
    public int hashCode() {
        return Objects.hash(atlasLocation, texture);
    }

    @Override
    public String toString() {
        return "Material{atlasLocation=" + atlasLocation + ", texture=" + texture + "}";
    }
}
