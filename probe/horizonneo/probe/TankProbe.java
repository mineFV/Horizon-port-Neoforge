package horizonneo.probe;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.fluids.FluidActionResult;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/** What goes between a tank and a container: a bucket filled and emptied, one of a stack put away, a player's hand; and how full an inventory is. In a server alone. */
final class TankProbe {
    private TankProbe() {}

    private static FluidTank tank(int most, String holds) {
        FluidTank tank = new FluidTank(most);
        if (!holds.isEmpty()) tank.setFluid(new FluidStack(holds.startsWith("water") ? Fluids.WATER : Fluids.LAVA, Integer.parseInt(holds.substring(5))));
        return tank;
    }

    private static String told(FluidStack fluid) {
        return fluid.isEmpty() ? "none" : fluid.getFluid() == Fluids.WATER ? "water" + fluid.getAmount() : "lava " + fluid.getAmount();
    }

    private static String told(FluidActionResult done) {
        return done.isSuccess() + " " + done.getResult() + (done == FluidActionResult.FAILURE);
    }

    private static String told(IItemHandler slots) {
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < slots.getSlots(); i++) if (!slots.getStackInSlot(i).isEmpty()) b.append(i).append('=').append(slots.getStackInSlot(i)).append(' ');
        return b.append(']').toString();
    }

    private static List<ItemStack> containers() {
        return List.of(new ItemStack(Items.BUCKET), new ItemStack(Items.BUCKET, 3), new ItemStack(Items.BUCKET, 16), new ItemStack(Items.WATER_BUCKET), new ItemStack(Items.LAVA_BUCKET), new ItemStack(Items.MILK_BUCKET), new ItemStack(Items.GLASS_BOTTLE, 2),
                new ItemStack(Items.STONE, 5), ItemStack.EMPTY);
    }

    static void run(ServerLevel level) {
        String[][] tanks = {{"1000", ""}, {"999", ""}, {"4000", "water1000"}, {"4000", "water3500"}, {"4000", "lava 2500"}, {"4000", "water999"}, {"4000", "water4000"}, {"500", "lava 500"}};
        for (String[] of : tanks) {
            for (int c = 0; c < containers().size(); c++) {
                int which = c;
                String name = containers().get(c) + " and " + of[0] + " " + of[1];
                GameProbe.p("tank " + name, () -> {
                    StringBuilder b = new StringBuilder();
                    for (boolean fills : new boolean[] {true, false}) for (boolean really : new boolean[] {true, false}) for (int most : new int[] {Integer.MAX_VALUE, 1000, 500}) {
                        FluidTank tank = tank(Integer.parseInt(of[0]), of[1]);
                        ItemStack held = containers().get(which);
                        FluidActionResult one = fills ? FluidUtil.tryFillContainer(held, tank, most, null, really) : FluidUtil.tryEmptyContainer(held, tank, most, null, really);
                        b.append(told(one)).append(' ').append(told(tank.getFluid())).append(' ').append(held).append('|');
                        // Put away in one slot with nothing, one of the same, and none.
                        for (int room = 0; room < 3; room++) {
                            FluidTank again = tank(Integer.parseInt(of[0]), of[1]);
                            ItemStackHandler slots = new ItemStackHandler(room == 0 ? 2 : 1);
                            if (room > 0) slots.setStackInSlot(0, room == 1 && !fills ? new ItemStack(Items.BUCKET, 4) : new ItemStack(Items.STONE, 64));
                            FluidActionResult put = fills ? FluidUtil.tryFillContainerAndStow(held, again, slots, most, null, really) : FluidUtil.tryEmptyContainerAndStow(held, again, slots, most, null, really);
                            b.append(told(put)).append(told(again.getFluid())).append(told(slots)).append(held).append('|');
                        }
                    }
                    return b;
                });
                GameProbe.p("tank in hand " + name, () -> {
                    StringBuilder b = new StringBuilder();
                    for (boolean creative : new boolean[] {false, true}) for (InteractionHand hand : InteractionHand.values()) {
                        FakePlayer who = new FakePlayer(level, new GameProfile(new UUID(7, 11), "Someone"));
                        who.getAbilities().instabuild = creative;
                        who.setItemInHand(hand, containers().get(which));
                        FluidTank tank = tank(Integer.parseInt(of[0]), of[1]);
                        b.append(FluidUtil.interactWithFluidHandler(who, hand, tank)).append(' ').append(told(tank.getFluid())).append(' ').append(who.getItemInHand(hand));
                        for (int i = 0; i < 41; i++) if (!who.getInventory().getItem(i).isEmpty()) b.append(' ').append(i).append('=').append(who.getInventory().getItem(i));
                        b.append('|');
                    }
                    return b;
                });
            }
        }
        GameProbe.p("tank to tank", () -> {
            StringBuilder b = new StringBuilder();
            for (String[] from : tanks) for (String[] to : tanks) for (boolean really : new boolean[] {true, false}) {
                FluidTank a = tank(Integer.parseInt(from[0]), from[1]), z = tank(Integer.parseInt(to[0]), to[1]);
                b.append(told(FluidUtil.tryFluidTransfer(z, a, 700, really))).append(told(a.getFluid())).append(told(z.getFluid())).append(' ');
                b.append(told(FluidUtil.tryFluidTransfer(z, a, new FluidStack(Fluids.WATER, 300), really))).append(told(a.getFluid())).append(told(z.getFluid())).append('|');
            }
            return b;
        });
        GameProbe.p("tank from a bucket", () -> {
            StringBuilder b = new StringBuilder();
            for (int room : new int[] {999, 1000, 1001}) for (boolean really : new boolean[] {false, true}) {
                FluidTank to = new FluidTank(room);
                b.append(told(FluidUtil.tryFluidTransfer(to, FluidUtil.getFluidHandler(new ItemStack(Items.WATER_BUCKET)).get(), Integer.MAX_VALUE, really))).append(told(to.getFluid())).append(' ');
                b.append(told(FluidUtil.tryFluidTransfer(to, FluidUtil.getFluidHandler(new ItemStack(Items.WATER_BUCKET)).get(), new FluidStack(Fluids.WATER, 1000), really))).append(told(to.getFluid())).append('|');
            }
            return b;
        });
        GameProbe.p("tank contained", () -> {
            StringBuilder b = new StringBuilder();
            for (ItemStack one : containers()) b.append(FluidUtil.getFluidContained(one).map(TankProbe::told)).append(FluidUtil.getFluidHandler(one).isPresent()).append(' ');
            return b.append(FluidUtil.getFilledBucket(new FluidStack(Fluids.LAVA, 5)));
        });
        GameProbe.p("tank given to a player", () -> {
            StringBuilder b = new StringBuilder();
            for (int preferred : new int[] {-1, 0, 5, 35, 36, 40}) for (ItemStack given : List.of(new ItemStack(Items.STONE, 64), new ItemStack(Items.STONE, 3), new ItemStack(Items.BUCKET), ItemStack.EMPTY)) {
                FakePlayer who = new FakePlayer(level, new GameProfile(new UUID(7, 12), "Someone"));
                who.getInventory().setItem(5, new ItemStack(Items.STONE, 10));
                who.getInventory().setItem(20, new ItemStack(Items.STONE, 60));
                ItemStack stack = given.copy();
                ItemHandlerHelper.giveItemToPlayer(who, stack, preferred);
                for (int i = 0; i < 41; i++) if (!who.getInventory().getItem(i).isEmpty()) b.append(i).append('=').append(who.getInventory().getItem(i)).append(' ');
                b.append(stack).append('|');
            }
            return b;
        });
        GameProbe.p("tank how full", () -> {
            StringBuilder b = new StringBuilder();
            java.util.Random random = new java.util.Random(3);
            for (int i = 0; i < 60; i++) {
                ItemStackHandler slots = new ItemStackHandler(1 + random.nextInt(9));
                for (int s = 0; s < slots.getSlots(); s++) if (random.nextBoolean()) slots.setStackInSlot(s, random.nextInt(4) == 0 ? new ItemStack(Items.WATER_BUCKET) : random.nextInt(3) == 0 ? new ItemStack(Items.ENDER_PEARL, 1 + random.nextInt(16)) : new ItemStack(Items.STONE, 1 + random.nextInt(64)));
                b.append(ItemHandlerHelper.calcRedstoneFromInventory(slots)).append(' ');
            }
            return b.append(ItemHandlerHelper.calcRedstoneFromInventory(null));
        });
    }

}
