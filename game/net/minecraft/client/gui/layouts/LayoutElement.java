package net.minecraft.client.gui.layouts;

import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;

/** The stand-in for the game's LayoutElement: what has a place on the screen (observed, ClientProbe). */
public interface LayoutElement {
    void setX(int x);

    void setY(int y);

    int getX();

    int getY();

    int getWidth();

    int getHeight();

    default ScreenRectangle getRectangle() {
        return new ScreenRectangle(getX(), getY(), getWidth(), getHeight());
    }

    default void setPosition(int x, int y) {
        setX(x);
        setY(y);
    }

    void visitWidgets(Consumer<AbstractWidget> consumer);
}
