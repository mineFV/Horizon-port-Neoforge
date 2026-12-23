package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import net.minecraft.world.entity.Entity;

/**
 * What each type's entities are (`instanceof`), of the classes the stand-ins have: the game's own made of each type, theirs from what
 * Horizon says of one (HorizonFacts' line: its type, whether it is living, a mob, a projectile).
 */
final class EntityKindProbe {
    private EntityKindProbe() {}

    /** Each type and Horizon's letters for one. */
    static final String TYPES = "allay LM,area_effect_cloud,armadillo LM,armor_stand L,arrow J,axolotl LM,bat LM,bee LM,blaze LM,block_display,boat,bogged LM,breeze LM,breeze_wind_charge J,camel LM,cat LM,cave_spider LM,chest_boat,"
            + "chest_minecart,chicken LM,cod LM,command_block_minecart,cow LM,creeper LM,dolphin LM,donkey LM,dragon_fireball J,drowned LM,egg J,elder_guardian LM,end_crystal,ender_dragon LM,ender_pearl J,enderman LM,endermite LM,evoker LM,"
            + "evoker_fangs,experience_bottle J,experience_orb,eye_of_ender,falling_block,firework_rocket J,fox LM,frog LM,furnace_minecart,ghast LM,giant LM,glow_item_frame,glow_squid LM,goat LM,guardian LM,hoglin LM,hopper_minecart,"
            + "horse LM,husk LM,illusioner LM,interaction,iron_golem LM,item I,item_display,item_frame,ominous_item_spawner,fireball J,leash_knot,lightning_bolt,llama LM,llama_spit J,magma_cube LM,marker,minecart,mooshroom LM,mule LM,"
            + "ocelot LM,painting,panda LM,parrot LM,phantom LM,pig LM,piglin LM,piglin_brute LM,pillager LM,polar_bear LM,potion J,pufferfish LM,rabbit LM,ravager LM,salmon LM,sheep LM,shulker LM,shulker_bullet J,silverfish LM,"
            + "skeleton LM,skeleton_horse LM,slime LM,small_fireball J,sniffer LM,snow_golem LM,snowball J,spawner_minecart,spectral_arrow J,spider LM,squid LM,stray LM,strider LM,tadpole LM,text_display,tnt,tnt_minecart,trader_llama LM,"
            + "trident J,tropical_fish LM,turtle LM,vex LM,villager LM,vindicator LM,wandering_trader LM,warden LM,wind_charge J,witch LM,wither LM,wither_skeleton LM,wither_skull J,wolf LM,zoglin LM,zombie LM,zombie_horse LM,"
            + "zombie_villager LM,zombified_piglin LM,fishing_bobber J";

    private static Entity one(String type, String is) throws ReflectiveOperationException {
        if (GameProbe.LEVEL != null) return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.get(net.minecraft.resources.ResourceLocation.withDefaultNamespace(type)).create(GameProbe.LEVEL);
        java.lang.reflect.Method made = Class.forName("net.minecraft.world.entity.HorizonEntities").getMethod("horizonMade", String.class);
        return (Entity) made.invoke(null, "7 minecraft:" + type + " 1 2 _A" + is + " 0 0 0 0 0 0 0 0 0");
    }

    static void run() {
        Class<?>[] kinds = {net.minecraft.world.entity.LivingEntity.class, net.minecraft.world.entity.Mob.class, net.minecraft.world.entity.PathfinderMob.class, net.minecraft.world.entity.AgeableMob.class,
            net.minecraft.world.entity.animal.Animal.class, net.minecraft.world.entity.animal.AbstractGolem.class, net.minecraft.world.entity.animal.Cow.class, net.minecraft.world.entity.animal.goat.Goat.class,
            net.minecraft.world.entity.animal.Fox.class, net.minecraft.world.entity.monster.Shulker.class, net.minecraft.world.entity.monster.Enemy.class, net.minecraft.world.entity.decoration.ArmorStand.class,
            net.minecraft.world.entity.ExperienceOrb.class, net.minecraft.world.entity.LightningBolt.class, net.minecraft.world.entity.projectile.Projectile.class, net.neoforged.neoforge.entity.PartEntity.class,
            net.minecraft.world.entity.item.ItemEntity.class, net.minecraft.world.entity.player.Player.class, net.minecraft.world.entity.EquipmentUser.class, net.minecraft.world.entity.Leashable.class,
            net.minecraft.world.entity.Targeting.class, net.minecraft.world.entity.VariantHolder.class, net.minecraft.world.entity.TraceableEntity.class, net.minecraft.world.entity.Attackable.class, net.minecraft.world.Container.class,
            net.minecraft.world.MenuProvider.class, net.minecraft.world.Nameable.class, net.neoforged.neoforge.common.IShearable.class, net.neoforged.neoforge.attachment.AttachmentHolder.class};
        for (String t : TYPES.split(",")) {
            String type = t.split(" ")[0], is = t.contains(" ") ? t.split(" ")[1] : "";
            p("kind " + type, () -> {
                Entity e;
                try {
                    e = one(type, is);
                } catch (ReflectiveOperationException x) {
                    return "not made: " + (x.getCause() == null ? x : x.getCause());
                }
                StringBuilder b = new StringBuilder();
                for (Class<?> k : kinds) if (k.isInstance(e)) b.append(k.getSimpleName()).append(' ');
                return b;
            });
        }
    }
}
