package net.minecraft.world.entity;

/**
 * Not the game's: an object of the right class for each entity of Horizon's: of those the stand-ins have, the ones the game's own
 * of that type is of (observed for each of 1.21.1's types: essais' explore Kinds, EntityKindProbe), so that a mod's `instanceof`
 * answers as in the game. A type of a later version's is what Horizon says of it: a mob, living, a projectile, or an entity.
 */
final class HorizonKinds {
    private HorizonKinds() {}

    /** Those that don't live and that no block is put over (observed of each of 1.21.1's types: essais' explore Own5). */
    static boolean blocks(String kind) {
        return kind.equals("minecraft:end_crystal") || kind.equals("minecraft:tnt") || kind.endsWith("minecart") || kind.endsWith("boat") || kind.endsWith("raft");
    }

    /** Those that don't live and that one may point at and hit all the same (observed of each of 1.21.1's types: essais' explore Own4). */
    static boolean pointed(String kind) {
        return switch (kind) {
            case "minecraft:falling_block", "minecraft:breeze_wind_charge", "minecraft:end_crystal", "minecraft:glow_item_frame", "minecraft:interaction", "minecraft:item_frame", "minecraft:fireball",
                    "minecraft:leash_knot", "minecraft:painting", "minecraft:shulker_bullet", "minecraft:tnt", "minecraft:wind_charge", "minecraft:chest_minecart", "minecraft:command_block_minecart",
                    "minecraft:furnace_minecart", "minecraft:hopper_minecart", "minecraft:minecart", "minecraft:spawner_minecart", "minecraft:tnt_minecart" -> true;
            // Minecraft 26.3 has a type for each wood's boat, where 1.21.1 has one.
            default -> kind.endsWith("boat") || kind.endsWith("raft");
        };
    }

    static Entity make(HorizonFacts facts) {
        if (facts.is('I')) return new net.minecraft.world.entity.item.ItemEntity(facts);
        if (facts.is('D')) return new HorizonPart(facts);
        if (facts.is('J')) return shot(facts);
        return switch (facts.kind) {
            case "minecraft:cow" -> new net.minecraft.world.entity.animal.Cow(facts);
            case "minecraft:mooshroom" -> new HorizonMooshroom(facts);
            case "minecraft:villager" -> new HorizonVillager(facts);
            case "minecraft:zombie_villager" -> new HorizonVariedMonster(facts);
            case "minecraft:bogged" -> new HorizonShornMonster(facts);
            case "minecraft:sheep" -> new HorizonSheep(facts);
            case "minecraft:snow_golem" -> new HorizonSnowGolem(facts);
            case "minecraft:goat" -> new net.minecraft.world.entity.animal.goat.Goat(facts);
            case "minecraft:fox" -> new net.minecraft.world.entity.animal.Fox(facts);
            case "minecraft:shulker" -> new net.minecraft.world.entity.monster.Shulker(facts);
            case "minecraft:armor_stand" -> new net.minecraft.world.entity.decoration.ArmorStand(facts);
            case "minecraft:experience_orb" -> new ExperienceOrb(facts);
            case "minecraft:lightning_bolt" -> new LightningBolt(facts);
            case "minecraft:hoglin" -> new HorizonHoglin(facts);
            case "minecraft:vex" -> new HorizonVex(facts);
            case "minecraft:interaction" -> new HorizonInteraction(facts);
            case "minecraft:area_effect_cloud", "minecraft:evoker_fangs", "minecraft:tnt" -> new HorizonOwned(facts);
            case "minecraft:boat" -> new HorizonBoat(facts);
            case "minecraft:chest_boat" -> new HorizonChestBoat(facts);
            case "minecraft:chest_minecart", "minecraft:hopper_minecart" -> new HorizonHolding(facts);
            case "minecraft:painting" -> new HorizonPainting(facts);
            case "minecraft:tropical_fish" -> new HorizonFish(facts);
            case "minecraft:armadillo", "minecraft:bee", "minecraft:camel", "minecraft:chicken", "minecraft:donkey", "minecraft:mule", "minecraft:ocelot", "minecraft:panda", "minecraft:pig", "minecraft:polar_bear", "minecraft:skeleton_horse", "minecraft:sniffer", "minecraft:strider", "minecraft:turtle", "minecraft:zombie_horse" -> new HorizonAnimal(facts);
            case "minecraft:axolotl", "minecraft:cat", "minecraft:frog", "minecraft:horse", "minecraft:llama", "minecraft:parrot", "minecraft:rabbit", "minecraft:trader_llama", "minecraft:wolf" -> new HorizonVariedAnimal(facts);
            case "minecraft:wandering_trader" -> new HorizonAgeable(facts);
            case "minecraft:iron_golem" -> new HorizonGolem(facts);
            case "minecraft:allay", "minecraft:cod", "minecraft:dolphin", "minecraft:glow_squid", "minecraft:pufferfish", "minecraft:salmon", "minecraft:squid", "minecraft:tadpole" -> new HorizonPathfinder(facts);
            case "minecraft:blaze", "minecraft:breeze", "minecraft:cave_spider", "minecraft:creeper", "minecraft:drowned", "minecraft:elder_guardian", "minecraft:enderman", "minecraft:endermite", "minecraft:evoker", "minecraft:giant", "minecraft:guardian", "minecraft:husk", "minecraft:illusioner", "minecraft:piglin", "minecraft:piglin_brute", "minecraft:pillager", "minecraft:ravager", "minecraft:silverfish", "minecraft:skeleton", "minecraft:spider", "minecraft:stray", "minecraft:vindicator", "minecraft:warden", "minecraft:witch", "minecraft:wither", "minecraft:wither_skeleton", "minecraft:zoglin", "minecraft:zombie", "minecraft:zombified_piglin" -> new HorizonMonster(facts);
            case "minecraft:ender_dragon", "minecraft:ghast", "minecraft:magma_cube", "minecraft:phantom", "minecraft:slime" -> new HorizonEnemy(facts);
            default -> facts.is('M') ? new HorizonMob(facts) : facts.is('L') ? new HorizonLiving(facts) : new HorizonThing(facts);
        };
    }

