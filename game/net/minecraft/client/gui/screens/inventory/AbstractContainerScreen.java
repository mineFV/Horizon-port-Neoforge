package net.minecraft.client.gui.screens.inventory;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.HorizonScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The stand-in for the game's AbstractContainerScreen: a mod's own screen over its menu, observed (ClientProbe): where it is in the
 * window, the order it is drawn in (its background, its elements, the slots, its labels), which slot the mouse is over. The slots
 * themselves are Horizon's menu's: it draws their items and their highlight where the slots are drawn here (HorizonScreens.slots),
 * and takes the presses and the keys no element of the mod's takes.
 */
public abstract class AbstractContainerScreen<T extends AbstractContainerMenu> extends Screen implements MenuAccess<T> {
    public static final int SLOT_ITEM_BLIT_OFFSET = 100;

    protected int imageWidth = 176;
    protected int imageHeight = 166;
    protected int titleLabelX;
    protected int titleLabelY;
    protected int inventoryLabelX;
    protected int inventoryLabelY;
    protected final T menu;
    protected final Component playerInventoryTitle;
    protected Slot hoveredSlot;
    public Slot clickedSlot;
    public Slot snapbackEnd;
    public Slot lastClickSlot;
    protected int leftPos;
    protected int topPos;
    public boolean isSplittingStack;
    public ItemStack draggingItem = ItemStack.EMPTY;
    public int snapbackStartX;
    public int snapbackStartY;
    public long snapbackTime;
    public ItemStack snapbackItem = ItemStack.EMPTY;
    protected final Set<Slot> quickCraftSlots = new HashSet<>();
    protected boolean isQuickCrafting;
    public int quickCraftingType;
    public int quickCraftingButton;
    public boolean skipNextRelease;
    public long lastClickTime;
    public int lastClickButton;
    public boolean doubleclick;
    public ItemStack lastQuickMoved = ItemStack.EMPTY;
    protected int slotColor = -2130706433;

    public AbstractContainerScreen(T menu, Inventory playerInventory, Component title) {
        super(title);
        this.menu = menu;
        this.playerInventoryTitle = playerInventory.getDisplayName();
        this.skipNextRelease = true;
        this.titleLabelX = 8;
        this.titleLabelY = 6;
        this.inventoryLabelX = 8;
        this.inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void init() {
        this.leftPos = (width - imageWidth) / 2;
        this.topPos = (height - imageHeight) / 2;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(leftPos, topPos, 0.0F);
        this.hoveredSlot = null;
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            if (slot.isActive()) renderSlot(guiGraphics, slot);
            if (isHovering(slot, mouseX, mouseY) && slot.isActive()) this.hoveredSlot = slot;
        }
        HorizonScreens.slots(leftPos, topPos);
        renderLabels(guiGraphics, mouseX, mouseY);
        guiGraphics.pose().popPose();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(guiGraphics);
        renderBg(guiGraphics, partialTick, mouseX, mouseY);
    }

    /** Horizon's: the tooltip of the item in the slot under the mouse. */
    protected void renderTooltip(GuiGraphics guiGraphics, int x, int y) {}

    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        return getTooltipFromItem(minecraft, stack);
    }

    public void renderFloatingItem(GuiGraphics guiGraphics, ItemStack stack, int x, int y, String text) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.renderFloatingItem");
    }

    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 4210752, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }

    protected abstract void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY);

    /** Horizon's: a slot of its menu and its item. */
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {}

    public void recalculateQuickCraftRemaining() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.recalculateQuickCraftRemaining");
    }

    public Slot findSlot(double mouseX, double mouseY) {
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            if (isHovering(slot, mouseX, mouseY) && slot.isActive()) return slot;
        }
        return null;
    }

    /** No element took it: it is Horizon's (a slot of its menu, the stack carried thrown outside). */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        HorizonScreens.pass();
        return true;
    }

    public void checkHotbarMouseClicked(int keyCode) {
        HorizonScreens.pass();
    }

    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return mouseX < guiLeft || mouseY < guiTop || mouseX >= guiLeft + imageWidth || mouseY >= guiTop + imageHeight;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        HorizonScreens.pass();
        return true;
    }

    /**
     * A press begun with a stack carried on a slot of the mod's own (a window's: its element says so, isQuickCrafting) puts it down
     * where it is let go (observed: essais' explore Clicks; over one slot or none, spreading a stack over several not modelled);
     * any other is Horizon's.
     */
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        super.mouseReleased(mouseX, mouseY, button);
        if (!isQuickCrafting) {
            HorizonScreens.pass();
            return true;
        }
        this.isQuickCrafting = false;
        quickCraftSlots.clear();
        Slot slot = findSlot(mouseX, mouseY);
        if (slot != null && button == quickCraftingButton && !menu.getCarried().isEmpty()) {
            slotClicked(slot, slot.index, button, hasShiftDown() ? ClickType.QUICK_MOVE : ClickType.PICKUP);
        }
        return true;
    }

    public boolean isHovering(Slot slot, double mouseX, double mouseY) {
        return isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY);
    }

    protected boolean isHovering(int x, int y, int width, int height, double mouseX, double mouseY) {
        double overX = mouseX - leftPos, overY = mouseY - topPos;
        return overX >= x - 1 && overX < x + width + 1 && overY >= y - 1 && overY < y + height + 1;
    }

    /** A slot of the mod's own (a window's, which Horizon's menu has none of) clicked: its server's menu does it (HorizonScreens.click). */
    protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
        HorizonScreens.click(slot == null ? slotId : slot.index, mouseButton, type);
    }

    /** No element took it: it is Horizon's (closing the screen, the hotbar's keys, throwing the stack under the mouse). */
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (super.keyPressed(keyCode, scanCode, modifiers)) return true;
        HorizonScreens.pass();
        return true;
    }

    @Override
    public void removed() {}

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public final void tick() {
        super.tick();
        // The game's closes a dead player's container here (observed): Horizon does, from its server.
        containerTick();
    }

    protected void containerTick() {}

    @Override
    public T getMenu() {
        return menu;
    }

    public Slot getSlotUnderMouse() {
        return hoveredSlot;
    }

    public int getGuiLeft() {
        return leftPos;
    }

    public int getGuiTop() {
        return topPos;
    }

    public int getXSize() {
        return imageWidth;
    }

    public int getYSize() {
        return imageHeight;
    }

    @Override
    public void onClose() {
        HorizonScreens.close();
    }
}
