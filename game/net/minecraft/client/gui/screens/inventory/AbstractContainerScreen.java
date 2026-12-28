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
 * and takes the presses and the keys no element of the mod's takes. But of a menu with no block of the mod's under it, of which Horizon shows nothing (HorizonScreens.alone): its slots, what is
 * carried and what clicks and keys do are drawn and told from here, as the game's are (Horizon's container_screen.rs, inventory_input.rs and menu.rs; observed: ClientProbe).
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
            if (isHovering(slot, mouseX, mouseY) && slot.isActive()) {
                this.hoveredSlot = slot;
                if (alone() && slot.isHighlightable()) guiGraphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, slotColor);
            }
        }
        if (!alone()) HorizonScreens.slots(leftPos, topPos);
        renderLabels(guiGraphics, mouseX, mouseY);
        if (alone() && !menu.getCarried().isEmpty()) {
            ItemStack carried = menu.getCarried();
            String count = null;
            if (isQuickCrafting && quickCraftSlots.size() > 1) {
                carried = carried.copyWithCount(remainder);
                if (carried.isEmpty()) count = net.minecraft.ChatFormatting.YELLOW + "0";
            }
            renderFloatingItem(guiGraphics, carried, mouseX - leftPos - 8, mouseY - topPos - 8, count);
        }
        guiGraphics.pose().popPose();
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderTransparentBackground(guiGraphics);
        renderBg(guiGraphics, partialTick, mouseX, mouseY);
    }

    /** Whether Horizon shows nothing of its menu. */
    private boolean alone() {
        return HorizonScreens.alone(menu);
    }

    /** The tooltip of the item in the slot under the mouse: Horizon's, of its own menu's slots. */
    protected void renderTooltip(GuiGraphics guiGraphics, int x, int y) {
        if (alone() && menu.getCarried().isEmpty() && hoveredSlot != null && hoveredSlot.hasItem()) guiGraphics.renderTooltip(font, hoveredSlot.getItem(), x, y);
    }

    protected List<Component> getTooltipFromContainerItem(ItemStack stack) {
        return getTooltipFromItem(minecraft, stack);
    }

    public void renderFloatingItem(GuiGraphics guiGraphics, ItemStack stack, int x, int y, String text) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 232.0F);
        guiGraphics.renderItem(stack, x, y);
        guiGraphics.renderItemDecorations(font, stack, x, y, text);
        guiGraphics.pose().popPose();
    }

    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(font, title, titleLabelX, titleLabelY, 4210752, false);
        guiGraphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 4210752, false);
    }

    protected abstract void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY);

    /** How many of what is carried are left when it is spread over the slots gone over. */
    private int remainder;

    /** A slot of the menu and its item, or what a spread would put in it: Horizon's, of its own menu's. */
    protected void renderSlot(GuiGraphics guiGraphics, Slot slot) {
        if (!alone()) return;
        ItemStack stack = slot.getItem(), carried = menu.getCarried();
        String count = null;
        boolean spread = false;
        if (isQuickCrafting && quickCraftSlots.contains(slot) && !carried.isEmpty()) {
            if (quickCraftSlots.size() == 1) return;
            if (AbstractContainerMenu.canItemQuickReplace(slot, carried, true) && menu.canDragTo(slot)) {
                spread = true;
                int most = Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried));
                int put = AbstractContainerMenu.getQuickCraftPlaceCount(quickCraftSlots, quickCraftingType, carried) + (stack.isEmpty() ? 0 : stack.getCount());
                if (put > most) {
                    put = most;
                    count = net.minecraft.ChatFormatting.YELLOW.toString() + most;
                }
                stack = carried.copyWithCount(put);
            } else {
                quickCraftSlots.remove(slot);
                recalculateQuickCraftRemaining();
            }
        }
        if (stack.isEmpty() && slot.isActive()) {
            com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> icon = slot.getNoItemIcon();
            if (icon != null) {
                guiGraphics.blit(slot.x, slot.y, 0, 16, 16, minecraft.getTextureAtlas(icon.getFirst()).apply(icon.getSecond()));
                return;
            }
        }
        if (spread) guiGraphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, -2130706433);
        guiGraphics.renderItem(stack, slot.x, slot.y);
        guiGraphics.renderItemDecorations(font, stack, slot.x, slot.y, count);
    }

    /** How many of what is carried a spread leaves. */
    public void recalculateQuickCraftRemaining() {
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty() || !isQuickCrafting) return;
        if (quickCraftingType == 2) {
            remainder = carried.getMaxStackSize();
            return;
        }
        remainder = carried.getCount();
        for (Slot slot : quickCraftSlots) {
            int had = slot.getItem().isEmpty() ? 0 : slot.getItem().getCount(), most = Math.min(carried.getMaxStackSize(), slot.getMaxStackSize(carried));
            remainder -= Math.min(AbstractContainerMenu.getQuickCraftPlaceCount(quickCraftSlots, quickCraftingType, carried) + had, most) - had;
        }
    }

    public Slot findSlot(double mouseX, double mouseY) {
        for (int i = 0; i < menu.slots.size(); i++) {
            Slot slot = menu.slots.get(i);
            if (isHovering(slot, mouseX, mouseY) && slot.isActive()) return slot;
        }
        return null;
    }

    /** No element took it: it is Horizon's (a slot of its menu, the stack carried thrown outside), or a slot's here. */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;
        if (!alone()) {
            HorizonScreens.pass();
            return true;
        }
        boolean clones = minecraft.options.keyPickItem.isActiveAndMatches(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(button)) && minecraft.gameMode.hasInfiniteItems();
        Slot slot = findSlot(mouseX, mouseY);
        long now = net.minecraft.Util.getMillis();
        this.doubleclick = lastClickSlot == slot && now - lastClickTime < 250L && lastClickButton == button;
        this.skipNextRelease = false;
        if (button != 0 && button != 1 && !clones) checkHotbarMouseClicked(button);
        else {
            // A slot beside the screen's frame (a side bar's) is a slot (observed: essais' explore Clicks2).
            int id = slot != null ? slot.index : hasClickedOutside(mouseX, mouseY, leftPos, topPos, button) ? -999 : -1;
            if (id != -1 && !isQuickCrafting) {
                if (menu.getCarried().isEmpty()) {
                    if (clones) slotClicked(slot, id, button, ClickType.CLONE);
                    else if (id != -999 && hasShiftDown()) {
                        this.lastQuickMoved = slot != null && slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
                        slotClicked(slot, id, button, ClickType.QUICK_MOVE);
                    } else slotClicked(slot, id, button, id == -999 ? ClickType.THROW : ClickType.PICKUP);
                    this.skipNextRelease = true;
                } else {
                    this.isQuickCrafting = true;
                    this.quickCraftingButton = button;
                    quickCraftSlots.clear();
                    this.quickCraftingType = button == 0 ? 0 : button == 1 ? 1 : 2;
                }
            }
        }
        this.lastClickSlot = slot;
        this.lastClickTime = now;
        this.lastClickButton = button;
        return true;
    }

    /** A mouse button the game's hotbar or off hand is bound to: none is, by itself. */
    public void checkHotbarMouseClicked(int keyCode) {
        if (!alone()) HorizonScreens.pass();
    }

    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        return mouseX < guiLeft || mouseY < guiTop || mouseX >= guiLeft + imageWidth || mouseY >= guiTop + imageHeight;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!alone()) {
            HorizonScreens.pass();
            return true;
        }
        Slot slot = findSlot(mouseX, mouseY);
        ItemStack carried = menu.getCarried();
        if (isQuickCrafting && slot != null && !carried.isEmpty() && (carried.getCount() > quickCraftSlots.size() || quickCraftingType == 2)
                && AbstractContainerMenu.canItemQuickReplace(slot, carried, true) && slot.mayPlace(carried) && menu.canDragTo(slot)) {
            quickCraftSlots.add(slot);
            recalculateQuickCraftRemaining();
        }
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
        if (alone()) return released(mouseX, mouseY, button);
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

    /** The press ends: twice on a slot, all of what is carried is gathered there, or with shift all that was last moved goes too; a spread is put down; what is carried is, where it is let go. */
    private boolean released(double mouseX, double mouseY, int button) {
        Slot slot = findSlot(mouseX, mouseY);
        int id = slot != null ? slot.index : hasClickedOutside(mouseX, mouseY, leftPos, topPos, button) ? -999 : -1;
        if (doubleclick && slot != null && button == 0 && menu.canTakeItemForPickAll(ItemStack.EMPTY, slot)) {
            if (!hasShiftDown()) slotClicked(slot, id, button, ClickType.PICKUP_ALL);
            else if (!lastQuickMoved.isEmpty()) {
                for (Slot other : menu.slots) {
                    if (other != null && other.mayPickup(minecraft.player) && other.hasItem() && other.isSameInventory(slot) && AbstractContainerMenu.canItemQuickReplace(other, lastQuickMoved, true)) {
                        slotClicked(other, other.index, button, ClickType.QUICK_MOVE);
                    }
                }
            }
            this.doubleclick = false;
            this.lastClickTime = 0L;
        } else {
            if (isQuickCrafting && quickCraftingButton != button) {
                this.isQuickCrafting = false;
                quickCraftSlots.clear();
                this.skipNextRelease = true;
                return true;
            }
            if (skipNextRelease) {
                this.skipNextRelease = false;
                return true;
            }
            if (isQuickCrafting && !quickCraftSlots.isEmpty()) {
                slotClicked(null, -999, AbstractContainerMenu.getQuickcraftMask(0, quickCraftingType), ClickType.QUICK_CRAFT);
                for (Slot one : quickCraftSlots) slotClicked(one, one.index, AbstractContainerMenu.getQuickcraftMask(1, quickCraftingType), ClickType.QUICK_CRAFT);
                slotClicked(null, -999, AbstractContainerMenu.getQuickcraftMask(2, quickCraftingType), ClickType.QUICK_CRAFT);
            } else if (!menu.getCarried().isEmpty()) {
                if (minecraft.options.keyPickItem.isActiveAndMatches(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(button))) slotClicked(slot, id, button, ClickType.CLONE);
                else {
                    boolean moves = id != -999 && hasShiftDown();
                    if (moves) this.lastQuickMoved = slot != null && slot.hasItem() ? slot.getItem().copy() : ItemStack.EMPTY;
                    slotClicked(slot, id, button, moves ? ClickType.QUICK_MOVE : ClickType.PICKUP);
                }
            }
        }
        if (menu.getCarried().isEmpty()) this.lastClickTime = 0L;
        this.isQuickCrafting = false;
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
        if (!alone()) {
            HorizonScreens.pass();
            return true;
        }
        com.mojang.blaze3d.platform.InputConstants.Key key = com.mojang.blaze3d.platform.InputConstants.getKey(keyCode, scanCode);
        if (minecraft.options.keyInventory.isActiveAndMatches(key)) {
            onClose();
            return true;
        }
        boolean taken = checkHotbarKeyPressed(keyCode, scanCode);
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            if (minecraft.options.keyPickItem.isActiveAndMatches(key)) {
                slotClicked(hoveredSlot, hoveredSlot.index, 0, ClickType.CLONE);
                taken = true;
            } else if (minecraft.options.keyDrop.isActiveAndMatches(key)) {
                slotClicked(hoveredSlot, hoveredSlot.index, hasControlDown() ? 1 : 0, ClickType.THROW);
                taken = true;
            }
        }
        // Another key: the game's own, as over any screen (a picture taken).
        if (!taken) HorizonScreens.pass();
        return true;
    }

    /** What the slot under the mouse holds changes places with what a place of the hotbar, or the other hand, has. */
    protected boolean checkHotbarKeyPressed(int keyCode, int scanCode) {
        if (!menu.getCarried().isEmpty() || hoveredSlot == null) return false;
        com.mojang.blaze3d.platform.InputConstants.Key key = com.mojang.blaze3d.platform.InputConstants.getKey(keyCode, scanCode);
        if (minecraft.options.keySwapOffhand.isActiveAndMatches(key)) {
            slotClicked(hoveredSlot, hoveredSlot.index, 40, ClickType.SWAP);
            return true;
        }
        for (int i = 0; i < 9; i++) {
            if (minecraft.options.keyHotbarSlots[i].isActiveAndMatches(key)) {
                slotClicked(hoveredSlot, hoveredSlot.index, i, ClickType.SWAP);
                return true;
            }
        }
        return false;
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
