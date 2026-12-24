package net.minecraft.data.tags;

/** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
public abstract class TagsProvider implements net.minecraft.data.DataProvider {
    protected TagsProvider() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.data.tags.TagsProvider.<init>");
    }

    /** Refusing stand-in, made from the game's signatures (its API): what a mod names of it, each refusing when run. */
    public static interface TagLookup extends java.util.function.Function {
        static net.minecraft.data.tags.TagsProvider.TagLookup empty() {
            throw net.minecraft.HorizonRefused.of("net.minecraft.data.tags.TagsProvider$TagLookup.empty");
        }
    }
}
