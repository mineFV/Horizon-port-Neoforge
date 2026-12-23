package com.example.counter;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The dial's menu: its player's inventory, its cell, its number, and the message its client turns it with. */
public class DialMenu extends AbstractContainerMenu {
    public static final DeferredRegister<MenuType<?>> TYPES = DeferredRegister.create(Registries.MENU, Counter.MODID);
    public static final DeferredHolder<MenuType<?>, MenuType<DialMenu>> TYPE = TYPES.register("dial", () -> IMenuTypeExtension.create(
            (id, inventory, data) -> new DialMenu(id, inventory, (DialBlockEntity) inventory.player.level().getBlockEntity(data.readBlockPos()))));

    public final DialBlockEntity dial;
    /** A slot its screen alone shows and takes the presses of, as a window's of Mekanism's: Horizon's menu has none of it. */
    public final Slot cell;

    DialMenu(int id, Inventory inventory, DialBlockEntity dial) {
        super(TYPE.get(), id);
        this.dial = dial;
        for (int column = 0; column < 9; column++) addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        cell = addSlot(new Slot(dial.cell, 0, 150, 60));
    }

    public int number() {
        return dial.number;
    }

    public String name() {
        return dial.name;
    }

    /** The cell's stack goes whole to the player's first free slot. */
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = index == cell.index ? cell.getItem() : ItemStack.EMPTY;
        for (int i = 0; i < 9 && !stack.isEmpty(); i++) {
            if (slots.get(i).hasItem()) continue;
            slots.get(i).set(stack);
            cell.set(ItemStack.EMPTY);
            break;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        dial.told += "closed;";
    }

    /** What the screen sends its server: turn the dial by so much, and name it. */
    public record Turn(int by, String name) implements CustomPacketPayload {
        public static final Type<Turn> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Counter.MODID, "turn"));
        static final StreamCodec<RegistryFriendlyByteBuf, Turn> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Turn::by, ByteBufCodecs.STRING_UTF8, Turn::name, Turn::new);

        @Override
        public Type<Turn> type() {
            return TYPE;
        }

        static void handle(Turn turn, IPayloadContext context) {
            context.enqueueWork(() -> {
                if (context.player().containerMenu instanceof DialMenu menu) menu.dial.turn(turn.by, turn.name, context.player());
            });
        }
    }

    /** Naming no bus, as Mekanism's: each event goes to its own. */
    @EventBusSubscriber(modid = Counter.MODID)
    public static final class Messages {
        private Messages() {}

        @SubscribeEvent
        static void register(RegisterPayloadHandlersEvent event) {
            event.registrar("1").playToServer(Turn.TYPE, Turn.CODEC, Turn::handle);
        }
    }
}
