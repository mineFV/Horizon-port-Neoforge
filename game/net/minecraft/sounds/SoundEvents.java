package net.minecraft.sounds;

import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's SoundEvents: the sounds of the blocks' sound types here (SoundType) and the ones a mod
 * names, their ids and range observed in a server (`standins --horizon-src`, probe/ChunkProbe.java). Not here: the others, the registry they are in.
 */
public class SoundEvents {
    public static final SoundEvent DEEPSLATE_BREAK = sound("block.deepslate.break");
    public static final SoundEvent DEEPSLATE_FALL = sound("block.deepslate.fall");
    public static final SoundEvent DEEPSLATE_HIT = sound("block.deepslate.hit");
    public static final SoundEvent DEEPSLATE_PLACE = sound("block.deepslate.place");
    public static final SoundEvent DEEPSLATE_STEP = sound("block.deepslate.step");
    public static final SoundEvent GRASS_BREAK = sound("block.grass.break");
    public static final SoundEvent GRASS_FALL = sound("block.grass.fall");
    public static final SoundEvent GRASS_HIT = sound("block.grass.hit");
    public static final SoundEvent GRASS_PLACE = sound("block.grass.place");
    public static final SoundEvent GRASS_STEP = sound("block.grass.step");
    public static final SoundEvent SAND_BREAK = sound("block.sand.break");
    public static final SoundEvent SAND_FALL = sound("block.sand.fall");
    public static final SoundEvent SAND_HIT = sound("block.sand.hit");
    public static final SoundEvent SAND_PLACE = sound("block.sand.place");
    public static final SoundEvent SAND_STEP = sound("block.sand.step");

    /** The click of a button of the interface's. */
    public static final net.minecraft.core.Holder.Reference<SoundEvent> UI_BUTTON_CLICK = (net.minecraft.core.Holder.Reference<SoundEvent>) holder("ui.button.click");
    public static final SoundEvent PLAYER_TELEPORT = sound("entity.player.teleport");
    public static final SoundEvent ITEM_PICKUP = sound("entity.item.pickup");
    public static final SoundEvent FIRE_EXTINGUISH = sound("block.fire.extinguish");
    public static final SoundEvent STONE_PRESSURE_PLATE_CLICK_ON = sound("block.stone_pressure_plate.click_on");
    public static final SoundEvent STONE_PRESSURE_PLATE_CLICK_OFF = sound("block.stone_pressure_plate.click_off");
    public static final SoundEvent SHULKER_TELEPORT = sound("entity.shulker.teleport");
    public static final SoundEvent SHOVEL_FLATTEN = sound("item.shovel.flatten");
    public static final SoundEvent HOE_TILL = sound("item.hoe.till");
    public static final SoundEvent GLASS_BREAK = sound("block.glass.break");
    public static final SoundEvent GLASS_FALL = sound("block.glass.fall");
    public static final SoundEvent GLASS_HIT = sound("block.glass.hit");
    public static final SoundEvent GLASS_PLACE = sound("block.glass.place");
    public static final SoundEvent GLASS_STEP = sound("block.glass.step");
    /** A holder, as the game registers it: its key and its sound (observed in a server, CubeProbe's equip sound). */
    public static final net.minecraft.core.Holder<SoundEvent> ARMOR_EQUIP_GENERIC = holder("item.armor.equip_generic");
    public static final SoundEvent GOAT_MILK = sound("entity.goat.milk");
    public static final SoundEvent FOX_TELEPORT = sound("entity.fox.teleport");
    public static final SoundEvent ENDERMAN_TELEPORT = sound("entity.enderman.teleport");
    public static final SoundEvent COW_MILK = sound("entity.cow.milk");
    public static final SoundEvent CHEST_OPEN = sound("block.chest.open");
    public static final SoundEvent CHEST_CLOSE = sound("block.chest.close");
    public static final SoundEvent BUCKET_FILL = sound("item.bucket.fill");
    public static final SoundEvent BUCKET_FILL_LAVA = sound("item.bucket.fill_lava");
    public static final SoundEvent BUCKET_EMPTY = sound("item.bucket.empty");
    public static final SoundEvent BARREL_OPEN = sound("block.barrel.open");
    public static final SoundEvent BARREL_CLOSE = sound("block.barrel.close");
    public static final SoundEvent AXE_WAX_OFF = sound("item.axe.wax_off");
    public static final SoundEvent AXE_STRIP = sound("item.axe.strip");
    public static final SoundEvent AXE_SCRAPE = sound("item.axe.scrape");

    public SoundEvents() {}

    private static SoundEvent sound(String id) {
        return SoundEvent.createVariableRangeEvent(ResourceLocation.withDefaultNamespace(id));
    }

    @SuppressWarnings("unchecked")
    private static net.minecraft.core.Holder<SoundEvent> holder(String id) {
        return net.neoforged.neoforge.registries.HorizonRegistries.bind(
                (net.minecraft.resources.ResourceKey<SoundEvent>) (Object) net.minecraft.resources.ResourceKey.create(
                        (net.minecraft.resources.ResourceKey) net.minecraft.core.registries.Registries.SOUND_EVENT, ResourceLocation.withDefaultNamespace(id)),
                sound(id));
    }
}
