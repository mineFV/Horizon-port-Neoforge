package net.minecraft.client.gui.navigation;

/** The stand-in for the game's FocusNavigationEvent: a key that moves the focus (observed, ClientProbe). */
public interface FocusNavigationEvent {
    ScreenDirection getVerticalDirectionForInitialFocus();

    record TabNavigation(boolean forward) implements FocusNavigationEvent {
        @Override
        public ScreenDirection getVerticalDirectionForInitialFocus() {
            return forward ? ScreenDirection.DOWN : ScreenDirection.UP;
        }
    }

    class InitialFocus implements FocusNavigationEvent {
        @Override
        public ScreenDirection getVerticalDirectionForInitialFocus() {
            return ScreenDirection.DOWN;
        }
    }

    record ArrowNavigation(ScreenDirection direction) implements FocusNavigationEvent {
        @Override
        public ScreenDirection getVerticalDirectionForInitialFocus() {
            return direction.getAxis() == ScreenAxis.VERTICAL ? direction : ScreenDirection.DOWN;
        }
    }
}
