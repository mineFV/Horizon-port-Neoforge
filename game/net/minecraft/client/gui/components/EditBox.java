package net.minecraft.client.gui.components;

import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.HorizonDrawing;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * The stand-in for the game's EditBox: a line of text a player types in, observed (ClientProbe): its cursor and what is selected,
 * the part it shows, the keys, the characters and the presses it takes, how it is drawn. What is selected is drawn as the game's
 * graphics card shows it: its letters blue on white. A formatter of the mod's isn't modelled.
 */
public class EditBox extends AbstractWidget implements Renderable {
    public static final int BACKWARDS = -1;
    public static final int FORWARDS = 1;
    public static final int DEFAULT_TEXT_COLOR = 14737632;
    private static final ResourceLocation TEXT_FIELD = ResourceLocation.withDefaultNamespace("widget/text_field");
    private static final ResourceLocation TEXT_FIELD_HIGHLIGHTED = ResourceLocation.withDefaultNamespace("widget/text_field_highlighted");

    private final Font font;
    private String value = "";
    public int maxLength = 32;
    private boolean bordered = true;
    public boolean canLoseFocus = true;
    private boolean isEditable = true;
    private int displayPos;
    private int cursorPos;
    public int highlightPos;
    private int textColor = DEFAULT_TEXT_COLOR;
    private int textColorUneditable = 7368816;
    private String suggestion;
    private Consumer<String> responder;
    private Predicate<String> filter = text -> true;
    private Component hint;
    private long focusedTime = Util.getMillis();
    private boolean textShadow = true;

    public EditBox(Font font, int width, int height, Component message) {
        this(font, 0, 0, width, height, message);
    }

    public EditBox(Font font, int x, int y, int width, int height, Component message) {
        this(font, x, y, width, height, null, message);
    }

    public EditBox(Font font, int x, int y, int width, int height, EditBox editBox, Component message) {
        super(x, y, width, height, message);
        this.font = font;
        if (editBox != null) setValue(editBox.getValue());
    }

    public void setResponder(Consumer<String> responder) {
        this.responder = responder;
    }

    public void setValue(String text) {
        if (!filter.test(text)) return;
        this.value = text.length() > maxLength ? text.substring(0, maxLength) : text;
        moveCursorToEnd(false);
        setHighlightPos(cursorPos);
        onValueChange(text);
    }

    public String getValue() {
        return value;
    }

    public String getHighlighted() {
        return value.substring(Math.min(cursorPos, highlightPos), Math.max(cursorPos, highlightPos));
    }

    public void setFilter(Predicate<String> validator) {
        this.filter = validator;
    }

    /** A character a player may type: no section sign, no control character. */
    private static boolean allowed(char c) {
        return c != 167 && c >= ' ' && c != 127;
    }

    public void insertText(String textToWrite) {
        int from = Math.min(cursorPos, highlightPos), to = Math.max(cursorPos, highlightPos);
        int room = maxLength - value.length() - (from - to);
        if (room <= 0) return;
        String typed = net.minecraft.util.StringUtil.filterText(textToWrite);
        int length = typed.length();
        if (room < length) {
            if (Character.isHighSurrogate(typed.charAt(room - 1))) room--;
            length = room;
        }
        String text = typed.substring(0, length);
        String changed = value.substring(0, from) + text + value.substring(to);
        if (!filter.test(changed)) return;
        this.value = changed;
        setCursorPosition(from + length);
        setHighlightPos(cursorPos);
        onValueChange(value);
    }

    private void onValueChange(String newText) {
        if (responder != null) responder.accept(newText);
    }

    private void deleteText(int count) {
        if (Screen.hasControlDown()) deleteWords(count);
        else deleteChars(count);
    }

    public void deleteWords(int num) {
        if (value.isEmpty()) return;
        if (highlightPos != cursorPos) insertText("");
        else deleteCharsToPos(getWordPosition(num));
    }

    public void deleteChars(int num) {
        deleteCharsToPos(Math.max(0, Math.min(value.length(), cursorPos + num)));
    }

    public void deleteCharsToPos(int num) {
        if (value.isEmpty()) return;
        if (highlightPos != cursorPos) {
            insertText("");
            return;
        }
        int from = Math.min(num, cursorPos), to = Math.max(num, cursorPos);
        if (from == to) return;
        String changed = value.substring(0, from) + value.substring(to);
        if (!filter.test(changed)) return;
        this.value = changed;
        moveCursorTo(from, false);
    }