    /** What flies: an arrow of either kind is of its own class, a trident an arrow, what is thrown and what accelerates of theirs. */
    private static Entity shot(HorizonFacts facts) {
        return switch (facts.kind) {
            case "minecraft:arrow" -> new net.minecraft.world.entity.projectile.Arrow(facts);
            case "minecraft:spectral_arrow" -> new net.minecraft.world.entity.projectile.SpectralArrow(facts);
            case "minecraft:trident" -> new HorizonTrident(facts);
            default -> new HorizonProjectile(facts);
        };
    }

    private static final class HorizonTrident extends net.minecraft.world.entity.projectile.AbstractArrow {
        HorizonTrident(HorizonFacts facts) {
            super(facts);
        }

        @Override
        protected net.minecraft.world.item.ItemStack getDefaultPickupItem() {
            return new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TRIDENT);
        }
    }

    private static final class HorizonLiving extends LivingEntity {
        /** Whether it holds things in its left hand: Horizon's own say of a mob; no other does. */
        @Override
        public HumanoidArm getMainArm() {
            return "true".equals(net.minecraft.world.level.HorizonAsk.ask("lefthanded " + horizonKey())) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        }

        HorizonLiving(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonMob extends Mob {
        HorizonMob(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonEnemy extends Mob implements net.minecraft.world.entity.monster.Enemy {
        HorizonEnemy(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonPathfinder extends PathfinderMob {
        HorizonPathfinder(HorizonFacts facts) {
            super(facts);
        }
    }

    private static class HorizonMonster extends PathfinderMob implements net.minecraft.world.entity.monster.Enemy {
        HorizonMonster(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonVex extends HorizonMonster implements TraceableEntity {
        HorizonVex(HorizonFacts facts) {
            super(facts);
        }

        @Override
        public Entity getOwner() {
            return horizonOwner();
        }
    }

    private static final class HorizonVariedMonster extends HorizonMonster implements VariantHolder<Object> {
        HorizonVariedMonster(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonShornMonster extends HorizonMonster implements net.neoforged.neoforge.common.IShearable {
        HorizonShornMonster(HorizonFacts facts) {
            super(facts);
        }
    }

    private static class HorizonAgeable extends AgeableMob {
        HorizonAgeable(HorizonFacts facts) {
            super(facts);
        }

        @Override
        public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob otherParent) {
            throw net.minecraft.HorizonRefused.of("the young of the game's own beings");
        }
    }

    private static final class HorizonVillager extends HorizonAgeable implements VariantHolder<Object> {
        HorizonVillager(HorizonFacts facts) {
            super(facts);
        }
    }

    private static class HorizonGolem extends net.minecraft.world.entity.animal.AbstractGolem {
        HorizonGolem(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonSnowGolem extends HorizonGolem implements net.neoforged.neoforge.common.IShearable {
        HorizonSnowGolem(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonSheep extends HorizonAnimal implements net.neoforged.neoforge.common.IShearable {
        HorizonSheep(HorizonFacts facts) {
            super(facts);
        }
    }

    private static class HorizonAnimal extends net.minecraft.world.entity.animal.Animal {
        HorizonAnimal(HorizonFacts facts) {
            super(facts);
        }

        @Override
        public boolean isFood(net.minecraft.world.item.ItemStack stack) {
            return horizonEats(stack);
        }

        @Override
        public AgeableMob getBreedOffspring(net.minecraft.server.level.ServerLevel level, AgeableMob otherParent) {
            throw net.minecraft.HorizonRefused.of("the young of the game's own animals");
        }
    }

    private static final class HorizonVariedAnimal extends HorizonAnimal implements VariantHolder<Object> {
        HorizonVariedAnimal(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonMooshroom extends net.minecraft.world.entity.animal.Cow implements VariantHolder<Object>, net.neoforged.neoforge.common.IShearable {
        HorizonMooshroom(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonFish extends PathfinderMob implements VariantHolder<Object> {
        HorizonFish(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonPainting extends Entity implements VariantHolder<Object> {
        HorizonPainting(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonBoat extends Entity implements Leashable, VariantHolder<Object> {
        HorizonBoat(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonChestBoat extends HorizonHolding implements Leashable, VariantHolder<Object> {
        HorizonChestBoat(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonHoglin extends HorizonAnimal implements net.minecraft.world.entity.monster.Enemy {
        HorizonHoglin(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonProjectile extends net.minecraft.world.entity.projectile.Projectile {
        HorizonProjectile(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonPart extends net.neoforged.neoforge.entity.PartEntity<Entity> {
        HorizonPart(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonThing extends Entity {
        HorizonThing(HorizonFacts facts) {
            super(facts);
        }
    }

    private static final class HorizonOwned extends Entity implements TraceableEntity {
        HorizonOwned(HorizonFacts facts) {
            super(facts);
        }

        @Override
        public Entity getOwner() {
            return horizonOwner();
        }
    }

    private static final class HorizonInteraction extends Entity implements Attackable, Targeting {
        HorizonInteraction(HorizonFacts facts) {
            super(facts);
        }

        @Override
        public LivingEntity getTarget() {
            throw new UnsupportedOperationException("whom an interaction entity is after isn't modelled (horizon-port-neoforge)");
        }
    }

    /** A boat or a minecart that holds items: a container to a mod, which isn't modelled. */
    private static class HorizonHolding extends Entity implements net.minecraft.world.Container, net.minecraft.world.MenuProvider {
        HorizonHolding(HorizonFacts facts) {
            super(facts);
        }

        private static UnsupportedOperationException unknown() {
            return new UnsupportedOperationException("what a boat or a minecart holds isn't modelled (horizon-port-neoforge)");
        }

        @Override
        public int getContainerSize() {
            throw unknown();
        }

        @Override
        public boolean isEmpty() {
            throw unknown();
        }

        @Override
        public net.minecraft.world.item.ItemStack getItem(int slot) {
            throw unknown();
        }

        @Override
        public net.minecraft.world.item.ItemStack removeItem(int slot, int amount) {
            throw unknown();
        }

        @Override
        public net.minecraft.world.item.ItemStack removeItemNoUpdate(int slot) {
            throw unknown();
        }

        @Override
        public void setItem(int slot, net.minecraft.world.item.ItemStack stack) {
            throw unknown();
        }

        @Override
        public void setChanged() {
            throw unknown();
        }

        @Override
        public boolean stillValid(net.minecraft.world.entity.player.Player player) {
            throw unknown();
        }

        @Override
        public void clearContent() {
            throw unknown();
        }

        @Override
        public net.minecraft.world.inventory.AbstractContainerMenu createMenu(int containerId, net.minecraft.world.entity.player.Inventory inventory, net.minecraft.world.entity.player.Player player) {
            throw unknown();
        }
    }
}
