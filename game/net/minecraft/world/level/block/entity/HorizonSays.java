package net.minecraft.world.level.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.HorizonEntities;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizonGameBlocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Not the game's: what the game asks of an item, a block or an entity of the mod's besides its events, when its class says it (says.rs, by the names here): how fast a tool digs, what a comparator
 * reads, whether redstone turns to it... Each question is made of what Horizon says of it (`about`), each answer of what the class says.
 */
final class HorizonSays {
    private HorizonSays() {}

    private static CompoundTag yes(boolean yes) {
        CompoundTag out = new CompoundTag();
        out.putBoolean("yes", yes);
        return out;
    }

    private static CompoundTag number(int number) {
        CompoundTag out = new CompoundTag();
        out.putInt("number", number);
        return out;
    }

    private static CompoundTag real(float number) {
        CompoundTag out = new CompoundTag();
        out.putFloat("real", number);
        return out;
    }

    private static CompoundTag text(String text) {
        CompoundTag out = new CompoundTag();
        out.putString("text", text);
        return out;
    }

    private static ItemStack stack(CompoundTag about, String key) {
        return ItemStack.parseOptional(HorizonBridge.REGISTRIES, about.getCompound(key));
    }

    private static Player player(CompoundTag about) {
        return about.contains("most") ? net.minecraft.server.level.HorizonPlayer.of(new java.util.UUID(about.getLong("most"), about.getLong("least")), about.getString("name")) : null;
    }

    /** The one it is about: a player by their UUID, any other by its number; null when Horizon has it no more. */
    private static LivingEntity living(CompoundTag about) {
        return about.contains("most") ? player(about) : HorizonEntities.byNumber(about.getInt("entity")) instanceof LivingEntity living ? living : null;
    }

    private static Direction side(CompoundTag about, String key) {
        return about.contains(key) ? Direction.from3DDataValue(about.getInt(key)) : null;
    }

    static CompoundTag answer(String name, CompoundTag about) {
        if (name.equals("cauldrons")) return text(net.minecraft.core.cauldron.HorizonCauldrons.items());
        if (name.equals("creative_tab")) return HorizonBridge.tabContents(about.getString("tab"), about.getBoolean("permissions"));
        // A client's: what is drawn over an item's icon.
        if (name.startsWith("icon_")) {
            HorizonBridge.clientLoad();
            if (name.equals("icon_items")) return text(net.minecraft.client.HorizonClient.decorated());
            net.minecraft.client.HorizonClient.decorate(stack(about, "stack"));
            return new CompoundTag();
        }
        return name.startsWith("item_") ? item(name, stack(about, "stack"), about) : name.startsWith("block_") ? block(name, HorizonGameBlocks.state(about.getString("state")),
                new BlockPos(about.getInt("x"), about.getInt("y"), about.getInt("z")), about) : entity(name, about);
    }

    private static CompoundTag item(String name, ItemStack stack, CompoundTag about) {
        return switch (name) {
            case "item_speed" -> real(stack.getDestroySpeed(HorizonGameBlocks.state(about.getString("state"))));
            case "item_harvests" -> yes(stack.isCorrectToolForDrops(HorizonGameBlocks.state(about.getString("state"))));
            // `stack` was in the hand, `now` is.
            case "item_reequips" -> yes(stack.getItem().shouldCauseReequipAnimation(stack, stack(about, "now"), about.getBoolean("changed")));
            case "item_breaks_anew" -> yes(stack.getItem().shouldCauseBlockBreakReset(stack, stack(about, "now")));
            case "item_kept" -> yes(stack.getItem().isNotReplaceableByPickAction(stack, player(about), about.getInt("slot")));
            case "item_currency" -> yes(stack.getItem().isPiglinCurrency(stack));
            case "item_neutral" -> yes(stack.getItem().makesPiglinsNeutral(stack, living(about)));
            // Whether one flies with it, and a tick of one who does.
            case "item_glides" -> yes(stack.canElytraFly(living(about)));
            case "item_glided" -> yes(stack.elytraFlightTick(living(about), about.getInt("ticks")));
            // Which enderman isn't told.
            case "item_mask" -> yes(stack.getItem().isEnderMask(stack, player(about), null));
            case "item_wears" -> number(stack.getItem().damageItem(stack, about.getInt("amount"), living(about), broken -> {}));
            default -> new CompoundTag();
        };
    }