    public int getWordPosition(int numWords) {
        int at = cursorPos;
        for (int i = 0; i < Math.abs(numWords); i++) {
            if (numWords > 0) {
                int length = value.length();
                at = value.indexOf(' ', at);
                if (at == -1) at = length;
                else while (at < length && value.charAt(at) == ' ') at++;
            } else {
                while (at > 0 && value.charAt(at - 1) == ' ') at--;
                while (at > 0 && value.charAt(at - 1) != ' ') at--;
            }
        }
        return at;
    }

    public void moveCursor(int delta, boolean select) {
        moveCursorTo(cursorPos + delta, select);
    }

    public void moveCursorTo(int delta, boolean select) {
        setCursorPosition(delta);
        if (!select) setHighlightPos(cursorPos);
        onValueChange(value);
    }

    public void setCursorPosition(int pos) {
        this.cursorPos = Math.max(0, Math.min(value.length(), pos));
        scrollTo(cursorPos);
    }

    public void moveCursorToStart(boolean select) {
        moveCursorTo(0, select);
    }

    public void moveCursorToEnd(boolean select) {
        moveCursorTo(value.length(), select);
    }

    @Override
    protected net.minecraft.network.chat.MutableComponent createNarrationMessage() {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.EditBox.createNarrationMessage");
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isActive() || !isFocused()) return false;
        switch (keyCode) {
            case 259:
                if (isEditable) deleteText(-1);
                return true;
            case 261:
                if (isEditable) deleteText(1);
                return true;
            case 262:
                if (Screen.hasControlDown()) moveCursorTo(getWordPosition(1), Screen.hasShiftDown());
                else moveCursor(1, Screen.hasShiftDown());
                return true;
            case 263:
                if (Screen.hasControlDown()) moveCursorTo(getWordPosition(-1), Screen.hasShiftDown());
                else moveCursor(-1, Screen.hasShiftDown());
                return true;
            case 268:
                moveCursorToStart(Screen.hasShiftDown());
                return true;
            case 269:
                moveCursorToEnd(Screen.hasShiftDown());
                return true;
            default:
                break;
        }
        if (Screen.isSelectAll(keyCode)) {
            moveCursorToEnd(false);
            setHighlightPos(0);
            return true;
        }
        if (Screen.isCopy(keyCode)) {
            Minecraft.getInstance().keyboardHandler.setClipboard(getHighlighted());
            return true;
        }
        if (Screen.isPaste(keyCode)) {
            if (isEditable) insertText(Minecraft.getInstance().keyboardHandler.getClipboard());
            return true;
        }
        if (Screen.isCut(keyCode)) {
            Minecraft.getInstance().keyboardHandler.setClipboard(getHighlighted());
            if (isEditable) insertText("");
            return true;
        }
        return false;
    }

    public boolean canConsumeInput() {
        return isActive() && isFocused() && isEditable;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (!canConsumeInput() || !net.minecraft.util.StringUtil.isAllowedChatCharacter(codePoint)) return false;
        insertText(Character.toString(codePoint));
        return true;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        int over = (int) Math.floor(mouseX) - getX();
        if (bordered) over -= 4;
        String shown = font.plainSubstrByWidth(value.substring(displayPos), getInnerWidth());
        moveCursorTo(font.plainSubstrByWidth(shown, over).length() + displayPos, Screen.hasShiftDown());
    }

    @Override
    public void playDownSound(SoundManager handler) {}

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (!isVisible()) return;
        if (bordered) guiGraphics.blitSprite(isFocused() ? TEXT_FIELD_HIGHLIGHTED : TEXT_FIELD, getX(), getY(), getWidth(), getHeight());
        int color = isEditable ? textColor : textColorUneditable;
        int cursor = cursorPos - displayPos;
        String shown = font.plainSubstrByWidth(value.substring(displayPos), getInnerWidth());
        boolean cursorShown = cursor >= 0 && cursor <= shown.length();
        boolean blinks = isFocused() && (Util.getMillis() - focusedTime) / 300L % 2L == 0L && cursorShown;
        int left = bordered ? getX() + 4 : getX();
        int top = bordered ? getY() + (height - 8) / 2 : getY();
        int end = Math.max(0, Math.min(shown.length(), highlightPos - displayPos));
        int x = left;
        if (!shown.isEmpty()) x = guiGraphics.drawString(font, cursorShown ? shown.substring(0, cursor) : shown, left, top, color, textShadow);
        boolean inside = cursorPos < value.length() || value.length() >= maxLength;
        int cursorX = x;
        if (!cursorShown) {
            cursorX = cursor > 0 ? left + width : left;
        } else if (inside) {
            cursorX = x - 1;
            x--;
        }
        if (!shown.isEmpty() && cursorShown && cursor < shown.length()) guiGraphics.drawString(font, shown.substring(cursor), x, top, color, textShadow);
        if (hint != null && shown.isEmpty() && !isFocused()) guiGraphics.drawString(font, hint, x, top, color, textShadow);
        if (!inside && suggestion != null) guiGraphics.drawString(font, suggestion, cursorX - 1, top, -8355712, textShadow);
        if (blinks) {
            if (inside) guiGraphics.fill(RenderType.guiOverlay(), cursorX, top - 1, cursorX + 1, top + 10, -3092272);
            else guiGraphics.drawString(font, "_", cursorX, top, color, textShadow);
        }
        if (end != cursor) selected(guiGraphics, shown, cursorX, top, left + font.width(shown.substring(0, end)) - 1, end, cursor);
    }

    /** What is selected, from the cursor to the other end: the graphics card turns what is there round under blue, so its letters come blue on white. */
    private void selected(GuiGraphics guiGraphics, String shown, int cursorX, int top, int endX, int end, int cursor) {
        int from = Math.min(cursorX, endX), to = Math.min(Math.max(cursorX, endX), getX() + width);
        if (from > getX() + width) from = getX() + width;
        guiGraphics.fill(RenderType.guiOverlay(), from, top - 1, to, top + 10, -1);
        int first = Math.max(0, Math.min(Math.min(cursor, end), shown.length())), last = Math.max(0, Math.min(Math.max(cursor, end), shown.length()));
        int color = isEditable ? textColor : textColorUneditable;
        guiGraphics.drawString(font, shown.substring(first, last), Math.min(cursorX, endX), top, -16777216 | ~color & 16776960 | 255, false);
    }

    public void setMaxLength(int length) {
        this.maxLength = length;
        if (value.length() > length) {
            this.value = value.substring(0, length);
            onValueChange(value);
        }
    }

    public int getCursorPosition() {
        return cursorPos;
    }

    public boolean isBordered() {
        return bordered;
    }

    public void setBordered(boolean enableBackgroundDrawing) {
        this.bordered = enableBackgroundDrawing;
    }

    public void setTextColor(int color) {
        this.textColor = color;
    }

    public void setTextColorUneditable(int color) {
        this.textColorUneditable = color;
    }

    @Override
    public void setFocused(boolean focused) {
        if (!canLoseFocus && !focused) return;
        super.setFocused(focused);
        if (focused) this.focusedTime = Util.getMillis();
    }

    public void setEditable(boolean enabled) {
        this.isEditable = enabled;
    }

    public int getInnerWidth() {
        return bordered ? width - 8 : width;
    }

    public void setHighlightPos(int position) {
        this.highlightPos = Math.max(0, Math.min(value.length(), position));
        scrollTo(highlightPos);
    }

    private void scrollTo(int position) {
        if (font == null) return;
        this.displayPos = Math.min(displayPos, value.length());
        int room = getInnerWidth();
        int last = font.plainSubstrByWidth(value.substring(displayPos), room).length() + displayPos;
        if (position == displayPos) this.displayPos -= font.plainSubstrByWidth(value, room, true).length();
        if (position > last) this.displayPos += position - last;
        else if (position <= displayPos) this.displayPos -= displayPos - position;
        this.displayPos = Math.max(0, Math.min(value.length(), displayPos));
    }

    public void setCanLoseFocus(boolean canLoseFocus) {
        this.canLoseFocus = canLoseFocus;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean isVisible) {
        this.visible = isVisible;
    }

    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    public int getScreenX(int charNum) {
        return charNum > value.length() ? getX() : getX() + font.width(value.substring(0, charNum));
    }

    @Override
    public void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        throw net.minecraft.HorizonRefused.of("net.minecraft.client.gui.components.EditBox.updateWidgetNarration");
    }

    public void setHint(Component hint) {
        this.hint = hint;
    }

    public void setTextShadow(boolean textShadow) {
        this.textShadow = textShadow;
    }

    public boolean getTextShadow() {
        return textShadow;
    }
}
