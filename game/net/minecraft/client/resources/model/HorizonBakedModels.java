package net.minecraft.client.resources.model;

import java.util.HashMap;
import java.util.function.Function;

/** Not the game's: the baked models by their names, an item's baked as it is first asked for. */
final class HorizonBakedModels extends HashMap<ModelResourceLocation, BakedModel> {
    private static final long serialVersionUID = 1L;
    private final transient Function<ModelResourceLocation, BakedModel> item;

    HorizonBakedModels(Function<ModelResourceLocation, BakedModel> item) {
        this.item = item;
    }

    @Override
    public BakedModel get(Object key) {
        BakedModel found = super.get(key);
        if (found == null && key instanceof ModelResourceLocation location) {
            found = item.apply(location);
            if (found != null) put(location, found);
        }
        return found;
    }

    @Override
    public boolean containsKey(Object key) {
        return get(key) != null;
    }
}
