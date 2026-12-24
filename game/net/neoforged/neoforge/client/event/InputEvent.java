package net.neoforged.neoforge.client.event;

import net.neoforged.bus.api.Event;

/** The stand-in for NeoForge's InputEvent: what the player does with the mouse and the keys. */
public abstract class InputEvent extends Event {
    protected InputEvent() {}

    /** The stand-in for InputEvent.MouseScrollingEvent. */
    public static class MouseScrollingEvent extends InputEvent implements net.neoforged.bus.api.ICancellableEvent {
        private final double scrollDeltaX;
        private final double scrollDeltaY;
        private final boolean leftDown;
        private final boolean middleDown;
        private final boolean rightDown;
        private final double mouseX;
        private final double mouseY;

        public MouseScrollingEvent(double scrollDeltaX, double scrollDeltaY, boolean leftDown, boolean middleDown, boolean rightDown, double mouseX, double mouseY) {
            this.scrollDeltaX = scrollDeltaX;
            this.scrollDeltaY = scrollDeltaY;
            this.leftDown = leftDown;
            this.middleDown = middleDown;
            this.rightDown = rightDown;
            this.mouseX = mouseX;
            this.mouseY = mouseY;
        }

        public double getScrollDeltaX() {
            return scrollDeltaX;
        }

        public double getScrollDeltaY() {
            return scrollDeltaY;
        }

        public boolean isLeftDown() {
            return leftDown;
        }

        public boolean isMiddleDown() {
            return middleDown;
        }

        public boolean isRightDown() {
            return rightDown;
        }

        public double getMouseX() {
            return mouseX;
        }

        public double getMouseY() {
            return mouseY;
        }
    }
}
