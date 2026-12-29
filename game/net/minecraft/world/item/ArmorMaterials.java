package net.minecraft.world.item;

/** The stand-in for the game's ArmorMaterials: the game's materials a mod names, their values observed in a server. */
public class ArmorMaterials {
    public static final net.minecraft.core.Holder<ArmorMaterial> NETHERITE = game("netherite", defense(3, 6, 8, 3, 11), 15, "item.armor.equip_netherite", 3.0F, 0.1F);
    // The others (observed: essais' explore Constants2), those a mod reads alone going with its translation (Library.named).
    public static final net.minecraft.core.Holder<ArmorMaterial> LEATHER = named("leather 1 2 3 1 3 15 item.armor.equip_leather 0.0 0.0");
    public static final net.minecraft.core.Holder<ArmorMaterial> CHAIN = named("chainmail 1 4 5 2 4 12 item.armor.equip_chain 0.0 0.0");
    public static final net.minecraft.core.Holder<ArmorMaterial> IRON = named("iron 2 5 6 2 5 9 item.armor.equip_iron 0.0 0.0");
    public static final net.minecraft.core.Holder<ArmorMaterial> GOLD = named("gold 1 3 5 2 7 25 item.armor.equip_gold 0.0 0.0");
    public static final net.minecraft.core.Holder<ArmorMaterial> DIAMOND = named("diamond 3 6 8 3 11 10 item.armor.equip_diamond 2.0 0.0");
    public static final net.minecraft.core.Holder<ArmorMaterial> TURTLE = named("turtle 2 5 6 2 5 9 item.armor.equip_turtle 0.0 0.0");
    public static final net.minecraft.core.Holder<ArmorMaterial> ARMADILLO = named("armadillo 3 6 8 3 11 10 item.armor.equip_wolf 0.0 0.0");

    public ArmorMaterials() {}

    /**
     * The defence of boots, leggings, chestplate, helmet and body, in the game's order: its map is an EnumMap, this one
     * a map in the same order (its class differs), which can't be changed.
     */
    private static java.util.Map<ArmorItem.Type, Integer> defense(int boots, int leggings, int chestplate, int helmet, int body) {
        java.util.Map<ArmorItem.Type, Integer> m = new java.util.LinkedHashMap<>();
        m.put(ArmorItem.Type.HELMET, helmet);
        m.put(ArmorItem.Type.CHESTPLATE, chestplate);
        m.put(ArmorItem.Type.LEGGINGS, leggings);
        m.put(ArmorItem.Type.BOOTS, boots);
        m.put(ArmorItem.Type.BODY, body);
        return java.util.Collections.unmodifiableMap(m);
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.Holder<ArmorMaterial> game(String name, java.util.Map<ArmorItem.Type, Integer> defense, int enchantmentValue, String sound, float toughness,
            float knockbackResistance) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.resources.ResourceLocation.withDefaultNamespace(name);
        net.minecraft.resources.ResourceLocation soundId = net.minecraft.resources.ResourceLocation.withDefaultNamespace(sound);
        net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent> soundHolder = (net.minecraft.core.Holder<net.minecraft.sounds.SoundEvent>) (Object) net.neoforged.neoforge.registries.HorizonRegistries
                .bind(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.SOUND_EVENT, soundId), (Object) net.minecraft.sounds.SoundEvent.createVariableRangeEvent(soundId));
        ArmorMaterial material = new ArmorMaterial(defense, enchantmentValue, soundHolder, () -> {
            throw new UnsupportedOperationException("ingredients aren't modelled (horizon-port-neoforge)");
        }, java.util.List.of(new ArmorMaterial.Layer(id)), toughness, knockbackResistance);
        return (net.minecraft.core.Holder<ArmorMaterial>) (Object) net.neoforged.neoforge.registries.HorizonRegistries.bind(
                net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ARMOR_MATERIAL, id), (Object) material);
    }

    private static net.minecraft.core.Holder<ArmorMaterial> named(String said) {
        String[] f = said.split(" ");
        return game(f[0], defense(Integer.parseInt(f[1]), Integer.parseInt(f[2]), Integer.parseInt(f[3]), Integer.parseInt(f[4]), Integer.parseInt(f[5])), Integer.parseInt(f[6]), f[7], Float.parseFloat(f[8]), Float.parseFloat(f[9]));
    }
}
