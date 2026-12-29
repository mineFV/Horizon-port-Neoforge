package net.minecraft.network.syncher;

import java.util.HashMap;
import java.util.Map;

/**
 * Not the game's: the numbers of what an entity's class shows its clients. A class's own come after those of the classes above it; how many
 * the game's have was observed (probe/OwnEntityProbe: a class on each).
 */
final class HorizonDataNumbers {
    private HorizonDataNumbers() {}

    /** The last number given to a class of the mod's. */
    private static final Map<Class<?>, Integer> LAST = new HashMap<>();

    /** How many each of the game's has, those above it counted (observed of every one: essais' explore DataNumbers). */
    private static final String GAMES = ""
            + "8:AbstractHurtingProjectile,AbstractWindCharge,BlockAttachedEntity,BreezeWindCharge,DragonFireball,Entity,EvokerFangs,ExperienceOrb,HangingEntity,LeashFenceKnotEntity,LightningBolt,LlamaSpit,Marker,Projectile,ShulkerBullet,ThrowableProjectile,WindCharge "
            + "9:EyeOfEnder,FallingBlockEntity,Fireball,ItemEntity,LargeFireball,OminousItemSpawner,Painting,SmallFireball,Snowball,ThrowableItemProjectile,ThrownEgg,ThrownEnderpearl,ThrownExperienceBottle,ThrownPotion,WitherSkull "
            + "10:AbstractArrow,EndCrystal,FishingHook,GlowItemFrame,ItemFrame,PrimedTnt,SpectralArrow 11:AreaEffectCloud,Arrow,FireworkRocketEntity,Interaction,VehicleEntity "
            + "12:ThrownTrident 14:AbstractMinecart,AbstractMinecartContainer,Minecart,MinecartChest,MinecartHopper,MinecartSpawner,MinecartTNT "
            + "15:Boat,ChestBoat,LivingEntity,MinecartFurnace "
            + "16:AbstractGolem,AbstractSkeleton,AmbientCreature,Breeze,Endermite,FlyingMob,Giant,MinecartCommandBlock,Mob,Monster,PathfinderMob,PatrollingMonster,Silverfish,Squid,Stray,WaterAnimal,WitherSkeleton "
            + "17:AbstractFish,AbstractIllager,AbstractPiglin,AbstractSchoolingFish,AgeableMob,Animal,Bat,Blaze,Bogged,CaveSpider,Chicken,Cod,Cow,EnderDragon,Ghast,GlowSquid,IronGolem,MagmaCube,Phantom,PiglinBrute,Raider,Ravager,Salmon,Skeleton,Slime,SnowGolem,Spider,Tadpole,Vex,Vindicator,Warden,Zoglin "
            + "18:AbstractHorse,AbstractVillager,Allay,Armadillo,ElderGuardian,Evoker,Guardian,Hoglin,Illusioner,MushroomCow,Ocelot,Pillager,PolarBear,Pufferfish,Rabbit,Sheep,SkeletonHorse,SpellcasterIllager,TropicalFish,WanderingTrader,Witch,ZombieHorse "
            + "19:AbstractChestedHorse,Bee,Creeper,Dolphin,Donkey,Drowned,EnderMan,Frog,Horse,Husk,Mule,Pig,ShoulderRidingEntity,Shulker,Sniffer,TamableAnimal,Villager,Zombie,ZombifiedPiglin "
            + "20:Axolotl,Camel,Goat,Parrot,Piglin,Strider,WitherBoss 21:Fox,Llama,Player,ServerPlayer,TraderLlama,ZombieVillager 22:ArmorStand 23:Cat,Display,Panda,Turtle,Wolf "
            + "24:Display$BlockDisplay 25:Display$ItemDisplay 28:Display$TextDisplay ";
    private static final Map<String, Integer> OF_THE_GAME = new HashMap<>();

    private static int ofTheGame(String name) {
        if (OF_THE_GAME.isEmpty()) {
            for (String row : GAMES.trim().split(" ")) for (String one : row.substring(row.indexOf(':') + 1).split(",")) OF_THE_GAME.put(one, Integer.parseInt(row.substring(0, row.indexOf(':'))));
        }
        Integer count = OF_THE_GAME.get(name.substring(name.lastIndexOf('.') + 1));
        if (count == null) throw new UnsupportedOperationException("how many data " + name + " shows its clients isn't modelled (horizon-port-neoforge)");
        return count;
    }

    /** Whether a class is the mod's: one of the game's has the game's data alone, which are Horizon's. */
    static boolean own(Class<?> of) {
        return !of.getName().startsWith("net.minecraft.") && !of.getName().startsWith("net.neoforged.");
    }

    /** How many a class has, those above it counted. */
    static int count(Class<?> of) {
        for (Class<?> c = of; c != null; c = c.getSuperclass()) {
            Integer last = LAST.get(c);
            if (last != null) return last + 1;
            if (c.getName().startsWith("net.minecraft.")) return ofTheGame(c.getName());
        }
        throw new IllegalArgumentException(of + " is no entity's class");
    }

    /** How many places one of a class needs: none for one of the game's whose data are all Horizon's. */
    static int places(Class<?> of) {
        if (own(of)) return count(of);
        for (Class<?> c = of; c != null; c = c.getSuperclass()) if (LAST.containsKey(c)) return ofTheGame(of.getName());
        return 0;
    }

    /** How many of them are the game's. */
    static int game(Class<?> of) {
        for (Class<?> c = of; c != null; c = c.getSuperclass()) if (c.getName().startsWith("net.minecraft.")) return ofTheGame(c.getName());
        throw new IllegalArgumentException(of + " is no entity's class");
    }

    /** The next of a class; those a stand-in of the game's defines itself (an arrow's) come after what is above it, as the game's do. */
    static int next(Class<?> of) {
        Integer last = LAST.get(of);
        int number = last != null ? last + 1 : count(own(of) ? of : of.getSuperclass());
        LAST.put(of, number);
        return number;
    }
}
