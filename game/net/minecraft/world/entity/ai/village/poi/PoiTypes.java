package net.minecraft.world.entity.ai.village.poi;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** The stand-in for the game's PoiTypes: the names of its own kinds of points of interest. What each is of is Horizon's. */
public class PoiTypes {
    public static final ResourceKey<PoiType> ARMORER = key("armorer");
    public static final ResourceKey<PoiType> BUTCHER = key("butcher");
    public static final ResourceKey<PoiType> CARTOGRAPHER = key("cartographer");
    public static final ResourceKey<PoiType> CLERIC = key("cleric");
    public static final ResourceKey<PoiType> FARMER = key("farmer");
    public static final ResourceKey<PoiType> FISHERMAN = key("fisherman");
    public static final ResourceKey<PoiType> FLETCHER = key("fletcher");
    public static final ResourceKey<PoiType> LEATHERWORKER = key("leatherworker");
    public static final ResourceKey<PoiType> LIBRARIAN = key("librarian");
    public static final ResourceKey<PoiType> MASON = key("mason");
    public static final ResourceKey<PoiType> SHEPHERD = key("shepherd");
    public static final ResourceKey<PoiType> TOOLSMITH = key("toolsmith");
    public static final ResourceKey<PoiType> WEAPONSMITH = key("weaponsmith");
    public static final ResourceKey<PoiType> HOME = key("home");
    public static final ResourceKey<PoiType> MEETING = key("meeting");
    public static final ResourceKey<PoiType> BEEHIVE = key("beehive");
    public static final ResourceKey<PoiType> BEE_NEST = key("bee_nest");
    public static final ResourceKey<PoiType> NETHER_PORTAL = key("nether_portal");
    public static final ResourceKey<PoiType> LODESTONE = key("lodestone");
    public static final ResourceKey<PoiType> LIGHTNING_ROD = key("lightning_rod");

    /** Not the game's: one of its own kinds, of which nothing is known here. */
    static final PoiType UNKNOWN = new PoiType(java.util.Set.of(), 0, 0);

    public PoiTypes() {}

    @SuppressWarnings("unchecked")
    static ResourceKey<PoiType> key(String name) {
        return ResourceKey.create((ResourceKey<net.minecraft.core.Registry<PoiType>>) Registries.POINT_OF_INTEREST_TYPE, ResourceLocation.withDefaultNamespace(name));
    }
}
