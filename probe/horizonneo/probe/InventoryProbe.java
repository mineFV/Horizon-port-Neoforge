package horizonneo.probe;

import static horizonneo.probe.GameProbe.p;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * What a player has, and what they do with it: their inventory as stacks are put in it, taken and looked for, what they hold and wear, a click on a
 * block with a stack, and what an item or a block does then when it says nothing of its own. In a server alone, of a player it makes.
 */
final class InventoryProbe {
    private InventoryProbe() {}

    private static ItemStack stack(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace(id)), count);
    }

    private static ItemStack some(java.util.Random random) {
        ItemStack s = switch (random.nextInt(6)) {
            case 0, 1 -> stack("stone", 1 + random.nextInt(64));
            case 2 -> stack("coal", 1 + random.nextInt(90));
            case 3 -> stack("bucket", 1 + random.nextInt(16));
            case 4 -> stack("diamond_sword", 1);
            default -> stack("stone", 1 + random.nextInt(20));
        };
        if (random.nextInt(4) == 0) s.set(DataComponents.CUSTOM_NAME, Component.literal("odd"));
        if (s.isDamageableItem() && random.nextBoolean()) s.setDamageValue(5);
        return s;
    }

    private static String shown(Inventory inventory) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < inventory.getContainerSize(); i++) if (!inventory.getItem(i).isEmpty()) b.append(i).append('=').append(shown(inventory.getItem(i))).append(' ');
        return b.toString();
    }

    private static String shown(ItemStack s) {
        return s.isEmpty() ? "-" : s + (s.has(DataComponents.CUSTOM_NAME) ? "!" : "") + (s.isDamaged() ? "*" : "");
    }

    private static List<net.neoforged.neoforge.common.ItemAbility> abilities() {
        java.util.TreeMap<String, net.neoforged.neoforge.common.ItemAbility> all = new java.util.TreeMap<>();
        for (var set : List.of(net.neoforged.neoforge.common.ItemAbilities.DEFAULT_AXE_ACTIONS, net.neoforged.neoforge.common.ItemAbilities.DEFAULT_HOE_ACTIONS,
                net.neoforged.neoforge.common.ItemAbilities.DEFAULT_SHOVEL_ACTIONS, net.neoforged.neoforge.common.ItemAbilities.DEFAULT_PICKAXE_ACTIONS,
                net.neoforged.neoforge.common.ItemAbilities.DEFAULT_SWORD_ACTIONS, net.neoforged.neoforge.common.ItemAbilities.DEFAULT_SHEARS_ACTIONS,
                net.neoforged.neoforge.common.ItemAbilities.DEFAULT_SHIELD_ACTIONS, net.neoforged.neoforge.common.ItemAbilities.DEFAULT_FISHING_ROD_ACTIONS,
                net.neoforged.neoforge.common.ItemAbilities.DEFAULT_TRIDENT_ACTIONS, net.neoforged.neoforge.common.ItemAbilities.DEFAULT_BRUSH_ACTIONS,
                net.neoforged.neoforge.common.ItemAbilities.DEFAULT_FLINT_ACTIONS, net.neoforged.neoforge.common.ItemAbilities.DEFAULT_SPYGLASS_ACTIONS)) set.forEach(a -> all.put(a.name(), a));
        return new ArrayList<>(all.values());
    }

    /** Where they are and look, given to the stand-ins' player as Horizon tells it (HorizonPlayer.at), their eyes as high as the game's are. */
    private static void looking(Player player, Vec3 at, float yaw, float pitch) {
        try {
            player.getClass().getMethod("at", Vec3.class, float.class, float.class, float.class).invoke(player, at, yaw, pitch, 1.62F);
        } catch (NoSuchMethodException e) {
            try {
                Class<?> entity = net.minecraft.world.entity.Entity.class;
                entity.getMethod("setPos", double.class, double.class, double.class).invoke(player, at.x(), at.y(), at.z());
                entity.getMethod("setYRot", float.class).invoke(player, yaw);
                entity.getMethod("setYHeadRot", float.class).invoke(player, yaw);
                entity.getMethod("setXRot", float.class).invoke(player, pitch);
            } catch (ReflectiveOperationException inTheGame) {
                throw new IllegalStateException(inTheGame);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Their inventory given to the stand-ins' player, as Horizon tells it (HorizonPlayer.having). */
    private static void having(Player player) {
        try {
            player.getClass().getMethod("having", ItemStack[].class, int.class).invoke(player, new ItemStack[41], 0);
        } catch (NoSuchMethodException e) {
            player.getInventory().clearContent();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void run() {
        Player player;
        try {
            player = ClickProbe.player();
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        for (int seed = 0; seed < 36; seed++) {
            int s = seed;
            p("inventory " + seed, () -> {
                java.util.Random random = new java.util.Random(s * 31L);
                having(player);
                Inventory inventory = player.getInventory();
                inventory.selected = random.nextInt(9);
                player.getAbilities().instabuild = s % 4 == 3;
                // Some start nearly full.
                if (s % 3 == 0) for (int i = 0; i < 41; i++) if (random.nextInt(12) != 0) inventory.setItem(i, i >= 36 && i < 40 ? stack("diamond_sword", 1) : some(random));
                StringBuilder all = new StringBuilder();
                List<Object> last = new ArrayList<>();
                for (int i = 0; i < 40; i++) {
                    ItemStack given = some(random);
                    String did = switch (random.nextInt(9)) {
                        case 0, 1, 2 -> "add " + shown(given) + " " + inventory.add(given) + " left " + shown(given);
                        case 3 -> {
                            int slot = random.nextInt(36);
                            yield "add at " + slot + " " + shown(given) + " " + inventory.add(slot, given) + " left " + shown(given);
                        }
                        case 4 -> "room " + shown(given) + " " + inventory.getSlotWithRemainingSpace(given) + " " + inventory.findSlotMatchingItem(given) + " " + inventory.contains(given) + " " + inventory.getFreeSlot();
                        case 5 -> {
                            if (inventory.getFreeSlot() < 0) yield "full";
                            inventory.placeItemBackInInventory(given, false);
                            yield "back, left " + shown(given);
                        }
                        case 6 -> {
                            ItemStack there = inventory.getItem(random.nextInt(41));
                            if (!there.isEmpty()) inventory.removeItem(there);
                            yield "taken " + shown(there);
                        }
                        case 7 -> "some taken " + shown(inventory.removeItem(random.nextInt(41), 1 + random.nextInt(70)));
                        default -> "given " + player.addItem(given) + " left " + shown(given);
                    };
                    all.append(did).append(" -> ").append(shown(inventory)).append('\n');
                    if (i > 37) last.add(did);
                }
                player.getAbilities().instabuild = false;
                return all.toString().hashCode() + " " + last + " " + shown(inventory);
            });
        }
        p("hands and armour", () -> {
            having(player);
            Inventory inventory = player.getInventory();
            inventory.selected = 4;
            StringBuilder b = new StringBuilder();
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                if (slot == EquipmentSlot.BODY) continue;
                player.setItemSlot(slot, stack("stone", 1 + slot.ordinal()));
                b.append(slot).append(' ').append(shown(player.getItemBySlot(slot))).append(' ').append(shown(inventory)).append("| ");
            }
            player.setItemInHand(InteractionHand.MAIN_HAND, stack("coal", 7));
            player.setItemInHand(InteractionHand.OFF_HAND, stack("coal", 8));
            return b + shown(inventory) + shown(player.getMainHandItem()) + shown(player.getOffhandItem()) + shown(player.getItemInHand(InteractionHand.MAIN_HAND)) + shown(inventory.getSelected())
                    + (player.getMainHandItem() == inventory.getItem(4)) + player.hasInfiniteMaterials() + player.isSecondaryUseActive();
        });
        p("a click on a block", () -> {
            having(player);
            player.setItemInHand(InteractionHand.MAIN_HAND, stack("stone", 3));
            BlockHitResult hit = new BlockHitResult(new Vec3(1.5, 2.25, 3.75), Direction.WEST, new BlockPos(1, 2, 3), true);
            UseOnContext c = new UseOnContext(player, InteractionHand.MAIN_HAND, hit);
            var stone = BlockItemProbe.WITH.get();
            var item = BuiltInRegistries.ITEM.get(ResourceLocation.withDefaultNamespace("stick"));
            return c.getClickedPos() + " " + c.getClickedFace() + " " + c.getClickLocation() + " " + c.isInside() + " " + (c.getItemInHand() == player.getMainHandItem()) + " " + (c.getPlayer() == player) + " " + c.getHand() + " "
                    + (c.getLevel() == player.level()) + " " + c.isSecondaryUseActive() + " | " + item.useOn(c) + " " + item.onItemUseFirst(c.getItemInHand(), c) + " " + item.use(player.level(), player, InteractionHand.MAIN_HAND).getResult() + " "
                    + (item.use(player.level(), player, InteractionHand.MAIN_HAND).getObject() == player.getMainHandItem()) + " " + item.interactLivingEntity(c.getItemInHand(), player, player, InteractionHand.MAIN_HAND) + " "
                    + item.doesSneakBypassUse(c.getItemInHand(), player.level(), hit.getBlockPos(), player) + " | " + stone.defaultBlockState().useItemOn(c.getItemInHand(), player.level(), player, InteractionHand.MAIN_HAND, hit);
        });
        p("eyes and looks", () -> {
            StringBuilder b = new StringBuilder(), all = new StringBuilder();
            for (int i = 0; i < 4000; i++) {
                java.util.Random random = new java.util.Random(i);
                float yaw = random.nextFloat(-400, 400), pitch = random.nextFloat(-95, 95);
                looking(player, new Vec3(random.nextDouble(-1e5, 1e5), random.nextDouble(-64, 320), random.nextDouble(-1e5, 1e5)), yaw, pitch);
                String now = player.getEyeHeight() + " " + player.getEyeY() + " " + player.getEyePosition() + " " + player.getLookAngle() + " " + player.getViewVector(1.0F) + " " + player.getDirection();
                all.append(now);
                if (i < 6) b.append(now).append(" | ");
            }
            return all.toString().hashCode() + " " + b;
        });
        p("their own menu", () -> player.inventoryMenu.containerId + " " + (player.containerMenu == player.inventoryMenu) + " " + player.inventoryMenu.active + " " + player.inventoryMenu.stillValid(player));
        p("what an item can do", () -> {
            StringBuilder b = new StringBuilder();
            for (String id : new String[] {"stick", "diamond_axe", "iron_pickaxe", "golden_shovel", "wooden_hoe", "stone_sword", "shears", "shield", "fishing_rod", "trident", "mace", "brush", "bow", "bucket", "flint_and_steel", "fire_charge", "spyglass"}) {
                ItemStack s = stack(id, 1);
                b.append(id).append(' ');
                for (var ability : abilities()) b.append(s.canPerformAction(ability) ? 1 : 0);
                b.append(' ');
            }
            return b.toString();
        });
        p("a block entity type's holder", () -> {
            var type = BlockItemProbe.SAVED.get();
            var holder = type.builtInRegistryHolder();
            return holder.getRegisteredName() + " " + (holder.value() == type) + " " + holder.is(ResourceLocation.fromNamespaceAndPath("horizonprobe", "saved")) + holder.isBound() + " " + holder.key().location();
        });
        p("direction from an angle", () -> {
            StringBuilder b = new StringBuilder(), all = new StringBuilder();
            for (float a = -800; a < 800; a += 0.75f) all.append(Direction.fromYRot(a).ordinal());
            for (double a : new double[] {-45, -45.0001, 45, 44.9999, 135, 225, 315, 360, 1e9, -1e9, Double.NaN}) b.append(Direction.fromYRot(a)).append(' ');
            for (int i = -9; i < 10; i++) b.append(Direction.from2DDataValue(i)).append(' ');
            for (Direction.Axis axis : Direction.Axis.values()) for (Direction.AxisDirection way : Direction.AxisDirection.values()) b.append(Direction.fromAxisAndDirection(axis, way)).append(' ');
            return all.toString().hashCode() + " " + b;
        });
    }
}
