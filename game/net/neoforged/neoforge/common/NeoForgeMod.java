package net.neoforged.neoforge.common;

/**
 * The stand-in for NeoForge's NeoForgeMod: what a mod asks of NeoForge's own content: milk as a fluid, registered under
 * the game's namespace once a mod asks for it (Mekanism does), its bucket then a container of it (observed, BucketProbe).
 * Horizon's world has no such fluid: it is what the mod's tanks hold, never a block's.
 */
public class NeoForgeMod {
    private static boolean milkFluid;
    private static final net.minecraft.resources.ResourceKey<?> FLUID_TYPES = net.minecraft.resources.ResourceKey.createRegistryKey(net.minecraft.resources.ResourceLocation.parse("neoforge:fluid_type"));

    /** The game's fluid types, as NeoForge registers them (observed, FluidTypeProbe). */
    public static final net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType> EMPTY_TYPE = type("empty",
            net.neoforged.neoforge.fluids.FluidType.Properties.create().descriptionId("block.minecraft.air").density(0).temperature(0).viscosity(0));
    public static final net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType> WATER_TYPE = type("water",
            net.neoforged.neoforge.fluids.FluidType.Properties.create().descriptionId("block.minecraft.water"));
    public static final net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType> LAVA_TYPE = type("lava",
            net.neoforged.neoforge.fluids.FluidType.Properties.create().descriptionId("block.minecraft.lava").lightLevel(15).density(3000).viscosity(6000).temperature(1300));

    private static net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType> type(String name, net.neoforged.neoforge.fluids.FluidType.Properties properties) {
        net.minecraft.resources.ResourceKey<net.neoforged.neoforge.fluids.FluidType> key = net.minecraft.resources.ResourceKey.create(FLUID_TYPES,
                net.minecraft.resources.ResourceLocation.withDefaultNamespace(name));
        return net.neoforged.neoforge.registries.HorizonRegistries.bind(key, new net.neoforged.neoforge.fluids.FluidType(properties));
    }

    public static final net.neoforged.neoforge.registries.DeferredHolder<net.neoforged.neoforge.fluids.FluidType, net.neoforged.neoforge.fluids.FluidType> MILK_TYPE = milk(FLUID_TYPES, "milk");
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.material.Fluid, net.minecraft.world.level.material.Fluid> MILK = milk(net.minecraft.core.registries.Registries.FLUID, "milk");
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.level.material.Fluid, net.minecraft.world.level.material.Fluid> FLOWING_MILK = milk(net.minecraft.core.registries.Registries.FLUID, "flowing_milk");

    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundEvent> BUCKET_EMPTY_MILK = milk(net.minecraft.core.registries.Registries.SOUND_EVENT, "item.bucket.empty_milk");
    public static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundEvent> BUCKET_FILL_MILK = milk(net.minecraft.core.registries.Registries.SOUND_EVENT, "item.bucket.fill_milk");

    private static <T> net.neoforged.neoforge.registries.DeferredHolder<T, T> milk(net.minecraft.resources.ResourceKey<?> registry, String name) {
        return net.neoforged.neoforge.registries.DeferredHolder.create(registry, net.minecraft.resources.ResourceLocation.withDefaultNamespace(name));
    }

    /** NeoForge's attributes each living thing has (observed: essais' explore Own2). */
    public static final net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> SWIM_SPEED = attribute("swim_speed", new PercentageAttribute("neoforge.swim_speed", 1.0, 0.0, 1024.0).setSyncable(true));
    public static final net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> NAMETAG_DISTANCE = attribute("nametag_distance",
            new net.minecraft.world.entity.ai.attributes.RangedAttribute("neoforge.name_tag_distance", 64.0, 0.0, 64.0).setSyncable(true).setSentiment(net.minecraft.world.entity.ai.attributes.Attribute.Sentiment.NEUTRAL));

    /** Whether a player may fly as in creative: Horizon's players have no such attribute, so a modifier on it changes nothing there. */
    public static final net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> CREATIVE_FLIGHT = attribute("creative_flight", new BooleanAttribute("neoforge.creative_flight", false).setSyncable(true));

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute(String name, net.minecraft.world.entity.ai.attributes.Attribute attribute) {
        return (net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>) (Object) net.neoforged.neoforge.registries.HorizonRegistries.bind(net.minecraft.resources.ResourceKey.create(
                net.minecraft.core.registries.Registries.ATTRIBUTE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("neoforge", name)), (Object) attribute);
    }

    private NeoForgeMod() {}

    public static void enableMilkFluid() {
        if (milkFluid) return;
        milkFluid = true;
        net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties milk = new net.neoforged.neoforge.fluids.BaseFlowingFluid.Properties(MILK_TYPE, MILK, FLOWING_MILK)
                .bucket(() -> net.neoforged.neoforge.registries.HorizonRegistries.item("minecraft:milk_bucket"));
        for (net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.sounds.SoundEvent, net.minecraft.sounds.SoundEvent> sound : java.util.List.of(BUCKET_EMPTY_MILK, BUCKET_FILL_MILK)) {
            net.neoforged.neoforge.registries.HorizonRegistries.neoForges(sound.getKey(), () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(sound.getId()));
        }
        net.neoforged.neoforge.registries.HorizonRegistries.neoForges(MILK_TYPE.getKey(), () -> new net.neoforged.neoforge.fluids.FluidType(net.neoforged.neoforge.fluids.FluidType.Properties.create().density(1024).viscosity(1024)
                .sound(SoundActions.BUCKET_FILL, BUCKET_FILL_MILK.get()).sound(SoundActions.BUCKET_EMPTY, BUCKET_EMPTY_MILK.get())));
        net.neoforged.neoforge.registries.HorizonRegistries.neoForges(MILK.getKey(), () -> new net.neoforged.neoforge.fluids.BaseFlowingFluid.Source(milk));
        net.neoforged.neoforge.registries.HorizonRegistries.neoForges(FLOWING_MILK.getKey(), () -> new net.neoforged.neoforge.fluids.BaseFlowingFluid.Flowing(milk));
    }

    /** Not the game's: whether a mod asked for milk as a fluid. */
    public static boolean horizonMilkFluid() {
        return milkFluid;
    }
}