    private static CompoundTag block(String name, BlockState state, BlockPos pos, CompoundTag about) {
        Level level = HorizonBridge.LEVEL;
        return switch (name) {
            case "block_attack" -> {
                state.attack(level, pos, player(about));
                yield new CompoundTag();
            }
            case "block_compared" -> yes(state.hasAnalogOutputSignal());
            case "block_output" -> number(state.getAnalogOutputSignal(level, pos));
            case "block_connects" -> yes(state.canRedstoneConnectTo(level, pos, side(about, "side")));
            case "block_powers" -> yes(state.isSignalSource());
            case "block_signal" -> number(about.getBoolean("direct") ? state.getDirectSignal(level, pos, side(about, "side")) : state.getSignal(level, pos, side(about, "side")));
            case "block_survives" -> yes(state.canSurvive(level, pos));
            case "block_shape" -> text(HorizonGameBlocks.text(state.updateShape(side(about, "side"), HorizonGameBlocks.state(about.getString("other")), level, pos,
                    new BlockPos(about.getInt("ox"), about.getInt("oy"), about.getInt("oz")))));
            case "block_clone" -> {
                CompoundTag out = new CompoundTag();
                BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
                out.put("stack", state.getCloneItemStack(hit, level, pos, player(about)).saveOptional(HorizonBridge.REGISTRIES));
                yield out;
            }
            case "block_resists" -> real(state.getExplosionResistance(level, pos, null));
            case "block_light" -> number(state.getLightEmission(level, pos));
            case "block_open" -> yes(state.isPathfindable(net.minecraft.world.level.pathfinder.PathComputationType.valueOf(about.getString("how"))));
            case "block_path" -> {
                net.minecraft.world.level.pathfinder.PathType type = state.getBlockPathType(level, pos, null);
                yield text(type == null ? "" : type.name());
            }
            // None to a tool with silk touch, whose data says so (its block_experience effect).
            case "block_experience" -> {
                ItemStack tool = stack(about, "stack");
                net.minecraft.world.item.enchantment.ItemEnchantments all = tool.isEmpty() ? net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY : tool.getAllEnchantments(
                        HorizonBridge.REGISTRIES.lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT));
                boolean silk = all.keySet().stream().anyMatch(one -> one.is(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH));
                yield number(silk ? 0 : state.getExpDrop(level, pos, null, player(about), tool));
            }
            case "block_turned" -> text(HorizonGameBlocks.text(state.rotate(net.minecraft.world.level.block.Rotation.valueOf(about.getString("how")))));
            default -> new CompoundTag();
        };
    }

    private static CompoundTag entity(String name, CompoundTag about) {
        // Whether one goes is asked where no world says anything of it.
        net.minecraft.world.entity.Entity entity = name.equals("entity_goes") ? HorizonEntities.known(about.getInt("entity")) : HorizonEntities.byNumber(about.getInt("entity"));
        if (entity == null) return new CompoundTag();
        return switch (name) {
            // Whether one of the mod's goes when no player is near, by how far the nearest is, squared.
            case "entity_goes" -> entity instanceof net.minecraft.world.entity.Mob mob ? yes(mob.removeWhenFarAway(about.getDouble("far"))) : new CompoundTag();
            case "entity_harmed" -> {
                if (!(entity instanceof LivingEntity living)) yield new CompoundTag();
                net.neoforged.neoforge.common.damagesource.DamageContainer container = new net.neoforged.neoforge.common.damagesource.DamageContainer(HorizonEvents.source(about), about.getFloat("original"));
                container.setNewDamage(about.getFloat("amount"));
                living.onDamageTaken(container);
                yield yes(living.getHealth() > 0);
            }
            case "entity_picked" -> {
                CompoundTag out = new CompoundTag();
                ItemStack picked = entity.getPickedResult(new net.minecraft.world.phys.EntityHitResult(entity));
                if (picked != null) out.put("stack", picked.saveOptional(HorizonBridge.REGISTRIES));
                yield out;
            }
            case "entity_pushed" -> yes(entity.isPushable());
            default -> new CompoundTag();
        };
    }
}
