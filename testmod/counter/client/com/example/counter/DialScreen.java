package com.example.counter;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** The dial's own screen: a panel of its own texture, a gauge, its number, a button that turns it by one, a field for its name. */
public class DialScreen extends AbstractContainerScreen<DialMenu> {
    private static final ResourceLocation PANEL = ResourceLocation.fromNamespaceAndPath(Counter.MODID, "gui/dial.png");

    private EditBox name;
    private int seen;

    public DialScreen(DialMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 160;
        inventoryLabelY = 131;
    }

    @Override
    protected void init() {
        super.init();
        name = addRenderableWidget(new EditBox(font, leftPos + 60, topPos + 20, 80, 12, Component.literal("name")));
        name.setValue(menu.name());
        addRenderableWidget(new Turner(leftPos + 60, topPos + 40));
    }

    @Override
    protected void containerTick() {
        seen++;
    }

    /** The cell's presses, which the screen takes itself. */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isHovering(menu.cell.x, menu.cell.y, 16, 16, mouseX, mouseY)) return super.mouseClicked(mouseX, mouseY, button);
        slotClicked(menu.cell, menu.cell.index, button, hasShiftDown() ? ClickType.QUICK_MOVE : ClickType.PICKUP);
        return true;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        // Over the slots, and nearer.
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 300);
        graphics.fill(leftPos, topPos, leftPos + 2, topPos + 2, 0xFFFF0000);
        graphics.pose().popPose();
        if (isHovering(8, 20, 16, 50, mouseX, mouseY)) graphics.renderComponentTooltip(font, List.of(Component.literal("The dial"), Component.literal(menu.number() + " of 10")), mouseX, mouseY);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        graphics.fillGradient(leftPos + 8, topPos + 70 - 5 * menu.number(), leftPos + 24, topPos + 70, 0xFF00FF00, 0xFF008000);
        // The furthest of all, drawn last.
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, -10);
        graphics.fill(leftPos - 1, topPos - 1, leftPos + imageWidth + 1, topPos + imageHeight + 1, 0xFF000000);
        graphics.pose().popPose();
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        graphics.drawString(font, menu.number() + " after " + seen, 30, 60, 0x404040, false);
        graphics.renderItem(new ItemStack(ModItems.COUNTER.get(), menu.number()), 30, 40);
    }

    /** The button: a press turns the dial by one, by three with the shift key held. */
    private final class Turner extends AbstractWidget {
        Turner(int x, int y) {
            super(x, y, 40, 12, Component.literal("Turn"));
            setTooltip(Tooltip.create(Component.literal("By one")));
        }

        @Override
        public void onClick(double mouseX, double mouseY) {
            PacketDistributor.sendToServer(new DialMenu.Turn(hasShiftDown() ? 3 : 1, name.getValue()));
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), isHoveredOrFocused() ? 0xFF8080FF : 0xFF808080);
            graphics.drawCenteredString(font, getMessage(), getX() + width / 2, getY() + 2, 0xFFFFFF);
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }

    @EventBusSubscriber(modid = Counter.MODID, value = Dist.CLIENT)
    public static final class Screens {
        private Screens() {}

        @SubscribeEvent
        static void register(RegisterMenuScreensEvent event) {
            event.register(DialMenu.TYPE.get(), DialScreen::new);
        }
    }
}
